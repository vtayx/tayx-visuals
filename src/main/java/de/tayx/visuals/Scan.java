package de.tayx.visuals;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.text.Text;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Stream;
import java.util.zip.ZipFile;

/** "#scan": zeigt, woraus eine laggende Border bestehen koennte. */
public class Scan {
	/** true = die Nachricht gehoert der Mod und geht NICHT an den Server */
	public static boolean intercept(String text) {
		if (text.trim().equalsIgnoreCase("#sky") && Config.on("packsky")) {
			sky(MinecraftClient.getInstance());
			return true;
		}
		if (!text.trim().equalsIgnoreCase("#scan") || !Config.on("border")) return false;
		report(MinecraftClient.getInstance());
		return true;
	}

	/** "#sky": zeigt, welche Sky-Dateien in den aktiven Packs stecken */
	private static void sky(MinecraftClient client) {
		Map<String, Integer> found = new TreeMap<>();
		for (String id : client.getResourcePackManager().getEnabledIds()) {
			if (!id.startsWith("file/")) continue;
			Path pack = client.getResourcePackDir().resolve(id.substring(5));
			try {
				if (Files.isDirectory(pack)) {
					try (Stream<Path> walk = Files.walk(pack)) {
						walk.filter(Files::isRegularFile).forEach(p -> note(found, pack.relativize(p).toString().replace('\\', '/')));
					}
				} else {
					try (ZipFile zip = new ZipFile(pack.toFile())) {
						zip.stream().filter(e -> !e.isDirectory()).forEach(e -> note(found, e.getName()));
					}
				}
			} catch (IOException e) {
				local("§cCould not read " + id.substring(5));
			}
		}
		local("§7Sky files in your packs:" + (found.isEmpty() ? " §fnone" : ""));
		found.entrySet().stream().limit(12).forEach(e -> local("§f" + e.getValue() + "x §7" + e.getKey()));
	}

	/** zaehlt Sky- und Shader-Dateien je Ordner */
	private static void note(Map<String, Integer> found, String file) {
		int at = file.indexOf("assets/");
		if (at < 0) return;
		String[] parts = file.substring(at + 7).split("/", 2);
		if (parts.length < 2) return;
		if (!PackSky.isSky(parts[0], parts[1]) && !parts[1].startsWith("shaders/")) return;
		String path = parts[0] + "/" + parts[1];
		found.merge(path.substring(0, path.lastIndexOf('/')), 1, Integer::sum);
	}

	private static void local(String message) {
		MinecraftClient client = MinecraftClient.getInstance();
		if (client.player != null) client.inGameHud.getChatHud().addMessage(Text.literal("§d[Tayx] §r" + message));
	}

	public static void report(MinecraftClient client) {
		if (client.world == null || client.player == null) return;
		Map<String, Integer> counts = new HashMap<>();
		for (Entity entity : client.world.getEntities()) {
			if (entity == client.player || entity.squaredDistanceTo(client.player) > 64 * 64) continue;
			counts.merge(entity.getType().getUntranslatedName(), 1, Integer::sum);
		}
		local("§7World border width: §f" + Math.round(client.world.getWorldBorder().getSize()));
		local("§7Entities within 64 blocks:" + (counts.isEmpty() ? " §fnone" : ""));
		counts.entrySet().stream()
			.sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
			.limit(8)
			.forEach(e -> local("§f" + e.getValue() + "x §7" + e.getKey()));
	}
}
