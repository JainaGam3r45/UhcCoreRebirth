package com.gmail.val59000mc.commands;

import com.gmail.val59000mc.customitems.UhcItems;
import com.gmail.val59000mc.exceptions.UhcPlayerDoesNotExistException;
import com.gmail.val59000mc.game.GameManager;
import com.gmail.val59000mc.game.GameState;
import com.gmail.val59000mc.languages.Lang;
import com.gmail.val59000mc.players.PlayerManager;
import com.gmail.val59000mc.players.UhcPlayer;
import com.gmail.val59000mc.players.UhcTeam;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class TeamCommandExecutor implements CommandExecutor{

	private final GameManager gameManager;

	public TeamCommandExecutor(GameManager gameManager){
		this.gameManager = gameManager;
	}

	@Override
	public boolean onCommand(CommandSender sender, Command command, String label, String[] args){
		if (!(sender instanceof Player)){
			sender.sendMessage(Lang.COMMAND_ONLY_PLAYERS);
			return true;
		}

		Player player = (Player) sender;
		PlayerManager pm = gameManager.getPlayerManager();
		UhcPlayer uhcPlayer = pm.getUhcPlayer(player);

		if (args.length == 0){
			sender.sendMessage(Lang.COMMAND_USAGE.replace("%usage%", command.getUsage().replace("<command>", label)));
			return true;
		}

		// Don't allow the creation of teams during the game.
		if (gameManager.getGameState() != GameState.WAITING){
			return true;
		}

		String subCommand = args[0].toLowerCase();

		if (subCommand.equals("invite")){
			if (args.length != 2){
				player.sendMessage(Lang.COMMAND_TEAM_INVITE_USAGE);
				return true;
			}

			String inviteeName = args[1];
			String inviteResult = gameManager.getTeamManager().sendInvite(uhcPlayer, inviteeName);
			player.sendMessage(inviteResult);
			return true;
		}

		if (subCommand.equals("invite-reply")){
			if (args.length != 2){
				player.sendMessage(Lang.COMMAND_TEAM_INVITE_REPLY_USAGE);
				return true;
			}

			UhcPlayer teamLeader;

			try{
				teamLeader = pm.getUhcPlayer(args[1]);
			}catch (UhcPlayerDoesNotExistException ex){
				player.sendMessage(Lang.TEAM_MESSAGE_PLAYER_NOT_ONLINE.replace("%player%", args[1]));
				return true;
			}

			UhcTeam team = teamLeader.getTeam();

			if (!uhcPlayer.getTeamInvites().contains(team)){
				uhcPlayer.sendMessage(Lang.COMMAND_TEAM_NO_INVITE);
				return true;
			}

			UhcItems.openTeamReplyInviteInventory(player, team);
			return true;
		}

		player.sendMessage(Lang.COMMAND_TEAM_INVALID_SUBCOMMAND);
		return true;
	}

}
