package com.gmail.val59000mc.scenarios.scenariolisteners;

import com.gmail.val59000mc.UhcCore;
import com.gmail.val59000mc.events.UhcPlayerStateChangedEvent;
import com.gmail.val59000mc.events.UhcWinEvent;
import com.gmail.val59000mc.exceptions.UhcPlayerNotOnlineException;
import com.gmail.val59000mc.game.GameState;
import com.gmail.val59000mc.players.PlayerState;
import com.gmail.val59000mc.players.UhcPlayer;
import com.gmail.val59000mc.scenarios.Option;
import com.gmail.val59000mc.scenarios.Scenario;
import com.gmail.val59000mc.scenarios.ScenarioListener;
import com.gmail.val59000mc.utils.ActionBarHud;
import com.gmail.val59000mc.utils.HeatSources;
import com.gmail.val59000mc.utils.LocationUtils;
import com.gmail.val59000mc.utils.PotionEffects;
import com.gmail.val59000mc.utils.ScenarioBar;
import com.gmail.val59000mc.utils.ScenarioFx;
import com.gmail.val59000mc.utils.TimeUtils;
import com.gmail.val59000mc.utils.UniversalSound;
import com.gmail.val59000mc.utils.WinterDrop;
import com.gmail.val59000mc.versionadapters.adapters.FreezeAdapter;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.logging.Logger;

/**
 * Every so often a polar wind warns everybody, then a blizzard hits the overworld. Whoever is out under the open sky
 * without a fire nearby builds up cold, gets slowed down and finally starts losing health. A roof, a cave or a campfire
 * stops it, leather armor slows it down.
 * <p>
 * Everything runs on the game clock ({@link #onSecond(long)}): the warning, the storm and the meters stop when the timer
 * is paused and follow /uhccore timer. Only the particles and the frost overlay use their own short tasks, because they
 * have to look smooth.
 */
public class BlizzardListener extends ScenarioListener {

	private static final Logger LOGGER = Logger.getLogger(BlizzardListener.class.getCanonicalName());

	private static final String HUD_CHANNEL = "blizzard";
	private static final String COLD_CHANNEL = "blizzard_cold";
	// Above the Christmas scenario channels (advent 10, snowballs 5), below the border warning which wins by itself
	private static final int HUD_PRIORITY = 20;
	private static final int COLD_PRIORITY = 40;

	private static final int PEAK_SECONDS = 10;
	private static final double SLOWNESS_AT = 50;
	private static final double FULL_COLD = 100;
	private static final double LOW_COLD = 25;
	private static final int SLOW_TICKS = 60;
	private static final int SLOW_REFRESH_BELOW_TICKS = 30;
	private static final int HEAT_CHECK_EVERY = 2;
	private static final int FROST_REFRESH_TICKS = 4;
	private static final int PARTICLE_REFRESH_TICKS = 5;
	private static final int WIND_SOUND_EVERY = 4;
	private static final int FREEZE_TICKS = 60;
	private static final int FREEZE_REFRESH_BELOW_TICKS = 20;
	// A cold hit this recent is what killed the player, for the death message
	private static final long KILL_WINDOW_MILLIS = 1500;

	@Option(min = 0)
	private int first = 1200;
	@Option(min = 1)
	private int interval = 900;
	@Option(min = 0)
	private int warning = 30;
	@Option(min = 1)
	private int duration = 75;
	@Option(key = "gain-per-second", min = 0, max = 100)
	private double gainPerSecond = 4;
	@Option(key = "decay-per-second", min = 0, max = 100)
	private double decayPerSecond = 8;
	@Option(key = "heat-decay", min = 0, max = 100)
	private double heatDecay = 25;
	@Option(min = 0, max = 20)
	private double damage = 1.0;
	@Option(key = "damage-interval", min = 1)
	private int damageInterval = 5;
	@Option(key = "can-kill")
	private boolean canKill = false;
	@Option(key = "min-health", min = 0, max = 20)
	private double minHealth = 2.0;
	@Option(key = "heat-radius", min = 0, max = 16)
	private int heatRadius = 3;
	@Option(key = "leather-reduction", min = 0, max = 1)
	private double leatherReduction = 0.25;
	@Option(key = "cold-damage")
	private String coldDamage = "vanilla";
	@Option
	private boolean weather = true;
	@Option(key = "frost-overlay")
	private boolean frostOverlay = true;
	@Option
	private boolean particles = true;
	@Option
	private boolean sounds = true;

