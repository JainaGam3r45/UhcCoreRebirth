package com.gmail.val59000mc.snowfall;

import java.util.Random;

final class SnowfallWind {

	private static final double FRONT_PERIOD = 96.0;
	private static final double RAMP_SECONDS = 1.5;

	private final Random random = new Random();
	private SnowfallSettings settings;

	private boolean gustLive;
	private int gustId;
	private double gustStart;
	private double gustSeconds;
	private double gustDirX = 1;
	private double gustDirZ;
	private double nextGust;

	double windX;
	double windZ;
	double gust;

	SnowfallWind(SnowfallSettings settings, double nowSeconds) {
		configure(settings, nowSeconds);
	}

	void configure(SnowfallSettings settings, double nowSeconds) {
		this.settings = settings;
		gustLive = false;
		nextGust = nowSeconds + randomBetween(0, settings.gustIntervalMax);
	}

	void tick(double nowSeconds) {
		if (!settings.gusts) {
			gustLive = false;
			return;
		}
		if (gustLive) {
			final double endsAt = gustStart + FRONT_PERIOD / settings.gustFrontSpeed + gustSeconds;
			if (nowSeconds >= endsAt) {
				gustLive = false;
				nextGust = nowSeconds + randomBetween(settings.gustIntervalMin, settings.gustIntervalMax);
			}
		} else if (nowSeconds >= nextGust) {
			startGust(nowSeconds);
		}
	}

	void startGust(double nowSeconds) {
		final double angle = random.nextDouble() * Math.PI * 2;
		gustDirX = Math.cos(angle);
		gustDirZ = Math.sin(angle);
		gustStart = nowSeconds;
		gustSeconds = randomBetween(settings.gustSecondsMin, settings.gustSecondsMax);
		gustId++;
		gustLive = true;
	}

	boolean isGusting() {
		return gustLive;
	}

	int gustId() {
		return gustId;
	}

	void sample(double x, double z, double nowSeconds) {
		if (!settings.windEnabled) {
			windX = 0;
			windZ = 0;
			gust = 0;
			return;
		}

		// The base direction wanders over a few minutes, the strength breathes faster
		final double angle = 0.6 + 1.1 * Math.sin(nowSeconds * 0.021 + x * 0.0043 + z * 0.0031);
		final double strength = settings.windStrength
				* (0.75 + 0.25 * Math.sin(nowSeconds * 0.37 + x * 0.011) + 0.15 * Math.sin(nowSeconds * 0.91 + z * 0.017));
		double wx = Math.cos(angle) * strength;
		double wz = Math.sin(angle) * strength;

		double depth = 0;
		if (gustLive) {
			final double along = x * gustDirX + z * gustDirZ;
			final double phase = along - FRONT_PERIOD * Math.floor(along / FRONT_PERIOD);
			final double since = nowSeconds - (gustStart + phase / settings.gustFrontSpeed);
			if (since > 0 && since < gustSeconds) {
				depth = Math.min(smooth(since / RAMP_SECONDS), smooth((gustSeconds - since) / RAMP_SECONDS));
			}
		}
		if (depth > 0) {
			final double push = settings.windStrength * settings.gustStrength;
			wx = wx * (1 - depth) + gustDirX * push * depth;
			wz = wz * (1 - depth) + gustDirZ * push * depth;
		}

		windX = wx;
		windZ = wz;
		gust = depth;
	}

	private double randomBetween(double min, double max) {
		return min + random.nextDouble() * (max - min);
	}

	private static double smooth(double t) {
		final double c = t < 0 ? 0 : (t > 1 ? 1 : t);
		return c * c * (3 - 2 * c);
	}

}
