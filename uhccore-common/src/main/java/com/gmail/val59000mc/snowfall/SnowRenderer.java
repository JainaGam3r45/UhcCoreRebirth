package com.gmail.val59000mc.snowfall;

import org.bukkit.entity.Player;

import java.util.HashSet;
import java.util.Set;
import java.util.logging.Logger;

// Send to one player at a time. Nearby players can have different snow settings.
abstract class SnowRenderer {

	private static final Logger LOGGER = Logger.getLogger(SnowRenderer.class.getCanonicalName());

	private final Set<String> switchedOff = new HashSet<>();
	private long packets;
	private long particles;

	abstract void flake(Player player, double x, double y, double z, double vx, double vy, double vz);

	abstract void flurry(Player player, double x, double y, double z, int count, double spreadXZ, double spreadY);

	abstract void sparkle(Player player, double x, double y, double z, double vy);

	abstract void light(Player player, double x, double y, double z, int rgb, double size);

	abstract void streak(Player player, double x, double y, double z, double vx, double vz);

	abstract String describe();

	boolean simple() {
		return false;
	}

	final long packets() {
		return packets;
	}

	final long particles() {
		return particles;
	}

	final void tally(int particleCount) {
		packets++;
		particles += particleCount;
	}

	final void failed(String role, Throwable cause) {
		if (switchedOff.add(role)) {
			LOGGER.warning("Snowfall effect '" + role + "' is switched off on this server: " + cause);
		}
	}

}
