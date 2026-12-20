package com.gmail.val59000mc.snowfall;

import com.gmail.val59000mc.snowfall.SnowfallManager.Profile;
import com.gmail.val59000mc.utils.ScenarioFx;
import com.gmail.val59000mc.utils.UniversalSound;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;

import java.util.concurrent.ThreadLocalRandom;

// The client owns each flake after spawn. Wind only affects new flakes.
final class SnowfallEmitter {

	private static final double TWO_PI = Math.PI * 2;
	private static final double CLEARANCE = 1.5;
	private static final int ATTEMPTS = 3;
	private static final double RECOVER_PER_UPDATE = 0.02;
	private static final double EDGE_FADE_FROM = 0.6;

	private static final int COLD_BLUE = 0xA8D8FF;
	private static final int DAWN_GOLD = 0xFFD24A;

	private final SnowfallManager manager;
	private final SnowColumns columns = new SnowColumns();
	private final Location scratch = new Location(null, 0, 0, 0);

	private SnowfallSettings settings;
	private SnowRenderer renderer;
	private SnowfallWind wind;
	private SnowfallSettings.Preset preset;

	private double pickX;
	private double pickY;
	private double pickZ;
	private int sent;
	private int packetCap;

	SnowfallEmitter(SnowfallManager manager, SnowfallSettings settings, SnowRenderer renderer, SnowfallWind wind) {
		this.manager = manager;
		configure(settings, renderer, wind);
	}

	void configure(SnowfallSettings settings, SnowRenderer renderer, SnowfallWind wind) {
		this.settings = settings;
		this.renderer = renderer;
		this.wind = wind;
		columns.clear();
	}

	static final int DREW = 0;
	static final int OFF = 1;
	static final int NOWHERE = 2;
	static final int COVERED = 3;
	static final int QUIET = 4;

	boolean update(PlayerSnow state, long tick, double nowSeconds) {
		final Player player = state.player;
		preset = manager.preset();
		if (!state.isEligible() || !player.isOnline() || player.isDead()) {
			state.lastResult = OFF;
			return false;
		}

		final World world = player.getWorld();
		final Location at = player.getLocation(scratch);
		final Profile profile = manager.classify(world, at);
		state.lastProfile = profile;
		if (profile == Profile.NONE) {
			state.density = -1;
			state.lastResult = NOWHERE;
			return false;
		}

		double target = manager.densityOf(profile);
		final boolean fighting = tick < state.combatUntilTick;
		if (fighting) {
			target = Math.min(target, settings.combatDensity);
		}
		if (state.density < 0 || target < state.density) {
			state.density = target;
		} else {
			state.density = Math.min(target, state.density + RECOVER_PER_UPDATE);
		}
		final double density = state.density * manager.densityFactor();
		if (density < 0.01) {
			state.lastResult = QUIET;
			return false;
		}

		final double eyeY = at.getY() + 1.6;
		final boolean inBox = profile == Profile.LOBBY && manager.isInLobbyBox(world, at);
		final int surface = columns.surface(world, at.getBlockX(), at.getBlockZ(), tick);
		if (!inBox && (surface == SnowColumns.UNKNOWN || at.getBlockY() < surface - 2)) {
			state.lastResult = COVERED;
			return false;
		}
		final double low = eyeY - CLEARANCE;
		final double centerX = at.getX();
		final double centerZ = at.getZ();

		final double night = nightFactor(world);
		final double golden = settings.dayNight ? goldenFactor(world) : 0;
		wind.sample(centerX, centerZ, nowSeconds);
		final double gust = wind.gust;

		final ThreadLocalRandom random = ThreadLocalRandom.current();
		final double seconds = 1.0 / settings.updatesPerSecond;
		sent = 0;
		packetCap = settings.maxPacketsPerUpdate;

		final double expected = settings.packetsPerUpdate * density
				* (1 + (settings.gustDensity - 1) * gust)
				* (1 + (settings.nightDensity - 1) * night);
		state.carry += expected;
		int packets = (int) state.carry;
		state.carry -= packets;
		if (packets > packetCap) {
			packets = packetCap;
			state.carry = 0;
		}

		final double nearShare = fighting ? 0 : Math.min(1, settings.nearShare * preset.near);
		final double nearMin = (profile == Profile.LOBBY || profile == Profile.OTHER) ? settings.nearMin : settings.nearMinInGame;
		final double outer = Math.min(settings.curtainMax, settings.radius);

		for (int i = 0; i < packets; i++) {
			if (random.nextDouble() < nearShare) {
				if (pick(world, centerX, centerZ, low, nearMin, settings.nearMax, 0, 0, tick, random)) {
					flake(player, nowSeconds);
					sent++;
				}
			} else if (pick(world, centerX, centerZ, low, settings.curtainMin, outer, outer, settings.curtainSpread * 1.5, tick, random)) {
				renderer.flurry(player, pickX, pickY, pickZ, settings.particlesPerPacket, settings.curtainSpread, settings.curtainSpread * 0.8);
				sent++;
			}
		}

		if (settings.sparkle) {
			sparkles(player, world, centerX, centerZ, low, density, night, golden, seconds, tick, random);
			lights(player, world, centerX, centerZ, low, density, night, seconds, tick, random);
		}
		if (gust > 0.3) {
			streaks(player, world, centerX, centerZ, eyeY, density, gust, seconds, tick, nowSeconds, random);
		}
		if (gust > 0.25 && settings.windSound && wind.gustId() != state.soundedGust) {
			state.soundedGust = wind.gustId();
			ScenarioFx.playSound(player, UniversalSound.WIND_GUST, settings.windSoundVolume, 0.7f);
		}

		state.lastResult = sent > 0 ? DREW : QUIET;
		return sent > 0;
	}

