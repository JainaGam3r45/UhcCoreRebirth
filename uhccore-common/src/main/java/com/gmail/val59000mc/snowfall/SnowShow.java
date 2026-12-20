package com.gmail.val59000mc.snowfall;

import org.bukkit.World;
import org.bukkit.entity.Player;

abstract class SnowShow {

	final Player player;
	final SnowRenderer renderer;
	private final World world;
	private int age;

	SnowShow(Player player, SnowRenderer renderer) {
		this.player = player;
		this.renderer = renderer;
		this.world = player.getWorld();
	}

	abstract int duration();

	abstract void draw(int age);

	final boolean advance() {
		// After a teleport to another world the coordinates mean nothing, and the player isn't there to see it anyway
		if (!player.isOnline() || player.getWorld() != world) {
			return false;
		}
		draw(age++);
		return age < duration();
	}

	final boolean isOf(Player other) {
		return player.getUniqueId().equals(other.getUniqueId());
	}

}
