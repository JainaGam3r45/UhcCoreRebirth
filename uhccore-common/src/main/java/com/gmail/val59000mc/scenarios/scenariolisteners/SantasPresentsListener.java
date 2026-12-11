package com.gmail.val59000mc.scenarios.scenariolisteners;

import com.gmail.val59000mc.UhcCore;
import com.gmail.val59000mc.customitems.ConfigItems;
import com.gmail.val59000mc.players.UhcPlayer;
import com.gmail.val59000mc.scenarios.Option;
import com.gmail.val59000mc.scenarios.Scenario;
import com.gmail.val59000mc.scenarios.ScenarioListener;
import com.gmail.val59000mc.utils.ActionBarHud;
import com.gmail.val59000mc.utils.LocationUtils;
import com.gmail.val59000mc.utils.PotionEffects;
import com.gmail.val59000mc.utils.ScenarioFx;
import com.gmail.val59000mc.utils.UniversalMaterial;
import com.gmail.val59000mc.utils.UniversalSound;
import com.gmail.val59000mc.utils.WinterDrop;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.FireworkEffect;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.WorldBorder;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.BlockState;
import org.bukkit.block.Chest;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockExplodeEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.inventory.InventoryMoveItemEvent;
import org.bukkit.event.inventory.InventoryOpenEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitTask;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import java.util.logging.Logger;

/**
 * Every few minutes a present lands somewhere inside the border and everybody is told where. It is a chest with loot, a
 * golden one now and then, and once in a while a coal trap that only blinds and slows. One present at a time, whoever
 * gets there first opens it.
 * <p>
 * The schedule follows the game clock ({@link #onSecond(long)}), so pausing or moving the timer moves the presents with
 * it, and a jump forward never drops more than one.
 */
public class SantasPresentsListener extends ScenarioListener {

	private static final Logger LOGGER = Logger.getLogger(SantasPresentsListener.class.getCanonicalName());

	private static final String HUD_CHANNEL = "santas_presents";
	private static final int HUD_PRIORITY = 5;
	private static final int SECONDS_AFTER_EMPTY = 10;
	private static final int FIREWORK_EVERY_SECONDS = 5;
	private static final int SPOT_ATTEMPTS = 3;
	private static final int SPOT_SEARCH_RADIUS = 8;
	private static final int TRAP_RADIUS = 3;
	private static final int TRAP_EFFECT_TICKS = 80;
	// Closer than this the arrow is just noise
	private static final int HERE_DISTANCE = 4;
	// Written as code points, the compiler of an admin who builds this on Windows may not read the source as UTF-8
	private static final int[] ARROW_CODES = {0x2191, 0x2197, 0x2192, 0x2198, 0x2193, 0x2199, 0x2190, 0x2196};
	private static final String[] COMPASS = {"N", "NE", "E", "SE", "S", "SW", "W", "NW"};

	private enum Kind {
		NORMAL, GOLDEN, TRAP
	}

	private static final class Present {
		private final Block block;
		private final Kind kind;
		private final long expiresAt;
		private final long spawnedAt;
		private boolean opened;
		// -1 while the chest still holds something
		private long emptySince = -1;

		private Present(Block block, Kind kind, long spawnedAt, long expiresAt) {
			this.block = block;
			this.kind = kind;
			this.spawnedAt = spawnedAt;
			this.expiresAt = expiresAt;
		}
	}

	@Option(min = 1)
	private int first = 780;
	@Option(min = 1)
	private int interval = 600;
	@Option(min = 10)
	private int lifetime = 300;
	@Option(min = 0, max = 600)
	private int warning = 30;
	// Blocks kept between the present and the border
	@Option(min = 0)
	private int margin = 60;
	@Option(key = "golden-chance", min = 0, max = 1)
	private double goldenChance = 0.2;
	@Option(key = "trap-chance", min = 0, max = 1)
	private double trapChance = 0.1;
	// arrow, text or off
	@Option
	private String hud = "arrow";
	@Option(key = "normal-items", min = 1, max = 27)
	private int normalItems = 6;
	@Option(key = "golden-items", min = 1, max = 27)
	private int goldenItems = 10;
	@Option(key = "winter-loot")
	private boolean winterLoot = true;
	@Option(key = "rewards.normal")
	private List<?> normalRewards = new ArrayList<>();
	@Option(key = "rewards.golden")
	private List<?> goldenRewards = new ArrayList<>();
	@Option
	private boolean particles = true;
	@Option
	private boolean sounds = true;

