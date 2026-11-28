package com.gmail.val59000mc.customitems;

import com.gmail.val59000mc.UhcCore;
import com.gmail.val59000mc.utils.ColorUtils;
import com.gmail.val59000mc.utils.MaterialLookup;
import com.gmail.val59000mc.utils.VersionUtils;
import com.gmail.val59000mc.versionadapters.adapters.ItemDisplayAdapter;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.logging.Logger;

/**
 * One entry of {@code lobby-items} in config.yml: how the lobby item that opens a menu looks and where it goes.
 * <p>
 * Every missing or wrong value falls back on its own to what the lobby always had (wrong ones also warn), so a typo
 * costs one setting, never the whole item.
 */
final class OpenerItemSettings {

	private static final Logger LOGGER = Logger.getLogger(OpenerItemSettings.class.getCanonicalName());

	static final int MIN_SLOT = 0;
	// Hotbar and the backpack. Armor and the off hand aren't places to hand out menu items.
	static final int MAX_SLOT = 35;

	// 1.14 added custom model data.
	private static final int CUSTOM_MODEL_DATA_VERSION = 14;

	private static final Set<String> KNOWN_KEYS = new HashSet<>(Arrays.asList(
			"enabled", "slot", "material", "name", "lore", "glow", "hide-attributes", "custom-model-data"));

	private final boolean enabled;
	@Nullable
	private final Integer slot;
	private final ItemStack icon;
	@Nullable
	private final String name;
	@Nullable
	private final List<String> lore;
	private final boolean glow;
	private final boolean hideAttributes;
	@Nullable
	private final Integer customModelData;
	private final String defaultName;
	private final ItemStack prototype;

	private OpenerItemSettings(boolean enabled, @Nullable Integer slot, ItemStack icon, @Nullable String name,
							   @Nullable List<String> lore, boolean glow, boolean hideAttributes,
							   @Nullable Integer customModelData, String defaultName) {
		this.enabled = enabled;
		this.slot = slot;
		this.icon = icon;
		this.name = name;
		this.lore = lore;
		this.glow = glow;
		this.hideAttributes = hideAttributes;
		this.customModelData = customModelData;
		this.defaultName = defaultName;
		this.prototype = build();
	}

	/**
	 * @param section the item's section of lobby-items, null when config.yml doesn't have one
	 * @param path where the section lives, only used in warnings
	 */
	static OpenerItemSettings parse(@Nullable ConfigurationSection section, String path, GameItem item) {
		if (section == null) {
			return defaults(item);
		}

		for (String key : section.getKeys(false)) {
			if (!KNOWN_KEYS.contains(key)) {
				LOGGER.warning("Ignoring " + path + "." + key + " in config.yml, it is not an option of this item. Options: " + KNOWN_KEYS);
			}
		}

		final boolean enabled = readBoolean(section, "enabled", true, path);
		final Integer slot = readSlot(section, path);
		final ItemStack icon = readIcon(section, path, item);
		final String name = readName(section, path);
		final List<String> lore = readLore(section, path);
		final boolean glow = readBoolean(section, "glow", false, path);
		final boolean hideAttributes = readBoolean(section, "hide-attributes", false, path);
		final Integer customModelData = readCustomModelData(section, path);

		return new OpenerItemSettings(enabled, slot, icon, name, lore, glow, hideAttributes, customModelData, item.getItemName());
	}

	/**
	 * The item as the lobby had it before lobby-items existed.
	 */
	static OpenerItemSettings defaults(GameItem item) {
		return new OpenerItemSettings(true, null, item.newDefaultIcon(), null, null, false, false, null, item.getItemName());
	}

	private static boolean readBoolean(ConfigurationSection section, String key, boolean def, String path) {
		final Object value = section.get(key);
		if (value == null) {
			return def;
		}
		if (value instanceof Boolean) {
			return (Boolean) value;
		}
		LOGGER.warning(path + "." + key + " in config.yml must be true or false, found: " + value + ". Using " + def);
		return def;
	}

