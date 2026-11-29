package com.gmail.val59000mc.utils;

import com.gmail.val59000mc.UhcCore;
import com.gmail.val59000mc.bridge.VersionBridgeProvider;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.Effect;
import org.bukkit.FireworkEffect;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Firework;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.inventory.meta.FireworkMeta;
import org.bukkit.metadata.FixedMetadataValue;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import java.util.logging.Logger;

/**
 * Particles, fireworks, lightning, sounds and titles for the scenarios, written once so each scenario doesn't carry
 * its own version checks.
 * <p>
 * Everything here is cosmetic, so nothing throws: an effect the server can't do is skipped, and a particle that fails
 * once is switched off for the rest of the run with a single warning. Particles come from two APIs. The {@code Particle}
 * enum only exists from 1.9 and has been renamed several times since, so it lives in {@link ScenarioParticles} and is
 * never touched on 1.8, where the old {@code Effect} API does the job one particle at a time.
 */
public final class ScenarioFx {

	private static final Logger LOGGER = Logger.getLogger(ScenarioFx.class.getCanonicalName());

	/**
	 * What a scenario asks for, by meaning. Each one maps to the names it has had across versions.
	 */
	public enum Particles {
		SNOW, SNOW_HIT, SPARKLE, HAPPY, CRIT, CLOUD
	}

	// Particle enum names, newest first. SNOWFLAKE came in 1.17, ITEM_SNOWBALL replaced SNOWBALL in 1.20.5, FIREWORK replaced FIREWORKS_SPARK in 1.20.5.
	// 26.4 is said to drop item_snowball, SNOWFLAKE keeps the hit looking like snow if that really happens.
	private static final Map<Particles, String[]> PARTICLE_NAMES = new EnumMap<>(Particles.class);
	// Effect enum names of 1.8. From 1.9 on the Effect enum no longer has most of these.
	private static final Map<Particles, String> EFFECT_NAMES = new EnumMap<>(Particles.class);

	static {
		PARTICLE_NAMES.put(Particles.SNOW, new String[]{"SNOWFLAKE", "SNOW_SHOVEL", "CLOUD"});
		PARTICLE_NAMES.put(Particles.SNOW_HIT, new String[]{"ITEM_SNOWBALL", "SNOWBALL", "SNOWFLAKE", "CLOUD"});
		PARTICLE_NAMES.put(Particles.SPARKLE, new String[]{"FIREWORK", "FIREWORKS_SPARK"});
		PARTICLE_NAMES.put(Particles.HAPPY, new String[]{"HAPPY_VILLAGER", "VILLAGER_HAPPY"});
		PARTICLE_NAMES.put(Particles.CRIT, new String[]{"CRIT"});
		PARTICLE_NAMES.put(Particles.CLOUD, new String[]{"CLOUD"});

		EFFECT_NAMES.put(Particles.SNOW, "SNOW_SHOVEL");
		EFFECT_NAMES.put(Particles.SNOW_HIT, "SNOWBALL_BREAK");
		EFFECT_NAMES.put(Particles.SPARKLE, "FIREWORKS_SPARK");
		EFFECT_NAMES.put(Particles.HAPPY, "HAPPY_VILLAGER");
		EFFECT_NAMES.put(Particles.CRIT, "CRIT");
		EFFECT_NAMES.put(Particles.CLOUD, "CLOUD");
	}

	// Effect#playEffect shows one particle per call, a handful is all the old API gets before it costs more than it's worth.
	private static final int LEGACY_MAX_PARTICLES = 10;

	private static final String FIREWORK_META = "uhccore_fx_firework";
	private static final Set<Particles> BROKEN = EnumSet.noneOf(Particles.class);
	private static final Map<Particles, Effect> EFFECTS = new EnumMap<>(Particles.class);
	private static boolean guardRegistered;

	private ScenarioFx() {
	}

	/**
	 * @return true when the server has boss bars (1.9+), see {@link ScenarioBar}
	 */
	public static boolean supportsBossBars() {
		return VersionUtils.isAtLeast(9);
	}

	/**
	 * Spawns particles around a location, seen by the players nearby.
	 * @param count how many, the 1.8 API caps it at a few
	 * @param spread how far from the location they scatter, in blocks
	 */
	public static void particles(Location location, Particles type, int count, double spread) {
		if (location.getWorld() == null || count <= 0 || BROKEN.contains(type)) {
			return;
		}

		try {
			if (VersionUtils.isAtLeast(9)) {
				if (!ScenarioParticles.spawn(location, type, PARTICLE_NAMES.get(type), count, spread)) {
					markBroken(type, "none of " + String.join(", ", PARTICLE_NAMES.get(type)) + " exists or works on this server");
				}
			} else if (!legacyEffects(location, type, count, spread)) {
				markBroken(type, EFFECT_NAMES.get(type) + " doesn't exist on this server");
			}
		} catch (RuntimeException | LinkageError e) {
			markBroken(type, e.toString());
		}
	}

