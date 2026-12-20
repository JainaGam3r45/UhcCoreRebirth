package com.gmail.val59000mc.languages;

import com.gmail.val59000mc.UhcCore;
import com.gmail.val59000mc.configuration.YamlFile;
import com.gmail.val59000mc.scenarios.Scenario;
import com.gmail.val59000mc.utils.ColorUtils;
import com.gmail.val59000mc.utils.FileUtils;
import com.gmail.val59000mc.utils.VersionUtils;
import com.gmail.val59000mc.versionadapters.PreGenerationProgress;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import org.apache.commons.lang.Validate;
import org.bukkit.World.Environment;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.FileConfiguration;

import javax.annotation.Nullable;
import java.io.*;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

public class Lang{

	private static final Logger LOGGER = Logger.getLogger(Lang.class.getCanonicalName());

	private static final String DEFAULT_MOTD_LOADING = "&eGenerating the %world%: &a%progress%%";
	private static final String DEFAULT_KICK_LOADING = "Generating the %world%: %progress%% (%chunks%/%total_chunks% chunks). Please retry in a few minutes.";

	public static String GAME_ENOUGH_TEAMS_READY;
	public static String GAME_STARTING;
	public static String GAME_PLEASE_WAIT_TELEPORTING;
	public static String GAME_STARTING_IN;
	public static String GAME_STARTING_CANCELLED;
	public static String GAME_FINISHED;
	public static String GAME_END_STOPPED;
	public static String GAME_SHUTDOWN;
	public static String GAME_STARTING_DEATHMATCH_IN;
	public static String GAME_START_DEATHMATCH;
	public static String GAME_BORDER_START_SHRINKING;
	public static String BORDER_WARNING_NEAR;
	public static String BORDER_WARNING_DANGER;
	public static String DEATHMATCH_ZONE_NEXT;
	public static String DEATHMATCH_ZONE_CLOSING;
	public static String DEATHMATCH_ZONE_FINAL;
	public static String GAME_MEETUP_SURFACE_ENABLED;
	public static String GAME_MEETUP_PULLED_TO_SURFACE;
	public static String GAME_FINAL_HEAL;

	public static String PLAYERS_NETHER_OFF;
	public static String PLAYERS_BUILD_HEIGHT;
	public static String PLAYERS_WELCOME_NEW;
	public static String PLAYERS_WELCOME_BACK_IN_GAME;
	public static String PLAYERS_WELCOME_BACK_SPECTATING;
	public static String PLAYERS_ELIMINATED;
	public static String PLAYERS_DEATH_MESSAGE;
	public static String PLAYERS_WON_SOLO;
	public static String PLAYERS_WON_TEAM;
	public static String PLAYERS_ALL_HAVE_LEFT;
	public static String PLAYERS_FF_OFF;
	public static String PLAYERS_PVP_OFF;
	public static String PLAYERS_SEND_BUNGEE;
	public static String PLAYERS_SEND_BUNGEE_NOW;
	public static String PLAYERS_SEND_BUNGEE_DISABLED;
	public static String PLAYERS_LEFT_WHILE_STARTING;


	public static String DISPLAY_MESSAGE_PREFIX;
	public static String DISPLAY_TEAM_PREFIX;
	public static String DISPLAY_EPISODE_MARK;
	public static String DISPLAY_SPECTATOR_CHAT;
	public static String DISPLAY_TEAM_CHAT;
	public static String DISPLAY_MOTD_LOADING;
	public static String DISPLAY_LOADING_WORLD_OVERWORLD;
	public static String DISPLAY_LOADING_WORLD_NETHER;
	public static String DISPLAY_LOADING_WORLD_END;
	public static String DISPLAY_MOTD_WAITING;
	public static String DISPLAY_MOTD_STARTING;
	public static String DISPLAY_MOTD_PLAYING;
	public static String DISPLAY_MOTD_ENDED;

	public static String KICK_LOADING;
	public static String KICK_STARTING;
	public static String KICK_PLAYING;
	public static String KICK_ENDED;
	public static String KICK_DEAD;

	public static String COMMAND_CHAT_GLOBAL;
	public static String COMMAND_CHAT_TEAM;
	public static String COMMAND_CHAT_HELP;
	public static String COMMAND_CHAT_ERROR;
	public static String COMMAND_SPECTATING_TELEPORT_ERROR;
	public static String COMMAND_SPECTATING_TELEPORT;
	public static String COMMAND_SPECTATING_HELP;
	public static String COMMAND_RECIPES_ERROR;
	public static String COMMAND_TOP_TELEPORT;
	public static String COMMAND_TOP_ERROR_PLAYING;
	public static String COMMAND_TOP_ERROR_NETHER;
	public static String COMMAND_SPECTATE_ERROR;
	public static String COMMAND_SPECTATE_PLAYING;
	public static String COMMAND_SPECTATE_SPECTATING;
	public static String COMMAND_TEAMCOORDS_MESSAGE;
	public static String COMMAND_TEAMCOORDS_ERROR_GAME;
	public static String COMMAND_TEAMCOORDS_ERROR_PLAYING;
	public static String COMMAND_TEAMCOORDS_ERROR_SOLO;
	public static String COMMAND_TEAMCOORDS_ERROR_NO_TEAMMATES;
	public static String COMMAND_TEAMCOORDS_COOLDOWN;
	public static String COMMAND_TEAMCOORDS_WORLD_OVERWORLD;
	public static String COMMAND_TEAMCOORDS_WORLD_NETHER;
	public static String COMMAND_TEAMCOORDS_WORLD_END;
	public static String COMMAND_ONLY_PLAYERS;
	public static String COMMAND_ONLY_PLAYERS_PERIOD;
	public static String COMMAND_ONLY_PLAYERS_TELEPORT;
	public static String COMMAND_ONLY_PLAYERS_HOST;
	public static String COMMAND_USAGE;
	public static String COMMAND_PLAYING_ONLY;
	public static String COMMAND_CRAFT_NO_PERMISSION;
	public static String COMMAND_CRAFT_NAME_USAGE;
	public static String COMMAND_CRAFT_NAME_CHANGED;
	public static String COMMAND_CRAFT_ITEM_USAGE;
	public static String COMMAND_CRAFT_ITEM_SET;
	public static String COMMAND_CRAFT_CRAFT_SET;
	public static String COMMAND_CRAFT_LIMIT_USAGE;
	public static String COMMAND_CRAFT_LIMIT_SET;
	public static String COMMAND_CRAFT_DEFAULT_NAME_USAGE;
	public static String COMMAND_CRAFT_DEFAULT_NAME_SET;
	public static String COMMAND_CRAFT_CREATE_ERROR;
	public static String COMMAND_CRAFT_HELP_HEADER;
	public static String COMMAND_CRAFT_HELP_NAME;
	public static String COMMAND_CRAFT_HELP_ITEM;
	public static String COMMAND_CRAFT_HELP_CRAFT;
	public static String COMMAND_CRAFT_HELP_LIMIT;
	public static String COMMAND_CRAFT_HELP_DEFAULT_NAME;
	public static String COMMAND_CRAFT_HELP_CREATE;
	public static String COMMAND_DEATHMATCH_USAGE;
	public static String COMMAND_DEATHMATCH_ERROR_GAME;
	public static String COMMAND_DEATHMATCH_STARTING;
	public static String COMMAND_DEATHMATCH_ALREADY_STARTING;
	public static String COMMAND_HEAL_PLAYER_NOT_FOUND;
	public static String COMMAND_ITEMINFO_NO_ITEM;
	public static String COMMAND_ITEMINFO_USAGE;
	public static String COMMAND_ITEMINFO_JSON_TOO_BIG;
	public static String COMMAND_ITEMINFO_UPLOAD_FAILED;
	public static String COMMAND_ITEMINFO_CLICK_TO_COPY;
	public static String COMMAND_REVIVE_USAGE;
	public static String COMMAND_REVIVE_PLAYER_NOT_FOUND;
	public static String COMMAND_REVIVE_PLAYER_NOT_DEAD;
	public static String COMMAND_REVIVE_REVIVED;
	public static String COMMAND_REVIVE_CAN_JOIN;
	public static String COMMAND_SEED_NOT_LOADED;
	public static String COMMAND_START_TOGGLED;
	public static String COMMAND_TEAM_INVITE_USAGE;
	public static String COMMAND_TEAM_INVITE_REPLY_USAGE;
	public static String COMMAND_TEAM_NO_INVITE;
	public static String COMMAND_TEAM_INVALID_SUBCOMMAND;
	public static String COMMAND_TEAMINVENTORY_PLAYER_NOT_FOUND;
	public static String COMMAND_TEAMINVENTORY_PLAYER_NOT_PLAYING;
	public static String COMMAND_TELEPORT_INVALID_COORDINATES;
	public static String COMMAND_TELEPORT_PLAYER_NOT_FOUND;
	public static String COMMAND_UPLOAD_USAGE;
	public static String COMMAND_UPLOAD_INVALID_TYPE;
	public static String COMMAND_UPLOAD_TYPE_ENTRY;
	public static String COMMAND_UPLOAD_UPLOADING;
	public static String COMMAND_UPLOAD_FAILED;
	public static String COMMAND_UPLOAD_URL;
	public static String COMMAND_UHC_VERSION;
	public static String COMMAND_UHC_RELOAD_NO_PERMISSION;
	public static String COMMAND_UHC_RELOADED;
	public static String COMMAND_UHC_REVIVE_NO_PERMISSION;
	public static String COMMAND_UHC_LATESCATTER_NO_PERMISSION;
	public static String COMMAND_UHC_TIMER_NO_PERMISSION;
	public static String COMMAND_UHC_HOST_NO_PERMISSION;
	public static String COMMAND_UHC_DEBUG_NO_PERMISSION;
	public static String COMMAND_UHC_REVIVE_USAGE;
	public static String COMMAND_UHC_PLAYER_NOT_FOUND;
	public static String COMMAND_UHC_PLAYER_NOT_DEAD;
	public static String COMMAND_UHC_REVIVED_BY_ADMIN;
	public static String COMMAND_UHC_LATESCATTER_USAGE;
	public static String COMMAND_UHC_LATESCATTER_OFFLINE;
	public static String COMMAND_UHC_LATESCATTER_ALREADY_PLAYING;
	public static String COMMAND_UHC_LATESCATTER_DEAD;
	public static String COMMAND_UHC_LATESCATTER_TEAM_ERROR;
	public static String COMMAND_UHC_LATESCATTER_TEAM_NOT_FOUND;
	public static String COMMAND_UHC_LATESCATTER_DONE;
	public static String COMMAND_UHC_LATESCATTER_SCATTERED;
	public static String COMMAND_UHC_HOST_LOBBY_ONLY;
	public static String COMMAND_UHC_TIMER_USAGE;
	public static String COMMAND_UHC_TIMER_PAUSED_BROADCAST;
	public static String COMMAND_UHC_TIMER_PAUSED;
	public static String COMMAND_UHC_TIMER_RESUMED_BROADCAST;
	public static String COMMAND_UHC_TIMER_RESUMED;
	public static String COMMAND_UHC_TIMER_SET_USAGE;
	public static String COMMAND_UHC_TIMER_SET_BROADCAST;
	public static String COMMAND_UHC_TIMER_SET;
	public static String COMMAND_UHC_TIMER_ADD_USAGE;
	public static String COMMAND_UHC_TIMER_ADD_BROADCAST;
	public static String COMMAND_UHC_TIMER_ADD;
	public static String COMMAND_UHC_TIMER_INVALID_NUMBER;
	public static String COMMAND_UHC_TIMER_OUT_OF_RANGE;

