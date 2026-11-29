package com.gmail.val59000mc.utils;

import org.bukkit.Sound;

public enum UniversalSound {
	CLICK("CLICK", "UI_BUTTON_CLICK", "UI_BUTTON_CLICK"),
	ENDERDRAGON_GROWL("ENDERDRAGON_GROWL", "ENTITY_ENDERDRAGON_GROWL", "ENTITY_ENDER_DRAGON_GROWL"),
	WITHER_SPAWN("WITHER_SPAWN", "ENTITY_WITHER_SPAWN", "ENTITY_WITHER_SPAWN"),
	FIREWORK_LAUNCH("FIREWORK_LAUNCH", "ENTITY_FIREWORK_LAUNCH", "ENTITY_FIREWORK_ROCKET_LAUNCH"),
	BLOCK_GRASS_BREAK("DIG_GRASS", "BLOCK_GRASS_BREAK", "BLOCK_GRASS_BREAK"),
	NOTE_PLING("NOTE_PLING", "BLOCK_NOTE_PLING", "BLOCK_NOTE_BLOCK_PLING"),
	NOTE_BASS("NOTE_BASS", "BLOCK_NOTE_BASS", "BLOCK_NOTE_BLOCK_BASS"),
	LEVEL_UP("LEVEL_UP", "ENTITY_PLAYER_LEVELUP", "ENTITY_PLAYER_LEVELUP"),
	VILLAGER_NO("VILLAGER_NO", "ENTITY_VILLAGER_NO", "ENTITY_VILLAGER_NO"),

	// Used by the Christmas scenarios. A name can list alternatives separated by |, the first one the server has wins.
	// Note blocks only got a bell in 1.12, before that the pling stands in. 1.14 added the village bell.
	BELL("NOTE_PLING", "BLOCK_NOTE_BELL|BLOCK_NOTE_PLING", "BLOCK_BELL_USE|BLOCK_NOTE_BLOCK_BELL"),
	CHIME("NOTE_PLING", "BLOCK_NOTE_CHIME|BLOCK_NOTE_PLING", "BLOCK_NOTE_BLOCK_CHIME"),
	CHALLENGE_COMPLETE("LEVEL_UP", "UI_TOAST_CHALLENGE_COMPLETE|ENTITY_PLAYER_LEVELUP", "UI_TOAST_CHALLENGE_COMPLETE"),
	XP_PICKUP("ORB_PICKUP", "ENTITY_EXPERIENCE_ORB_PICKUP", "ENTITY_EXPERIENCE_ORB_PICKUP"),
	// The pop of a snowball landing. 1.8 only has the dig sound of snow.
	SNOW_POP("DIG_SNOW", "BLOCK_SNOW_BREAK", "BLOCK_SNOW_BREAK"),
	THUNDER("AMBIENCE_THUNDER", "ENTITY_LIGHTNING_THUNDER", "ENTITY_LIGHTNING_BOLT_THUNDER"),
	// 26.x dropped the wolf howl, the plain wolf noise is the closest thing left.
	WOLF_HOWL("WOLF_HOWL", "ENTITY_WOLF_HOWL", "ENTITY_WOLF_HOWL|ENTITY_WOLF_AMBIENT"),
	// Wind gust: the breeze and the wind charge came in 1.21, wings flapping is the old stand in.
	WIND_GUST("ENDERDRAGON_WINGS", "ENTITY_ENDERDRAGON_FLAP", "ENTITY_BREEZE_WIND_BURST|ENTITY_WIND_CHARGE_WIND_BURST|ENTITY_ENDER_DRAGON_FLAP"),
	// 1.8 has no witch in its Sound enum (the raw id mob.witch.idle plays, but only as a string), so it gets the wither.
	WITCH_LAUGH("WITHER_IDLE", "ENTITY_WITCH_AMBIENT", "ENTITY_WITCH_AMBIENT");

	private final String name8, name9, name13;
	private Sound sound;

	UniversalSound(String name8, String name9, String name13){
		this.name8 = name8;
		this.name9 = name9;
		this.name13 = name13;

		sound = null;
	}

	/**
	 * @throws IllegalArgumentException when none of the names exists on this server
	 */
	public Sound getSound(){
		if (sound == null){
			final String names;
			if (!VersionUtils.isAtLeast(9)){
				names = name8;
			}else if (!VersionUtils.isAtLeast(13)){
				names = name9;
			}else {
				names = name13;
			}

			IllegalArgumentException failure = null;
			for (String candidate : names.split("\\|")) {
				try {
					sound = Sound.valueOf(candidate);
					break;
				} catch (IllegalArgumentException e) {
					failure = e;
				}
			}
			if (sound == null) {
				throw failure;
			}
		}

		return sound;
	}

	/**
	 * Finds a sound by any name it has had across versions, so LEVEL_UP and ENTITY_PLAYER_LEVELUP resolve
	 * to the same sound.
	 *
	 * @param name upper case sound name
	 * @return the matching sound, or null if it isn't one of ours
	 */
	public static UniversalSound findByName(String name) {
		for (UniversalSound universal : values()) {
			if (universal.name().equals(name) || universal.hasName(universal.name8, name)
					|| universal.hasName(universal.name9, name) || universal.hasName(universal.name13, name)) {
				return universal;
			}
		}
		return null;
	}

	private boolean hasName(String names, String name) {
		for (String candidate : names.split("\\|")) {
			if (candidate.equals(name)) {
				return true;
			}
		}
		return false;
	}

	public static final String CONFIG_VALUE_NONE = "none";
	public static final String CONFIG_VALUE_DEFAULT = "default";
	public static final String CONFIG_BUKKIT_SOUND_PREFIX = "org.bukkit.Sound#";

}
