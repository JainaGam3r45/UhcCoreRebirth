package com.gmail.val59000mc.snowfall;

import org.bukkit.Color;
import org.bukkit.Particle;
import org.bukkit.entity.Player;

// Keep DustOptions out of classes that load before 1.13.
final class ParticleDust {

	private ParticleDust() {
	}

	static Object options(int rgb, double size) {
		return new Particle.DustOptions(Color.fromRGB(rgb), (float) size);
	}

	static void spawn(Player player, Particle dust, double x, double y, double z, Object options) {
		player.spawnParticle(dust, x, y, z, 1, 0, 0, 0, 0.0, (Particle.DustOptions) options);
	}

}