	private enum Phase {
		IDLE, WARNING, ACTIVE, DONE
	}

	// What one player carries around while the blizzard (or its cold) is on them
	private static final class Cold {
		private double level;
		private boolean exposed;
		private boolean nearHeat;
		private long heatCheckedAt = Long.MIN_VALUE / 2;
		private boolean maxed;
		private long nextDamageAt;
		private boolean frost;
		private boolean freezing;
		private int chatStage;
		private long hurtAtMillis;
	}

	private Phase phase = Phase.IDLE;
	private long nextAt;
	private long cycleStart;
	private long warningEnd;
	private long stormEnd;
	private boolean ranOnce;
	private boolean peakAnnounced;

	private final Map<UUID, Cold> cold = new HashMap<>();
	private ScenarioBar bar;
	private FreezeAdapter freeze;
	private int windTicks;
	private boolean vanillaCold;

	private boolean weatherSaved;
	private boolean previousStorm;
	private boolean previousThunder;
	private int previousRain;
	private int previousThunderTime;

	@Override
	protected Map<String, String> defaultMessages() {
		final Map<String, String> messages = new LinkedHashMap<>();
		messages.put("warning-title", "&b&lPolar wind");
		messages.put("warning-subtitle", "&7Find shelter or heat");
		messages.put("warning-chat", "&b[%scenario%] &7A polar wind hits in &f%seconds%s&7. Get under a roof or next to a fire.");
		messages.put("start-chat", "&b[%scenario%] &fThe blizzard is here. It lasts &f%seconds%s&f.");
		messages.put("peak-chat", "&b[%scenario%] &fThe wind is at its worst!");
		messages.put("end-chat", "&b[%scenario%] &7The wind dies down.");
		messages.put("bar-warning", "&9&lPolar wind &7in &f%time%");
		messages.put("bar-active", "&b&lBlizzard &7ends in &f%time%");
		messages.put("cold", "&b&lCold &f%percent%%");
		messages.put("cold-high", "&9&lCold &f%percent%%");
		messages.put("cold-full", "&c&lFreezing &f%percent%%");
		messages.put("chill-chat", "&b[%scenario%] &7You are getting cold. Find a roof or a fire.");
		messages.put("freezing-chat", "&b[%scenario%] &cYou are freezing! Get out of the wind or it will hurt.");
		messages.put("frozen", "&f%player% froze to death");
		return messages;
	}

	@Override
	public void onEnable() {
		if (isEnabled(Scenario.SKY_HIGH)) {
			LOGGER.warning("Blizzard and Sky High are both on: the cold and the Sky High damage add up in the open");
		}

		if ("vanilla".equals(coldDamage)) {
			vanillaCold = WinterDrop.hasFreezing();
		} else if (!"plugin".equals(coldDamage)) {
			LOGGER.warning("blizzard.cold-damage in scenarios.yml must be plugin or vanilla, found: " + coldDamage + ". Using plugin");
		}

		// A blizzard can't last longer than the time between two of them
		final int cycle = warning + duration;
		if (interval <= cycle) {
			LOGGER.warning("blizzard.interval (" + interval + ") is not longer than warning + duration (" + cycle + "), using " + (cycle + 1));
			interval = cycle + 1;
		}

		nextAt = first;
		if (getGameManager().getGameState() == GameState.DEATHMATCH) {
			phase = Phase.DONE;
		} else if (getGameManager().getGameState() == GameState.PLAYING) {
			// Switched on mid game: no storm out of nowhere, the first warning comes after a full interval
			final long elapsed = getGameManager().getElapsedTime();
			if (elapsed >= first) {
				nextAt = elapsed + interval;
			}
		}

		if (ScenarioFx.supportsBossBars()) {
			bar = new ScenarioBar("", "BLUE");
			onCleanup(() -> bar.hideAll());
		}

		if (frostOverlay) {
			freeze = UhcCore.getVersionAdapterLoader().getVersionAdapter(FreezeAdapter.class);
			if (freeze != null) {
				runRepeating(FROST_REFRESH_TICKS, FROST_REFRESH_TICKS, this::refreshFrost);
			}
			LOGGER.info("Blizzard frost overlay: " + (freeze != null ? "on" : "off, this server has no freeze ticks (needs 1.17+)"));
		}
		if (particles) {
			runRepeating(PARTICLE_REFRESH_TICKS, PARTICLE_REFRESH_TICKS, this::swirl);
		}

		onCleanup(() -> {
			endStorm();
			ActionBarHud.clearChannel(HUD_CHANNEL);
			releaseEverybody();
		});
	}

