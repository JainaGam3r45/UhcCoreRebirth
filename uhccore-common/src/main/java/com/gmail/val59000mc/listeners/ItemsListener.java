package com.gmail.val59000mc.listeners;

import com.gmail.val59000mc.UhcCore;
import com.gmail.val59000mc.configuration.MainConfig;
import com.gmail.val59000mc.customitems.*;
import com.gmail.val59000mc.exceptions.UhcTeamException;
import com.gmail.val59000mc.game.GameManager;
import com.gmail.val59000mc.game.GameState;
import com.gmail.val59000mc.game.handlers.ScoreboardHandler;
import com.gmail.val59000mc.languages.Lang;
import com.gmail.val59000mc.players.*;
import com.gmail.val59000mc.scenarios.ScenarioManager;
import com.gmail.val59000mc.utils.UniversalMaterial;
import net.wesjd.anvilgui.AnvilGUI;

import java.util.Collections;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.block.BrewingStand;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.Event.Result;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.inventory.*;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.inventory.BrewerInventory;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public class ItemsListener implements Listener {

	private final GameManager gameManager;
	private final MainConfig config;
	private final PlayerManager playerManager;
	private final TeamManager teamManager;
	private final ScenarioManager scenarioManager;
	private final ScoreboardHandler scoreboardHandler;

	public ItemsListener(
			GameManager gameManager,
			MainConfig config,
			PlayerManager playerManager,
			TeamManager teamManager,
			ScenarioManager scenarioManager,
			ScoreboardHandler scoreboardHandler) {
		this.gameManager = gameManager;
		this.config = config;
		this.playerManager = playerManager;
		this.teamManager = teamManager;
		this.scenarioManager = scenarioManager;
		this.scoreboardHandler = scoreboardHandler;
	}

	@EventHandler(priority = EventPriority.HIGHEST)
	public void onRightClickItem(PlayerInteractEvent event){
		if (event.useItemInHand() == Result.DENY) {
			return;
		}

		if (
				event.getAction() != Action.RIGHT_CLICK_AIR &&
				event.getAction() != Action.RIGHT_CLICK_BLOCK
		){
			return;
		}

		Player player = event.getPlayer();
		UhcPlayer uhcPlayer = playerManager.getUhcPlayer(player);
		// The item of this click, so the off hand event of 1.9+ gets its own item and not the main hand one
		ItemStack hand = event.getItem();
		boolean gameItemInHand = hand != null && GameItem.isGameItem(hand);

		// A chest a scenario put there (the Santa's Presents one) has to open, the book or compass in hand would eat the click
		if (event.getAction() == Action.RIGHT_CLICK_BLOCK && scenarioManager.claimsBlock(event.getClickedBlock())){
			if (gameItemInHand){
				event.setUseItemInHand(Result.DENY);
			}
			return;
		}

		if (gameItemInHand){
			event.setCancelled(true);
			// 1.19.4+ swaps armor on right click on the client side too, make it look like nothing happened
			player.updateInventory();
			GameItem gameItem = GameItem.getGameItem(hand);
			handleGameItemInteract(gameItem, player, uhcPlayer, hand);
			return;
		}

		GameState state = gameManager.getGameState();
		if ((state == GameState.PLAYING || state == GameState.DEATHMATCH)
				&& UhcItems.isRegenHeadItem(hand)
				&& uhcPlayer.getState().equals(PlayerState.PLAYING)
				&& (event.getAction() == Action.RIGHT_CLICK_AIR
				|| event.getAction() == Action.RIGHT_CLICK_BLOCK)
		) {
			event.setCancelled(true);
			uhcPlayer.getTeam().regenTeam(config.get(MainConfig.DOUBLE_REGEN_HEAD));
			player.getInventory().remove(hand);
		}
	}

	@EventHandler(priority = EventPriority.HIGHEST)
	public void onClickInInventory(InventoryClickEvent event){
		// NOTE: We don't check e.isCancelled() here, because we are interested
		// in the click itself, rather than the outcome, which is what the
		// cancellation refers to. Even if the click event was cancelled,
		// it might still be a valid click, as far as we are concerned.

		// If we were to ignore cancelled events, it would mean that players
		// in spectator mode become unable to interact with the inventory menu.
		// Spigot always calls setCancelled(true) for an InventoryClickEvent
		// that was created by a player in spectator mode, and there is no way
		// to tell this cancellation apart from other cancellations.
		// Reference: https://hub.spigotmc.org/stash/projects/SPIGOT/repos/craftbukkit/commits/d4eaf226f97d66f35f4a62bf07626646ea2ec0b0

		ItemStack item = event.getCurrentItem();
		Player player = (Player) event.getWhoClicked();
		UhcPlayer uhcPlayer = playerManager.getUhcPlayer(player);

		// The kit menu is recognised by its inventory holder, not by its title or the item names:
		// both are configurable now. Every click in it is cancelled, shift clicks and number keys
		// from the player's own inventory included, otherwise items could be dropped into the menu.
		if (KitsManager.isKitMenu(event.getInventory())){
			event.setCancelled(true);
			KitsManager.handleKitMenuClick(event, uhcPlayer);
			return;
		}

		// Same for the scenario menus, found by their holder and not by the title they have in lang.yml.
		if (scenarioManager.isScenarioMenu(event.getInventory())){
			event.setCancelled(true);
			scenarioManager.handleMenuClick(event, uhcPlayer);
			return;
		}

		// Stop players from moving game items in their inventory.
		// Above item == null check as item is null on hotbar swap.
		if (gameManager.getGameState() == GameState.WAITING && (event.getAction() == InventoryAction.HOTBAR_SWAP || movesGameItem(event, player))){
			event.setCancelled(true);
		}

		// Only handle clicked items.
		if (item == null){
			return;
		}

		// Listen for GameItems
		if (gameManager.getGameState() == GameState.WAITING){
			if (GameItem.isGameItem(item)){
				event.setCancelled(true);
				handleGameItemInteract(GameItem.getGameItem(item), player, uhcPlayer, item);
			}
		}

		if (event.getView().getTitle().equals(Lang.TEAM_INVENTORY_INVITE_PLAYER)){
			if (item.getType() != UniversalMaterial.PLAYER_HEAD_ITEM.getType() || !item.hasItemMeta()){
				return;
			}

			event.setCancelled(true);
			player.closeInventory();

			String playerName = item.getItemMeta().getDisplayName().replace(ChatColor.GREEN.toString(), "");
			player.performCommand("team invite " + playerName);
		}

		if (event.getView().getTitle().equals(Lang.TEAM_INVENTORY_TEAM_VIEW)){
			if (item.getType() == UniversalMaterial.PLAYER_HEAD_ITEM.getType() && item.hasItemMeta()){
				event.setCancelled(true);
			}
		}

		if (UhcItems.isTeamSkullItem(item)){
			event.setCancelled(true);

			UhcTeam team = teamManager.getTeamByName(item.getItemMeta().getDisplayName());

			// Click on a player head to reply to invite
			if(event.getView().getTitle().equals(Lang.TEAM_INVENTORY_INVITES)){
				if (team == null){
					player.sendMessage(Lang.TEAM_MESSAGE_NO_LONGER_EXISTS);
				}else{
					UhcItems.openTeamReplyInviteInventory(player, team);
				}
			}
			// Open team view inventory
			else{
				if (team == null){
					player.sendMessage(Lang.TEAM_MESSAGE_NO_LONGER_EXISTS);
				}else{
					UhcItems.openTeamViewInventory(player, team);
				}
			}
		}

		if(event.getView().getTitle().equals(Lang.TEAM_INVENTORY_COLOR)){
			event.setCancelled(true);

			if (item.hasItemMeta() && item.getItemMeta().hasLore()){
				player.closeInventory();

				final ChatColor selectedColor = getSelectedColor(event);
				if (selectedColor == null) {
					return;
				}

				// check if already used by this team
				if (uhcPlayer.getTeam().getColor() == selectedColor) {
					uhcPlayer.sendMessage(Lang.TEAM_MESSAGE_COLOR_ALREADY_SELECTED);
					return;
				}

				// assign color and update color on tab
				uhcPlayer.getTeam().setColor(selectedColor);
				scoreboardHandler.updateTeamOnTab(uhcPlayer.getTeam());

				uhcPlayer.sendMessage(Lang.TEAM_MESSAGE_COLOR_CHANGED);
				return;
			}
		}

		if(event.getView().getTitle().equals(Lang.ITEMS_CRAFT_BOOK_INVENTORY)){
			event.setCancelled(true);

			if(CraftsManager.isCraftItem(item)){
				player.closeInventory();
				Craft craft = CraftsManager.getCraftByDisplayName(item.getItemMeta().getDisplayName());
				if(!config.get(MainConfig.ENABLE_CRAFTS_PERMISSIONS) || (config.get(MainConfig.ENABLE_CRAFTS_PERMISSIONS) && player.hasPermission("uhc-core.craft."+craft.getName()))){
					CraftsManager.openCraftInventory(player,craft);
				}else{
					player.sendMessage(Lang.ITEMS_CRAFT_NO_PERMISSION.replace("%craft%", craft.getName()));
				}
			}

			if(CraftsManager.isCraftBookBackItem(item)){
				event.setCancelled(true);
				player.closeInventory();
				CraftsManager.openCraftBookInventory(player);
			}

		}

		handleBrewingInventory(event);
	}

	@EventHandler(priority = EventPriority.HIGHEST)
	public void onInventoryDrag(InventoryDragEvent event) {
		if (KitsManager.isKitMenu(event.getInventory()) || scenarioManager.isScenarioMenu(event.getInventory())) {
			event.setCancelled(true);
			return;
		}

		if (gameManager.getGameState() == GameState.WAITING && dragsGameItem(event)) {
			event.setCancelled(true);
			return;
		}

		handleBrewingInventory(event);
	}

	// What the click carries or sends somewhere else: the cursor, or the hotbar slot of a number key swap.
	// The clicked item itself is handled below, and F in an inventory (1.16+) swaps the hovered item, so that one is covered too.
	private boolean movesGameItem(InventoryClickEvent event, Player player) {
		ItemStack cursor = event.getCursor();
		if (cursor != null && GameItem.isGameItem(cursor)) {
			return true;
		}

		int button = event.getHotbarButton();
		if (button < 0) {
			return false;
		}
		ItemStack hotbarItem = player.getInventory().getItem(button);
		return hotbarItem != null && GameItem.isGameItem(hotbarItem);
	}

	private boolean dragsGameItem(InventoryDragEvent event) {
		ItemStack cursor = event.getOldCursor();
		return cursor != null && GameItem.isGameItem(cursor);
	}

	private void handleBrewingInventory(InventoryInteractEvent event) {
		// Ban level 2 potions
		if(event.getInventory().getType().equals(InventoryType.BREWING) && config.get(MainConfig.BAN_LEVEL_TWO_POTIONS)){
			final BrewerInventory inv = (BrewerInventory) event.getInventory();
			final HumanEntity human = event.getWhoClicked();
			Bukkit.getScheduler().runTaskLater(UhcCore.getPlugin(), new CheckBrewingStandAfterClick(inv.getHolder(), human),1);
		}
	}

	private ChatColor getSelectedColor(InventoryClickEvent clickEvent) {
		// Temporary workaround until we refactor the GUI menu code
		// See UhcItems#openTeamColorInventory
		if (clickEvent.getClickedInventory() != clickEvent.getView().getTopInventory()) {
			return null;
		}
		switch (clickEvent.getSlot()) {
			case 0: return ChatColor.RED;
			case 1: return ChatColor.BLUE;
			case 2: return ChatColor.DARK_GREEN;
			case 3: return ChatColor.DARK_AQUA;
			case 4: return ChatColor.DARK_PURPLE;
			case 5: return ChatColor.YELLOW;
			case 6: return ChatColor.GOLD;
			case 7: return ChatColor.GREEN;
			case 8: return ChatColor.AQUA;
			case 9: return ChatColor.LIGHT_PURPLE;
			default: return null;
		}
	}

	private void handleGameItemInteract(GameItem gameItem, Player player, UhcPlayer uhcPlayer, ItemStack item){
		switch (gameItem){
			case TEAM_SELECTION:
				UhcItems.openTeamMainInventory(player, uhcPlayer);
				break;
			case TEAM_SETTINGS:
				UhcItems.openTeamSettingsInventory(player);
				break;
			case KIT_SELECTION:
				KitsManager.openKitSelectionInventory(player);
				break;
			case CUSTOM_CRAFT_BOOK:
				CraftsManager.openCraftBookInventory(player);
				break;
			case TEAM_COLOR_SELECTION:
				UhcItems.openTeamColorInventory(player);
				break;
			case TEAM_RENAME:
				openTeamRenameGUI(player, uhcPlayer.getTeam());
				break;
			case SCENARIO_VIEWER:
				Inventory inv;
				if (config.get(MainConfig.ENABLE_SCENARIO_VOTING)){
					inv = scenarioManager.getScenarioVoteInventory(uhcPlayer);
				}else {
					inv = scenarioManager.getScenarioMainInventory(player.hasPermission("uhc-core.scenarios.edit"));
				}
				player.openInventory(inv);
				break;
			case BUNGEE_ITEM:
				playerManager.sendPlayerToBungeeServer(player);
				break;
			case COMPASS_ITEM:
				uhcPlayer.pointCompassToNextPlayer(config.get(MainConfig.PLAYING_COMPASS_MODE), config.get(MainConfig.PLAYING_COMPASS_COOLDOWN));
				break;
			case TEAM_READY:
			case TEAM_NOT_READY:
				uhcPlayer.getTeam().changeReadyState();
				UhcItems.openTeamSettingsInventory(player);
				break;
			case TEAM_INVITE_PLAYER:
				UhcItems.openTeamInviteInventory(player);
				break;
			case TEAM_INVITE_PLAYER_SEARCH:
				openTeamInviteGUI(player);
				break;
			case TEAM_VIEW_INVITES:
				UhcItems.openTeamInvitesInventory(player, uhcPlayer);
				break;
			case TEAM_INVITE_ACCEPT:
				handleTeamInviteReply(uhcPlayer, item, true);
				player.closeInventory();
				break;
			case TEAM_INVITE_DENY:
				handleTeamInviteReply(uhcPlayer, item, false);
				player.closeInventory();
				break;
			case TEAM_LEAVE:
				try {
					UhcTeam oldTeam = uhcPlayer.getTeam();
					oldTeam.leave(uhcPlayer);

					scoreboardHandler.updatePlayerOnTab(uhcPlayer);
					scoreboardHandler.updateTeamOnTab(oldTeam);
				} catch (UhcTeamException ignored) {
					uhcPlayer.sendMessage(Lang.TEAM_MESSAGE_CANT_LEAVE);
				}
				break;
			case TEAM_LIST:
				UhcItems.openTeamsListInventory(player);
				break;
		}
	}

	private void handleTeamInviteReply(UhcPlayer uhcPlayer, ItemStack item, boolean accepted){
		if (!item.hasItemMeta()){
			uhcPlayer.sendMessage(Lang.TEAM_MESSAGE_INVITE_REPLY_ERROR);
			return;
		}

		ItemMeta meta = item.getItemMeta();

		if (!meta.hasLore()){
			uhcPlayer.sendMessage(Lang.TEAM_MESSAGE_INVITE_REPLY_ERROR);
			return;
		}

		if (meta.getLore().size() != 2){
			uhcPlayer.sendMessage(Lang.TEAM_MESSAGE_INVITE_REPLY_ERROR);
			return;
		}

		String line = meta.getLore().get(1).replace(ChatColor.DARK_GRAY.toString(), "");
		UhcTeam team = teamManager.getTeamByName(line);

		if (team == null){
			uhcPlayer.sendMessage(Lang.TEAM_MESSAGE_NO_LONGER_EXISTS);
			return;
		}

		teamManager.replyToTeamInvite(uhcPlayer, team, accepted);
	}

	private void openTeamRenameGUI(Player player, UhcTeam team) {
		new AnvilGUI.Builder()
			.plugin(UhcCore.getPlugin())
			.title(Lang.TEAM_INVENTORY_RENAME)
			.text(team.getTeamName())
			.itemLeft(new ItemStack(Material.NAME_TAG))
			.onClick((slot, stateSnapshot) -> {
				if (slot != AnvilGUI.Slot.OUTPUT) {
					return Collections.emptyList();
				}
				final String renameResult = teamManager.renameTeam(team, stateSnapshot.getText());
				scoreboardHandler.updateTeamOnTab(team);
				stateSnapshot.getPlayer().sendMessage(renameResult);
				return Collections.singletonList(AnvilGUI.ResponseAction.close());
			})
			.open(player);
	}

	private void openTeamInviteGUI(Player player) {
		new AnvilGUI.Builder()
			.plugin(UhcCore.getPlugin())
			.title(Lang.TEAM_INVENTORY_INVITE_PLAYER)
			.text("Enter name ...")
			.itemLeft(new ItemStack(Material.NAME_TAG))
			.onClick((slot, stateSnapshot) -> {
				if (slot != AnvilGUI.Slot.OUTPUT) {
					return Collections.emptyList();
				}
				final String inviteResult = teamManager.sendInvite(stateSnapshot.getPlayer(), stateSnapshot.getText());
				stateSnapshot.getPlayer().sendMessage(inviteResult);
				return Collections.singletonList(AnvilGUI.ResponseAction.close());
			})
			.open(player);
	}

	@EventHandler(priority = EventPriority.HIGHEST)
	public void onHopperEvent(InventoryMoveItemEvent event) {
		if (event.isCancelled()) {
			return;
		}

		Inventory inv = event.getDestination();
		if(inv.getType().equals(InventoryType.BREWING) && config.get(MainConfig.BAN_LEVEL_TWO_POTIONS) && inv.getHolder() instanceof BrewingStand){
			Bukkit.getScheduler().runTaskLater(UhcCore.getPlugin(), new CheckBrewingStandAfterClick((BrewingStand) inv.getHolder(), null),1);
		}

	}

	private static class CheckBrewingStandAfterClick implements Runnable{
		private final BrewingStand stand;
		private final HumanEntity human;

		private CheckBrewingStandAfterClick(BrewingStand stand, HumanEntity human) {
			this.stand = stand;
			this.human = human;
		}

		@Override
		public void run(){
			ItemStack ingredient = stand.getInventory().getIngredient();
			if(ingredient != null && ingredient.getType().equals(Material.GLOWSTONE_DUST)){
				if(human != null){
					human.sendMessage(Lang.ITEMS_POTION_BANNED);
				}

				stand.getLocation().getWorld().dropItem(stand.getLocation(), ingredient.clone());
				stand.getInventory().setIngredient(new ItemStack(Material.AIR));
			}
		}
	}

	@EventHandler(priority = EventPriority.HIGHEST)
	public void onPlayerDropItem(PlayerDropItemEvent event) {
		if (event.isCancelled()) {
			return;
		}

		ItemStack item = event.getItemDrop().getItemStack();

		if (gameManager.getGameState() == GameState.WAITING && GameItem.isGameItem(item)){
			event.setCancelled(true);
		}
	}

	// The interact cancel should already stop this, a plugin with a later say could undo it
	@EventHandler(priority = EventPriority.HIGHEST)
	public void onGameItemPlace(BlockPlaceEvent event) {
		if (GameItem.isGameItem(event.getItemInHand())) {
			event.setCancelled(true);
		}
	}

	@EventHandler
	public void onPlayerItemConsume(PlayerItemConsumeEvent e){
		if (e.getItem() == null) return;

		if (GameItem.isGameItem(e.getItem())){
			e.setCancelled(true);
			return;
		}

		Craft craft = CraftsManager.getCraft(e.getItem());
		if (craft != null){
			for (Craft.OnConsumeListener listener : craft.getOnConsumeListeners()) {
				if (listener.onConsume(playerManager.getUhcPlayer(e.getPlayer()))) {
					e.setCancelled(true);
					return;
				}
			}
		}

		if (e.getItem().isSimilar(UhcItems.createGoldenHead())){
			e.getPlayer().addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, 200, 1));
		}
	}
}
