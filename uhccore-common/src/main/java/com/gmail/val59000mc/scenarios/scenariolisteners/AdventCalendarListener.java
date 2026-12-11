package com.gmail.val59000mc.scenarios.scenariolisteners;

import com.gmail.val59000mc.configuration.MainConfig;
import com.gmail.val59000mc.customitems.ConfigItems;
import com.gmail.val59000mc.events.UhcStartedEvent;
import com.gmail.val59000mc.exceptions.UhcPlayerNotOnlineException;
import com.gmail.val59000mc.players.UhcPlayer;
import com.gmail.val59000mc.scenarios.Option;
import com.gmail.val59000mc.scenarios.ScenarioListener;
import com.gmail.val59000mc.utils.ActionBarHud;
import com.gmail.val59000mc.utils.ScenarioBar;
import com.gmail.val59000mc.utils.ScenarioFx;
import com.gmail.val59000mc.utils.TimeUtils;
import com.gmail.val59000mc.utils.UniversalSound;
import com.gmail.val59000mc.utils.WinterDrop;
import org.bukkit.Color;
import org.bukkit.FireworkEffect;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.logging.Logger;

/**
 * Every few minutes a new door of the calendar opens and every player gets the same gift. With the default interval the
 * last door opens exactly when the deathmatch starts.
 * <p>
 * Doors follow the game clock ({@link #onSecond(long)}), so pausing the timer or moving it with /uhccore timer moves the doors
 * with it. A door that a timer jump skips is opened a second later, one per second.
 */
public class AdventCalendarListener extends ScenarioListener {

	private static final Logger LOGGER = Logger.getLogger(AdventCalendarListener.class.getCanonicalName());

	private static final String HUD_CHANNEL = "advent_calendar";
	private static final int HUD_PRIORITY = 10;
	// Used when the interval is "auto" and there is no deathmatch to line the last door up with.
	private static final long FALLBACK_INTERVAL_SECONDS = 180;

	@Option(min = 1, max = 100)
	private int doors = 24;
	// "auto" or a number of seconds
	@Option
	private String interval = "auto";
	// countdown (bar in the last seconds before each door), always, or off
	@Option
	private String hud = "countdown";
	@Option(key = "countdown-seconds", min = 1)
	private int countdownSeconds = 15;
	@Option(key = "sunday-every", min = 0)
	private int sundayEvery = 7;
	@Option(key = "winter-loot")
	private boolean winterLoot = true;
	@Option(key = "rewards.normal")
	private List<?> normalRewards = new ArrayList<>();
	@Option(key = "rewards.sunday")
	private List<?> sundayRewards = new ArrayList<>();
	@Option(key = "rewards.final")
	private List<?> finalRewards = new ArrayList<>();

	private List<ItemStack> normalGifts = new ArrayList<>();
	private List<ItemStack> sundayGifts = new ArrayList<>();
	private List<ItemStack> finalGifts = new ArrayList<>();

	// -1 until the first second of the clock, then the number of doors already open
	private int opened = -1;
	// Gifts of players who were offline when a door opened, delivered when they come back
	private final Map<UUID, List<ItemStack>> mailbox = new HashMap<>();
	private ScenarioBar bar;

	@Override
	protected Map<String, String> defaultMessages() {
		final Map<String, String> messages = new LinkedHashMap<>();
		messages.put("start-title", "&c&lAdvent Calendar");
		messages.put("start-subtitle", "&7%doors% doors, a new one every %interval%");
		messages.put("start-subtitle-deathmatch", "&7%doors% doors, the last one opens with the deathmatch");
		messages.put("door-title", "&c&lDOOR %door%");
		messages.put("door-subtitle", "&7You got &f%gift%");
		messages.put("sunday-title", "&6&lDOOR %door%");
		messages.put("final-title", "&2&lMERRY CHRISTMAS!");
		messages.put("final-subtitle", "&7The last door is open: &f%gift%");
		messages.put("door-chat", "&c[%scenario%] &fDoor %door%/%doors%: &7%gift%");
		messages.put("bar", "&c&lDoor %door%/%doors% &7in &f%time%");
		messages.put("mail", "&c[%scenario%] &aYour gifts were waiting for you: &f%gift%");
		messages.put("overflow", "&c[%scenario%] &eYour inventory was full, the rest is at your feet");
		return messages;
	}

	@Override
	public void onEnable() {
		normalGifts = ConfigItems.parseList(normalRewards, "scenarios.yml advent_calendar.rewards.normal");
		sundayGifts = ConfigItems.parseList(sundayRewards, "scenarios.yml advent_calendar.rewards.sunday");
		finalGifts = ConfigItems.parseList(finalRewards, "scenarios.yml advent_calendar.rewards.final");

		if (winterLoot) {
			sundayGifts.addAll(WinterDrop.sundayGift());
		}
		if (normalGifts.isEmpty() && sundayGifts.isEmpty() && finalGifts.isEmpty()) {
			LOGGER.warning("The Advent Calendar has no gifts to give, check advent_calendar.rewards in scenarios.yml");
		}

		if (ScenarioFx.supportsBossBars() && usesBar()) {
			bar = new ScenarioBar("", "RED");
			onCleanup(() -> bar.hideAll());
		}
		onCleanup(() -> ActionBarHud.clearChannel(HUD_CHANNEL));
	}