	@Override
	public void onSecond(long elapsed) {
		if (phase == Phase.DONE) {
			return;
		}

		if (phase == Phase.IDLE) {
			if (ranOnce && elapsed + interval < nextAt) {
				// The timer went back, don't wait out the old schedule
				nextAt = elapsed + interval;
			}
			if (elapsed >= nextAt) {
				beginWarning(elapsed);
			}
		} else if (phase == Phase.WARNING) {
			if (elapsed < cycleStart) {
				abort(elapsed);
			} else if (elapsed >= warningEnd) {
				beginStorm(elapsed);
			}
		} else if (phase == Phase.ACTIVE) {
			if (elapsed < cycleStart || elapsed >= stormEnd) {
				finishStorm(elapsed);
			}
		}

		updateCountdown(elapsed);
		tickPlayers(elapsed);
	}

	@Override
	public void onDeathmatchStart() {
		if (phase == Phase.DONE) {
			return;
		}
		endStorm();
		hideCountdown();
		phase = Phase.DONE;
		releaseEverybody();
	}

	@EventHandler
	public void onWin(UhcWinEvent event) {
		onDeathmatchStart();
	}

	@EventHandler
	public void onStateChanged(UhcPlayerStateChangedEvent event) {
		if (event.getNewPlayerState() != PlayerState.PLAYING) {
			release(event.getPlayer().getUuid());
		}
	}

	@EventHandler
	public void onQuit(PlayerQuitEvent event) {
		// Whoever comes back starts at zero, and leaves the bar behind
		release(event.getPlayer().getUniqueId());
	}

	// Before the game's own death handler, which wraps whatever message is in the event at that point
	@EventHandler(priority = EventPriority.LOW)
	public void onDeath(PlayerDeathEvent event) {
		final Cold state = cold.get(event.getEntity().getUniqueId());
		if (state == null || System.currentTimeMillis() - state.hurtAtMillis > KILL_WINDOW_MILLIS) {
			return;
		}
		final UhcPlayer uhcPlayer = getPlayerManager().getUhcPlayer(event.getEntity());
		event.setDeathMessage(message("frozen", "%player%", uhcPlayer.getName()));
	}

	private void beginWarning(long elapsed) {
		ranOnce = true;
		cycleStart = elapsed;
		peakAnnounced = false;

		if (warning <= 0) {
			beginStorm(elapsed);
			return;
		}

		phase = Phase.WARNING;
		warningEnd = elapsed + warning;

		for (Player player : playersInOverworld()) {
			ScenarioFx.title(player, message("warning-title"), message("warning-subtitle"), 10, 60, 20);
			player.sendMessage(message("warning-chat", "%seconds%", String.valueOf(warning)));
			if (sounds) {
				ScenarioFx.playSound(player, UniversalSound.THUNDER, 0.8f, 0.8f);
				ScenarioFx.playSound(player, UniversalSound.WOLF_HOWL, 1f, 0.8f);
			}
		}
		if (bar != null) {
			bar.setColor("BLUE");
		}
	}

