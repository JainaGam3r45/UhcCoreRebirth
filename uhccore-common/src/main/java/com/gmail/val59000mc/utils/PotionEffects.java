package com.gmail.val59000mc.utils;

import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import javax.annotation.Nullable;
import java.util.Locale;

/**
 * Potion effects by name for code that has to run on every version. Mojang renamed most of them in 1.20.5
 * (INCREASE_DAMAGE became STRENGTH, SLOW became SLOWNESS...), so callers hand over every name the effect has had.
 */
public final class PotionEffects {

	public static final String[] SLOWNESS = {"SLOWNESS", "SLOW"};
	public static final String[] BLINDNESS = {"BLINDNESS"};
	public static final String[] REGENERATION = {"REGENERATION"};

	private PotionEffects() {
	}

	/**
	 * @return the first effect type any of the names resolves to on this server, null if none does
	 */
	@Nullable
	public static PotionEffectType find(String... names) {
		for (String name : names) {
			// Older servers know the upper case names, newer ones the lower case keys
			for (String candidate : new String[]{name, name.toUpperCase(Locale.ROOT), name.toLowerCase(Locale.ROOT)}) {
				final PotionEffectType type = PotionEffectType.getByName(candidate);
				if (type != null) {
					return type;
				}
			}
		}
		return null;
	}

	/**
	 * Gives the effect, replacing one of the same type the player already has (a longer one that is still running
	 * would otherwise win, see https://gitlab.com/uhccore/uhccore/-/issues/120).
	 *
	 * @param amplifier 0 is level I
	 * @return false when this server has none of the names
	 */
	public static boolean apply(Player player, String[] names, int durationTicks, int amplifier) {
		final PotionEffectType type = find(names);
		if (type == null) {
			return false;
		}
		forceApply(player, new PotionEffect(type, durationTicks, amplifier));
		return true;
	}

	public static void forceApply(Player player, PotionEffect effect) {
		player.removePotionEffect(effect.getType());
		player.addPotionEffect(effect);
	}

}