	@EventHandler
	public void onGameStarted(UhcStartedEvent event) {
		final boolean lineUp = usesAutoInterval() && getConfiguration().get(MainConfig.ENABLE_DEATHMATCH);
		final String subtitle = lineUp
				? message("start-subtitle-deathmatch", "%doors%", String.valueOf(doors))
				: message("start-subtitle", "%doors%", String.valueOf(doors), "%interval%", formatInterval(currentInterval()));

		for (UhcPlayer uhcPlayer : getPlayerManager().getOnlinePlayingPlayers()) {
			try {
				ScenarioFx.title(uhcPlayer.getPlayer(), message("start-title"), subtitle, 10, 70, 20);
			} catch (UhcPlayerNotOnlineException ignored) {
				// Left between the list and the title
			}
		}
	}

	@Override
	public void onSecond(long elapsed) {
		final double interval = currentInterval();
		final int due = (int) Math.min(doors, Math.floor(elapsed / interval));

		if (opened < 0) {
			// First second of the clock: a scenario switched on mid-game doesn't hand out the doors it missed
			opened = due;
		} else if (opened < due) {
			opened++;
			openDoor(opened);
		}

		updateCountdown(elapsed, interval);
	}

	@Override
	public void onDeathmatchStart() {
		// The interval lines the last door up with this moment, make sure it is exactly now and not a second late
		if (usesAutoInterval() && opened >= 0 && opened < doors) {
			opened = doors;
			openDoor(opened);
		}
	}

	@EventHandler
	public void onPlayerJoin(PlayerJoinEvent event) {
		final Player player = event.getPlayer();
		final List<ItemStack> waiting = mailbox.remove(player.getUniqueId());
		if (waiting == null) {
			return;
		}

		final UhcPlayer uhcPlayer = getPlayerManager().getUhcPlayer(player);
		if (!uhcPlayer.isPlaying()) {
			return;
		}
		// A second later: the plugin sets the player up when they join, and that could wipe what we hand over now
		runLater(20, () -> {
			if (player.isOnline()) {
				give(player, waiting);
				player.sendMessage(message("mail", "%gift%", describe(waiting)));
			}
		});
	}

	private void openDoor(int door) {
		final boolean isFinal = door == doors;
		final boolean isSunday = !isFinal && sundayEvery > 0 && door % sundayEvery == 0;
		final List<ItemStack> gift = giftFor(door, isFinal, isSunday);
		final String giftText = describe(gift);

		final String title = isFinal ? message("final-title") : message(isSunday ? "sunday-title" : "door-title", "%door%", String.valueOf(door));
		final String subtitle = message(isFinal ? "final-subtitle" : "door-subtitle", "%gift%", giftText);
		final UniversalSound sound = isFinal || isSunday ? UniversalSound.CHALLENGE_COMPLETE : UniversalSound.BELL;

		for (UhcPlayer uhcPlayer : getPlayerManager().getAllPlayingPlayers()) {
			if (!uhcPlayer.isOnline()) {
				mailbox.computeIfAbsent(uhcPlayer.getUuid(), id -> new ArrayList<>()).addAll(copies(gift));
				continue;
			}

			try {
				final Player player = uhcPlayer.getPlayer();
				give(player, gift);
				ScenarioFx.title(player, title, subtitle, 5, 60, 15);
				player.sendMessage(message("door-chat", "%door%", String.valueOf(door), "%doors%", String.valueOf(doors), "%gift%", giftText));
				ScenarioFx.playSound(player, sound, 1f, 1f);
				if (isFinal) {
					ScenarioFx.playSound(player, UniversalSound.CHIME, 1f, 1.3f);
				}
				celebrate(player.getLocation(), isFinal, isSunday);
			} catch (UhcPlayerNotOnlineException ignored) {
				// Left while the door was opening, the gift is lost like the rest of their game
			}
		}
	}

	private List<ItemStack> giftFor(int door, boolean isFinal, boolean isSunday) {
		if (isFinal && !finalGifts.isEmpty()) {
			return finalGifts;
		}
		if (isSunday && !sundayGifts.isEmpty()) {
			return sundayGifts;
		}
		if (normalGifts.isEmpty()) {
			return new ArrayList<>();
		}
		// Same entry for everybody, and the list repeats if it is shorter than the calendar
		return Collections.singletonList(normalGifts.get((door - 1) % normalGifts.size()));
	}

