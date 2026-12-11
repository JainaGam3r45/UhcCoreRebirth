package com.gmail.val59000mc.scenarios.scenariolisteners;

import com.gmail.val59000mc.events.PlayerStartsPlayingEvent;
import com.gmail.val59000mc.events.UhcPlayerKillEvent;
import com.gmail.val59000mc.exceptions.UhcPlayerNotOnlineException;
import com.gmail.val59000mc.game.GameState;
import com.gmail.val59000mc.players.UhcPlayer;
import com.gmail.val59000mc.scenarios.Option;
import com.gmail.val59000mc.scenarios.ScenarioListener;
import com.gmail.val59000mc.utils.ActionBarHud;
import com.gmail.val59000mc.utils.PotionEffects;
import com.gmail.val59000mc.utils.ScenarioFx;
import com.gmail.val59000mc.utils.UniversalMaterial;
import com.gmail.val59000mc.utils.UniversalSound;
import com.gmail.val59000mc.utils.WinterDrop;
import org.bukkit.Color;
import org.bukkit.FireworkEffect;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.entity.Snowball;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerVelocityEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.projectiles.ProjectileSource;

import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Snowballs hurt and slow whoever they hit, and one in the face hurts twice as much. Everybody gets a few at the start
 * and one more every few seconds, so a fight is only as long as the snowballs last. During the deathmatch they come
 * back much faster.
 */
public class SnowballFightListener extends ScenarioListener {


	private static final String HUD_CHANNEL = "snowball_fight";
	private static final int TICKS_PER_SECOND = 20;
	// A snowball that hurt somebody counts for the kill message if they die within this time
	private static final long KILL_WINDOW_MILLIS = 3000;
	// The push of a hit is sent right after the damage event, a few ticks of margin are plenty
	private static final long PUSH_WINDOW_MILLIS = 250;
	// Cancelling velocity leaves it queued. The server tries again next tick.
	private static final long PUSH_RETRY_MILLIS = 150;
	private static final long PUSH_MAX_MILLIS = 1500;

	@Option(key = "start-snowballs", min = 0, max = 64)
	private int startSnowballs = 8;
	@Option(key = "max-snowballs", min = 1, max = 64)
	private int maxSnowballs = 16;
	@Option(key = "regen-seconds", min = 1)
	private int regenSeconds = 6;
	@Option(min = 0, max = 20)
	private double damage = 1.0;
	@Option(key = "headshot-multiplier", min = 1, max = 10)
	private double headshotMultiplier = 2.0;
	// How high above the victim's feet counts as the head
	@Option(key = "headshot-height", min = 0.5, max = 2.0)
	private double headshotHeight = 1.25;
	@Option(key = "slowness-seconds", min = 0, max = 30)
	private double slownessSeconds = 2;
	@Option(key = "headshot-blindness-seconds", min = 0, max = 10)
	private double headshotBlindnessSeconds = 1.5;
	@Option(key = "deathmatch-regen-multiplier", min = 1, max = 20)
	private int deathmatchRegenMultiplier = 4;
	@Option(key = "broadcast-kills")
	private boolean broadcastKills = true;
	@Option
	private boolean knockback = true;
	@Option(key = "ice-balls")
	private boolean iceBalls = true;
	@Option(key = "ice-ball-every", min = 1, max = 100)
	private int iceBallEvery = 5;
	@Option(key = "max-ice-damage", min = 0, max = 20)
	private double maxIceDamage = 4.0;
	@Option(key = "ice-ball-freeze-seconds", min = 0, max = 30)
	private double iceBallFreezeSeconds = 3;
	@Option
	private boolean particles = true;
	@Option
	private boolean sounds = true;

	private final Map<UUID, Integer> regenProgress = new HashMap<>();
	// A damage handler can trigger another hit on the same victim before MONITOR runs.
	private final Map<EntityDamageByEntityEvent, Boolean> pendingHeadshot = new IdentityHashMap<>();
	private final Map<UUID, Long> lastSnowballHit = new HashMap<>();
	private final Map<UUID, PushWindow> pushWindows = new HashMap<>();
	private final Map<UUID, Integer> regenerated = new HashMap<>();
	private final Set<UUID> toldAboutIce = new HashSet<>();

