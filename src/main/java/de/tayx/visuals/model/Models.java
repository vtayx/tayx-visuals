package de.tayx.visuals.model;

import de.tayx.visuals.Modules;

import java.util.function.Predicate;

import static de.tayx.visuals.model.Shapes.*;

/** Geometrie aller Cosmetics. head/body folgen dem Koerperteil, root bleibt am Spieler. */
public class Models {
	private static final int BLACK = 0xFF141418, WHITE = 0xFFF2F2F5, GOLD = 0xFFE8C040, RED = 0xFFD8323F,
		BROWN = 0xFF7A4B2A, GREY = 0xFF8C919C;

	public static void build(Predicate<String> show, float age, Mesh head, Mesh body, Mesh root) {
		if (show.test("wings")) wings(body, age);
		if (show.test("rankhat")) strawHat(head);
		if (show.test("hat")) hats(head);
		if (show.test("face")) face(head);
		if (show.test("chinahat")) coneHat(head, age);
		if (show.test("back")) back(body, age);
		if (show.test("tail")) tail(body, age);
		if (show.test("halo")) halo(head, age, show.test("hat") && (sel("hat.style", 0) || sel("hat.style", 6)));
		if (show.test("pet")) pets(root, age);
		if (show.test("aura")) {
			aura(root, age);
			energy(root, age);
		}
		if (show.test("headwear")) headwear(head, age);
		if (show.test("scarf")) scarf(body, age);
		if (show.test("chest")) chest(body);
		if (show.test("shoulders")) shoulders(body);
		if (show.test("swords")) swords(root, age);
		if (show.test("ground")) ground(root, age);
	}

	/** fuer die kleinen Vorschaubilder: nur genau diese Auswahl bauen */
	private static String onlyKey;
	private static int onlyIndex;

	public static void only(String key, int index) {
		onlyKey = key;
		onlyIndex = index;
	}

	private static boolean sel(String key, int index) {
		if (key.equals(onlyKey)) return index == onlyIndex;
		return Modules.group(key).selected(index);
	}

	private static int color(String key) {
		return Modules.group(key).argb();
	}

	private static float sin(float v) {
		return (float) Math.sin(v);
	}

	private static void coneHat(Mesh m, float age) {
		int c = color("chinahat.color");
		m.push();
		m.translate(0, -8.6f, 0);
		for (int i = 0; i < 4; i++) {
			band(m, new float[]{8.6f - i * 2.15f, -i * 1.05f}, new float[]{8.6f - (i + 1) * 2.15f, -(i + 1) * 1.05f}, 28, 1,
				glass(light(c, i * 0.16f), 0.5f + i * 0.08f), true);
		}
		m.rotateY(age * 0.05f);
		torus(m, 8.6f, 0.28f, 0, 32, light(c, 0.4f), true);
		ball(m, 0, -4.5f, 0, 0.8f, 0.8f, 0.8f, 0xFFFFFFFF, true);
		m.pop();
	}

	private static final float TAU = (float) (Math.PI * 2);

	private static float cos(float v) {
		return (float) Math.cos(v);
	}

	private static int light(int c, float t) {
		return mix(c, 0xFFFFFFFF, t);
	}

	private static int dark(int c, float f) {
		return Mesh.shade(c, f);
	}

	private static int glass(int c, float a) {
		return Effects.alpha(c, a);
	}

	// ---------------------------------------------------------------- Fluegel

	private static void wings(Mesh m, float age) {
		int color = color("wings.color");
		float speed = new float[]{0.08f, 0.15f, 0.3f}[Modules.group("wings.speed").index()];
		float k = new float[]{0.95f, 1.25f, 1.6f}[Modules.group("wings.size").index()];
		float flap = sin(age * speed), lag = sin(age * speed - 0.9f);
		for (int style = 0; style < 8; style++) {
			if (!sel("wings.style", style)) continue;
			for (int s = -1; s <= 1; s += 2) {
				m.push();
				m.translate(s * 1.2f, 3, 2.5f + style * 0.2f);
				m.rotateY(-s * (0.3f + 0.28f * flap));
				m.rotateZ(-s * flap * 0.07f);
				switch (style) {
					case 0 -> feathered(m, s, k, lag, 0xFFFFFFFF, color, light(color, 0.25f), false);
					case 1 -> demon(m, s, k, lag, color);
					case 2 -> butterfly(m, s, k, color);
					case 3 -> crystal(m, s, k, age, color);
					case 4 -> fairy(m, s, k, age, color);
					case 5 -> {
						feathered(m, s, k, lag, 0xFFFFF27A, 0xFFFF8A1F, 0xFFD8251F, true);
						embers(m, s, k, age);
					}
					case 6 -> mecha(m, s, k, lag, color);
					default -> neon(m, s, k, age, color);
				}
				m.pop();
			}
		}
	}

	/** Punkt am Fluegel: u nach aussen, w nach unten */
	private static float[] at(int s, float k, float u, float w, float z) {
		return v(s * u * k, w * k, z);
	}

	/** Engel / Phoenix: Arm mit drei Federschichten, Spitze schwingt nach */
	private static void feathered(Mesh m, int s, float k, float lag, int inner, int middle, int tip, boolean glow) {
		float bend = lag * 0.9f;
		float[][] arm = {{0, 0}, {3.5f, -4.5f}, {8, -7}, {13, -6 + bend}, {17.5f, -2.5f + bend * 2.5f}};
		// Schwungfedern
		for (int i = 0; i < 13; i++) {
			float t = i / 12f * (arm.length - 1);
			int seg = Math.min(arm.length - 2, (int) t);
			float f = t - seg;
			float u = arm[seg][0] + (arm[seg + 1][0] - arm[seg][0]) * f, w = arm[seg][1] + (arm[seg + 1][1] - arm[seg][1]) * f;
			float p = i / 12f, len = 8 + 7 * sin(p * 2.4f), angle = 0.05f + p * p * 1.15f;
			float z = 0.1f + (i % 2) * 0.3f;
			feather(m, at(s, k, u, w, z), at(s, k, u + sin(angle) * len, w + cos(angle) * len + p * bend, z + 0.7f),
				3 * k, dark(mix(inner, middle, p * 1.3f), i % 2 == 0 ? 1f : 0.82f), dark(mix(middle, tip, p), i % 2 == 0 ? 1f : 0.82f), glow);
			// Deckfedern darueber
			feather(m, at(s, k, u - 0.3f, w - 0.6f, -0.25f), at(s, k, u + sin(angle) * len * 0.55f, w + cos(angle) * len * 0.55f, -0.1f),
				3.3f * k, inner, mix(inner, middle, 0.4f + p * 0.6f), glow);
			if (i % 2 == 0) {
				feather(m, at(s, k, u - 0.5f, w - 0.9f, -0.55f), at(s, k, u + sin(angle) * len * 0.3f, w + cos(angle) * len * 0.3f, -0.45f),
					2.8f * k, light(inner, 0.3f), inner, glow);
			}
		}
		float[][] bone = new float[arm.length][];
		for (int i = 0; i < arm.length; i++) bone[i] = new float[]{s * arm[i][0] * k, arm[i][1] * k, -0.5f, (1.15f - i * 0.2f) * k};
		tube(m, bone, 7, inner, mix(inner, tip, 0.6f), glow);
	}

	private static void demon(Mesh m, int s, float k, float lag, int color) {
		float b = lag * 1.4f;
		float[] shoulder = {0, 0}, elbow = {6, -7}, wrist = {10.5f, -9 + b * 0.4f};
		float[][] tips = {{19, -8 + b * 2}, {17.5f, 1 + b * 2}, {13, 7.5f + b}, {7, 8 + b * 0.4f}};
		int skin = glass(color, 0.82f), edge = glass(dark(color, 0.55f), 0.9f);
		// Haut zwischen den Fingern, unten ausgeschnitten
		float[][] rim = new float[1 + (tips.length) * 4][];
		rim[0] = new float[]{s * tips[0][0] * k, tips[0][1] * k};
		int n = 1;
		for (int i = 0; i < tips.length; i++) {
			float[] a = tips[i], c = i + 1 < tips.length ? tips[i + 1] : new float[]{0.5f, 6};
			for (int j = 1; j <= 4; j++) {
				float t = j / 4f, dip = sin(t * 3.14159f) * 0.24f;
				float u = a[0] + (c[0] - a[0]) * t, w = a[1] + (c[1] - a[1]) * t;
				rim[n++] = new float[]{s * (u + (wrist[0] - u) * dip) * k, (w + (wrist[1] - w) * dip) * k};
			}
		}
		fan(m, new float[]{s * wrist[0] * k, wrist[1] * k}, rim, 0.1f, skin, edge, false);
		fan(m, new float[]{s * wrist[0] * k, wrist[1] * k}, new float[][]{{s * 0.5f * k, 6 * k}, {0, 0}, {s * elbow[0] * k, elbow[1] * k}},
			0.1f, skin, edge, false);
		int bone = dark(color, 0.42f), horn = 0xFFE9DFC8;
		tube(m, new float[][]{{s * shoulder[0], 0, 0, 1.3f * k}, {s * elbow[0] * k, elbow[1] * k, -0.3f, 1.05f * k},
			{s * wrist[0] * k, wrist[1] * k, 0, 0.85f * k}}, 7, bone, bone, false);
		for (float[] t : tips) {
			float mu = (wrist[0] + t[0]) / 2, mw = (wrist[1] + t[1]) / 2 - 1.2f;
			tube(m, new float[][]{{s * wrist[0] * k, wrist[1] * k, 0, 0.6f * k}, {s * mu * k, mw * k, -0.3f, 0.42f * k},
				{s * t[0] * k, t[1] * k, 0, 0.14f * k}}, 5, bone, bone, false);
		}
		tube(m, new float[][]{{s * wrist[0] * k, wrist[1] * k, 0, 0.7f * k}, {s * (wrist[0] + 0.3f) * k, (wrist[1] - 2.2f) * k, 0, 0.4f * k},
			{s * (wrist[0] + 1.6f) * k, (wrist[1] - 3.4f) * k, 0, 0.05f}}, 6, horn, horn, false);
	}