	private void flake(Player player, double nowSeconds) {
		wind.sample(pickX, pickZ, nowSeconds);
		// A phase taken from the flake's own position, so it is the same on every update and neighbours swing out of step
		final int hash = (int) (pickX * 3) * 73856093 ^ (int) (pickY * 3) * 19349663 ^ (int) (pickZ * 3) * 83492791;
		final double phase = (hash & 1023) / 1024.0 * TWO_PI;
		final double swing = nowSeconds / settings.flakeSwaySeconds * TWO_PI + phase;
		final double vx = wind.windX + settings.flakeSway * Math.sin(swing);
		final double vz = wind.windZ + settings.flakeSway * Math.cos(swing);
		renderer.flake(player, pickX, pickY, pickZ, vx, settings.flakeLift, vz);
	}

	private void sparkles(Player player, World world, double cx, double cz, double low, double density,
			double night, double golden, double seconds, long tick, ThreadLocalRandom random) {
		final double rate = settings.sparklesPerSecond * preset.sparkle * density
				* (1 + (settings.nightSparkles - 1) * night) * (1 + golden);
		if (sent >= packetCap || random.nextDouble() >= rate * seconds) {
			return;
		}
		if (!pick(world, cx, cz, low, 2.0, 11.0, 0, 0, tick, random)) {
			return;
		}
		if (night > 0.5 && random.nextDouble() < 0.5) {
			renderer.light(player, pickX, pickY, pickZ, COLD_BLUE, 0.5 * preset.lightSize);
		} else if (golden > 0 && random.nextDouble() < golden * 0.7) {
			renderer.light(player, pickX, pickY, pickZ, DAWN_GOLD, 0.6 * preset.lightSize);
		} else {
			renderer.sparkle(player, pickX, pickY, pickZ, 0.01);
		}
		sent++;
	}

