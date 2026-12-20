package com.gmail.val59000mc.snowfall;

import com.gmail.val59000mc.utils.VersionUtils;
import org.bukkit.Particle;
import org.bukkit.entity.Player;

final class ParticleRenderer extends SnowRenderer {

	private static final int DUST_OPTIONS_SINCE = 13;
	private static final int DUST_CACHE = 32;

	private Particle flake;
	private Particle sparkle;
	private Particle dust;
	private Particle streak;
	private final boolean dustOptions;

	private final int[] cachedRgb = new int[DUST_CACHE];
	private final int[] cachedSize = new int[DUST_CACHE];
	private final Object[] cachedOptions = new Object[DUST_CACHE];
	private int cached;

	ParticleRenderer() {
		if (VersionUtils.isAtLeast(DUST_OPTIONS_SINCE)) {
			flake = find("SNOWFLAKE", "ITEM_SNOWBALL", "SNOWBALL");
		} else {
			flake = find("SNOW_SHOVEL", "SNOWBALL");
		}
		sparkle = find("END_ROD", "FIREWORK", "FIREWORKS_SPARK");
		streak = find("CLOUD");
		dust = find("DUST", "REDSTONE");
		dustOptions = VersionUtils.isAtLeast(DUST_OPTIONS_SINCE);
	}

	@Override
	void flake(Player player, double x, double y, double z, double vx, double vy, double vz) {
		if (flake == null) {
			return;
		}
		try {
			player.spawnParticle(flake, x, y, z, 0, vx, vy, vz, 1.0);
			tally(1);
		} catch (RuntimeException | LinkageError e) {
			flake = null;
			failed("flake", e);
		}
	}

	@Override
	void flurry(Player player, double x, double y, double z, int count, double spreadXZ, double spreadY) {
		if (flake == null) {
			return;
		}
		try {
			player.spawnParticle(flake, x, y, z, count, spreadXZ, spreadY, spreadXZ, 0.0);
			tally(count);
		} catch (RuntimeException | LinkageError e) {
			flake = null;
			failed("flake", e);
		}
	}

	@Override
	void sparkle(Player player, double x, double y, double z, double vy) {
		if (sparkle == null) {
			return;
		}
		try {
			player.spawnParticle(sparkle, x, y, z, 0, 0, vy, 0, 1.0);
			tally(1);
		} catch (RuntimeException | LinkageError e) {
			sparkle = null;
			failed("sparkle", e);
		}
	}

	@Override
	void light(Player player, double x, double y, double z, int rgb, double size) {
		if (dust == null) {
			return;
		}
		try {
			if (dustOptions) {
				ParticleDust.spawn(player, dust, x, y, z, optionsFor(rgb, size));
			} else {
				// Before 1.13 dust takes its colour from the offsets (0 to 1) when the count is 0. A zero red turns into 1, so never send one.
				final double red = Math.max(0.004, ((rgb >> 16) & 0xFF) / 255.0);
				final double green = ((rgb >> 8) & 0xFF) / 255.0;
				final double blue = (rgb & 0xFF) / 255.0;
				player.spawnParticle(dust, x, y, z, 0, red, green, blue, 1.0);
			}
			tally(1);
		} catch (RuntimeException | LinkageError e) {
			dust = null;
			failed("light", e);
		}
	}

	@Override
	void streak(Player player, double x, double y, double z, double vx, double vz) {
		if (streak == null) {
			return;
		}
		try {
			player.spawnParticle(streak, x, y, z, 0, vx, 0.0, vz, 1.0);
			tally(1);
		} catch (RuntimeException | LinkageError e) {
			streak = null;
			failed("streak", e);
		}
	}

	@Override
	String describe() {
		return "Particle API, flakes " + name(flake) + ", sparkles " + name(sparkle) + ", lights "
				+ (dust == null ? "none" : name(dust) + (dustOptions ? " with colours" : " by offset"));
	}

	private Object optionsFor(int rgb, double size) {
		final int sizeKey = (int) Math.round(size * 100);
		for (int i = 0; i < cached; i++) {
			if (cachedRgb[i] == rgb && cachedSize[i] == sizeKey) {
				return cachedOptions[i];
			}
		}
		final Object options = ParticleDust.options(rgb, size);
		if (cached < DUST_CACHE) {
			cachedRgb[cached] = rgb;
			cachedSize[cached] = sizeKey;
			cachedOptions[cached] = options;
			cached++;
		}
		return options;
	}

	private static String name(Particle particle) {
		return particle == null ? "none" : String.valueOf(particle);
	}

	private static Particle find(String... names) {
		for (String name : names) {
			try {
				return Particle.valueOf(name);
			} catch (IllegalArgumentException ignored) {
				// Renamed or not there yet on this version, try the next one
			}
		}
		return null;
	}

}
