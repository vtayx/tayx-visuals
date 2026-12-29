package de.tayx.visuals;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.CloudRenderMode;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.option.SimpleOption;
import net.minecraft.particle.ParticlesMode;

import java.util.function.Function;

/** FPS Boost: stellt teure Grafikeinstellungen runter und beim Ausschalten wieder zurueck. */
public class Optimizer {
	private static int wait;
	private static boolean changed;

	public static void tick(MinecraftClient client) {
		if (wait-- > 0) return;
		wait = 20;
		GameOptions o = client.options;
		boolean on = Config.on("fpsboost");
		Modules.Group what = Modules.group("fpsboost.what");
		int distance = Modules.group("fpsboost.distance").index();
		changed = false;

		set("clouds", o.getCloudRenderMode(), on && what.selected(0), CloudRenderMode.OFF, CloudRenderMode::valueOf);
		set("particles", o.getParticles(), on && what.selected(1), ParticlesMode.MINIMAL, ParticlesMode::valueOf);
		set("shadows", o.getEntityShadows(), on && what.selected(2), false, Boolean::valueOf);
		set("entities", o.getEntityDistanceScaling(), on && what.selected(3), 0.5, Double::valueOf);
		set("smooth", o.getAo(), on && what.selected(4), false, Boolean::valueOf);
		set("leaves", o.getCutoutLeaves(), on && what.selected(5), false, Boolean::valueOf);
		set("blend", o.getBiomeBlendRadius(), on && what.selected(6), 0, Integer::valueOf);
		set("weather", o.getWeatherRadius(), on && what.selected(7), 3, Integer::valueOf);
		set("vignette", o.getVignette(), on && what.selected(8), false, Boolean::valueOf);
		set("vsync", o.getEnableVsync(), on && what.selected(9), false, Boolean::valueOf);
		set("maxfps", o.getMaxFps(), on && what.selected(9), 260, Integer::valueOf);
		set("blur", o.getMenuBackgroundBlurriness(), on && what.selected(10), 0, Integer::valueOf);
		set("glass", o.getImprovedTransparency(), on && what.selected(11), false, Boolean::valueOf);
		int chunks = distance == 1 ? 8 : distance == 2 ? 6 : 4;
		set("distance", o.getViewDistance(), on && distance > 0, chunks, Integer::valueOf);
		set("simulation", o.getSimulationDistance(), on && distance > 0, 5, Integer::valueOf);

		if (changed) {
			o.write();
			Config.save();
		}
	}

	private static <T> void set(String key, SimpleOption<T> option, boolean active, T low, Function<String, T> parse) {
		Config config = Config.get();
		if (active) {
			// den alten Wert nur einmal merken
			if (!config.backup.containsKey(key)) {
				T old = option.getValue();
				config.backup.put(key, old instanceof Enum<?> e ? e.name() : String.valueOf(old));
				changed = true;
			}
			if (!option.getValue().equals(low)) {
				option.setValue(low);
				changed = true;
			}
		} else if (config.backup.containsKey(key)) {
			try {
				option.setValue(parse.apply(config.backup.get(key)));
			} catch (IllegalArgumentException ignored) {
				// kaputter Wert in der Datei: Einstellung so lassen
			}
			config.backup.remove(key);
			changed = true;
		}
	}
}
