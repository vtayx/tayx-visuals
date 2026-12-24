package de.tayx.visuals;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.AssetInfo;
import net.minecraft.util.Identifier;

public class Cosmetics {
	public static final String[] CAPE_NAMES = {"Purple", "Gold", "Black", "Red", "White", "Blue"};
	private static final int[] CAPE_COLORS = {0xFF9B4DFF, 0xFFE8B923, 0xFF26262B, 0xFFE0394B, 0xFFF0F0F5, 0xFF3B82F6};
	private static final AssetInfo.TextureAssetInfo[] CAPES = new AssetInfo.TextureAssetInfo[CAPE_COLORS.length];
	private static int age;
	public static final String[] PET_NAMES = {"Cat", "Slime", "Bee"};

	public static String colorName(int i) {
		return CAPE_NAMES[Math.floorMod(i, CAPE_NAMES.length)];
	}

	public static int color(int i) {
		return CAPE_COLORS[Math.floorMod(i, CAPE_COLORS.length)];
	}

	public static AssetInfo.TextureAssetInfo cape() {
		int i = Math.floorMod(Config.get().capeColor, CAPE_COLORS.length);
		if (CAPES[i] == null) {
			NativeImage image = new NativeImage(64, 32, true);
			for (int y = 0; y < 32; y++) {
				float f = 1f - y / 45f;
				int c = CAPE_COLORS[i];
				int shaded = 0xFF000000
					| (int) (((c >> 16) & 255) * f) << 16
					| (int) (((c >> 8) & 255) * f) << 8
					| (int) ((c & 255) * f);
				for (int x = 0; x < 64; x++) image.setColorArgb(x, y, shaded);
			}
			// "TV" auf Vorder- und Rueckseite
			String[] logo = {"###.#.#", ".#..#.#", ".#..#.#", ".#..#.#", ".#...#."};
			for (int face : new int[]{1, 12}) {
				for (int y = 0; y < logo.length; y++) {
					for (int x = 0; x < logo[y].length(); x++) {
						if (logo[y].charAt(x) == '#') image.setColorArgb(face + 1 + x, 6 + y, 0xFFFFFFFF);
					}
				}
			}
			Identifier id = Identifier.of("tayxvisuals", "cape" + i);
			Identifier texture = Identifier.of("tayxvisuals", "textures/cape" + i + ".png");
			MinecraftClient.getInstance().getTextureManager()
				.registerTexture(texture, new NativeImageBackedTexture(() -> "tayx cape", image));
			CAPES[i] = new AssetInfo.TextureAssetInfo(id);
		}
		return CAPES[i];
	}

	public static void tick(MinecraftClient client) {
		ClientPlayerEntity p = client.player;
		if (p == null || client.world == null || client.isPaused()) return;
		Config c = Config.get();
		age++;
		boolean thirdPerson = !client.options.getPerspective().isFirstPerson();
		if (c.hearts && thirdPerson && age % 10 == 0) {
			client.world.addParticleClient(ParticleTypes.HEART, p.getX(), p.getY() + 0.2, p.getZ(), 0, 0, 0);
		}
		if (c.flames && thirdPerson && age % 4 == 0) {
			double a = age * 0.35;
			client.world.addParticleClient(ParticleTypes.FLAME,
				p.getX() + Math.cos(a) * 0.7, p.getY() + 0.1, p.getZ() + Math.sin(a) * 0.7, 0, 0.02, 0);
		}
	}
}
