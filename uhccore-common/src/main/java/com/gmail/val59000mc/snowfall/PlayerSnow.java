package com.gmail.val59000mc.snowfall;

import org.bukkit.entity.Player;

import java.util.UUID;

final class PlayerSnow {

	final UUID id;
	final Player player;
	final int slot;

	boolean enabled;
	boolean permitted = true;

	double density = -1;
	// Fraction of a packet not sent yet, so a density of 1.4 packets per update averages out instead of rounding
	double carry;
	long combatUntilTick;
	int soundedGust;
	long lastEmitTick = Long.MIN_VALUE / 2;
	long nextStarTick;
	long busyUntilTick;
	long welcomeAtTick;
	int lastResult = SnowfallEmitter.OFF;
	SnowfallManager.Profile lastProfile = SnowfallManager.Profile.NONE;

	PlayerSnow(Player player, int slot) {
		this.id = player.getUniqueId();
		this.player = player;
		this.slot = slot;
	}

	boolean isEligible() {
		return enabled && permitted;
	}

}
