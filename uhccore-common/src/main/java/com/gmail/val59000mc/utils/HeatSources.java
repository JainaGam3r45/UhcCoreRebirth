package com.gmail.val59000mc.utils;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.data.Lightable;

import java.util.EnumSet;
import java.util.Set;

/**
 * Finds things that keep a player warm: fire, lava, magma, lit campfires and lit furnaces.
 * <p>
 * Materials are looked up by name because half of them don't exist on older servers. On 1.8 to 1.12 a burning furnace is
 * a block of its own (BURNING_FURNACE) and there are no campfires, so nothing here needs block data there. The
 * {@code Lightable} check is only reached on 1.13+ and sits in {@link LitCheck}, so 1.8 never has to load it.
 */
public final class HeatSources {

	private static final Set<Material> ALWAYS_HOT = EnumSet.noneOf(Material.class);
	private static final Set<Material> NEEDS_LIGHT = EnumSet.noneOf(Material.class);

	static {
		add(ALWAYS_HOT, "FIRE", "SOUL_FIRE", "LAVA", "STATIONARY_LAVA", "MAGMA_BLOCK", "MAGMA", "BURNING_FURNACE");
		add(NEEDS_LIGHT, "CAMPFIRE", "SOUL_CAMPFIRE", "FURNACE", "BLAST_FURNACE", "SMOKER");
	}

	private HeatSources() {
	}

	private static void add(Set<Material> into, String... names) {
		for (String name : names) {
			final Material material = Material.getMaterial(name);
			if (material != null) {
				into.add(material);
			}
		}
	}

	/**
	 * @param radius in blocks, around the player's feet
	 * @return true when a heat source is within the radius
	 */
	public static boolean isNear(Location center, int radius) {
		final World world = center.getWorld();
		if (world == null || radius < 0) {
			return false;
		}

		final int cx = center.getBlockX();
		final int cy = center.getBlockY();
		final int cz = center.getBlockZ();
		final int radiusSquared = radius * radius;

		for (int dx = -radius; dx <= radius; dx++) {
			for (int dz = -radius; dz <= radius; dz++) {
				// The chunk isn't loaded out at the edge of the world, and getBlockAt would load it just to find air
				if (!world.isChunkLoaded((cx + dx) >> 4, (cz + dz) >> 4)) {
					continue;
				}
				for (int dy = -radius; dy <= radius; dy++) {
					if (dx * dx + dy * dy + dz * dz > radiusSquared) {
						continue;
					}
					final Block block = world.getBlockAt(cx + dx, cy + dy, cz + dz);
					if (isHot(block)) {
						return true;
					}
				}
			}
		}
		return false;
	}

	private static boolean isHot(Block block) {
		final Material type = block.getType();
		if (ALWAYS_HOT.contains(type)) {
			return true;
		}
		return NEEDS_LIGHT.contains(type) && VersionUtils.isAtLeast(13) && LitCheck.isLit(block);
	}

	private static final class LitCheck {
		private static boolean isLit(Block block) {
			final Object data = block.getBlockData();
			return data instanceof Lightable && ((Lightable) data).isLit();
		}
	}

}