	private List<ItemStack> normalPool = new ArrayList<>();
	private List<ItemStack> goldenPool = new ArrayList<>();

	// -1 until the first second of the clock
	private long nextAt = -1;
	private boolean warned;
	private boolean finished;
	private Present active;
	private BukkitTask beam;
	private Listener explosionGuard;

	@Override
	protected Map<String, String> defaultMessages() {
		final Map<String, String> messages = new LinkedHashMap<>();
		messages.put("warn-title", "&c&lBells in the distance");
		messages.put("warn-subtitle", "&7A present lands in &f%seconds%s");
		messages.put("warn-chat", "&c[%scenario%] &7Sleigh bells... a present lands somewhere inside the border in &f%seconds%s");
		messages.put("drop-title", "&a&lA PRESENT HAS LANDED");
		messages.put("drop-title-golden", "&6&lGOLDEN PRESENT");
		messages.put("drop-subtitle", "&7%x%, %y%, %z%");
		messages.put("drop-chat", "&a[%scenario%] &fA present landed at &e%x% %y% %z%&f, first come first served");
		messages.put("drop-chat-golden", "&6[%scenario%] &fA GOLDEN present landed at &e%x% %y% %z%&f, first come first served");
		messages.put("opened", "&a[%scenario%] &f%player% &7opened the present");
		messages.put("opened-golden", "&6[%scenario%] &f%player% &7opened the golden present");
		messages.put("trap", "&c[%scenario%] &f%player% &7opened the present and found nothing but coal");
		messages.put("elf", "&e[%scenario%] &7An elf took the present");
		messages.put("elf-leftovers", "&e[%scenario%] &7An elf swept up what was left of the present");
		messages.put("storm", "&e[%scenario%] &7The present got lost in the storm");
		messages.put("deathmatch", "&e[%scenario%] &7The elves packed up, no more presents");
		messages.put("hud-arrow", "&c&lPresent &f%arrow% &e%distance%m");
		messages.put("hud-text", "&c&lPresent &f[%direction%] &e%distance%m");
		messages.put("hud-here", "&c&lPresent &aright here!");
		messages.put("nether-start", "&c[UhcCore] Santa's Presents needs the overworld, it doesn't work with Nether Start");
		return messages;
	}

	@Override
	public void onEnable() {
		if (isEnabled(Scenario.NETHER_START)) {
			disableForNetherStart();
			return;
		}

		normalPool = ConfigItems.parseList(normalRewards, "scenarios.yml santas_presents.rewards.normal");
		goldenPool = ConfigItems.parseList(goldenRewards, "scenarios.yml santas_presents.rewards.golden");
		if (winterLoot) {
			goldenPool.addAll(WinterDrop.lootPool());
		}
		if (normalPool.isEmpty() || goldenPool.isEmpty()) {
			LOGGER.warning("Santa's Presents has an empty loot pool, check santas_presents.rewards in scenarios.yml");
		}

		if (!"arrow".equals(hud) && !"text".equals(hud) && !"off".equals(hud)) {
			LOGGER.warning("santas_presents.hud in scenarios.yml must be arrow, text or off, found: " + hud + ". Using arrow");
			hud = "arrow";
		}

		// BlockExplodeEvent only exists from 1.10, a handler for it in this class would stop the whole listener on 1.8 and 1.9
		if (hasClass("org.bukkit.event.block.BlockExplodeEvent")) {
			explosionGuard = new BlockExplosionGuard();
			Bukkit.getPluginManager().registerEvents(explosionGuard, UhcCore.getPlugin());
		}

		onCleanup(() -> {
			if (explosionGuard != null) {
				HandlerList.unregisterAll(explosionGuard);
			}
			if (active != null) {
				takeChestAway(active);
				active = null;
			}
			ActionBarHud.clearChannel(HUD_CHANNEL);
		});
	}

	private static boolean hasClass(String name) {
		try {
			Class.forName(name);
			return true;
		} catch (ClassNotFoundException e) {
			return false;
		}
	}

	private void disableForNetherStart() {
		Bukkit.broadcastMessage(message("nether-start"));
		LOGGER.warning("Santa's Presents is off: Nether Start puts everybody in the nether and the presents land in the overworld");
		finished = true;
		getScenarioManager().disableScenario(Scenario.SANTAS_PRESENTS);
	}

