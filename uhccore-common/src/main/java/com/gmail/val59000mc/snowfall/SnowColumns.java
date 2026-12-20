package com.gmail.val59000mc.snowfall;

import com.gmail.val59000mc.utils.LocationUtils;
import org.bukkit.World;

import java.util.Arrays;

// A short-lived height cache keeps nearby players from querying the same columns every tick.
final class SnowColumns {

	static final int UNKNOWN = Integer.MAX_VALUE;

	private static final int BITS = 11;
	private static final int SIZE = 1 << BITS;
	private static final long KEEP_TICKS = 20;

	private final World[] worlds = new World[SIZE];
	private final long[] keys = new long[SIZE];
	private final int[] heights = new int[SIZE];
	private final long[] stamps = new long[SIZE];

	int surface(World world, int x, int z, long tick) {
		final long key = ((long) x << 32) ^ (z & 0xFFFFFFFFL);
		final int slot = (int) ((key * 0x9E3779B97F4A7C15L) >>> (64 - BITS));
		if (worlds[slot] == world && keys[slot] == key && tick - stamps[slot] < KEEP_TICKS) {
			return heights[slot];
		}

		// getHighestBlockYAt would load or even generate the chunk on some versions, and we never want that
		final int height = world.isChunkLoaded(x >> 4, z >> 4) ? LocationUtils.getSurfaceLevelAt(world, x, z) : UNKNOWN;
		worlds[slot] = world;
		keys[slot] = key;
		heights[slot] = height;
		stamps[slot] = tick;
		return height;
	}

	void clear() {
		Arrays.fill(worlds, null);
	}

}
