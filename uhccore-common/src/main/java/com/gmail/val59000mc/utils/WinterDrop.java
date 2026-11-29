package com.gmail.val59000mc.utils;

import org.bukkit.Material;
import org.bukkit.potion.PotionEffectType;

import javax.annotation.Nullable;

/**
 * What Minecraft 26.4 (Deep Freeze) adds, looked up by name so nothing here is needed to compile and servers
 * without it never notice. The names are the ones the wiki prints, nobody has run this against a 26.4 Paper yet.
 */
public final class WinterDrop {

	private static final String[] FREEZING = {"FREEZING"};

	private WinterDrop() {
	}

	public static boolean hasIceBall() {
		return Material.matchMaterial("ICE_BALL") != null;
	}

	@Nullable
	public static PotionEffectType freezingEffect() {
		return PotionEffects.find(FREEZING);
	}

	/**
	 * @return what this server has, in words for the console, null when it has none of it
	 */
	@Nullable
	public static String describe() {
		final boolean iceBall = hasIceBall();
		final boolean freezing = freezingEffect() != null;
		if (!iceBall && !freezing) {
			return null;
		}
		return iceBall && freezing ? "ice ball, Freezing effect" : iceBall ? "ice ball" : "Freezing effect";
	}

}