	private static void butterfly(Mesh m, int s, float k, int color) {
		float[][] top = {{0, -1}, {3, -8}, {8, -12.5f}, {13.5f, -13}, {16, -10}, {14.5f, -5}, {10, -1}, {4, 0}, {0, -1}};
		float[][] low = {{0, 1}, {6, 0.5f}, {10.5f, 2.5f}, {11, 6.5f}, {8.5f, 10}, {5, 9.5f}, {2, 6}, {0, 1}};
		wingShape(m, s, k, top, new float[]{7, -6}, color);
		wingShape(m, s, k, low, new float[]{5, 4}, mix(color, 0xFFFF5FA8, 0.3f));
		for (float[] d : new float[][]{{13, -10.5f, 1.5f}, {11, -11.3f, 0.7f}, {12.8f, -6.5f, 0.9f}, {8, 7, 1.3f}}) {
			ball(m, s * d[0] * k, d[1] * k, -0.15f, d[2] * k, d[2] * k, 0.2f, 0xFFFFFFFF, true);
		}
		for (float[] to : new float[][]{{13, -11}, {13, -4}, {9, 7}}) {
			tube(m, new float[][]{{0, 0, -0.1f, 0.3f}, {s * to[0] * 0.5f * k, (to[1] * 0.5f - 1) * k, -0.1f, 0.22f},
				{s * to[0] * k, to[1] * k, -0.1f, 0.05f}}, 4, 0xFF1A1420, 0xFF1A1420, false);
		}
	}

	private static void wingShape(Mesh m, int s, float k, float[][] shape, float[] center, int color) {
		float[][] edge = new float[shape.length][], inner = new float[shape.length][];
		float[][] rim = new float[shape.length][];
		for (int i = 0; i < shape.length; i++) {
			edge[i] = new float[]{s * shape[i][0] * k, shape[i][1] * k};
			inner[i] = new float[]{s * (center[0] + (shape[i][0] - center[0]) * 0.6f) * k, (center[1] + (shape[i][1] - center[1]) * 0.6f) * k};
			rim[i] = new float[]{edge[i][0], edge[i][1], 0, 0.42f};
		}
		float[] c = {s * center[0] * k, center[1] * k};
		fan(m, c, edge, 0.2f, glass(color, 0.9f), glass(dark(color, 0.7f), 0.92f), true);
		fan(m, c, inner, 0.05f, glass(light(color, 0.75f), 0.95f), glass(light(color, 0.25f), 0.95f), true);
		tube(m, rim, 4, 0xFF1A1420, 0xFF1A1420, false);
	}

	private static void crystal(Mesh m, int s, float k, float age, int color) {
		for (int i = 0; i < 7; i++) {
			float angle = -1.05f + i * 0.36f, far = (8.5f - Math.abs(i - 1.5f) * 0.5f) * k;
			float bob = sin(age * 0.12f + i) * 0.5f;
			m.push();
			m.translate(s * cos(angle) * far, sin(angle) * far + bob, 0.3f);
			m.rotateZ(s * (angle - 1.5708f));
			float len = (11 - Math.abs(i - 1.5f) * 1.2f) * k;
			gem(m, 1.25f * k, len, glass(light(color, i % 2 * 0.3f), 0.88f), true);
			gem(m, 0.45f * k, len * 0.7f, 0xFFFFFFFF, true);
			m.pop();
			ball(m, s * cos(angle + 0.18f) * far * 0.45f, sin(angle + 0.18f) * far * 0.45f - bob, 0.3f, 0.6f, 0.6f, 0.6f, light(color, 0.6f), true);
		}
	}

	private static void fairy(Mesh m, int s, float k, float age, int color) {
		float[][] tips = {{15, -10}, {11, 8}};
		for (int i = 0; i < 2; i++) {
			float u = tips[i][0], w = tips[i][1], wide = i == 0 ? 3.8f : 3;
			float[][] edge = new float[21][];
			float len = (float) Math.sqrt(u * u + w * w), px = -w / len, py = u / len;
			for (int j = 0; j <= 20; j++) {
				float t = j <= 10 ? j / 10f : (20 - j) / 10f;
				float side = j <= 10 ? 1 : -1, bulge = sin((float) Math.pow(t, 0.8f) * 3.14159f) * wide * side;
				edge[j] = new float[]{s * (u * t + px * bulge) * k, (w * t + py * bulge) * k};
			}
			fan(m, new float[]{s * u * 0.5f * k, w * 0.5f * k}, edge, i * 0.15f, glass(0xFFFFFF, 0.3f), glass(color, 0.6f), true);
			float[][] line = new float[edge.length][];
			for (int j = 0; j < edge.length; j++) line[j] = new float[]{edge[j][0], edge[j][1], i * 0.15f, 0.2f};
			tube(m, line, 3, light(color, 0.6f), light(color, 0.6f), true);
			for (int j = -1; j <= 1; j++) {
				tube(m, new float[][]{{0, 0, 0, 0.16f}, {s * (u * 0.5f + px * j * wide * 0.45f) * k, (w * 0.5f + py * j * wide * 0.45f) * k, 0, 0.11f},
					{s * u * 0.9f * k, w * 0.9f * k, 0, 0.04f}}, 3, 0xFFFFFFFF, light(color, 0.5f), true);
			}
		}
		for (int i = 0; i < 8; i++) {
			float t = (age * 0.02f + i * 0.125f) % 1f;
			m.cube(s * (3 + i * 1.6f) * k, (-8 + i % 4 * 4 + t * 8) * k, 0.5f, (1 - t) * 0.8f, glass(0xFFFFFF, 1 - t));
		}
	}

	private static void embers(Mesh m, int s, float k, float age) {
		for (int i = 0; i < 14; i++) {
			float t = (age * 0.025f + i * 0.371f) % 1f;
			m.cube(s * (3 + (i * 5) % 15) * k, (2 + i % 5 * 2 + t * 9) * k, 1 + t, (1 - t) * 1.1f,
				glass(t < 0.4f ? 0xFFE45C : 0xFF6A1F, 1 - t));
		}
	}

	private static void mecha(Mesh m, int s, float k, float lag, int color) {
		int steel = 0xFF9BA3B4, coal = 0xFF2B303B;
		tube(m, new float[][]{{0, 0, 0, 1.5f * k}, {s * 4 * k, -3 * k, 0, 1.2f * k}, {s * 7 * k, -4.5f * k, 0, 0.9f * k}}, 8, coal, steel, false);
		ball(m, s * 4 * k, -3 * k, -1.1f, 1.3f, 1.3f, 0.6f, color, true);
		for (int i = 0; i < 5; i++) {
			m.push();
			m.translate(s * (6.5f - i * 0.7f) * k, (-4.3f + i * 1.1f) * k, 0.2f + i * 0.3f);
			m.rotateZ(s * (-0.62f + i * 0.34f + lag * 0.05f * (4 - i)));
			float len = (14.5f - i * 1.8f) * k;
			float[] a = v(0, -1.3f, 0), b = v(s * len * 0.75f, -1.1f, 0), c = v(s * len, 0.3f, 0), d = v(s * len * 0.6f, 1.6f, 0), e = v(0, 1, 0);
			m.quad(a, b, d, e, i % 2 == 0 ? steel : dark(steel, 0.82f), false);
			m.quad(b, c, d, d, coal, false);
			tube(m, new float[][]{{s * 0.5f, -1.45f, -0.2f, 0.28f}, {s * len * 0.75f, -1.25f, -0.2f, 0.28f}, {s * (len + 0.6f), 0.35f, -0.2f, 0.05f}},
				4, light(color, 0.5f), color, true);
			m.quad(v(s * len * 0.15f, 0, -0.1f), v(s * len * 0.55f, 0, -0.1f), v(s * len * 0.5f, 0.45f, -0.1f), v(s * len * 0.15f, 0.45f, -0.1f), color, true);
			m.pop();
		}
	}

	private static void neon(Mesh m, int s, float k, float age, int color) {
		for (int i = 0; i < 6; i++) {
			m.push();
			m.translate(s * (3.5f + sin(i * 0.6f) * 2) * k, (i - 2.8f) * 1.9f * k + sin(age * 0.15f + i) * 0.6f, 0.5f);
			m.rotateZ(s * (-0.85f + i * 0.31f));
			float len = (14 - Math.abs(i - 1.5f) * 1.7f) * k;
			float[] base = v(0, 0, 0), up = v(s * len * 0.22f, -1.15f, 0), tip = v(s * len, 0, 0), down = v(s * len * 0.22f, 0.6f, 0);
			m.quad(base, up, tip, down, glass(color, 0.72f), true);
			m.quad(v(s * 0.6f, 0, -0.15f), v(s * len * 0.22f, -0.45f, -0.15f), v(s * len * 0.92f, 0, -0.15f), v(s * len * 0.22f, 0.2f, -0.15f), 0xFFFFFFFF, true);
			tube(m, new float[][]{{0, 0, 0, 0.1f}, {s * len * 0.22f, -1.15f, 0, 0.22f}, {s * len, 0, 0, 0.06f}}, 3, light(color, 0.5f), color, true);
			m.pop();
		}
	}

	// ---------------------------------------------------------------- Kopf

