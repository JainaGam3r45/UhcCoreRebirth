package com.gmail.val59000mc.snowfall;

import com.gmail.val59000mc.utils.ActionBarHud;
import com.gmail.val59000mc.utils.ScenarioFx;
import com.gmail.val59000mc.utils.UniversalSound;
import com.gmail.val59000mc.utils.VersionUtils;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.concurrent.ThreadLocalRandom;

final class WelcomeSwirl extends SnowShow {

	private static final String HUD_CHANNEL = "snowfall_welcome";
	private static final int HUD_PRIORITY = 30;
	private static final int HUD_SECONDS = 4;

	private static final int DURATION = 60;
	private static final int ARMS = 3;
	// The head of an arm moves up to a block a tick, several samples per tick keep its line unbroken
	private static final int SUBSTEPS = 4;
	private static final double HEIGHT = 3.6;
	private static final double RADIUS_BOTTOM = 3.0;
	private static final double RADIUS_TOP = 2.0;
	private static final double TURNS = 3.0;
	private static final double SPIN_SPEED = 0.08;
	private static final double LIFT = 0.03;
	private static final double FINALE_RADIUS = 0.7;
	private static final int FINALE_SPARKS = 10;

	private static final int[] NOTE_TICKS = {0, 6, 12};
	private static final float[] NOTE_PITCHES = {1.19f, 1.5f, 2.0f};
	private static final float NOTE_VOLUME = 0.6f;

	private static final double TWO_PI = Math.PI * 2;

	private final SnowfallSettings settings;
	private final String message;
	private final double startAngle = ThreadLocalRandom.current().nextDouble() * TWO_PI;
	private final Location scratch = new Location(null, 0, 0, 0);

	WelcomeSwirl(Player player, SnowRenderer renderer, SnowfallSettings settings) {
		super(player, renderer);
		this.settings = settings;
		this.message = settings.welcomeMessage.replace("%player%", player.getName());
	}

	@Override
	int duration() {
		return DURATION;
	}

	@Override
	void draw(int age) {
		final Location at = player.getLocation(scratch);
		final double cx = at.getX();
		final double cy = at.getY() + 0.1;
		final double cz = at.getZ();

		if (age == 0) {
			greet();
		}
		playNotes(age);

		final int[] colors = settings.festiveColors;
		for (int step = 1; step <= SUBSTEPS; step++) {
			final double s = (age + (double) step / SUBSTEPS) / DURATION;
			final double angle = startAngle + s * TURNS * TWO_PI;
			final double radius = RADIUS_BOTTOM + (RADIUS_TOP - RADIUS_BOTTOM) * s;
			final double y = cy + HEIGHT * s;

			for (int arm = 0; arm < ARMS; arm++) {
				final double a = angle + arm * TWO_PI / ARMS;
				final double cos = Math.cos(a);
				final double sin = Math.sin(a);
				final double x = cx + cos * radius;
				final double z = cz + sin * radius;
				renderer.flake(player, x, y, z, -sin * SPIN_SPEED, LIFT, cos * SPIN_SPEED);

				if (step == SUBSTEPS) {
					renderer.sparkle(player, x, y, z, 0.0);
					if (arm != age % ARMS) {
						renderer.light(player, x, y, z, colors[(age + arm) % colors.length], 0.8);
					}
				}
			}
		}

		if (age == DURATION - 1) {
			finale(cx, cy + HEIGHT, cz, colors);
		}
	}

	private void greet() {
		if (message.isEmpty()) {
			return;
		}
		// The action bar needs the 1.9 chat API, on 1.8 the bridge says nothing at all
		if (VersionUtils.isAtLeast(9)) {
			ActionBarHud.post(player, HUD_CHANNEL, HUD_PRIORITY, message, HUD_SECONDS);
		} else {
			player.sendMessage(message);
		}
	}

	private void playNotes(int age) {
		if (!settings.welcomeSound) {
			return;
		}
		for (int i = 0; i < NOTE_TICKS.length; i++) {
			if (NOTE_TICKS[i] == age) {
				ScenarioFx.playSound(player, UniversalSound.CHIME, NOTE_VOLUME, NOTE_PITCHES[i]);
			}
		}
	}

	private void finale(double cx, double y, double cz, int[] colors) {
		for (int i = 0; i < FINALE_SPARKS; i++) {
			final double a = TWO_PI * i / FINALE_SPARKS;
			final double x = cx + Math.cos(a) * FINALE_RADIUS;
			final double z = cz + Math.sin(a) * FINALE_RADIUS;
			if (i % 2 == 0) {
				renderer.sparkle(player, x, y, z, 0.02);
			} else {
				renderer.light(player, x, y, z, colors[(i / 2) % colors.length], 0.9);
			}
		}
	}

}
