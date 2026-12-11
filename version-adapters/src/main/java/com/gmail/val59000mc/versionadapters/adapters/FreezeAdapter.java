package com.gmail.val59000mc.versionadapters.adapters;

import org.bukkit.entity.Player;

import com.gmail.val59000mc.versionadapters.VersionAdapter;

/**
 * The frost overlay on a player's screen and the frozen hearts, which are driven by freeze ticks. They exist from 1.17,
 * so this adapter is optional: on older versions the loader has none and callers fall back to a plain meter.
 */
public interface FreezeAdapter extends VersionAdapter {

	/**
	 * @return how many freeze ticks a player has when fully frozen, vanilla starts hurting at that value
	 */
	int getMaxFreezeTicks(Player player);

	int getFreezeTicks(Player player);

	/**
	 * Sets the freeze ticks of the player. They fade by themselves (about two per tick) unless they are set again,
	 * and a value under {@link #getMaxFreezeTicks(Player)} never makes vanilla deal damage.
	 */
	void setFreezeTicks(Player player, int ticks);

}
