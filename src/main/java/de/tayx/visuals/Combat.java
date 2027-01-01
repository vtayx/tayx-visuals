package de.tayx.visuals;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.particle.SimpleParticleType;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

/** Nur Optik und Zaehler: reagiert auf deine eigenen Treffer, macht nichts automatisch. */
public class Combat {
	private static final Map<LivingEntity, Long> TARGETS = new HashMap<>();
	public static int combo, kills;
	public static long lastHit, lastKill;

	public static void attack(LivingEntity target) {
		MinecraftClient client = MinecraftClient.getInstance();
		if (client.world == null || target.isDead()) return;
		long now = System.currentTimeMillis();
		combo = now - lastHit < 3000 ? combo + 1 : 1;
		lastHit = now;
		TARGETS.put(target, now);
		HitSounds.hit();
		if (Config.on("impact")) WorldFx.hit(target.getX(), target.getY() + target.getHeight() * 0.6, target.getZ());

		if (!Config.on("hitfx")) return;
		SimpleParticleType[] types = {ParticleTypes.CRIT, ParticleTypes.ENCHANTED_HIT, ParticleTypes.HEART,
			ParticleTypes.ELECTRIC_SPARK, ParticleTypes.SNOWFLAKE, ParticleTypes.NOTE};
		Modules.Group style = Modules.group("hitfx.style");
		int amount = new int[]{4, 10, 24}[Modules.group("hitfx.amount").index()];
		for (int i = 0; i < types.length; i++) {
			if (!style.selected(i)) continue;
			for (int n = 0; n < amount; n++) {
				client.world.addParticleClient(types[i],
					target.getX() + Math.random() - 0.5, target.getY() + Math.random() * target.getHeight(),
					target.getZ() + Math.random() - 0.5,
					(Math.random() - 0.5) * 0.3, Math.random() * 0.2, (Math.random() - 0.5) * 0.3);
			}
		}
	}

	public static int currentCombo() {
		return System.currentTimeMillis() - lastHit < 3000 ? combo : 0;
	}

	public static void tick(MinecraftClient client) {
		if (client.world == null) {
			TARGETS.clear();
			return;
		}
		if (client.isPaused()) return;
		long now = System.currentTimeMillis();
		Iterator<Map.Entry<LivingEntity, Long>> it = TARGETS.entrySet().iterator();
		while (it.hasNext()) {
			Map.Entry<LivingEntity, Long> entry = it.next();
			LivingEntity target = entry.getKey();
			if (target.isDead()) {
				kills++;
				lastKill = now;
				HitSounds.kill();
				if (Config.on("killfx")) WorldFx.kill(target.getX(), target.getY(), target.getZ());
				it.remove();
			} else if (now - entry.getValue() > 6000) {
				it.remove();
			}
		}
	}
}