	/** breiter, flacher Strohhut mit geflochtenen Ringen und dunklem Band */
	/** eckiger Strohhut mit Fransen */
	private static void strawHat(Mesh m) {
		int straw = 0xFFE8B448, light = 0xFFF4C860, shade = 0xFFC8923A, brown = 0xFF5E3C14, slate = 0xFF403C46;
		// Kopfteil: brauner Kasten, graues Band, Strohdeckel
		m.box(-5, -12.4f, -5, 5, -8.9f, 5, brown);
		m.box(-5.25f, -10.5f, -5.25f, 5.25f, -9.4f, 5.25f, slate);
		m.box(-5, -13.2f, -5, 5, -12.4f, 5, straw);
		m.box(-3.6f, -13.35f, -3.6f, 3.6f, -13.2f, 3.6f, light);
		// flache Krempe mit abgestuften Ecken
		m.box(-8, -8.9f, -6, 8, -8.1f, 6, straw);
		m.box(-6.5f, -8.9f, -8, 6.5f, -8.1f, -6, straw);
		m.box(-6.5f, -8.9f, 6, 6.5f, -8.1f, 8, straw);
		// Zacken, die vorne und hinten herunterhaengen
		float[] drop = {1.1f, 2.0f, 2.6f, 2.3f, 1.4f};
		for (int i = 0; i < drop.length; i++) {
			float x = -6.5f + i * 2.75f;
			m.box(x, -8.1f, -8, x + 2, -8.1f + drop[i], -7.2f, i % 2 == 0 ? straw : light);
			m.box(x, -8.1f, 7.2f, x + 2, -8.1f + drop[4 - i], 8, i % 2 == 0 ? light : straw);
		}
		// an den Seiten: Halme, die schraeg nach aussen oben stehen
		float[] len = {5.2f, 6.8f, 5.6f, 7.4f, 6.0f, 7.2f, 5.4f, 6.4f};
		for (int side = -1; side <= 1; side += 2) {
			m.push();
			m.translate(side * 7.6f, -8.5f, 0);
			m.rotateZ(side * -0.3f);
			m.box(0, -0.4f, -6, side * 1.8f, 0.4f, 6, shade);
			for (int i = 0; i < len.length; i++) {
				float z = -6.3f + i * 1.8f;
				m.box(side * 1.2f, -0.25f, z - 0.3f, side * len[i], 0.25f, z + 0.3f, i % 2 == 0 ? light : straw);
			}
			m.pop();
			// kurze Zacken unter den Halmen
			for (int i = 0; i < 4; i++) {
				float z = -5.4f + i * 3.1f;
				m.box(side * 7.2f, -8.1f, z, side * 8, -8.1f + (i % 2 == 0 ? 1.6f : 1.0f), z + 1.6f, shade);
			}
		}
	}

	private static void hats(Mesh m) {
		int c = color("hat.color");
		if (sel("hat.style", 0)) { // Zylinder
			int felt = 0xFF1C1B22;
			lathe(m, new float[][]{{3.9f, -8.6f}, {6.6f, -8.7f}, {6.9f, -9.3f}, {6.4f, -9.4f}, {4, -9.1f}, {3.7f, -11.5f}, {4.1f, -15.2f}, {0, -15.5f}}, 18, 1, felt, false);
			lathe(m, new float[][]{{4.15f, -9.2f}, {3.95f, -11}}, 18, 1, c, false);
			m.box(-1.1f, -10.8f, -4.5f, 1.1f, -9.4f, -4.1f, GOLD);
			m.box(-0.5f, -10.4f, -4.65f, 0.5f, -9.8f, -4.4f, felt);
		}
		if (sel("hat.style", 1)) { // Krone
			lathe(m, new float[][]{{4.5f, -8.6f}, {4.7f, -9.1f}, {4.5f, -9.4f}, {4.6f, -10.6f}}, 20, 1, GOLD, false);
			lathe(m, new float[][]{{4.2f, -10}, {3, -11.4f}, {0, -12}}, 16, 1, dark(c, 0.8f), false);
			for (int i = 0; i < 8; i++) {
				float a = i * TAU / 8, b = TAU / 17;
				float h = i % 2 == 0 ? -13.6f : -12.4f;
				float[] l = v(cos(a - b) * 4.6f, -10.6f, sin(a - b) * 4.6f), r = v(cos(a + b) * 4.6f, -10.6f, sin(a + b) * 4.6f);
				float[] tip = v(cos(a) * 4.9f, h, sin(a) * 4.9f), back = v(cos(a) * 4.2f, -10.9f, sin(a) * 4.2f);
				m.quad(l, r, tip, tip, GOLD, false);
				m.quad(l, back, tip, tip, dark(GOLD, 0.8f), false);
				m.quad(back, r, tip, tip, dark(GOLD, 0.8f), false);
				ball(m, tip[0], h - 0.3f, tip[2], 0.55f, 0.55f, 0.55f, light(GOLD, 0.5f), true);
				ball(m, cos(a) * 4.75f, -9.95f, sin(a) * 4.75f, 0.55f, 0.65f, 0.55f, i % 2 == 0 ? c : 0xFFFFFFFF, true);
			}
		}
		if (sel("hat.style", 2)) { // Weihnachtsmuetze
			tube(m, new float[][]{{0, -9, 0, 4.7f}, {0, -11, 0.2f, 3.9f}, {0.2f, -13, 1, 2.8f}, {0.8f, -14.2f, 2.8f, 1.9f},
				{1.8f, -13.8f, 4.6f, 1.2f}, {2.8f, -12, 5.8f, 0.7f}}, 14, RED, dark(RED, 0.85f), false);
			torus(m, 4.5f, 1.05f, -9.1f, 18, 0xFFF4F4F8, false);
			ball(m, 3, -11.2f, 6, 1.7f, 1.7f, 1.7f, 0xFFFFFFFF, false);
		}
		for (int s = -1; s <= 1; s += 2) {
			if (sel("hat.style", 3)) { // Katzenohren
				float[] a = v(s * 1.1f, -8.2f, -1.6f), b = v(s * 4.4f, -8.2f, -1.6f), back = v(s * 2.8f, -8.2f, 0.6f), tip = v(s * 3.9f, -12.6f, -1);
				m.quad(a, b, tip, tip, c, false);
				m.quad(b, back, tip, tip, dark(c, 0.85f), false);
				m.quad(back, a, tip, tip, dark(c, 0.85f), false);
				m.quad(v(s * 1.9f, -8.7f, -1.78f), v(s * 3.8f, -8.7f, -1.78f), v(s * 3.6f, -11.2f, -1.45f), v(s * 3.6f, -11.2f, -1.45f), 0xFFFFA6C0, false);
			}
			if (sel("hat.style", 4)) { // Hasenohren
				float[][] ear = {{s * 2, -8, 0, 0.9f}, {s * 2.3f, -10.5f, 0, 1.35f}, {s * 2.8f, -13.5f, 0.2f, 1.4f}, {s * 3.4f, -15.8f, 0.6f, 0.95f}, {s * 3.7f, -16.6f, 0.9f, 0.1f}};
				tube(m, ear, 9, 0xFFF6F4F7, 0xFFF6F4F7, false);
				tube(m, new float[][]{{s * 2.2f, -10, -1.1f, 0.25f}, {s * 2.8f, -13.2f, -1.15f, 0.75f}, {s * 3.3f, -15.2f, -0.3f, 0.2f}}, 6, 0xFFFFA6C0, 0xFFFF85AB, false);
			}
			if (sel("hat.style", 5)) { // Hoerner
				tube(m, new float[][]{{s * 3, -7.6f, -2, 1.35f}, {s * 4.8f, -9.2f, -2.4f, 1.15f}, {s * 5.8f, -11.4f, -2.2f, 0.85f},
					{s * 5.4f, -13.4f, -1.6f, 0.5f}, {s * 4.4f, -14.6f, -1.2f, 0.08f}}, 9, dark(c, 0.5f), light(c, 0.35f), false);
				for (int i = 0; i < 3; i++) ball(m, s * (4.2f + i * 0.6f), -8.7f - i * 1.3f, -2.3f, 1.35f - i * 0.2f, 0.3f, 1.35f - i * 0.2f, dark(c, 0.6f), false);
			}
		}
		if (sel("hat.style", 6)) { // Hexenhut
			lathe(m, new float[][]{{3.8f, -8.6f}, {6, -8.5f}, {8, -8.9f}, {7.9f, -9.2f}, {5.8f, -9}, {4.3f, -9.4f}}, 22, 1, c, false);
			tube(m, new float[][]{{0, -9, 0, 4.4f}, {0, -11.5f, 0, 3.3f}, {0.2f, -14, 0.5f, 2.2f}, {0.7f, -15.8f, 1.6f, 1.3f},
				{1.6f, -16.4f, 3.2f, 0.7f}, {2.6f, -15.4f, 4.4f, 0.12f}}, 14, dark(c, 0.92f), c, false);
			torus(m, 4.15f, 0.45f, -9.9f, 18, 0xFF1C1B22, false);
			hoop(m, 0, -9.9f, -4.65f, 0.9f, 0.75f, 0.22f, GOLD);
		}
		if (sel("hat.style", 7)) { // Kopfhoerer
			float[][] arc = new float[11][];
			for (int i = 0; i <= 10; i++) {
				float a = (float) Math.PI * i / 10;
				arc[i] = new float[]{-cos(a) * 5.2f, -4.2f - sin(a) * 5, 0, 0.55f};
			}
			tube(m, arc, 7, 0xFF24232B, 0xFF24232B, false);
			for (int s = -1; s <= 1; s += 2) {
				m.push();
				m.translate(s * 4.8f, -4, 0);
				m.rotateZ(s * -1.5708f);
				lathe(m, new float[][]{{2.1f, 0.5f}, {2.5f, -0.1f}, {2.2f, -1.1f}, {1.3f, -1.6f}, {0, -1.6f}}, 14, 1, 0xFF24232B, false);
				torus(m, 1.45f, 0.22f, -1.65f, 14, c, true);
				ball(m, 0, -1.6f, 0, 0.6f, 0.2f, 0.6f, light(c, 0.4f), true);
				m.pop();
			}
		}
	}

