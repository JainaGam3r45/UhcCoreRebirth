package com.gmail.val59000mc.snowfall;

import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.projectiles.ProjectileSource;

final class SnowfallListener implements Listener {

	private final SnowfallManager manager;

	SnowfallListener(SnowfallManager manager) {
		this.manager = manager;
	}

	@EventHandler(priority = EventPriority.MONITOR)
	public void onJoin(PlayerJoinEvent event) {
		manager.addPlayer(event.getPlayer());
		manager.scheduleWelcome(event.getPlayer());
	}

	@EventHandler(priority = EventPriority.MONITOR)
	public void onQuit(PlayerQuitEvent event) {
		manager.removePlayer(event.getPlayer());
	}

	// Only hits between entities count as a fight: the cold of a blizzard or a fall isn't one and would mute the snow for nothing
	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	public void onHit(EntityDamageByEntityEvent event) {
		if (event.getEntity() instanceof Player) {
			manager.markCombat((Player) event.getEntity());
		}

		Entity damager = event.getDamager();
		if (damager instanceof Projectile) {
			final ProjectileSource shooter = ((Projectile) damager).getShooter();
			damager = shooter instanceof Entity ? (Entity) shooter : null;
		}
		if (damager instanceof Player) {
			manager.markCombat((Player) damager);
		}
	}

}
