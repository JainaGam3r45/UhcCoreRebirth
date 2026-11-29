package com.gmail.val59000mc.scenarios;

import com.gmail.val59000mc.configuration.MainConfig;
import com.gmail.val59000mc.configuration.YamlFile;
import com.gmail.val59000mc.game.GameManager;
import com.gmail.val59000mc.languages.Lang;
import com.gmail.val59000mc.players.UhcPlayer;
import com.gmail.val59000mc.scenarios.ScenarioMenuSettings.Button;
import com.gmail.val59000mc.scenarios.ScenarioMenuSettings.Kind;
import com.gmail.val59000mc.scenarios.ScenarioMenuSettings.Layout;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * The three scenario menus: the active scenarios, the editor, and the vote. They are found by their inventory holder and
 * the slot map of the holder, never by title or item name (both are configurable and translatable), the same way
 * the kit menu works. Clicks and drags in them are always cancelled by the listener.
 */
final class ScenarioMenu {

	private enum Action {
		EDIT, BACK, NEXT
	}

	private final ScenarioManager manager;
	// Not built in the constructor: the icons need the version adapters, and the scenario manager exists before those do
	private ScenarioMenuSettings settings;

	ScenarioMenu(ScenarioManager manager) {
		this.manager = manager;
	}

	/**
	 * Reads the gui section of scenarios.yml, the menus opened from now on use it.
	 */
	void load(YamlFile scenariosFile) {
		settings = ScenarioMenuSettings.parse(scenariosFile.getConfigurationSection("gui"));
	}

	private ScenarioMenuSettings settings() {
		if (settings == null) {
			settings = ScenarioMenuSettings.parse(null);
		}
		return settings;
	}

	static boolean isScenarioMenu(Inventory inventory) {
		return inventory.getHolder() instanceof Holder;
	}

	Inventory openMain(boolean canEdit) {
		return create(Kind.MAIN, 0, canEdit, null);
	}

	Inventory openEdit(int page) {
		return create(Kind.EDIT, page, true, null);
	}

	Inventory openVote(UhcPlayer voter) {
		return create(Kind.VOTE, 0, false, voter);
	}

	private Inventory create(Kind kind, int page, boolean canEdit, UhcPlayer voter) {
		final Layout layout = settings().getLayout(kind);
		final List<Scenario> scenarios = scenariosOf(kind);
		final int capacity = capacityOf(layout);
		final int pages = Math.max(1, (scenarios.size() + capacity - 1) / capacity);
		final int safePage = Math.max(0, Math.min(page, pages - 1));

		final Holder holder = new Holder(kind, safePage, canEdit, voter);
		final Inventory inventory = Bukkit.createInventory(holder, layout.getSize(), layout.getTitle(safePage + 1, pages));
		holder.inventory = inventory;
		render(holder);
		return inventory;
	}

	/**
	 * Fills the inventory of the holder. Called again after a click, so the menu changes without closing.
	 */
	private void render(Holder holder) {
		final Layout layout = settings().getLayout(holder.kind);
		final Inventory inventory = holder.inventory;
		final List<Scenario> scenarios = scenariosOf(holder.kind);
		final int capacity = capacityOf(layout);
		final int pages = Math.max(1, (scenarios.size() + capacity - 1) / capacity);

		inventory.clear();
		holder.scenarioSlots.clear();
		holder.actions.clear();

		final Set<Integer> reserved = reservedSlots(layout);
		final List<Integer> free = new ArrayList<>();
		for (int slot = 0; slot < layout.getSize(); slot++) {
			if (!reserved.contains(slot)) {
				free.add(slot);
			}
		}

		final int first = holder.page * capacity;
		for (int i = 0; i < capacity && first + i < scenarios.size(); i++) {
			final Scenario scenario = scenarios.get(first + i);
			final int slot = free.get(i);
			holder.scenarioSlots.put(slot, scenario);
			inventory.setItem(slot, itemOf(holder, scenario));
		}

		place(holder, Action.EDIT, layout.getEdit(), holder.kind == Kind.MAIN && holder.canEdit);
		place(holder, Action.BACK, layout.getBack(), holder.kind == Kind.EDIT || holder.page > 0);
		place(holder, Action.NEXT, layout.getNext(), holder.page + 1 < pages);

		for (int slot = 0; slot < layout.getSize(); slot++) {
			if (inventory.getItem(slot) == null && layout.isFillerSlot(slot)) {
				inventory.setItem(slot, layout.getFiller().clone());
			}
		}
	}

	private void place(Holder holder, Action action, Button button, boolean shown) {
		if (button != null && shown) {
			holder.inventory.setItem(button.getSlot(), button.newIcon());
			holder.actions.put(button.getSlot(), action);
		}
	}

	private ItemStack itemOf(Holder holder, Scenario scenario) {
		switch (holder.kind) {
			case EDIT:
				final boolean on = manager.isEnabled(scenario);
				return settings().renderItem(scenario, on ? settings().getStatusEnabled() : settings().getStatusDisabled(), on);
			case VOTE:
				final boolean voted = holder.voter.getScenarioVotes().contains(scenario);
				return settings().renderItem(scenario, voted ? settings().getStatusVoted() : settings().getStatusNotVoted(), voted);
			default:
				return settings().renderItem(scenario, settings().getStatusActive(), false);
		}
	}