	// Team Inventories
	public static String TEAM_INVENTORY_MAIN;
	public static String TEAM_INVENTORY_TEAMS_LIST;
	public static String TEAM_INVENTORY_TEAM_VIEW;
	public static String TEAM_INVENTORY_SETTINGS;
	public static String TEAM_INVENTORY_RENAME;
	public static String TEAM_INVENTORY_INVITES;
	public static String TEAM_INVENTORY_REPLY_INVITE;
	public static String TEAM_INVENTORY_INVITE_PLAYER;
	public static String TEAM_INVENTORY_COLOR;
	public static String TEAM_INVENTORY_MEMBERS;
	public static String TEAM_INVENTORY_NOT_READY;
	public static String TEAM_INVENTORY_READY;

	public static String TEAM_COLORS_RED;
	public static String TEAM_COLORS_BLUE;
	public static String TEAM_COLORS_DARK_GREEN;
	public static String TEAM_COLORS_DARK_AQUA;
	public static String TEAM_COLORS_DARK_PURPLE;
	public static String TEAM_COLORS_YELLOW;
	public static String TEAM_COLORS_GOLD;
	public static String TEAM_COLORS_GREEN;
	public static String TEAM_COLORS_AQUA;
	public static String TEAM_COLORS_LIGHT_PURPLE;

	// Team Items
	public static String TEAM_ITEM_LEAVE;
	public static String TEAM_ITEM_SETTINGS;
	public static String TEAM_ITEM_RENAME;
	public static String TEAM_ITEM_INVITE;
	public static String TEAM_ITEM_INVITE_SEARCH;
	public static String TEAM_ITEM_INVITES;
	public static String TEAM_ITEM_INVITE_ACCEPT;
	public static String TEAM_ITEM_INVITE_DENY;
	public static String TEAM_ITEM_READY_TOGGLE;
	public static String TEAM_ITEM_COLOR;
	public static String TEAM_ITEM_READY;
	public static String TEAM_ITEM_NOT_READY;

	// Team Messages
	public static String TEAM_MESSAGE_PLAYER_NAME_EMPTY;
	public static String TEAM_MESSAGE_PLAYER_NOT_ONLINE;
	public static String TEAM_MESSAGE_NOW_READY;
	public static String TEAM_MESSAGE_NOW_NOT_READY;
	public static String TEAM_MESSAGE_NOT_LEADER;
	public static String TEAM_MESSAGE_JOIN_AS_PLAYER;
	public static String TEAM_MESSAGE_PLAYER_JOINS;
	public static String TEAM_MESSAGE_LEAVE_AS_LEADER;
	public static String TEAM_MESSAGE_LEAVE_AS_PLAYER;
	public static String TEAM_MESSAGE_PLAYER_LEAVES;
	public static String TEAM_MESSAGE_LEADER_LEAVES;
	public static String TEAM_MESSAGE_CANT_LEAVE;
	public static String TEAM_MESSAGE_DENY_REQUEST;
	public static String TEAM_MESSAGE_SPECTATORS_CANNOT_JOIN;
	public static String TEAM_MESSAGE_NO_LONGER_EXISTS;
	public static String TEAM_MESSAGE_INVITE_ALREADY_SENT;
	public static String TEAM_MESSAGE_INVITE_SUCCESS;
	public static String TEAM_MESSAGE_INVITE_RECEIVE;
	public static String TEAM_MESSAGE_INVITE_RECEIVE_HOVER;
	public static String TEAM_MESSAGE_ALREADY_IN_TEAM;
	public static String TEAM_MESSAGE_PLAYER_ALREADY_IN_TEAM;
	public static String TEAM_MESSAGE_FULL;
	public static String TEAM_MESSAGE_COLOR_ALREADY_SELECTED;
	public static String TEAM_MESSAGE_COLOR_CHANGED;
	public static String TEAM_MESSAGE_NAME_CHANGED;
	public static String TEAM_MESSAGE_NAME_EMPTY;
	public static String TEAM_MESSAGE_NAME_TOO_LONG;
	public static String TEAM_MESSAGE_NAME_ILLEGAL_CHARACTERS;
	public static String TEAM_MESSAGE_INVITE_REPLY_ERROR;

	public static String ITEMS_TEAM_LIST;
	public static String ITEMS_SWORD;
	public static String ITEMS_BUNGEE;
	public static String ITEMS_REGEN_HEAD;
	public static String ITEMS_REGEN_HEAD_ACTION;
	public static String ITEMS_GOLDEN_HEAD_SKULL_NAME;
	public static String ITEMS_GOLDEN_HEAD_SKULL_HELP;
	public static String ITEMS_GOLDEN_HEAD_APPLE_NAME;
	public static String ITEMS_GOLDEN_HEAD_APPLE_HELP;
	public static String ITEMS_COMPASS_PLAYING;
	public static String ITEMS_COMPASS_PLAYING_ERROR;
	public static String ITEMS_COMPASS_PLAYING_COOLDOWN;
	public static String ITEMS_COMPASS_PLAYING_POINTING;
	public static String ITEMS_KIT_SELECTION;
	public static String ITEMS_KIT_INVENTORY;
	public static String ITEMS_KIT_SELECTED;
	public static String ITEMS_KIT_NO_PERMISSION;
	public static String ITEMS_KIT_SCOREBOARD_NO_KIT;
	public static String ITEMS_CRAFT_NO_PERMISSION;
	public static String ITEMS_CRAFT_CRAFTED;
	public static String ITEMS_CRAFT_LEFT_CLICK;
	public static String ITEMS_CRAFT_LIMIT;
	public static String ITEMS_CRAFT_BOOK;
	public static String ITEMS_CRAFT_BOOK_INVENTORY;
	public static String ITEMS_CRAFT_BOOK_BACK;
	public static String ITEMS_POTION_BANNED;
	public static String ITEMS_REVIVE_SUCCESS;
	public static String ITEMS_REVIVE_ERROR;

	public static String PVP_ENABLED;
	public static String PVP_START_IN;

	public static String EVENT_TIME_REWARD;
	public static String EVENT_KILL_REWARD;
	public static String EVENT_WIN_REWARD;

	// Host menu
	public static String HOST_MENU_TITLE;
	public static String HOST_ITEM_SCENARIOS;
	public static String HOST_ITEM_SCENARIOS_LORE;
	public static String HOST_ITEM_CLOSE;
	public static String HOST_LOCKED;
	public static String HOST_OVERSIZED_TEAMS;
	public static String HOST_CURRENT;
	public static String HOST_ENABLED;
	public static String HOST_DISABLED;
	public static String HOST_CONTROLS_TOGGLE;
	public static String HOST_CONTROLS_ADJUST;
	public static String HOST_CONTROLS_ADJUST_SHIFT;
	public static String UPDATE_AVAILABLE;
	public static String UPDATE_DOWNLOAD;

	public static String SCENARIO_GLOBAL_DESCRIPTION_HEADER;
	public static String SCENARIO_GLOBAL_DESCRIPTION_PREFIX;
	public static String SCENARIO_GLOBAL_INVENTORY;
	public static String SCENARIO_GLOBAL_INVENTORY_EDIT;
	public static String SCENARIO_GLOBAL_INVENTORY_VOTE;
	public static String SCENARIO_GLOBAL_ITEM_EDIT;
	public static String SCENARIO_GLOBAL_ITEM_BACK;
	public static String SCENARIO_GLOBAL_ITEM_NEXT;
	public static String SCENARIO_GLOBAL_ITEM_HOTBAR;
	public static String SCENARIO_GLOBAL_ITEM_COLOR;
	public static String SCENARIO_GLOBAL_ITEM_INFO;
	public static String SCENARIO_GLOBAL_VOTE_MAX;

	public static String SCENARIO_BESTPVE_ADDED;
	public static String SCENARIO_BESTPVE_REMOVED;
	public static String SCENARIO_BESTPVE_BACK;
	public static String SCENARIO_BOWLESS_ERROR;
	public static String SCENARIO_HASTEY_BOYS_GRINDSTONE_ERROR;
	public static String SCENARIO_HORSELESS_ERROR;
	public static String SCENARIO_NOCLEAN_INVULNERABLE;
	public static String SCENARIO_NOCLEAN_VULNERABLE;
	public static String SCENARIO_NOCLEAN_ERROR;
	public static String SCENARIO_NOCLEAN_ACTIONBAR_ACTIVE;
	public static String SCENARIO_NOCLEAN_ACTIONBAR_REMAINING;
	public static String SCENARIO_NOCLEAN_ACTIONBAR_EXPIRED;
	public static String SCENARIO_NOCLEAN_ACTIONBAR_LOST;
	public static String SCENARIO_NOCLEAN_BROKEN_ATTACK;
	public static String SCENARIO_NOCLEAN_BROKEN_PROJECTILE;
	public static String SCENARIO_NOCLEAN_BROKEN_HAZARD;
	public static String SCENARIO_RODLESS_ERROR;
	public static String SCENARIO_SHIELDLESS_ERROR;
	public static String SCENARIO_SWITCHEROO_SWITCH;
	public static String SCENARIO_LOVEATFIRSTSIGHT_JOIN_ERROR;
	public static String SCENARIO_LOVEATFIRSTSIGHT_JOIN_BROADCAST;
	public static String SCENARIO_SKYHIGH_DAMAGE;
	public static String SCENARIO_TEAMINVENTORY_ERROR;
	public static String SCENARIO_TEAMINVENTORY_DISABLED;
	public static String SCENARIO_TEAMINVENTORY_OPEN;
	public static String SCENARIO_TEAMINVENTORY_TITLE;
	public static String SCENARIO_SILENTNIGHT_ERROR;
	public static String SCENARIO_WEAKESTLINK_KILL;
	public static String SCENARIO_NOGOINGBACK_ERROR;
	public static String SCENARIO_MONSTERSINC_ERROR;
	public static String SCENARIO_TIMEBOMB_CHEST;
	public static String SCENARIO_ANONYMOUS_PROTOCOLLIB_ERROR;
	public static String SCENARIO_DRAGONRUSH_END_DISABLED_ERROR;
	public static String SCENARIO_NETHERSTART_NETHER_DISABLED_ERROR;
	public static String SCENARIO_SILENTNIGHT_PROTOCOLLIB_ERROR;
	public static String SCENARIO_CHILDRENLEFTUNATTENDED_POTION;
	public static String SCENARIO_NINESLOTS_BLOCKED;