	private static void face(Mesh m) {
		int c = color("face.color");
		if (sel("face.style", 0)) { // Brille
			for (int s = -1; s <= 1; s += 2) {
				hoop(m, s * 2.1f, -3.6f, -4.8f, 1.5f, 1.2f, 0.22f, 0xFF25232C);
				ball(m, s * 2.1f, -3.6f, -4.75f, 1.4f, 1.1f, 0.08f, glass(c, 0.32f), true);
				tube(m, new float[][]{{s * 3.6f, -3.9f, -4.8f, 0.2f}, {s * 4.6f, -4, -4.4f, 0.2f}, {s * 4.65f, -3.9f, 0, 0.2f}, {s * 4.6f, -2.8f, 1, 0.16f}},
					4, 0xFF25232C, 0xFF25232C, false);
			}
			tube(m, new float[][]{{-0.65f, -3.8f, -4.8f, 0.2f}, {0, -4.3f, -5, 0.2f}, {0.65f, -3.8f, -4.8f, 0.2f}}, 4, 0xFF25232C, 0xFF25232C, false);
		}
		if (sel("face.style", 1)) { // Sonnenbrille
			for (int s = -1; s <= 1; s += 2) {
				m.quad(v(s * 0.4f, -4.7f, -5.05f), v(s * 4.3f, -4.9f, -4.8f), v(s * 3.6f, -2.5f, -4.85f), v(s * 1.1f, -2.4f, -5.05f), 0xFF14131A, false);
				m.quad(v(s * 1, -4.4f, -5.12f), v(s * 1.8f, -4.45f, -5.12f), v(s * 1.3f, -3, -5.12f), v(s * 0.9f, -3.2f, -5.12f), glass(c, 0.85f), true);
				tube(m, new float[][]{{s * 4.3f, -4.8f, -4.8f, 0.24f}, {s * 4.65f, -4.5f, -4.2f, 0.22f}, {s * 4.65f, -4.2f, 0.8f, 0.18f}}, 4, c, dark(c, 0.6f), false);
			}
			tube(m, new float[][]{{-4.3f, -4.95f, -4.85f, 0.22f}, {0, -4.75f, -5.15f, 0.26f}, {4.3f, -4.95f, -4.85f, 0.22f}}, 5, c, c, false);
		}
		if (sel("face.style", 2)) { // Monokel
			hoop(m, 2, -3.6f, -5.15f, 1.5f, 1.5f, 0.26f, GOLD);
			ball(m, 2, -3.6f, -5.1f, 1.4f, 1.4f, 0.08f, glass(0xBFE8FF, 0.3f), true);
			for (int i = 0; i < 9; i++) {
				float t = i / 8f;
				ball(m, 3.4f + t * 1.1f, -3.4f + t * 3 + sin(t * 3.14f) * 1.6f, -5.1f + t * 2.6f, 0.22f, 0.22f, 0.22f, GOLD, false);
			}
		}
		if (sel("face.style", 3)) { // Maske
			float[][] edge = {{-4.2f, -2.6f}, {-2, -2.3f}, {0, -2.8f}, {2, -2.3f}, {4.2f, -2.6f}, {3.6f, -0.2f}, {1.6f, 0.6f}, {0, 0.8f}, {-1.6f, 0.6f}, {-3.6f, -0.2f}, {-4.2f, -2.6f}};
			fan(m, new float[]{0, -1.1f}, edge, -4.75f, light(c, 0.12f), c, false);
			for (int i = 0; i < 2; i++) {
				tube(m, new float[][]{{-2.6f, -1.6f + i, -4.85f, 0.14f}, {0, -1.9f + i, -5.05f, 0.14f}, {2.6f, -1.6f + i, -4.85f, 0.14f}}, 3, dark(c, 0.65f), dark(c, 0.65f), false);
			}
			for (int s = -1; s <= 1; s += 2) tube(m, new float[][]{{s * 4.2f, -2.4f, -4.7f, 0.18f}, {s * 4.6f, -2.8f, -1, 0.18f}, {s * 4.5f, -2.4f, 1.2f, 0.18f}}, 3, 0xFF25232C, 0xFF25232C, false);
		}
		if (sel("face.style", 4)) { // Bart
			for (int i = -4; i <= 4; i++) {
				float len = 4.6f - Math.abs(i) * 0.6f + (i % 2 == 0 ? 0.5f : 0);
				tube(m, new float[][]{{i * 0.85f, -1.4f + Math.abs(i) * 0.05f, -4.4f, 0.8f}, {i * 0.8f, 0.4f, -4.9f, 0.85f}, {i * 0.55f, len - 0.8f, -4.4f, 0.1f}},
					6, i % 2 == 0 ? 0xFF8A5530 : 0xFF6E4124, 0xFF54301A, false);
			}
			for (int s = -1; s <= 1; s += 2) {
				tube(m, new float[][]{{0, -1.9f, -4.8f, 0.5f}, {s * 1.6f, -1.6f, -5, 0.55f}, {s * 3.4f, -2.5f, -4.7f, 0.08f}}, 6, 0xFF8A5530, 0xFF54301A, false);
			}
		}
	}

	// ---------------------------------------------------------------- Ruecken

	/** abgerundete Kiste (achteckiger Drehkoerper, in x/z gestreckt) */
	private static void pouch(Mesh m, float y, float z, float rx, float height, float depth, int color) {
		m.push();
		m.translate(0, y, z);
		lathe(m, new float[][]{{0, height / 2}, {rx * 0.82f, height / 2}, {rx, height / 2 - 1}, {rx, -height / 2 + 1.6f}, {rx * 0.82f, -height / 2 + 0.3f}, {0, -height / 2}},
			12, depth / rx, color, false);
		m.pop();
	}

	private static void back(Mesh m, float age) {
		int c = color("back.color");
		if (sel("back.style", 0)) { // Rucksack
			pouch(m, 5.6f, 4.2f, 4.1f, 10.4f, 2.4f, c);
			pouch(m, 7.6f, 6.4f, 2.8f, 4.6f, 1.2f, dark(c, 0.78f));
			pouch(m, 2.2f, 4.4f, 4.3f, 3.8f, 2.7f, dark(c, 0.9f));
			tube(m, new float[][]{{-2.2f, 6.2f, 7.55f, 0.18f}, {0, 5.9f, 7.75f, 0.18f}, {2.2f, 6.2f, 7.55f, 0.18f}}, 4, 0xFFD9D9E0, 0xFFD9D9E0, false);
			ball(m, 0, 3.6f, 7.15f, 0.65f, 0.65f, 0.35f, GOLD, false);
			tube(m, new float[][]{{-1.4f, 0.4f, 3.6f, 0.4f}, {0, -1, 3.8f, 0.45f}, {1.4f, 0.4f, 3.6f, 0.4f}}, 5, dark(c, 0.55f), dark(c, 0.55f), false);
			for (int s = -1; s <= 1; s += 2) {
				tube(m, new float[][]{{s * 2.6f, 0.5f, 2.6f, 0.45f}, {s * 2.7f, -0.5f, 0, 0.45f}, {s * 2.7f, 0.2f, -2.5f, 0.45f}, {s * 2.8f, 7.5f, -2.5f, 0.45f}, {s * 4, 9.5f, 1.8f, 0.4f}},
					5, dark(c, 0.55f), dark(c, 0.55f), false);
			}
		}
		if (sel("back.style", 1)) { // Katana in der Scheide
			m.push();
			m.translate(0, 5, 6.2f);
			m.rotateZ(0.72f);
			float[][] sheath = {{-0.8f, 10.5f, 0, 0.35f}, {-0.3f, 8.5f, 0, 0.75f}, {0, 3, 0, 0.8f}, {0, -4.6f, 0, 0.85f}};
			tube(m, sheath, 8, 0xFF17161D, 0xFF2A2833, false);
			torus(m, 0.95f, 0.28f, 8.4f, 10, GOLD, false);
			torus(m, 0.98f, 0.35f, -3.4f, 10, c, false);
			lathe(m, new float[][]{{0, -4.6f}, {1.9f, -4.7f}, {1.9f, -5.3f}, {0, -5.4f}}, 14, 0.75f, GOLD, false);
			tube(m, new float[][]{{0, -5.3f, 0, 0.65f}, {0, -8, 0, 0.7f}, {0, -11.2f, 0, 0.62f}}, 8, c, c, false);
			for (int i = 0; i < 5; i++) torus(m, 0.72f, 0.14f, -6 - i * 1.15f, 8, 0xFF17161D, false);
			ball(m, 0, -11.6f, 0, 0.8f, 0.6f, 0.8f, GOLD, false);
			tube(m, new float[][]{{0.8f, -3.4f, 0.5f, 0.22f}, {2.4f, -0.5f, 0.8f, 0.2f}, {2, 3.5f, 0.6f, 0.12f}}, 4, c, light(c, 0.3f), false);
			m.pop();
		}
		if (sel("back.style", 2)) { // Jetpack
			for (int s = -1; s <= 1; s += 2) {
				m.push();
				m.translate(s * 2.3f, 0, 4.6f);
				lathe(m, new float[][]{{1.1f, 10.4f}, {2.05f, 9.6f}, {2.05f, 2}, {1.5f, 0.6f}, {0, 0}}, 14, 1, 0xFFAEB6C6, false);
				torus(m, 2.1f, 0.3f, 2.6f, 14, c, false);
				torus(m, 2.1f, 0.3f, 8.6f, 14, c, false);
				lathe(m, new float[][]{{1.6f, 12}, {1, 10.4f}}, 12, 1, 0xFF2B303B, false);
				float flame = 3.2f + sin(age * 1.7f + s) * 1.3f;
				lathe(m, new float[][]{{0, 12 + flame * 1.5f}, {0.9f, 12 + flame * 0.6f}, {1.35f, 12}}, 10, 1, glass(0xFF6A1F, 0.7f), true);
				lathe(m, new float[][]{{0, 12 + flame * 0.8f}, {0.7f, 12}}, 8, 1, 0xFFFFF27A, true);
				m.pop();
			}
			pouch(m, 4.5f, 3.4f, 1.8f, 6, 1.3f, 0xFF2B303B);
			ball(m, 0, 3, 4.9f, 0.8f, 0.8f, 0.4f, light(c, 0.4f), true);
		}
		if (sel("back.style", 3)) { // Koecher
			m.push();
			m.translate(0, 6, 7.4f);
			m.rotateZ(-0.55f);
			tube(m, new float[][]{{0, 6.5f, 0, 1.2f}, {0, 5.5f, 0, 1.7f}, {0, -4.5f, 0, 2}}, 12, 0xFF5A3420, 0xFF8A5530, false);
			torus(m, 2.05f, 0.35f, -4.5f, 14, c, false);
			torus(m, 1.8f, 0.3f, 3, 14, c, false);
			for (int i = -1; i <= 1; i++) {
				float x = i * 0.9f, z = i == 0 ? -0.5f : 0.4f;
				tube(m, new float[][]{{x, -3, z, 0.18f}, {x * 1.5f, -8.6f - (i == 0 ? 1 : 0), z, 0.18f}}, 4, 0xFFD9B178, 0xFFD9B178, false);
				float top = -8.6f - (i == 0 ? 1 : 0);
				for (int w = -1; w <= 1; w += 2) {
					m.quad(v(x * 1.5f, top, z), v(x * 1.5f + w, top + 0.8f, z), v(x * 1.45f + w, top + 2.8f, z), v(x * 1.45f, top + 2, z), w < 0 ? 0xFFF4F4F8 : c, false);
				}
			}
			m.pop();
		}
	}