	@Override
	protected Map<String, String> defaultMessages() {
		final Map<String, String> messages = new LinkedHashMap<>();
		messages.put("start", "&b[%scenario%] &7You have &f%count% &7snowballs and a new one comes every &f%seconds%s&7. Aim for the head!");
		messages.put("headshot", "&b&lSNOWBALL TO THE FACE!");
		messages.put("kill", "&b[%scenario%] &f%victim% &7was snowballed by &f%killer%");
		messages.put("ice-ball", "&b[%scenario%] &7That one is an ice ball. It hits harder and freezes whoever it hits.");
		return messages;
	}

	@Override
	public void onEnable() {
		iceBalls = iceBalls && WinterDrop.hasIceBall();

		onCleanup(() -> {
			ActionBarHud.clearChannel(HUD_CHANNEL);
			pushWindows.clear();
			pendingHeadshot.clear();
			lastSnowballHit.clear();
			regenProgress.clear();
			regenerated.clear();
			toldAboutIce.clear();
		});
	}

	@EventHandler
	public void onPlayerStartsPlaying(PlayerStartsPlayingEvent event) {
		final UhcPlayer uhcPlayer = event.getUhcPlayer();
		// A couple of ticks later, the plugin is still handing out the kit
		runLater(2, () -> {
			try {
				final Player player = uhcPlayer.getPlayer();
				give(player, startSnowballs);
				player.sendMessage(message("start", "%count%", String.valueOf(startSnowballs), "%seconds%", String.valueOf(regenSeconds)));
			} catch (UhcPlayerNotOnlineException ignored) {
				// Left right after starting
			}
		});
	}

	@Override
	public void onSecond(long elapsedSeconds) {
		final int speed = getGameManager().getGameState() == GameState.DEATHMATCH ? deathmatchRegenMultiplier : 1;

		for (UhcPlayer uhcPlayer : getPlayerManager().getOnlinePlayingPlayers()) {
			final int progress = regenProgress.getOrDefault(uhcPlayer.getUuid(), 0) + speed;
			if (progress < regenSeconds) {
				regenProgress.put(uhcPlayer.getUuid(), progress);
				continue;
			}
			// Keep the leftover so a faster regeneration doesn't round down to nothing
			regenProgress.put(uhcPlayer.getUuid(), progress % regenSeconds);

			try {
				final Player player = uhcPlayer.getPlayer();
				final int room = maxSnowballs - count(player);
				if (room > 0) {
					giveRegenerated(player, Math.min(room, Math.max(1, progress / regenSeconds)));
				}
			} catch (UhcPlayerNotOnlineException ignored) {
				// Offline players don't regenerate
			}
		}
	}

	@EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
	public void onSnowballHit(EntityDamageByEntityEvent event) {
		final Player shooter = shooterOf(event.getDamager());
		if (shooter == null || !(event.getEntity() instanceof Player)) {
			return;
		}

		final Player victim = (Player) event.getEntity();
		if (!isPlaying(shooter) || !isPlaying(victim)) {
			return;
		}

		final boolean headshot = event.getDamager().getLocation().getY() >= victim.getLocation().getY() + headshotHeight;
		if (isIceBall(event.getDamager())) {
			event.setDamage(Math.min(maxIceDamage, event.getDamage() * (headshot ? headshotMultiplier : 1)));
		} else {
			event.setDamage(headshot ? damage * headshotMultiplier : damage);
		}
		pendingHeadshot.put(event, headshot);
	}
	@EventHandler(ignoreCancelled = true)
	public void onPush(PlayerVelocityEvent event) {
		final UUID id = event.getPlayer().getUniqueId();
		final PushWindow window = pushWindows.get(id);
		if (window == null) {
			return;
		}
		final long now = System.currentTimeMillis();
		if (now <= window.until) {
			event.setCancelled(true);
			window.until = Math.min(now + PUSH_RETRY_MILLIS, window.limit);
		} else {
			pushWindows.remove(id);
		}
	}

