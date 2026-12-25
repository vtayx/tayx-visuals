package de.tayx.visuals.gui;

import de.tayx.visuals.model.Mesh;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;
import org.joml.Matrix3x2f;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Kleiner 3D-Renderer fuer das Menue: dreht Wuerfel und zeichnet jede sichtbare Flaeche
 * als verzerrtes Rechteck, von hinten nach vorne.
 */
public class Preview3D {
	/** texture == null: einfarbig */
	private record Face(float[] p, float depth, int color, Identifier texture, int u, int v, int w, int h, int tw, int th) {}

	private final List<Face> faces = new ArrayList<>();
	private final float cx, cy, scale, pivot;
	private final float cos, sin, cosP = 0.956f, sinP = 0.292f;

	/** (cx, cy) ist der Bildschirmpunkt der Modellhoehe pivot */
	public Preview3D(float cx, float cy, float scale, float pivot, float yaw) {
		this.cx = cx;
		this.cy = cy;
		this.scale = scale;
		this.pivot = pivot;
		this.cos = (float) Math.cos(yaw);
		this.sin = (float) Math.sin(yaw);
	}

	private float[] project(float[] c, int i) {
		float x = c[i * 3], y = c[i * 3 + 1] - pivot, z = c[i * 3 + 2];
		float rx = x * cos - z * sin, rz = x * sin + z * cos;
		return new float[]{cx + rx * scale, cy + (y * cosP - rz * sinP) * scale, rz * cosP + y * sinP};
	}

	/** dreht das Mesh so ins Bild, dass es mittig in maxW x maxH passt */
	public static Preview3D fit(Mesh mesh, int x, int y, float maxW, float maxH, float yaw) {
		Preview3D probe = new Preview3D(0, 0, 1, 0, yaw);
		float left = 1e9f, right = -1e9f, top = 1e9f, bottom = -1e9f;
		for (Mesh.Cube cube : mesh.cubes) {
			for (int i = 0; i < (cube.quad() ? 4 : 8); i++) {
				float[] p = probe.project(cube.corners(), i);
				left = Math.min(left, p[0]);
				right = Math.max(right, p[0]);
				top = Math.min(top, p[1]);
				bottom = Math.max(bottom, p[1]);
			}
		}
		float scale = right <= left ? 1 : Math.min(4f, Math.min(maxW / (right - left), maxH / Math.max(0.1f, bottom - top)));
		Preview3D view = new Preview3D(x - (left + right) / 2 * scale, y - (top + bottom) / 2 * scale, scale, 0, yaw);
		view.add(mesh);
		return view;
	}

	public void add(Mesh mesh) {
		for (Mesh.Cube cube : mesh.cubes) {
			if (cube.quad()) {
				float[] p = new float[8];
				float depth = 0;
				for (int i = 0; i < 4; i++) {
					float[] q = project(cube.corners(), i);
					p[i * 2] = q[0];
					p[i * 2 + 1] = q[1];
					depth += q[2] / 4;
				}
				faces.add(new Face(p, depth, cube.color(), null, 0, 0, 0, 0, 0, 0));
				continue;
			}
			for (int f = 0; f < 6; f++) {
				int color = Mesh.shade(cube.color(), cube.glow() ? Math.max(0.9f, Mesh.LIGHT[f]) : Mesh.LIGHT[f]);
				face(cube.corners(), f, color, null, 0, 0, 16, 16, 16, 16);
			}
		}
	}

	private void face(float[] corners, int f, int color, Identifier texture, int u, int v, int w, int h, int tw, int th) {
		int[] index = Mesh.FACES[f];
		float[] a = project(corners, index[0]), b = project(corners, index[1]), d = project(corners, index[3]);
		float cross = (b[0] - a[0]) * (d[1] - a[1]) - (b[1] - a[1]) * (d[0] - a[0]);
		if (cross <= 0.05f) return; // Rueckseite
		float depth = (b[2] + d[2]) / 2;
		faces.add(new Face(new float[]{a[0], a[1], b[0], b[1], d[0], d[1]}, depth, color, texture, u, v, w, h, tw, th));
	}

	/** Spielerfigur mit eigenem Skin (64x64) */
	public void player(Identifier skin, boolean slim) {
		int arm = slim ? 3 : 4;
		part(skin, -4, -8, -4, 8, 8, 8, 0, 0);
		part(skin, -4, 0, -2, 8, 12, 4, 16, 16);
		part(skin, -4 - arm, 0, -2, arm, 12, 4, 40, 16);
		part(skin, 4, 0, -2, arm, 12, 4, 32, 48);
		part(skin, -4, 12, -2, 4, 12, 4, 0, 16);
		part(skin, 0, 12, -2, 4, 12, 4, 16, 48);
	}