	@Nullable
	private static Integer readSlot(ConfigurationSection section, String path) {
		final Object value = section.get("slot");
		if (value == null) {
			return null;
		}

		Integer slot = null;
		if (value instanceof Integer) {
			slot = (Integer) value;
		} else if (value instanceof String) {
			try {
				slot = Integer.valueOf(((String) value).trim());
			} catch (NumberFormatException ignored) {
				// reported below with everything else that isn't a number
			}
		}

		if (slot == null || slot < MIN_SLOT || slot > MAX_SLOT) {
			LOGGER.warning(path + ".slot in config.yml must be a number from " + MIN_SLOT + " to " + MAX_SLOT
					+ " (0-8 is the hotbar), found: " + value + ". Using the first free slot");
			return null;
		}
		return slot;
	}

	private static ItemStack readIcon(ConfigurationSection section, String path, GameItem item) {
		final String materialName = section.getString("material");
		if (materialName == null) {
			return item.newDefaultIcon();
		}

		final ItemStack icon = MaterialLookup.find(materialName);
		if (icon == null) {
			LOGGER.warning(path + ".material in config.yml is not an item on this server version: " + materialName
					+ ". Using the default one");
			return item.newDefaultIcon();
		}
		return icon;
	}

	@Nullable
	private static String readName(ConfigurationSection section, String path) {
		if (!section.contains("name")) {
			return null;
		}
		final String name = section.getString("name");
		if (name == null || name.trim().isEmpty()) {
			LOGGER.warning(path + ".name in config.yml is empty. Using the text of the language file");
			return null;
		}
		return ColorUtils.colorize(name);
	}

	@Nullable
	private static List<String> readLore(ConfigurationSection section, String path) {
		if (!section.contains("lore")) {
			return null;
		}

		final List<String> raw = new ArrayList<>();
		if (section.isList("lore")) {
			for (Object line : section.getList("lore")) {
				raw.add(String.valueOf(line));
			}
		} else if (section.isString("lore")) {
			raw.add(section.getString("lore"));
		} else {
			LOGGER.warning(path + ".lore in config.yml must be a text or a list of texts, found: " + section.get("lore")
					+ ". Using no extra lore");
			return null;
		}
		return ColorUtils.colorize(raw);
	}

	@Nullable
	private static Integer readCustomModelData(ConfigurationSection section, String path) {
		if (!section.contains("custom-model-data")) {
			return null;
		}
		if (!section.isInt("custom-model-data")) {
			LOGGER.warning(path + ".custom-model-data in config.yml must be a whole number, found: "
					+ section.get("custom-model-data") + ". Ignoring it");
			return null;
		}
		if (!VersionUtils.isAtLeast(CUSTOM_MODEL_DATA_VERSION)) {
			LOGGER.warning(path + ".custom-model-data in config.yml does nothing before 1.14, ignoring it");
			return null;
		}
		return section.getInt("custom-model-data");
	}

	private ItemStack build() {
		final ItemStack item = icon.clone();
		final ItemMeta meta = item.getItemMeta();
		meta.setDisplayName(name != null ? name : defaultName);

		// The marker line goes first on purpose, it is how GameItem.isGameItem knows the item can't be dropped
		// or moved, so no lore an admin writes can take that protection away.
		final List<String> fullLore = new ArrayList<>();
		fullLore.add(GameItem.LORE_PREFIX);
		if (lore != null) {
			fullLore.addAll(lore);
		}
		meta.setLore(fullLore);

		// Defaults leave all of this out, the item is then the one the lobby always gave.
		if (glow || hideAttributes || customModelData != null) {
			final ItemDisplayAdapter display = UhcCore.getVersionAdapterLoader().getVersionAdapter(ItemDisplayAdapter.class);
			if (glow) {
				display.setGlow(meta);
			}
			if (hideAttributes) {
				display.hideAttributes(meta);
			}
			if (customModelData != null) {
				display.setCustomModelData(meta, customModelData);
			}
		}

		item.setItemMeta(meta);
		return item;
	}

	boolean isEnabled() {
		return enabled;
	}

	/**
	 * @return the slot to put the item in, or null for the first free one
	 */
	@Nullable
	Integer getSlot() {
		return slot;
	}

	OpenerItemSettings withoutSlot() {
		return new OpenerItemSettings(enabled, null, icon, name, lore, glow, hideAttributes, customModelData, defaultName);
	}

	ItemStack newIcon() {
		return prototype.clone();
	}

	boolean matches(ItemStack other) {
		return other != null && other.isSimilar(prototype);
	}

}
