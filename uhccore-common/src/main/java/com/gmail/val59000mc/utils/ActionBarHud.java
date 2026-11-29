package com.gmail.val59000mc.utils;

import com.gmail.val59000mc.UhcCore;
import com.gmail.val59000mc.configuration.MainConfig;
import com.gmail.val59000mc.game.GameManager;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

/**
 * The action bar is a single line, and the scenarios that want it (cold meter, present arrow, tracker...) would erase
 * each other every second. They post their line here under a channel name and one task paints the best two together.
 * <p>
 * The border warning writes the action bar by itself (its default display), so while a player is inside its warning
 * distance and it is set to the action bar, this stays out of the way and the border keeps the line.
 */
public final class ActionBarHud {

	private static final String SEPARATOR = " §8| §r";
	private static final int MAX_LINES = 2;

	private static final Map<UUID, Map<String, Line>> LINES = new HashMap<>();
	private static BukkitTask task;

	private ActionBarHud() {
	}

	private static final class Line {
		private final String text;
		private final int priority;
		private final long expiresAt;

		private Line(String text, int priority, long expiresAt) {
			this.text = text;
			this.priority = priority;
			this.expiresAt = expiresAt;
		}
	}

	/**
	 * Shows a line to a player until it expires or is replaced by the same channel's next one.
	 *
	 * @param channel who posts it, one line per channel and player
	 * @param priority higher is shown first
	 * @param seconds how long it stays if nobody refreshes it
	 */
	public static synchronized void post(Player player, String channel, int priority, String text, int seconds) {
		LINES.computeIfAbsent(player.getUniqueId(), id -> new HashMap<>())
				.put(channel, new Line(text, priority, System.currentTimeMillis() + seconds * 1000L));
		if (task == null) {
			task = Bukkit.getScheduler().runTaskTimer(UhcCore.getPlugin(), ActionBarHud::paint, 1L, 20L);
		}
	}

	public static synchronized void clear(UUID playerId, String channel) {
		final Map<String, Line> lines = LINES.get(playerId);
		if (lines != null) {
			lines.remove(channel);
		}
	}

	/**
	 * Removes a channel for everybody, for when its scenario is switched off.
	 */
	public static synchronized void clearChannel(String channel) {
		for (Map<String, Line> lines : LINES.values()) {
			lines.remove(channel);
		}
	}

	private static synchronized void paint() {
		final long now = System.currentTimeMillis();
		final Iterator<Map.Entry<UUID, Map<String, Line>>> players = LINES.entrySet().iterator();

		while (players.hasNext()) {
			final Map.Entry<UUID, Map<String, Line>> entry = players.next();
			entry.getValue().values().removeIf(line -> line.expiresAt <= now);

			final Player player = Bukkit.getPlayer(entry.getKey());
			if (entry.getValue().isEmpty() || player == null) {
				players.remove();
				continue;
			}
			if (borderOwnsActionBar(player)) {
				continue;
			}

			final List<Line> lines = new ArrayList<>(entry.getValue().values());
			lines.sort(Comparator.comparingInt((Line line) -> line.priority).reversed());

			final StringBuilder message = new StringBuilder();
			for (int i = 0; i < Math.min(MAX_LINES, lines.size()); i++) {
				if (i > 0) {
					message.append(SEPARATOR);
				}
				message.append(lines.get(i).text);
			}
			ScenarioFx.actionBar(player, message.toString());
		}

		if (LINES.isEmpty() && task != null) {
			task.cancel();
			task = null;
		}
	}

	private static boolean borderOwnsActionBar(Player player) {
		final GameManager gameManager = GameManager.getGameManager();
		if (gameManager == null) {
			return false;
		}
		final MainConfig config = gameManager.getConfig();
		if (!config.get(MainConfig.ENABLE_BORDER_WARNING)
				|| !"ACTIONBAR".equals(config.get(MainConfig.BORDER_WARNING_DISPLAY).trim().toUpperCase(Locale.ROOT))) {
			return false;
		}
		return LocationUtils.getDistanceToBorder(player.getLocation()) < config.get(MainConfig.BORDER_WARNING_DISTANCE);
	}

}
