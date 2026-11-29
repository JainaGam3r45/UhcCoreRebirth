package com.gmail.val59000mc.customitems;

import com.gmail.val59000mc.exceptions.ParseException;
import com.gmail.val59000mc.utils.JsonItemUtils;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.ItemStack;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

/**
 * Items written in a config file, for everything that isn't a kit. It reads the same two syntaxes as kits.yml: a YAML
 * section ({@code material}, {@code amount}, {@code name}, {@code lore}, {@code enchantments}...) and the old JSON
 * string of {@code /iteminfo}.
 */
public final class ConfigItems {

	private static final Logger LOGGER = Logger.getLogger(ConfigItems.class.getCanonicalName());

	private ConfigItems() {
	}

	/**
	 * Reads a list of items. An entry that can't be read is reported and skipped, so one typo doesn't empty the list.
	 *
	 * @param raw what the YAML holds, null gives an empty list
	 * @param path where the list is, only used in warnings (for example {@code scenarios.yml advent_calendar.rewards})
	 */
	public static List<ItemStack> parseList(@Nullable List<?> raw, String path) {
		final List<ItemStack> items = new ArrayList<>();
		if (raw == null) {
			return items;
		}

		for (int i = 0; i < raw.size(); i++) {
			try {
				items.add(parse(raw.get(i)));
			} catch (ParseException | RuntimeException ex) {
				LOGGER.warning(path + " entry " + (i + 1) + " is not a valid item, skipping it: " + ex.getMessage());
			}
		}
		return items;
	}

	/**
	 * Reads a menu icon (material, name, lore, glow, custom-model-data) the way the kit menu does. Attribute lines are
	 * always hidden, an icon is never meant to be used.
	 *
	 * @param defaultMaterial material to use when the section has none, null to make it mandatory
	 * @param defaultName name to use when the section has none, null for the vanilla item name
	 */
	public static ItemStack parseIcon(ConfigurationSection section, @Nullable String defaultMaterial, @Nullable String defaultName) throws ParseException {
		return KitItemParser.parseIcon(section, defaultMaterial, defaultName);
	}

	/**
	 * @param raw an item section or a JSON string
	 * @throws ParseException when it isn't an item the server version knows
	 */
	public static ItemStack parse(@Nullable Object raw) throws ParseException {
		if (raw instanceof Map) {
			return KitItemParser.parse((Map<?, ?>) raw);
		}
		if (raw instanceof String) {
			return JsonItemUtils.getItemFromJson((String) raw);
		}
		throw new ParseException("An item has to be a section or a JSON string, found: " + raw);
	}

}
