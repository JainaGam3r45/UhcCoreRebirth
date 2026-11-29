package com.gmail.val59000mc.scenarios.scenariolisteners;

import com.gmail.val59000mc.customitems.ConfigItems;
import com.gmail.val59000mc.events.UhcGameStateChangedEvent;
import com.gmail.val59000mc.events.UhcPlayerKillEvent;
import com.gmail.val59000mc.events.UhcPlayerStateChangedEvent;
import com.gmail.val59000mc.exceptions.UhcPlayerNotOnlineException;
import com.gmail.val59000mc.game.GameState;
import com.gmail.val59000mc.players.PlayerState;
import com.gmail.val59000mc.players.UhcPlayer;
import com.gmail.val59000mc.scenarios.Option;
import com.gmail.val59000mc.scenarios.ScenarioListener;
import com.gmail.val59000mc.utils.ActionBarHud;
import com.gmail.val59000mc.utils.PotionEffects;
import com.gmail.val59000mc.utils.ScenarioFx;
import com.gmail.val59000mc.utils.UniversalSound;
import com.gmail.val59000mc.utils.VersionUtils;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Color;
import org.bukkit.FireworkEffect;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.scheduler.BukkitTask;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import java.util.logging.Logger;

/**
 * One random player is Scrooge, and only he knows. Every kill makes him a bit tougher, and after a couple of them the
 * whole server finds out who he is, he starts to glow and the hunters get a tracker. Whoever takes him down gets his hoard.
 * <p>
 * The role is picked once, the moment PvP opens, and it dies with the player: a revived Scrooge is just a player again.
 */
public class ScroogeListener extends ScenarioListener {

	private static final Logger LOGGER = Logger.getLogger(ScroogeListener.class.getCanonicalName());

	private static final String HUD_CHANNEL = "scrooge";
	private static final int HUD_PRIORITY = 20;
	private static final int TICKS_PER_SECOND = 20;
	// Code points and not literals: a Windows build may not read the source as UTF-8
	private static final int[] ARROW_CODES = {0x2191, 0x2197, 0x2192, 0x2198, 0x2193, 0x2199, 0x2190, 0x2196};
	// Level II, the bounty is supposed to feel like a reward and a few seconds of level I doesn't
	private static final int BOUNTY_REGEN_AMPLIFIER = 1;

	@Option(key = "min-players", min = 2)
	private int minPlayers = 4;
	@Option(key = "reveal-kills", min = 1)
	private int revealKills = 2;
	@Option(key = "bonus-health-per-kill", min = 0, max = 20)
	private double bonusHealthPerKill = 2.0;
	@Option(key = "max-bonus-health", min = 0, max = 40)
	private double maxBonusHealth = 6.0;
	@Option
	private boolean glow = true;
	@Option
	private boolean tracker = true;
	@Option(key = "tracker-ping-interval", min = 1)
	private int trackerPingInterval = 30;
	@Option(key = "tracker-ping-duration", min = 1)
	private int trackerPingDuration = 8;
	@Option
	private List<?> bounty = new ArrayList<>();
	@Option(key = "bounty-effect-seconds", min = 0, max = 600)
	private int bountyEffectSeconds = 10;
	@Option(key = "reveal-at-deathmatch")
	private boolean revealAtDeathmatch = true;
	@Option
	private boolean particles = true;
	@Option
	private boolean sounds = true;

	private List<ItemStack> hoard = new ArrayList<>();

	// The role is decided once per game, even when nobody got it because there weren't enough players
	private boolean decided;
	@Nullable
	private UhcPlayer scrooge;
	private boolean exposed;
	private int kills;
	private double bonusAdded;
	private long clock;
	private long exposedAt;
	// Whoever killed Scrooge. The state change that follows (his death) is what settles the bounty.
	@Nullable
	private UhcPlayer scroogeKiller;
	@Nullable
	private BukkitTask aura;
	private boolean glowFailed;

