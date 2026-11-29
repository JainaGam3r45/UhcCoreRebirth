package com.gmail.val59000mc.scenarios;

import com.gmail.val59000mc.UhcCore;
import com.gmail.val59000mc.customitems.ConfigItems;
import com.gmail.val59000mc.exceptions.ParseException;
import com.gmail.val59000mc.languages.Lang;
import com.gmail.val59000mc.utils.ColorUtils;
import com.gmail.val59000mc.utils.ConfigSound;
import com.gmail.val59000mc.utils.MenuSlots;
import com.gmail.val59000mc.utils.UniversalSound;
import com.gmail.val59000mc.utils.VersionUtils;
import com.gmail.val59000mc.versionadapters.adapters.ItemDisplayAdapter;
import com.gmail.val59000mc.versionadapters.adapters.SetMaxStackSizeAdapter;
import org.bukkit.ChatColor;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.MemoryConfiguration;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.logging.Logger;

/**
 * The {@code gui} section of scenarios.yml: how the scenario menus look. Same idea as the kit menu settings: a missing
 * section is the old menus, and a bad value warns and falls back to its default, it must never stop a game.
 */
final class ScenarioMenuSettings {

	private static final Logger LOGGER = Logger.getLogger(ScenarioMenuSettings.class.getCanonicalName());

	private static final String FILE = "scenarios.yml";
	private static final int MIN_ROWS = 1;
	private static final int MAX_ROWS = 6;
	private static final int DEFAULT_WRAP = 38;
	// Old servers throw when an inventory title is longer than this.
	private static final int LEGACY_MAX_TITLE_LENGTH = 32;

	static final String NAME_PLACEHOLDER = "%name%";
	static final String DESCRIPTION_PLACEHOLDER = "%description%";
	static final String STATUS_PLACEHOLDER = "%status%";
	static final String PAGE_PLACEHOLDER = "%page%";
	static final String PAGES_PLACEHOLDER = "%pages%";

	enum Kind {
		MAIN, EDIT, VOTE
	}

	static final class Button {
		private final ItemStack icon;
		private final int slot;

		private Button(ItemStack icon, int slot) {
			this.icon = icon;
			this.slot = slot;
		}

		ItemStack newIcon() {
			return icon.clone();
		}

		int getSlot() {
			return slot;
		}
	}

	static final class Layout {
		private final Kind kind;
		private final String title;
		private final int rows;
		private final ItemStack filler;
		private final Set<Integer> fillerSlots;
		private final Set<Integer> emptySlots;
		private final Button edit;
		private final Button back;
		private final Button next;

		private Layout(Kind kind, @Nullable String title, int rows, @Nullable ItemStack filler, @Nullable Set<Integer> fillerSlots,
					   Set<Integer> emptySlots, @Nullable Button edit, @Nullable Button back, @Nullable Button next) {
			this.kind = kind;
			this.title = title;
			this.rows = rows;
			this.filler = filler;
			this.fillerSlots = fillerSlots;
			this.emptySlots = emptySlots;
			this.edit = edit;
			this.back = back;
			this.next = next;
		}

		int getSize() {
			return rows * 9;
		}

		@Nullable
		Button getEdit() {
			return edit;
		}

		@Nullable
		Button getBack() {
			return back;
		}

		@Nullable
		Button getNext() {
			return next;
		}

		@Nullable
		ItemStack getFiller() {
			return filler;
		}

		/**
		 * @return slots no scenario goes on
		 */
		Set<Integer> getEmptySlots() {
			return emptySlots;
		}

		/**
		 * @return true if the filler goes on this slot (without a slot list it goes on every one a scenario or button doesn't use)
		 */
		boolean isFillerSlot(int slot) {
			return filler != null && (fillerSlots == null || fillerSlots.contains(slot));
		}

		/**
		 * @return true if the filler was given an explicit slot list, scenarios stay out of those slots
		 */
		boolean isReservedForFiller(int slot) {
			return filler != null && fillerSlots != null && fillerSlots.contains(slot);
		}

