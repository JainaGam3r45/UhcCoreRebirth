package com.gmail.val59000mc.snowfall;

import com.gmail.val59000mc.utils.ColorUtils;
import org.bukkit.configuration.ConfigurationSection;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.logging.Logger;

final class SnowfallSettings {

	private static final Logger LOGGER = Logger.getLogger(SnowfallSettings.class.getCanonicalName());

	enum Preset {
		CALM(0.6, 0.5, 0.7, 0.85, 0.9),
		DEFAULT(1.0, 1.0, 1.0, 1.0, 1.0),
		MAGICAL(1.4, 2.5, 1.6, 1.15, 1.3);

		final double density;
		final double sparkle;
		final double lights;
		final double near;
		final double lightSize;

		Preset(double density, double sparkle, double lights, double near, double lightSize) {
			this.density = density;
			this.sparkle = sparkle;
			this.lights = lights;
			this.near = near;
			this.lightSize = lightSize;
		}

		static Preset parse(String name) {
			if (name != null) {
				for (Preset preset : values()) {
					if (preset.name().equalsIgnoreCase(name.trim())) {
						return preset;
					}
				}
			}
			return null;
		}
	}

	final boolean enabled;
	final Preset preset;
	final int windowStart;
	final int windowEnd;
	final boolean force;
	final boolean autoWorlds;
	final Set<String> worldNames;

	final double densityLobby;
	final double densityPlaying;
	final double densityDeathmatch;
	final double densityOtherWorlds;
	final double combatDensity;
	final int combatSeconds;
	final double radius;

	final int updatesPerSecond;
	final double packetsPerUpdate;
	final int particlesPerPacket;
	final int maxPacketsPerUpdate;
	final double maxMsPerTick;
	final int scaleFullUntil;
	final int scaleMinimumAt;
	final double scaleMinimum;

	final boolean windEnabled;
	final double windStrength;
	final boolean gusts;
	final int gustIntervalMin;
	final int gustIntervalMax;
	final int gustSecondsMin;
	final int gustSecondsMax;
	final double gustStrength;
	final double gustDensity;
	final double gustFrontSpeed;
	final boolean windSound;
	final float windSoundVolume;

	final boolean dayNight;
	final boolean sparkle;
	final int[] festiveColors;

	final double height;
	final double flakeLift;
	final double flakeSway;
	final double flakeSwaySeconds;
	final double nearShare;
	final double nearMin;
	final double nearMax;
	final double nearMinInGame;
	final double curtainMin;
	final double curtainMax;
	final double curtainSpread;
	final double sparklesPerSecond;
	final double lightsPerSecond;
	final double lightSize;
	final double streaksPerSecond;
	final double nightDensity;
	final double nightSparkles;

	final boolean welcomeEnabled;
	final boolean welcomeOncePerDay;
	final boolean welcomeSound;
	final String welcomeMessage;

	final boolean starEnabled;
	final boolean starLobbyOnly;
	final boolean starSound;
	final int starIntervalMin;
	final int starIntervalMax;

	final boolean defaultForNewPlayers;