	@Override
	public void onSecond(long elapsed) {
		if (finished) {
			return;
		}

		if (nextAt < 0) {
			if (isEnabled(Scenario.NETHER_START)) {
				disableForNetherStart();
				return;
			}
			// Switched on in the middle of the game: the first present is a full interval away, not right now
			nextAt = elapsed < first ? first : elapsed + interval;
		}

		if (active != null) {
			tickPresent(elapsed);
		}

		if (!warned && warning > 0 && elapsed >= nextAt - warning && elapsed < nextAt) {
			warned = true;
			announceWarning((int) (nextAt - elapsed));
		}

		if (elapsed >= nextAt) {
			spawnPresent(elapsed);
			// A timer jump over several slots still gives one present, the next one a full interval after the jump
			final long following = nextAt + interval;
			nextAt = following - warning <= elapsed ? elapsed + interval : following;
			warned = false;
		}
	}

	@Override
	public void onDeathmatchStart() {
		finished = true;
		if (active != null) {
			vanish(active, "deathmatch", false);
		}
	}

	private void announceWarning(int seconds) {
		final String title = message("warn-title");
		final String subtitle = message("warn-subtitle", "%seconds%", String.valueOf(seconds));
		final String chat = message("warn-chat", "%seconds%", String.valueOf(seconds));

		for (Player player : Bukkit.getOnlinePlayers()) {
			ScenarioFx.title(player, title, subtitle, 10, 60, 20);
			player.sendMessage(chat);
		}

		// Three rings, a bit apart
		ringBells(1.0f);
		runLater(12, () -> ringBells(0.85f));
		runLater(24, () -> ringBells(1.2f));
	}

	private void ringBells(float pitch) {
		if (!sounds) {
			return;
		}
		for (Player player : Bukkit.getOnlinePlayers()) {
			ScenarioFx.playSound(player, UniversalSound.BELL, 1f, pitch);
		}
	}

	private void spawnPresent(long elapsed) {
		if (active != null) {
			vanish(active, "elf", true);
		}

		final World world = getGameManager().getMapLoader().getUhcWorld(World.Environment.NORMAL);
		if (world == null) {
			LOGGER.warning("Santa's Presents found no overworld to drop a present in, skipping this one");
			return;
		}

		final Location spot = findSpot(world);
		if (spot == null) {
			LOGGER.warning("Santa's Presents found no safe spot after " + SPOT_ATTEMPTS + " tries, skipping this present");
			return;
		}

		final Block block = spot.getBlock();
		final Material previous = block.getType();
		block.setType(UniversalMaterial.CHEST.getType());
		final Inventory inventory = chestInventory(block);
		if (inventory == null) {
			block.setType(previous);
			LOGGER.warning("Santa's Presents couldn't place its chest at " + describe(block) + ", skipping this present");
			return;
		}

		final Kind kind = rollKind();
		fill(inventory, kind);
		active = new Present(block, kind, elapsed, elapsed + lifetime);

		announceDrop(active);
		landingBurst(active);
		if (particles) {
			beam = runRepeating(0, 10, this::drawBeam);
		}
		LOGGER.info("Santa's Presents dropped a " + kind.name().toLowerCase(Locale.ROOT) + " present at " + describe(block));
	}

	private Location findSpot(World world) {
		final WorldBorder border = world.getWorldBorder();
		final Location center = border.getCenter();
		double reach = border.getSize() / 2 - margin;
		if (reach < 8) {
			// The margin doesn't fit in this border, stay in the inner half instead
			reach = Math.max(4, border.getSize() / 4);
		}

		final ThreadLocalRandom random = ThreadLocalRandom.current();
		for (int attempt = 0; attempt < SPOT_ATTEMPTS; attempt++) {
			final int x = (int) Math.round(center.getX() + (random.nextDouble() * 2 - 1) * reach);
			final int z = (int) Math.round(center.getZ() + (random.nextDouble() * 2 - 1) * reach);
			final Location spot = LocationUtils.getSafeSurfaceLocationNear(world, x, z, SPOT_SEARCH_RADIUS, 0, reach);
			if (spot == null) {
				continue;
			}
			// The surface of a forest is its canopy, and a present up a tree is more of a puzzle than a gift
			if (spot.getBlock().getRelative(BlockFace.DOWN).getType().name().endsWith("LEAVES")) {
				continue;
			}
			return spot;
		}
		return null;
	}

	private Kind rollKind() {
		// One roll, so the two chances mean what they say: with trap-chance 1.0 every present is a trap
		final double roll = ThreadLocalRandom.current().nextDouble();
		if (roll < trapChance) {
			return Kind.TRAP;
		}
		return roll < trapChance + goldenChance ? Kind.GOLDEN : Kind.NORMAL;
	}