		/**
		 * @param page current page, from 1, and how many there are. Only used by titles that ask for them.
		 */
		String getTitle(int page, int pages) {
			String text = title != null ? title : defaultTitle();
			text = text.replace(PAGE_PLACEHOLDER, String.valueOf(page)).replace(PAGES_PLACEHOLDER, String.valueOf(pages));

			// Hex colors take 14 characters each, so long titles are normal on 1.16+. Only cut where the limit
			// may still bite: before 1.14, where hex doesn't exist anyway.
			if (!VersionUtils.isAtLeast(14) && text.length() > LEGACY_MAX_TITLE_LENGTH) {
				text = text.substring(0, LEGACY_MAX_TITLE_LENGTH);
				// Don't leave a dangling section sign, the client prints it as garbage.
				if (text.endsWith("§")) {
					text = text.substring(0, text.length() - 1);
				}
			}
			return text;
		}

		private String defaultTitle() {
			switch (kind) {
				case EDIT:
					return Lang.SCENARIO_GLOBAL_INVENTORY_EDIT;
				case VOTE:
					return Lang.SCENARIO_GLOBAL_INVENTORY_VOTE;
				default:
					return Lang.SCENARIO_GLOBAL_INVENTORY;
			}
		}
	}

	private final Layout main;
	private final Layout edit;
	private final Layout vote;
	@Nullable
	private final String itemName;
	@Nullable
	private final List<String> itemLore;
	private final String descriptionColor;
	private final int wrap;
	private final boolean enabledGlow;
	private final int enabledAmount;
	private final String statusActive;
	private final String statusEnabled;
	private final String statusDisabled;
	private final String statusVoted;
	private final String statusNotVoted;
	private final ConfigSound clickSound;
	private final ConfigSound toggleSound;
	private final ConfigSound errorSound;

	private ScenarioMenuSettings(Builder builder) {
		main = builder.main;
		edit = builder.edit;
		vote = builder.vote;
		itemName = builder.itemName;
		itemLore = builder.itemLore;
		descriptionColor = builder.descriptionColor;
		wrap = builder.wrap;
		enabledGlow = builder.enabledGlow;
		enabledAmount = builder.enabledAmount;
		statusActive = builder.statusActive;
		statusEnabled = builder.statusEnabled;
		statusDisabled = builder.statusDisabled;
		statusVoted = builder.statusVoted;
		statusNotVoted = builder.statusNotVoted;
		clickSound = builder.clickSound;
		toggleSound = builder.toggleSound;
		errorSound = builder.errorSound;
	}

	/**
	 * @param gui the {@code gui} section, null when scenarios.yml doesn't have one (the menus then look like they always did)
	 */
	static ScenarioMenuSettings parse(@Nullable ConfigurationSection gui) {
		final Builder builder = new Builder();
		if (gui == null) {
			builder.main = defaultLayout(Kind.MAIN, 3);
			builder.edit = defaultLayout(Kind.EDIT, MAX_ROWS);
			builder.vote = defaultLayout(Kind.VOTE, MAX_ROWS);
			return new ScenarioMenuSettings(builder);
		}

		parseItem(gui.getConfigurationSection("item"), builder);
		parseStatus(gui.getConfigurationSection("status"), builder);
		parseSounds(gui.getConfigurationSection("sounds"), builder);
		builder.main = parseLayout(gui.getConfigurationSection("main"), Kind.MAIN, 3, "gui.main");
		builder.edit = parseLayout(gui.getConfigurationSection("edit"), Kind.EDIT, MAX_ROWS, "gui.edit");
		builder.vote = parseLayout(gui.getConfigurationSection("vote"), Kind.VOTE, MAX_ROWS, "gui.vote");
		return new ScenarioMenuSettings(builder);
	}

	private static Layout defaultLayout(Kind kind, int rows) {
		return parseLayout(null, kind, rows, "gui");
	}