	/** in 4er-Stuecke zerlegt, damit Hinten/Vorne mit den Cosmetics richtig sortiert wird */
	private void part(Identifier skin, float x, float y, float z, int w, int h, int d, int u, int v) {
		for (int i = 0; i < w; i += 4) {
			for (int j = 0; j < h; j += 4) {
				for (int k = 0; k < d; k += 4) {
					int sw = Math.min(4, w - i), sh = Math.min(4, h - j), sd = Math.min(4, d - k);
					Mesh mesh = new Mesh();
					mesh.box(x + i, y + j, z + k, x + i + sw, y + j + sh, z + k + sd, 0xFFFFFFFF);
					float[] c = mesh.cubes.get(0).corners();
					if (k == 0) face(c, 0, 0, skin, u + d + i, v + d + j, sw, sh, 64, 64);
					if (k + sd == d) face(c, 1, 0x40000000, skin, u + d + w + d + w - i - sw, v + d + j, sw, sh, 64, 64);
					if (i == 0) face(c, 2, 0x30000000, skin, u + d - k - sd, v + d + j, sd, sh, 64, 64);
					if (i + sw == w) face(c, 3, 0x30000000, skin, u + d + w + k, v + d + j, sd, sh, 64, 64);
					if (j == 0) face(c, 4, 0, skin, u + d + i, v + d - k - sd, sw, sd, 64, 64);
					if (j + sh == h) face(c, 5, 0x50000000, skin, u + d + w + i, v + k, sw, sd, 64, 64);
				}
			}
		}
	}

	/** Block mit Textur auf allen Seiten */
	public void texturedCube(Identifier texture, float size, int tw, int th) {
		Mesh mesh = new Mesh();
		float h = size / 2;
		mesh.box(-h, pivot - h, -h, h, pivot + h, h, 0xFFFFFFFF);
		int frame = Math.min(tw, th);
		for (int f = 0; f < 6; f++) {
			int shadow = f == 0 || f == 4 ? 0 : 0x50000000;
			face(mesh.cubes.get(0).corners(), f, shadow, texture, 0, 0, frame, frame, tw, th);
		}
	}

	/** flache Item-Textur, dreht sich mit */
	public void plate(Identifier texture, float size, int tw, int th) {
		Mesh mesh = new Mesh();
		float h = size / 2;
		mesh.box(-h, pivot - h, -0.6f, h, pivot + h, 0.6f, 0xFFFFFFFF);
		int frame = Math.min(tw, th);
		face(mesh.cubes.get(0).corners(), 0, 0, texture, 0, 0, frame, frame, tw, th);
		face(mesh.cubes.get(0).corners(), 1, 0, texture, 0, 0, frame, frame, tw, th);
	}

	/** freies Viereck zeilenweise fuellen (in halben Pixeln fuer glattere Kanten) */
	private static void polygon(DrawContext g, float[] p, int color) {
		float min = Float.MAX_VALUE, max = -Float.MAX_VALUE;
		for (int i = 1; i < 8; i += 2) {
			min = Math.min(min, p[i] * 2);
			max = Math.max(max, p[i] * 2);
		}
		g.getMatrices().pushMatrix();
		g.getMatrices().mul(new Matrix3x2f(0.5f, 0, 0, 0.5f, 0, 0));
		for (int y = (int) Math.floor(min); y < Math.ceil(max); y++) {
			float left = Float.MAX_VALUE, right = -Float.MAX_VALUE, mid = y + 0.5f;
			for (int i = 0; i < 4; i++) {
				float x1 = p[i * 2] * 2, y1 = p[i * 2 + 1] * 2, x2 = p[(i + 1) % 4 * 2] * 2, y2 = p[(i + 1) % 4 * 2 + 1] * 2;
				if ((y1 <= mid) == (y2 <= mid)) continue;
				float x = x1 + (mid - y1) / (y2 - y1) * (x2 - x1);
				left = Math.min(left, x);
				right = Math.max(right, x);
			}
			if (left <= right) g.fill(Math.round(left), y, Math.max(Math.round(left) + 1, Math.round(right)), y + 1, color);
		}
		g.getMatrices().popMatrix();
	}

	public void draw(DrawContext g) {
		faces.sort(Comparator.comparingDouble((Face f) -> f.depth).reversed());
		for (Face f : faces) {
			float[] p = f.p();
			if (p.length == 8) {
				polygon(g, p, f.color());
				continue;
			}
			g.getMatrices().pushMatrix();
			g.getMatrices().mul(new Matrix3x2f(
				(p[2] - p[0]) / f.w(), (p[3] - p[1]) / f.w(),
				(p[4] - p[0]) / f.h(), (p[5] - p[1]) / f.h(),
				p[0], p[1]));
			if (f.texture() == null) {
				g.fill(0, 0, f.w(), f.h(), f.color());
			} else {
				g.drawTexture(RenderPipelines.GUI_TEXTURED, f.texture(), 0, 0, (float) f.u(), (float) f.v(),
					f.w(), f.h(), f.w(), f.h(), f.tw(), f.th());
				if (f.color() != 0) g.fill(0, 0, f.w(), f.h(), f.color()); // Schatten
			}
			g.getMatrices().popMatrix();
		}
	}
}
