package com.gmail.val59000mc.listeners;

import com.gmail.val59000mc.customitems.GameItem;
import com.gmail.val59000mc.game.GameManager;
import com.gmail.val59000mc.game.GameState;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;
import org.bukkit.inventory.ItemStack;

// Own class because there is no off hand in 1.8, and a missing event class in ItemsListener would break all of it there.
public class HandSwapListener implements Listener {

	private final GameManager gameManager;

	public HandSwapListener(GameManager gameManager) {
		this.gameManager = gameManager;
	}

	@EventHandler(priority = EventPriority.HIGHEST)
	public void onSwapHands(PlayerSwapHandItemsEvent event) {
		if (gameManager.getGameState() != GameState.WAITING) {
			return;
		}

		if (isGameItem(event.getMainHandItem()) || isGameItem(event.getOffHandItem())) {
			event.setCancelled(true);
		}
	}

	private boolean isGameItem(ItemStack item) {
		return item != null && GameItem.isGameItem(item);
	}
}
