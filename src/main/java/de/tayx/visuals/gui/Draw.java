package de.tayx.visuals.gui;

import de.tayx.visuals.Theme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.util.Identifier;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public class Draw {
	public static int accent() {
		return Theme.get().color();
	}

	/** Akzentfarbe mit eigener Transparenz */
	public static int accent(int alpha) {
		return (accent() & 0x00FFFFFF) | (alpha << 24);
	}

	/** Bildschirmpixel pro Menue-Einheit, damit die Ecken in voller Aufloesung entstehen */
	public static float pixelScale = 3;
	private static final Map<Integer, Identifier> CIRCLES = new HashMap<>();
	private static Identifier glow;

	public static void round(DrawContext g, int x, int y, int w, int h, int color) {
		round(g, x, y, w, h, 7, color);
	}

	public static void round(DrawContext g, int x, int y, int w, int h, int radius, int color) {
		int r = Math.min(radius, Math.min(w, h) / 2);
		if (r < 1) {
			g.fill(x, y, x + w, y + h, color);
			return;
		}
		g.fill(x + r, y, x + w - r, y + r, color);
		g.fill(x, y + r, x + w, y + h - r, color);
		g.fill(x + r, y + h - r, x + w - r, y + h, color);
		int n = Math.max(2, Math.min(96, Math.round(r * pixelScale)));
		Identifier id = circle(n);
		corner(g, id, x, y, r, 0, 0, n, color);
		corner(g, id, x + w - r, y, r, n, 0, n, color);
		corner(g, id, x, y + h - r, r, 0, n, n, color);
		corner(g, id, x + w - r, y + h - r, r, n, n, n, color);
	}

	private static void corner(DrawContext g, Identifier id, int x, int y, int r, int u, int v, int n, int color) {
		g.drawTexture(RenderPipelines.GUI_TEXTURED, id, x, y, (float) u, (float) v, r, r, n, n, n * 2, n * 2, color);
	}

	/** weisser Kreis mit weichem Rand, pro Groesse einmal erzeugt */
	private static Identifier circle(int n) {
		Identifier cached = CIRCLES.get(n);
		if (cached != null) return cached;
		NativeImage image = new NativeImage(n * 2, n * 2, true);
		for (int y = 0; y < n * 2; y++) {
			for (int x = 0; x < n * 2; x++) {
				float d = (float) Math.hypot(x + 0.5f - n, y + 0.5f - n);
				int a = (int) (Math.max(0, Math.min(1, n - d + 0.5f)) * 255);
				image.setColorArgb(x, y, a << 24 | 0xFFFFFF);
			}
		}
		Identifier id = register("circle" + n, image);
		CIRCLES.put(n, id);
		return id;
	}

	/** weicher Lichtfleck (fuer den fluessigen Hintergrund) */
	public static void glow(DrawContext g, float cx, float cy, int radius, int color) {
		if (glow == null) {
			NativeImage image = new NativeImage(128, 128, true);
			for (int y = 0; y < 128; y++) {
				for (int x = 0; x < 128; x++) {
					float d = Math.min(1, (float) Math.hypot(x - 63.5f, y - 63.5f) / 63.5f);
					image.setColorArgb(x, y, (int) ((1 - d) * (1 - d) * 255) << 24 | 0xFFFFFF);
				}
			}
			glow = register("glow", image);
		}
		g.drawTexture(RenderPipelines.GUI_TEXTURED, glow, Math.round(cx) - radius, Math.round(cy) - radius, 0f, 0f,
			radius * 2, radius * 2, 128, 128, 128, 128, color);
	}

	private static Identifier register(String name, NativeImage image) {
		Identifier id = Identifier.of("tayxvisuals", "ui/" + name);
		MinecraftClient.getInstance().getTextureManager()
			.registerTexture(id, new NativeImageBackedTexture(() -> "tayx ui", image));
		return id;
	}

	public static void text(DrawContext g, String s, int x, int y, int color) {
		g.drawTextWithShadow(MinecraftClient.getInstance().textRenderer, s, x, y, color);
	}

	public static void scaled(DrawContext g, String s, int x, int y, float scale, int color, boolean bold) {
		g.getMatrices().pushMatrix();
		g.getMatrices().translate((float) x, (float) y);
		g.getMatrices().scale(scale, scale);
		Text t = bold ? Text.literal(s).formatted(Formatting.BOLD) : Text.literal(s);
		g.drawTextWithShadow(MinecraftClient.getInstance().textRenderer, t, 0, 0, color);
		g.getMatrices().popMatrix();
	}

	public static String trim(String s, int width) {
		return MinecraftClient.getInstance().textRenderer.trimToWidth(s, width);
	}

	/** weiches Annaehern, unabhaengig von den FPS */
	public static float approach(float value, float target, float seconds, float speed) {
		return value + (target - value) * (1f - (float) Math.exp(-seconds * speed));
	}

	public static int mix(int a, int b, float t) {
		int out = 0;
		for (int shift = 0; shift < 32; shift += 8) {
			int x = (a >>> shift) & 255, y = (b >>> shift) & 255;
			out |= (int) (x + (y - x) * t) << shift;
		}
		return out;
	}

	public static boolean in(double mx, double my, int x, int y, int w, int h) {
		return mx >= x && mx < x + w && my >= y && my < y + h;
	}
}
