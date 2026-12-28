package de.tayx.visuals;

import de.tayx.visuals.mixin.OverlayTextureAccessor;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;

/** Faerbt das rote Aufblitzen getroffener Wesen um. */
public class HitColor {
	private static final int VANILLA = 0xB2FF0000;
	/** Alpha = wie viel vom Original sichtbar bleibt, kleiner = staerker */
	private static final int[] ALPHA = {0xD8, 0xB2, 0x70};
	private static int applied = VANILLA;

	public static void tick(MinecraftClient client) {
		int wanted = VANILLA;
		if (Config.on("hitcolor")) {
			wanted = ALPHA[Modules.group("hitcolor.strength").index()] << 24
				| Modules.group("hitcolor.color").argb() & 0xFFFFFF;
		}
		if (wanted == applied || client.gameRenderer == null) return;
		NativeImageBackedTexture texture = ((OverlayTextureAccessor) client.gameRenderer.getOverlayTexture()).tayx$texture();
		NativeImage image = texture.getImage();
		if (image == null) return;
		for (int y = 0; y < 8; y++) {
			for (int x = 0; x < 16; x++) image.setColorArgb(x, y, wanted);
		}
		texture.upload();
		applied = wanted;
	}
}
