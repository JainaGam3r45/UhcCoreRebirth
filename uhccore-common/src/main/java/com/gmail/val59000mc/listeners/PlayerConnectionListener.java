package com.gmail.val59000mc.listeners;

import com.gmail.val59000mc.UhcCore;
import com.gmail.val59000mc.configuration.MainConfig;
import com.gmail.val59000mc.exceptions.UhcPlayerJoinException;
import com.gmail.val59000mc.exceptions.UhcTeamException;
import com.gmail.val59000mc.game.GameManager;
import com.gmail.val59000mc.game.GameState;
import com.gmail.val59000mc.game.handlers.PlayerDeathHandler;
import com.gmail.val59000mc.game.handlers.ScoreboardHandler;
import com.gmail.val59000mc.languages.Lang;
import com.gmail.val59000mc.players.PlayerState;
import com.gmail.val59000mc.players.PlayerManager;
import com.gmail.val59000mc.players.UhcPlayer;
import com.gmail.val59000mc.players.UhcTeam;
import com.gmail.val59000mc.tasks.KillDisconnectedPlayerTask;
import com.gmail.val59000mc.utils.UpdateChecker;

import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerLoginEvent;
import org.bukkit.event.player.PlayerLoginEvent.Result;
import org.bukkit.event.player.PlayerQuitEvent;

public class PlayerConnectionListener implements Listener{

	private final GameManager gameManager;
	private final PlayerManager playerManager;
	private final PlayerDeathHandler playerDeathHandler;
	private final ScoreboardHandler scoreboardHandler;

	public PlayerConnectionListener(GameManager gameManager, PlayerManager playerManager, PlayerDeathHandler playerDeathHandler, ScoreboardHandler scoreboardHandler){
		this.gameManager = gameManager;
		this.playerManager = playerManager;
		this.playerDeathHandler = playerDeathHandler;
		this.scoreboardHandler = scoreboardHandler;
	}

	@EventHandler(priority=EventPriority.HIGHEST)
	public void onPlayerLogin(PlayerLoginEvent event){
		// Player is not allowed to join so don't create UhcPlayer. (Server full, whitelist, ban, ...)
		if (event.getResult() != Result.ALLOWED){
			return;
		}

		try{
			boolean allowedToJoin = playerManager.isPlayerAllowedToJoin(event.getPlayer());

			if (allowedToJoin){
				// Create player if not existent.
				playerManager.getOrCreateUhcPlayer(event.getPlayer());
			}else{
				throw new UhcPlayerJoinException("An unexpected error as occured.");
			}
		}catch(final UhcPlayerJoinException e){
			event.setKickMessage(e.getMessage());
			event.setResult(Result.KICK_OTHER);
		}
	}

	@EventHandler(priority=EventPriority.HIGHEST)
	public void onPlayerJoin(final PlayerJoinEvent event){
		Bukkit.getScheduler().runTaskLater(UhcCore.getPlugin(), () -> {
			playerManager.playerJoinsTheGame(event.getPlayer());
			UpdateChecker.notifyPlayerIfAdmin(event.getPlayer());
		}, 1);
	}

	@EventHandler(priority=EventPriority.HIGHEST)
	public void onPlayerDisconnect(PlayerQuitEvent event){
		if(gameManager.getGameState().equals(GameState.WAITING) || gameManager.getGameState().equals(GameState.STARTING)){
			UhcPlayer uhcPlayer = playerManager.getUhcPlayer(event.getPlayer());

			if(gameManager.getGameState().equals(GameState.STARTING)){
				playerManager.setPlayerSpectateAtLobby(uhcPlayer);
				gameManager.broadcastInfoMessage(Lang.PLAYERS_LEFT_WHILE_STARTING.replace("%player%", uhcPlayer.getName()));
				if (gameManager.getConfig().get(MainConfig.STRIKE_LIGHTNING_ON_DEATH)) {
					playerManager.strikeLightning(uhcPlayer);
				}
			}

			try{
				UhcTeam oldTeam = uhcPlayer.getTeam();
				oldTeam.leave(uhcPlayer);

				scoreboardHandler.updatePlayerOnTab(uhcPlayer);
				scoreboardHandler.updateTeamOnTab(oldTeam);
			}catch (UhcTeamException e){
				// Nothing
			}

			// The team can be freed because we are removing its only player
			gameManager.getTeamManager().freeTeamNumber(uhcPlayer.getTeam());
			playerManager.getPlayersList().remove(uhcPlayer);
		}

		if(gameManager.getGameState().equals(GameState.PLAYING) || gameManager.getGameState().equals(GameState.DEATHMATCH)){
			UhcPlayer uhcPlayer = playerManager.getUhcPlayer(event.getPlayer());
			if(gameManager.getConfig().get(MainConfig.ENABLE_KILL_DISCONNECTED_PLAYERS) && uhcPlayer.getState().equals(PlayerState.PLAYING)){

				KillDisconnectedPlayerTask killDisconnectedPlayerTask = new KillDisconnectedPlayerTask(
						playerDeathHandler, event.getPlayer().getUniqueId(),
						gameManager.getConfig().get(MainConfig.MAX_DISCONNECT_PLAYERS_TIME),
						event.getPlayer().getLocation()
				);

				Bukkit.getScheduler().runTaskLater(UhcCore.getPlugin(), killDisconnectedPlayerTask,1);
			}
			if(gameManager.getConfig().get(MainConfig.SPAWN_OFFLINE_PLAYERS) && uhcPlayer.getState().equals(PlayerState.PLAYING)){
				playerManager.spawnOfflineZombieFor(event.getPlayer());
			}
			playerManager.checkIfRemainingPlayers();
		}
	}

}