	// Another plugin can still cancel the hit after the handler above, so the effects wait for the final word.
	@EventHandler(priority = EventPriority.MONITOR)
	public void onSnowballHitFinal(EntityDamageByEntityEvent event) {
		final Boolean headshot = pendingHeadshot.remove(event);
		if (headshot == null || event.isCancelled()) {
			return;
		}
		final Player shooter = shooterOf(event.getDamager());
		if (shooter == null) {
			return;
		}
		final Player victim = (Player) event.getEntity();
		final boolean ice = isIceBall(event.getDamager());
		final long now = System.currentTimeMillis();
		if (!knockback) {
			pushWindows.put(victim.getUniqueId(), new PushWindow(now + PUSH_WINDOW_MILLIS, now + PUSH_MAX_MILLIS));
		}
		lastSnowballHit.put(victim.getUniqueId(), now);
		final Location hitAt = event.getDamager().getLocation();

		if (slownessSeconds > 0) {
			PotionEffects.apply(victim, PotionEffects.SLOWNESS, (int) (slownessSeconds * TICKS_PER_SECOND), 0);
		}
		if (ice && iceBallFreezeSeconds > 0) {
			WinterDrop.freeze(victim, iceBallFreezeSeconds);
		}

		if (particles) {
			ScenarioFx.particles(hitAt, ScenarioFx.Particles.SNOW_HIT, 14, 0.25);
		}

		if (headshot) {
			if (headshotBlindnessSeconds > 0) {
				PotionEffects.apply(victim, PotionEffects.BLINDNESS, (int) (headshotBlindnessSeconds * TICKS_PER_SECOND), 0);
			}
			if (particles) {
				ScenarioFx.particles(hitAt, ScenarioFx.Particles.CRIT, 12, 0.3);
			}
			ActionBarHud.post(shooter, HUD_CHANNEL, 5, message("headshot"), 2);
			if (sounds) {
				ScenarioFx.playSound(shooter, UniversalSound.XP_PICKUP, 1f, 1.6f);
				ScenarioFx.playSound(victim, UniversalSound.BELL, 1f, 1.2f);
			}
		} else if (sounds) {
			ScenarioFx.playSound(shooter, UniversalSound.XP_PICKUP, 0.8f, 1.0f);
			ScenarioFx.playSound(victim, UniversalSound.SNOW_POP, 1f, 1f);
		}
	}

	@EventHandler
	public void onKill(UhcPlayerKillEvent event) {
		final Long hitAt = lastSnowballHit.remove(event.getKilled().getUuid());
		if (hitAt == null || System.currentTimeMillis() - hitAt > KILL_WINDOW_MILLIS) {
			return;
		}

		if (broadcastKills) {
			getGameManager().broadcastMessage(message("kill", "%victim%", event.getKilled().getName(), "%killer%", event.getKiller().getName()));
		}

		try {
			final Location where = event.getKilled().getPlayer().getLocation().add(0, 1, 0);
			ScenarioFx.fireworkBurst(where, ScenarioFx.fireworkEffect(FireworkEffect.Type.BALL, false, Color.WHITE, Color.AQUA));
			if (particles) {
				ScenarioFx.particles(where, ScenarioFx.Particles.SNOW, 30, 0.8);
			}
		} catch (UhcPlayerNotOnlineException ignored) {
			// Left with the kill, nothing to celebrate over
		}
	}

	private boolean isIceBall(Entity entity) {
		return iceBalls && WinterDrop.isIceBall(entity);
	}

	private Player shooterOf(Entity damager) {
		if (!(damager instanceof Snowball) && !isIceBall(damager)) {
			return null;
		}
		final ProjectileSource source = ((Projectile) damager).getShooter();
		return source instanceof Player ? (Player) source : null;
	}

	private boolean isPlaying(Player player) {
		return getPlayerManager().getUhcPlayer(player).isPlaying();
	}

	private int count(Player player) {
		int total = 0;
		for (ItemStack item : player.getInventory().getContents()) {
			if (item != null && (item.getType() == UniversalMaterial.SNOWBALL.getType() || (iceBalls && WinterDrop.isIceBallItem(item)))) {
				total += item.getAmount();
			}
		}
		return total;
	}
	private void giveRegenerated(Player player, int amount) {
		if (!iceBalls) {
			give(player, amount);
			return;
		}

		int made = regenerated.getOrDefault(player.getUniqueId(), 0);
		int ice = 0;
		for (int i = 0; i < amount; i++) {
			if (++made % iceBallEvery == 0) {
				ice++;
			}
		}
		regenerated.put(player.getUniqueId(), made);

		give(player, amount - ice);
		if (ice > 0) {
			player.getInventory().addItem(WinterDrop.iceBalls(ice));
			if (toldAboutIce.add(player.getUniqueId())) {
				player.sendMessage(message("ice-ball"));
			}
		}
	}

	// Whatever doesn't fit in the inventory is simply not given, a full inventory is the player's problem
	private void give(Player player, int amount) {
		if (amount > 0) {
			player.getInventory().addItem(UniversalMaterial.SNOWBALL.getStack(amount));
		}
	}

	private static final class PushWindow {
		private long until;
		private final long limit;

		private PushWindow(long until, long limit) {
			this.until = until;
			this.limit = limit;
		}
	}

}
