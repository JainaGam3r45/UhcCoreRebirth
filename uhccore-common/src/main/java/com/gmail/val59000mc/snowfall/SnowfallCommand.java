package com.gmail.val59000mc.snowfall;

import com.gmail.val59000mc.languages.Lang;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public final class SnowfallCommand implements CommandExecutor, TabCompleter {

	private static final List<String> PLAYER_ARGS = Arrays.asList("on", "off");
	private static final List<String> ADMIN_ARGS = Arrays.asList("reload", "preset", "density", "force", "stats", "welcome", "star");
	private static final List<String> PRESETS = Arrays.asList("calm", "default", "magical");
	private static final List<String> SWITCH = Arrays.asList("on", "off");
	private static final double MAX_FACTOR = 5;

	private final SnowfallManager manager;

	public SnowfallCommand(SnowfallManager manager) {
		this.manager = manager;
	}

	@Override
	public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
		if (args.length > 0 && ADMIN_ARGS.contains(args[0].toLowerCase(Locale.ROOT))) {
			if (!sender.hasPermission(SnowfallManager.ADMIN_PERMISSION)) {
				sender.sendMessage(Lang.SNOWFALL_ADMIN_NO_PERMISSION);
				return true;
			}
			if (!manager.isRunning() && !args[0].equalsIgnoreCase("reload")) {
				sender.sendMessage(Lang.SNOWFALL_DISABLED);
				return true;
			}
			admin(sender, label, args);
			return true;
		}

		if (!(sender instanceof Player)) {
			sender.sendMessage(Lang.COMMAND_ONLY_PLAYERS);
			return true;
		}
		final Player player = (Player) sender;
		if (!player.hasPermission(SnowfallManager.PERMISSION)) {
			player.sendMessage(Lang.SNOWFALL_NO_PERMISSION);
			return true;
		}
		if (!manager.isRunning() || !manager.isEnabledInConfig()) {
			player.sendMessage(Lang.SNOWFALL_DISABLED);
			return true;
		}

		final boolean enabled;
		if (args.length == 0) {
			enabled = manager.toggle(player);
		} else if (args[0].equalsIgnoreCase("on")) {
			enabled = manager.setEnabled(player, true);
		} else if (args[0].equalsIgnoreCase("off")) {
			enabled = manager.setEnabled(player, false);
		} else {
			player.sendMessage(Lang.SNOWFALL_USAGE.replace("%label%", label));
			if (player.hasPermission(SnowfallManager.ADMIN_PERMISSION)) {
				player.sendMessage(Lang.SNOWFALL_ADMIN_USAGE.replace("%label%", label));
			}
			return true;
		}

		player.sendMessage(enabled ? Lang.SNOWFALL_ON : Lang.SNOWFALL_OFF);
		if (enabled && !manager.isWindowOpen()) {
			player.sendMessage(Lang.SNOWFALL_OUT_OF_SEASON.replace("%window%", manager.windowText()));
		}
		return true;
	}

	private void admin(CommandSender sender, String label, String[] args) {
		switch (args[0].toLowerCase(Locale.ROOT)) {
			case "reload":
				manager.reload();
				sender.sendMessage(manager.isRunning() ? Lang.SNOWFALL_RELOADED : Lang.SNOWFALL_RELOAD_FAILED);
				break;
			case "preset":
				if (args.length < 2 || !manager.setPreset(args[1])) {
					sender.sendMessage(Lang.SNOWFALL_PRESET_UNKNOWN);
				} else {
					sender.sendMessage(Lang.SNOWFALL_PRESET_SET.replace("%preset%", args[1].toLowerCase(Locale.ROOT)));
				}
				break;
			case "density":
				setDensity(sender, label, args);
				break;
			case "force":
				if (args.length < 2 || !SWITCH.contains(args[1].toLowerCase(Locale.ROOT))) {
					sender.sendMessage(Lang.SNOWFALL_ADMIN_USAGE.replace("%label%", label));
				} else {
					final boolean on = args[1].equalsIgnoreCase("on");
					manager.setForce(on);
					sender.sendMessage(Lang.SNOWFALL_FORCE_SET.replace("%state%", on ? Lang.SNOWFALL_STATE_ON : Lang.SNOWFALL_STATE_OFF));
				}
				break;
			case "welcome":
			case "star":
				playShow(sender, label, args);
				break;
			default:
				stats(sender);
				break;
		}
	}

	private void playShow(CommandSender sender, String label, String[] args) {
		final boolean welcome = args[0].equalsIgnoreCase("welcome");
		final Player target;
		if (args.length >= 2) {
			target = Bukkit.getPlayerExact(args[1]);
		} else if (sender instanceof Player) {
			target = (Player) sender;
		} else {
			sender.sendMessage(Lang.SNOWFALL_PLAYER_REQUIRED.replace("%label%", label).replace("%action%", args[0].toLowerCase(Locale.ROOT)));
			return;
		}

		final boolean played = target != null && (welcome ? manager.playWelcome(target) : manager.playStar(target));
		if (!played) {
			sender.sendMessage(Lang.SNOWFALL_PLAYER_NOT_FOUND.replace("%player%", args.length >= 2 ? args[1] : sender.getName()));
			return;
		}
		sender.sendMessage((welcome ? Lang.SNOWFALL_WELCOME_SENT : Lang.SNOWFALL_STAR_SENT).replace("%player%", target.getName()));
	}

	private void setDensity(CommandSender sender, String label, String[] args) {
		double factor = -1;
		if (args.length >= 2) {
			try {
				factor = Double.parseDouble(args[1]);
			} catch (NumberFormatException ignored) {
				// Reported below
			}
		}
		if (Double.isNaN(factor) || factor < 0 || factor > MAX_FACTOR) {
			sender.sendMessage(Lang.SNOWFALL_DENSITY_INVALID.replace("%label%", label));
			return;
		}
		manager.setUserFactor(factor);
		sender.sendMessage(Lang.SNOWFALL_DENSITY_SET.replace("%factor%", format(factor)));
	}

	private void stats(CommandSender sender) {
		final SnowfallManager.Stats stats = manager.stats();
		final double perPlayer = stats.served == 0 ? 0 : stats.packetsPerSecond / stats.served;
		sender.sendMessage(Lang.SNOWFALL_STATS_HEADER);
		sender.sendMessage(Lang.SNOWFALL_STATS_WINDOW.replace("%window%", stats.window));
		sender.sendMessage(Lang.SNOWFALL_STATS_PRESET
				.replace("%preset%", stats.preset)
				.replace("%factor%", format(stats.userFactor))
				.replace("%multiplier%", format(stats.multiplier))
				.replace("%scale%", format(stats.scale)));
		sender.sendMessage(Lang.SNOWFALL_STATS_PLAYERS
				.replace("%served%", String.valueOf(stats.served))
				.replace("%eligible%", String.valueOf(stats.eligible))
				.replace("%online%", String.valueOf(stats.online)));
		sender.sendMessage(Lang.SNOWFALL_STATS_PLACES
				.replace("%lobby%", String.valueOf(stats.profiles[SnowfallManager.Profile.LOBBY.ordinal()]))
				.replace("%playing%", String.valueOf(stats.profiles[SnowfallManager.Profile.PLAYING.ordinal()]))
				.replace("%deathmatch%", String.valueOf(stats.profiles[SnowfallManager.Profile.DEATHMATCH.ordinal()]))
				.replace("%other%", String.valueOf(stats.profiles[SnowfallManager.Profile.OTHER.ordinal()]))
				.replace("%nowhere%", String.valueOf(stats.profiles[SnowfallManager.Profile.NONE.ordinal()]))
				.replace("%covered%", String.valueOf(stats.results[SnowfallEmitter.COVERED])));
		sender.sendMessage(Lang.SNOWFALL_STATS_RATES
				.replace("%packets%", String.valueOf(Math.round(stats.packetsPerSecond)))
				.replace("%particles%", String.valueOf(Math.round(stats.particlesPerSecond)))
				.replace("%perPlayer%", format(perPlayer)));
		sender.sendMessage(Lang.SNOWFALL_STATS_COST
				.replace("%ms%", format(stats.msPerTick))
				.replace("%peak%", format(stats.msPeak))
				.replace("%limit%", format(manager.msLimit())));
		sender.sendMessage(Lang.SNOWFALL_STATS_WIND.replace("%wind%", stats.gusting ? Lang.SNOWFALL_STATS_WIND_GUSTING : Lang.SNOWFALL_STATS_WIND_CALM));
		sender.sendMessage(Lang.SNOWFALL_STATS_RENDERER.replace("%renderer%", stats.renderer));
	}

	private static String format(double value) {
		return String.format(Locale.ROOT, "%.2f", value);
	}

	@Override
	public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
		final List<String> options = new ArrayList<>();
		if (args.length == 1) {
			if (sender.hasPermission(SnowfallManager.PERMISSION)) {
				options.addAll(PLAYER_ARGS);
			}
			if (sender.hasPermission(SnowfallManager.ADMIN_PERMISSION)) {
				options.addAll(ADMIN_ARGS);
			}
		} else if (args.length == 2 && sender.hasPermission(SnowfallManager.ADMIN_PERMISSION)) {
			final String first = args[0].toLowerCase(Locale.ROOT);
			if (first.equals("preset")) {
				options.addAll(PRESETS);
			} else if (first.equals("force")) {
				options.addAll(SWITCH);
			} else if (first.equals("welcome") || first.equals("star")) {
				for (Player online : Bukkit.getOnlinePlayers()) {
					options.add(online.getName());
				}
			}
		}
		return filter(options, args[args.length - 1]);
	}

	private static List<String> filter(List<String> options, String typed) {
		final String prefix = typed.toLowerCase(Locale.ROOT);
		final List<String> matches = new ArrayList<>();
		for (String option : options) {
			if (option.toLowerCase(Locale.ROOT).startsWith(prefix)) {
				matches.add(option);
			}
		}
		return matches;
	}

}