	private static void tail(Mesh m, float age) {
		int c = color("tail.color");
		for (int style = 0; style < 3; style++) {
			if (!sel("tail.style", style)) continue;
			int n = 12;
			float[][] points = new float[n][];
			float x = (style - 1) * 1.8f, y = 10.5f, z = 1.8f;
			float rise = style == 0 ? -0.12f : style == 1 ? -0.55f : -1.1f;
			for (int i = 0; i < n; i++) {
				float t = i / (n - 1f);
				float radius = style == 0 ? 0.7f + sin(t * 2.7f) * 2.1f - (t > 0.9f ? 1.2f : 0) : style == 1 ? 0.65f - t * 0.3f : 0.95f - t * 0.25f;
				points[i] = new float[]{x, y, z, radius};
				float slope = style == 0 ? 0.55f + rise * i * 0.6f : 0.9f + rise * i * 0.32f;
				x += sin(age * 0.13f - i * 0.45f) * 0.45f * t * 2;
				y += Math.max(-1.6f, Math.min(1.2f, slope));
				z += 1.45f;
			}
			if (style == 0) { // Fuchs: buschig mit weisser Spitze
				tube(m, java.util.Arrays.copyOfRange(points, 0, 9), 12, dark(c, 0.8f), light(c, 0.12f), false);
				tube(m, java.util.Arrays.copyOfRange(points, 8, n), 12, 0xFFFFF4E4, 0xFFFFFFFF, false);
			} else if (style == 1) { // Teufel mit Spitze
				tube(m, points, 7, dark(c, 0.55f), c, false);
				float[] e = points[n - 1];
				float[] tip = v(e[0], e[1] - 1.6f, e[2] + 3.4f), l = v(e[0] - 2.3f, e[1] + 0.2f, e[2] - 0.4f), r = v(e[0] + 2.3f, e[1] + 0.2f, e[2] - 0.4f);
				float[] up = v(e[0], e[1] - 0.8f, e[2] + 0.2f), down = v(e[0], e[1] + 0.8f, e[2] + 0.4f);
				m.quad(l, up, tip, tip, c, false);
				m.quad(up, r, tip, tip, light(c, 0.15f), false);
				m.quad(l, down, tip, tip, dark(c, 0.6f), false);
				m.quad(down, r, tip, tip, dark(c, 0.7f), false);
			} else { // Katze
				tube(m, points, 9, c, c, false);
				ball(m, points[n - 1][0], points[n - 1][1], points[n - 1][2], 0.85f, 0.85f, 0.85f, light(c, 0.45f), false);
			}
		}
	}

	private static void halo(Mesh m, float age, boolean tallHat) {
		int c = color("halo.color");
		m.push();
		m.translate(0, -12 + sin(age * 0.1f) * 0.5f - (tallHat ? 8 : 0), 0);
		if (sel("halo.style", 0)) {
			torus(m, 4.8f, 0.55f, 0, 28, light(c, 0.35f), true);
			torus(m, 4.8f, 1.15f, 0, 28, glass(c, 0.28f), true);
		}
		if (sel("halo.style", 1)) {
			m.push();
			m.rotateY(age * -0.07f);
			m.rotateX(0.14f);
			torus(m, 6.8f, 0.3f, 0, 32, light(c, 0.3f), true);
			m.rotateX(-0.28f);
			torus(m, 5.6f, 0.3f, 0, 28, c, true);
			for (int i = 0; i < 4; i++) ball(m, cos(i * 1.5708f) * 5.6f, 0, sin(i * 1.5708f) * 5.6f, 0.65f, 0.65f, 0.65f, 0xFFFFFFFF, true);
			m.pop();
		}
		if (sel("halo.style", 2)) {
			m.push();
			m.rotateY(age * 0.05f);
			torus(m, 4.9f, 0.35f, 0, 28, c, true);
			for (int i = 0; i < 12; i++) {
				m.push();
				m.rotateY(i * TAU / 12);
				m.translate(0, i % 2 == 0 ? -2 : -1.3f, 4.9f);
				gem(m, 0.55f, i % 2 == 0 ? 4.4f : 3, light(c, i % 2 * 0.4f), true);
				m.pop();
			}
			m.pop();
		}
		m.pop();
	}

	// ---------------------------------------------------------------- Begleiter

	private static void pets(Mesh m, float age) {
		float[][] spots = {{11, -4, 1}, {-11, -4, 1}, {13, 7, 4}, {-13, 7, 4}, {11, 18, -1}, {-11, -13, 3}, {0, -18, 10}};
		int slot = 0;
		for (int type = 0; type < 7; type++) {
			if (!sel("pet.style", type)) continue;
			float[] p = spots[slot++];
			m.push();
			m.translate(p[0], p[1] + sin(age * 0.12f + type) * 1.3f, p[2]);
			m.rotateY(sin(age * 0.04f + type * 2) * 0.4f);
			pet(m, type, age);
			m.pop();
		}
	}

	/** grosse runde Augen mit Glanzpunkt, Blick nach -z */
	private static void eyes(Mesh m, float y, float z, float gap, int color) {
		for (int s = -1; s <= 1; s += 2) {
			ball(m, s * gap, y, z, 0.75f, 0.95f, 0.4f, color, false);
			ball(m, s * gap - 0.25f, y - 0.35f, z - 0.38f, 0.25f, 0.25f, 0.15f, 0xFFFFFFFF, true);
		}
	}

	private static void pet(Mesh m, int type, float age) {
		switch (type) {
			case 0 -> cat(m, age);
			case 1 -> { // Slime
				float squash = sin(age * 0.25f) * 0.35f;
				ball(m, 0, 0.3f, 0, 1.9f, 1.9f, 1.9f, 0xFF2FAE46, false);
				eyes(m, -0.6f - squash, -3.3f, 1.3f, 0xFF12301A);
				tube(m, new float[][]{{-0.9f, 1, -3.45f, 0.2f}, {0, 1.5f, -3.55f, 0.2f}, {0.9f, 1, -3.45f, 0.2f}}, 4, 0xFF12301A, 0xFF12301A, false);
				ball(m, 0, squash, 0, 3.7f + squash, 3.3f - squash, 3.7f + squash, glass(0x7CF06A, 0.5f), true);
				ball(m, -1.6f, -2.1f - squash, -2, 0.7f, 0.5f, 0.5f, glass(0xFFFFFF, 0.8f), true);
			}
			case 2 -> bee(m, age);
			case 3 -> ghost(m, age);
			case 4 -> dog(m, age);
			case 5 -> drone(m, age);
			default -> miniDragon(m, age);
		}
	}

	private static void cat(Mesh m, float age) {
		int fur = 0xFFE8943A, belly = 0xFFFFF1DC;
		ball(m, 0, 2.6f, 1.4f, 2.4f, 2.2f, 2.8f, fur, false);
		ball(m, 0, -1, -0.6f, 3.1f, 2.7f, 2.8f, fur, false);
		ball(m, 0, 0, -2.8f, 1.5f, 1, 0.9f, belly, false);
		eyes(m, -1.5f, -3.05f, 1.35f, 0xFF1E1A22);
		ball(m, 0, -0.35f, -3.65f, 0.4f, 0.3f, 0.3f, 0xFFFF7F9C, false);
		for (int s = -1; s <= 1; s += 2) {
			float[] a = v(s * 0.9f, -3.2f, -1.2f), b = v(s * 2.9f, -2.4f, -1), back = v(s * 1.8f, -2.9f, 0.6f), tip = v(s * 2.9f, -5.6f, -0.8f);
			m.quad(a, b, tip, tip, fur, false);
			m.quad(b, back, tip, tip, dark(fur, 0.8f), false);
			m.quad(back, a, tip, tip, dark(fur, 0.8f), false);
			m.quad(v(s * 1.45f, -3.25f, -1.35f), v(s * 2.55f, -2.85f, -1.25f), v(s * 2.6f, -4.6f, -1.05f), v(s * 2.6f, -4.6f, -1.05f), 0xFFFF9AAE, false);
			ball(m, s * 1.3f, 4.6f, 0.2f, 0.8f, 0.6f, 1, belly, false);
			for (int i = 0; i < 2; i++) tube(m, new float[][]{{s * 1.3f, -0.2f + i * 0.45f, -3.4f, 0.08f}, {s * 3.8f, -0.6f + i * 0.9f, -2.8f, 0.05f}}, 3, belly, belly, false);
		}
		float wag = sin(age * 0.2f) * 1.6f;
		tube(m, new float[][]{{0, 3.4f, 3.6f, 0.75f}, {wag * 0.3f, 2.6f, 5.4f, 0.7f}, {wag * 0.7f, 0.4f, 6.2f, 0.65f}, {wag, -1.8f, 5.8f, 0.55f}}, 8, fur, belly, false);
	}

	private static void bee(Mesh m, float age) {
		int yellow = 0xFFFFCB2E, black = 0xFF1E1A22;
		float[][] body = {{0, -3.6f}, {2, -3}, {3, -1.6f}, {3.2f, 0}, {3, 1.4f}, {2.4f, 2.8f}, {1.3f, 3.8f}, {0, 4.3f}};
		m.push();
		m.rotateX(1.5708f);
		for (int i = 0; i + 1 < body.length; i++) band(m, body[i], body[i + 1], 14, 1, i == 3 || i == 5 ? black : yellow, false);
		m.pop();
		eyes(m, -0.8f, -2.9f, 1.25f, black);
		float up = sin(age * 1.6f) * 0.55f;
		for (int s = -1; s <= 1; s += 2) {
			tube(m, new float[][]{{s * 0.8f, -2.2f, -2.4f, 0.18f}, {s * 1.5f, -4.4f, -3, 0.14f}}, 4, black, black, false);
			ball(m, s * 1.5f, -4.5f, -3, 0.45f, 0.45f, 0.45f, black, false);
			m.push();
			m.translate(s * 1.2f, -2.6f, 0);
			m.rotateZ(s * (-0.45f - up));
			ball(m, s * 2.6f, 0, 0.4f, 2.8f, 0.14f, 1.8f, glass(0xDDF4FF, 0.6f), true);
			m.pop();
		}
		tube(m, new float[][]{{0, 0, 4.1f, 0.5f}, {0, 0.2f, 5.6f, 0.02f}}, 5, black, black, false);
	}