	SnowfallSettings(ConfigurationSection cfg) {
		enabled = cfg.getBoolean("enabled", true);

		final Preset parsed = Preset.parse(cfg.getString("preset", "default"));
		if (parsed == null) {
			LOGGER.warning("snowfall.yml preset must be calm, default or magical, found: " + cfg.get("preset") + ". Using default");
		}
		preset = parsed == null ? Preset.DEFAULT : parsed;

		windowStart = parseMonthDay(cfg.getString("window.start"), "window.start", 1201);
		windowEnd = parseMonthDay(cfg.getString("window.end"), "window.end", 106);
		force = cfg.getBoolean("force", false);

		boolean auto = false;
		final Set<String> names = new HashSet<>();
		final List<String> listed = readWorlds(cfg.get("worlds"));
		for (String name : listed) {
			if (name.equalsIgnoreCase("auto")) {
				auto = true;
			} else {
				names.add(name.toLowerCase(Locale.ROOT));
			}
		}
		autoWorlds = auto || listed.isEmpty();
		worldNames = Collections.unmodifiableSet(names);

		densityLobby = number(cfg, "density.lobby", 1.0, 0, 3);
		densityPlaying = number(cfg, "density.playing", 0.35, 0, 3);
		densityDeathmatch = number(cfg, "density.deathmatch", 0.15, 0, 3);
		densityOtherWorlds = number(cfg, "density.other-worlds", 1.0, 0, 3);
		combatDensity = number(cfg, "combat.density", 0.2, 0, 3);
		combatSeconds = (int) number(cfg, "combat.seconds", 8, 0, 300);
		radius = number(cfg, "radius", 16, 4, 30);

		updatesPerSecond = (int) number(cfg, "budget.updates-per-second", 10, 1, 20);
		packetsPerUpdate = number(cfg, "budget.packets-per-update", 4, 0, 64);
		particlesPerPacket = (int) number(cfg, "budget.particles-per-packet", 8, 1, 64);
		maxPacketsPerUpdate = (int) number(cfg, "budget.max-packets-per-update", 8, 1, 128);
		maxMsPerTick = number(cfg, "budget.max-ms-per-tick", 2.0, 0.01, 50);
		scaleFullUntil = (int) number(cfg, "scale.full-until", 40, 1, 100000);
		scaleMinimumAt = (int) Math.max(scaleFullUntil + 1, number(cfg, "scale.minimum-at", 150, 1, 100000));
		scaleMinimum = number(cfg, "scale.minimum", 0.4, 0, 1);

		windEnabled = cfg.getBoolean("wind.enabled", true);
		windStrength = number(cfg, "wind.strength", 0.06, 0, 1);
		gusts = windEnabled && cfg.getBoolean("wind.gusts", true);
		final int intervalMin = (int) number(cfg, "wind.gust-interval.min", 25, 1, 3600);
		final int intervalMax = (int) number(cfg, "wind.gust-interval.max", 70, 1, 3600);
		gustIntervalMin = Math.min(intervalMin, intervalMax);
		gustIntervalMax = Math.max(intervalMin, intervalMax);
		final int secondsMin = (int) number(cfg, "wind.gust-seconds.min", 4, 1, 120);
		final int secondsMax = (int) number(cfg, "wind.gust-seconds.max", 8, 1, 120);
		gustSecondsMin = Math.min(secondsMin, secondsMax);
		gustSecondsMax = Math.max(secondsMin, secondsMax);
		gustStrength = number(cfg, "wind.gust-strength", 3.0, 1, 10);
		gustDensity = number(cfg, "wind.gust-density", 1.5, 0.1, 5);
		gustFrontSpeed = number(cfg, "wind.gust-front-speed", 10.0, 1, 100);
		windSound = cfg.getBoolean("wind.sound", true);
		windSoundVolume = (float) number(cfg, "wind.sound-volume", 0.1, 0, 2);

		dayNight = cfg.getBoolean("day-night", true);
		sparkle = cfg.getBoolean("sparkle", true);
		festiveColors = parseColors(cfg.getStringList("festive-colors"));

		height = number(cfg, "tuning.height", 9.0, 2, 30);
		flakeLift = number(cfg, "tuning.flake-lift", 0.02, -0.2, 0.3);
		flakeSway = number(cfg, "tuning.flake-sway", 0.03, 0, 0.3);
		flakeSwaySeconds = number(cfg, "tuning.flake-sway-seconds", 2.5, 0.2, 60);
		nearShare = number(cfg, "tuning.near-share", 0.3, 0, 1);
		nearMin = number(cfg, "tuning.near-min", 1.5, 0, 30);
		nearMax = Math.max(nearMin + 0.5, number(cfg, "tuning.near-max", 8.0, 0.5, 30));
		nearMinInGame = Math.min(nearMax - 0.5, number(cfg, "tuning.near-min-in-game", 5.0, 0, 30));
		curtainMin = number(cfg, "tuning.curtain-min", 6.0, 0, 30);
		curtainMax = Math.max(curtainMin + 1, number(cfg, "tuning.curtain-max", 16.0, 1, 40));
		curtainSpread = number(cfg, "tuning.curtain-spread", 2.0, 0.1, 10);
		sparklesPerSecond = number(cfg, "tuning.sparkles-per-second", 0.6, 0, 50);
		lightsPerSecond = number(cfg, "tuning.lights-per-second", 1.0, 0, 50);
		lightSize = number(cfg, "tuning.light-size", 0.7, 0.1, 4);
		streaksPerSecond = number(cfg, "tuning.streaks-per-second", 6.0, 0, 100);
		nightDensity = number(cfg, "tuning.night-density", 1.25, 0.1, 5);
		nightSparkles = number(cfg, "tuning.night-sparkles", 3.0, 0, 20);

		welcomeEnabled = cfg.getBoolean("welcome.enabled", true);
		welcomeOncePerDay = cfg.getBoolean("welcome.once-per-day", true);
		welcomeSound = cfg.getBoolean("welcome.sound", true);
		welcomeMessage = ColorUtils.colorize(cfg.getString("welcome.message", "&fMerry Christmas, &c%player%&f!"));

		starEnabled = cfg.getBoolean("shooting-star.enabled", true);
		starLobbyOnly = cfg.getBoolean("shooting-star.lobby-only", true);
		starSound = cfg.getBoolean("shooting-star.sound", true);
		final int starMin = (int) number(cfg, "shooting-star.interval.min", 120, 5, 86400);
		final int starMax = (int) number(cfg, "shooting-star.interval.max", 300, 5, 86400);
		starIntervalMin = Math.min(starMin, starMax);
		starIntervalMax = Math.max(starMin, starMax);

		defaultForNewPlayers = cfg.getBoolean("default-for-new-players", true);
	}

