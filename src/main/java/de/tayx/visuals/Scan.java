package de.tayx.visuals;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.text.Text;

import java.util.HashMap;
import java.util.Map;

/** "#scan": zeigt, woraus eine laggende Border bestehen koennte. */
public class Scan {
	/** true = die Nachricht gehoert der Mod und geht NICHT an den Server */
	public static boolean intercept(String text) {
		if (!text.trim().equalsIgnoreCase("#scan") || !Config.on("border")) return false;
		report(MinecraftClient.getInstance());
		return true;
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
