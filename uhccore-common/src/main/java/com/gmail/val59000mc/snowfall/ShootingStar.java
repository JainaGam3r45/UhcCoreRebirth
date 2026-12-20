package com.gmail.val59000mc.snowfall;

import com.gmail.val59000mc.utils.ScenarioFx;
import com.gmail.val59000mc.utils.UniversalSound;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.concurrent.ThreadLocalRandom;

// Lock the path to the initial yaw so turning never drags the star along.
final class ShootingStar extends SnowShow {

	private static final int DURATION = 30;
	private static final double HALF_SPAN = 14;
	private static final double DISTANCE = 20;
	private static final double HEIGHT = 10;
	private static final double DROP = 5;
	private static final double ARC = 1.5;
	private static final int TAIL_SAMPLES = 3;
	private static final double HEAD_SIZE = 1.7;
	private static final double TAIL_SHRINK = 0.35;
	private static final int GOLD = 0xFFC828;
	private static final int PALE_GOLD = 0xFFF0A0;
	private static final float CHIME_VOLUME = 0.5f;
	private static final float CHIME_PITCH = 2.0f;

	private static final double TWO_PI = Math.PI * 2;

	private final SnowfallSettings settings;
	private final double centerX;
	private final double centerZ;
	private final double baseY;
	private final double dirX;
	private final double dirZ;

	ShootingStar(Player player, SnowRenderer renderer, SnowfallSettings settings) {
		super(player, renderer);
		this.settings = settings;

		final Location at = player.getEyeLocation();
		final double yaw = Math.toRadians(at.getYaw());
		final double side = ThreadLocalRandom.current().nextBoolean() ? 1 : -1;
		dirX = Math.cos(yaw) * side;
		dirZ = Math.sin(yaw) * side;
		centerX = at.getX() - Math.sin(yaw) * DISTANCE;
		centerZ = at.getZ() + Math.cos(yaw) * DISTANCE;
		baseY = at.getY() + HEIGHT;
	}

	@Override
	int duration() {
		return DURATION;
	}

	@Override
	void draw(int age) {
		if (age == 0 && settings.starSound) {
			ScenarioFx.playSound(player, UniversalSound.CHIME, CHIME_VOLUME, CHIME_PITCH);
		}

		final double step = 1.0 / (DURATION - 1);
		final double s = age * step;
		final ThreadLocalRandom random = ThreadLocalRandom.current();

		renderer.sparkle(player, xAt(s), yAt(s), zAt(s), 0.0);
		final double behind = Math.max(0, s - step * 0.5);
		if (renderer.simple()) {
			renderer.sparkle(player, xAt(behind), yAt(behind), zAt(behind), 0.0);
		} else {
			// A second rod a hair off the first makes the head look bigger from 20 blocks away
			renderer.sparkle(player, xAt(s) + random.nextDouble() * 0.2 - 0.1, yAt(s) + 0.1, zAt(s), 0.0);
			if ((age & 1) == 0) {
				renderer.sparkle(player, xAt(behind), yAt(behind), zAt(behind), 0.0);
			}
			for (int i = 0; i < TAIL_SAMPLES; i++) {
				final double at = s - step * i / TAIL_SAMPLES;
				if (at < 0) {
					break;
				}
				renderer.light(player, xAt(at), yAt(at), zAt(at), i == 0 ? PALE_GOLD : GOLD, HEAD_SIZE - TAIL_SHRINK * i);
			}
		}

		if (age == DURATION - 1) {
			burst(s);
		}
	}

	private void burst(double s) {
		final double x = xAt(s);
		final double y = yAt(s);
		final double z = zAt(s);
		for (int i = 0; i < 6; i++) {
			final double a = TWO_PI * i / 6;
			final double offset = Math.cos(a) * 0.8;
			renderer.sparkle(player, x + dirX * offset, y + Math.sin(a) * 0.8, z + dirZ * offset, 0.0);
		}
	}

	private double xAt(double s) {
		return centerX + dirX * (s * 2 - 1) * HALF_SPAN;
	}

	private double zAt(double s) {
		return centerZ + dirZ * (s * 2 - 1) * HALF_SPAN;
	}

	private double yAt(double s) {
		return baseY - DROP * s + ARC * Math.sin(Math.PI * s);
	}

}
