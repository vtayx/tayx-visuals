package de.tayx.visuals.model;

import de.tayx.visuals.Modules;

import java.util.function.Predicate;

/** Geometrie aller Cosmetics. head/body folgen dem Koerperteil, root bleibt am Spieler. */
public class Models {
	private static final int BLACK = 0xFF141418, WHITE = 0xFFF2F2F5, GOLD = 0xFFE8C040, RED = 0xFFD8323F,
		BROWN = 0xFF7A4B2A, GREY = 0xFF8C919C;

	public static void build(Predicate<String> show, float age, Mesh head, Mesh body, Mesh root) {
		if (show.test("wings")) wings(body, age);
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

	private static boolean sel(String key, int index) {
		return Modules.group(key).selected(index);
	}

	private static int color(String key) {
		return Modules.group(key).argb();
	}

	private static float sin(float v) {
		return (float) Math.sin(v);
	}

	private static void wings(Mesh m, float age) {
		int color = color("wings.color");
		float speed = new float[]{0.08f, 0.15f, 0.3f}[Modules.group("wings.speed").index()];
		float size = new float[]{0.95f, 1.3f, 1.7f}[Modules.group("wings.size").index()];
		for (int style = 0; style < 8; style++) {
			if (!sel("wings.style", style)) continue;
			for (int side = -1; side <= 1; side += 2) {
				m.push();
				m.translate(side, 3 + (style == 4 ? 1 : 0), 2.3f + style * 0.25f);
				m.rotateY(-side * (0.25f + 0.35f * sin(age * speed)));
				wing(m, style, side, size, color);
				m.pop();
			}
		}
	}

	private static void wing(Mesh m, int style, int s, float k, int color) {
		if (style == 0) { // Engel: Federn
			for (int i = 0; i < 8; i++) {
				float x = s * i * 1.8f * k, w = s * 1.8f * k, top = (-i * 1.1f + Math.max(0, i - 5) * 2f) * k;
				float len = (i < 4 ? 6 + i * 1.7f : 12 - (i - 4) * 1.8f) * k;
				m.box(x, top, 0, x + w, top + 2 * k, 0.9f, color);
				m.box(x + s * 0.1f, top + 2 * k, 0.15f, x + w * 0.92f, top + len * 0.65f, 0.7f, Mesh.shade(color, 0.9f));
				m.box(x + s * 0.3f, top + len * 0.65f, 0.25f, x + w * 0.75f, top + len, 0.6f, Mesh.shade(color, 0.75f));
			}
		} else if (style == 1) { // Daemon: Knochen und Haut
			for (int i = 0; i < 7; i++) {
				float x = s * i * 2.1f * k, top = (i < 4 ? -i * 1.8f : -5.4f + (i - 3) * 1.6f) * k;
				float len = (i % 2 == 0 ? 11 : 7.5f) * k;
				m.box(x, top, 0, x + s * 2.1f * k, top + 1.4f * k, 1f, Mesh.shade(color, 0.55f));
				m.box(x, top + 1.4f * k, 0.3f, x + s * 2.1f * k, top + len, 0.55f, color);
				if (i % 2 == 0) m.box(x, top, 0.1f, x + s * 0.6f * k, top + len + k, 0.9f, Mesh.shade(color, 0.45f));
			}
			m.box(s * 8.4f * k, -7.5f * k, 0, s * 9.2f * k, -5 * k, 0.8f, WHITE);
		} else if (style == 2) { // Schmetterling
			float[][] parts = {{0, -6, 4, 2}, {3, -9, 8, 1}, {7, -10, 12, -1}, {0, 2, 4, 8}, {3, 3, 8, 11}};
			for (float[] p : parts) {
				m.box(s * p[0] * k, p[1] * k, 0, s * p[2] * k, p[3] * k, 0.5f, color);
				m.glow(s * (p[0] + 1) * k, (p[1] + 1) * k, -0.1f, s * (p[2] - 1) * k, (p[3] - 1) * k, 0.6f, Mesh.shade(color, 1.35f));
			}
			m.box(s * 9 * k, -7 * k, -0.2f, s * 11 * k, -5 * k, 0.7f, BLACK);
		} else if (style == 3) { // Kristall
			for (int i = 0; i < 5; i++) {
				m.push();
				m.translate(s * (2 + i * 0.6f) * k, (i - 1) * 1.2f * k, 0);
				m.rotateZ(s * (-0.9f + i * 0.42f));
				float len = (13 - i * 1.6f) * k;
				m.glow(s * 2 * k, -0.7f, -0.2f, s * len, 0.7f, 0.9f, Mesh.shade(color, 1.2f - i * 0.1f));
				m.glow(s * len, -0.35f, 0, s * (len + 1.5f), 0.35f, 0.7f, WHITE);
				m.pop();
			}
		} else if (style == 4) { // Fee
			for (int i = 0; i < 2; i++) {
				m.push();
				m.rotateZ(s * (i == 0 ? -0.55f : 0.55f));
				float len = (i == 0 ? 11 : 8) * k;
				m.glow(0, -0.3f, 0, s * len, 0.3f, 0.4f, WHITE);
				m.glow(s * 2 * k, -1.8f * k, 0.1f, s * (len - 1), 1.8f * k, 0.3f, Mesh.shade(color, 1.3f));
				m.pop();
			}
		} else if (style == 5) { // Phoenix: Flammenfedern
			float age = (System.currentTimeMillis() % 100000) / 50f;
			for (int i = 0; i < 9; i++) {
				float x = s * i * 1.7f * k, top = (-i * 1.5f + Math.max(0, i - 5) * 2.2f) * k;
				float len = (7 + (i < 6 ? i : 10 - i) * 1.4f + sin(age * 0.4f + i) * 1.2f) * k;
				m.glow(x, top, 0, x + s * 1.7f * k, top + 2 * k, 1, 0xFFFFE45C);
				m.glow(x + s * 0.2f, top + 2 * k, 0.2f, x + s * 1.5f * k, top + len * 0.6f, 0.75f, 0xFFFF8A1F);
				m.glow(x + s * 0.45f, top + len * 0.6f, 0.3f, x + s * 1.2f * k, top + len, 0.65f, Effects.alpha(0xD8321F, 0.85f));
				float spark = (age * 0.03f + i * 0.37f) % 1f;
				m.cube(x, top + len + spark * 7, 0.5f, (1 - spark) * 1.2f, Effects.alpha(0xFFB02E, 1 - spark));
			}
		} else if (style == 6) { // Mecha
			m.box(s * 0.2f, -2, 0, s * 4 * k, 2, 1.8f, 0xFF3A404C);
			m.glow(s * 1.2f, -0.8f, 1.8f, s * 2.8f, 0.8f, 2.1f, color);
			for (int i = 0; i < 4; i++) {
				m.push();
				m.translate(s * 3.5f * k, 0, 0.2f + i * 0.2f);
				m.rotateZ(s * (-0.75f + i * 0.45f));
				float len = (14 - i * 2) * k;
				m.box(0, -1.1f, 0, s * len, 1.1f, 0.8f, 0xFF8C919C);
				m.box(s * len * 0.15f, 1.1f, 0.1f, s * len * 0.85f, 2.3f, 0.7f, 0xFF3A404C);
				m.glow(s * len * 0.2f, -0.25f, -0.1f, s * (len + 1.2f), 0.25f, 0.9f, color);
				m.pop();
			}
		} else { // Neon-Klingen, schwebend
			float age = (System.currentTimeMillis() % 100000) / 50f;
			for (int i = 0; i < 6; i++) {
				m.push();
				m.translate(s * (3.5f + i * 0.5f) * k, (i - 2.5f) * 1.4f * k + sin(age * 0.15f + i) * 0.7f, 0.5f);
				m.rotateZ(s * (-1f + i * 0.34f));
				float len = (13 - Math.abs(i - 2) * 1.6f) * k;
				m.glow(s * 1.5f, -0.3f, 0, s * len, 0.3f, 0.5f, 0xFFFFFFFF);
				m.glow(s * 1, -0.9f, -0.15f, s * (len + 0.8f), 0.9f, 0.65f, Effects.alpha(color, 0.5f));
				m.pop();
			}
		}
	}

	private static void coneHat(Mesh m, float age) {
		int c = color("chinahat.color");
		m.push();
		m.translate(0, -8.6f, 0);
		for (int i = 0; i < 6; i++) Effects.ring(m, 7.5f - i * 1.3f, -i * 0.55f, 0.5f, 1.3f, 28, Effects.alpha(c, 0.55f));
		m.rotateY(age * 0.05f);
		Effects.ring(m, 8.6f, 0, 0.45f, 0.5f, 28, c);
		m.cube(0, -3.6f, 0, 1.4f, 0xFFFFFFFF);
		m.pop();
	}

	private static void hats(Mesh m) {
		int c = color("hat.color");
		if (sel("hat.style", 0)) { // Zylinder
			m.box(-5.5f, -9.2f, -5.5f, 5.5f, -8.4f, 5.5f, BLACK);
			m.box(-3.8f, -15, -3.8f, 3.8f, -9.2f, 3.8f, BLACK);
			m.box(-4, -10.8f, -4, 4, -9.6f, 4, c);
		}
		if (sel("hat.style", 1)) { // Krone
			m.box(-4.5f, -10, -4.5f, 4.5f, -8.5f, -3.5f, GOLD);
			m.box(-4.5f, -10, 3.5f, 4.5f, -8.5f, 4.5f, GOLD);
			m.box(-4.5f, -10, -3.5f, -3.5f, -8.5f, 3.5f, GOLD);
			m.box(3.5f, -10, -3.5f, 4.5f, -8.5f, 3.5f, GOLD);
			for (int x = -4; x <= 4; x += 4) {
				for (int z = -4; z <= 4; z += 4) {
					if (x == 0 && z == 0) continue;
					m.box(x - 0.6f, -12, z - 0.6f, x + 0.6f, -10, z + 0.6f, GOLD);
					m.cube(x, -12.6f, z, 1.1f, c);
				}
			}
		}
		if (sel("hat.style", 2)) { // Weihnachtsmuetze
			m.box(-4.8f, -10, -4.8f, 4.8f, -8.2f, 4.8f, WHITE);
			m.box(-3.8f, -12, -3.8f, 3.8f, -10, 3.8f, RED);
			m.box(-2.6f, -13.8f, -2, 2.6f, -12, 3, RED);
			m.box(-1.6f, -14.8f, 0, 1.6f, -13.2f, 5, RED);
			m.box(-1.3f, -14, 4.5f, 1.3f, -11.4f, 7, WHITE);
		}
		for (int s = -1; s <= 1; s += 2) {
			if (sel("hat.style", 3)) {
				m.box(s * 1.5f, -10, -2, s * 4.5f, -8, 0, c);
				m.box(s * 2.3f, -11.5f, -1.8f, s * 4.2f, -10, -0.2f, c);
				m.box(s * 2.5f, -10.2f, -2.2f, s * 3.8f, -8.4f, -2, 0xFFFFA6C0);
			}
			if (sel("hat.style", 4)) {
				m.box(s * 1, -16, -0.5f, s * 3, -8, 1, WHITE);
				m.box(s * 1.5f, -15, -0.7f, s * 2.5f, -9, -0.5f, 0xFFFFA6C0);
			}
			if (sel("hat.style", 5)) {
				m.box(s * 3, -9.8f, -3.5f, s * 4.8f, -7.8f, -1.7f, c);
				m.box(s * 4, -11.5f, -3.2f, s * 5.3f, -9.8f, -2, c);
				m.box(s * 4.3f, -13, -3, s * 5.1f, -11.5f, -2.2f, WHITE);
			}
		}
		if (sel("hat.style", 6)) { // Hexenhut
			m.box(-6.5f, -9.2f, -6.5f, 6.5f, -8.4f, 6.5f, c);
			float size = 4;
			for (int i = 0; i < 6; i++) {
				float y = -9.2f - i * 1.5f, off = i * i * 0.12f;
				m.box(-size, y - 1.5f, -size + off, size, y, size + off, Mesh.shade(c, i == 1 ? 0.55f : 0.9f));
				size -= 0.62f;
			}
		}
		if (sel("hat.style", 7)) { // Kopfhoerer
			m.box(-4.9f, -9.4f, -0.8f, 4.9f, -8.6f, 0.8f, BLACK);
			for (int s = -1; s <= 1; s += 2) {
				m.box(s * 4.2f, -8.6f, -0.8f, s * 4.9f, -5.5f, 0.8f, BLACK);
				m.box(s * 4.2f, -6, -2, s * 5.8f, -1.8f, 2, BLACK);
				m.glow(s * 5.8f, -5, -1, s * 6.1f, -2.8f, 1, c);
			}
		}
	}

	private static void face(Mesh m) {
		int c = color("face.color");
		for (int s = -1; s <= 1; s += 2) {
			if (sel("face.style", 0)) {
				m.box(s * 0.5f, -4.6f, -4.7f, s * 3.7f, -4.2f, -4.4f, BLACK);
				m.box(s * 0.5f, -2.8f, -4.7f, s * 3.7f, -2.4f, -4.4f, BLACK);
				m.box(s * 0.5f, -4.2f, -4.7f, s * 0.9f, -2.8f, -4.4f, BLACK);
				m.box(s * 3.3f, -4.2f, -4.7f, s * 3.7f, -2.8f, -4.4f, BLACK);
				m.glow(s * 1.4f, -3.9f, -4.6f, s * 2.2f, -3.3f, -4.45f, c);
				m.box(s * 3.7f, -4.2f, -4.7f, s * 4.7f, -3.7f, -4.4f, BLACK);
				m.box(s * 4.4f, -4.2f, -4.4f, s * 4.7f, -3.7f, 0.5f, BLACK);
			}
			if (sel("face.style", 1)) {
				m.box(s * 0.4f, -4.6f, -5, s * 4, -2.4f, -4.7f, BLACK);
				m.glow(s * 1, -4.2f, -5.1f, s * 2, -3.5f, -5, c);
				m.box(s * 3.8f, -4.4f, -4.9f, s * 4.7f, -3.8f, 0.5f, BLACK);
			}
		}
		if ((sel("face.style", 0) || sel("face.style", 1))) m.box(-0.5f, -4.3f, -5.05f, 0.5f, -3.8f, -4.45f, BLACK);
		if (sel("face.style", 2)) { // Monokel
			m.box(0.6f, -5, -5.3f, 3.4f, -4.5f, -5, GOLD);
			m.box(0.6f, -2.6f, -5.3f, 3.4f, -2.1f, -5, GOLD);
			m.box(0.6f, -4.5f, -5.3f, 1.1f, -2.6f, -5, GOLD);
			m.box(2.9f, -4.5f, -5.3f, 3.4f, -2.6f, -5, GOLD);
			m.box(3, -2.1f, -5.2f, 3.3f, 2, -5, GOLD);
		}
		if (sel("face.style", 3)) {
			m.box(-4.2f, -2.4f, -4.9f, 4.2f, 0.2f, -4.2f, c);
			m.box(-2, -1.6f, -5.1f, 2, -1.2f, -4.9f, Mesh.shade(c, 0.6f));
			m.box(-4.5f, -2, -4.3f, -4.1f, -1.4f, 1, BLACK);
			m.box(4.1f, -2, -4.3f, 4.5f, -1.4f, 1, BLACK);
		}
		if (sel("face.style", 4)) {
			m.box(-4.2f, -1.6f, -4.8f, 4.2f, 0.6f, -4, BROWN);
			m.box(-3, 0.6f, -4.8f, 3, 2.4f, -3.8f, BROWN);
			m.box(-1.6f, 2.4f, -4.6f, 1.6f, 4, -3.8f, BROWN);
		}
	}

	private static void back(Mesh m, float age) {
		int c = color("back.color");
		if (sel("back.style", 0)) {
			m.box(-3.5f, 1, 2.1f, 3.5f, 10.5f, 5.2f, c);
			m.box(-2.5f, 6, 5.2f, 2.5f, 9.5f, 6.4f, Mesh.shade(c, 0.7f));
			m.box(-3.6f, 1, 2, 3.6f, 3.4f, 5.5f, Mesh.shade(c, 0.82f));
			m.box(-0.6f, 2.8f, 5.5f, 0.6f, 4.2f, 5.8f, GOLD);
			for (int s = -1; s <= 1; s += 2) {
				m.box(s * 2.1f, -0.4f, -2.6f, s * 3.3f, 8, -2.1f, Mesh.shade(c, 0.55f));
				m.box(s * 2.1f, -0.4f, -2.1f, s * 3.3f, 0, 2.1f, Mesh.shade(c, 0.55f));
			}
		}
		if (sel("back.style", 1)) { // Katana
			m.push();
			m.translate(0, 5, 5.9f);
			m.rotateZ(0.75f);
			m.box(-0.7f, -5, -0.5f, 0.7f, 9, 0.5f, BLACK);
			m.box(-0.8f, 5, -0.6f, 0.8f, 6, 0.6f, c);
			m.box(-1.8f, -5.8f, -0.8f, 1.8f, -5, 0.8f, GOLD);
			m.box(-0.6f, -10.5f, -0.5f, 0.6f, -5.8f, 0.5f, c);
			for (int i = 0; i < 3; i++) m.box(-0.65f, -10 + i * 1.5f, -0.55f, 0.65f, -9.4f + i * 1.5f, 0.55f, BLACK);
			m.pop();
		}
		if (sel("back.style", 2)) { // Jetpack
			for (int s = -1; s <= 1; s += 2) {
				m.box(s * 0.6f, 1, 2.2f, s * 3.6f, 10, 5.4f, GREY);
				m.box(s * 1.1f, 0, 2.7f, s * 3.1f, 1, 4.9f, c);
				m.box(s * 1.2f, 10, 2.8f, s * 3, 11.5f, 4.8f, BLACK);
				float flame = 2 + sin(age * 1.7f + s) * 1.2f;
				m.glow(s * 1.4f, 11.5f, 3, s * 2.8f, 11.5f + flame, 4.6f, 0xFFFF9A1F);
				m.glow(s * 1.8f, 11.5f, 3.4f, s * 2.4f, 12 + flame * 1.5f, 4.2f, 0xFFFFE45C);
			}
		}
		if (sel("back.style", 3)) { // Koecher
			m.push();
			m.translate(0, 6, 7.2f);
			m.rotateZ(-0.55f);
			m.box(-1.6f, -5, -1.2f, 1.6f, 6, 1.2f, BROWN);
			m.box(-1.8f, -5, -1.4f, 1.8f, -4, 1.4f, c);
			for (int i = -1; i <= 1; i++) {
				m.box(i - 0.2f, -8, -0.2f, i + 0.2f, -5, 0.2f, 0xFFB98B55);
				m.box(i - 0.6f, -8.8f, -0.1f, i + 0.6f, -7.4f, 0.1f, WHITE);
			}
			m.pop();
		}
	}

	private static void tail(Mesh m, float age) {
		int c = color("tail.color");
		for (int style = 0; style < 3; style++) {
			if (!sel("tail.style", style)) continue;
			m.push();
			m.translate((style - 1) * 1.6f, 10.5f, 2);
			for (int i = 0; i < 7; i++) {
				m.rotateY(sin(age * 0.14f - i * 0.6f) * 0.16f);
				m.rotateX(i < 3 ? (style == 2 ? 0.1f : -0.08f) : (style == 2 ? 0.3f : 0.12f));
				float w = style == 0 ? new float[]{0.9f, 1.4f, 1.9f, 2.1f, 1.9f, 1.4f, 0.8f}[i] : 0.6f;
				m.box(-w, -w, 0, w, w, 2.1f, style == 0 && i >= 5 ? WHITE : c);
				m.translate(0, 0, 2);
			}
			if (style == 1) {
				m.box(-1.8f, -0.4f, 0, 1.8f, 0.4f, 1.4f, c);
				m.box(-1, -0.4f, 1.4f, 1, 0.4f, 2.6f, c);
			}
			m.pop();
		}
	}

	private static void halo(Mesh m, float age, boolean tallHat) {
		int c = color("halo.color");
		m.push();
		m.translate(0, -12 + sin(age * 0.1f) * 0.5f - (tallHat ? 8 : 0), 0);
		for (int style = 0; style < 3; style++) {
			if (!sel("halo.style", style)) continue;
			int parts = style == 2 ? 10 : 16;
			float radius = style == 1 ? 6.8f : 4.9f;
			m.push();
			m.rotateY(age * (style == 1 ? -0.07f : 0.05f));
			for (int i = 0; i < parts; i++) {
				m.push();
				m.rotateY((float) (i * Math.PI * 2 / parts));
				if (style == 2) m.glow(-0.45f, -2.4f, radius - 0.45f, 0.45f, 0.4f, radius + 0.45f, c);
				else m.glow(-1.05f, -0.4f, radius - 0.5f, 1.05f, 0.4f, radius + 0.5f, style == 1 ? Mesh.shade(c, 1.3f) : c);
				m.pop();
			}
			m.pop();
		}
		m.pop();
	}

	private static void pets(Mesh m, float age) {
		float[][] spots = {{11, -4, 1}, {-11, -4, 1}, {13, 6, 4}, {-13, 6, 4}, {11, 17, -1}, {-11, -12, 3}, {0, -17, 9}};
		int slot = 0;
		for (int type = 0; type < 7; type++) {
			if (!sel("pet.style", type)) continue;
			float[] at = spots[slot++];
			m.push();
			m.translate(at[0], at[1] + sin(age * 0.12f + type) * 1.3f, at[2]);
			m.rotateY(sin(age * 0.04f + type * 2) * 0.4f);
			pet(m, type, age);
			m.pop();
		}
	}

	private static void eyes(Mesh m, int color, float z) {
		m.box(-2, -1.2f, z - 0.2f, -0.8f, 0.3f, z, color);
		m.box(0.8f, -1.2f, z - 0.2f, 2, 0.3f, z, color);
	}

	private static void miniDragon(Mesh m, float age) {
		int body = 0xFF7B2FBF, light = 0xFFC07BFF;
		m.box(-2.5f, -1.5f, -2.5f, 2.5f, 3, 3, body);
		m.box(-2.3f, -5, -4.5f, 2.3f, -1.5f, -1, body);
		m.box(-1.5f, -3.4f, -6, 1.5f, -1.8f, -4.5f, light);
		for (int s = -1; s <= 1; s += 2) {
			m.glow(s * 0.8f, -4.2f, -4.7f, s * 1.8f, -3.4f, -4.5f, 0xFFFFF27A);
			m.box(s * 1.2f, -6.8f, -2, s * 2, -5, -1.2f, 0xFFF2E6C8);
			m.push();
			m.translate(s * 2.5f, -0.5f, 0.5f);
			m.rotateZ(s * sin(age * 0.5f) * 0.7f);
			for (int i = 0; i < 4; i++) m.box(s * i * 1.6f, -1 - i * 0.6f, 0, s * (i + 1) * 1.6f, 3 - i * 0.7f, 0.5f, light);
			m.pop();
		}
		for (int i = 0; i < 4; i++) {
			float wag = sin(age * 0.25f - i * 0.8f) * i * 0.6f, size = 1.4f - i * 0.25f;
			m.box(wag - size, 1.5f - size, 3 + i * 1.8f, wag + size, 1.5f + size, 5 + i * 1.8f, body);
		}
	}

	private static void pet(Mesh m, int type, float age) {
		if (type == 6) {
			miniDragon(m, age);
			return;
		}
		int body = new int[]{0xFFE8943A, 0xFF6FD35B, 0xFFFFD23F, 0xFFE9F1FF, 0xFFC99A66, 0xFF4B5563}[type];
		m.box(-3, -3, -3, 3, 3, 3, body);
		eyes(m, type == 5 ? 0xFF35E0FF : BLACK, -3);
		if (type == 0) {
			m.box(-3, -4.6f, -2, -1.4f, -3, -0.8f, body);
			m.box(1.4f, -4.6f, -2, 3, -3, -0.8f, body);
			m.box(-0.4f, 0.7f, -3.2f, 0.4f, 1.3f, -3, 0xFFFF9AAE);
			m.box(-0.6f, -2.5f + sin(age * 0.2f), 3, 0.6f, 1.5f, 4.2f, Mesh.shade(body, 0.8f));
		} else if (type == 1) {
			m.box(-0.8f, 1, -3.2f, 0.8f, 1.8f, -3, 0xFF2E6B28);
		} else if (type == 2) {
			m.box(-3.1f, -3.1f, -0.6f, 3.1f, 3.1f, 0.6f, BLACK);
			m.box(-3.1f, -3.1f, 1.8f, 3.1f, 3.1f, 3.1f, BLACK);
			float up = sin(age * 1.4f) * 1.2f;
			m.box(-5.5f, -4 - up, -1, -1, -3.6f - up, 2, WHITE);
			m.box(1, -4 - up, -1, 5.5f, -3.6f - up, 2, WHITE);
		} else if (type == 3) {
			for (int i = 0; i < 3; i++) m.box(-3 + i * 2.3f, 3, -3, -1.6f + i * 2.3f, 4.4f + sin(age * 0.3f + i), 3, body);
			m.box(-0.6f, 0.8f, -3.2f, 0.6f, 2.2f, -3, BLACK);
		} else if (type == 4) {
			m.box(-4.2f, -3, -1.5f, -3, 1, 0.5f, BROWN);
			m.box(3, -3, -1.5f, 4.2f, 1, 0.5f, BROWN);
			m.box(-1.5f, 0.4f, -4.4f, 1.5f, 2.6f, -3, 0xFFE9C9A0);
			m.box(-0.6f, 0.4f, -4.7f, 0.6f, 1.3f, -4.4f, BLACK);
		} else {
			m.box(-6, -3.6f, -0.5f, -3, -3, 0.5f, GREY);
			m.box(3, -3.6f, -0.5f, 6, -3, 0.5f, GREY);
			for (int s = -1; s <= 1; s += 2) {
				m.push();
				m.translate(s * 6, -4, 0);
				m.rotateY(age * 1.3f);
				m.box(-2.4f, -0.2f, -0.4f, 2.4f, 0.2f, 0.4f, WHITE);
				m.pop();
			}
			m.glow(-0.5f, 3, -0.5f, 0.5f, 3.8f, 0.5f, 0xFFFF4040);
		}
	}

	private static void aura(Mesh m, float age) {
		int c = color("aura.color");
		if (sel("aura.style", 0)) {
			for (int i = 0; i < 6; i++) {
				double a = age * 0.08 + i * Math.PI / 3;
				m.push();
				m.translate((float) Math.cos(a) * 13, 8 + sin(age * 0.1f + i) * 4, (float) Math.sin(a) * 13);
				m.rotateY(age * 0.15f);
				m.rotateX(age * 0.1f);
				m.cube(0, 0, 0, 2, c);
				m.pop();
			}
		}
		if (sel("aura.style", 1)) {
			for (int ring = 0; ring < 2; ring++) {
				float y = 11 + sin(age * 0.07f + ring * 3.14f) * 12;
				for (int i = 0; i < 24; i++) {
					double a = i * Math.PI / 12 + age * 0.04;
					m.cube((float) Math.cos(a) * 11, y, (float) Math.sin(a) * 11, 1, Mesh.shade(c, ring == 0 ? 1f : 1.35f));
				}
			}
		}
		if (sel("aura.style", 2)) {
			for (int i = 0; i < 4; i++) {
				double a = -age * 0.05 + i * Math.PI / 2;
				m.push();
				m.translate((float) Math.cos(a) * 15, 2 + i * 4, (float) Math.sin(a) * 15);
				m.rotateY(age * 0.1f);
				m.rotateZ(0.785f);
				m.rotateX(0.785f);
				m.cube(0, 0, 0, 2.6f, Mesh.shade(c, 1.25f));
				m.pop();
			}
		}
		if (sel("aura.style", 3)) {
			for (int i = 0; i < 14; i++) {
				float t = (age * 0.015f + i * 0.0714f) % 1f;
				double a = i * 2.4;
				m.cube((float) Math.cos(a) * (8 + i % 3 * 2), 24 - t * 34, (float) Math.sin(a) * (8 + i % 3 * 2), 1.6f * (1 - t) + 0.2f, c);
			}
		}
	}

	private static void energy(Mesh m, float age) {
		int c = color("aura.color");
		if (sel("aura.style", 4)) { // Blitze
			java.util.Random r = new java.util.Random((long) (age / 2));
			for (int bolt = 0; bolt < 4; bolt++) {
				float a = r.nextFloat() * 6.283f, x = (float) Math.cos(a) * 10, z = (float) Math.sin(a) * 10, y = r.nextFloat() * 22 - 6;
				for (int i = 0; i < 4; i++) {
					float nx = x + r.nextFloat() * 5 - 2.5f, ny = y + 3, nz = z + r.nextFloat() * 5 - 2.5f;
					Effects.line(m, x, y, z, nx, ny, nz, 0.3f, 0xFFFFFFFF);
					Effects.line(m, x, y, z, nx, ny, nz, 0.8f, Effects.alpha(c, 0.5f));
					x = nx;
					y = ny;
					z = nz;
				}
			}
		}
		if (sel("aura.style", 5)) { // Galaxie
			for (int i = 0; i < 48; i++) {
				float t = i / 48f, a = t * 14 + age * 0.05f + (i % 2) * 3.14f, rad = 8 + t * 12;
				m.cube((float) Math.cos(a) * rad, 10 + sin(a + i) * 1.5f + (float) Math.cos(a) * 5, (float) Math.sin(a) * rad,
					i % 7 == 0 ? 1.6f : 0.8f, Effects.alpha(i % 3 == 0 ? 0xFFFFFF : c, 1 - t * 0.6f));
			}
		}
	}

	private static void headwear(Mesh m, float age) {
		int c = color("headwear.color");
		if (sel("headwear.style", 0)) { // Cowboyhut
			m.box(-6.5f, -9.2f, -5.5f, 6.5f, -8.4f, 5.5f, BROWN);
			m.box(-6.5f, -10.2f, -5.5f, -5.3f, -9.2f, 5.5f, BROWN);
			m.box(5.3f, -10.2f, -5.5f, 6.5f, -9.2f, 5.5f, BROWN);
			m.box(-3.8f, -12.6f, -3.8f, 3.8f, -9.2f, 3.8f, BROWN);
			m.box(-4, -10.3f, -4, 4, -9.4f, 4, c);
		}
		if (sel("headwear.style", 1)) { // Kochmuetze
			m.box(-3.8f, -12, -3.8f, 3.8f, -8.4f, 3.8f, WHITE);
			m.box(-5, -15.5f, -5, 5, -12, 5, WHITE);
		}
		if (sel("headwear.style", 2)) { // Propeller
			m.box(-3.5f, -9.6f, -3.5f, 3.5f, -8.4f, 3.5f, c);
			m.box(-0.4f, -11.4f, -0.4f, 0.4f, -9.6f, 0.4f, GREY);
			m.push();
			m.translate(0, -11.6f, 0);
			m.rotateY(age * 0.6f);
			m.box(-5, -0.2f, -0.8f, 0, 0.2f, 0.8f, RED);
			m.box(0, -0.2f, -0.8f, 5, 0.2f, 0.8f, GOLD);
			m.pop();
		}
		for (int s = -1; s <= 1; s += 2) {
			if (sel("headwear.style", 3)) {
				float wobble = sin(age * 0.2f + s) * 0.6f;
				m.box(s * 1.6f, -12, -0.3f, s * 2.2f, -8, 0.3f, BLACK);
				m.cube(s * 1.9f + wobble, -13, 0, 2.2f, c);
			}
		}
		if (sel("headwear.style", 4)) { // Blumenkranz
			for (int i = 0; i < 12; i++) {
				double a = i * Math.PI / 6;
				float x = (float) Math.cos(a) * 4.7f, z = (float) Math.sin(a) * 4.7f;
				m.box(x - 0.8f, -8.6f, z - 0.8f, x + 0.8f, -7.6f, z + 0.8f, 0xFF3FA34D);
				if (i % 2 == 0) m.cube(x, -9.1f, z, 1.4f, i % 4 == 0 ? c : WHITE);
			}
		}
		if (sel("headwear.style", 5)) { // Irokese
			for (int i = 0; i < 6; i++) {
				float z = -4 + i * 1.4f;
				m.box(-0.7f, -11.5f + Math.abs(i - 2) * 0.5f, z, 0.7f, -8, z + 1.3f, Mesh.shade(c, i % 2 == 0 ? 1f : 0.85f));
			}
		}
	}

	private static void scarf(Mesh m, float age) {
		int c = color("scarf.color");
		m.box(-4.4f, -0.6f, -2.7f, 4.4f, 1.8f, 2.7f, c);
		m.push();
		m.translate(2, 1, 2.7f);
		for (int i = 0; i < 6; i++) {
			m.rotateX(0.04f + sin(age * 0.18f - i * 0.7f) * 0.14f);
			m.box(-1.3f, -0.2f, 0, 1.3f, 1.8f, 0.6f, i % 2 == 0 ? c : Mesh.shade(c, 0.75f));
			m.translate(0, 1.7f, 0.1f);
		}
		m.pop();
	}

	private static void chest(Mesh m) {
		int c = color("chest.color");
		if (sel("chest.style", 0)) {
			m.box(-0.8f, 0.2f, -2.6f, 0.8f, 1.6f, -2.1f, c);
			m.box(-0.6f, 1.6f, -2.5f, 0.6f, 4, -2.1f, c);
			m.box(-1, 4, -2.5f, 1, 7.5f, -2.1f, c);
		}
		for (int s = -1; s <= 1; s += 2) {
			if (sel("chest.style", 1)) {
				m.box(s * 0.5f, 0.2f, -2.8f, s * 2.6f, 2.2f, -2.2f, c);
				m.box(-0.5f, 0.7f, -3, 0.5f, 1.7f, -2.2f, Mesh.shade(c, 0.65f));
			}
			if (sel("chest.style", 2)) {
				for (int i = 0; i < 4; i++) m.cube(s * (3.2f - i * 0.8f), 0.4f + i, -2.4f, 0.9f, GOLD);
			}
		}
		if (sel("chest.style", 2)) m.cube(0, 4.6f, -2.5f, 1.8f, GOLD);
		if (sel("chest.style", 3)) {
			m.box(1.2f, 2, -2.5f, 3, 3.6f, -2.1f, c);
			m.box(1.3f, 3.6f, -2.6f, 2.9f, 5.2f, -2.1f, GOLD);
		}
		if (sel("chest.style", 4)) {
			m.box(-4.2f, 10.2f, -2.3f, 4.2f, 11.6f, 2.3f, c);
			m.box(-1.2f, 9.9f, -2.7f, 1.2f, 11.9f, -2.3f, GOLD);
		}
	}

	private static void shoulders(Mesh m) {
		int c = color("shoulders.color");
		for (int s = -1; s <= 1; s += 2) {
			if (sel("shoulders.style", 0)) {
				m.box(s * 3.8f, -1.2f, -2.8f, s * 8.6f, 0.6f, 2.8f, c);
				m.box(s * 4.4f, -2.2f, -2.2f, s * 7.6f, -1.2f, 2.2f, Mesh.shade(c, 0.8f));
			}
			if (sel("shoulders.style", 1)) {
				for (int i = 0; i < 3; i++) {
					float x = s * (4.6f + i * 1.5f);
					m.box(x - 0.5f, -3, -0.5f, x + 0.5f, -1, 0.5f, GREY);
					m.box(x - 0.25f, -4.2f, -0.25f, x + 0.25f, -3, 0.25f, c);
				}
			}
			if (sel("shoulders.style", 2)) {
				m.box(s * 5, -4.4f, -1.2f, s * 7.4f, -4, 1.2f, BLACK);
				m.glow(s * 5.3f, -4, -0.9f, s * 7.1f, -1.8f, 0.9f, c);
				m.box(s * 5, -1.8f, -1.2f, s * 7.4f, -1.2f, 1.2f, BLACK);
			}
		}
	}

	private static void swords(Mesh m, float age) {
		int c = color("swords.color");
		int count = 2 + Modules.group("swords.count").index() * 2;
		for (int i = 0; i < count; i++) {
			m.push();
			m.rotateY(age * 0.06f + (float) (i * Math.PI * 2 / count));
			m.translate(0, 8 + sin(age * 0.1f + i * 2) * 2, 14);
			m.glow(-0.8f, -3, -0.2f, 0.8f, 6, 0.2f, c);
			m.glow(-0.4f, 6, -0.15f, 0.4f, 7.2f, 0.15f, WHITE);
			m.box(-2.2f, -4, -0.5f, 2.2f, -3, 0.5f, GOLD);
			m.box(-0.5f, -6.5f, -0.4f, 0.5f, -4, 0.4f, BROWN);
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
			if (style == 0) {
				for (int i = 0; i < 24; i++) {
					m.push();
					m.rotateY((float) (i * Math.PI / 12));
					m.glow(-1.5f, -0.2f, 13, 1.5f, 0.2f, 14, c);
					m.pop();
				}
			} else if (style == 1) {
				for (int i = 0; i < 5; i++) {
					m.push();
					m.rotateY((float) (i * Math.PI * 2 / 5));
					m.glow(-11.4f, -0.2f, 3.4f, 11.4f, 0.2f, 4, Mesh.shade(c, 1.3f));
					m.pop();
				}
			} else {
				for (int i = 0; i < 6; i++) {
					double a = i * Math.PI / 3;
					float h = 3 + sin(age * 0.15f + i) * 2;
					float x = (float) Math.cos(a) * 12, z = (float) Math.sin(a) * 12;
					m.glow(x - 0.6f, -h, z - 0.6f, x + 0.6f, 0, z + 0.6f, c);
				}
			}
			m.pop();
		}
	}
}
