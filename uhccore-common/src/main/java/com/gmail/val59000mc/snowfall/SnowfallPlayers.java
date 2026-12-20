package com.gmail.val59000mc.snowfall;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.logging.Level;
import java.util.logging.Logger;

final class SnowfallPlayers {

	private static final Logger LOGGER = Logger.getLogger(SnowfallPlayers.class.getCanonicalName());

	private static final String HEADER = "# Written by UhcCore, you don't need to edit it.\n"
			+ "# choice: who turned snowfall on (true) or off (false) with /snowfall. welcome: the day (days since 1970) each player got the welcome.\n";

	private final File file;
	private final Map<UUID, Boolean> choices = new HashMap<>();
	private final Map<UUID, Long> welcomes = new HashMap<>();
	private boolean dirty;
	private boolean saveFailed;
	private boolean readFailed;
	private long lastPruneDay;
	private CompletableFuture<Boolean> saving;

	SnowfallPlayers(File file) {
		this.file = file;
	}

	void load() {
		choices.clear();
		welcomes.clear();
		dirty = false;
		readFailed = false;
		if (!file.exists()) {
			return;
		}

		final YamlConfiguration yaml = new YamlConfiguration();
		try {
			yaml.load(file);
		} catch (IOException | InvalidConfigurationException ex) {
			readFailed = true;
			LOGGER.log(Level.WARNING, "Unable to read " + file.getName() + ", everybody starts with the default snow setting", ex);
			return;
		}

		final ConfigurationSection choice = yaml.getConfigurationSection("choice");
		if (choice != null) {
			for (String key : choice.getKeys(false)) {
				final UUID id = parse(key);
				if (id != null) {
					choices.put(id, choice.getBoolean(key));
				}
			}
		}
		final ConfigurationSection welcome = yaml.getConfigurationSection("welcome");
		if (welcome != null) {
			for (String key : welcome.getKeys(false)) {
				final UUID id = parse(key);
				if (id != null) {
					welcomes.put(id, welcome.getLong(key));
				}
			}
		}
	}

	Boolean getChoice(UUID id) {
		return choices.get(id);
	}

	void setChoice(UUID id, boolean enabled) {
		final Boolean old = choices.put(id, enabled);
		if (old == null || old != enabled) {
			dirty = true;
		}
	}

	boolean hasWelcomeToday(UUID id, long epochDay) {
		final Long last = welcomes.get(id);
		return last != null && last == epochDay;
	}

	void setWelcomeDay(UUID id, long epochDay) {
		final Long old = welcomes.put(id, epochDay);
		if (old == null || old != epochDay) {
			dirty = true;
		}
	}

	// Only shutdown waits for the previous snapshot. On a busy tick the next flush can pick up new choices.
	void flush(boolean shutdown) {
		if (readFailed) {
			return;
		}
		if (saving != null) {
			if (!shutdown && !saving.isDone()) {
				return;
			}
			dirty |= !saving.join();
			saving = null;
		}
		final long today = LocalDate.now().toEpochDay();
		if (today != lastPruneDay) {
			dirty |= welcomes.values().removeIf(day -> day < today);
			lastPruneDay = today;
		}
		if (!dirty) {
			return;
		}
		if (shutdown) {
			dirty = !save(choices, welcomes);
		} else {
			final Map<UUID, Boolean> options = new HashMap<>(choices);
			final Map<UUID, Long> days = new HashMap<>(welcomes);
			saving = CompletableFuture.supplyAsync(() -> save(options, days));
			dirty = false;
		}
	}

	private boolean save(Map<UUID, Boolean> options, Map<UUID, Long> days) {
		final StringBuilder yaml = new StringBuilder(HEADER);
		appendSection(yaml, "choice", options);
		appendSection(yaml, "welcome", days);
		final Path temp = file.toPath().resolveSibling(file.getName() + ".tmp");
		try {
			Files.write(temp, yaml.toString().getBytes(StandardCharsets.UTF_8));
			Files.move(temp, file.toPath(), StandardCopyOption.REPLACE_EXISTING);
			saveFailed = false;
			return true;
		} catch (IOException ex) {
			if (!saveFailed) {
				saveFailed = true;
				LOGGER.log(Level.WARNING, "Unable to save " + file.getName(), ex);
			}
			return false;
		}
	}

	private static void appendSection(StringBuilder yaml, String key, Map<UUID, ?> values) {
		if (!values.isEmpty()) {
			yaml.append(key).append(":\n");
			values.forEach((id, value) -> yaml.append("  ").append(id).append(": ").append(value).append('\n'));
		}
	}

	private static UUID parse(String text) {
		try {
			return UUID.fromString(text);
		} catch (IllegalArgumentException ex) {
			return null;
		}
	}

}
