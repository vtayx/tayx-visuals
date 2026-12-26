package de.tayx.visuals;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;

import java.util.HashMap;
import java.util.Map;

/** "#scan": zeigt, woraus eine laggende Border bestehen koennte. */
public class Scan {
	public static void report(MinecraftClient client) {
		if (client.world == null || client.player == null) return;
		Map<String, Integer> counts = new HashMap<>();
		for (Entity entity : client.world.getEntities()) {
			if (entity == client.player || entity.squaredDistanceTo(client.player) > 64 * 64) continue;
			counts.merge(entity.getType().getUntranslatedName(), 1, Integer::sum);
		}
		Chat.local("§7World border width: §f" + Math.round(client.world.getWorldBorder().getSize()));
		Chat.local("§7Entities within 64 blocks:" + (counts.isEmpty() ? " §fnone" : ""));
		counts.entrySet().stream()
			.sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
			.limit(8)
			.forEach(e -> Chat.local("§f" + e.getValue() + "x §7" + e.getKey()));
	}
}
