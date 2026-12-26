package de.tayx.visuals.gui;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.util.Identifier;

import java.util.Arrays;

/**
 * Bild im Speicher mit Tiefenpuffer. Die 3D-Vorschau wird hier hineingerechnet und
 * als eine einzige Textur gezeichnet, statt als tausende Streifen (das hat geruckelt).
 */
public class Canvas {
	/** Bildpunkte pro Menue-Pixel */
	private static final int RES = 2;
	private static int counter;

	public final int x, y, w, h;
	private final int pw, ph;
	private final int[] pixels;
	private final float[] depth;
	private Identifier id;
	private NativeImageBackedTexture texture;

	public Canvas(int x, int y, int w, int h) {
		this.x = x;
		this.y = y;
		this.w = w;
		this.h = h;
		pw = w * RES;
		ph = h * RES;
		pixels = new int[pw * ph];
		depth = new float[pw * ph];
		clear();
	}

	public void clear() {
		Arrays.fill(pixels, 0);
		Arrays.fill(depth, Float.MAX_VALUE);
	}

	/**
	 * Konvexes Viereck fuellen. p = 4 Punkte (x, y) in Menue-Pixeln, z = Tiefe je Punkt (kleiner = naeher).
	 * color == 0 schreibt nur Tiefe (Verdeckung durch die Spielerfigur).
	 */
	public void polygon(float[] p, float[] z, int color) {
		float[] px = new float[4], py = new float[4];
		float top = Float.MAX_VALUE, bottom = -Float.MAX_VALUE;
		for (int i = 0; i < 4; i++) {
			px[i] = (p[i * 2] - x) * RES;
			py[i] = (p[i * 2 + 1] - y) * RES;
			top = Math.min(top, py[i]);
			bottom = Math.max(bottom, py[i]);
		}
		// Tiefenebene z = z0 + a*dx + b*dy aus drei nicht entarteten Ecken
		float a = 0, b = 0;
		for (int i = 1; i < 3; i++) {
			float x1 = px[i] - px[0], y1 = py[i] - py[0], x2 = px[i + 1] - px[0], y2 = py[i + 1] - py[0];
			float det = x1 * y2 - x2 * y1;
			if (Math.abs(det) > 0.01f) {
				a = ((z[i] - z[0]) * y2 - (z[i + 1] - z[0]) * y1) / det;
				b = ((z[i + 1] - z[0]) * x1 - (z[i] - z[0]) * x2) / det;
				break;
			}
		}
		int alpha = color >>> 24;
		int first = Math.max(0, (int) Math.ceil(top - 0.5f)), last = Math.min(ph - 1, (int) Math.floor(bottom - 0.5f));
		for (int row = first; row <= last; row++) {
			float mid = row + 0.5f, left = Float.MAX_VALUE, right = -Float.MAX_VALUE;
			for (int i = 0; i < 4; i++) {
				int n = (i + 1) % 4;
				if ((py[i] <= mid) == (py[n] <= mid)) continue;
				float cross = px[i] + (mid - py[i]) / (py[n] - py[i]) * (px[n] - px[i]);
				left = Math.min(left, cross);
				right = Math.max(right, cross);
			}
			if (left > right) continue;
			int from = Math.max(0, (int) Math.ceil(left - 0.5f)), to = Math.min(pw, (int) Math.ceil(right - 0.5f));
			for (int col = from; col < to; col++) {
				int at = row * pw + col;
				float d = z[0] + a * (col + 0.5f - px[0]) + b * (mid - py[0]);
				if (d >= depth[at]) continue;
				if (color == 0) {
					depth[at] = d;
					pixels[at] = 0;
				} else if (alpha == 255) {
					depth[at] = d;
					pixels[at] = color;
				} else {
					pixels[at] = blend(pixels[at], color);
				}
			}
		}
	}

	private static int blend(int under, int over) {
		float sa = (over >>> 24) / 255f, da = (under >>> 24) / 255f * (1 - sa), a = sa + da;
		if (a <= 0) return 0;
		int out = (int) (a * 255) << 24;
		for (int shift = 0; shift < 24; shift += 8) {
			out |= (int) ((((over >>> shift) & 255) * sa + ((under >>> shift) & 255) * da) / a) << shift;
		}
		return out;
	}

	/** Bild zur Grafikkarte schicken */
	public void upload() {
		if (texture == null) {
			id = Identifier.of("tayxvisuals", "preview/" + counter++);
			NativeImage image = new NativeImage(pw, ph, true);
			texture = new NativeImageBackedTexture(() -> "tayx preview", image);
			MinecraftClient.getInstance().getTextureManager().registerTexture(id, texture);
		}
		NativeImage image = texture.getImage();
		for (int row = 0; row < ph; row++) {
			for (int col = 0; col < pw; col++) image.setColorArgb(col, row, pixels[row * pw + col]);
		}
		texture.upload();
	}

	public void draw(DrawContext g) {
		if (texture == null) return;
		g.drawTexture(RenderPipelines.GUI_TEXTURED, id, x, y, 0f, 0f, w, h, pw, ph, pw, ph);
	}

	public void close() {
		if (texture == null) return;
		MinecraftClient.getInstance().getTextureManager().destroyTexture(id);
		texture = null;
	}
}
