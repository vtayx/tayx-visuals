package de.tayx.visuals;

import net.minecraft.client.MinecraftClient;
import net.minecraft.resource.ResourcePack;
import net.minecraft.util.Identifier;

import java.util.regex.Pattern;

/** Sky-Dateien aus Resourcepacks ignorieren, damit der normale Himmel bleibt. */
public class PackSky {
	private static final String[] SKY = {"textures/environment/", "optifine/sky/", "mcpatcher/sky/"};
	/** Ordner oder Datei namens sky, skies oder skybox... */
	private static final Pattern SKY_PART = Pattern.compile("(^|/)(sky|skies|skybox[^/]*)(/|\\.|$)");
	private static int applied = -1;

	/** 0 = aus, 1 = Sky blockieren, 2 = Sky und Shader blockieren */
	private static int mode() {
		if (!Config.on("packsky")) return 0;
		return Modules.group("packsky.shaders").index() == 0 ? 2 : 1;
	}

	public static boolean blocked(Identifier id) {
		int mode = mode();
		if (mode == 0) return false;
		return isSky(id.getNamespace(), id.getPath()) || mode == 2 && id.getPath().startsWith("shaders/");
	}

	/** auch die Ordner der Skybox-Mods, die unter eigenem Namen liegen (assets/nuit/sky/...) */
	public static boolean isSky(String namespace, String path) {
		if (namespace.equals("nuit") || namespace.equals("fabricskyboxes") || namespace.equals("skyboxify")) return true;
		for (String prefix : SKY) if (path.startsWith(prefix)) return true;
		return SKY_PART.matcher(path).find();
	}

	public static ResourcePack.ResultConsumer filter(ResourcePack.ResultConsumer consumer) {
		if (mode() == 0) return consumer;
		return (id, supplier) -> {
			if (!blocked(id)) consumer.accept(id, supplier);
		};
	}

	/** nach dem Umschalten die Packs neu laden */
	public static void tick(MinecraftClient client) {
		int mode = mode();
		if (applied == -1) applied = mode;
		if (mode == applied || client.getOverlay() != null) return;
		applied = mode;
		client.reloadResources();
	}
}
