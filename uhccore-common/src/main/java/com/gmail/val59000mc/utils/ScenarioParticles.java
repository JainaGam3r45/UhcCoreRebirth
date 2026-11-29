package com.gmail.val59000mc.utils;

import org.bukkit.Location;
import org.bukkit.Particle;

import java.util.EnumMap;
import java.util.Map;

/**
 * The {@code Particle} half of {@link ScenarioFx}. It is its own class because {@code Particle} doesn't exist on 1.8:
 * nothing here may be loaded there.
 */
final class ScenarioParticles {

	private static final Map<ScenarioFx.Particles, Particle> RESOLVED = new EnumMap<>(ScenarioFx.Particles.class);

	private ScenarioParticles() {
	}

	/**
	 * @return false when none of the names exists or the particle can't be spawned like this
	 */
	static boolean spawn(Location location, ScenarioFx.Particles type, String[] names, int count, double spread) {
		Particle particle = RESOLVED.get(type);
		if (particle == null) {
			particle = resolve(names);
			if (particle == null) {
				return false;
			}
			RESOLVED.put(type, particle);
		}

		try {
			location.getWorld().spawnParticle(particle, location, count, spread, spread, spread, 0.0);
			return true;
		} catch (IllegalArgumentException e) {
			// Particles that need extra data (blocks, items, dust) get here
			return false;
		}
	}

	private static Particle resolve(String[] names) {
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