	private static Layout parseLayout(@Nullable ConfigurationSection section, Kind kind, int defaultRows, String path) {
		int rows = defaultRows;
		String title = null;
		ItemStack filler = null;
		Set<Integer> fillerSlots = null;

		if (section != null) {
			if (section.contains("title")) {
				title = ColorUtils.colorize(section.getString("title"));
			}

			if (section.contains("rows")) {
				final int wanted = section.getInt("rows", -1);
				if (wanted >= MIN_ROWS && wanted <= MAX_ROWS) {
					rows = wanted;
				} else {
					LOGGER.warning(path + ".rows in " + FILE + " must be a number from " + MIN_ROWS + " to " + MAX_ROWS
							+ ", found: " + section.get("rows") + ". Using " + defaultRows + " rows");
				}
			}
		}
		final int size = rows * 9;

		final ConfigurationSection fillerSection = section == null ? null : section.getConfigurationSection("filler");
		if (fillerSection != null && fillerSection.getBoolean("enabled", true)) {
			try {
				filler = ConfigItems.parseIcon(fillerSection, "GRAY_STAINED_GLASS_PANE", "&r");
				if (fillerSection.get("slots") != null) {
					fillerSlots = MenuSlots.parse(fillerSection.get("slots"), size, path + ".filler.slots", FILE);
				}
			} catch (ParseException e) {
				LOGGER.warning("Ignoring " + path + ".filler in " + FILE + ": " + e.getMessage());
			}
		}

		// The editor keeps its bottom row for the buttons, like it always did
		Set<Integer> emptySlots = new TreeSet<>();
		if (kind == Kind.EDIT) {
			for (int slot = size - 9; slot < size; slot++) {
				emptySlots.add(slot);
			}
		}
		if (section != null && section.get("empty-slots") != null) {
			emptySlots = MenuSlots.parse(section.get("empty-slots"), size, path + ".empty-slots", FILE);
		}

		Button edit = null;
		Button back = null;
		Button next = null;
		if (kind == Kind.MAIN) {
			edit = parseButton(section, "edit_button", "BARRIER", Lang.SCENARIO_GLOBAL_ITEM_EDIT, size - 1, size, path);
		} else {
			back = parseButton(section, "back_button", "ARROW", Lang.SCENARIO_GLOBAL_ITEM_BACK, size - 9, size, path);
			next = parseButton(section, "next_button", "ARROW", Lang.SCENARIO_GLOBAL_ITEM_NEXT, size - 1, size, path);
		}

		return new Layout(kind, title, rows, filler, fillerSlots, emptySlots, edit, back, next);
	}

	@Nullable
	private static Button parseButton(@Nullable ConfigurationSection menu, String key, String defaultMaterial, String defaultName,
									  int defaultSlot, int size, String menuPath) {
		final ConfigurationSection section = menu == null ? null : menu.getConfigurationSection(key);
		final String path = menuPath + "." + key;

		if (section != null && !section.getBoolean("enabled", true)) {
			return null;
		}

		ItemStack icon;
		try {
			icon = section == null
					? ConfigItems.parseIcon(emptySection(), defaultMaterial, defaultName)
					: ConfigItems.parseIcon(section, defaultMaterial, defaultName);
		} catch (ParseException e) {
			LOGGER.warning("Ignoring " + path + " in " + FILE + ", using the default button: " + e.getMessage());
			try {
				icon = ConfigItems.parseIcon(emptySection(), defaultMaterial, defaultName);
			} catch (ParseException impossible) {
				return null;
			}
		}

		int slot = defaultSlot;
		if (section != null && section.contains("slot")) {
			final int wanted = section.getInt("slot", -1);
			if (wanted >= 0 && wanted < size) {
				slot = wanted;
			} else {
				LOGGER.warning(path + ".slot in " + FILE + " must be from 0 to " + (size - 1) + ", found: " + section.get("slot")
						+ ". Using slot " + defaultSlot);
			}
		}
		return new Button(icon, slot);
	}

	private static ConfigurationSection emptySection() {
		return new MemoryConfiguration();
	}

