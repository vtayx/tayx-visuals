package de.tayx.visuals;

import net.minecraft.client.MinecraftClient;
import net.minecraft.resource.ResourcePack;
import net.minecraft.util.Identifier;

/** Sky-Dateien aus Resourcepacks ignorieren, damit der normale Himmel bleibt. */
public class PackSky {
	private static final String[] SKY = {"textures/environment/", "optifine/sky/", "mcpatcher/sky/", "fabricskyboxes/", "nuit/"};
	private static int applied = -1;

	/** 0 = aus, 1 = Sky blockieren, 2 = Sky und Shader blockieren */
	private static int mode() {
		if (!Config.on("packsky")) return 0;
		return Modules.group("packsky.shaders").index() == 0 ? 2 : 1;
	}

	public static boolean blocked(Identifier id) {
		int mode = mode();
		if (mode == 0) return false;
		String path = id.getPath();
		if (mode == 2 && path.startsWith("shaders/")) return true;
		for (String prefix : SKY) if (path.startsWith(prefix)) return true;
		return false;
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