	@Override
	protected Map<String, String> defaultMessages() {
		final Map<String, String> messages = new LinkedHashMap<>();
		messages.put("secret-title", "&2&lYOU ARE SCROOGE");
		messages.put("secret-subtitle", "&7Hoard kills in the dark. Bah, humbug!");
		messages.put("secret-chat", "&2[%scenario%] &7Nobody knows it is you. After &f%kills% &7kills everybody will, and whoever takes you down gets your hoard.");
		messages.put("laugh", "&8Somebody laughs in the dark...");
		messages.put("exposed-title", "&2&l%player% IS SCROOGE");
		messages.put("exposed-subtitle", "&7Bring him down and the hoard is yours");
		messages.put("exposed-chat", "&2[%scenario%] &f%player% &7is Scrooge! Whoever kills him takes his hoard.");
		messages.put("saved-title", "&a&lYOU SAVED CHRISTMAS");
		messages.put("saved-subtitle", "&7Scrooge's hoard is yours");
		messages.put("saved-chat", "&2[%scenario%] &f%killer% &7saved Christmas and takes the hoard: &f%items%");
		messages.put("fallen-chat", "&2[%scenario%] &f%player% &7was Scrooge, and he is gone. The hoard went with him.");
		messages.put("hidden-chat", "&2[%scenario%] &7It was &f%player% &7all along.");
		messages.put("overflow", "&2[%scenario%] &eYour inventory was full, the rest is at your feet");
		messages.put("tracker", "&2Scrooge &f%arrow% &7%distance%m");
		messages.put("tracker-far", "&2Scrooge &7is in another world");
		messages.put("not-enough-players", "&e[%scenario%] Needs at least %min% playing players, only %count% are. Nobody is Scrooge this game.");
		return messages;
	}

	@Override
	public void onEnable() {
		hoard = ConfigItems.parseList(bounty, "scenarios.yml scrooge.bounty");
		if (hoard.isEmpty()) {
			LOGGER.warning("Scrooge has no bounty to give, check scrooge.bounty in scenarios.yml");
		}
		clock = getGameManager().getElapsedTime();

		onCleanup(() -> {
			endRole();
			ActionBarHud.clearChannel(HUD_CHANNEL);
		});

		// Switched on after PvP opened: the base class only reports the moment PvP opens, which has passed
		final GameState state = getGameManager().getGameState();
		if (getGameManager().getPvp() && (state == GameState.PLAYING || state == GameState.DEATHMATCH)) {
			pickScrooge();
			if (state == GameState.DEATHMATCH && revealAtDeathmatch && scrooge != null) {
				expose();
			}
		}
	}

	@Override
	public void onPvpEnabled() {
		pickScrooge();
	}

	@Override
	public void onDeathmatchStart() {
		if (revealAtDeathmatch && scrooge != null && !exposed) {
			expose();
		}
	}

	@Override
	public void onSecond(long elapsedSeconds) {
		clock = elapsedSeconds;
		if (!tracker || !exposed || scrooge == null) {
			return;
		}

		// Floor mod, the clock can be moved backwards with /uhccore timer
		if (Math.floorMod(elapsedSeconds - exposedAt, (long) trackerPingInterval) >= trackerPingDuration) {
			return;
		}

		final Player target = onlinePlayer(scrooge);
		if (target == null) {
			return;
		}

		for (UhcPlayer hunter : getPlayerManager().getOnlinePlayingPlayers()) {
			if (isScrooge(hunter)) {
				continue;
			}
			final Player player = onlinePlayer(hunter);
			if (player != null) {
				ActionBarHud.post(player, HUD_CHANNEL, HUD_PRIORITY, trackerLine(player, target), 2);
			}
		}
	}

	@EventHandler
	public void onKill(UhcPlayerKillEvent event) {
		final UhcPlayer killed = event.getKilled();
		final UhcPlayer killer = event.getKiller();

		if (isScrooge(killed)) {
			scroogeKiller = killer;
			return;
		}
		if (!isScrooge(killer)) {
			return;
		}

		kills++;
		growStronger();

		if (!exposed && kills >= revealKills) {
			expose();
		} else {
			laugh();
		}
	}

	// The kill event fires before the victim is marked dead, so by now we know who (if anybody) killed Scrooge
	@EventHandler
	public void onStateChanged(UhcPlayerStateChangedEvent event) {
		if (!isScrooge(event.getPlayer()) || event.getNewPlayerState() != PlayerState.DEAD) {
			return;
		}

		final UhcPlayer dead = scrooge;
		final UhcPlayer killer = scroogeKiller;
		final boolean wasExposed = exposed;
		endRole();

		if (!wasExposed) {
			getGameManager().broadcastMessage(message("hidden-chat", "%player%", dead.getName()));
		} else if (killer != null && !killer.isInTeamWith(dead)) {
			giveBounty(killer, dead);
		} else {
			// Environment, or one of his own team: the hoard stays buried
			getGameManager().broadcastMessage(message("fallen-chat", "%player%", dead.getName()));
		}
	}

	@EventHandler
	public void onGameStateChanged(UhcGameStateChangedEvent event) {
		if (event.getNewGameState() == GameState.ENDED) {
			endRole();
		}
	}