	private void beginStorm(long elapsed) {
		phase = Phase.ACTIVE;
		stormEnd = elapsed + duration;

		if (weather) {
			final World world = overworld();
			if (world != null) {
				if (!weatherSaved) {
					weatherSaved = true;
					previousStorm = world.hasStorm();
					previousThunder = world.isThundering();
					previousRain = world.getWeatherDuration();
					previousThunderTime = world.getThunderDuration();
				}
				world.setStorm(true);
				// setStorm resets the timers, and a storm without one is gone again in a moment
				world.setWeatherDuration((duration + 5) * 20);
			}
		}

		for (Player player : playersInOverworld()) {
			player.sendMessage(message("start-chat", "%seconds%", String.valueOf(duration)));
			if (sounds) {
				ScenarioFx.playSound(player, UniversalSound.WIND_GUST, 1f, 0.7f);
			}
		}
		if (bar != null) {
			bar.setColor("WHITE");
		}
	}

	private void finishStorm(long elapsed) {
		endStorm();
		for (Player player : playersInOverworld()) {
			player.sendMessage(message("end-chat"));
		}
		phase = Phase.IDLE;
		// A timer that jumped forward still gets one blizzard, not the whole backlog
		nextAt = elapsed < cycleStart ? elapsed + interval : Math.max(cycleStart + interval, elapsed + 1);
	}

	private void abort(long elapsed) {
		endStorm();
		phase = Phase.IDLE;
		nextAt = elapsed + interval;
	}

	// Puts the weather back, safe to call when there is nothing to put back
	private void endStorm() {
		if (!weatherSaved) {
			return;
		}
		weatherSaved = false;

		final World world = overworld();
		if (world == null) {
			return;
		}
		// The order matters: setStorm zeroes the timers, and the game parks the weather with a huge one at the start
		world.setStorm(previousStorm);
		world.setThundering(previousThunder);
		world.setWeatherDuration(previousRain);
		world.setThunderDuration(previousThunderTime);
	}

	private void updateCountdown(long elapsed) {
		if (phase != Phase.WARNING && phase != Phase.ACTIVE) {
			hideCountdown();
			return;
		}

		final boolean warningPhase = phase == Phase.WARNING;
		final long secondsLeft = Math.max(0, (warningPhase ? warningEnd : stormEnd) - elapsed);
		final String text = message(warningPhase ? "bar-warning" : "bar-active", "%time%", TimeUtils.getFormattedTime(secondsLeft));

		if (bar != null) {
			bar.setTitle(text);
			bar.setProgress(secondsLeft / (double) Math.max(1, warningPhase ? warning : duration));
		}
		final World overworld = overworld();
		for (Player player : playingPlayers()) {
			if (overworld == null || !player.getWorld().equals(overworld)) {
				// Somebody in the nether has nothing to be warned about, and may have just left the overworld with the bar still up
				if (bar != null) {
					bar.hide(player);
				}
				ActionBarHud.clear(player.getUniqueId(), HUD_CHANNEL);
			} else if (bar != null) {
				bar.show(player);
			} else {
				// No boss bars on 1.8
				ActionBarHud.post(player, HUD_CHANNEL, HUD_PRIORITY, text, 2);
			}
		}
	}

	private void hideCountdown() {
		if (bar != null) {
			bar.hideAll();
		}
		ActionBarHud.clearChannel(HUD_CHANNEL);
	}

	private void tickPlayers(long elapsed) {
		final boolean active = phase == Phase.ACTIVE;
		if (!active && cold.isEmpty()) {
			return;
		}

		final boolean peak = active && stormEnd - elapsed <= PEAK_SECONDS;
		if (peak && !peakAnnounced) {
			peakAnnounced = true;
			for (Player player : playersInOverworld()) {
				player.sendMessage(message("peak-chat"));
				if (sounds) {
					ScenarioFx.playSound(player, UniversalSound.WIND_GUST, 1f, 0.5f);
				}
			}
		}

		if (active && weather) {
			keepStormGoing();
		}

		final World overworld = overworld();
		for (Player player : playingPlayers()) {
			tickPlayer(player, overworld, elapsed, active, peak);
		}

		// Players that stopped playing or went offline without an event we caught
		final Iterator<Map.Entry<UUID, Cold>> entries = cold.entrySet().iterator();
		while (entries.hasNext()) {
			final Player player = Bukkit.getPlayer(entries.next().getKey());
			if (player == null || !player.isOnline()) {
				entries.remove();
			}
		}
	}

