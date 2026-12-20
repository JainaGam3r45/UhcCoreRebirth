package com.gmail.val59000mc.snowfall;

import com.gmail.val59000mc.UhcCore;
import com.gmail.val59000mc.configuration.MainConfig;
import com.gmail.val59000mc.configuration.YamlFile;
import com.gmail.val59000mc.game.GameManager;
import com.gmail.val59000mc.game.GameState;
import com.gmail.val59000mc.languages.Lang;
import com.gmail.val59000mc.maploader.MapLoader;
import com.gmail.val59000mc.schematics.Lobby;
import com.gmail.val59000mc.utils.FileUtils;
import com.gmail.val59000mc.utils.VersionUtils;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.World.Environment;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.scheduler.BukkitTask;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class SnowfallManager {

	private static final Logger LOGGER = Logger.getLogger(SnowfallManager.class.getCanonicalName());

	private static final String FILE_NAME = "snowfall.yml";
	private static final String PLAYERS_FILE_NAME = "snowfall-players.yml";
	public static final String PERMISSION = "uhc-core.snowfall";
	public static final String ADMIN_PERMISSION = "uhc-core.snowfall.admin";

	private static final long WINDOW_CHECK_TICKS = 1200;
	private static final long CONTROLLER_TICKS = 10;
	private static final long ROLL_TICKS = 20;
	private static final long HOUSEKEEPING_TICKS = 100;
	private static final int LOBBY_BOX_HALF = 10;
	private static final int LOBBY_BOX_ROOF = 5;
	private static final double LOBBY_RANGE_SQUARED = 40 * 40;
	private static final double LOBBY_RANGE_Y = 40;
	private static final double MIN_MULTIPLIER = 0.1;
	private static final int MAX_FAILED_TICKS = 5;
	// UhcCore moves a joining player to the lobby a moment after the join event, the welcome waits for it
	private static final long WELCOME_DELAY_TICKS = 40;
	private static final int MAX_SHOWS = 24;
	private static final double SHOWS_MIN_MULTIPLIER = 0.5;

	enum Profile {
		LOBBY, PLAYING, DEATHMATCH, OTHER, NONE
	}

	static final class Stats {
		final int online;
		final int eligible;
		final int served;
		final double packetsPerSecond;
		final double particlesPerSecond;
		final double msPerTick;
		final double msPeak;
		final double multiplier;
		final double scale;
		final double userFactor;
		final String window;
		final String preset;
		final boolean gusting;
		final String renderer;
		final int[] results;
		final int[] profiles;

		private Stats(int online, int eligible, int served, double packetsPerSecond, double particlesPerSecond, double msPerTick,
				double msPeak, double multiplier, double scale, double userFactor, String window, String preset, boolean gusting, String renderer,
				int[] results, int[] profiles) {
			this.online = online;
			this.eligible = eligible;
			this.served = served;
			this.packetsPerSecond = packetsPerSecond;
			this.particlesPerSecond = particlesPerSecond;
			this.msPerTick = msPerTick;
			this.msPeak = msPeak;
			this.multiplier = multiplier;
			this.scale = scale;
			this.userFactor = userFactor;
			this.window = window;
			this.preset = preset;
			this.gusting = gusting;
			this.renderer = renderer;
			this.results = results;
			this.profiles = profiles;
		}
	}

	private final GameManager gameManager;
	private final File dataFolder;
	private final List<PlayerSnow> states = new ArrayList<>();
	private final Map<UUID, PlayerSnow> byId = new HashMap<>();
	private final List<SnowShow> shows = new ArrayList<>();
	private final List<PlayerSnow> pendingWelcomes = new ArrayList<>();

	private SnowfallSettings settings;
	private SnowfallPlayers players;
	private SnowRenderer renderer;
	private SnowfallWind wind;
	private SnowfallEmitter emitter;
	private SnowfallListener listener;
	private BukkitTask task;

	private long tick;
	private int period = 2;
	private int joined;
	private int failedTicks;
	private boolean playerErrorLogged;
	private boolean showErrorLogged;

	private SnowfallSettings.Preset presetOverride;
	private Boolean forceOverride;
	private double userFactor = 1;

	private boolean windowOpen;
	private double multiplier = 1;
	private double scale = 1;

	private double msEma;
	private double msPeakNow;
	private double msPeakShown;
	private long lastPackets;
	private long lastParticles;
	private double packetsPerSecond;
	private double particlesPerSecond;
	private int served;
	private int eligible;
	private final int[] results = new int[5];
	private final int[] profileCounts = new int[Profile.values().length];

	private World uhcWorld;
	private World lobbyWorld;
	private Location lobbyLocation;
	private boolean lobbyBox;
	private final List<World> extraWorlds = new ArrayList<>();

	public SnowfallManager(GameManager gameManager) {
		this.gameManager = gameManager;
		this.dataFolder = UhcCore.getPlugin().getDataFolder();
	}

	public void start() {
		stop();

		settings = loadSettings();
		players = new SnowfallPlayers(new File(dataFolder, PLAYERS_FILE_NAME));
		players.load();

		try {
			renderer = VersionUtils.isAtLeast(9) ? new ParticleRenderer() : new LegacyRenderer();
		} catch (RuntimeException | LinkageError e) {
			LOGGER.log(Level.WARNING, "Snowfall can't draw particles on this server and stays off", e);
			renderer = null;
			return;
		}
		wind = new SnowfallWind(settings, 0);
		emitter = new SnowfallEmitter(this, settings, renderer, wind);
		applySettings();
		LOGGER.info("Snowfall: " + renderer.describe());

		listener = new SnowfallListener(this);
		Bukkit.getPluginManager().registerEvents(listener, UhcCore.getPlugin());
		for (Player player : Bukkit.getOnlinePlayers()) {
			addPlayer(player);
		}

		refreshWorlds();
		checkWindow();
		task = Bukkit.getScheduler().runTaskTimer(UhcCore.getPlugin(), this::onTick, 1L, 1L);
	}

	public void stop() {
		if (task != null) {
			task.cancel();
			task = null;
		}
		if (listener != null) {
			HandlerList.unregisterAll(listener);
			listener = null;
		}
		if (players != null) {
			players.flush(true);
		}
		states.clear();
		byId.clear();
		shows.clear();
		pendingWelcomes.clear();
		extraWorlds.clear();
		uhcWorld = null;
		lobbyWorld = null;
		lobbyLocation = null;
		if (emitter != null) {
			emitter.configure(settings, renderer, wind);
		}
		presetOverride = null;
		forceOverride = null;
		userFactor = 1;
		multiplier = 1;
		scale = 1;
		failedTicks = 0;
		tick = 0;
		lastPackets = 0;
		lastParticles = 0;
	}

	public void reload() {
		if (!isRunning()) {
			start();
			return;
		}
		settings = loadSettings();
		presetOverride = null;
		forceOverride = null;
		userFactor = 1;
		wind.configure(settings, tick / 20.0);
		emitter.configure(settings, renderer, wind);
		applySettings();
		for (PlayerSnow state : states) {
			state.enabled = isEnabledFor(state.id);
			state.density = -1;
			state.nextStarTick = 0;
		}
		refreshWorlds();
		checkWindow();
	}

	private SnowfallSettings loadSettings() {
		try {
			final YamlFile cfg = FileUtils.saveResourceIfNotAvailable(UhcCore.getPlugin(), FILE_NAME);
			cfg.addMissingKeysFromTemplate();
			return new SnowfallSettings(cfg);
		} catch (IOException | InvalidConfigurationException | RuntimeException ex) {
			LOGGER.log(Level.WARNING, "Unable to read " + FILE_NAME + ", snowfall uses its defaults", ex);
			return new SnowfallSettings(new YamlConfiguration());
		}
	}

	private void applySettings() {
		period = Math.max(1, Math.round(20f / settings.updatesPerSecond));
	}

	void addPlayer(Player player) {
		if (byId.containsKey(player.getUniqueId())) {
			return;
		}
		final PlayerSnow state = new PlayerSnow(player, joined++);
		state.enabled = isEnabledFor(state.id);
		state.permitted = player.hasPermission(PERMISSION);
		states.add(state);
		byId.put(state.id, state);
	}

	void removePlayer(Player player) {
		final PlayerSnow state = byId.remove(player.getUniqueId());
		if (state != null) {
			states.remove(state);
			pendingWelcomes.remove(state);
		}
		cancelShows(player);
	}

	void markCombat(Player player) {
		final PlayerSnow state = byId.get(player.getUniqueId());
		if (state != null) {
			state.combatUntilTick = tick + settings.combatSeconds * 20L;
		}
	}

	boolean isEnabledFor(UUID id) {
		final Boolean choice = players.getChoice(id);
		return choice != null ? choice : settings.defaultForNewPlayers;
	}

	public boolean setEnabled(Player player, boolean enabled) {
		players.setChoice(player.getUniqueId(), enabled);
		final PlayerSnow state = byId.get(player.getUniqueId());
		if (state != null) {
			state.enabled = enabled;
			state.density = -1;
		}
		return enabled;
	}

	public boolean toggle(Player player) {
		return setEnabled(player, !isEnabledFor(player.getUniqueId()));
	}

	private void onTick() {
		final long started = System.nanoTime();
		try {
			tick++;
			final double now = tick / 20.0;

			if (tick % WINDOW_CHECK_TICKS == 0) {
				checkWindow();
			}
			if (tick % HOUSEKEEPING_TICKS == 0) {
				housekeeping();
			}
			if (tick % ROLL_TICKS == 0) {
				roll();
			}

			if (windowOpen) {
				wind.tick(now);
				final int phase = (int) (tick % period);
				for (int i = 0, size = states.size(); i < size; i++) {
					final PlayerSnow state = states.get(i);
					if (state.slot % period != phase) {
						continue;
					}
					try {
						if (emitter.update(state, tick, now)) {
							state.lastEmitTick = tick;
						}
						if (settings.starEnabled) {
							maybeStar(state);
						}
					} catch (RuntimeException e) {
						if (!playerErrorLogged) {
							playerErrorLogged = true;
							LOGGER.log(Level.WARNING, "Snowfall failed for " + state.player.getName() + ", further errors of this kind are not logged", e);
						}
					}
				}
			}
			// Outside the window check on purpose: an admin can send a show whatever the date
			if (!pendingWelcomes.isEmpty()) {
				startDueWelcomes();
			}
			if (!shows.isEmpty()) {
				runShows();
			}
			failedTicks = 0;
		} catch (RuntimeException e) {
			failedTicks++;
			if (failedTicks == 1) {
				LOGGER.log(Level.WARNING, "Snowfall task failed", e);
			}
			if (failedTicks >= MAX_FAILED_TICKS) {
				LOGGER.warning("Snowfall keeps failing, switching it off until the next reload or restart");
				stop();
				return;
			}
		}

		final double ms = (System.nanoTime() - started) / 1_000_000.0;
		msEma += (ms - msEma) * 0.05;
		if (ms > msPeakNow) {
			msPeakNow = ms;
		}
		if (tick % CONTROLLER_TICKS == 0) {
			control();
		}
	}

	void scheduleWelcome(Player player) {
		final PlayerSnow state = byId.get(player.getUniqueId());
		if (state != null && settings.welcomeEnabled) {
			state.welcomeAtTick = tick + WELCOME_DELAY_TICKS;
			pendingWelcomes.add(state);
		}
	}

	private void startDueWelcomes() {
		for (int i = pendingWelcomes.size() - 1; i >= 0; i--) {
			final PlayerSnow state = pendingWelcomes.get(i);
			if (tick >= state.welcomeAtTick) {
				pendingWelcomes.remove(i);
				welcomeIfDue(state);
			}
		}
	}

	private void welcomeIfDue(PlayerSnow state) {
		final Player player = state.player;
		if (!windowOpen || !settings.welcomeEnabled || !state.isEligible() || !player.isOnline() || player.isDead()
				|| overloaded() || shows.size() >= MAX_SHOWS) {
			return;
		}
		final Profile profile = classify(player.getWorld(), player.getLocation());
		if (profile != Profile.LOBBY && profile != Profile.OTHER) {
			return;
		}
		if (settings.welcomeOncePerDay) {
			final long today = LocalDate.now().toEpochDay();
			if (players.hasWelcomeToday(state.id, today)) {
				return;
			}
			players.setWelcomeDay(state.id, today);
		}
		startShow(state, new WelcomeSwirl(player, renderer, settings));
	}

	private void maybeStar(PlayerSnow state) {
		if (state.nextStarTick == 0) {
			state.nextStarTick = tick + starDelay();
			return;
		}
		if (tick < state.nextStarTick) {
			return;
		}
		state.nextStarTick = tick + starDelay();

		final Player player = state.player;
		if (!state.isEligible() || !player.isOnline() || player.isDead() || tick < state.busyUntilTick
				|| tick < state.combatUntilTick || state.lastResult == SnowfallEmitter.COVERED
				|| overloaded() || shows.size() >= MAX_SHOWS) {
			return;
		}
		if (settings.starLobbyOnly ? state.lastProfile != Profile.LOBBY : state.lastProfile == Profile.NONE) {
			return;
		}
		startShow(state, new ShootingStar(player, renderer, settings));
	}

	private long starDelay() {
		return ThreadLocalRandom.current().nextInt(settings.starIntervalMin, settings.starIntervalMax + 1) * 20L;
	}

	private boolean overloaded() {
		return multiplier < SHOWS_MIN_MULTIPLIER;
	}

	private void startShow(PlayerSnow state, SnowShow show) {
		shows.add(show);
		state.busyUntilTick = tick + show.duration();
	}

	private void runShows() {
		for (int i = shows.size() - 1; i >= 0; i--) {
			boolean alive;
			try {
				alive = shows.get(i).advance();
			} catch (RuntimeException e) {
				alive = false;
				if (!showErrorLogged) {
					showErrorLogged = true;
					LOGGER.log(Level.WARNING, "A snowfall show failed and was dropped, further errors of this kind are not logged", e);
				}
			}
			if (!alive) {
				shows.remove(i);
			}
		}
	}

	private void cancelShows(Player player) {
		for (int i = shows.size() - 1; i >= 0; i--) {
			if (shows.get(i).isOf(player)) {
				shows.remove(i);
			}
		}
	}

	boolean playWelcome(Player player) {
		final PlayerSnow state = byId.get(player.getUniqueId());
		if (state == null || !isRunning()) {
			return false;
		}
		cancelShows(player);
		startShow(state, new WelcomeSwirl(player, renderer, settings));
		return true;
	}

	boolean playStar(Player player) {
		final PlayerSnow state = byId.get(player.getUniqueId());
		if (state == null || !isRunning()) {
			return false;
		}
		cancelShows(player);
		startShow(state, new ShootingStar(player, renderer, settings));
		return true;
	}

	private void control() {
		if (!windowOpen) {
			return;
		}
		if (msEma > settings.maxMsPerTick) {
			multiplier = Math.max(MIN_MULTIPLIER, multiplier * 0.9);
		} else if (msEma < settings.maxMsPerTick * 0.75 && multiplier < 1) {
			multiplier = Math.min(1, multiplier + 0.04);
		}
	}

	private void roll() {
		refreshWorlds();

		int count = 0;
		int active = 0;
		Arrays.fill(results, 0);
		Arrays.fill(profileCounts, 0);
		for (int i = 0, size = states.size(); i < size; i++) {
			final PlayerSnow state = states.get(i);
			if (state.isEligible()) {
				count++;
			}
			if (tick - state.lastEmitTick <= ROLL_TICKS) {
				active++;
			}
			results[state.lastResult]++;
			profileCounts[state.lastProfile.ordinal()]++;
		}
		eligible = count;
		served = active;

		if (count <= settings.scaleFullUntil) {
			scale = 1;
		} else if (count >= settings.scaleMinimumAt) {
			scale = settings.scaleMinimum;
		} else {
			final double t = (count - settings.scaleFullUntil) / (double) (settings.scaleMinimumAt - settings.scaleFullUntil);
			scale = 1 - t * (1 - settings.scaleMinimum);
		}

		final long packets = renderer.packets();
		final long particles = renderer.particles();
		packetsPerSecond = packets - lastPackets;
		particlesPerSecond = particles - lastParticles;
		lastPackets = packets;
		lastParticles = particles;
		msPeakShown = msPeakNow;
		msPeakNow = 0;
	}

	private void housekeeping() {
		for (int i = 0, size = states.size(); i < size; i++) {
			final PlayerSnow state = states.get(i);
			state.permitted = state.player.hasPermission(PERMISSION);
		}
		players.flush(false);
	}

	private void checkWindow() {
		final boolean open = settings.enabled && (isForced() || settings.isInWindow(LocalDate.now()));
		windowOpen = open;
	}

	private boolean isForced() {
		return forceOverride != null ? forceOverride : settings.force;
	}

	private void refreshWorlds() {
		final MapLoader maps = gameManager.getMapLoader();
		uhcWorld = maps.getUhcWorld(Environment.NORMAL);

		final Lobby lobby = maps.getLobby();
		if (lobby == null || lobby.getLocation() == null) {
			lobbyWorld = null;
			lobbyLocation = null;
			lobbyBox = false;
		} else {
			lobbyLocation = lobby.getLocation();
			lobbyWorld = lobbyLocation.getWorld();
			lobbyBox = !gameManager.getConfig().get(MainConfig.LOBBY_IN_DEFAULT_WORLD) && !lobby.isBuild();
		}

		extraWorlds.clear();
		for (String name : settings.worldNames) {
			for (World world : Bukkit.getWorlds()) {
				if (world.getName().equalsIgnoreCase(name) && world.getEnvironment() == Environment.NORMAL) {
					extraWorlds.add(world);
				}
			}
		}
	}

	Profile classify(World world, Location at) {
		if (world.getEnvironment() != Environment.NORMAL) {
			return Profile.NONE;
		}

		final GameState state = gameManager.getGameState();
		if (settings.autoWorlds && state != null && state != GameState.LOADING && (world == uhcWorld || world == lobbyWorld)) {
			if (state == GameState.WAITING || isInLobby(world, at)) {
				return Profile.LOBBY;
			}
			if (world == uhcWorld) {
				return state == GameState.DEATHMATCH ? Profile.DEATHMATCH : Profile.PLAYING;
			}
		}

		for (int i = 0, size = extraWorlds.size(); i < size; i++) {
			if (extraWorlds.get(i) == world) {
				return Profile.OTHER;
			}
		}
		return Profile.NONE;
	}

	private boolean isInLobby(World world, Location at) {
		if (world != lobbyWorld || lobbyLocation == null) {
			return false;
		}
		if (lobbyWorld != uhcWorld) {
			return true;
		}
		final double dx = at.getX() - lobbyLocation.getX();
		final double dz = at.getZ() - lobbyLocation.getZ();
		return dx * dx + dz * dz <= LOBBY_RANGE_SQUARED && Math.abs(at.getY() - lobbyLocation.getY()) <= LOBBY_RANGE_Y;
	}

	private boolean isLobbyBoxUp() {
		if (!lobbyBox) {
			return false;
		}
		final GameState state = gameManager.getGameState();
		return state == GameState.WAITING || state == GameState.STARTING;
	}

	boolean isInLobbyBox(World world, Location at) {
		return hasLobbyRoof(world, at.getBlockX(), at.getBlockZ())
				&& at.getY() >= lobbyLocation.getBlockY() && at.getY() <= lobbyRoofY();
	}

	// The old light heightmap sees through the glass. Use the same columns as Lobby.build.
	boolean hasLobbyRoof(World world, int x, int z) {
		return world == lobbyWorld && isLobbyBoxUp()
				&& Math.abs(x - lobbyLocation.getBlockX()) <= LOBBY_BOX_HALF
				&& Math.abs(z - lobbyLocation.getBlockZ()) <= LOBBY_BOX_HALF;
	}

	int lobbyRoofY() {
		return lobbyLocation.getBlockY() + LOBBY_BOX_ROOF;
	}

	double densityOf(Profile profile) {
		switch (profile) {
			case LOBBY:
				return settings.densityLobby;
			case PLAYING:
				return settings.densityPlaying;
			case DEATHMATCH:
				return settings.densityDeathmatch;
			case OTHER:
				return settings.densityOtherWorlds;
			default:
				return 0;
		}
	}

	SnowfallSettings.Preset preset() {
		return presetOverride != null ? presetOverride : settings.preset;
	}

	double densityFactor() {
		return preset().density * userFactor * multiplier * scale;
	}

	public boolean isRunning() {
		return task != null;
	}

	public boolean isWindowOpen() {
		return windowOpen;
	}

	String windowText() {
		return Lang.SNOWFALL_WINDOW_RANGE
				.replace("%start%", settings.windowStartText())
				.replace("%end%", settings.windowEndText());
	}

	boolean setPreset(String name) {
		final SnowfallSettings.Preset parsed = SnowfallSettings.Preset.parse(name);
		if (parsed == null) {
			return false;
		}
		presetOverride = parsed;
		return true;
	}

	void setUserFactor(double factor) {
		userFactor = factor;
	}

	void setForce(boolean force) {
		forceOverride = force;
		checkWindow();
	}

	double msLimit() {
		return settings.maxMsPerTick;
	}

	boolean isEnabledInConfig() {
		return settings.enabled;
	}

	Stats stats() {
		final String window;
		if (!settings.enabled) {
			window = Lang.SNOWFALL_WINDOW_DISABLED;
		} else if (isForced()) {
			window = Lang.SNOWFALL_WINDOW_FORCED;
		} else {
			window = (windowOpen ? Lang.SNOWFALL_WINDOW_OPEN : Lang.SNOWFALL_WINDOW_CLOSED).replace("%range%", windowText());
		}
		return new Stats(Bukkit.getOnlinePlayers().size(), eligible, served, packetsPerSecond, particlesPerSecond, msEma, msPeakShown,
				multiplier, scale, userFactor, window, preset().name().toLowerCase(Locale.ROOT), wind != null && wind.isGusting(), renderer.describe(),
				results.clone(), profileCounts.clone());
	}

}