	@EventHandler
	public void onJoin(PlayerJoinEvent event) {
		// The glowing flag is saved with the player, but a rejoin can still lose it
		if (exposed && glow && scrooge != null && scrooge.getUuid().equals(event.getPlayer().getUniqueId())) {
			runLater(20, () -> setGlow(event.getPlayer(), true));
		}
	}

	private void pickScrooge() {
		if (decided) {
			return;
		}
		decided = true;

		final int playing = getPlayerManager().getAllPlayingPlayers().size();
		if (playing < minPlayers) {
			final String note = message("not-enough-players", "%min%", String.valueOf(minPlayers), "%count%", String.valueOf(playing));
			LOGGER.warning(ChatColor.stripColor(note));
			for (Player player : Bukkit.getOnlinePlayers()) {
				if (player.isOp()) {
					player.sendMessage(note);
				}
			}
			return;
		}

		final List<UhcPlayer> candidates = new ArrayList<>(getPlayerManager().getOnlinePlayingPlayers());
		if (candidates.isEmpty()) {
			return;
		}

		scrooge = candidates.get(ThreadLocalRandom.current().nextInt(candidates.size()));
		kills = 0;
		bonusAdded = 0;
		exposed = false;
		scroogeKiller = null;

		final Player player = onlinePlayer(scrooge);
		if (player != null) {
			ScenarioFx.title(player, message("secret-title"), message("secret-subtitle"), 10, 70, 20);
			player.sendMessage(message("secret-chat", "%kills%", String.valueOf(revealKills)));
			if (sounds) {
				ScenarioFx.playSound(player, UniversalSound.WITCH_LAUGH, 1f, 0.8f);
			}
		}
	}

	// Max health is moved by the bonus only, so another scenario that changes it keeps its own hearts
	private void growStronger() {
		final Player player = onlinePlayer(scrooge);
		final double room = maxBonusHealth - bonusAdded;
		if (player == null || room <= 0 || bonusHealthPerKill <= 0) {
			return;
		}

		final double gain = Math.min(bonusHealthPerKill, room);
		bonusAdded += gain;
		VersionUtils.getVersionUtils().setPlayerMaxHealth(player, player.getMaxHealth() + gain);
		// Max first: setHealth above the maximum throws
		player.setHealth(Math.min(player.getHealth() + gain, player.getMaxHealth()));
	}

	private void laugh() {
		getGameManager().broadcastMessage(message("laugh"));
		if (!sounds) {
			return;
		}
		for (Player player : Bukkit.getOnlinePlayers()) {
			ScenarioFx.playSound(player, UniversalSound.WITCH_LAUGH, 0.35f, 0.7f);
		}
	}

	private void expose() {
		if (exposed || scrooge == null) {
			return;
		}
		exposed = true;
		exposedAt = clock;

		final String name = scrooge.getName();
		for (Player player : Bukkit.getOnlinePlayers()) {
			ScenarioFx.title(player, message("exposed-title", "%player%", name), message("exposed-subtitle"), 10, 80, 20);
		}
		getGameManager().broadcastMessage(message("exposed-chat", "%player%", name));

		if (sounds) {
			for (int delay : new int[]{0, 12, 30}) {
				runLater(delay, () -> {
					for (Player player : Bukkit.getOnlinePlayers()) {
						ScenarioFx.playSound(player, UniversalSound.WITCH_LAUGH, 0.8f, 0.75f);
					}
				});
			}
		}

		final Player player = onlinePlayer(scrooge);
		if (player != null) {
			ScenarioFx.lightningEffect(player.getLocation());
			if (glow) {
				setGlow(player, true);
			}
		}

		if (particles) {
			aura = runRepeating(0, 8, this::drawAura);
		}
	}

	private void drawAura() {
		final Player player = onlinePlayer(scrooge);
		if (!exposed || player == null) {
			return;
		}
		ScenarioFx.particles(player.getLocation().add(0, 1, 0), ScenarioFx.Particles.HAPPY, 8, 0.6);
	}

