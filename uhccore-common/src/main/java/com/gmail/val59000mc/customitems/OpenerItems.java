package com.gmail.val59000mc.customitems;

import com.gmail.val59000mc.configuration.MainConfig;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.ItemStack;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * The items the plugin hands out to open a menu or do something (kits, scenarios, teams, crafts, the bungee return
 * and the playing compass) and the {@code lobby-items} section of config.yml that sets them up. Both live here because
 * the checks between them (two items fighting over a slot, or looking the same) need to see them together.
 * <p>
 * A broken section never stops the plugin from starting, it just means the old default items.
 */
public final class OpenerItems {

	private static final Logger LOGGER = Logger.getLogger(OpenerItems.class.getCanonicalName());

	private static final String ROOT = "lobby-items";
	// Where GameItem.BUNGEE_ITEM goes when the config doesn't say.
	private static final int BUNGEE_SLOT = 8;

	// The key of every item in config.yml. The order is the priority: when two items clash it is the later one that gives
	// way, and the bungee item goes first because it has always had its slot.
	private static final Map<GameItem, String> KEYS = new LinkedHashMap<>();

	static {
		KEYS.put(GameItem.BUNGEE_ITEM, "bungee-return");
		KEYS.put(GameItem.KIT_SELECTION, "kit-selection");
		KEYS.put(GameItem.SCENARIO_VIEWER, "scenario-viewer");
		KEYS.put(GameItem.TEAM_SELECTION, "team-selection");
		KEYS.put(GameItem.TEAM_LIST, "team-list");
		KEYS.put(GameItem.CUSTOM_CRAFT_BOOK, "craft-book");
		KEYS.put(GameItem.COMPASS_ITEM, "compass");
	}

	// Items that can be in the inventory at the same moment. The craft book is in both: it is given in the lobby and again
	// when the game starts.
	private static final List<List<GameItem>> TOGETHER = Arrays.asList(
			Arrays.asList(GameItem.BUNGEE_ITEM, GameItem.KIT_SELECTION, GameItem.SCENARIO_VIEWER, GameItem.TEAM_SELECTION,
					GameItem.TEAM_LIST, GameItem.CUSTOM_CRAFT_BOOK),
			Arrays.asList(GameItem.CUSTOM_CRAFT_BOOK, GameItem.COMPASS_ITEM));

	private static final Map<GameItem, OpenerItemSettings> settings = new EnumMap<>(GameItem.class);

	private OpenerItems() {
	}

	/**
	 * Reads {@code lobby-items} again. Runs on every config load, so {@code /uhc reload} picks up changes.
	 */
	public static void load(MainConfig config) {
		final Map<GameItem, OpenerItemSettings> parsed = new EnumMap<>(GameItem.class);

		ConfigurationSection root = null;
		try {
			root = config.getConfigurationSection(ROOT);
			if (root == null && config.contains(ROOT)) {
				LOGGER.warning(ROOT + " in config.yml must be a section with " + KEYS.values() + ". Using the default items");
			}
			if (root != null) {
				for (String key : root.getKeys(false)) {
					if (!KEYS.containsValue(key)) {
						LOGGER.warning("Ignoring " + ROOT + "." + key + " in config.yml, the items are " + KEYS.values());
					}
				}
			}
		} catch (RuntimeException ex) {
			LOGGER.log(Level.WARNING, "Unable to read " + ROOT + " in config.yml, using the default items", ex);
			root = null;
		}

		for (GameItem opener : KEYS.keySet()) {
			final String key = keyOf(opener);
			final String path = ROOT + "." + key;
			OpenerItemSettings item;
			try {
				item = OpenerItemSettings.parse(root == null ? null : root.getConfigurationSection(key), path, opener);
				if (root != null && root.contains(key) && !root.isConfigurationSection(key)) {
					LOGGER.warning(path + " in config.yml must be a section. Using the default item");
				}
			} catch (RuntimeException ex) {
				LOGGER.log(Level.WARNING, "Unable to read " + path + " in config.yml, using the default item", ex);
				item = OpenerItemSettings.defaults(opener);
			}
			parsed.put(opener, item);
		}

		resolveConflicts(parsed, config);

		settings.clear();
		settings.putAll(parsed);
	}

	private static void resolveConflicts(Map<GameItem, OpenerItemSettings> parsed, MainConfig config) {
		final List<GameItem> order = new ArrayList<>(KEYS.keySet());

		// Same look means a click can't tell them apart, and the later one would open the first one's menu. It holds for
		// every pair, also for items that are never in the inventory together, the click only sees the item.
		for (int later = 1; later < order.size(); later++) {
			for (int earlier = 0; earlier < later; earlier++) {
				final GameItem first = order.get(earlier);
				final GameItem second = order.get(later);
				if (parsed.get(first).isEnabled() && parsed.get(second).isEnabled()
						&& parsed.get(first).matches(parsed.get(second).newIcon())) {
					LOGGER.warning(ROOT + "." + keyOf(second) + " in config.yml looks exactly like " + ROOT + "." + keyOf(first)
							+ ", the plugin couldn't tell them apart. Using the default " + keyOf(second) + " item");
					parsed.put(second, OpenerItemSettings.defaults(second));
					break;
				}
			}
		}

		for (List<GameItem> together : TOGETHER) {
			final Map<Integer, String> taken = new HashMap<>();
			for (GameItem opener : together) {
				final OpenerItemSettings item = parsed.get(opener);
				if (!item.isEnabled()) {
					continue;
				}

				Integer slot = item.getSlot();
				String owner = ROOT + "." + keyOf(opener);
				if (slot == null && opener == GameItem.BUNGEE_ITEM
						&& config.get(MainConfig.ENABLE_BUNGEE_SUPPORT) && config.get(MainConfig.ENABLE_BUNGEE_LOBBY_ITEM)) {
					// No slot of its own, so it sits in the last one of the hotbar, and the rest have to stay out of it
					slot = BUNGEE_SLOT;
					owner = "the bungee return item";
				}
				if (slot == null) {
					continue;
				}

				final String clash = taken.get(slot);
				if (clash == null) {
					taken.put(slot, owner);
					continue;
				}
				if (item.getSlot() == null) {
					continue;
				}

				LOGGER.warning(ROOT + "." + keyOf(opener) + ".slot in config.yml is " + slot + ", already used by " + clash
						+ ". Using the first free slot");
				parsed.put(opener, item.withoutSlot());
			}
		}
	}

	private static String keyOf(GameItem opener) {
		return KEYS.get(opener);
	}

	/**
	 * @return false only when the admin turned this item off, items that aren't set up here are always on
	 */
	static boolean isEnabled(GameItem item) {
		final OpenerItemSettings configured = settings.get(item);
		return configured == null || configured.isEnabled();
	}

	/**
	 * @return true if the item is one of the ones this class sets up, and the config has been read
	 */
	static boolean isConfigured(GameItem item) {
		return settings.containsKey(item);
	}

	/**
	 * @return a fresh copy of the configured item, or null for items that aren't set up here
	 */
	@Nullable
	static ItemStack newIcon(GameItem item) {
		final OpenerItemSettings configured = settings.get(item);
		return configured == null ? null : configured.newIcon();
	}

	static boolean matches(GameItem item, ItemStack stack) {
		final OpenerItemSettings configured = settings.get(item);
		return configured != null && configured.matches(stack);
	}

	/**
	 * @return the slot the admin picked for this item, null when it goes in the first free slot
	 */
	@Nullable
	public static Integer getSlot(GameItem item) {
		final OpenerItemSettings configured = settings.get(item);
		return configured == null ? null : configured.getSlot();
	}

}