	public static String SNOWFALL_ON;
	public static String SNOWFALL_OFF;
	public static String SNOWFALL_OUT_OF_SEASON;
	public static String SNOWFALL_DISABLED;
	public static String SNOWFALL_NO_PERMISSION;
	public static String SNOWFALL_ADMIN_NO_PERMISSION;
	public static String SNOWFALL_USAGE;
	public static String SNOWFALL_ADMIN_USAGE;
	public static String SNOWFALL_RELOADED;
	public static String SNOWFALL_PRESET_SET;
	public static String SNOWFALL_PRESET_UNKNOWN;
	public static String SNOWFALL_DENSITY_SET;
	public static String SNOWFALL_DENSITY_INVALID;
	public static String SNOWFALL_FORCE_SET;
	public static String SNOWFALL_STATS_HEADER;
	public static String SNOWFALL_STATS_WINDOW;
	public static String SNOWFALL_STATS_PRESET;
	public static String SNOWFALL_STATS_PLAYERS;
	public static String SNOWFALL_STATS_PLACES;
	public static String SNOWFALL_STATS_RATES;
	public static String SNOWFALL_STATS_COST;
	public static String SNOWFALL_STATS_WIND;
	public static String SNOWFALL_STATS_RENDERER;
	public static String SNOWFALL_STATS_WIND_GUSTING;
	public static String SNOWFALL_STATS_WIND_CALM;
	public static String SNOWFALL_WINDOW_RANGE;
	public static String SNOWFALL_WINDOW_DISABLED;
	public static String SNOWFALL_WINDOW_FORCED;
	public static String SNOWFALL_WINDOW_OPEN;
	public static String SNOWFALL_WINDOW_CLOSED;
	public static String SNOWFALL_STATE_ON;
	public static String SNOWFALL_STATE_OFF;
	public static String SNOWFALL_RELOAD_FAILED;
	public static String SNOWFALL_PLAYER_REQUIRED;
	public static String SNOWFALL_PLAYER_NOT_FOUND;
	public static String SNOWFALL_WELCOME_SENT;
	public static String SNOWFALL_STAR_SENT;

	public Lang(){
		loadLangConfig();
	}