	private List<Scenario> scenariosOf(Kind kind) {
		final List<Scenario> scenarios = new ArrayList<>();
		switch (kind) {
			case EDIT:
				for (Scenario scenario : manager.getRegisteredScenarios()) {
					if (scenario.isCompatibleWithVersion()) {
						scenarios.add(scenario);
					}
				}
				break;
			case VOTE:
				for (Scenario scenario : manager.getRegisteredScenarios()) {
					if (manager.isVotable(scenario)) {
						scenarios.add(scenario);
					}
				}
				break;
			default:
				for (Scenario scenario : manager.getEnabledScenarios()) {
					if (scenario.isCompatibleWithVersion()) {
						scenarios.add(scenario);
					}
				}
		}
		return scenarios;
	}

	/**
	 * How many scenarios fit in a page: everything but the buttons and the slots reserved for the filler.
	 */
	private int capacityOf(Layout layout) {
		return Math.max(1, layout.getSize() - reservedSlots(layout).size());
	}

	private Set<Integer> reservedSlots(Layout layout) {
		final Set<Integer> reserved = new HashSet<>();
		for (Button button : new Button[]{layout.getEdit(), layout.getBack(), layout.getNext()}) {
			if (button != null) {
				reserved.add(button.getSlot());
			}
		}
		reserved.addAll(layout.getEmptySlots());
		for (int slot = 0; slot < layout.getSize(); slot++) {
			if (layout.isReservedForFiller(slot)) {
				reserved.add(slot);
			}
		}
		return reserved;
	}

	/**
	 * Handles a click in an inventory that {@link #isScenarioMenu} accepted. The caller cancels the event first.
	 */
	void handleClick(InventoryClickEvent event, Player player, UhcPlayer uhcPlayer) {
		final Holder holder = (Holder) event.getInventory().getHolder();
		final int slot = event.getRawSlot();
		if (slot < 0 || slot >= event.getInventory().getSize() || event.getInventory().getItem(slot) == null) {
			return;
		}

		// Right clicks used to print the description in the chat. It is in the lore now, so they are ignored on purpose.
		if (event.getClick() != ClickType.LEFT && event.getClick() != ClickType.SHIFT_LEFT) {
			return;
		}

		final Action action = holder.actions.get(slot);
		if (action != null) {
			settings().getClickSound().play(player);
			handleAction(holder, action, player, uhcPlayer);
			return;
		}

		final Scenario scenario = holder.scenarioSlots.get(slot);
		if (scenario == null) {
			settings().getClickSound().play(player);
			return;
		}

		switch (holder.kind) {
			case EDIT:
				manager.toggleScenario(scenario);
				settings().getToggleSound().play(player);
				render(holder);
				break;
			case VOTE:
				if (toggleVote(uhcPlayer, scenario)) {
					settings().getToggleSound().play(player);
					render(holder);
				} else {
					settings().getErrorSound().play(player);
				}
				break;
			default:
				settings().getClickSound().play(player);
		}
	}

	private void handleAction(Holder holder, Action action, Player player, UhcPlayer uhcPlayer) {
		switch (action) {
			case EDIT:
				uhcPlayer.setBrowsingPage(0);
				player.openInventory(openEdit(0));
				break;
			case BACK:
				if (holder.kind == Kind.EDIT && holder.page == 0) {
					player.openInventory(openMain(true));
				} else {
					reopen(holder, player, uhcPlayer, holder.page - 1);
				}
				break;
			case NEXT:
				reopen(holder, player, uhcPlayer, holder.page + 1);
				break;
		}
	}

	// A new inventory, not a re-render: the title can carry the page number
	private void reopen(Holder holder, Player player, UhcPlayer uhcPlayer, int page) {
		uhcPlayer.setBrowsingPage(page);
		player.openInventory(create(holder.kind, page, holder.canEdit, holder.voter));
	}

	/**
	 * @return false when the vote didn't change because the player is out of votes
	 */
	private boolean toggleVote(UhcPlayer uhcPlayer, Scenario scenario) {
		if (uhcPlayer.getScenarioVotes().contains(scenario)) {
			uhcPlayer.getScenarioVotes().remove(scenario);
			return true;
		}

		final int maxVotes = GameManager.getGameManager().getConfig().get(MainConfig.MAX_SCENARIO_VOTES);
		if (uhcPlayer.getScenarioVotes().size() >= maxVotes) {
			uhcPlayer.sendMessage(Lang.SCENARIO_GLOBAL_VOTE_MAX.replace("%max%", String.valueOf(maxVotes)));
			return false;
		}
		uhcPlayer.getScenarioVotes().add(scenario);
		return true;
	}

	private static class Holder implements InventoryHolder {

		private final Kind kind;
		private final int page;
		private final boolean canEdit;
		private final UhcPlayer voter;
		private final Map<Integer, Scenario> scenarioSlots = new HashMap<>();
		private final Map<Integer, Action> actions = new HashMap<>();
		private Inventory inventory;

		private Holder(Kind kind, int page, boolean canEdit, UhcPlayer voter) {
			this.kind = kind;
			this.page = page;
			this.canEdit = canEdit;
			this.voter = voter;
		}

		@Override
		public Inventory getInventory() {
			return inventory;
		}

	}

}
