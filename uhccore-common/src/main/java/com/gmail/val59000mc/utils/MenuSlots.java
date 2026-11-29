package com.gmail.val59000mc.utils;

import java.util.Collection;
import java.util.Collections;
import java.util.Set;
import java.util.TreeSet;
import java.util.logging.Logger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Reads the slot lists of the menu sections in the config files.
 */
public final class MenuSlots {

	private static final Logger LOGGER = Logger.getLogger(MenuSlots.class.getCanonicalName());

	// A few digits at most: no inventory is bigger than 54 slots, and this keeps parseInt from overflowing.
	private static final Pattern SLOT_RANGE = Pattern.compile("(\\d{1,4})\\s*-\\s*(\\d{1,4})");
	private static final Pattern SLOT_NUMBER = Pattern.compile("\\d{1,4}");

	private MenuSlots() {
	}

	/**
	 * Reads a list of slots where each entry is a number or a range, like {@code [0-8, 45, 46-53]}.
	 * YAML hands us integers for {@code 45} and strings for {@code 0-8}, so both are handled.
	 *
	 * @param path where the list lives in the file, only used in warnings
	 * @param fileName the config file, only used in warnings
	 */
	public static Set<Integer> parse(Object raw, int size, String path, String fileName) {
		final Set<Integer> slots = new TreeSet<>();
		final Collection<?> entries = raw instanceof Collection ? (Collection<?>) raw : Collections.singletonList(raw);
		for (Object entry : entries) {
			for (String token : String.valueOf(entry).split("[,;]")) {
				final String slot = token.trim();
				if (slot.isEmpty()) {
					continue;
				}

				final Matcher range = SLOT_RANGE.matcher(slot);
				if (range.matches()) {
					final int first = Integer.parseInt(range.group(1));
					final int last = Integer.parseInt(range.group(2));
					for (int i = Math.min(first, last); i <= Math.max(first, last); i++) {
						addSlot(slots, i, size, path, fileName);
					}
				} else if (SLOT_NUMBER.matcher(slot).matches()) {
					addSlot(slots, Integer.parseInt(slot), size, path, fileName);
				} else {
					LOGGER.warning("Ignoring '" + slot + "' in " + path + " of " + fileName + ", use numbers or ranges like 0-8");
				}
			}
		}
		return Collections.unmodifiableSet(slots);
	}

	private static void addSlot(Set<Integer> slots, int slot, int size, String path, String fileName) {
		if (slot < size) {
			slots.add(slot);
		} else {
			LOGGER.warning("Ignoring slot " + slot + " in " + path + " of " + fileName + ", the menu only has " + size + " slots (0-" + (size - 1) + ")");
		}
	}

}
