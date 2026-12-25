package de.tayx.visuals.model;

/** Runde und spitze Formen aus freien Flaechen. */
public class Shapes {
	private static final float TAU = (float) (Math.PI * 2);

	public static float[] v(float x, float y, float z) {
		return new float[]{x, y, z};
	}

	/** Farbe zwischen a und b mischen (inkl. Deckkraft) */
	public static int mix(int a, int b, float t) {
		int out = 0;
		for (int shift = 0; shift < 32; shift += 8) {
			int x = (a >>> shift) & 255, y = (b >>> shift) & 255;
			out |= Math.round(x + (y - x) * Math.max(0, Math.min(1, t))) << shift;
		}
		return out;
	}

	/** Drehkoerper um die y-Achse: profile = {radius, y}, sz staucht in z-Richtung */
	public static void lathe(Mesh m, float[][] profile, int sides, float sz, int color, boolean glow) {
		for (int i = 0; i + 1 < profile.length; i++) band(m, profile[i], profile[i + 1], sides, sz, color, glow);
	}

	public static void band(Mesh m, float[] lower, float[] upper, int sides, float sz, int color, boolean glow) {
		for (int k = 0; k < sides; k++) {
			float a = k * TAU / sides, b = (k + 1) * TAU / sides;
			float ax = (float) Math.cos(a), az = (float) Math.sin(a) * sz, bx = (float) Math.cos(b), bz = (float) Math.sin(b) * sz;
			m.quad(v(ax * lower[0], lower[1], az * lower[0]), v(bx * lower[0], lower[1], bz * lower[0]),
				v(bx * upper[0], upper[1], bz * upper[0]), v(ax * upper[0], upper[1], az * upper[0]), color, glow);
		}
	}

	/** Kugel / Ellipsoid */
	public static void ball(Mesh m, float x, float y, float z, float rx, float ry, float rz, int color, boolean glow) {
		m.push();
		m.translate(x, y, z);
		int rings = rx > 2 ? 7 : 4, sides = rx > 2 ? 12 : 8;
		float[] last = {0, -ry};
		for (int i = 1; i <= rings; i++) {
			double a = Math.PI * i / rings;
			float[] next = {(float) Math.sin(a) * rx, (float) -Math.cos(a) * ry};
			band(m, last, next, sides, rz / rx, color, glow);
			last = next;
		}
		m.pop();
	}

	/** Schlauch entlang von Punkten {x, y, z, radius} mit Farbverlauf */
	public static void tube(Mesh m, float[][] points, int sides, int from, int to, boolean glow) {
		float[][] last = null;
		float px = 1, py = 0, pz = 0; // Querachse wird mitgefuehrt, damit nichts verdreht
		for (int i = 0; i < points.length; i++) {
			float[] p = points[i], a = points[Math.max(0, i - 1)], b = points[Math.min(points.length - 1, i + 1)];
			float dx = b[0] - a[0], dy = b[1] - a[1], dz = b[2] - a[2];
			float len = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
			if (len < 1e-4f) continue;
			dx /= len;
			dy /= len;
			dz /= len;
			// vorige Querachse senkrecht zur neuen Richtung machen
			float dot = px * dx + py * dy + pz * dz;
			float ux = px - dx * dot, uy = py - dy * dot, uz = pz - dz * dot;
			float ul = (float) Math.sqrt(ux * ux + uy * uy + uz * uz);
			if (ul < 0.1f) { // Richtung liegt auf der Achse
				dot = dz;
				ux = -dx * dot;
				uy = -dy * dot;
				uz = 1 - dz * dot;
				ul = (float) Math.sqrt(ux * ux + uy * uy + uz * uz);
			}
			ux /= ul;
			uy /= ul;
			uz /= ul;
			px = ux;
			py = uy;
			pz = uz;
			float wx = dy * uz - dz * uy, wy = dz * ux - dx * uz, wz = dx * uy - dy * ux;
			float[][] circle = new float[sides][];
			for (int k = 0; k < sides; k++) {
				float c = (float) Math.cos(k * TAU / sides) * p[3], s = (float) Math.sin(k * TAU / sides) * p[3];
				circle[k] = v(p[0] + ux * c + wx * s, p[1] + uy * c + wy * s, p[2] + uz * c + wz * s);
			}
			if (last != null) {
				int color = mix(from, to, i / (float) (points.length - 1));
				for (int k = 0; k < sides; k++) m.quad(last[k], last[(k + 1) % sides], circle[(k + 1) % sides], circle[k], color, glow);
			}
			last = circle;
		}
	}