	private void fill(Inventory inventory, Kind kind) {
		final ThreadLocalRandom random = ThreadLocalRandom.current();
		final List<ItemStack> loot = new ArrayList<>();

		if (kind == Kind.TRAP) {
			for (int i = 0; i < 5; i++) {
				loot.add(UniversalMaterial.COAL.getStack(random.nextInt(1, 5)));
			}
		} else {
			final List<ItemStack> pool = new ArrayList<>(kind == Kind.GOLDEN ? goldenPool : normalPool);
			Collections.shuffle(pool, random);
			for (ItemStack item : pool.subList(0, Math.min(kind == Kind.GOLDEN ? goldenItems : normalItems, pool.size()))) {
				loot.add(item.clone());
			}
		}

		final List<Integer> slots = new ArrayList<>();
		for (int slot = 0; slot < inventory.getSize(); slot++) {
			slots.add(slot);
		}
		Collections.shuffle(slots, random);
		for (int i = 0; i < Math.min(loot.size(), slots.size()); i++) {
			inventory.setItem(slots.get(i), loot.get(i));
		}
	}

	private void announceDrop(Present present) {
		final boolean golden = present.kind == Kind.GOLDEN;
		final String x = String.valueOf(present.block.getX());
		final String y = String.valueOf(present.block.getY());
		final String z = String.valueOf(present.block.getZ());
		final String title = message(golden ? "drop-title-golden" : "drop-title");
		final String subtitle = message("drop-subtitle", "%x%", x, "%y%", y, "%z%", z);
		final String chat = message(golden ? "drop-chat-golden" : "drop-chat", "%x%", x, "%y%", y, "%z%", z);

		for (Player player : Bukkit.getOnlinePlayers()) {
			ScenarioFx.title(player, title, subtitle, 10, 80, 20);
			player.sendMessage(chat);
		}
		Bukkit.getConsoleSender().sendMessage(chat);
	}

	private void landingBurst(Present present) {
		final Location chest = present.block.getLocation().add(0.5, 0.5, 0.5);
		final FireworkEffect effect = fireworkEffect(present.kind, FireworkEffect.Type.BALL_LARGE);

		for (int i = 0; i < 6; i++) {
			final double angle = Math.PI * 2 * i / 6;
			ScenarioFx.fireworkBurst(chest.clone().add(Math.cos(angle) * 3, 1.5, Math.sin(angle) * 3), effect);
		}
		ScenarioFx.lightningEffect(chest);
		if (sounds) {
			ScenarioFx.playSoundAt(chest, UniversalSound.BELL, 3f, 1f);
			for (Player player : Bukkit.getOnlinePlayers()) {
				ScenarioFx.playSound(player, UniversalSound.BELL, 1f, 1.4f);
			}
		}
	}

	// A trap uses the green and red of a normal present on purpose
	private static FireworkEffect fireworkEffect(Kind kind, FireworkEffect.Type type) {
		return kind == Kind.GOLDEN
				? ScenarioFx.fireworkEffect(type, true, Color.YELLOW, Color.ORANGE)
				: ScenarioFx.fireworkEffect(type, true, Color.RED, Color.GREEN);
	}

	private void drawBeam() {
		final Present present = active;
		if (present == null || !isLoaded(present.block)) {
			return;
		}
		final Location base = present.block.getLocation().add(0.5, 0, 0.5);
		final ScenarioFx.Particles type = present.kind == Kind.GOLDEN ? ScenarioFx.Particles.SPARKLE : ScenarioFx.Particles.HAPPY;
		for (int height = 1; height <= 15; height += 2) {
			ScenarioFx.particles(base.clone().add(0, height, 0), type, 2, 0.15);
		}
	}

	private void tickPresent(long elapsed) {
		final Present present = active;

		if (!LocationUtils.isWithinBorder(present.block.getLocation())) {
			vanish(present, "storm", true);
			return;
		}
		if (elapsed >= present.expiresAt) {
			vanish(present, present.opened ? "elf-leftovers" : "elf", true);
			return;
		}
		if (!isLoaded(present.block)) {
			// Nobody is around, it can't be opened and there is nothing to show
			postHud(present);
			return;
		}
		if (present.block.getType() != UniversalMaterial.CHEST.getType()) {
			// Somebody removed it with a command or an editor, nothing left to clean up
			vanish(present, null, false);
			return;
		}

		if (present.opened) {
			watchEmptying(present, elapsed);
			if (active == null) {
				return;
			}
		}

		if (elapsed > present.spawnedAt && Math.floorMod(elapsed - present.spawnedAt, FIREWORK_EVERY_SECONDS) == 0) {
			final Location above = present.block.getLocation().add(0.5, 1, 0.5);
			ScenarioFx.firework(above, 3, fireworkEffect(present.kind, FireworkEffect.Type.BURST));
		}
		postHud(present);
	}

