package com.gmail.val59000mc.commands;

import com.gmail.val59000mc.exceptions.UhcPlayerDoesNotExistException;
import com.gmail.val59000mc.languages.Lang;
import com.gmail.val59000mc.players.PlayerState;
import com.gmail.val59000mc.players.PlayerManager;
import com.gmail.val59000mc.players.UhcPlayer;
import com.gmail.val59000mc.scenarios.Scenario;
import com.gmail.val59000mc.scenarios.ScenarioManager;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class TeamInventoryCommandExecutor implements CommandExecutor{

	private final PlayerManager playerManager;
	private final ScenarioManager scenarioManager;

	public TeamInventoryCommandExecutor(PlayerManager playerManager, ScenarioManager scenarioManager){
		this.playerManager = playerManager;
		this.scenarioManager = scenarioManager;
	}

	@Override
	public boolean onCommand(CommandSender sender, Command command, String s, String[] args) {
		if (!(sender instanceof Player)){
			sender.sendMessage(Lang.COMMAND_ONLY_PLAYERS);
			return true;
		}
		Player player = (Player) sender;

		if (!scenarioManager.isEnabled(Scenario.TEAM_INVENTORY)){
			player.sendMessage(Lang.SCENARIO_TEAMINVENTORY_DISABLED);
			return true;
		}

		UhcPlayer uhcPlayer = playerManager.getUhcPlayer(player);

		if (args.length == 1 && player.hasPermission("scenarios.teaminventory.other")){
			try {
				uhcPlayer = playerManager.getUhcPlayer(args[0]);
			}catch (UhcPlayerDoesNotExistException ex){
				player.sendMessage(Lang.COMMAND_TEAMINVENTORY_PLAYER_NOT_FOUND);
				return true;
			}

			if (uhcPlayer.getState() != PlayerState.PLAYING){
				player.sendMessage(Lang.COMMAND_TEAMINVENTORY_PLAYER_NOT_PLAYING);
				return true;
			}
		}

		if (uhcPlayer.getState() != PlayerState.PLAYING){
			player.sendMessage(Lang.SCENARIO_TEAMINVENTORY_ERROR);
			return true;
		}

		player.sendMessage(Lang.SCENARIO_TEAMINVENTORY_OPEN);
		player.openInventory(uhcPlayer.getTeam().getTeamInventory());
		return true;
	}

}