	/** Ring in der x/z-Ebene */
	public static void torus(Mesh m, float radius, float thick, float y, int n, int color, boolean glow) {
		float[][] points = new float[n + 2][];
		for (int i = 0; i < n + 2; i++) {
			float a = i * TAU / n;
			points[i] = new float[]{(float) Math.cos(a) * radius, y, (float) Math.sin(a) * radius, thick};
		}
		tube(m, points, 5, color, color, glow);
	}

	/** Ring in der x/y-Ebene (Brillenglas, Medaille) */
	public static void hoop(Mesh m, float x, float y, float z, float rx, float ry, float thick, int color) {
		float[][] points = new float[16][];
		for (int i = 0; i < 16; i++) {
			float a = i * TAU / 14;
			points[i] = new float[]{x + (float) Math.cos(a) * rx, y + (float) Math.sin(a) * ry, z, thick};
		}
		tube(m, points, 4, color, color, false);
	}

	/** gefuellte Flaeche von einem Mittelpunkt zum Rand {x, y} auf Hoehe z */
	public static void fan(Mesh m, float[] center, float[][] edge, float z, int inner, int outer, boolean glow) {
		float[] c = v(center[0], center[1], z);
		for (int i = 0; i + 1 < edge.length; i++) {
			float[] a = v(edge[i][0], edge[i][1], z), b = v(edge[i + 1][0], edge[i + 1][1], z);
			float[] ma = v((c[0] + a[0]) / 2, (c[1] + a[1]) / 2, z), mb = v((c[0] + b[0]) / 2, (c[1] + b[1]) / 2, z);
			m.quad(c, ma, mb, mb, inner, glow);
			m.quad(ma, a, b, mb, outer, glow);
		}
	}

	/** Feder: schmal am Ansatz, breit in der Mitte, runde Spitze, mit Kiel */
	public static void feather(Mesh m, float[] base, float[] tip, float width, int from, int to, boolean glow) {
		float dx = tip[0] - base[0], dy = tip[1] - base[1], len = (float) Math.sqrt(dx * dx + dy * dy);
		if (len < 0.01f) return;
		float px = -dy / len * width / 2, py = dx / len * width / 2;
		float[][] left = new float[4][], right = new float[4][];
		float[] at = {0, 0.3f, 0.78f, 1}, wide = {0.35f, 1, 0.85f, 0.1f};
		for (int i = 0; i < 4; i++) {
			float x = base[0] + dx * at[i], y = base[1] + dy * at[i], z = base[2] + (tip[2] - base[2]) * at[i];
			left[i] = v(x + px * wide[i], y + py * wide[i], z);
			right[i] = v(x - px * wide[i], y - py * wide[i], z);
		}
		for (int i = 0; i < 3; i++) m.quad(left[i], right[i], right[i + 1], left[i + 1], mix(from, to, (i + 0.5f) / 3), glow);
		float q = 0.09f;
		m.quad(v(base[0] + px * q, base[1] + py * q, base[2] + 0.12f), v(base[0] - px * q, base[1] - py * q, base[2] + 0.12f),
			v(tip[0], tip[1], tip[2] + 0.12f), v(tip[0], tip[1], tip[2] + 0.12f), Mesh.shade(from, 0.78f), glow);
	}

	/** spitzer Kristall entlang der y-Achse (Mitte im Ursprung) */
	public static void gem(Mesh m, float radius, float length, int color, boolean glow) {
		lathe(m, new float[][]{{0, length / 2}, {radius, length / 6}, {radius * 0.75f, -length / 4}, {0, -length / 2}}, 6, 1, color, glow);
	}
}