	private void watchEmptying(Present present, long elapsed) {
		final Inventory inventory = chestInventory(present.block);
		if (inventory == null) {
			return;
		}

		boolean empty = true;
		for (ItemStack item : inventory.getContents()) {
			if (item != null && item.getType() != Material.AIR) {
				empty = false;
				break;
			}
		}

		if (!empty) {
			present.emptySince = -1;
		} else if (present.emptySince < 0) {
			present.emptySince = elapsed;
		} else if (elapsed - present.emptySince >= SECONDS_AFTER_EMPTY) {
			vanish(present, null, true);
		}
	}

	private void postHud(Present present) {
		if ("off".equals(hud)) {
			return;
		}
		final Location target = present.block.getLocation().add(0.5, 0, 0.5);
		for (Player player : Bukkit.getOnlinePlayers()) {
			if (!target.getWorld().equals(player.getWorld())) {
				continue;
			}
			ActionBarHud.post(player, HUD_CHANNEL, HUD_PRIORITY, hudText(player, target), 2);
		}
	}

	private String hudText(Player player, Location target) {
		final Location at = player.getLocation();
		final double dx = target.getX() - at.getX();
		final double dz = target.getZ() - at.getZ();
		final int distance = (int) Math.round(Math.hypot(dx, dz));
		if (distance < HERE_DISTANCE) {
			return message("hud-here");
		}

		if ("text".equals(hud)) {
			// 0 is north (negative z), growing clockwise
			final double bearing = Math.toDegrees(Math.atan2(dx, -dz));
			final String direction = COMPASS[Math.floorMod((int) Math.round(bearing / 45), 8)];
			return message("hud-text", "%direction%", direction, "%distance%", String.valueOf(distance));
		}

		// Minecraft yaw 0 looks south and grows towards the west, which is a turn to the right
		final double targetYaw = Math.toDegrees(Math.atan2(-dx, dz));
		final double relative = targetYaw - at.getYaw();
		final String arrow = new String(Character.toChars(ARROW_CODES[Math.floorMod((int) Math.round(relative / 45), 8)]));
		return message("hud-arrow", "%arrow%", arrow, "%distance%", String.valueOf(distance));
	}

	/**
	 * Takes the present away. {@code messageId} is the announcement, null for none.
	 */
	private void vanish(Present present, String messageId, boolean puff) {
		if (active == present) {
			active = null;
		}
		if (beam != null) {
			beam.cancel();
			beam = null;
		}
		ActionBarHud.clearChannel(HUD_CHANNEL);

		final Location where = present.block.getLocation().add(0.5, 0.5, 0.5);
		takeChestAway(present);

		if (puff) {
			ScenarioFx.particles(where, ScenarioFx.Particles.CLOUD, 25, 0.5);
			ScenarioFx.particles(where, ScenarioFx.Particles.SPARKLE, 15, 0.8);
		}
		if (messageId != null) {
			getGameManager().broadcastMessage(message(messageId));
		}
	}

	private void takeChestAway(Present present) {
		final Block block = present.block;
		final World world = block.getWorld();
		// Nobody was near when it expired, the chunk has to be there to take the chest out of it
		if (!isLoaded(block)) {
			world.loadChunk(block.getX() >> 4, block.getZ() >> 4);
		}

		if (block.getType() != UniversalMaterial.CHEST.getType()) {
			return;
		}

		final Inventory inventory = chestInventory(block);
		if (inventory != null) {
			for (HumanEntity viewer : new ArrayList<>(inventory.getViewers())) {
				viewer.closeInventory();
			}
			// Removing a chest drops what is inside, the leftovers are meant to go with it
			inventory.clear();
		}
		block.setType(Material.AIR);
	}