	private void tickPlayer(Player player, World overworld, long elapsed, boolean active, boolean peak) {
		final UUID id = player.getUniqueId();
		Cold state = cold.get(id);
		final boolean inOverworld = overworld != null && player.getWorld().equals(overworld);
		final boolean exposed = active && inOverworld && hasSkyAccess(player);

		if (state == null) {
			if (!exposed) {
				return;
			}
			state = new Cold();
			cold.put(id, state);
		}
		state.exposed = exposed;

		if (inOverworld && elapsed - state.heatCheckedAt >= HEAT_CHECK_EVERY) {
			state.heatCheckedAt = elapsed;
			state.nearHeat = heatRadius > 0 && HeatSources.isNear(player.getLocation(), heatRadius);
		} else if (!inOverworld) {
			state.nearHeat = false;
		}

		if (exposed && !state.nearHeat) {
			final double gain = gainPerSecond * (peak ? 2 : 1) * (1 - leatherReduction * leatherPieces(player));
			state.level = Math.min(FULL_COLD, state.level + Math.max(0, gain));
		} else {
			state.level = Math.max(0, state.level - (state.nearHeat ? heatDecay : decayPerSecond));
		}

		if (state.level <= 0 && !exposed) {
			release(id);
			return;
		}

		showMeter(player, state);

		if (state.level >= SLOWNESS_AT) {
			applySlowness(player);
		}
		hurtIfFrozen(player, state, elapsed);
	}

	private void hurtIfFrozen(Player player, Cold state, long elapsed) {
		if (state.level < FULL_COLD) {
			state.maxed = false;
			stopFreezing(player, state);
			return;
		}
		if (vanillaCold) {
			keepFreezing(player, state);
			return;
		}
		if (!state.maxed) {
			// Reaching the top gives a few seconds of grace before the first hit
			state.maxed = true;
			state.nextDamageAt = elapsed + damageInterval;
			return;
		}
		if (elapsed < state.nextDamageAt) {
			return;
		}
		state.nextDamageAt = elapsed + damageInterval;

		double amount = damage;
		if (!canKill) {
			amount = Math.min(amount, player.getHealth() - minHealth);
		}
		if (amount <= 0) {
			return;
		}

		// The death event fires inside this call, the marker is what tells it the cold did it
		state.hurtAtMillis = System.currentTimeMillis();
		// Cold goes through armor like it does in vanilla, so a chestplate of iron doesn't stop it
		UhcPlayer.damageIrreducible(player, amount);
	}

	private void keepFreezing(Player player, Cold state) {
		final PotionEffectType type = WinterDrop.freezingEffect();
		final PotionEffect current = freezingOn(player);
		if (current != null) {
			if (!fromBlizzard(current, state)) {
				state.freezing = false;
				return;
			}
			if (current.getDuration() > FREEZE_REFRESH_BELOW_TICKS) {
				return;
			}
		}
		state.freezing = player.addPotionEffect(new PotionEffect(type, FREEZE_TICKS, 0, true, false));
	}

	private PotionEffect freezingOn(Player player) {
		final PotionEffectType type = WinterDrop.freezingEffect();
		if (type != null && player.hasPotionEffect(type)) {
			for (PotionEffect effect : player.getActivePotionEffects()) {
				if (effect.getType().equals(type)) {
					return effect;
				}
			}
		}
		return null;
	}

