package de.tayx.visuals.gui;

import de.tayx.visuals.Theme;
import net.minecraft.client.MinecraftClient;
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

	public static void round(DrawContext g, int x, int y, int w, int h, int color) {
		g.fill(x + 2, y, x + w - 2, y + 1, color);
		g.fill(x + 1, y + 1, x + w - 1, y + 2, color);
		g.fill(x, y + 2, x + w, y + h - 2, color);
		g.fill(x + 1, y + h - 2, x + w - 1, y + h - 1, color);
		g.fill(x + 2, y + h - 1, x + w - 2, y + h, color);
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
