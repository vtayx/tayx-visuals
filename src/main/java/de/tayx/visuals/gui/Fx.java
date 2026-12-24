package de.tayx.visuals.gui;

import de.tayx.visuals.Modules;
import de.tayx.visuals.Config;
import de.tayx.visuals.model.Mesh;
import net.minecraft.client.gui.DrawContext;

import java.util.ArrayList;
import java.util.List;

/** Menue-Animationen. Alles nur Rechtecke, laeuft auch auf schwachen Grafikkarten. */
public class Fx {
	private static final List<float[]> RIPPLES = new ArrayList<>(); // x, y, start

	private static boolean on(int index) {
		return Config.on("menufx") && Modules.group("menufx.style").selected(index);
	}

	private static float seconds() {
		return (System.currentTimeMillis() % 3_600_000L) / 1000f;
	}

	public static void click(double x, double y) {
		RIPPLES.add(new float[]{(float) x, (float) y, seconds()});
		if (RIPPLES.size() > 6) RIPPLES.remove(0);
	}

	/** hinter dem Menue, in Bildschirmgroesse */
	public static void background(DrawContext g, int w, int h) {
		float t = seconds();
		if (on(1)) { // Wellen
			for (int layer = 0; layer < 3; layer++) {
				int color = Draw.accent(26 + layer * 10);
				for (int x = 0; x < w; x += 4) {
					int y = (int) (h - 24 - layer * 14 + Math.sin(x * 0.025 + t * (1.4 + layer * 0.5) + layer * 2) * 14);
					g.fill(x, y, x + 4, h, color);
				}
			}
		}
		if (on(0)) { // Partikel
			for (int i = 0; i < 45; i++) {
				int x = (int) (((i * 137L) % 997) / 997f * w + Math.sin(t * 1.1 + i) * 12);
				int y = h - (int) ((t * (14 + i % 6 * 7) + i * 71) % (h + 10));
				int s = 1 + i % 3;
				g.fill(x, y, x + s, y + s, Draw.accent(60 + i % 4 * 35));
			}
		}
		if (on(2)) { // Sternschnuppen
			for (int i = 0; i < 5; i++) {
				float p = (t * (0.35f + i * 0.07f) + i * 0.23f) % 1f;
				int x = (int) ((i * 233 % 100) / 100f * w + p * w * 0.5f) % w;
				int y = (int) (p * h * 0.9f) - 20;
				for (int k = 0; k < 16; k++) {
					g.fill(x - k * 3, y - k * 2, x - k * 3 + 3, y - k * 2 + 2, ((200 - k * 12) << 24) | 0xFFFFFF);
				}
			}
		}
		if (on(3)) { // Matrix-Regen
			for (int column = 0; column < w / 14; column++) {
				int head = (int) ((t * (40 + column * 29 % 60) + column * 97) % (h + 90));
				for (int k = 0; k < 9; k++) {
					int y = head - k * 9;
					g.fill(column * 14 + 4, y, column * 14 + 7, y + 6, Draw.accent(150 - k * 16));
				}
			}
		}
		if (on(4)) { // fliegende 3D-Wuerfel
			for (int i = 0; i < 7; i++) {
				float x = (i * 151 % 100) / 100f * w;
				float y = h + 30 - (t * (12 + i * 3) + i * 83) % (h + 60);
				Mesh mesh = new Mesh();
				mesh.rotateY(t * (0.5f + i * 0.13f) + i);
				mesh.rotateX(t * 0.4f + i);
				mesh.cube(0, 0, 0, 10 + i % 3 * 5, Draw.accent());
				Preview3D view = new Preview3D(x, y, 1f, 0, 0);
				view.add(mesh);
				view.draw(g);
			}
		}
	}

	/** laufender Leuchtrand um das Fenster */
	public static void border(DrawContext g, int x, int y, int w, int h) {
		if (!on(5)) return;
		int length = 2 * (w + h);
		float t = seconds();
		for (int runner = 0; runner < 2; runner++) {
			float start = (t * 260 + runner * length / 2f) % length;
			for (int k = 0; k < 60; k++) {
				float d = (start - k * 3 + length) % length;
				int px, py;
				if (d < w) { px = x + (int) d; py = y - 1; }
				else if (d < w + h) { px = x + w - 1; py = y + (int) (d - w); }
				else if (d < 2 * w + h) { px = x + w - (int) (d - w - h); py = y + h - 1; }
				else { px = x - 1; py = y + h - (int) (d - 2 * w - h); }
				g.fill(px, py, px + 3, py + 2, Draw.accent(255 - k * 4));
			}
		}
	}

	/** Klick-Wellen, vor dem Menue */
	public static void ripples(DrawContext g) {
		float now = seconds();
		RIPPLES.removeIf(r -> now - r[2] > 0.5f || now < r[2]);
		if (!on(6)) return;
		for (float[] r : RIPPLES) {
			float p = (now - r[2]) / 0.5f;
			for (int i = 0; i < 28; i++) {
				double a = i * Math.PI / 14;
				int x = (int) (r[0] + Math.cos(a) * p * 26), y = (int) (r[1] + Math.sin(a) * p * 26);
				g.fill(x, y, x + 2, y + 2, Draw.accent((int) ((1 - p) * 255)));
			}
		}
	}

	/** Schrift, deren Buchstaben wellenfoermig huepfen und leuchten */
	public static void wave(DrawContext g, String text, int x, int y, float scale) {
		float t = seconds();
		var font = net.minecraft.client.MinecraftClient.getInstance().textRenderer;
		float offset = 0;
		for (int i = 0; i < text.length(); i++) {
			String letter = String.valueOf(text.charAt(i));
			float glow = 0.5f + 0.5f * (float) Math.sin(t * 3 - i * 0.55f);
			int lift = Math.round((float) Math.sin(t * 4 - i * 0.6f) * 1.4f);
			Draw.scaled(g, letter, x + Math.round(offset), y + lift, scale, Draw.mix(Draw.accent(), 0xFFFFFFFF, glow * 0.75f), true);
			offset += (font.getWidth(letter) + 1) * scale;
		}
	}
}
