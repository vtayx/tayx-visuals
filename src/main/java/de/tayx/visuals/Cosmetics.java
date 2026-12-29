package de.tayx.visuals;

import de.tayx.visuals.model.Mesh;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.particle.SimpleParticleType;
import net.minecraft.util.AssetInfo;
import net.minecraft.util.Identifier;

/** Cape und Partikelspuren. */
public class Cosmetics {
	private static final AssetInfo.TextureAssetInfo[] CAPES = new AssetInfo.TextureAssetInfo[Modules.COLORS.length];
	private static int age;
	private static int customCape;

	public static AssetInfo.TextureAssetInfo cape() {
		int i = Modules.group("cape.color").index();
		int custom = Modules.group("cape.color").custom();
		if (i == Modules.CUSTOM && custom != customCape) {
			CAPES[i] = null;
			customCape = custom;
		}
		if (CAPES[i] == null) {
			NativeImage image = new NativeImage(64, 32, true);
			for (int y = 0; y < 32; y++) {
				for (int x = 0; x < 64; x++) {
					int base = i == Modules.RAINBOW ? Modules.hue((x + y) / 40f) : i == Modules.CUSTOM ? custom : Modules.COLORS[i];
					image.setColorArgb(x, y, Mesh.shade(base, 1f - y / 45f));
				}
			}
			// heller Rand und Raute hinter dem Logo auf beiden Seiten
			for (int face : new int[]{1, 12}) {
				for (int y = 0; y < 16; y++) {
					for (int x = 0; x < 10; x++) {
						int base = i == Modules.RAINBOW ? Modules.hue((x + y) / 24f) : i == Modules.CUSTOM ? custom : Modules.COLORS[i];
						float fade = 1.1f - y / 22f;
						boolean border = x == 0 || x == 9 || y == 0 || y == 15;
						float diamond = Math.abs(x - 4.5f) + Math.abs(y - 8) * 0.8f;
						if (border) fade *= 1.6f;
						else if (diamond < 5.5f) fade *= 0.55f;
						image.setColorArgb(face + x, 1 + y, Mesh.shade(base, fade));
					}
				}
			}
			// "TV" auf Vorder- und Rueckseite
			String[] logo = {"###.#.#", ".#..#.#", ".#..#.#", ".#..#.#", ".#...#."};
			int ink = i == 4 ? 0xFF202028 : 0xFFFFFFFF;
			for (int face : new int[]{1, 12}) {
				for (int y = 0; y < logo.length; y++) {
					for (int x = 0; x < logo[y].length(); x++) {
						if (logo[y].charAt(x) == '#') image.setColorArgb(face + 1 + x, 6 + y, ink);
					}
				}
			}
			AssetInfo.TextureAssetInfo asset = new AssetInfo.TextureAssetInfo(Identifier.of("tayxvisuals", "cape" + i));
			MinecraftClient.getInstance().getTextureManager()
				.registerTexture(asset.texturePath(), new NativeImageBackedTexture(() -> "tayx cape", image));
			CAPES[i] = asset;
		}
		return CAPES[i];
	}

	private static boolean wasOnGround = true;

	/** Sprung-, Lande- und Lauf-Partikel */
	private static void movement(MinecraftClient client, ClientPlayerEntity p) {
		boolean ground = p.isOnGround();
		if (!ground && wasOnGround && client.options.jumpKey.isPressed()) {
			burst(client, p, "jumpfx", 10);
			if (Config.on("jumpcircle")) WorldFx.jump(p.getX(), p.getY(), p.getZ());
		}
		if (ground && !wasOnGround) burst(client, p, "landfx", 14);
		boolean walking = client.options.forwardKey.isPressed() || client.options.backKey.isPressed()
			|| client.options.leftKey.isPressed() || client.options.rightKey.isPressed();
		if (ground && walking && age % 5 == 0) burst(client, p, "stepfx", 1);
		wasOnGround = ground;
	}

	private static void burst(MinecraftClient client, ClientPlayerEntity p, String id, int amount) {
		if (!Config.on(id)) return;
		SimpleParticleType[] types = {ParticleTypes.CLOUD, ParticleTypes.FLAME, ParticleTypes.END_ROD,
			ParticleTypes.HEART, ParticleTypes.SOUL};
		Modules.Group style = Modules.group(id + ".style");
		for (int i = 0; i < types.length; i++) {
			if (!style.selected(i)) continue;
			for (int n = 0; n < amount; n++) {
				double a = n * Math.PI * 2 / amount + Math.random() * 0.3;
				double r = amount == 1 ? 0.2 : 0.5;
				client.world.addParticleClient(types[i], p.getX() + Math.cos(a) * r, p.getY() + 0.1,
					p.getZ() + Math.sin(a) * r, Math.cos(a) * 0.04, 0.02, Math.sin(a) * 0.04);
			}
		}
	}

	public static void tick(MinecraftClient client) {
		ClientPlayerEntity p = client.player;
		if (p == null || client.world == null || client.isPaused()) return;
		age++;
		movement(client, p);
		if (!Config.on("trail") || client.options.getPerspective().isFirstPerson() || age % 4 != 0) return;
		SimpleParticleType[] types = {ParticleTypes.HEART, ParticleTypes.FLAME, ParticleTypes.NOTE, ParticleTypes.END_ROD,
			ParticleTypes.SNOWFLAKE, ParticleTypes.CHERRY_LEAVES, ParticleTypes.SOUL};
		Modules.Group style = Modules.group("trail.style");
		for (int i = 0; i < types.length; i++) {
			if (!style.selected(i)) continue;
			client.world.addParticleClient(types[i],
				p.getX() + Math.sin(age * 0.7 + i * 2) * 0.45, p.getY() + 0.25 + (i % 3) * 0.25,
				p.getZ() + Math.cos(age * 0.7 + i * 2) * 0.45, 0, 0.01, 0);
		}
	}
}