	private void loadLangConfig() {
		File langFile = new File(UhcCore.getPlugin().getDataFolder(),"lang.yml");
		if(!langFile.exists()) {
			try {
				langFile.createNewFile();
			}catch (IOException ex){
				LOGGER.log(Level.WARNING, "Unable to create lang.yml", ex);
				return;
			}
		}

		YamlFile lang;
		boolean pathChanges = false;

		try{
			lang = FileUtils.saveResourceIfNotAvailable(UhcCore.getPlugin(), "lang.yml");
		}catch (IOException | InvalidConfigurationException ex){
			LOGGER.log(Level.WARNING, "Unable to load lang.yml", ex);
			return;
		}

		loadedLang = lang;
		loadedLangFile = langFile;

		// Game
		GAME_ENOUGH_TEAMS_READY = getString(lang, "game.enough-teams-ready", "Ok, enough teams are ready.");
		GAME_STARTING = getString(lang, "game.starting", "Starting the game now!");
		GAME_STARTING_IN = getString(lang, "game.starting-in", "Starting in %time% seconds.");
		GAME_STARTING_CANCELLED = getString(lang, "game.starting-cancelled", "Game starting was cancelled because not enough teams are ready");
		GAME_FINISHED = getString(lang, "game.finished", "The game has finished!");
		GAME_END_STOPPED = getString(lang, "game.end-stopped", "Game ending stopped");
		GAME_SHUTDOWN = getString(lang, "game.shutdown", "Server will shutdown in %time% seconds.");
		GAME_PLEASE_WAIT_TELEPORTING = getString(lang, "game.please-wait-teleporting", "Please wait while all players are being teleported.");
		GAME_STARTING_DEATHMATCH_IN = getString(lang, "game.starting-deathmatch-in", "Starting deathmatch in %time% seconds.");
		GAME_START_DEATHMATCH = getString(lang, "game.start-deathmatch", "Starting the deathmatch! Prepare yourself until PVP is enabled!");
		GAME_BORDER_START_SHRINKING = getString(lang, "game.border-start-shrinking", "The border will now begin to shrink");
		BORDER_WARNING_NEAR = getString(lang, "border-warning.near", "&eThe border is &6%distance% &eblocks away");
		BORDER_WARNING_DANGER = getString(lang, "border-warning.danger", "&c&lDANGER! &cThe border is only %distance% blocks away!");
		DEATHMATCH_ZONE_NEXT = getString(lang, "deathmatch-zone.next", "&6Safe zone #%phase%: &eX %x% Z %z% &6(radius %size%). It starts closing in &e%time% &6seconds!");
		DEATHMATCH_ZONE_CLOSING = getString(lang, "deathmatch-zone.closing", "&cThe safe zone is closing in! Move to &eX %x% Z %z%");
		DEATHMATCH_ZONE_FINAL = getString(lang, "deathmatch-zone.final", "&6The safe zone has reached its final size.");
		GAME_MEETUP_SURFACE_ENABLED = getString(lang, "game.meetup-surface-enabled", "Stay on the surface and inside the border! Anyone hiding underground will be brought back up.");
		GAME_MEETUP_PULLED_TO_SURFACE = getString(lang, "game.meetup-pulled-to-surface", "No hiding during the meetup! You have been moved back to the surface.");
		GAME_FINAL_HEAL = getString(lang, "game.final-heal", "All players have been healed to full health");

		// Players
		PLAYERS_NETHER_OFF = getString(lang, "players.nether-off", "&cThe nether has been deactivated for this game.");
		PLAYERS_BUILD_HEIGHT = getString(lang, "players.build-height", "&cMax build height reached!");
		PLAYERS_WELCOME_NEW = getString(lang, "players.welcome-new", "Welcome to UHC, please select your team");
		PLAYERS_WELCOME_BACK_IN_GAME = getString(lang, "players.welcome-back-in-game", "You logged back in the game");
		PLAYERS_WELCOME_BACK_SPECTATING = getString(lang, "players.welcome-back-spectating", "You are dead and are now spectating.");
		PLAYERS_ELIMINATED = getString(lang, "players.eliminated", "%player% has been eliminated!");
		PLAYERS_DEATH_MESSAGE = getString(lang, "players.death-message", "%original%");
		PLAYERS_WON_SOLO = getString(lang, "players.won-solo", "%player% won the game!");
		PLAYERS_WON_TEAM = getString(lang, "players.won-team", "Team %team% won the game!");
		PLAYERS_ALL_HAVE_LEFT = getString(lang, "players.all-have-left", "All players have left, game will end in");
		PLAYERS_FF_OFF = getString(lang, "players.ff-off", "&7Friendly-Fire is disabled");
		PLAYERS_PVP_OFF = getString(lang, "players.pvp-off", "&7PvP is not enabled yet");
		PLAYERS_SEND_BUNGEE = getString(lang, "players.send-bungee", "&eSending you to the hub in %time%");
		PLAYERS_SEND_BUNGEE_NOW = getString(lang, "players.send-bungee-now", "&eConnecting to Hub ...");
		PLAYERS_SEND_BUNGEE_DISABLED = getString(lang, "players.send-bungee-disabled", "&cThis command is disabled");
		PLAYERS_LEFT_WHILE_STARTING = getString(lang, "players.left-while-starting", "%player% has left while the game was starting and has been killed.");

		// Display
		DISPLAY_MESSAGE_PREFIX = getString(lang, "display.message-prefix", "&a[UhcCore]&r");
		DISPLAY_TEAM_PREFIX = getString(lang, "display.team-prefix", "[Team #%teamNumber%] ");
		DISPLAY_EPISODE_MARK = getString(lang, "display.episode-mark", "End of episode %episode%!");
		DISPLAY_SPECTATOR_CHAT = getString(lang, "display.spectator-chat", "&7[Spec] &r%player%&r: %message%");
		DISPLAY_TEAM_CHAT = getString(lang, "display.team-chat", "&a[Team] &r%player%&r: %message%");
		// Untouched old defaults get the version with progress placeholders, edited lines stay as they are.
		pathChanges |= replaceOldDefault(lang, "display.motd-loading", "Loading ...", DEFAULT_MOTD_LOADING);
		pathChanges |= replaceOldDefault(lang, "kick.loading", "Loading. Please retry in a few minutes.", DEFAULT_KICK_LOADING);
		DISPLAY_MOTD_LOADING = getString(lang, "display.motd-loading", DEFAULT_MOTD_LOADING);
		DISPLAY_LOADING_WORLD_OVERWORLD = getString(lang, "display.loading-world-overworld", "Overworld");
		DISPLAY_LOADING_WORLD_NETHER = getString(lang, "display.loading-world-nether", "Nether");
		DISPLAY_LOADING_WORLD_END = getString(lang, "display.loading-world-end", "End");
		DISPLAY_MOTD_WAITING = getString(lang, "display.motd-waiting", "Waiting ...");
		DISPLAY_MOTD_STARTING = getString(lang, "display.motd-starting", "Starting");
		DISPLAY_MOTD_PLAYING = getString(lang, "display.motd-playing", "Playing");
		DISPLAY_MOTD_ENDED = getString(lang, "display.motd-ended", "Ended");

		// Kick
		KICK_LOADING = getString(lang, "kick.loading", DEFAULT_KICK_LOADING);
		KICK_STARTING = getString(lang, "kick.starting", "Starting ... Too late to join.");
		KICK_PLAYING = getString(lang, "kick.playing", "Playing ... You can't join.");
		KICK_ENDED = getString(lang, "kick.ended", "Ended ... Please retry in a few minutes.");
		KICK_DEAD = getString(lang, "kick.dead", "You are dead!");

		// Command
		COMMAND_CHAT_GLOBAL = getString(lang, "command.chat-global", "&aYou are now talking to everyone");
		COMMAND_CHAT_TEAM = getString(lang, "command.chat-team", "&aYou are now talking to your team");
		COMMAND_CHAT_HELP = getString(lang, "command.chat-help", "&7Type '/chat' or '/c' to toggle global chat");
		COMMAND_CHAT_ERROR = getString(lang, "command.chat-error", "&cYou can only use that command while playing");
		COMMAND_SPECTATING_HELP = getString(lang, "command.spectating-help", "Use '/teleport <player>' to teleport to a playing player");
		COMMAND_SPECTATING_TELEPORT = getString(lang, "command.spectating-teleport", "&aTeleporting to %player%");
		COMMAND_SPECTATING_TELEPORT_ERROR = getString(lang, "command.spectating-teleport-error", "&cYou can't teleport to that player");
		COMMAND_RECIPES_ERROR = getString(lang, "command.recipes-error", "&cThere are no custom recipes for this game.");
		COMMAND_TOP_TELEPORT = getString(lang, "command.top-teleport", "&aYou have been teleported to the highest block.");
		COMMAND_TOP_ERROR_PLAYING = getString(lang, "command.top-error-playing", "&cYou can only use this command while playing.");
		COMMAND_TOP_ERROR_NETHER = getString(lang, "command.top-error-nether", "&cYou can only use this command in the overworld.");
		COMMAND_SPECTATE_ERROR = getString(lang, "command.spectate.error", "&cYou may only toggle to spectating mode while the game has not yet started.");
		COMMAND_SPECTATE_PLAYING = getString(lang, "command.spectate.playing", "&aYou're now playing!");
		COMMAND_SPECTATE_SPECTATING = getString(lang, "command.spectate.spectating", "&aYou're now spectating!");
		COMMAND_TEAMCOORDS_MESSAGE = getString(lang, "command.teamcoords.message", "&a[Team] &r%player% &7is at &fX: %x% Y: %y% Z: %z% &7(%world%)");
		COMMAND_TEAMCOORDS_ERROR_GAME = getString(lang, "command.teamcoords.error-game", "&cYou can only share your coordinates once the game has started.");
		COMMAND_TEAMCOORDS_ERROR_PLAYING = getString(lang, "command.teamcoords.error-playing", "&cYou can only share your coordinates while you are alive.");
		COMMAND_TEAMCOORDS_ERROR_SOLO = getString(lang, "command.teamcoords.error-solo", "&cYou have no teammates to share your coordinates with.");
		COMMAND_TEAMCOORDS_ERROR_NO_TEAMMATES = getString(lang, "command.teamcoords.error-no-teammates", "&cNone of your teammates are alive and online to get your coordinates.");
		COMMAND_TEAMCOORDS_COOLDOWN = getString(lang, "command.teamcoords.cooldown", "&cWait %seconds%s before sharing your coordinates again.");
		COMMAND_TEAMCOORDS_WORLD_OVERWORLD = getString(lang, "command.teamcoords.world-overworld", "Overworld");
		COMMAND_TEAMCOORDS_WORLD_NETHER = getString(lang, "command.teamcoords.world-nether", "Nether");
		COMMAND_TEAMCOORDS_WORLD_END = getString(lang, "command.teamcoords.world-end", "The End");
		COMMAND_ONLY_PLAYERS = getString(lang, "command.only-players", "Only players can use this command!");
		COMMAND_ONLY_PLAYERS_PERIOD = getString(lang, "command.only-players-period", "Only players can use this command.");
		COMMAND_ONLY_PLAYERS_TELEPORT = getString(lang, "command.only-players-teleport", "Only players can teleport!");
		COMMAND_ONLY_PLAYERS_HOST = getString(lang, "command.only-players-host", "&cOnly players can open the host menu.");
		COMMAND_USAGE = getString(lang, "command.usage", "Usage: %usage%");
		COMMAND_PLAYING_ONLY = getString(lang, "command.playing-only", "&cYou can only use this command while playing!");
		COMMAND_CRAFT_NO_PERMISSION = getString(lang, "command.craft.no-permission", "&cYour not allowed to create recipes!");
		COMMAND_CRAFT_NAME_USAGE = getString(lang, "command.craft.name-usage", "&cUsage: /craft name <name>");
		COMMAND_CRAFT_NAME_CHANGED = getString(lang, "command.craft.name-changed", "&aChanged craft name to: %name%");
		COMMAND_CRAFT_ITEM_USAGE = getString(lang, "command.craft.item-usage", "&cUsage: '/craft item <item-number (1-9)>' (While holding the item)");
		COMMAND_CRAFT_ITEM_SET = getString(lang, "command.craft.item-set", "&aSet recipe item %number% to %item%");
		COMMAND_CRAFT_CRAFT_SET = getString(lang, "command.craft.craft-set", "&aSet craft item to %item%");
		COMMAND_CRAFT_LIMIT_USAGE = getString(lang, "command.craft.limit-usage", "&cUsage: '/craft limit <amount>'");
		COMMAND_CRAFT_LIMIT_SET = getString(lang, "command.craft.limit-set", "&aSet craft limit to %limit%");
		COMMAND_CRAFT_DEFAULT_NAME_USAGE = getString(lang, "command.craft.default-name-usage", "&cUsage: '/craft default-name <true | false>'");
		COMMAND_CRAFT_DEFAULT_NAME_SET = getString(lang, "command.craft.default-name-set", "&aSet craft default-name to %value%");
		COMMAND_CRAFT_CREATE_ERROR = getString(lang, "command.craft.create-error", "&cError while creating: %error%");
		COMMAND_CRAFT_HELP_HEADER = getString(lang, "command.craft.help-header", "&2Craft creation commands:");
		COMMAND_CRAFT_HELP_NAME = getString(lang, "command.craft.help-name", "&a - '/craft name <name>' (To change the craft name)");
		COMMAND_CRAFT_HELP_ITEM = getString(lang, "command.craft.help-item", "&a - '/craft item <item-number (1-9)>' (While holding the item you want in your recipe)");
		COMMAND_CRAFT_HELP_CRAFT = getString(lang, "command.craft.help-craft", "&a - '/craft craft' (While holding the item you want as craft)");
		COMMAND_CRAFT_HELP_LIMIT = getString(lang, "command.craft.help-limit", "&a - '/craft limit <amount>' (To set the maximum times someone can craft a item)");
		COMMAND_CRAFT_HELP_DEFAULT_NAME = getString(lang, "command.craft.help-default-name", "&a - '/craft default-name <true | false>' (Set to true to leave the crafted item name as default)");
		COMMAND_CRAFT_HELP_CREATE = getString(lang, "command.craft.help-create", "&a - '/craft create' (Creates the craft)");
		COMMAND_DEATHMATCH_USAGE = getString(lang, "command.deathmatch.usage", "&cUsage: /deathmatch start");
		COMMAND_DEATHMATCH_ERROR_GAME = getString(lang, "command.deathmatch.error-game", "&cYou may only use this command during the game.");
		COMMAND_DEATHMATCH_STARTING = getString(lang, "command.deathmatch.starting", "&aStarting deathmatch!");
		COMMAND_DEATHMATCH_ALREADY_STARTING = getString(lang, "command.deathmatch.already-starting", "&cDeathmatch is already starting!");
		COMMAND_HEAL_PLAYER_NOT_FOUND = getString(lang, "command.heal.player-not-found", "&cPlayer '%player%' not found");
		COMMAND_ITEMINFO_NO_ITEM = getString(lang, "command.iteminfo.no-item", "&cPlease hold a item first!");
		COMMAND_ITEMINFO_USAGE = getString(lang, "command.iteminfo.usage", "&cUsage: /iteminfo [minimum] [maximum]");
		COMMAND_ITEMINFO_JSON_TOO_BIG = getString(lang, "command.iteminfo.json-too-big", "&aItem Json is too big for chat, uploading to paste bin ...");
		COMMAND_ITEMINFO_UPLOAD_FAILED = getString(lang, "command.iteminfo.upload-failed", "&cFailed to upload item json to paste bin, check console for more detail.");
		COMMAND_ITEMINFO_CLICK_TO_COPY = getString(lang, "command.iteminfo.click-to-copy", "&aClick to copy");
		COMMAND_REVIVE_USAGE = getString(lang, "command.revive.usage", "&cCorrect usage: '/revive <player>' or use '/revive <player> clear' to respawn the player without giving their items back.");
		COMMAND_REVIVE_PLAYER_NOT_FOUND = getString(lang, "command.revive.player-not-found", "&cPlayer not found!");
		COMMAND_REVIVE_PLAYER_NOT_DEAD = getString(lang, "command.revive.player-not-dead", "&cPlayer is not dead!");
		COMMAND_REVIVE_REVIVED = getString(lang, "command.revive.revived", "&a%player% has been revived!");
		COMMAND_REVIVE_CAN_JOIN = getString(lang, "command.revive.can-join", "&a%player% can now join the game!");
		COMMAND_SEED_NOT_LOADED = getString(lang, "command.seed.not-loaded", "Please wait for the game to fully load.");
		COMMAND_START_TOGGLED = getString(lang, "command.start.toggled", "&a[UhcCore] Force starting has toggled!");
		COMMAND_TEAM_INVITE_USAGE = getString(lang, "command.team.invite-usage", "Usage: /team invite <player>");
		COMMAND_TEAM_INVITE_REPLY_USAGE = getString(lang, "command.team.invite-reply-usage", "Usage: /team invite-reply <player>");
		COMMAND_TEAM_NO_INVITE = getString(lang, "command.team.no-invite", "&cNo invite from that team!");
		COMMAND_TEAM_INVALID_SUBCOMMAND = getString(lang, "command.team.invalid-subcommand", "Invalid sub command");
		COMMAND_TEAMINVENTORY_PLAYER_NOT_FOUND = getString(lang, "command.teaminventory.player-not-found", "&cThat player cannot be found!");
		COMMAND_TEAMINVENTORY_PLAYER_NOT_PLAYING = getString(lang, "command.teaminventory.player-not-playing", "&cThat player is currently not playing!");
		COMMAND_TELEPORT_INVALID_COORDINATES = getString(lang, "command.teleport.invalid-coordinates", "&cInvalid coordinates!");
		COMMAND_TELEPORT_PLAYER_NOT_FOUND = getString(lang, "command.teleport.player-not-found", "&cThat player can not be found!");
		COMMAND_UPLOAD_USAGE = getString(lang, "command.upload.usage", "&cUsage: /upload <file-type>");
		COMMAND_UPLOAD_INVALID_TYPE = getString(lang, "command.upload.invalid-type", "&cInvalid file type! Choose from this list:");
		COMMAND_UPLOAD_TYPE_ENTRY = getString(lang, "command.upload.type-entry", "&a - %type%");
		COMMAND_UPLOAD_UPLOADING = getString(lang, "command.upload.uploading", "&aUploading %file% ...");
		COMMAND_UPLOAD_FAILED = getString(lang, "command.upload.failed", "&cFailed to upload file, check console for more details!");
		COMMAND_UPLOAD_URL = getString(lang, "command.upload.url", "&2&lURL: &a%url%");
		COMMAND_UHC_VERSION = getString(lang, "command.uhc.version", "&aUhcCore version: %version%");
		COMMAND_UHC_RELOAD_NO_PERMISSION = getString(lang, "command.uhc.reload-no-permission", "&cYou don't have the permission to use this command");
		COMMAND_UHC_RELOADED = getString(lang, "command.uhc.reloaded", "&aconfig.yml, lang.yml and scoreboard.yml have been reloaded");
		COMMAND_UHC_REVIVE_NO_PERMISSION = getString(lang, "command.uhc.revive-no-permission", "&cYou don't have permission to revive players.");
		COMMAND_UHC_LATESCATTER_NO_PERMISSION = getString(lang, "command.uhc.latescatter-no-permission", "&cYou don't have permission to late scatter players.");
		COMMAND_UHC_TIMER_NO_PERMISSION = getString(lang, "command.uhc.timer-no-permission", "&cYou don't have permission to modify the game timer.");
		COMMAND_UHC_HOST_NO_PERMISSION = getString(lang, "command.uhc.host-no-permission", "&cYou don't have permission to change the host settings.");
		COMMAND_UHC_DEBUG_NO_PERMISSION = getString(lang, "command.uhc.debug-no-permission", "&cYou don't have the permission to use UhcCore debug commands");
		COMMAND_UHC_REVIVE_USAGE = getString(lang, "command.uhc.revive-usage", "&cUsage: /uhc revive <player> [clear]");
		COMMAND_UHC_PLAYER_NOT_FOUND = getString(lang, "command.uhc.player-not-found", "&cPlayer %player% not found!");
		COMMAND_UHC_PLAYER_NOT_DEAD = getString(lang, "command.uhc.player-not-dead", "&cPlayer %player% is not dead!");
		COMMAND_UHC_REVIVED_BY_ADMIN = getString(lang, "command.uhc.revived-by-admin", "&aYou have been revived by an administrator!");
		COMMAND_UHC_LATESCATTER_USAGE = getString(lang, "command.uhc.latescatter-usage", "&cUsage: /uhc latescatter <player> [team]");
		COMMAND_UHC_LATESCATTER_OFFLINE = getString(lang, "command.uhc.latescatter-offline", "&cPlayer %player% must be online to be late-scattered!");
		COMMAND_UHC_LATESCATTER_ALREADY_PLAYING = getString(lang, "command.uhc.latescatter-already-playing", "&cPlayer %player% is already playing!");
		COMMAND_UHC_LATESCATTER_DEAD = getString(lang, "command.uhc.latescatter-dead", "&cPlayer %player% is dead, use /uhc revive instead.");
		COMMAND_UHC_LATESCATTER_TEAM_ERROR = getString(lang, "command.uhc.latescatter-team-error", "&cFailed to join team: %error%");
		COMMAND_UHC_LATESCATTER_TEAM_NOT_FOUND = getString(lang, "command.uhc.latescatter-team-not-found", "&cTeam %team% not found!");
		COMMAND_UHC_LATESCATTER_DONE = getString(lang, "command.uhc.latescatter-done", "&a%player% has been late scattered into the game!");
		COMMAND_UHC_LATESCATTER_SCATTERED = getString(lang, "command.uhc.latescatter-scattered", "&aYou have been scattered into the game!");
		COMMAND_UHC_HOST_LOBBY_ONLY = getString(lang, "command.uhc.host-lobby-only", "&cHost settings can only be changed while players wait in the lobby.");
		COMMAND_UHC_TIMER_USAGE = getString(lang, "command.uhc.timer-usage", "&cUsage: /uhc timer <set|add|pause> [seconds]");
		COMMAND_UHC_TIMER_PAUSED_BROADCAST = getString(lang, "command.uhc.timer-paused-broadcast", "&6The game timer has been paused by an administrator.");
		COMMAND_UHC_TIMER_PAUSED = getString(lang, "command.uhc.timer-paused", "&aTimer paused.");
		COMMAND_UHC_TIMER_RESUMED_BROADCAST = getString(lang, "command.uhc.timer-resumed-broadcast", "&6The game timer has been resumed.");
		COMMAND_UHC_TIMER_RESUMED = getString(lang, "command.uhc.timer-resumed", "&aTimer resumed.");
		COMMAND_UHC_TIMER_SET_USAGE = getString(lang, "command.uhc.timer-set-usage", "&cUsage: /uhc timer set <seconds>");
		COMMAND_UHC_TIMER_SET_BROADCAST = getString(lang, "command.uhc.timer-set-broadcast", "&6Game timer set to %time% by an administrator.");
		COMMAND_UHC_TIMER_SET = getString(lang, "command.uhc.timer-set", "&aTimer set to %seconds%s (%time%).");
		COMMAND_UHC_TIMER_ADD_USAGE = getString(lang, "command.uhc.timer-add-usage", "&cUsage: /uhc timer add <seconds>");
		COMMAND_UHC_TIMER_ADD_BROADCAST = getString(lang, "command.uhc.timer-add-broadcast", "&6Game timer adjusted by %seconds%s by an administrator.");
		COMMAND_UHC_TIMER_ADD = getString(lang, "command.uhc.timer-add", "&aTimer adjusted by %seconds%s. Current time: %time%");
		COMMAND_UHC_TIMER_INVALID_NUMBER = getString(lang, "command.uhc.timer-invalid-number", "&cInvalid number of seconds: %input%");
		COMMAND_UHC_TIMER_OUT_OF_RANGE = getString(lang, "command.uhc.timer-out-of-range", "&cSeconds must be between %min% and %max%.");

		// Team Inventories
		TEAM_INVENTORY_MAIN = getString(lang, "team.inventory.main", "&2Team Menu", 32);
		TEAM_INVENTORY_TEAMS_LIST = getString(lang, "team.inventory.teams-list", "&2Teams List", 32);
		TEAM_INVENTORY_TEAM_VIEW = getString(lang, "team.inventory.team-view", "&2Viewing Team", 32);
		TEAM_INVENTORY_SETTINGS = getString(lang, "team.inventory.settings", "&2Team Settings", 32);
		TEAM_INVENTORY_RENAME = getString(lang, "team.inventory.rename", "&2Rename Team", 32);
		TEAM_INVENTORY_INVITES = getString(lang, "team.inventory.invites", "&2Team Invites", 32);
		TEAM_INVENTORY_REPLY_INVITE = getString(lang, "team.inventory.reply-invite", "&2Reply To Invite", 32);
		TEAM_INVENTORY_INVITE_PLAYER = getString(lang, "team.inventory.invite-player", "&2Invite a Player", 32);
		TEAM_INVENTORY_COLOR = getString(lang, "team.inventory.color", "&2Select a team color", 32);
		TEAM_INVENTORY_MEMBERS = getString(lang, "team.inventory.members", "&2Members");
		TEAM_INVENTORY_NOT_READY = getString(lang, "team.inventory.not-ready", "&c--- Not Ready ---");
		TEAM_INVENTORY_READY = getString(lang, "team.inventory.ready", "&a--- Ready ---");

		TEAM_COLORS_RED = getString(lang, "team.colors.red", "Red");
		TEAM_COLORS_BLUE = getString(lang, "team.colors.blue", "Blue");
		TEAM_COLORS_DARK_GREEN = getString(lang, "team.colors.dark-green", "Dark Green");
		TEAM_COLORS_DARK_AQUA = getString(lang, "team.colors.dark-aqua", "Dark Aqua");
		TEAM_COLORS_DARK_PURPLE = getString(lang, "team.colors.dark-purple", "Dark Purple");
		TEAM_COLORS_YELLOW = getString(lang, "team.colors.yellow", "Yellow");
		TEAM_COLORS_GOLD = getString(lang, "team.colors.gold", "Gold");
		TEAM_COLORS_GREEN = getString(lang, "team.colors.green", "Green");
		TEAM_COLORS_AQUA = getString(lang, "team.colors.aqua", "Aqua");
		TEAM_COLORS_LIGHT_PURPLE = getString(lang, "team.colors.light-purple", "Light Purple");

		// Team Items
		TEAM_ITEM_LEAVE = getString(lang, "team.item.leave", "&cLeave your team");
		TEAM_ITEM_SETTINGS = getString(lang, "team.item.settings", "&aChange Team Settings");
		TEAM_ITEM_RENAME = getString(lang, "team.item.rename", "&aRename Team");
		TEAM_ITEM_INVITE = getString(lang, "team.item.invite", "&aInvite a Player");
		TEAM_ITEM_INVITE_SEARCH = getString(lang, "team.item.invite-search", "&aSearch player to invite");
		TEAM_ITEM_INVITES = getString(lang, "team.item.invites", "&aView Invites");
		TEAM_ITEM_INVITE_ACCEPT = getString(lang, "team.item.invite-accept", "&aAccept");
		TEAM_ITEM_INVITE_DENY = getString(lang, "team.item.invite-deny", "&cDeny");
		TEAM_ITEM_READY_TOGGLE = getString(lang, "team.item.ready-toggle", "&7Click to change");
		TEAM_ITEM_COLOR = getString(lang, "team.item.color", "&aSelect Team Color");
		TEAM_ITEM_READY = getString(lang, "team.item.ready", "&aReady");
		TEAM_ITEM_NOT_READY = getString(lang, "team.item.not-ready", "&cNot Ready");

		// Team Messages
		TEAM_MESSAGE_PLAYER_NAME_EMPTY = getString(lang, "team.message.player-name-empty", "&cPlayer name cannot be empty.");
		TEAM_MESSAGE_PLAYER_NOT_ONLINE = getString(lang, "team.message.player-not-online", "&c%player% isn't online.");
		TEAM_MESSAGE_NOW_READY = getString(lang, "team.message.now-ready", "&6Your team is now ready!");
		TEAM_MESSAGE_NOW_NOT_READY = getString(lang, "team.message.now-not-ready", "&6Your team is now NOT ready!");
		TEAM_MESSAGE_NOT_LEADER = getString(lang, "team.message.not-leader", "&cYou are not the leader of that team");
		TEAM_MESSAGE_JOIN_AS_PLAYER = getString(lang, "team.message.join-as-player", "&aYou have joined %leader%'s team");
		TEAM_MESSAGE_PLAYER_JOINS = getString(lang, "team.message.player-joins", "&a%player% has joined the team");
		TEAM_MESSAGE_LEAVE_AS_LEADER = getString(lang, "team.message.leave-as-leader", "&aYou have left your team, %newleader% will be the new leader");
		TEAM_MESSAGE_LEAVE_AS_PLAYER = getString(lang, "team.message.leave-as-player", "&aYou have left the team");
		TEAM_MESSAGE_PLAYER_LEAVES = getString(lang, "team.message.player-leaves", "&a%player% has left the team");
		TEAM_MESSAGE_LEADER_LEAVES = getString(lang, "team.message.leader-leaves", "&aTeam leader %leader% has left the team, %newleader% is the new leader");
		TEAM_MESSAGE_CANT_LEAVE = getString(lang, "team.message.cant-leave", "&cYou can't leave your team, you are alone.");
		TEAM_MESSAGE_DENY_REQUEST = getString(lang, "team.message.deny-request", "&cRequest denied.");
		TEAM_MESSAGE_SPECTATORS_CANNOT_JOIN = getString(lang, "team.message.spectators-cannot-join", "&cSpectators may not join a team");
		TEAM_MESSAGE_NO_LONGER_EXISTS = getString(lang, "team.message.no-longer-exists", "&cThat team no longer exists.");
		TEAM_MESSAGE_INVITE_ALREADY_SENT = getString(lang, "team.message.invite-already-sent", "&cYou have already sent an invite to %player%");
		TEAM_MESSAGE_INVITE_SUCCESS = getString(lang, "team.message.invite-success", "&a%player% was invited to the team");
		TEAM_MESSAGE_INVITE_RECEIVE = getString(lang, "team.message.invite-receive", "&aYou got invited to team %name%, you can respond to the invite in the team menu.");
		TEAM_MESSAGE_INVITE_RECEIVE_HOVER = getString(lang, "team.message.invite-receive-hover", "&aClick to reply");
		TEAM_MESSAGE_ALREADY_IN_TEAM = getString(lang, "team.message.already-in-team", "&c%player% is already in the team.");
		TEAM_MESSAGE_PLAYER_ALREADY_IN_TEAM = getString(lang, "team.message.player-already-in-team", "&c%player% is already in a team");
		TEAM_MESSAGE_FULL = getString(lang, "team.message.full", "&c%player% cannot join %leader%'s team because the team is full (%limit% players)");
		TEAM_MESSAGE_COLOR_ALREADY_SELECTED = getString(lang, "team.message.color-already-selected", "&cYou already selected this color.");
		TEAM_MESSAGE_COLOR_CHANGED = getString(lang, "team.message.color-changed", "&aYour team color was successfully changed.");
		TEAM_MESSAGE_NAME_CHANGED = getString(lang, "team.message.name-changed", "&aYour team name was successfully changed.");
		TEAM_MESSAGE_NAME_EMPTY = getString(lang, "team.message.name-empty", "&cThat team name is empty!");
		TEAM_MESSAGE_NAME_TOO_LONG = getString(lang, "team.message.name-too-long", "&cThat team name is too long!");
		TEAM_MESSAGE_NAME_ILLEGAL_CHARACTERS = getString(lang, "team.message.name-illegal-characters", "&cThat team name contains illegal characters!");
		TEAM_MESSAGE_INVITE_REPLY_ERROR = getString(lang, "team.message.invite-reply-error", "Something went wrong!");

		// Items
		ITEMS_TEAM_LIST = getString(lang, "items.team-list", "&9Right click to view teams");
		ITEMS_SWORD = getString(lang, "items.sword", "&bRight click to choose your team");
		ITEMS_BUNGEE = getString(lang, "items.bungee", "&cRight click to go back to the Hub");
		ITEMS_REGEN_HEAD = getString(lang, "items.regen-head", "&cRight click to regen your team for 5 seconds");
		ITEMS_REGEN_HEAD_ACTION = getString(lang, "items.regen-head-action", "&aYou get a 5 seconds regen effect for eating a player head");
		ITEMS_GOLDEN_HEAD_SKULL_NAME = getString(lang, "items.golden-head.skull-name", "&6%player%'s head");
		ITEMS_GOLDEN_HEAD_SKULL_HELP = getString(lang, "items.golden-head.skull-help", "&eCombine the head with gold to get a golden head.");
		ITEMS_GOLDEN_HEAD_APPLE_NAME = getString(lang, "items.golden-head.apple-name", "&6Golden Head");
		ITEMS_GOLDEN_HEAD_APPLE_HELP = getString(lang, "items.golden-head.apple-help", "&eEat this to heal 4 hearts and get 2 absorption hearts.");
		ITEMS_COMPASS_PLAYING = getString(lang, "items.compass-playing", "&aRight click to point to a teammate");
		ITEMS_COMPASS_PLAYING_ERROR = getString(lang, "items.compass-playing-error", "&cThere is no playing teammate to point to.");
		ITEMS_COMPASS_PLAYING_COOLDOWN = getString(lang, "items.compass-playing-cooldown", "&cYou're clicking the compass too fast, please wait!");
		ITEMS_COMPASS_PLAYING_POINTING = getString(lang, "items.compass-playing-pointing", "&aPointing towards %player%'s last location (%distance% blocks)");
		ITEMS_KIT_SELECTION = getString(lang, "items.kit-selection", "&aRight click to choose a kit");
		ITEMS_KIT_INVENTORY = getString(lang, "items.kit-inventory", "&2Kit selection", 32);
		ITEMS_KIT_SELECTED = getString(lang, "items.kit-selected", "&aYou selected the kit %kit%");
		ITEMS_KIT_NO_PERMISSION = getString(lang, "items.kit-no-permission", "&cYou don't have the permission to use that kit");
		ITEMS_KIT_SCOREBOARD_NO_KIT = getString(lang, "items.kit-scoreboard-no-kit", "No kit");
		ITEMS_CRAFT_NO_PERMISSION = getString(lang, "items.craft-no-permission", "&cYou don't have the permission to craft %craft%");
		ITEMS_CRAFT_CRAFTED = getString(lang, "items.craft-crafted", "&aYou have crafted a %craft%");
		ITEMS_CRAFT_LEFT_CLICK = getString(lang, "items.craft-left-click", "&cYou can only craft one %craft% at a time (left click).");
		ITEMS_CRAFT_LIMIT = getString(lang, "items.craft-limit", "&cYou have used all of your %limit% %craft% crafts.");
		ITEMS_CRAFT_BOOK = getString(lang, "items.craft-book", "&dRight click to see the custom crafts");
		ITEMS_CRAFT_BOOK_INVENTORY = getString(lang, "items.craft-book-inventory", "&2Custom crafts", 32);
		ITEMS_CRAFT_BOOK_BACK = getString(lang, "items.craft-book-back", "&7Back to crafts list");
		ITEMS_POTION_BANNED = getString(lang, "items.potion-banned", "&cSorry, level 2 potions are banned.");
		ITEMS_REVIVE_SUCCESS = getString(lang, "items.revive-success", "&a%player% has been revived!");
		ITEMS_REVIVE_ERROR = getString(lang, "items.revive-error", "&cNo dead team members found!");

		// PVP
		PVP_ENABLED = getString(lang, "pvp.enabled", "PVP enabled!");
		PVP_START_IN = getString(lang, "pvp.start-in", "PVP will start in");

		// Event
		EVENT_TIME_REWARD = getString(lang, "event.time-reward", "&eYou have received %money% in your account for playing %time% , total playing time %totaltime%");
		EVENT_KILL_REWARD = getString(lang, "event.kill-reward", "&eYou have received %money% in your account for killing a player");
		EVENT_WIN_REWARD = getString(lang, "event.win-reward", "&eYou have received %money% in your account for winning the game");

		// Host menu
		HOST_MENU_TITLE = getString(lang, "host.title", "&8UHC Host Settings", 32);
		HOST_ITEM_SCENARIOS = getString(lang, "host.item-scenarios", "&6Scenarios");
		HOST_ITEM_SCENARIOS_LORE = getString(lang, "host.item-scenarios-lore", "&7Open the scenario editor.");
		HOST_ITEM_CLOSE = getString(lang, "host.item-close", "&cClose");
		HOST_LOCKED = getString(lang, "host.locked", "&cThe game is already starting, host settings are locked.");
		HOST_OVERSIZED_TEAMS = getString(lang, "host.oversized-teams", "&eHeads up: %count% team(s) already have more than %size% player(s). They stay as they are until someone leaves.");
		HOST_CURRENT = getString(lang, "host.current", "&7Current: %value%");
		HOST_ENABLED = getString(lang, "host.enabled", "&aEnabled");
		HOST_DISABLED = getString(lang, "host.disabled", "&cDisabled");
		HOST_CONTROLS_TOGGLE = getString(lang, "host.controls-toggle", "&7Click: &ftoggle");
		HOST_CONTROLS_ADJUST = getString(lang, "host.controls-adjust", "&7Left/Right click: &f+/- %small%");
		HOST_CONTROLS_ADJUST_SHIFT = getString(lang, "host.controls-adjust-shift", "&7Shift click: &f+/- %big%");
		UPDATE_AVAILABLE = getString(lang, "update.available", "&6[UhcCore] &eA new update is available: &a%version%&e!");
		UPDATE_DOWNLOAD = getString(lang, "update.download", "&6[UhcCore] &bDownload: %url%");

		// Scenarios
		SCENARIO_GLOBAL_DESCRIPTION_HEADER = getString(lang, "scenarios.global.description-header", "&5%scenario%&7:", 32);
		SCENARIO_GLOBAL_DESCRIPTION_PREFIX = getString(lang, "scenarios.global.description-prefix", "&7- ", 32);
		// Clicking a scenario doesn't print its description anymore, it is in the lore of the item.
		pathChanges |= replaceOldDefault(lang, "scenarios.global.inventory", "&6&lScenarios &7(Click for info)", "&6&lScenarios &7(Hover for info)");
		SCENARIO_GLOBAL_INVENTORY = getString(lang, "scenarios.global.inventory", "&6&lScenarios &7(Hover for info)", 32);
		SCENARIO_GLOBAL_INVENTORY_EDIT = getString(lang, "scenarios.global.inventory-edit", "&6&lScenarios &7(Edit)", 32);
		SCENARIO_GLOBAL_INVENTORY_VOTE = getString(lang, "scenarios.global.inventory-vote", "&6&lVote &7(Toggle votes)", 32);
		SCENARIO_GLOBAL_ITEM_EDIT = getString(lang, "scenarios.global.item-edit", "&6Edit");
		SCENARIO_GLOBAL_ITEM_BACK = getString(lang, "scenarios.global.item-back", "&6Back");
		SCENARIO_GLOBAL_ITEM_NEXT = getString(lang, "scenarios.global.item-next", "&6Next");
		SCENARIO_GLOBAL_ITEM_HOTBAR = getString(lang, "scenarios.global.item-hotbar", "&6Right click to view active scenarios");
		SCENARIO_GLOBAL_ITEM_COLOR = getString(lang, "scenarios.global.item-color", "&5");
		SCENARIO_GLOBAL_ITEM_INFO = getString(lang, "scenarios.global.item-info", "&7(Right click for info)");
		SCENARIO_GLOBAL_VOTE_MAX = getString(lang, "scenarios.global.vote-max", "&cMax votes reached (%max%)");

		// load scenario info
		JsonObject defaultInfo = getDefaultScenarioInfo();
		for (Scenario scenario : Scenario.BUILD_IN_SCENARIOS){
			String defaultName;
			JsonArray defaultDescription;
			JsonElement defaultEntry = defaultInfo.get(scenario.getKey());
			if (defaultEntry != null && defaultEntry.isJsonObject()
					&& defaultEntry.getAsJsonObject().has("name") && defaultEntry.getAsJsonObject().has("description")) {
				defaultName = defaultEntry.getAsJsonObject().get("name").getAsString();
				defaultDescription = defaultEntry.getAsJsonObject().get("description").getAsJsonArray();
			} else {
				// A missing entry here used to be a NullPointerException that took the whole config load with it.
				LOGGER.warning("scenario-descriptions.json has no name and description for " + scenario.getKey() + ", using placeholders");
				defaultName = scenario.getKey().replace('_', ' ');
				defaultDescription = new JsonArray();
				defaultDescription.add(new JsonPrimitive("No description."));
			}

			String path = "scenarios." + scenario.getKey();

			ConfigurationSection section = lang.getConfigurationSection(path);
			if (section == null){
				// Perhaps stored under old path
				String oldPath = "scenarios." + scenario.getKey().replace("_", "");
				section = lang.getConfigurationSection(oldPath);

				// TODO: Remove conversion system on future update!
				if (section != null){
					lang.set(path, section);
					lang.remove(oldPath);
					pathChanges = true;
				}
			}

			Scenario.Info info = new Scenario.Info(
					getString(lang, path + ".name", defaultName),
					getStringList(lang, path + ".description", defaultDescription)
			);

			scenario.setInfo(info);
		}

		SCENARIO_BESTPVE_ADDED = getString(lang, "scenarios.best_pve.added", "&4[Best PvE] &aYou are added to the PvE list.");
		SCENARIO_BESTPVE_REMOVED = getString(lang, "scenarios.best_pve.removed", "&4[Best PvE] &cYou are now removed from the PvE list. Getting a kill will add you back to the list.");
		SCENARIO_BESTPVE_BACK = getString(lang, "scenarios.best_pve.back", "&4[Best PvE] &aYou are added back to the PvE list.");
		SCENARIO_BOWLESS_ERROR = getString(lang, "scenarios.bowless.error", "&4[Bowless] &cYou can't craft bows!");
		SCENARIO_HASTEY_BOYS_GRINDSTONE_ERROR = getString(lang, "scenarios.hastey_boys.grindstone-error", "&4[Hastey Boys] &cYou may not disenchant \"Hastey Boys\" tools.");
		SCENARIO_HORSELESS_ERROR = getString(lang, "scenarios.horseless.error", "&4[Horseless] &cYou can't ride that horse!");
		// The old default had the duration baked in. NoClean lasts 20 seconds by default now, so a lang.yml that
		// still carries the untouched old line would announce the wrong time. Customised lines are left alone.
		String noCleanPath = "scenarios.no_clean.invulnerable";
		if ("&4[NoClean] &aYou are now invulnerable for 30 seconds!".equals(lang.getString(noCleanPath))) {
			lang.set(noCleanPath, "&4[NoClean] &aYou are now invulnerable for %time% seconds!");
			pathChanges = true;
		}
		SCENARIO_NOCLEAN_INVULNERABLE = getString(lang, "scenarios.no_clean.invulnerable", "&4[NoClean] &aYou are now invulnerable for %time% seconds!");
		SCENARIO_NOCLEAN_VULNERABLE = getString(lang, "scenarios.no_clean.vulnerable", "&4[NoClean] &cYou can now take damage again!");
		SCENARIO_NOCLEAN_ERROR = getString(lang, "scenarios.no_clean.error", "&4[NoClean] &cYou can't damage this player!");
		SCENARIO_NOCLEAN_ACTIONBAR_ACTIVE = getString(lang, "scenarios.no_clean.actionbar-active", "&aNoClean protection active (%time%s)");
		SCENARIO_NOCLEAN_ACTIONBAR_REMAINING = getString(lang, "scenarios.no_clean.actionbar-remaining", "&6NoClean: &e%time%s remaining");
		SCENARIO_NOCLEAN_ACTIONBAR_EXPIRED = getString(lang, "scenarios.no_clean.actionbar-expired", "&cNoClean protection expired!");
		SCENARIO_NOCLEAN_ACTIONBAR_LOST = getString(lang, "scenarios.no_clean.actionbar-lost", "&cNoClean protection lost!");
		SCENARIO_NOCLEAN_BROKEN_ATTACK = getString(lang, "scenarios.no_clean.broken-attack", "&cProtection broken because you attacked another player!");
		SCENARIO_NOCLEAN_BROKEN_PROJECTILE = getString(lang, "scenarios.no_clean.broken-projectile", "&cProtection broken because you fired an offensive projectile!");
		SCENARIO_NOCLEAN_BROKEN_HAZARD = getString(lang, "scenarios.no_clean.broken-hazard", "&cProtection broken because you placed a hazard near another player!");
		SCENARIO_RODLESS_ERROR = getString(lang, "scenarios.rodless.error", "&4[Rodless] &cYou can't craft fishing rods!");
		SCENARIO_SHIELDLESS_ERROR = getString(lang, "scenarios.shieldless.error", "&4[Shieldless] &cYou can't craft shields!");
		SCENARIO_SWITCHEROO_SWITCH = getString(lang, "scenarios.switcheroo.switch", "&4[Switcheroo] &6You have switched positions with &3%player%");
		SCENARIO_LOVEATFIRSTSIGHT_JOIN_ERROR = getString(lang, "scenarios.love_at_first_sight.join-error", "&cCan't join teams, Love at first sight is enabled!");
		SCENARIO_LOVEATFIRSTSIGHT_JOIN_BROADCAST = getString(lang, "scenarios.love_at_first_sight.join-broadcast", "&4[Love At First Sight] &a%player% has joined %leader%'s team");
		SCENARIO_SKYHIGH_DAMAGE = getString(lang, "scenarios.sky_high.damage", "&4[Sky High] &cYou're taking damage from being below y=120");
		SCENARIO_TEAMINVENTORY_ERROR = getString(lang, "scenarios.team_inventory.error", "&cYou may only open your team's inventory while playing!");
		SCENARIO_TEAMINVENTORY_DISABLED = getString(lang, "scenarios.team_inventory.disabled", "&cTeam Inventory is currently disabled!");
		SCENARIO_TEAMINVENTORY_OPEN = getString(lang, "scenarios.team_inventory.open", "&aOpening team inventory ...");
		SCENARIO_TEAMINVENTORY_TITLE = getString(lang, "scenarios.team_inventory.title", "&6Team Inventory");
		SCENARIO_SILENTNIGHT_ERROR = getString(lang, "scenarios.silent_night.error", "&4[Silent Night] &cSilent Night is enabled");
		SCENARIO_WEAKESTLINK_KILL = getString(lang, "scenarios.weakest_link.kill", "&4[Weakest Link] &c%player% has been killed!");
		SCENARIO_NOGOINGBACK_ERROR = getString(lang, "scenarios.no_going_back.error", "&4[No Going Back] &cYou are stuck in the nether!");
		SCENARIO_MONSTERSINC_ERROR = getString(lang, "scenarios.monsters_inc.error", "&4[Monsters Inc.] &cStop that!");
		SCENARIO_TIMEBOMB_CHEST = getString(lang, "scenarios.timebomb.chest", "&6&l%player%'s Timebomb");
		SCENARIO_ANONYMOUS_PROTOCOLLIB_ERROR = getString(lang, "scenarios.anonymous.protocollib-error", "&c[UhcCore] For Anonymous ProtocolLib needs to be installed!");
		SCENARIO_DRAGONRUSH_END_DISABLED_ERROR = getString(lang, "scenarios.dragon_rush.end-disabled-error", "&c[UhcCore] For DragonRush the end needs to be enabled first!");
		SCENARIO_NETHERSTART_NETHER_DISABLED_ERROR = getString(lang, "scenarios.nether_start.nether-disabled-error", "&c[UhcCore] For NetherStart the nether needs to be enabled first!");
		SCENARIO_SILENTNIGHT_PROTOCOLLIB_ERROR = getString(lang, "scenarios.silent_night.protocollib-error", "&c[UhcCore] For Silent Night ProtocolLib needs to be installed!");
		SCENARIO_CHILDRENLEFTUNATTENDED_POTION = getString(lang, "scenarios.children_left_unattended.potion-name", "&fPotion of Swiftness");
		SCENARIO_NINESLOTS_BLOCKED = getString(lang, "scenarios.nine_slots.blocked-item", "&c&lBLOCKED");

		// Snowfall
		SNOWFALL_ON = getString(lang, "command.snowfall.on", "&bSnowfall is now &aon&b.");
		SNOWFALL_OFF = getString(lang, "command.snowfall.off", "&bSnowfall is now &coff&b. Type /snowfall to bring it back.");
		SNOWFALL_OUT_OF_SEASON = getString(lang, "command.snowfall.out-of-season", "&7It only snows from %window%, you will see it then.");
		SNOWFALL_DISABLED = getString(lang, "command.snowfall.disabled", "&7Snowfall is switched off on this server.");
		SNOWFALL_NO_PERMISSION = getString(lang, "command.snowfall.no-permission", "&cYou're not allowed to use snowfall.");
		SNOWFALL_ADMIN_NO_PERMISSION = getString(lang, "command.snowfall.admin-no-permission", "&cYou're not allowed to manage snowfall.");
		SNOWFALL_USAGE = getString(lang, "command.snowfall.usage", "&7Usage: /%label% [on|off]");
		SNOWFALL_ADMIN_USAGE = getString(lang, "command.snowfall.admin-usage", "&7Admin: /%label% <reload | preset <calm|default|magical> | density <factor> | force <on|off> | stats | welcome [player] | star [player]>");
		SNOWFALL_RELOADED = getString(lang, "command.snowfall.reloaded", "&aSnowfall reloaded from snowfall.yml.");
		SNOWFALL_PRESET_SET = getString(lang, "command.snowfall.preset-set", "&aSnowfall preset is now &f%preset%&a, until the next reload.");
		SNOWFALL_PRESET_UNKNOWN = getString(lang, "command.snowfall.preset-unknown", "&cUnknown preset, use calm, default or magical.");
		SNOWFALL_DENSITY_SET = getString(lang, "command.snowfall.density-set", "&aSnowfall density factor is now &f%factor%&a, until the next reload.");
		SNOWFALL_DENSITY_INVALID = getString(lang, "command.snowfall.density-invalid", "&cUse a number from 0 to 5, like /%label% density 1.5");
		SNOWFALL_FORCE_SET = getString(lang, "command.snowfall.force-set", "&aSnow outside its dates: &f%state%&a, until the next reload.");
		SNOWFALL_STATS_HEADER = getString(lang, "command.snowfall.stats.header", "&b&lSnowfall");
		SNOWFALL_STATS_WINDOW = getString(lang, "command.snowfall.stats.window", "&7Dates: &f%window%");
		SNOWFALL_STATS_PRESET = getString(lang, "command.snowfall.stats.preset", "&7Preset &f%preset%&7, your factor &f%factor%&7, global multiplier &f%multiplier%&7, player ramp &f%scale%");
		SNOWFALL_STATS_PLAYERS = getString(lang, "command.snowfall.stats.players", "&7Players: &f%served% &7served, &f%eligible% &7with snow on, &f%online% &7online");
		SNOWFALL_STATS_PLACES = getString(lang, "command.snowfall.stats.places", "&7Where they are: &f%lobby% &7lobby, &f%playing% &7game, &f%deathmatch% &7deathmatch, &f%other% &7other worlds, &f%nowhere% &7without snow (nether, end...), &f%covered% &7under a roof");
		SNOWFALL_STATS_RATES = getString(lang, "command.snowfall.stats.rates", "&7Sending &f%packets% &7packets/s and &f%particles% &7particles/s (&f%perPlayer% &7packets/s per player served)");
		SNOWFALL_STATS_COST = getString(lang, "command.snowfall.stats.cost", "&7Cost: &f%ms% ms &7per tick on average, worst tick of the last second &f%peak% ms&7, limit &f%limit% ms");
		SNOWFALL_STATS_WIND = getString(lang, "command.snowfall.stats.wind", "&7Wind: &f%wind%");
		SNOWFALL_STATS_RENDERER = getString(lang, "command.snowfall.stats.renderer", "&7Drawing with: &f%renderer%");
		SNOWFALL_STATS_WIND_GUSTING = getString(lang, "command.snowfall.stats.wind-gusting", "gusting");
		SNOWFALL_STATS_WIND_CALM = getString(lang, "command.snowfall.stats.wind-calm", "calm");
		SNOWFALL_WINDOW_RANGE = getString(lang, "command.snowfall.window.range", "%start% to %end%");
		SNOWFALL_WINDOW_DISABLED = getString(lang, "command.snowfall.window.disabled", "disabled in snowfall.yml");
		SNOWFALL_WINDOW_FORCED = getString(lang, "command.snowfall.window.forced", "forced, it snows whatever the date");
		SNOWFALL_WINDOW_OPEN = getString(lang, "command.snowfall.window.open", "open (%range%)");
		SNOWFALL_WINDOW_CLOSED = getString(lang, "command.snowfall.window.closed", "closed (%range%)");
		SNOWFALL_STATE_ON = getString(lang, "command.snowfall.state-on", "on");
		SNOWFALL_STATE_OFF = getString(lang, "command.snowfall.state-off", "off");
		SNOWFALL_RELOAD_FAILED = getString(lang, "command.snowfall.reload-failed", "&cSnowfall could not start, the console says why.");
		SNOWFALL_PLAYER_REQUIRED = getString(lang, "command.snowfall.player-required", "&cName a player: /%label% %action% <player>");
		SNOWFALL_PLAYER_NOT_FOUND = getString(lang, "command.snowfall.player-not-found", "&c%player% isn't online.");
		SNOWFALL_WELCOME_SENT = getString(lang, "command.snowfall.welcome-sent", "&aWelcome swirl sent to &f%player%&a.");
		SNOWFALL_STAR_SENT = getString(lang, "command.snowfall.star-sent", "&aShooting star sent to &f%player%&a.");

		if (lang.addedDefaultValues() || pathChanges) {
			try {
				lang.save(langFile);
			} catch (IOException ex) {
				LOGGER.log(Level.WARNING, "Unable to save lang.yml", ex);
			}
		}
	}

