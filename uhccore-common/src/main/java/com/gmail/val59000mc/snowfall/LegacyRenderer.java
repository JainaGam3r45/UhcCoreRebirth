package com.gmail.val59000mc.snowfall;

import org.bukkit.Effect;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Method;
import java.util.logging.Logger;

// The 1.8 per-player overload is gone from the API we compile against.
final class LegacyRenderer extends SnowRenderer {

	private static final Logger LOGGER = Logger.getLogger(LegacyRenderer.class.getCanonicalName());

	private static final int RADIUS = 48;

	private final MethodHandle playEffect;
	private final Location scratch = new Location(null, 0, 0, 0);

	private Effect flake;
	private Effect sparkle;
	private Effect dust;
	private Effect streak;

	LegacyRenderer() {
		flake = find("SNOW_SHOVEL", "SNOWBALL_BREAK");
		sparkle = find("FIREWORKS_SPARK");
		dust = find("COLOURED_DUST");
		streak = find("CLOUD");
		playEffect = findPlayEffect();
	}

	@Override
	void flake(Player player, double x, double y, double z, double vx, double vy, double vz) {
		if (flake == null) {
			return;
		}
		try {
			send(player, flake, x, y, z, (float) vx, (float) vy, (float) vz, 1.0f, 0);
			tally(1);
		} catch (Throwable e) {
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
			send(player, flake, x, y, z, (float) spreadXZ, (float) spreadY, (float) spreadXZ, 0.0f, count);
			tally(count);
		} catch (Throwable e) {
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
			send(player, sparkle, x, y, z, 0.0f, (float) vy, 0.0f, 1.0f, 0);
			tally(1);
		} catch (Throwable e) {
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
			// Dust is coloured by its offsets (0 to 1) when the count is 0, and a zero red turns into 1.
			final float red = (float) Math.max(0.004, ((rgb >> 16) & 0xFF) / 255.0);
			send(player, dust, x, y, z, red, ((rgb >> 8) & 0xFF) / 255.0f, (rgb & 0xFF) / 255.0f, 1.0f, 0);
			tally(1);
		} catch (Throwable e) {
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
			send(player, streak, x, y, z, (float) vx, 0.0f, (float) vz, 1.0f, 0);
			tally(1);
		} catch (Throwable e) {
			streak = null;
			failed("streak", e);
		}
	}

	@Override
	boolean simple() {
		return true;
	}

	@Override
	String describe() {
		return "Effect API (1.8), flakes " + flake + ", sparkles " + sparkle + ", lights " + dust
				+ (playEffect == null ? ", no Spigot playEffect: one flake per packet, no wind" : "");
	}

	private void send(Player player, Effect effect, double x, double y, double z,
			float offsetX, float offsetY, float offsetZ, float speed, int count) throws Throwable {
		scratch.setWorld(player.getWorld());
		scratch.setX(x);
		scratch.setY(y);
		scratch.setZ(z);
		if (playEffect != null) {
			playEffect.invokeExact(player.spigot(), scratch, effect, 0, 0, offsetX, offsetY, offsetZ, speed, count, RADIUS);
		} else {
			player.playEffect(scratch, effect, 0);
		}
	}

	private static MethodHandle findPlayEffect() {
		try {
			final Method method = Player.Spigot.class.getMethod("playEffect", Location.class, Effect.class,
					int.class, int.class, float.class, float.class, float.class, float.class, int.class, int.class);
			return MethodHandles.lookup().unreflect(method);
		} catch (ReflectiveOperationException | RuntimeException e) {
			LOGGER.warning("This server has no Player.Spigot#playEffect, snow will be simpler: " + e);
			return null;
		}
	}

	private static Effect find(String... names) {
		for (String name : names) {
			try {
				return Effect.valueOf(name);
			} catch (IllegalArgumentException ignored) {
				// Not on this server, try the next one
			}
		}
		return null;
	}

}
