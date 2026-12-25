package de.tayx.visuals.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Sammelt Wuerfel. Einheiten sind Modell-Pixel: y zeigt nach unten, +z nach hinten.
 * Dasselbe Mesh wird in der Welt und in der 3D-Vorschau gezeichnet.
 */
public class Mesh {
	/**
	 * Wuerfel (corners: 8 Ecken * xyz, Index = x(1) + y(2) + z(4)) oder, wenn quad,
	 * eine freie Flaeche (4 Ecken reihum, Farbe schon schattiert).
	 */
	public record Cube(float[] corners, int color, boolean glow, boolean quad) {}

	public final List<Cube> cubes = new ArrayList<>();
	private final List<float[]> stack = new ArrayList<>();
	// 3x4 Matrix, zeilenweise
	private float[] m = {1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1, 0};

	public void push() {
		stack.add(m.clone());
	}

	public void pop() {
		m = stack.remove(stack.size() - 1);
	}

	public void translate(float x, float y, float z) {
		for (int r = 0; r < 3; r++) m[r * 4 + 3] += m[r * 4] * x + m[r * 4 + 1] * y + m[r * 4 + 2] * z;
	}

	public void scale(float x, float y, float z) {
		for (int r = 0; r < 3; r++) {
			m[r * 4] *= x;
			m[r * 4 + 1] *= y;
			m[r * 4 + 2] *= z;
		}
	}

	/** dreht zwei Spalten: (0,1)=Z, (2,0)=Y, (1,2)=X */
	private void rotate(int a, int b, float angle) {
		float cos = (float) Math.cos(angle), sin = (float) Math.sin(angle);
		for (int r = 0; r < 3; r++) {
			float va = m[r * 4 + a], vb = m[r * 4 + b];
			m[r * 4 + a] = va * cos + vb * sin;
			m[r * 4 + b] = vb * cos - va * sin;
		}
	}

	public void rotateX(float angle) {
		rotate(1, 2, angle);
	}

	public void rotateY(float angle) {
		rotate(2, 0, angle);
	}

	public void rotateZ(float angle) {
		rotate(0, 1, angle);
	}

	public void box(float x1, float y1, float z1, float x2, float y2, float z2, int color) {
		add(x1, y1, z1, x2, y2, z2, color, false);
	}

	/** leuchtet auch im Dunkeln */
	public void glow(float x1, float y1, float z1, float x2, float y2, float z2, int color) {
		add(x1, y1, z1, x2, y2, z2, color, true);
	}

	/** Wuerfel um einen Mittelpunkt */
	public void cube(float x, float y, float z, float size, int color) {
		float h = size / 2;
		glow(x - h, y - h, z - h, x + h, y + h, z + h, color);
	}

	private void add(float x1, float y1, float z1, float x2, float y2, float z2, int color, boolean glow) {
		float ax = Math.min(x1, x2), bx = Math.max(x1, x2);
		float ay = Math.min(y1, y2), by = Math.max(y1, y2);
		float az = Math.min(z1, z2), bz = Math.max(z1, z2);
		float[] c = new float[24];
		for (int i = 0; i < 8; i++) {
			float x = (i & 1) == 0 ? ax : bx, y = (i & 2) == 0 ? ay : by, z = (i & 4) == 0 ? az : bz;
			for (int r = 0; r < 3; r++) c[i * 3 + r] = m[r * 4] * x + m[r * 4 + 1] * y + m[r * 4 + 2] * z + m[r * 4 + 3];
		}
		cubes.add(new Cube(c, color, glow, false));
	}

	/** freie Flaeche aus 4 Punkten {x,y,z}; fuer ein Dreieck den letzten Punkt wiederholen */
	public void quad(float[] a, float[] b, float[] c, float[] d, int color, boolean glow) {
		float[][] in = {a, b, c, d};
		float[] out = new float[12];
		for (int i = 0; i < 4; i++) {
			for (int r = 0; r < 3; r++) out[i * 3 + r] = m[r * 4] * in[i][0] + m[r * 4 + 1] * in[i][1] + m[r * 4 + 2] * in[i][2] + m[r * 4 + 3];
		}
		// Licht aus der Flaechennormale (Diagonalen, damit auch Dreiecke gehen)
		float ux = out[6] - out[0], uy = out[7] - out[1], uz = out[8] - out[2];
		float vx = out[9] - out[3], vy = out[10] - out[4], vz = out[11] - out[5];
		float nx = uy * vz - uz * vy, ny = uz * vx - ux * vz, nz = ux * vy - uy * vx;
		float len = (float) Math.sqrt(nx * nx + ny * ny + nz * nz);
		if (len < 1e-5f) return;
		float light = Math.abs(nx * 0.36f - ny * 0.72f - nz * 0.6f) / len;
		cubes.add(new Cube(out, shade(color, glow ? 0.92f + 0.14f * light : 0.62f + 0.52f * light), glow, true));
	}

	public static int shade(int argb, float f) {
		int r = Math.min(255, (int) (((argb >> 16) & 255) * f));
		int g = Math.min(255, (int) (((argb >> 8) & 255) * f));
		int b = Math.min(255, (int) ((argb & 255) * f));
		return (argb & 0xFF000000) | r << 16 | g << 8 | b;
	}

	/** Ecken der 6 Flaechen: oben-links, oben-rechts, unten-rechts, unten-links (von aussen gesehen) */
	public static final int[][] FACES = {
		{0, 1, 3, 2}, // vorne (-z)
		{5, 4, 6, 7}, // hinten (+z)
		{4, 0, 2, 6}, // -x
		{1, 5, 7, 3}, // +x
		{4, 5, 1, 0}, // oben (-y)
		{2, 3, 7, 6}  // unten (+y)
	};
	public static final float[] LIGHT = {1.0f, 0.75f, 0.82f, 0.82f, 1.12f, 0.6f};
}