	// The lang.yml of the last load, scenarios read their own messages from it when they are enabled.
	private static YamlFile loadedLang;
	private static File loadedLangFile;

	/**
	 * Reads the messages of a scenario from lang.yml (scenarios.&lt;key&gt;.messages.&lt;id&gt;), writing the default of
	 * every one the file doesn't have yet so admins can find and translate them.
	 */
	public static Map<String, String> loadScenarioMessages(String scenarioKey, Map<String, String> defaults) {
		final Map<String, String> result = new LinkedHashMap<>();
		boolean added = false;

		for (Map.Entry<String, String> entry : defaults.entrySet()) {
			final String path = "scenarios." + scenarioKey + ".messages." + entry.getKey();
			String text = loadedLang == null ? null : loadedLang.getString(path);
			if (text == null) {
				text = entry.getValue();
				if (loadedLang != null) {
					loadedLang.set(path, text);
					added = true;
				}
			}
			result.put(entry.getKey(), ColorUtils.colorize(text));
		}

		if (added) {
			try {
				loadedLang.save(loadedLangFile);
			} catch (IOException ex) {
				LOGGER.log(Level.WARNING, "Unable to save lang.yml", ex);
			}
		}
		return result;
	}

	private boolean replaceOldDefault(FileConfiguration lang, String path, String oldDefault, String newDefault) {
		if (oldDefault.equals(lang.getString(path))) {
			lang.set(path, newDefault);
			return true;
		}
		return false;
	}