	private static boolean legacyEffects(Location location, Particles type, int count, double spread) {
		Effect effect = EFFECTS.get(type);
		if (effect == null) {
			try {
				effect = Effect.valueOf(EFFECT_NAMES.get(type));
			} catch (IllegalArgumentException e) {
				return false;
			}
			EFFECTS.put(type, effect);
		}

		final World world = location.getWorld();
		final ThreadLocalRandom random = ThreadLocalRandom.current();
		for (int i = 0; i < Math.min(count, LEGACY_MAX_PARTICLES); i++) {
			final Location at = location.clone().add(
					(random.nextDouble() - 0.5) * 2 * spread,
					(random.nextDouble() - 0.5) * 2 * spread,
					(random.nextDouble() - 0.5) * 2 * spread);
			world.playEffect(at, effect, 0);
		}
		return true;
	}

	private static void markBroken(Particles type, String reason) {
		if (BROKEN.add(type)) {
			LOGGER.warning("The " + type + " particle effect is switched off, " + reason);
		}
	}

	public static FireworkEffect fireworkEffect(FireworkEffect.Type type, boolean flicker, Color... colors) {
		return FireworkEffect.builder().with(type).flicker(flicker).trail(true).withColor(colors).build();
	}

	/**
	 * Launches a firework that can't hurt anyone. Fireworks with a star explosion damage everything around them in
	 * vanilla (a detonated one took 6 health off a player on 26.3), and a celebration over somebody's head isn't
	 * supposed to be an attack. See {@link #registerFireworkGuard()}.
	 *
	 * @param power how long the rocket flies, 0 bursts right where it is
	 */
	public static Firework firework(Location location, int power, FireworkEffect effect) {
		registerFireworkGuard();

		final Firework firework = location.getWorld().spawn(location, Firework.class);
		firework.setMetadata(FIREWORK_META, new FixedMetadataValue(UhcCore.getPlugin(), true));
		final FireworkMeta meta = firework.getFireworkMeta();
		meta.addEffect(effect);
		meta.setPower(power);
		firework.setFireworkMeta(meta);
		return firework;
	}

	public static void fireworkBurst(Location location, FireworkEffect effect) {
		firework(location, 0, effect).detonate();
	}

	public static void lightningEffect(Location location) {
		location.getWorld().strikeLightningEffect(location);
	}

	private static synchronized void registerFireworkGuard() {
		if (!guardRegistered) {
			guardRegistered = true;
			Bukkit.getPluginManager().registerEvents(new FireworkGuard(), UhcCore.getPlugin());
		}
	}

	public static boolean isFxFirework(Entity entity) {
		return entity instanceof Firework && entity.hasMetadata(FIREWORK_META);
	}

	/**
	 * Plays a sound to one player. Nothing happens when this server version doesn't have it.
	 */
	public static void playSound(Player player, UniversalSound sound, float volume, float pitch) {
		try {
			player.playSound(player.getLocation(), sound.getSound(), volume, pitch);
		} catch (IllegalArgumentException ignored) {
			// No such sound on this version, it's only decoration
		}
	}

	public static void playSoundAt(Location location, UniversalSound sound, float volume, float pitch) {
		try {
			location.getWorld().playSound(location, sound.getSound(), volume, pitch);
		} catch (IllegalArgumentException ignored) {
			// No such sound on this version, it's only decoration
		}
	}

	/**
	 * Sends a title. Servers without a title API get the two lines in chat instead.
	 */
	public static void title(Player player, String title, String subtitle, int fadeInTicks, int stayTicks, int fadeOutTicks) {
		if (!VersionBridgeProvider.getBridge().sendTitle(player, title, subtitle, fadeInTicks, stayTicks, fadeOutTicks)) {
			player.sendMessage(title);
			if (!subtitle.isEmpty()) {
				player.sendMessage(subtitle);
			}
		}
	}

	public static void actionBar(Player player, String message) {
		VersionBridgeProvider.getBridge().sendActionBar(player, message);
	}

	private static final class FireworkGuard implements Listener {
		@EventHandler(priority = EventPriority.HIGHEST)
		public void onDamage(EntityDamageByEntityEvent event) {
			if (isFxFirework(event.getDamager())) {
				event.setCancelled(true);
			}
		}
	}

}