	private static void ghost(Mesh m, float age) {
		int white = glass(0xEEF3FF, 0.88f);
		lathe(m, new float[][]{{3.5f, 1.6f}, {3.2f, -0.6f}, {2.9f, -2.2f}, {2, -3.5f}, {0, -4}}, 16, 1, white, true);
		for (int i = 0; i < 16; i++) {
			float a = i * TAU / 16, b = (i + 1) * TAU / 16, mid = (a + b) / 2;
			float drop = 3.6f + sin(age * 0.25f + i * 1.6f) * 0.8f + (i % 2) * 1.2f;
			m.quad(v(cos(a) * 3.5f, 1.6f, sin(a) * 3.5f), v(cos(b) * 3.5f, 1.6f, sin(b) * 3.5f),
				v(cos(mid) * 3.6f, drop, sin(mid) * 3.6f), v(cos(mid) * 3.6f, drop, sin(mid) * 3.6f), white, true);
		}
		eyes(m, -1.3f, -3, 1.2f, 0xFF232038);
		ball(m, 0, 0.6f, -3.3f, 0.6f, 0.85f, 0.3f, 0xFF232038, false);
		for (int s = -1; s <= 1; s += 2) {
			ball(m, s * 2.2f, 0, -2.6f, 0.7f, 0.4f, 0.3f, 0xFFFF9EC4, true);
			ball(m, s * 3.8f, 0.4f + sin(age * 0.2f + s) * 0.4f, -0.6f, 1.1f, 0.75f, 0.75f, white, true);
		}
	}

	private static void dog(Mesh m, float age) {
		int fur = 0xFFD6A668, muzzle = 0xFFFBEBCB, ear = 0xFF8A5530;
		ball(m, 0, 2.8f, 1.4f, 2.5f, 2.2f, 2.9f, fur, false);
		ball(m, 0, -0.8f, -0.6f, 3, 2.8f, 2.7f, fur, false);
		ball(m, 0, 0.4f, -2.9f, 1.8f, 1.3f, 1.5f, muzzle, false);
		ball(m, 0, -0.1f, -4.3f, 0.75f, 0.55f, 0.45f, 0xFF1E1A22, false);
		ball(m, 0, 1.7f + sin(age * 0.5f) * 0.2f, -3.7f, 0.6f, 0.35f, 0.8f, 0xFFFF6F91, false);
		eyes(m, -1.5f, -3, 1.3f, 0xFF1E1A22);
		for (int s = -1; s <= 1; s += 2) {
			float flop = sin(age * 0.2f) * 0.25f;
			tube(m, new float[][]{{s * 2.2f, -3, -0.4f, 0.7f}, {s * 3.6f, -2 - flop, -0.6f, 1.15f}, {s * 3.7f, 0.8f - flop, -0.8f, 0.3f}}, 8, ear, ear, false);
			ball(m, s * 1.4f, 4.8f, 0, 0.85f, 0.65f, 1.05f, muzzle, false);
		}
		torus(m, 1.9f, 0.45f, 1.6f, 14, 0xFFE0394B, false);
		ball(m, 0, 2.2f, -2.1f, 0.6f, 0.6f, 0.4f, GOLD, true);
		float wag = sin(age * 0.7f) * 1.8f;
		tube(m, new float[][]{{0, 2.6f, 4, 0.7f}, {wag * 0.4f, 1, 5.4f, 0.55f}, {wag, -0.8f, 5.8f, 0.25f}}, 7, fur, muzzle, false);
	}

	private static void drone(Mesh m, float age) {
		int shell = 0xFFE9EDF4, coal = 0xFF2B303B, cyan = 0xFF35E0FF;
		lathe(m, new float[][]{{0, 2.4f}, {2.6f, 1.8f}, {3.9f, 0.3f}, {3.4f, -1}, {2, -2.2f}, {0, -2.6f}}, 16, 1, shell, false);
		torus(m, 3.85f, 0.32f, 0.3f, 18, cyan, true);
		ball(m, 0, -0.5f, -3, 1.6f, 1.3f, 0.9f, coal, false);
		ball(m, 0, -0.5f, -3.75f, 0.75f, 0.75f, 0.35f, cyan, true);
		for (int s = -1; s <= 1; s += 2) {
			tube(m, new float[][]{{s * 3, -0.6f, 0, 0.5f}, {s * 6, -1.8f, 0, 0.35f}}, 6, coal, coal, false);
			m.push();
			m.translate(s * 6, -2.4f, 0);
			torus(m, 2.6f, 0.25f, 0, 16, coal, false);
			m.rotateY(age * 1.3f * s);
			ball(m, 0, 0, 0, 2.4f, 0.12f, 0.45f, glass(0xFFFFFF, 0.75f), true);
			ball(m, 0, 0, 0, 0.45f, 0.45f, 0.45f, shell, false);
			m.pop();
		}
		ball(m, 0, 3, 0, 0.6f, 0.5f, 0.6f, 0xFFFF4040, true);
		lathe(m, new float[][]{{1.6f + sin(age * 0.3f) * 0.3f, 6}, {0.4f, 3.2f}}, 10, 1, glass(0x35E0FF, 0.3f), true);
	}

	private static void miniDragon(Mesh m, float age) {
		int skin = 0xFF8B3FD0, belly = 0xFFE7C4FF, horn = 0xFFF2E6C8;
		ball(m, 0, 1.6f, 0.6f, 2.4f, 2.3f, 2.8f, skin, false);
		ball(m, 0, 2.3f, -0.7f, 1.6f, 1.6f, 1.8f, belly, false);
		ball(m, 0, -2.6f, -2, 2.6f, 2.3f, 2.4f, skin, false);
		ball(m, 0, -1.7f, -4.2f, 1.5f, 1.05f, 1.5f, skin, false);
		eyes(m, -3.2f, -4.1f, 1.15f, 0xFF2A1140);
		for (int s = -1; s <= 1; s += 2) {
			ball(m, s * 0.55f, -2.05f, -5.55f, 0.2f, 0.2f, 0.2f, 0xFF2A1140, false);
			tube(m, new float[][]{{s * 1.3f, -4.4f, -1.4f, 0.6f}, {s * 2, -6, -0.4f, 0.35f}, {s * 2.2f, -7, 0.9f, 0.03f}}, 6, horn, horn, false);
			m.push();
			m.translate(s * 1.8f, 0.2f, 1);
			m.rotateZ(s * sin(age * 0.45f) * 0.55f);
			float[][] rim = {{s * 1, -3.4f}, {s * 4.5f, -5}, {s * 8, -3.4f}, {s * 6, -1.6f}, {s * 5.6f, 0.4f}, {s * 3.4f, -0.3f}, {s * 2.4f, 1.6f}, {0, 0.6f}};
			fan(m, new float[]{s * 2, -1.4f}, rim, 0, glass(0xC88BFF, 0.9f), glass(0xA35BE8, 0.9f), false);
			tube(m, new float[][]{{0, 0, -0.1f, 0.45f}, {s * 4.5f, -5, -0.1f, 0.35f}, {s * 8, -3.4f, -0.1f, 0.08f}}, 5, skin, dark(skin, 0.7f), false);
			m.pop();
			ball(m, s * 1.6f, 3.9f, -0.6f, 0.75f, 0.75f, 1, skin, false);
		}
		float wag = sin(age * 0.2f) * 1.5f;
		tube(m, new float[][]{{0, 2.4f, 2.8f, 1.4f}, {wag * 0.3f, 3.2f, 5, 0.95f}, {wag * 0.7f, 2.6f, 7, 0.6f}, {wag, 1, 8.4f, 0.2f}}, 8, skin, dark(skin, 0.75f), false);
		for (int i = 0; i < 4; i++) {
			m.push();
			m.translate(0, -0.6f + i * 0.7f - (i == 0 ? 0.6f : 0), 1 + i * 1.3f);
			gem(m, 0.45f, 2, belly, false);
			m.pop();
		}
	}

	// ---------------------------------------------------------------- Aura und mehr

	private static void aura(Mesh m, float age) {
		int c = color("aura.color");
		if (sel("aura.style", 0)) { // Kugeln mit Schweif
			for (int i = 0; i < 5; i++) {
				for (int j = 0; j < 7; j++) {
					float a = age * 0.08f + i * TAU / 5 - j * 0.11f;
					float x = cos(a) * 13, y = 9 + sin(age * 0.1f + i - j * 0.14f) * 5, z = sin(a) * 13;
					if (j == 0) {
						ball(m, x, y, z, 0.8f, 0.8f, 0.8f, light(c, 0.7f), true);
						ball(m, x, y, z, 1.5f, 1.5f, 1.5f, glass(c, 0.35f), true);
					} else {
						m.cube(x, y, z, 1.1f - j * 0.13f, glass(c, 0.8f - j * 0.1f));
					}
				}
			}
		}
		if (sel("aura.style", 1)) { // Ringe
			for (int i = 0; i < 2; i++) {
				float y = 11 + sin(age * 0.07f + i * 3.14f) * 12;
				torus(m, 11, 0.35f, y, 30, light(c, 0.25f + i * 0.25f), true);
				torus(m, 11, 0.9f, y, 30, glass(c, 0.22f), true);
			}
		}
		if (sel("aura.style", 2)) { // Kristalle
			for (int i = 0; i < 6; i++) {
				float a = -age * 0.05f + i * TAU / 6;
				m.push();
				m.translate(cos(a) * 14, 3 + (i % 3) * 7 + sin(age * 0.1f + i) * 1.5f, sin(a) * 14);
				m.rotateY(age * 0.1f + i);
				gem(m, 1.3f, 5.6f, glass(light(c, i % 2 * 0.35f), 0.85f), true);
				gem(m, 0.5f, 3.6f, 0xFFFFFFFF, true);
				m.pop();
			}
		}
		if (sel("aura.style", 3)) { // aufsteigende Funken
			for (int i = 0; i < 20; i++) {
				float t = (age * 0.015f + i * 0.05f) % 1f;
				float a = i * 2.4f + t * 2, rad = 7 + i % 3 * 2;
				m.push();
				m.translate(cos(a) * rad, 24 - t * 34, sin(a) * rad);
				gem(m, 0.6f * (1 - t) + 0.1f, 3 * (1 - t) + 0.4f, glass(light(c, i % 3 * 0.25f), 1 - t * 0.7f), true);
				m.pop();
			}
		}
	}

