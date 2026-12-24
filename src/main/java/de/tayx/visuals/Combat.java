package de.tayx.visuals;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.particle.SimpleParticleType;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/** Nur Optik und Zaehler: reagiert auf deine eigenen Treffer, macht nichts automatisch. */
public class Combat {
	private static final Map<LivingEntity, Long> TARGETS = new HashMap<>();
	private static final List<double[]> ACTIVE = new ArrayList<>(); // x, y, z, tick
	public static int combo, kills;
	private static long lastHit;

	public static void attack(LivingEntity target) {
		MinecraftClient client = MinecraftClient.getInstance();
		if (client.world == null || target.isDead()) return;
		long now = System.currentTimeMillis();
		combo = now - lastHit < 3000 ? combo + 1 : 1;
		lastHit = now;
		TARGETS.put(target, now);
		HitSounds.hit();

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
			ACTIVE.clear();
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
				HitSounds.kill();
				if (Config.on("killfx")) ACTIVE.add(new double[]{target.getX(), target.getY(), target.getZ(), 0});
				it.remove();
			} else if (now - entry.getValue() > 6000) {
				it.remove();
			}
		}

		SimpleParticleType[] types = {ParticleTypes.FLAME, ParticleTypes.SOUL_FIRE_FLAME, ParticleTypes.END_ROD,
			ParticleTypes.HEART, ParticleTypes.TOTEM_OF_UNDYING, ParticleTypes.ELECTRIC_SPARK, ParticleTypes.CLOUD,
			ParticleTypes.SNOWFLAKE, ParticleTypes.CHERRY_LEAVES, ParticleTypes.FIREWORK};
		Iterator<double[]> effects = ACTIVE.iterator();
		while (effects.hasNext()) {
			double[] e = effects.next();
			int tick = (int) e[3];
			KillEffects.emit(tick, (x, y, z, kind) ->
				client.world.addParticleClient(types[kind], e[0] + x, e[1] + y, e[2] + z, 0, 0, 0));
			e[3]++;
			if (e[3] >= KillEffects.DURATION) effects.remove();
		}
	}
}
