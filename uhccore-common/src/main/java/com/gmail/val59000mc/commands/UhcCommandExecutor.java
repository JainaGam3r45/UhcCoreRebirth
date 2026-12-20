package com.gmail.val59000mc.commands;

import com.gmail.val59000mc.UhcCore;
import com.gmail.val59000mc.configuration.MainConfig;
import com.gmail.val59000mc.customitems.UhcItems;
import com.gmail.val59000mc.exceptions.UhcPlayerNotOnlineException;
import com.gmail.val59000mc.exceptions.UhcTeamException;
import com.gmail.val59000mc.game.GameManager;
import com.gmail.val59000mc.game.GameState;
import com.gmail.val59000mc.host.HostMenu;
import com.gmail.val59000mc.languages.Lang;
import com.gmail.val59000mc.players.PlayerState;
import com.gmail.val59000mc.players.PlayerManager;
import com.gmail.val59000mc.players.TeamManager;
import com.gmail.val59000mc.players.UhcPlayer;
import com.gmail.val59000mc.players.UhcTeam;
import com.gmail.val59000mc.tasks.PreStartTask;
import com.gmail.val59000mc.utils.TimeUtils;

import java.util.logging.Logger;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class UhcCommandExecutor implements CommandExecutor{

	private static final Logger LOGGER = Logger.getLogger(UhcCommandExecutor.class.getCanonicalName());

	private final GameManager gameManager;

	public UhcCommandExecutor(GameManager gameManager){
		this.gameManager = gameManager;
	}

	@Override
	public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args){

		if (args.length == 1 && args[0].equalsIgnoreCase("version")){
			sender.sendMessage(Lang.COMMAND_UHC_VERSION.replace("%version%", UhcCore.getPlugin().getDescription().getVersion()));
			return true;
		}

		if (args.length == 1 && args[0].equalsIgnoreCase("reload")){
			if (!sender.hasPermission("uhc-core.commands.reload")){
				sender.sendMessage(Lang.COMMAND_UHC_RELOAD_NO_PERMISSION);
				return true;
			}

			gameManager.getScoreboardManager().getScoreboardLayout().loadFile();
			Bukkit.getServer().resetRecipes();
			gameManager.loadConfig();
			UhcItems.refreshLobbyItems();
			if (gameManager.getSnowfall() != null) {
				gameManager.getSnowfall().reload();
			}
			sender.sendMessage(Lang.COMMAND_UHC_RELOADED);
			return true;
		}

		if (args.length >= 1 && args[0].equalsIgnoreCase("revive")){
			if (!sender.hasPermission("uhc-core.commands.revive")){
				sender.sendMessage(Lang.COMMAND_UHC_REVIVE_NO_PERMISSION);
				return true;
			}
			return handleReviveSubCommand(sender, args);
		}

		if (args.length >= 1 && args[0].equalsIgnoreCase("latescatter")){
			if (!sender.hasPermission("uhc-core.commands.latescatter")){
				sender.sendMessage(Lang.COMMAND_UHC_LATESCATTER_NO_PERMISSION);
				return true;
			}
			return handleLateScatterSubCommand(sender, args);
		}

		if (args.length >= 1 && args[0].equalsIgnoreCase("timer")){
			if (!sender.hasPermission("uhc-core.commands.timer")){
				sender.sendMessage(Lang.COMMAND_UHC_TIMER_NO_PERMISSION);
				return true;
			}
			return handleTimerSubCommand(sender, args);
		}

		if (args.length == 1 && args[0].equalsIgnoreCase("host")){
			if (!sender.hasPermission(HostMenu.PERMISSION)){
				sender.sendMessage(Lang.COMMAND_UHC_HOST_NO_PERMISSION);
				return true;
			}
			return handleHostSubCommand(sender);
		}

		// debug commands
		if (!sender.hasPermission("uhc-core.commands.debug")){
			sender.sendMessage(Lang.COMMAND_UHC_DEBUG_NO_PERMISSION);
			return true;
		}

		if (args.length == 0){
			sender.sendMessage("Invalid command");
			return true;
		}

		PlayerManager pm = gameManager.getPlayerManager();

		switch(args[0]){
			case "gamestate":
				if(args.length == 2){
					try{
						GameState gameState = GameState.valueOf(args[1].toUpperCase());
						gameManager.setGameState(gameState);
						sender.sendMessage("Changed gamestate to: " + gameState.toString());
						return true;
					}catch(IllegalArgumentException e){
						sender.sendMessage(args[1]+" is not a valid game state");
						return true;
					}
				}else {
					sender.sendMessage("Current gamestate: " + gameManager.getGameState());
					return true;
				}
			case "playerstate":
				if(args.length == 3){
					try{
						Player player = Bukkit.getPlayer(args[1]);
						if(player == null){
							sender.sendMessage("Player "+args[1]+" is not online");
							return true;
						}
						PlayerState playerState = PlayerState.valueOf(args[2].toUpperCase());
						pm.getUhcPlayer(player).setState(playerState);
						sender.sendMessage("Changed " + player.getName() + "'s playerstate to " + playerState);
						return true;
					}catch(IllegalArgumentException e){
						sender.sendMessage(args[2]+" is not a valid player state");
						return true;
					}
				}else {
					sender.sendMessage("Invalid playerstate command");
					return true;
				}

			case "pvp":
				if(args.length == 2){
					boolean state = Boolean.parseBoolean(args[1]);
					gameManager.setPvp(state);
					sender.sendMessage("Changed PvP to " + state);
				}else {
					sender.sendMessage("Invalid pvp command");
				}
				return true;

			case "listplayers":
				listUhcPlayers(sender);
				return true;

			case "listteams":
				listUhcTeams(sender);
				return true;

			case "pause":
				String pauseState = PreStartTask.togglePause();
				sender.sendMessage("The starting task state is now : "+pauseState);
				return true;

			case "force":
				String forceState = PreStartTask.toggleForce();
				sender.sendMessage("The starting task state is now : "+forceState);
				return true;

			case "location":
				if (sender instanceof Player){
					sender.sendMessage(((Player) sender).getLocation().toString());
				}else{
					sender.sendMessage("Only players can use this sub-command.");
				}
				return true;
		}

		sender.sendMessage("Unknown sub command " + args[0]);
		return true;
	}


	private void listUhcPlayers(CommandSender sender) {
		StringBuilder str = new StringBuilder();
		str.append("Current UhcPlayers : ");
		for(UhcPlayer player : gameManager.getPlayerManager().getPlayersList()){
			str.append(player.getName());
			str.append(" ");
		}
		sender.sendMessage(str.toString());
	}

	private void listUhcTeams(CommandSender sender) {
		StringBuilder str;
		LOGGER.info("Current UhcTeams : ");

		for(UhcTeam team : gameManager.getPlayerManager().listUhcTeams()){
			str = new StringBuilder();
			str.append("Team ").append(team.getLeader().getName()).append(" : ");
			for(UhcPlayer player : team.getMembers()){
				str.append(player.getName()).append(" ");
			}
			sender.sendMessage(str.toString());
		}
	}

	private boolean handleReviveSubCommand(CommandSender sender, String[] args) {
		if (gameManager.getGameState() != GameState.PLAYING && gameManager.getGameState() != GameState.DEATHMATCH) {
			sender.sendMessage(Lang.COMMAND_PLAYING_ONLY);
			return true;
		}

		if (args.length < 2) {
			sender.sendMessage(Lang.COMMAND_UHC_REVIVE_USAGE);
			return true;
		}

		String targetName = args[1];
		boolean spawnWithItems = args.length < 3 || !args[2].equalsIgnoreCase("clear");

		PlayerManager pm = gameManager.getPlayerManager();
		UhcPlayer targetUhcPlayer = null;
		for (UhcPlayer up : pm.getPlayersList()) {
			if (up.getName().equalsIgnoreCase(targetName) || up.getRealName().equalsIgnoreCase(targetName)) {
				targetUhcPlayer = up;
				break;
			}
		}

		if (targetUhcPlayer == null) {
			sender.sendMessage(Lang.COMMAND_UHC_PLAYER_NOT_FOUND.replace("%player%", targetName));
			return true;
		}

		if (!targetUhcPlayer.isDead()) {
			sender.sendMessage(Lang.COMMAND_UHC_PLAYER_NOT_DEAD.replace("%player%", targetName));
			return true;
		}

		pm.revivePlayer(targetUhcPlayer, spawnWithItems);

		try {
			Player onlinePlayer = targetUhcPlayer.getPlayer();
			onlinePlayer.sendMessage(Lang.COMMAND_UHC_REVIVED_BY_ADMIN);
			sender.sendMessage(Lang.COMMAND_REVIVE_REVIVED.replace("%player%", targetUhcPlayer.getName()));
		} catch (UhcPlayerNotOnlineException e) {
			sender.sendMessage(Lang.COMMAND_REVIVE_CAN_JOIN.replace("%player%", targetUhcPlayer.getName()));
		}
		return true;
	}

	private boolean handleLateScatterSubCommand(CommandSender sender, String[] args) {
		if (gameManager.getGameState() != GameState.PLAYING && gameManager.getGameState() != GameState.DEATHMATCH) {
			sender.sendMessage(Lang.COMMAND_PLAYING_ONLY);
			return true;
		}

		if (args.length < 2) {
			sender.sendMessage(Lang.COMMAND_UHC_LATESCATTER_USAGE);
			return true;
		}

		String targetName = args[1];
		PlayerManager pm = gameManager.getPlayerManager();
		TeamManager tm = gameManager.getTeamManager();
		UhcPlayer targetUhcPlayer = null;
		for (UhcPlayer up : pm.getPlayersList()) {
			if (up.getName().equalsIgnoreCase(targetName) || up.getRealName().equalsIgnoreCase(targetName)) {
				targetUhcPlayer = up;
				break;
			}
		}

		if (targetUhcPlayer == null) {
			sender.sendMessage(Lang.COMMAND_UHC_PLAYER_NOT_FOUND.replace("%player%", targetName));
			return true;
		}

		Player onlinePlayer;
		try {
			onlinePlayer = targetUhcPlayer.getPlayer();
		} catch (UhcPlayerNotOnlineException e) {
			sender.sendMessage(Lang.COMMAND_UHC_LATESCATTER_OFFLINE.replace("%player%", targetUhcPlayer.getName()));
			return true;
		}

		if (targetUhcPlayer.getState() == PlayerState.PLAYING) {
			sender.sendMessage(Lang.COMMAND_UHC_LATESCATTER_ALREADY_PLAYING.replace("%player%", targetUhcPlayer.getName()));
			return true;
		}

		// Mid-game joiners show up as DEAD spectators, and those are exactly who latescatter is for.
		// Anyone who was actually in the game and died needs the revive cleanup (zombie, timebomb, snapshot).
		if (targetUhcPlayer.getState() == PlayerState.DEAD && targetUhcPlayer.getHasBeenTeleportedToLocation()) {
			sender.sendMessage(Lang.COMMAND_UHC_LATESCATTER_DEAD.replace("%player%", targetUhcPlayer.getName()));
			return true;
		}

		if (args.length >= 3) {
			String teamQuery = args[2];
			UhcTeam targetTeam = tm.getTeamByName(teamQuery);
			if (targetTeam == null) {
				for (UhcTeam team : tm.getUhcTeams()) {
					if (String.valueOf(team.getTeamNumber()).equalsIgnoreCase(teamQuery) || team.getTeamName().equalsIgnoreCase(teamQuery)) {
						targetTeam = team;
						break;
					}
				}
			}

			if (targetTeam != null) {
				try {
					targetTeam.join(targetUhcPlayer);
				} catch (UhcTeamException e) {
					sender.sendMessage(Lang.COMMAND_UHC_LATESCATTER_TEAM_ERROR.replace("%error%", String.valueOf(e.getMessage())));
					return true;
				}
			} else {
				sender.sendMessage(Lang.COMMAND_UHC_LATESCATTER_TEAM_NOT_FOUND.replace("%team%", teamQuery));
				return true;
			}
		} else {
			// Every UhcPlayer starts in their own solo team, so getTeam() is never null here.
			if (targetUhcPlayer.isSolo() && gameManager.getConfig().get(MainConfig.AUTO_ASSIGN_PLAYER_TO_TEAM)) {
				pm.autoAssignPlayerToTeam(targetUhcPlayer);
			}
		}

		pm.lateScatterPlayer(targetUhcPlayer);
		sender.sendMessage(Lang.COMMAND_UHC_LATESCATTER_DONE.replace("%player%", targetUhcPlayer.getName()));
		onlinePlayer.sendMessage(Lang.COMMAND_UHC_LATESCATTER_SCATTERED);
		return true;
	}

	private boolean handleHostSubCommand(CommandSender sender) {
		if (!(sender instanceof Player)) {
			sender.sendMessage(Lang.COMMAND_ONLY_PLAYERS_HOST);
			return true;
		}
		if (gameManager.getGameState() != GameState.WAITING) {
			sender.sendMessage(Lang.COMMAND_UHC_HOST_LOBBY_ONLY);
			return true;
		}

		new HostMenu(gameManager).open((Player) sender);
		return true;
	}

	private boolean handleTimerSubCommand(CommandSender sender, String[] args) {
		if (gameManager.getGameState() != GameState.PLAYING && gameManager.getGameState() != GameState.DEATHMATCH) {
			sender.sendMessage(Lang.COMMAND_PLAYING_ONLY);
			return true;
		}

		if (args.length < 2) {
			sender.sendMessage(Lang.COMMAND_UHC_TIMER_USAGE);
			return true;
		}

		String sub = args[1].toLowerCase();
		switch (sub) {
			case "pause": {
				boolean paused = gameManager.toggleTimerPause();
				if (paused) {
					gameManager.broadcastInfoMessage(Lang.COMMAND_UHC_TIMER_PAUSED_BROADCAST);
					sender.sendMessage(Lang.COMMAND_UHC_TIMER_PAUSED);
				} else {
					gameManager.broadcastInfoMessage(Lang.COMMAND_UHC_TIMER_RESUMED_BROADCAST);
					sender.sendMessage(Lang.COMMAND_UHC_TIMER_RESUMED);
				}
				return true;
			}
			case "set": {
				if (args.length < 3) {
					sender.sendMessage(Lang.COMMAND_UHC_TIMER_SET_USAGE);
					return true;
				}
				Long parsed = parseTimerSeconds(sender, args[2], false);
				if (parsed == null) {
					return true;
				}
				long seconds = parsed;
				gameManager.setTimer(seconds);
				gameManager.broadcastInfoMessage(Lang.COMMAND_UHC_TIMER_SET_BROADCAST.replace("%time%", TimeUtils.getFormattedTime(seconds)));
				sender.sendMessage(Lang.COMMAND_UHC_TIMER_SET.replace("%seconds%", String.valueOf(seconds)).replace("%time%", TimeUtils.getFormattedTime(seconds)));
				return true;
			}
			case "add": {
				if (args.length < 3) {
					sender.sendMessage(Lang.COMMAND_UHC_TIMER_ADD_USAGE);
					return true;
				}
				Long parsed = parseTimerSeconds(sender, args[2], true);
				if (parsed == null) {
					return true;
				}
				long seconds = parsed;
				gameManager.adjustTimer(seconds);
				long current = gameManager.getElapsedTime();
				gameManager.broadcastInfoMessage(Lang.COMMAND_UHC_TIMER_ADD_BROADCAST.replace("%seconds%", (seconds >= 0 ? "+" : "") + seconds));
				sender.sendMessage(Lang.COMMAND_UHC_TIMER_ADD.replace("%seconds%", String.valueOf(seconds)).replace("%time%", TimeUtils.getFormattedTime(current)));
				return true;
			}
			default:
				sender.sendMessage(Lang.COMMAND_UHC_TIMER_USAGE);
				return true;
		}
	}

	// Capped at int range so the PvP countdown (an int) and elapsed + diff can't overflow.
	private Long parseTimerSeconds(CommandSender sender, String input, boolean allowNegative) {
		long seconds;
		try {
			seconds = Long.parseLong(input);
		} catch (NumberFormatException e) {
			sender.sendMessage(Lang.COMMAND_UHC_TIMER_INVALID_NUMBER.replace("%input%", input));
			return null;
		}

		long min = allowNegative ? -Integer.MAX_VALUE : 0;
		if (seconds < min || seconds > Integer.MAX_VALUE) {
			sender.sendMessage(Lang.COMMAND_UHC_TIMER_OUT_OF_RANGE.replace("%min%", String.valueOf(min)).replace("%max%", String.valueOf(Integer.MAX_VALUE)));
			return null;
		}
		return seconds;
	}

}