	private void giveBounty(UhcPlayer killer, UhcPlayer dead) {
		final String items = describe(hoard);
		getGameManager().broadcastMessage(message("saved-chat", "%killer%", killer.getName(), "%items%", items));

		final Player killerPlayer = onlinePlayer(killer);
		if (killerPlayer != null) {
			final Location above = killerPlayer.getLocation().add(0, 2, 0);
			ScenarioFx.fireworkBurst(above, ScenarioFx.fireworkEffect(FireworkEffect.Type.BALL_LARGE, true, Color.RED, Color.GREEN));
			ScenarioFx.fireworkBurst(above.clone().add(2, 1, 0), ScenarioFx.fireworkEffect(FireworkEffect.Type.STAR, true, Color.YELLOW, Color.WHITE));
			ScenarioFx.fireworkBurst(above.clone().add(-2, 1, 0), ScenarioFx.fireworkEffect(FireworkEffect.Type.BURST, true, Color.GREEN, Color.WHITE));
		}

		for (UhcPlayer member : killer.getTeam().getOnlinePlayingMembers()) {
			final Player player = onlinePlayer(member);
			if (player == null) {
				continue;
			}
			give(player, hoard);
			ScenarioFx.title(player, message("saved-title"), message("saved-subtitle"), 5, 70, 20);
			if (sounds) {
				ScenarioFx.playSound(player, UniversalSound.CHALLENGE_COMPLETE, 1f, 1f);
			}
			if (bountyEffectSeconds > 0) {
				PotionEffects.apply(player, PotionEffects.REGENERATION, bountyEffectSeconds * TICKS_PER_SECOND, BOUNTY_REGEN_AMPLIFIER);
			}
		}
	}

	// Whatever doesn't fit lands at the player's feet
	private void give(Player player, List<ItemStack> items) {
		boolean overflowed = false;
		for (ItemStack item : items) {
			for (ItemStack left : player.getInventory().addItem(item.clone()).values()) {
				player.getWorld().dropItem(player.getLocation(), left);
				overflowed = true;
			}
		}
		if (overflowed) {
			player.sendMessage(message("overflow"));
		}
	}

	private String describe(List<ItemStack> items) {
		final List<String> parts = new ArrayList<>();
		for (ItemStack item : items) {
			final ItemMeta meta = item.getItemMeta();
			final String name = meta != null && meta.hasDisplayName()
					? meta.getDisplayName()
					: item.getType().name().toLowerCase(Locale.ROOT).replace('_', ' ');
			parts.add(item.getAmount() + "x " + name);
		}
		return String.join(", ", parts);
	}

	private String trackerLine(Player hunter, Player target) {
		final Location from = hunter.getLocation();
		final Location to = target.getLocation();
		if (from.getWorld() != to.getWorld()) {
			return message("tracker-far");
		}

		final double dx = to.getX() - from.getX();
		final double dz = to.getZ() - from.getZ();
		// Minecraft yaw is 0 facing south and grows clockwise, so the angle to the target is measured the same way
		final double toTarget = Math.toDegrees(Math.atan2(-dx, dz));
		double relative = (toTarget - from.getYaw()) % 360;
		if (relative < 0) {
			relative += 360;
		}
		final String arrow = new String(Character.toChars(ARROW_CODES[(int) Math.round(relative / 45.0) % 8]));
		return message("tracker", "%arrow%", arrow, "%distance%", String.valueOf(Math.round(Math.sqrt(dx * dx + dz * dz))));
	}

	/**
	 * Takes the role away and puts back what it changed: the bonus hearts, the glow and the tracker. Safe to call twice.
	 */
	private void endRole() {
		if (aura != null) {
			aura.cancel();
			aura = null;
		}

		final Player player = onlinePlayer(scrooge);
		if (player != null) {
			if (bonusAdded > 0) {
				VersionUtils.getVersionUtils().setPlayerMaxHealth(player, player.getMaxHealth() - bonusAdded);
				// A dead player gets no setHealth, the respawn fills the bar anyway
				if (!player.isDead() && player.getHealth() > player.getMaxHealth()) {
					player.setHealth(player.getMaxHealth());
				}
			}
			if (exposed && glow) {
				setGlow(player, false);
			}
		}

		ActionBarHud.clearChannel(HUD_CHANNEL);
		scrooge = null;
		scroogeKiller = null;
		exposed = false;
		kills = 0;
		bonusAdded = 0;
	}

	private boolean isScrooge(UhcPlayer player) {
		return scrooge != null && player != null && scrooge.getUuid().equals(player.getUuid());
	}

	@Nullable
	private static Player onlinePlayer(@Nullable UhcPlayer uhcPlayer) {
		if (uhcPlayer == null) {
			return null;
		}
		try {
			return uhcPlayer.getPlayer();
		} catch (UhcPlayerNotOnlineException e) {
			return null;
		}
	}

	// Entity#setGlowing doesn't exist before 1.9, so it only gets called through the holder below on a server that has it
	private void setGlow(Player player, boolean on) {
		if (!VersionUtils.isAtLeast(9) || glowFailed) {
			return;
		}
		try {
			GlowHolder.set(player, on);
		} catch (RuntimeException | LinkageError e) {
			glowFailed = true;
			LOGGER.warning("Scrooge can't make players glow on this server, he stays unmarked: " + e);
		}
	}

	private static final class GlowHolder {
		private static void set(Player player, boolean on) {
			player.setGlowing(on);
		}
	}

}
