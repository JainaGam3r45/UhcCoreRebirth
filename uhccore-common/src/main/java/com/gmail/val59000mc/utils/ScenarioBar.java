package com.gmail.val59000mc.utils;

import org.bukkit.Bukkit;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BossBar;
import org.bukkit.entity.Player;

import java.util.Locale;

/**
 * One boss bar shared by the players that see it, for scenario countdowns. The boss bar API is 1.9+, so only touch this
 * class after {@link ScenarioFx#supportsBossBars()} said yes; on 1.8 the action bar has to do the job.
 */
public final class ScenarioBar {

	private final BossBar bar;

	/**
	 * @param color a boss bar color name (RED, BLUE...), an unknown one falls back to WHITE
	 */
	public ScenarioBar(String title, String color) {
		this.bar = Bukkit.createBossBar(title, parseColor(color), BarStyle.SOLID);
		this.bar.setVisible(true);
	}

	private static BarColor parseColor(String color) {
		try {
			return BarColor.valueOf(color.trim().toUpperCase(Locale.ROOT));
		} catch (IllegalArgumentException e) {
			return BarColor.WHITE;
		}
	}

	public void setTitle(String title) {
		bar.setTitle(title);
	}

	/**
	 * @param progress from 0 to 1, anything else is clamped
	 */
	public void setProgress(double progress) {
		bar.setProgress(Math.max(0, Math.min(1, progress)));
	}

	public void setColor(String color) {
		bar.setColor(parseColor(color));
	}

	public void show(Player player) {
		if (!bar.getPlayers().contains(player)) {
			bar.addPlayer(player);
		}
	}

	public void hide(Player player) {
		bar.removePlayer(player);
	}

	public void hideAll() {
		bar.removeAll();
	}

}
