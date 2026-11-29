package com.gmail.val59000mc.scenarios;

import com.gmail.val59000mc.UhcCore;
import com.gmail.val59000mc.configuration.MainConfig;
import com.gmail.val59000mc.events.UhcGameStateChangedEvent;
import com.gmail.val59000mc.events.UhcTimeEvent;
import com.gmail.val59000mc.game.GameManager;
import com.gmail.val59000mc.game.GameState;
import com.gmail.val59000mc.languages.Lang;
import com.gmail.val59000mc.players.PlayerManager;
import com.gmail.val59000mc.players.TeamManager;
import com.gmail.val59000mc.scoreboard.ScoreboardManager;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.block.Block;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.scheduler.BukkitTask;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Used as event listener for a scenario (automatically registered).
 * In here you should handle anything related to the scenario.
 * See {@link #onEnable()} &amp; {@link #onDisable()}
 * <p>
 * The clock hooks and the run* helpers below clean up after themselves when the scenario is switched off.
 */
public abstract class ScenarioListener implements Listener {

	// Set by the ScenarioManager right before the options are loaded, null for a listener created by hand.
	private Scenario scenario;
	private final List<BukkitTask> tasks = new ArrayList<>();
	private final List<Runnable> cleanups = new ArrayList<>();
	private Map<String, String> messages = Collections.emptyMap();
	private boolean pvpSeen;

	public GameManager getGameManager(){
		return GameManager.getGameManager();
	}

	public PlayerManager getPlayerManager(){
		return getGameManager().getPlayerManager();
	}

	public TeamManager getTeamManager(){
		return getGameManager().getTeamManager();
	}

	public ScoreboardManager getScoreboardManager(){
		return getGameManager().getScoreboardManager();
	}

	public ScenarioManager getScenarioManager(){
		return getGameManager().getScenarioManager();
	}

	public MainConfig getConfiguration(){
		return getGameManager().getConfig();
	}

	/**
	 * Used to check if a scenario is enabled.
	 * @param scenario Scenario to check.
	 * @return Returns true if the scenario is enabled.
	 */
	public boolean isEnabled(Scenario scenario) {
		return getScenarioManager().isEnabled(scenario);
	}

	/**
	 * Gets called when the scenario is enabled.
	 */
	public void onEnable() {}

	/**
	 * Gets called when the scenario is disabled.
	 */
	public void onDisable() {}

	/**
	 * Gets called once a second while the game clock runs, so not while the timer is paused. It follows
	 * {@code /uhccore timer} too, which is why scenarios should schedule their events from this and from
	 * {@code elapsedSeconds}, and not with their own repeating tasks.
	 * @param elapsedSeconds Seconds since the game started.
	 */
	public void onSecond(long elapsedSeconds) {}

	/**
	 * Gets called the first second the game clock sees PvP enabled. A scenario that is switched on after PvP started
	 * doesn't get it.
	 */
	public void onPvpEnabled() {}

	public void onDeathmatchStart() {}

	/**
	 * The messages of this scenario with their English text, by id. They are written to lang.yml under
	 * {@code scenarios.<key>.messages.<id>} the first time the scenario is enabled, so admins can translate them.
	 * Read them back with {@link #message(String, String...)}.
	 * @return Messages by id, color codes with &amp; work.
	 */
	protected Map<String, String> defaultMessages() {
		return Collections.emptyMap();
	}

	/**
	 * @return true for a block this scenario wants players to be able to use, even with one of the plugin's items in
	 * hand. Those items take the right click otherwise.
	 */
	public boolean claimsBlock(Block block) {
		return false;
	}

	/**
	 * @param id Id from {@link #defaultMessages()}.
	 * @param replacements Pairs of placeholder and value, like {@code "%player%", name}.
	 * @return The message from lang.yml with the placeholders filled in and colors applied.
	 */
	protected String message(String id, String... replacements) {
		String text = messages.get(id);
		if (text == null) {
			return id;
		}
		// The name comes from lang.yml like the menu's, so the two can't disagree after a translation
		text = text.replace("%scenario%", ChatColor.stripColor(scenario.getInfo().getName()));
		for (int i = 0; i + 1 < replacements.length; i += 2) {
			text = text.replace(replacements[i], replacements[i + 1]);
		}
		return text;
	}

	/**
	 * Runs once after the given ticks, unless the scenario is disabled first.
	 */
	protected BukkitTask runLater(long ticks, Runnable task) {
		return track(Bukkit.getScheduler().runTaskLater(UhcCore.getPlugin(), task, Math.max(0, ticks)));
	}

	/**
	 * Runs every {@code period} ticks until the scenario is disabled. For things that have to look smooth, like particles.
	 * Anything that depends on how far the game has got belongs in {@link #onSecond(long)}.
	 */
	protected BukkitTask runRepeating(long delay, long period, Runnable task) {
		return track(Bukkit.getScheduler().runTaskTimer(UhcCore.getPlugin(), task, Math.max(0, delay), Math.max(1, period)));
	}

	/**
	 * Runs when the scenario is disabled, after {@link #onDisable()}. For removing what the scenario put in the world.
	 */
	protected void onCleanup(Runnable cleanup) {
		cleanups.add(cleanup);
	}

	private BukkitTask track(BukkitTask task) {
		// Finished one-shot tasks pile up otherwise, a scenario that schedules something every few seconds all game
		tasks.removeIf(t -> !Bukkit.getScheduler().isQueued(t.getTaskId()) && !Bukkit.getScheduler().isCurrentlyRunning(t.getTaskId()));
		tasks.add(task);
		return task;
	}

	/**
	 * Called by the {@link ScenarioManager} right before the options load.
	 */
	final void attach(Scenario scenario) {
		this.scenario = scenario;
		this.pvpSeen = getGameManager().getPvp();
		this.messages = Lang.loadScenarioMessages(scenario.getKey(), defaultMessages());
	}

	/**
	 * Called by the {@link ScenarioManager} once {@link #onDisable()} is done.
	 */
	final void detach() {
		for (BukkitTask task : tasks) {
			task.cancel();
		}
		tasks.clear();

		List<Runnable> toRun = new ArrayList<>(cleanups);
		cleanups.clear();
		for (Runnable cleanup : toRun) {
			try {
				cleanup.run();
			} catch (RuntimeException ex) {
				UhcCore.getPlugin().getLogger().warning("Cleanup of scenario " + (scenario == null ? "?" : scenario.getKey()) + " failed: " + ex);
			}
		}
	}

	@EventHandler
	public final void scenarioBaseOnClock(UhcTimeEvent event) {
		if (!pvpSeen && getGameManager().getPvp()) {
			pvpSeen = true;
			onPvpEnabled();
		}
		onSecond(event.getTotalTime());
	}

	@EventHandler
	public final void scenarioBaseOnStateChanged(UhcGameStateChangedEvent event) {
		if (event.getNewGameState() == GameState.DEATHMATCH) {
			onDeathmatchStart();
		}
	}

}