	/**
	 * Fills the pre-generation placeholders of a loading message: %progress% (alias %percent%),
	 * %world%, %chunks% and %total_chunks%. Shows zeros and "-" while nothing is being generated.
	 */
	public static String formatLoadingMessage(String message, @Nullable PreGenerationProgress.WorldProgress progress) {
		String percent = "0";
		String world = "-";
		String chunks = "0";
		String totalChunks = "0";

		if (progress != null) {
			percent = new DecimalFormat("0.#", DecimalFormatSymbols.getInstance(Locale.ROOT)).format(progress.getPercent());
			world = getWorldDisplayName(progress.getEnvironment());
			chunks = String.valueOf(progress.getChunks());
			totalChunks = String.valueOf(progress.getTotalChunks());
		}

		return message
			.replace("%progress%", percent)
			.replace("%percent%", percent)
			.replace("%world%", world)
			.replace("%total_chunks%", totalChunks)
			.replace("%chunks%", chunks);
	}

	private static String getWorldDisplayName(Environment environment) {
		if (environment == Environment.NETHER) {
			return DISPLAY_LOADING_WORLD_NETHER;
		}
		if (environment == Environment.THE_END) {
			return DISPLAY_LOADING_WORLD_END;
		}
		return DISPLAY_LOADING_WORLD_OVERWORLD;
	}

