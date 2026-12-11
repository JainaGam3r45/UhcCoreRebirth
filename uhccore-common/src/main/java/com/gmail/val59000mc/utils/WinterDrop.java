package com.gmail.val59000mc.utils;

import com.gmail.val59000mc.customitems.ConfigItems;
import com.gmail.val59000mc.exceptions.ParseException;
import org.bukkit.Material;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

// Resolve by name so older servers can load the same scenario classes.
public final class WinterDrop {

	private static final Logger LOGGER = Logger.getLogger(WinterDrop.class.getCanonicalName());

	private static final String[] FREEZING = {"FREEZING"};
	private static final int TICKS_PER_SECOND = 20;

	private static final Material ICE_BALL = Material.matchMaterial("ICE_BALL");
	private static final EntityType ICE_BALL_ENTITY = entityType("ICE_BALL");
	private static final PotionEffectType FREEZING_EFFECT = PotionEffects.find(FREEZING);

	private WinterDrop() {
	}

	public static boolean hasIceBall() {
		return ICE_BALL != null;
	}

	public static boolean hasFreezing() {
		return FREEZING_EFFECT != null;
	}

	@Nullable
	public static PotionEffectType freezingEffect() {
		return FREEZING_EFFECT;
	}

	public static boolean isIceBallItem(@Nullable ItemStack item) {
		return ICE_BALL != null && item != null && item.getType() == ICE_BALL;
	}

	public static boolean isIceBall(Entity entity) {
		return ICE_BALL_ENTITY != null && entity.getType() == ICE_BALL_ENTITY;
	}

	@Nullable
	public static ItemStack iceBalls(int amount) {
		return ICE_BALL == null ? null : new ItemStack(ICE_BALL, amount);
	}

	public static boolean freeze(Player player, double seconds) {
		return FREEZING_EFFECT != null && player.addPotionEffect(
				new PotionEffect(FREEZING_EFFECT, (int) Math.round(seconds * TICKS_PER_SECOND), 0));
	}

	public static void unfreeze(Player player) {
		if (FREEZING_EFFECT != null) {
			player.removePotionEffect(FREEZING_EFFECT);
		}
	}

	@Nullable
	public static ItemStack freezingPotion(String material, boolean longer, int amount) {
		return potion(material, longer, amount);
	}

	@Nullable
	public static ItemStack freezingArrows(int amount) {
		return potion("TIPPED_ARROW", false, amount);
	}

	public static List<ItemStack> lootPool() {
		return present(iceBalls(8), freezingPotion("POTION", false, 1), freezingPotion("SPLASH_POTION", false, 1), freezingArrows(8));
	}

	public static List<ItemStack> sundayGift() {
		return present(iceBalls(8), freezingPotion("SPLASH_POTION", false, 1));
	}

	private static List<ItemStack> present(ItemStack... items) {
		final List<ItemStack> present = new ArrayList<>();
		for (ItemStack item : items) {
			if (item != null) {
				present.add(item);
			}
		}
		return present;
	}

	// Reuse the kit parser so potion metadata goes through the right adapter.
	@Nullable
	private static ItemStack potion(String material, boolean longer, int amount) {
		if (FREEZING_EFFECT == null || Material.matchMaterial(material) == null) {
			return null;
		}

		final Map<String, Object> baseEffect = new LinkedHashMap<>();
		baseEffect.put("type", "FREEZING");
		if (longer) {
			baseEffect.put("extended", true);
		}
		final Map<String, Object> item = new LinkedHashMap<>();
		item.put("material", material);
		item.put("amount", amount);
		item.put("base-effect", baseEffect);

		try {
			return ConfigItems.parse(item);
		} catch (ParseException | RuntimeException ex) {
			LOGGER.warning("Could not build the Freezing item " + material + ": " + ex.getMessage());
			return null;
		}
	}

	@Nullable
	private static EntityType entityType(String name) {
		try {
			return EntityType.valueOf(name);
		} catch (IllegalArgumentException ex) {
			return null;
		}
	}

	@Nullable
	public static String describe() {
		final boolean iceBall = hasIceBall();
		final boolean freezing = hasFreezing();
		if (!iceBall && !freezing) {
			return null;
		}
		return iceBall && freezing ? "ice ball, Freezing effect" : iceBall ? "ice ball" : "Freezing effect";
	}

}