	boolean isInWindow(LocalDate date) {
		final int today = date.getMonthValue() * 100 + date.getDayOfMonth();
		if (windowStart <= windowEnd) {
			return today >= windowStart && today <= windowEnd;
		}
		return today >= windowStart || today <= windowEnd;
	}

	String windowStartText() {
		return monthDayText(windowStart);
	}

	String windowEndText() {
		return monthDayText(windowEnd);
	}

	private static String monthDayText(int monthDay) {
		return String.format(Locale.ROOT, "%02d-%02d", monthDay / 100, monthDay % 100);
	}

	private static int parseMonthDay(String text, String path, int fallback) {
		if (text != null) {
			final String[] parts = text.trim().split("-");
			if (parts.length == 2) {
				try {
					final int month = Integer.parseInt(parts[0].trim());
					final int day = Integer.parseInt(parts[1].trim());
					if (month >= 1 && month <= 12 && day >= 1 && day <= 31) {
						return month * 100 + day;
					}
				} catch (NumberFormatException ignored) {
					// Reported below
				}
			}
		}
		LOGGER.warning("snowfall.yml " + path + " must be written MM-DD, like 12-01, found: " + text + ". Using " + monthDayText(fallback));
		return fallback;
	}

	private static double number(ConfigurationSection cfg, String path, double def, double min, double max) {
		if (!cfg.contains(path)) {
			return def;
		}
		final Object raw = cfg.get(path);
		if (!(raw instanceof Number)) {
			LOGGER.warning("snowfall.yml " + path + " must be a number, found: " + raw + ". Using " + def);
			return def;
		}
		final double value = ((Number) raw).doubleValue();
		if (Double.isNaN(value) || value < min || value > max) {
			LOGGER.warning("snowfall.yml " + path + " must be between " + min + " and " + max + ", found: " + value + ". Using " + def);
			return def;
		}
		return value;
	}

	private static List<String> readWorlds(Object raw) {
		final List<String> names = new ArrayList<>();
		if (raw instanceof List) {
			for (Object entry : (List<?>) raw) {
				if (entry != null && !entry.toString().trim().isEmpty()) {
					names.add(entry.toString().trim());
				}
			}
		} else if (raw != null && !raw.toString().trim().isEmpty()) {
			names.add(raw.toString().trim());
		}
		return names;
	}

	private static int[] parseColors(List<String> names) {
		final List<Integer> colors = new ArrayList<>();
		for (String name : names) {
			final Integer rgb = parseColor(name);
			if (rgb == null) {
				LOGGER.warning("snowfall.yml festive-colors has a colour I don't know: " + name + ". Use a name like RED or a hex like #FF8800");
			} else {
				colors.add(rgb);
			}
		}
		if (colors.isEmpty()) {
			colors.add(0xDC1E1E);
			colors.add(0x1EBE3C);
			colors.add(0xFFC828);
		}
		final int[] result = new int[colors.size()];
		for (int i = 0; i < result.length; i++) {
			result[i] = colors.get(i);
		}
		return result;
	}

	private static Integer parseColor(String name) {
		if (name == null) {
			return null;
		}
		final String key = name.trim().toUpperCase(Locale.ROOT);
		switch (key) {
			case "RED": return 0xDC1E1E;
			case "GREEN": return 0x1EBE3C;
			case "GOLD": return 0xFFC828;
			case "WHITE": return 0xFFFFFF;
			case "BLUE": return 0x3C64FF;
			case "AQUA": return 0x50DCFF;
			case "ORANGE": return 0xFF8C1E;
			case "YELLOW": return 0xFFEB3C;
			case "PINK": return 0xFF78B4;
			case "PURPLE": return 0xA03CDC;
			case "SILVER": return 0xC8D2DC;
			default:
				break;
		}
		if (key.length() == 7 && key.charAt(0) == '#') {
			try {
				return Integer.parseInt(key.substring(1), 16);
			} catch (NumberFormatException ignored) {
				return null;
			}
		}
		return null;
	}

}