	private String getString(FileConfiguration lang, String path, String def, int maxLenth){
		String string = ColorUtils.colorize(lang.getString(path, def));

		// The cap is the old inventory title limit. A hex color takes 14 characters, so past 1.14 (no limit there)
		// cutting would only slice a color in half.
		if (maxLenth != -1 && !VersionUtils.isAtLeast(14) && string.length() > maxLenth){
			LOGGER.warning("The message " + path + " is too long, max length is " + maxLenth + " characters");
			string = string.substring(0, maxLenth);
		}

		return string;
	}

	private String getString(FileConfiguration lang, String path, String def){
		return getString(lang, path, def, -1);
	}

	private List<String> getStringList(FileConfiguration lang, String path, List<String> def){
		List<String> list = lang.getStringList(path);
		if (list.isEmpty()){
			list = def;
			lang.set(path, def);
		}

		// Translate color codes.
		for (int i = 0; i < list.size(); i++) {
			list.set(i, ColorUtils.colorize(list.get(i)));
		}

		return list;
	}

	private List<String> getStringList(FileConfiguration lang, String path, JsonArray def){
		List<String> defList = new ArrayList<>();
		def.forEach(e -> defList.add(e.getAsString()));
		return getStringList(lang, path, defList);
	}

	private JsonObject getDefaultScenarioInfo(){
		try{
			InputStream in = getClass().getResourceAsStream("/scenario-descriptions.json");
			Validate.notNull(in);
			JsonObject json = new JsonParser().parse(new InputStreamReader(in)).getAsJsonObject();
			in.close();
			return json;
		}catch (IOException | JsonParseException ex){
			LOGGER.log(Level.WARNING, "Unable to load scenario descriptions", ex);
		}

		return new JsonObject();
	}

}