	@EventHandler(ignoreCancelled = true)
	public void onOpen(InventoryOpenEvent event) {
		final Present present = active;
		if (present == null || present.opened || !(event.getPlayer() instanceof Player) || !isPresent(event.getInventory())) {
			return;
		}

		final Player player = (Player) event.getPlayer();
		final UhcPlayer uhcPlayer = getPlayerManager().getUhcPlayer(player);
		// Spectators can peek into chests, that doesn't count as somebody getting there first
		if (!uhcPlayer.isPlaying()) {
			return;
		}

		present.opened = true;
		final Location chest = present.block.getLocation().add(0.5, 0.5, 0.5);

		if (present.kind == Kind.TRAP) {
			springTrap(player, chest);
			getGameManager().broadcastMessage(message("trap", "%player%", uhcPlayer.getDisplayName()));
			return;
		}

		getGameManager().broadcastMessage(message(present.kind == Kind.GOLDEN ? "opened-golden" : "opened", "%player%", uhcPlayer.getDisplayName()));
		final FireworkEffect effect = fireworkEffect(present.kind, FireworkEffect.Type.STAR);
		for (int i = 0; i < 5; i++) {
			final double angle = Math.PI * 2 * i / 5;
			ScenarioFx.fireworkBurst(chest.clone().add(Math.cos(angle) * 2, 2 + i % 2, Math.sin(angle) * 2), effect);
		}
		if (sounds) {
			ScenarioFx.playSoundAt(chest, UniversalSound.CHALLENGE_COMPLETE, 2f, 1f);
		}
	}

	private void springTrap(Player opener, Location chest) {
		ScenarioFx.lightningEffect(chest);
		final List<Player> hit = new ArrayList<>();
		hit.add(opener);
		for (Player near : chest.getWorld().getPlayers()) {
			if (near != opener && near.getLocation().distanceSquared(chest) <= TRAP_RADIUS * TRAP_RADIUS
					&& getPlayerManager().getUhcPlayer(near).isPlaying()) {
				hit.add(near);
			}
		}
		for (Player victim : hit) {
			PotionEffects.apply(victim, PotionEffects.BLINDNESS, TRAP_EFFECT_TICKS, 0);
			PotionEffects.apply(victim, PotionEffects.SLOWNESS, TRAP_EFFECT_TICKS, 1);
		}
		if (sounds) {
			ScenarioFx.playSoundAt(chest, UniversalSound.WITCH_LAUGH, 2f, 1f);
		}
	}

	@EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
	public void onBreak(BlockBreakEvent event) {
		if (isPresent(event.getBlock())) {
			event.setCancelled(true);
		}
	}

	// A chest next to it would turn the present into a double chest
	@EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
	public void onPlace(BlockPlaceEvent event) {
		final Present present = active;
		final Material placed = event.getBlockPlaced().getType();
		if (present == null || (placed != UniversalMaterial.CHEST.getType() && placed != UniversalMaterial.TRAPPED_CHEST.getType())) {
			return;
		}
		for (BlockFace face : new BlockFace[]{BlockFace.NORTH, BlockFace.SOUTH, BlockFace.EAST, BlockFace.WEST}) {
			if (isPresent(event.getBlockPlaced().getRelative(face))) {
				event.setCancelled(true);
				return;
			}
		}
	}

	@EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
	public void onExplode(EntityExplodeEvent event) {
		event.blockList().removeIf(this::isPresent);
	}

	@EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
	public void onHopper(InventoryMoveItemEvent event) {
		if (active == null) {
			return;
		}
		if (isPresent(event.getSource()) || isPresent(event.getDestination())) {
			event.setCancelled(true);
		}
	}

	@Override
	public boolean claimsBlock(Block block) {
		return isPresent(block);
	}

	private boolean isPresent(Block block) {
		final Present present = active;
		return present != null && present.block.equals(block);
	}

	private boolean isPresent(Inventory inventory) {
		// Only chests can be ours, and asking a hopper's inventory for its holder on every transfer costs more than it should
		if (active == null || inventory.getType() != InventoryType.CHEST) {
			return false;
		}
		final InventoryHolder holder = inventory.getHolder();
		return holder instanceof Chest && isPresent(((Chest) holder).getBlock());
	}

	private static boolean isLoaded(Block block) {
		return block.getWorld().isChunkLoaded(block.getX() >> 4, block.getZ() >> 4);
	}

	private static Inventory chestInventory(Block block) {
		if (!isLoaded(block)) {
			return null;
		}
		final BlockState state = block.getState();
		return state instanceof Chest ? ((Chest) state).getBlockInventory() : null;
	}

	private static String describe(Block block) {
		return block.getX() + " " + block.getY() + " " + block.getZ();
	}

	private final class BlockExplosionGuard implements Listener {
		@EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
		public void onBlockExplode(BlockExplodeEvent event) {
			event.blockList().removeIf(SantasPresentsListener.this::isPresent);
		}
	}

}