	private void celebrate(Location where, boolean isFinal, boolean isSunday) {
		final Location above = where.clone().add(0, 3, 0);
		ScenarioFx.fireworkBurst(above, ScenarioFx.fireworkEffect(FireworkEffect.Type.BALL, true, Color.RED, Color.GREEN));
		ScenarioFx.particles(where.clone().add(0, 1.5, 0), ScenarioFx.Particles.SPARKLE, 20, 0.6);

		if (isFinal || isSunday) {
			ScenarioFx.fireworkBurst(above.clone().add(2, 1, 0), ScenarioFx.fireworkEffect(FireworkEffect.Type.BALL_LARGE, true, Color.ORANGE, Color.YELLOW));
			ScenarioFx.fireworkBurst(above.clone().add(-2, 2, 0), ScenarioFx.fireworkEffect(FireworkEffect.Type.STAR, true, Color.WHITE, Color.GREEN));
		}
		if (isFinal) {
			ScenarioFx.fireworkBurst(above.clone().add(0, 4, 2), ScenarioFx.fireworkEffect(FireworkEffect.Type.BURST, true, Color.RED, Color.WHITE));
		}
	}

	// Gives the items, whatever doesn't fit lands at the player's feet.
	private void give(Player player, List<ItemStack> items) {
		boolean overflowed = false;
		for (ItemStack item : copies(items)) {
			for (ItemStack left : player.getInventory().addItem(item).values()) {
				player.getWorld().dropItem(player.getLocation(), left);
				overflowed = true;
			}
		}
		if (overflowed) {
			player.sendMessage(message("overflow"));
		}
	}

	private static List<ItemStack> copies(List<ItemStack> items) {
		final List<ItemStack> copies = new ArrayList<>();
		for (ItemStack item : items) {
			copies.add(item.clone());
		}
		return copies;
	}

	private String describe(List<ItemStack> items) {
		final List<String> parts = new ArrayList<>();
		for (ItemStack item : items) {
			final ItemMeta meta = item.getItemMeta();
			final String name = meta != null && meta.hasDisplayName()
					? meta.getDisplayName()
					: item.getType().name().toLowerCase(Locale.ROOT).replace('_', ' ');
			parts.add(item.getAmount() + "x " + name);
		}
		return String.join(", ", parts);
	}

	private void updateCountdown(long elapsed, double interval) {
		if (!usesBar() || opened < 0 || opened >= doors) {
			hideCountdown();
			return;
		}

		final int secondsLeft = (int) Math.max(0, Math.ceil((opened + 1) * interval - elapsed));
		final boolean show = "always".equals(hud) || secondsLeft <= countdownSeconds;
		if (!show) {
			hideCountdown();
			return;
		}

		final String text = message("bar", "%door%", String.valueOf(opened + 1), "%doors%", String.valueOf(doors),
				"%time%", TimeUtils.getFormattedTime(secondsLeft));
		final double progress = 1 - Math.min(1, secondsLeft / Math.max(1.0, "always".equals(hud) ? interval : countdownSeconds));

		for (UhcPlayer uhcPlayer : getPlayerManager().getOnlinePlayingPlayers()) {
			try {
				final Player player = uhcPlayer.getPlayer();
				if (bar != null) {
					bar.setTitle(text);
					bar.setProgress(progress);
					bar.show(player);
				} else {
					ActionBarHud.post(player, HUD_CHANNEL, HUD_PRIORITY, text, 2);
				}
			} catch (UhcPlayerNotOnlineException ignored) {
				// Left between the list and the bar
			}
		}
	}

	private void hideCountdown() {
		if (bar != null) {
			bar.hideAll();
		}
	}

	private boolean usesBar() {
		return !"off".equals(hud);
	}

	private boolean usesAutoInterval() {
		return "auto".equalsIgnoreCase(interval.trim());
	}

	/**
	 * Seconds between doors. With "auto" the whole calendar spans the time until the deathmatch, worked out from the
	 * clock every time so it stays right when the timer is moved.
	 */
	private double currentInterval() {
		if (usesAutoInterval()) {
			if (getConfiguration().get(MainConfig.ENABLE_DEATHMATCH)) {
				final long total = getGameManager().getElapsedTime() + getGameManager().getRemainingTime();
				if (total > 0) {
					return Math.max(1.0, total / (double) doors);
				}
			}
			return FALLBACK_INTERVAL_SECONDS;
		}

		try {
			return Math.max(1.0, Double.parseDouble(interval.trim()));
		} catch (NumberFormatException e) {
			LOGGER.warning("advent_calendar.interval in scenarios.yml must be auto or a number of seconds, found: " + interval + ". Using auto");
			interval = "auto";
			return currentInterval();
		}
	}

	private static String formatInterval(double seconds) {
		return TimeUtils.getFormattedTime((long) Math.round(seconds));
	}

}
