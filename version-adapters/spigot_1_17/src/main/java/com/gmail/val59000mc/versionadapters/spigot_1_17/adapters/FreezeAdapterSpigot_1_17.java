package com.gmail.val59000mc.versionadapters.spigot_1_17.adapters;

import org.bukkit.entity.Player;

import com.gmail.val59000mc.versionadapters.ServerVersion;
import com.gmail.val59000mc.versionadapters.adapters.FreezeAdapter;
import com.google.auto.service.AutoService;

@AutoService(FreezeAdapter.class)
public class FreezeAdapterSpigot_1_17 implements FreezeAdapter {

	@Override
	public boolean isCompatible() {
		return ServerVersion.isVersion(17);
	}

	@Override
	public int getMaxFreezeTicks(Player player) {
		return player.getMaxFreezeTicks();
	}

	@Override
	public int getFreezeTicks(Player player) {
		return player.getFreezeTicks();
	}

	@Override
	public void setFreezeTicks(Player player, int ticks) {
		player.setFreezeTicks(ticks);
	}

}