	private static void parseItem(@Nullable ConfigurationSection section, Builder builder) {
		if (section == null) {
			return;
		}

		if (section.contains("name")) {
			builder.itemName = ColorUtils.colorize(section.getString("name"));
		}

		if (section.isList("lore")) {
			builder.itemLore = ColorUtils.colorize(section.getStringList("lore"));
		} else if (section.isString("lore")) {
			builder.itemLore = ColorUtils.colorize(Collections.singletonList(section.getString("lore")));
		} else if (section.contains("lore")) {
			LOGGER.warning("gui.item.lore in " + FILE + " must be a text or a list of texts, found: " + section.get("lore") + ". Using the default lore");
		}

		builder.descriptionColor = ColorUtils.colorize(section.getString("description-color", builder.descriptionColor));

		if (section.contains("wrap")) {
			final int wanted = section.getInt("wrap", -1);
			if (wanted >= 0 && wanted <= 100) {
				builder.wrap = wanted;
			} else {
				LOGGER.warning("gui.item.wrap in " + FILE + " must be a number from 0 (no wrapping) to 100, found: " + section.get("wrap")
						+ ". Using " + DEFAULT_WRAP);
			}
		}

		builder.enabledGlow = section.getBoolean("enabled-glow", builder.enabledGlow);
		if (section.contains("enabled-amount")) {
			final int wanted = section.getInt("enabled-amount", -1);
			if (wanted >= 1 && wanted <= 64) {
				builder.enabledAmount = wanted;
			} else {
				LOGGER.warning("gui.item.enabled-amount in " + FILE + " must be a number from 1 to 64, found: " + section.get("enabled-amount")
						+ ". Using " + builder.enabledAmount);
			}
		}
	}

	private static void parseStatus(@Nullable ConfigurationSection section, Builder builder) {
		if (section == null) {
			return;
		}
		builder.statusActive = ColorUtils.colorize(section.getString("active", builder.statusActive));
		builder.statusEnabled = ColorUtils.colorize(section.getString("enabled", builder.statusEnabled));
		builder.statusDisabled = ColorUtils.colorize(section.getString("disabled", builder.statusDisabled));
		builder.statusVoted = ColorUtils.colorize(section.getString("voted", builder.statusVoted));
		builder.statusNotVoted = ColorUtils.colorize(section.getString("not-voted", builder.statusNotVoted));
	}

	private static void parseSounds(@Nullable ConfigurationSection section, Builder builder) {
		if (section == null) {
			return;
		}
		// A sound this section doesn't mention stays silent, so a scenarios.yml from before the menus were configurable sounds as it did.
		builder.clickSound = ConfigSound.parse(section.get("click"), "gui.sounds.click", UniversalSound.CLICK, false);
		builder.toggleSound = ConfigSound.parse(section.get("toggle"), "gui.sounds.toggle", UniversalSound.NOTE_PLING, false);
		builder.errorSound = ConfigSound.parse(section.get("error"), "gui.sounds.error", UniversalSound.NOTE_BASS, false);
	}

	Layout getLayout(Kind kind) {
		switch (kind) {
			case EDIT:
				return edit;
			case VOTE:
				return vote;
			default:
				return main;
		}
	}

	ConfigSound getClickSound() {
		return clickSound;
	}

	ConfigSound getToggleSound() {
		return toggleSound;
	}

	ConfigSound getErrorSound() {
		return errorSound;
	}

	String getStatusActive() {
		return statusActive;
	}

	String getStatusEnabled() {
		return statusEnabled;
	}

	String getStatusDisabled() {
		return statusDisabled;
	}

	String getStatusVoted() {
		return statusVoted;
	}

	String getStatusNotVoted() {
		return statusNotVoted;
	}