	private static void energy(Mesh m, float age) {
		int c = color("aura.color");
		if (sel("aura.style", 4)) { // Blitze
			java.util.Random r = new java.util.Random((long) (age / 2));
			for (int bolt = 0; bolt < 4; bolt++) {
				float a = r.nextFloat() * TAU, x = cos(a) * 10, z = sin(a) * 10, y = r.nextFloat() * 22 - 6;
				for (int i = 0; i < 4; i++) {
					float nx = x + r.nextFloat() * 5 - 2.5f, ny = y + 3, nz = z + r.nextFloat() * 5 - 2.5f;
					Effects.line(m, x, y, z, nx, ny, nz, 0.22f, 0xFFFFFFFF);
					Effects.line(m, x, y, z, nx, ny, nz, 0.65f, glass(c, 0.45f));
					x = nx;
					y = ny;
					z = nz;
				}
			}
		}
		if (sel("aura.style", 5)) { // Galaxie
			for (int i = 0; i < 60; i++) {
				float t = i / 60f, a = t * 11 + age * 0.05f + (i % 2) * 3.14f, rad = 8 + t * 11;
				m.push();
				m.translate(cos(a) * rad, 10 + sin(a + i) * 1.2f + cos(a) * 5, sin(a) * rad);
				gem(m, i % 7 == 0 ? 0.8f : 0.4f, i % 7 == 0 ? 2.2f : 1, glass(i % 3 == 0 ? 0xFFFFFF : c, 1 - t * 0.55f), true);
				m.pop();
			}
		}
	}

	private static void headwear(Mesh m, float age) {
		int c = color("headwear.color");
		if (sel("headwear.style", 0)) { // Cowboyhut mit hochgebogener Krempe
			int leather = 0xFF8A5530;
			for (int i = 0; i < 24; i++) {
				float a = i * TAU / 24, b = (i + 1) * TAU / 24;
				float ya = -8.7f - (float) Math.pow(Math.abs(cos(a)), 3) * 2.2f, yb = -8.7f - (float) Math.pow(Math.abs(cos(b)), 3) * 2.2f;
				m.quad(v(cos(a) * 4, -8.8f, sin(a) * 4), v(cos(b) * 4, -8.8f, sin(b) * 4), v(cos(b) * 7.8f, yb, sin(b) * 7), v(cos(a) * 7.8f, ya, sin(a) * 7), leather, false);
			}
			lathe(m, new float[][]{{4.3f, -8.6f}, {3.9f, -11}, {3.7f, -12.8f}, {2.6f, -13.3f}, {0, -12.4f}}, 18, 0.95f, dark(leather, 0.92f), false);
			torus(m, 4.2f, 0.42f, -9.5f, 18, c, false);
			ball(m, 0, -9.5f, -4.45f, 0.75f, 0.75f, 0.35f, GOLD, false);
		}
		if (sel("headwear.style", 1)) { // Kochmuetze
			lathe(m, new float[][]{{4.2f, -8.5f}, {4, -11}}, 18, 1, 0xFFF4F4F8, false);
			lathe(m, new float[][]{{4, -11}, {5.4f, -12.6f}, {5.6f, -14}, {4.4f, -15.4f}, {2, -16}, {0, -16}}, 18, 1, 0xFFFFFFFF, false);
			for (int i = 0; i < 6; i++) ball(m, cos(i * TAU / 6) * 3.6f, -13.8f, sin(i * TAU / 6) * 3.6f, 2.3f, 2, 2.3f, 0xFFFAFAFD, false);
			torus(m, 4.25f, 0.3f, -9, 18, c, false);
		}
		if (sel("headwear.style", 2)) { // Propellermuetze
			for (int k = 0; k < 6; k++) {
				m.push();
				m.rotateY(k * TAU / 6);
				float[][] dome = {{4.6f, -8.5f}, {4.1f, -10.2f}, {2.5f, -11.3f}, {0, -11.7f}};
				for (int i = 0; i + 1 < dome.length; i++) {
					float h = TAU / 12;
					m.quad(v(-sin(h) * dome[i][0], dome[i][1], cos(h) * dome[i][0]), v(sin(h) * dome[i][0], dome[i][1], cos(h) * dome[i][0]),
						v(sin(h) * dome[i + 1][0], dome[i + 1][1], cos(h) * dome[i + 1][0]), v(-sin(h) * dome[i + 1][0], dome[i + 1][1], cos(h) * dome[i + 1][0]),
						k % 2 == 0 ? c : 0xFF3B82F6, false);
				}
				m.pop();
			}
			tube(m, new float[][]{{0, -11.5f, 0, 0.35f}, {0, -13, 0, 0.3f}}, 6, GREY, GREY, false);
			m.push();
			m.translate(0, -13.2f, 0);
			m.rotateY(age * 0.6f);
			ball(m, -2.7f, 0, 0, 2.7f, 0.18f, 0.9f, RED, false);
			ball(m, 2.7f, 0, 0, 2.7f, 0.18f, 0.9f, GOLD, false);
			ball(m, 0, 0, 0, 0.65f, 0.65f, 0.65f, 0xFF3B82F6, false);
			m.pop();
		}
		for (int s = -1; s <= 1; s += 2) {
			if (sel("headwear.style", 3)) { // Fuehler
				float w = sin(age * 0.2f + s) * 0.9f;
				tube(m, new float[][]{{s * 1.6f, -8, 0, 0.3f}, {s * 2, -10.5f, 0, 0.24f}, {s * 2.8f + w * 0.5f, -12.4f, 0, 0.2f}, {s * 3.4f + w, -13.4f, 0, 0.18f}},
					5, 0xFF25232C, 0xFF25232C, false);
				ball(m, s * 3.4f + w, -14, 0, 1.1f, 1.1f, 1.1f, light(c, 0.35f), true);
				ball(m, s * 3.4f + w, -14, 0, 1.8f, 1.8f, 1.8f, glass(c, 0.3f), true);
			}
		}
		if (sel("headwear.style", 4)) { // Blumenkranz
			torus(m, 4.8f, 0.45f, -8.3f, 24, 0xFF2F7D3A, false);
			for (int i = 0; i < 16; i++) {
				float a = i * TAU / 16;
				m.push();
				m.translate(cos(a) * 5, -8.6f, sin(a) * 5);
				m.rotateY((float) Math.atan2(cos(a), sin(a)));
				if (i % 2 == 0) {
					int petal = i % 4 == 0 ? c : 0xFFFFF4FA;
					for (int p = 0; p < 5; p++) ball(m, cos(p * TAU / 5) * 0.75f, sin(p * TAU / 5) * 0.75f - 0.3f, 0.35f, 0.6f, 0.6f, 0.3f, petal, false);
					ball(m, 0, -0.3f, 0.65f, 0.45f, 0.45f, 0.3f, 0xFFFFD23F, true);
				} else {
					feather(m, v(-1.1f, 0.2f, 0.4f), v(1.2f, -0.9f, 0.6f), 1.2f, 0xFF3FA34D, 0xFF7CE08A, false);
				}
				m.pop();
			}
		}
		if (sel("headwear.style", 5)) { // Irokese
			for (int i = 0; i < 9; i++) {
				float t = i / 8f, z = -4 + t * 8, h = 3 + sin(t * 3.14f) * 2.6f;
				tube(m, new float[][]{{0, -8, z, 0.85f}, {0, -8 - h * 0.6f, z + 0.3f, 0.6f}, {0, -8 - h, z + 1.2f, 0.03f}}, 6, dark(c, 0.65f), light(c, 0.3f), false);
			}
		}
	}

	private static void scarf(Mesh m, float age) {
		int c = color("scarf.color");
		for (int i = 0; i < 2; i++) {
			float y = 0.2f + i * 1.1f, r = 0.75f;
			tube(m, new float[][]{{-4.1f, y, -2.3f, r}, {0, y + 0.5f, -2.7f, r}, {4.1f, y, -2.3f, r}, {4.4f, y - 0.3f, 0, r},
				{4.1f, y - 0.4f, 2.3f, r}, {0, y - 0.2f, 2.6f, r}, {-4.1f, y - 0.4f, 2.3f, r}, {-4.4f, y - 0.3f, 0, r}, {-4.1f, y, -2.3f, r}},
				7, i == 0 ? c : dark(c, 0.85f), i == 0 ? c : dark(c, 0.85f), false);
		}
		float y = 1, z = 3;
		for (int i = 0; i < 8; i++) {
			float wave = sin(age * 0.18f - i * 0.7f);
			float ny = y + 1.35f - wave * 0.35f, nz = z + 0.55f + wave * 0.45f, x = 1.8f + sin(age * 0.11f - i * 0.5f) * i * 0.12f;
			m.quad(v(x - 1.5f, y, z), v(x + 1.5f, y, z), v(x + 1.55f, ny, nz), v(x - 1.45f, ny, nz), i % 3 == 2 ? light(c, 0.6f) : c, false);
			y = ny;
			z = nz;
		}
		for (int i = 0; i < 6; i++) {
			float x = 0.5f + i * 0.55f;
			tube(m, new float[][]{{x, y, z, 0.16f}, {x, y + 1.5f, z + 0.3f, 0.1f}}, 3, light(c, 0.3f), c, false);
		}
	}