	// Bukkit doesn't track the source. A potion or an ice ball can replace our short, hidden effect.
	private boolean fromBlizzard(PotionEffect effect, Cold state) {
		return state.freezing && effect != null && effect.isAmbient() && !effect.hasParticles()
				&& effect.getAmplifier() == 0 && effect.getDuration() > 0 && effect.getDuration() <= FREEZE_TICKS;
	}

	private boolean hasOtherFreezing(Player player, Cold state) {
		final PotionEffect effect = freezingOn(player);
		return effect != null && !fromBlizzard(effect, state);
	}

	private void stopFreezing(Player player, Cold state) {
		if (state.freezing && fromBlizzard(freezingOn(player), state)) {
			WinterDrop.unfreeze(player);
		}
		state.freezing = false;
	}

	@EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
	public void onFreezeDamage(EntityDamageEvent event) {
		if (!vanillaCold || !(event.getEntity() instanceof Player) || !"FREEZE".equals(event.getCause().name())) {
			return;
		}
		final Player player = (Player) event.getEntity();
		final Cold state = cold.get(player.getUniqueId());
		if (state == null || !fromBlizzard(freezingOn(player), state)) {
			return;
		}

		if (!canKill) {
			final double room = player.getHealth() - minHealth;
			if (room <= 0) {
				event.setCancelled(true);
				return;
			}
			if (event.getFinalDamage() > room) {
				event.setDamage(room);
			}
		}
		state.hurtAtMillis = System.currentTimeMillis();
	}

	private void showMeter(Player player, Cold state) {
		final int percent = (int) Math.min(100, Math.ceil(state.level));
		if (bar == null) {
			tellInChat(player, state);
		}
		if (percent <= 0) {
			ActionBarHud.clear(player.getUniqueId(), COLD_CHANNEL);
			return;
		}
		final String id = state.level >= FULL_COLD ? "cold-full" : state.level >= SLOWNESS_AT ? "cold-high" : "cold";
		ActionBarHud.post(player, COLD_CHANNEL, COLD_PRIORITY, message(id, "%percent%", String.valueOf(percent)), 2);
	}

	// 1.8 has no action bar to show the meter on (the bridge goes quiet there), so the big steps get a chat line instead
	private void tellInChat(Player player, Cold state) {
		if (state.level < LOW_COLD) {
			state.chatStage = 0;
		} else if (state.level >= FULL_COLD && state.chatStage < 2) {
			state.chatStage = 2;
			player.sendMessage(message("freezing-chat"));
		} else if (state.level >= SLOWNESS_AT && state.chatStage < 1) {
			state.chatStage = 1;
			player.sendMessage(message("chill-chat"));
		}
	}

	// Slowness I, without trampling a stronger or longer one that something else gave the player
	private void applySlowness(Player player) {
		final PotionEffectType type = PotionEffects.find(PotionEffects.SLOWNESS);
		if (type == null) {
			return;
		}
		for (PotionEffect effect : player.getActivePotionEffects()) {
			if (effect.getType().equals(type) && (effect.getAmplifier() > 0 || effect.getDuration() > SLOW_REFRESH_BELOW_TICKS)) {
				return;
			}
		}
		player.removePotionEffect(type);
		player.addPotionEffect(new PotionEffect(type, SLOW_TICKS, 0, true, false));
	}

	// No block above the head. The heightmap is the cheap way to ask, LocationUtils sorts out what each version returns.
	private boolean hasSkyAccess(Player player) {
		final int x = player.getLocation().getBlockX();
		final int z = player.getLocation().getBlockZ();
		final int surface = LocationUtils.getSurfaceLevelAt(player.getWorld(), x, z);
		final int eye = player.getEyeLocation().getBlockY();
		if (surface < eye) {
			return true;
		}
		// The heightmap counts water as solid, so somebody swimming at the top of a lake has their "roof" at their own eyes
		return surface - eye <= 1 && player.getWorld().getBlockAt(x, surface, z).isLiquid();
	}

	private int leatherPieces(Player player) {
		int pieces = 0;
		for (ItemStack armor : player.getInventory().getArmorContents()) {
			if (armor != null && armor.getType().name().startsWith("LEATHER_")) {
				pieces++;
			}
		}
		return pieces;
	}