	/**
	 * Builds the item of a scenario for a menu.
	 *
	 * @param status the text for {@code %status%}, empty to leave that line out
	 * @param highlighted shines and shows the configured amount, for scenarios that are on or voted for
	 */
	ItemStack renderItem(Scenario scenario, String status, boolean highlighted) {
		final ItemStack item = scenario.newIcon();
		final ItemMeta meta = item.getItemMeta();
		final String name = ChatColor.stripColor(scenario.getInfo().getName()).isEmpty() ? scenario.getKey() : scenario.getInfo().getName();

		final String displayName = itemName != null ? itemName : Lang.SCENARIO_GLOBAL_ITEM_COLOR + NAME_PLACEHOLDER;
		meta.setDisplayName(displayName.replace(NAME_PLACEHOLDER, name));
		meta.setLore(buildLore(scenario, status));

		final ItemDisplayAdapter display = UhcCore.getVersionAdapterLoader().getVersionAdapter(ItemDisplayAdapter.class);
		display.hideAttributes(meta);
		if (highlighted && enabledGlow) {
			display.setGlow(meta);
		}
		if (highlighted && enabledAmount > 1) {
			// Non stackable items refuse an amount of 2 unless their stack size is raised first
			UhcCore.getVersionAdapterLoader().getVersionAdapter(SetMaxStackSizeAdapter.class).setMaxStackSize(meta, 64);
		}

		item.setItemMeta(meta);
		if (highlighted && enabledAmount > 1) {
			item.setAmount(enabledAmount);
		}
		return item;
	}

	private List<String> buildLore(Scenario scenario, String status) {
		final List<String> template = itemLore != null
				? itemLore
				: Arrays.asList(DESCRIPTION_PLACEHOLDER, "", STATUS_PLACEHOLDER);

		final List<String> lore = new ArrayList<>();
		for (String line : template) {
			if (line.contains(DESCRIPTION_PLACEHOLDER)) {
				for (String description : scenario.getInfo().getDescription()) {
					lore.addAll(wrap(descriptionColor + description, wrap));
				}
			} else if (line.contains(STATUS_PLACEHOLDER)) {
				if (!status.isEmpty()) {
					lore.add(line.replace(STATUS_PLACEHOLDER, status));
				}
			} else {
				lore.add(line.replace(NAME_PLACEHOLDER, scenario.getInfo().getName()));
			}
		}

		// A scenario without a status leaves the blank line before it dangling
		while (!lore.isEmpty() && lore.get(lore.size() - 1).trim().isEmpty()) {
			lore.remove(lore.size() - 1);
		}
		return lore;
	}

	/**
	 * Lore lines don't wrap by themselves, the client cuts them off at the edge of the screen. Breaks at spaces and
	 * carries the colors of a line over to the next one.
	 */
	static List<String> wrap(String text, int width) {
		if (width <= 0 || ChatColor.stripColor(text).length() <= width) {
			return Collections.singletonList(text);
		}

		final List<String> lines = new ArrayList<>();
		final StringBuilder line = new StringBuilder();
		for (String word : text.split(" ")) {
			final String candidate = line.length() == 0 ? word : line + " " + word;
			if (line.length() > 0 && ChatColor.stripColor(candidate).length() > width) {
				lines.add(line.toString());
				line.setLength(0);
				line.append(ChatColor.getLastColors(lines.get(lines.size() - 1))).append(word);
			} else {
				line.setLength(0);
				line.append(candidate);
			}
		}
		if (line.length() > 0) {
			lines.add(line.toString());
		}
		return lines;
	}

	/**
	 * Holds the defaults, which are also what a scenarios.yml without a gui section gets.
	 */
	private static class Builder {
		private Layout main;
		private Layout edit;
		private Layout vote;
		private String itemName = null;
		private List<String> itemLore = null;
		private String descriptionColor = ColorUtils.colorize("&7");
		private int wrap = DEFAULT_WRAP;
		private boolean enabledGlow = true;
		private int enabledAmount = 2;
		private String statusActive = ColorUtils.colorize("&aActive in this game");
		private String statusEnabled = ColorUtils.colorize("&aEnabled &7(click to disable)");
		private String statusDisabled = ColorUtils.colorize("&cDisabled &7(click to enable)");
		private String statusVoted = ColorUtils.colorize("&aVoted &7(click to remove your vote)");
		private String statusNotVoted = ColorUtils.colorize("&eClick to vote");
		private ConfigSound clickSound = ConfigSound.parse(null, "gui.sounds.click", UniversalSound.CLICK, false);
		private ConfigSound toggleSound = ConfigSound.parse(null, "gui.sounds.toggle", UniversalSound.NOTE_PLING, false);
		private ConfigSound errorSound = ConfigSound.parse(null, "gui.sounds.error", UniversalSound.NOTE_BASS, false);
	}

}