	private static void chest(Mesh m) {
		int c = color("chest.color");
		if (sel("chest.style", 0)) { // Krawatte
			m.quad(v(-0.9f, 0.2f, -2.45f), v(0.9f, 0.2f, -2.45f), v(0.5f, 1.8f, -2.55f), v(-0.5f, 1.8f, -2.55f), dark(c, 0.8f), false);
			m.quad(v(-0.5f, 1.7f, -2.4f), v(0.5f, 1.7f, -2.4f), v(1.2f, 7.2f, -2.45f), v(-1.2f, 7.2f, -2.45f), c, false);
			m.quad(v(-1.2f, 7.2f, -2.45f), v(1.2f, 7.2f, -2.45f), v(0, 8.8f, -2.45f), v(0, 8.8f, -2.45f), c, false);
			for (int i = 0; i < 3; i++) m.quad(v(-0.8f, 3 + i * 1.5f, -2.52f), v(0.8f, 2.4f + i * 1.5f, -2.52f), v(0.85f, 2.8f + i * 1.5f, -2.52f), v(-0.85f, 3.4f + i * 1.5f, -2.52f), light(c, 0.5f), false);
		}
		for (int s = -1; s <= 1; s += 2) {
			if (sel("chest.style", 1)) { // Fliege
				m.quad(v(0, 0.9f, -2.7f), v(s * 2.8f, -0.1f, -2.5f), v(s * 2.4f, 1.2f, -2.9f), v(s * 2.8f, 2.4f, -2.5f), c, false);
				m.quad(v(0, 0.9f, -2.7f), v(s * 2.8f, 2.4f, -2.5f), v(0, 1.7f, -2.7f), v(0, 1.7f, -2.7f), dark(c, 0.8f), false);
			}
		}
		if (sel("chest.style", 1)) ball(m, 0, 1.2f, -2.85f, 0.65f, 0.75f, 0.45f, dark(c, 0.65f), false);
		if (sel("chest.style", 2)) { // Kette
			for (int i = 0; i <= 18; i++) {
				float t = i / 18f, x = -3.4f + t * 6.8f;
				ball(m, x, 0.2f + sin(t * 3.14159f) * 4.4f, -2.35f, 0.38f, 0.38f, 0.3f, i % 2 == 0 ? GOLD : light(GOLD, 0.35f), false);
			}
			hoop(m, 0, 5.6f, -2.55f, 1.15f, 1.15f, 0.3f, GOLD);
			m.push();
			m.translate(0, 5.6f, -2.55f);
			gem(m, 0.7f, 1.9f, light(c, 0.2f), true);
			m.pop();
		}
		if (sel("chest.style", 3)) { // Orden
			m.quad(v(1.1f, 1.6f, -2.4f), v(2.1f, 1.6f, -2.4f), v(2.6f, 3.8f, -2.45f), v(1.6f, 3.8f, -2.45f), c, false);
			m.quad(v(2.1f, 1.6f, -2.42f), v(3.1f, 1.6f, -2.42f), v(2.6f, 3.8f, -2.47f), v(1.6f, 3.8f, -2.47f), 0xFFF4F4F8, false);
			float[][] star = new float[11][];
			for (int i = 0; i <= 10; i++) {
				float a = i * TAU / 10 - 1.5708f, r = i % 2 == 0 ? 1.45f : 0.62f;
				star[i] = new float[]{2.1f + cos(a) * r, 4.9f + sin(a) * r};
			}
			fan(m, new float[]{2.1f, 4.9f}, star, -2.6f, light(GOLD, 0.35f), GOLD, false);
		}
		if (sel("chest.style", 4)) { // Guertel
			m.box(-4.2f, 10.2f, -2.3f, 4.2f, 11.6f, 2.3f, c);
			for (int i = -3; i <= 3; i++) {
				if (i != 0) ball(m, i * 1.15f, 10.9f, -2.35f, 0.3f, 0.3f, 0.2f, light(GOLD, 0.3f), false);
			}
			hoop(m, 0, 10.9f, -2.5f, 1.15f, 0.95f, 0.3f, GOLD);
		}
	}

	private static void shoulders(Mesh m) {
		int c = color("shoulders.color");
		for (int s = -1; s <= 1; s += 2) {
			m.push();
			m.translate(s * 6, -0.2f, 0);
			m.rotateZ(s * 0.18f);
			if (sel("shoulders.style", 0)) { // gewoelbte Platten
				for (int i = 0; i < 3; i++) {
					m.push();
					m.translate(s * i * 0.55f, i * 0.9f, 0);
					float r = 3.3f - i * 0.25f;
					lathe(m, new float[][]{{r, 0.6f}, {r * 0.85f, -0.8f}, {r * 0.5f, -1.7f}, {0, -2}}, 14, 0.95f, i == 0 ? c : dark(c, 1 - i * 0.14f), false);
					torus(m, r, 0.2f, 0.6f, 14, light(c, 0.45f), false);
					m.pop();
				}
			}
			if (sel("shoulders.style", 1)) { // Stacheln
				lathe(m, new float[][]{{3, 0.5f}, {2.4f, -0.9f}, {0, -1.5f}}, 12, 0.95f, 0xFF3A404C, false);
				for (int i = -1; i <= 1; i++) {
					float x = i * 1.5f;
					tube(m, new float[][]{{x, -1, 0, 0.75f}, {x + s * 0.5f, -3, 0, 0.42f}, {x + s * 1.3f, -4.8f + Math.abs(i), 0, 0.02f}}, 7, 0xFF8C919C, c, false);
				}
			}
			if (sel("shoulders.style", 2)) { // Laternen
				lathe(m, new float[][]{{0, -1.6f}, {1.5f, -1.8f}, {1.2f, -2.4f}}, 8, 1, 0xFF25232C, false);
				lathe(m, new float[][]{{1.1f, -2.4f}, {1.5f, -3.6f}, {1.1f, -4.8f}}, 8, 1, glass(c, 0.55f), true);
				ball(m, 0, -3.6f, 0, 0.7f, 0.95f, 0.7f, light(c, 0.65f), true);
				lathe(m, new float[][]{{1.2f, -4.8f}, {1.6f, -5.1f}, {0, -6.3f}}, 8, 1, 0xFF25232C, false);
				hoop(m, 0, -6.7f, 0, 0.55f, 0.55f, 0.16f, GOLD);
			}
			m.pop();
		}
	}

	private static void swords(Mesh m, float age) {
		int c = color("swords.color");
		int count = 2 + ("swords.count".equals(onlyKey) ? onlyIndex : Modules.group("swords.count").index()) * 2;
		for (int i = 0; i < count; i++) {
			m.push();
			m.rotateY(age * 0.06f + i * TAU / count);
			m.translate(0, 8 + sin(age * 0.1f + i * 2) * 2, 14);
			// Klinge mit Rautenquerschnitt, Spitze unten
			float[] tip = v(0, 9, 0), l = v(-1.15f, 6, 0), r = v(1.15f, 6, 0), l2 = v(-0.95f, -3, 0), r2 = v(0.95f, -3, 0);
			for (int side = -1; side <= 1; side += 2) {
				float[] ridge = v(0, 6, side * 0.45f), ridge2 = v(0, -3, side * 0.45f);
				m.quad(l, ridge, ridge2, l2, light(c, 0.75f), true);
				m.quad(ridge, r, r2, ridge2, light(c, 0.35f), true);
				m.quad(l, tip, ridge, ridge, light(c, 0.75f), true);
				m.quad(ridge, tip, r, r, light(c, 0.35f), true);
			}
			tube(m, new float[][]{{-2.8f, -2.6f, 0, 0.2f}, {-1.4f, -3.5f, 0, 0.55f}, {0, -3.4f, 0, 0.75f}, {1.4f, -3.5f, 0, 0.55f}, {2.8f, -2.6f, 0, 0.2f}}, 6, GOLD, GOLD, false);
			tube(m, new float[][]{{0, -3.5f, 0, 0.45f}, {0, -6.5f, 0, 0.42f}}, 6, 0xFF3A2418, 0xFF3A2418, false);
			ball(m, 0, -7.1f, 0, 0.8f, 0.8f, 0.8f, c, true);
			ball(m, 0, -3.4f, -0.8f, 0.5f, 0.5f, 0.25f, c, true);
			tube(m, new float[][]{{0, 9, 0, 0.1f}, {0, 3, 0, 1.5f}, {0, -3, 0, 0.3f}}, 6, glass(c, 0.18f), glass(c, 0.18f), true);
			m.pop();
		}
	}

	private static void ground(Mesh m, float age) {
		int c = color("ground.color");
		for (int style = 0; style < 3; style++) {
			if (!sel("ground.style", style)) continue;
			m.push();
			m.translate(0, 23.6f, 0);
			m.rotateY(age * (style == 1 ? -0.04f : 0.03f));
			if (style == 0) { // Runenkreis
				torus(m, 13.6f, 0.25f, 0, 36, light(c, 0.3f), true);
				torus(m, 10.8f, 0.2f, 0, 32, c, true);
				for (int i = 0; i < 12; i++) {
					m.push();
					m.rotateY(i * TAU / 12);
					m.translate(0, -0.1f, 12.2f);
					float[] a = v(-0.8f, 0, 0), b = v(0, 0, 0.9f), d = v(0.8f, 0, 0), e = v(0, 0, -0.9f);
					if (i % 2 == 0) m.quad(a, b, d, e, c, true);
					else {
						Effects.line(m, -0.7f, 0, -0.8f, 0.7f, 0, 0.8f, 0.16f, c);
						Effects.line(m, 0.7f, 0, -0.8f, -0.1f, 0, 0, 0.16f, c);
					}
					m.pop();
				}
			} else if (style == 1) { // Stern
				for (int i = 0; i < 5; i++) {
					float a = i * TAU / 5, b = (i + 2) * TAU / 5;
					tube(m, new float[][]{{cos(a) * 12, 0, sin(a) * 12, 0.3f}, {cos(b) * 12, 0, sin(b) * 12, 0.3f}}, 4, light(c, 0.3f), light(c, 0.3f), true);
					ball(m, cos(a) * 12, -0.2f, sin(a) * 12, 0.9f, 0.6f, 0.9f, 0xFFFFFFFF, true);
				}
				torus(m, 12, 0.25f, 0, 36, c, true);
			} else { // Lichtsaeulen
				for (int i = 0; i < 6; i++) {
					float a = i * TAU / 6, h = 5 + sin(age * 0.15f + i) * 2.5f;
					m.push();
					m.translate(cos(a) * 12, 0, sin(a) * 12);
					lathe(m, new float[][]{{1.1f, 0}, {0.25f, -h}}, 8, 1, glass(c, 0.55f), true);
					m.translate(0, -h - 1.2f, 0);
					gem(m, 0.7f, 2, light(c, 0.5f), true);
					m.pop();
				}
			}
			m.pop();
		}
	}
}