	// Vanilla ends a storm when its timer runs out, and the timer keeps going when the game clock is paused
	private void keepStormGoing() {
		final World world = overworld();
		if (world == null) {
			return;
		}
		if (!world.hasStorm()) {
			world.setStorm(true);
			world.setWeatherDuration((duration + 5) * 20);
		} else if (world.getWeatherDuration() < 200) {
			world.setWeatherDuration(1200);
		}
	}

	private void swirl() {
		if (phase != Phase.ACTIVE) {
			return;
		}
		for (Map.Entry<UUID, Cold> entry : cold.entrySet()) {
			if (!entry.getValue().exposed) {
				continue;
			}
			final Player player = Bukkit.getPlayer(entry.getKey());
			if (player != null) {
				ScenarioFx.particles(player.getLocation().add(0, 1, 0), ScenarioFx.Particles.SNOW, 18, 2.5);
			}
		}

		if (sounds && ++windTicks % (WIND_SOUND_EVERY * 20 / PARTICLE_REFRESH_TICKS) == 0) {
			for (Map.Entry<UUID, Cold> entry : cold.entrySet()) {
				final Player player = Bukkit.getPlayer(entry.getKey());
				if (player != null && entry.getValue().exposed) {
					ScenarioFx.playSound(player, UniversalSound.WIND_GUST, 0.5f, 0.6f);
				}
			}
		}
	}

	// Freeze ticks fade by two a tick, so the overlay is only there if somebody keeps setting it
	private void refreshFrost() {
		for (Map.Entry<UUID, Cold> entry : cold.entrySet()) {
			final Cold state = entry.getValue();
			final Player player = Bukkit.getPlayer(entry.getKey());
			if (player == null || (state.level <= 0 && !state.frost) || hasOtherFreezing(player, state)) {
				continue;
			}
			// One under the maximum: from there on vanilla itself starts hurting, and the damage is ours to decide
			final int ceiling = freeze.getMaxFreezeTicks(player) - 1;
			// Resetting the ticks here would prevent vanilla freeze damage.
			if (state.freezing && state.level >= FULL_COLD && freeze.getFreezeTicks(player) > ceiling) {
				state.frost = true;
				continue;
			}
			freeze.setFreezeTicks(player, (int) Math.round(state.level / FULL_COLD * ceiling));
			state.frost = state.level > 0;
		}
	}

	private void release(UUID id) {
		final Cold state = cold.remove(id);
		final Player player = Bukkit.getPlayer(id);

		ActionBarHud.clear(id, COLD_CHANNEL);
		ActionBarHud.clear(id, HUD_CHANNEL);
		if (player == null) {
			return;
		}
		if (bar != null) {
			bar.hide(player);
		}
		if (state != null && state.frost && freeze != null && !hasOtherFreezing(player, state)) {
			freeze.setFreezeTicks(player, 0);
		}
		if (state != null) {
			stopFreezing(player, state);
		}
	}

	private void releaseEverybody() {
		for (UUID id : new ArrayList<>(cold.keySet())) {
			release(id);
		}
		ActionBarHud.clearChannel(COLD_CHANNEL);
	}

	private List<Player> playersInOverworld() {
		final World overworld = overworld();
		final List<Player> players = new ArrayList<>();
		if (overworld == null) {
			return players;
		}
		for (Player player : playingPlayers()) {
			if (player.getWorld().equals(overworld)) {
				players.add(player);
			}
		}
		return players;
	}

	private List<Player> playingPlayers() {
		final List<Player> players = new ArrayList<>();
		for (UhcPlayer uhcPlayer : getPlayerManager().getOnlinePlayingPlayers()) {
			try {
				players.add(uhcPlayer.getPlayer());
			} catch (UhcPlayerNotOnlineException ignored) {
				// Left while the list was being built
			}
		}
		return players;
	}

	private World overworld() {
		return getGameManager().getMapLoader().getUhcWorld(World.Environment.NORMAL);
	}

}