	private void lights(Player player, World world, double cx, double cz, double low, double density,
			double night, double seconds, long tick, ThreadLocalRandom random) {
		final double rate = settings.lightsPerSecond * preset.lights * density * (0.6 + 0.9 * night);
		if (sent >= packetCap || random.nextDouble() >= rate * seconds) {
			return;
		}
		if (!pick(world, cx, cz, low, 2.5, 9.0, 0, 0, tick, random)) {
			return;
		}
		final int rgb = settings.festiveColors[random.nextInt(settings.festiveColors.length)];
		renderer.light(player, pickX, pickY, pickZ, rgb, settings.lightSize * preset.lightSize * (1 + 0.3 * night));
		sent++;
	}

	private void streaks(Player player, World world, double cx, double cz, double eyeY, double density,
			double gust, double seconds, long tick, double nowSeconds, ThreadLocalRandom random) {
		final double rate = settings.streaksPerSecond * density * gust;
		if (sent >= packetCap || random.nextDouble() >= rate * seconds) {
			return;
		}
		final double r = 2 + random.nextDouble() * 12;
		final double angle = random.nextDouble() * TWO_PI;
		final double x = cx + Math.cos(angle) * r;
		final double z = cz + Math.sin(angle) * r;
		final int surface = columns.surface(world, floor(x), floor(z), tick);
		if (surface == SnowColumns.UNKNOWN) {
			return;
		}
		final double y = surface + 1.1;
		if (y < eyeY - 5 || y > eyeY + 2) {
			return;
		}
		wind.sample(x, z, nowSeconds);
		renderer.streak(player, x, y, z, wind.windX * 1.6, wind.windZ * 1.6);
		sent++;
	}

	private boolean pick(World world, double cx, double cz, double low, double minR, double maxR,
			double fadeFrom, double headroom, long tick, ThreadLocalRandom random) {
		for (int attempt = 0; attempt < ATTEMPTS; attempt++) {
			// Square root of a uniform number between the squares: the same flakes per square block at every distance
			final double r = Math.sqrt(minR * minR + random.nextDouble() * (maxR * maxR - minR * minR));
			if (fadeFrom > 0) {
				final double edge = (r / fadeFrom - EDGE_FADE_FROM) / (1 - EDGE_FADE_FROM);
				if (edge > 0 && random.nextDouble() < edge * 0.85) {
					continue;
				}
			}
			final double angle = random.nextDouble() * TWO_PI;
			final double x = cx + Math.cos(angle) * r;
			final double z = cz + Math.sin(angle) * r;
			final double u = random.nextDouble();
			final int blockX = floor(x);
			final int blockZ = floor(z);
			final int surface = columns.surface(world, blockX, blockZ, tick);
			if (surface == SnowColumns.UNKNOWN) {
				continue;
			}
			// Outside the glass, let flakes fall past the windows at eye level.
			final double base = manager.hasLobbyRoof(world, blockX, blockZ)
					? Math.max(low, manager.lobbyRoofY() + CLEARANCE + headroom) : low;
			final double y = base + settings.height * u * u;
			if (y < surface + CLEARANCE + headroom) {
				continue;
			}
			pickX = x;
			pickY = y;
			pickZ = z;
			return true;
		}
		return false;
	}

	private double nightFactor(World world) {
		if (!settings.dayNight) {
			return 0;
		}
		final long time = world.getTime();
		if (time < 12000) {
			return 0;
		}
		if (time < 13500) {
			return (time - 12000) / 1500.0;
		}
		if (time < 22500) {
			return 1;
		}
		return 1 - (time - 22500) / 1500.0;
	}

	private double goldenFactor(World world) {
		final long time = world.getTime();
		final double dusk = 1 - Math.abs(time - 12600) / 1200.0;
		// Sunrise straddles midnight of the clock: 23000 to 1000
		final double dawn = 1 - Math.abs(time > 12000 ? time - 24000 : time) / 1000.0;
		return Math.max(0, Math.max(dusk, dawn));
	}

	private static int floor(double value) {
		final int truncated = (int) value;
		return value < truncated ? truncated - 1 : truncated;
	}

}
