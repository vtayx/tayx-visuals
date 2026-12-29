package de.tayx.visuals.model;

import java.util.Random;

/**
 * Die 3D-Kill-Animationen. Pixel-Einheiten (16 = 1 Block), y nach unten, Fuesse bei y = 0.
 * p laeuft von 0 bis 1, seed haelt Zufallsformen ueber alle Bilder gleich.
 */
public class Effects {
	public static final String[] NAMES = {"Thunder Strike", "Soul Ascension", "Supernova", "Black Hole", "Dragon Spiral",
		"Sword Rain", "Tombstone", "Frost Prison", "Phoenix", "Fireworks", "Shockwave", "Heart Burst", "Tornado",
		"Coin Explosion", "Angel Beam", "Shatter", "Meteor", "Sakura Storm", "Force Field", "Rune Circle"};
	/** Dauer in Ticks */
	public static final int DURATION = 50;
	private static final float TAU = (float) (Math.PI * 2);
	private static final int WHITE = 0xFFFFFFFF;

	public static void build(int type, float p, long seed, Mesh m) {
		p = Math.max(0, Math.min(0.999f, p));
		int first = m.cubes.size();
		Random r = new Random(seed * 31 + type);
		m.push();
		switch (type) {
			case 0 -> thunder(m, p, r);
			case 1 -> soul(m, p);
			case 2 -> supernova(m, p, r);
			case 3 -> blackHole(m, p, r);
			case 4 -> dragon(m, p);
			case 5 -> swordRain(m, p, r);
			case 6 -> tombstone(m, p, r);
			case 7 -> frost(m, p, r);
			case 8 -> phoenix(m, p, r);
			case 9 -> fireworks(m, p, r);
			case 10 -> shockwave(m, p);
			case 11 -> hearts(m, p, r);
			case 12 -> tornado(m, p, r);
			case 13 -> coins(m, p, r);
			case 14 -> angel(m, p, r);
			case 15 -> shatter(m, p, r);
			case 16 -> meteor(m, p, r);
			case 17 -> sakura(m, p, r);
			case 18 -> forceField(m, p);
			default -> runes(m, p);
		}
		m.pop();
		// am Anfang weich ein- und am Ende weich ausblenden
		if (p > 0.75f || p < 0.08f) {
			float fade = p < 0.08f ? 0.25f + 0.75f * p / 0.08f : (1 - p) / 0.25f;
			fade = fade * fade * (3 - 2 * fade);
			for (int i = first; i < m.cubes.size(); i++) {
				Mesh.Cube c = m.cubes.get(i);
				m.cubes.set(i, new Mesh.Cube(c.corners(), alpha(c.color(), (c.color() >>> 24) / 255f * fade), c.glow(), c.quad()));
			}
		}
	}

	public static int alpha(int color, float a) {
		return Math.max(0, Math.min(255, (int) (a * 255))) << 24 | color & 0xFFFFFF;
	}

	private static float sin(float v) {
		return (float) Math.sin(v);
	}

	private static float cos(float v) {
		return (float) Math.cos(v);
	}

	private static float out(float x) {
		x = Math.max(0, Math.min(1, x));
		return 1 - (1 - x) * (1 - x) * (1 - x);
	}

	private static float clamp(float x) {
		return Math.max(0, Math.min(1, x));
	}

	/** flacher Ring aus Segmenten */
	public static void ring(Mesh m, float radius, float y, float height, float width, int n, int color) {
		float half = radius * (float) Math.tan(Math.PI / n) + 0.1f;
		for (int i = 0; i < n; i++) {
			m.push();
			m.rotateY(i * TAU / n);
			m.glow(-half, y - height, radius, half, y, radius + width, color);
			m.pop();
		}
	}

	/** Balken von Punkt zu Punkt */
	public static void line(Mesh m, float x1, float y1, float z1, float x2, float y2, float z2, float w, int color) {
		float dx = x2 - x1, dy = y2 - y1, dz = z2 - z1;
		float flat = (float) Math.sqrt(dx * dx + dz * dz), len = (float) Math.sqrt(flat * flat + dy * dy);
		m.push();
		m.translate(x1, y1, z1);
		m.rotateY((float) Math.atan2(dx, dz));
		m.rotateX((float) Math.atan2(-dy, flat));
		m.glow(-w, -w, 0, w, w, len, color);
		m.pop();
	}

	/** drehender Wuerfel */
	private static void shard(Mesh m, float x, float y, float z, float size, float spin, int color) {
		m.push();
		m.translate(x, y, z);
		m.rotateY(spin);
		m.rotateX(spin * 0.7f);
		m.cube(0, 0, 0, size, color);
		m.pop();
	}

	/** Truemmer, die wegfliegen und mit Schwerkraft fallen */
	private static void debris(Mesh m, float p, Random r, int count, float speed, float startY, float size, int... colors) {
		for (int i = 0; i < count; i++) {
			float a = r.nextFloat() * TAU, v = (0.4f + r.nextFloat()) * speed, up = 20 + r.nextFloat() * 45;
			float y = Math.min(-size / 2, startY - up * p + 80 * p * p);
			shard(m, cos(a) * v * p, y, sin(a) * v * p, size * (0.6f + r.nextFloat() * 0.6f), p * 12 + i, colors[i % colors.length]);
		}
	}

	private static void thunder(Mesh m, float p, Random r) {
		if (p < 0.45f) {
			Random jag = new Random(r.nextLong() + (int) (p * 24)); // Blitz zuckt
			for (int bolt = 0; bolt < 3; bolt++) {
				float x = 0, z = 0, y = -96;
				for (int i = 0; i < 8; i++) {
					float nx = i == 7 ? 0 : (jag.nextFloat() - 0.5f) * (bolt == 0 ? 10 : 24);
					float nz = i == 7 ? 0 : (jag.nextFloat() - 0.5f) * (bolt == 0 ? 10 : 24);
					line(m, x, y, z, nx, y + 12, nz, bolt == 0 ? 2.6f : 1f, alpha(0x6FB8FF, 0.45f));
					line(m, x, y, z, nx, y + 12, nz, bolt == 0 ? 0.9f : 0.35f, WHITE);
					x = nx;
					z = nz;
					y += 12;
				}
			}
		}
		if (p < 0.2f) shard(m, 0, -14, 0, 10 + p * 90, p * 9, alpha(0xCFE8FF, 0.7f - p * 3));
		ring(m, 4 + out(p) * 40, -0.3f, 0.6f, 2.5f, 32, alpha(0x6FB8FF, 1 - p));
		ring(m, 2 + out(p * 1.4f) * 24, -0.3f, 0.6f, 1.5f, 24, alpha(0xFFFFFF, 1 - p));
		debris(m, p, r, 24, 34, -4, 2, 0xFFBFE3FF, 0xFF4A6A8A);
	}

	/** Kuppel aus Ringen, die sich aufbaut und zerplatzt */
	private static void forceField(Mesh m, float p) {
		float grow = out(p * 2.5f), burst = clamp((p - 0.7f) / 0.3f);
		float radius = 26 * grow + 14 * out(burst);
		for (int i = 0; i < 5; i++) {
			float lat = i * 0.33f;
			m.push();
			m.rotateY(p * (i % 2 == 0 ? 3 : -3));
			ring(m, radius * cos(lat), -radius * sin(lat) - 0.3f, 0.7f, 0.9f, 24, alpha(i % 2 == 0 ? 0x49E0E8 : 0x9B4DFF, 0.9f - burst * 0.6f));
			m.pop();
		}
		for (int i = 0; i < 16; i++) {
			float a = i * TAU / 16 + p * 2, h = (i % 4) * 0.3f + 0.15f;
			shard(m, cos(a) * cos(h) * radius, -sin(h) * radius, sin(a) * cos(h) * radius, 2.4f * (1 - burst) + 0.4f, p * 8 + i, alpha(0xCFF8FF, 0.8f));
		}
	}

	/** drehende Zauberkreise, aus denen Licht steigt */
	private static void runes(Mesh m, float p) {
		float open = out(p * 3);
		for (int layer = 0; layer < 3; layer++) {
			float y = -0.4f - layer * 14 * out(p * 1.5f);
			m.push();
			m.rotateY(p * (layer % 2 == 0 ? 4 : -5));
			float radius = (22 - layer * 5) * open;
			ring(m, radius, y, 0.6f, 1.2f, 32, alpha(0xC79BFF, 0.95f - layer * 0.2f));
			for (int i = 0; i < 6; i++) {
				float a = i * TAU / 6, b = a + TAU / 3;
				line(m, cos(a) * radius, y, sin(a) * radius, cos(b) * radius, y, sin(b) * radius, 0.35f, alpha(0x9B4DFF, 0.85f));
			}
			m.pop();
		}
		for (int i = 0; i < 14; i++) {
			float k = (i / 14f + p * 1.6f) % 1f, a = i * 2.4f;
			shard(m, cos(a) * 14 * open, -k * 48, sin(a) * 14 * open, 2 * (1 - k) + 0.3f, p * 10 + i, alpha(0xE9D5FF, 1 - k));
		}
	}

	/** Geist in Spielerform */
	private static void soul(Mesh m, float p) {
		float rise = out(p) * 40;
		int c = alpha(0x8FF3FF, 0.45f);
		m.push();
		m.translate(0, -rise, 0);
		m.rotateY(p * 4);
		m.glow(-4, -32, -4, 4, -24, 4, c);
		m.glow(-4, -24, -2, 4, -12, 2, c);
		float spread = out(p * 2) * 1.9f;
		for (int s = -1; s <= 1; s += 2) {
			m.push();
			m.translate(s * 4.5f, -23, 0);
			m.rotateZ(-s * spread);
			m.glow(-1.8f, 0, -1.8f, 1.8f, 11, 1.8f, c);
			m.pop();
			m.glow(s * 0.2f, -12, -2, s * 3.8f, -2 - p * 6, 2, alpha(0x8FF3FF, 0.45f * (1 - p)));
			m.glow(s * 1, -29, -4.3f, s * 2.6f, -28, -4, WHITE);
		}
		ring(m, 5, -36, 0.8f, 1.2f, 16, alpha(0xFFF2A0, clamp(p * 3)));
		m.pop();
		for (int i = 0; i < 36; i++) {
			float k = (i / 36f + p * 1.5f) % 1f, a = i * 0.7f + p * 9;
			shard(m, cos(a) * (13 - k * 7), -k * 52, sin(a) * (13 - k * 7), 2.2f * (1 - k) + 0.3f, a, alpha(0x49E0E8, 0.85f));
		}
		ring(m, 6 + p * 8, -0.3f, 0.5f, 2, 24, alpha(0x49E0E8, 1 - p));
	}

	private static void supernova(Mesh m, float p, Random r) {
		float grow = out(p);
		m.push();
		m.translate(0, -18, 0);
		if (p < 0.55f) {
			float size = 6 + out(p * 2) * 16;
			shard(m, 0, 0, 0, size * 0.55f, p * 14, WHITE);
			shard(m, 0, 0, 0, size * 0.8f, -p * 9, alpha(0xFFD24A, 0.6f * (1 - p)));
			shard(m, 0, 0, 0, size, p * 6, alpha(0xFF5A1F, 0.35f * (1 - p)));
		}
		for (int i = 0; i < 2; i++) {
			m.push();
			m.rotateZ(i == 0 ? 0.6f : -0.7f);
			m.rotateY(p * (i == 0 ? 5 : -4));
			ring(m, 6 + grow * 34, 0, 1, 2, 32, alpha(i == 0 ? 0xFF9A2E : 0xFF4FD8, 1 - p));
			m.pop();
		}
		for (int i = 0; i < 46; i++) {
			float h = 1 - 2 * (i + 0.5f) / 46, rad = (float) Math.sqrt(1 - h * h), a = i * 2.39996f;
			float far = grow * (30 + r.nextFloat() * 18), near = far * (0.55f + p * 0.4f);
			float x = cos(a) * rad, z = sin(a) * rad;
			line(m, x * near, h * near, z * near, x * far, h * far, z * far, 0.7f * (1 - p) + 0.15f,
				i % 3 == 0 ? 0xFFFFF0B0 : i % 3 == 1 ? 0xFFFF9A2E : 0xFFFF4F6A);
		}
		m.pop();
	}

	private static void blackHole(Mesh m, float p, Random r) {
		float open = out(p * 3) * (p > 0.72f ? clamp(1 - (p - 0.72f) * 7) : 1);
		m.push();
		m.translate(0, -18, 0);
		if (open > 0) {
			shard(m, 0, 0, 0, 9 * open, p * 7, 0xFF05020A);
			shard(m, 0, 0, 0, 9 * open, -p * 11, 0xFF0B0418);
			m.push();
			m.rotateZ(0.35f);
			m.rotateY(p * 14);
			for (int i = 0; i < 3; i++) {
				ring(m, (8 + i * 3.5f) * open, 0, 0.7f, 2, 28, alpha(i == 0 ? 0xFFE0A0 : i == 1 ? 0xC05BFF : 0x5A32D0, 0.9f - i * 0.2f));
				m.rotateY(0.4f);
			}
			m.pop();
			for (int i = 0; i < 40; i++) {
				float k = (r.nextFloat() + p * 2.2f) % 1f, a = r.nextFloat() * TAU + k * 6;
				float rad = (1 - k) * 34 + 5, y = (r.nextFloat() - 0.5f) * 30 * (1 - k);
				line(m, cos(a) * rad, y, sin(a) * rad, cos(a - 0.3f) * (rad + 3), y * 1.1f, sin(a - 0.3f) * (rad + 3),
					0.45f, alpha(0xC9A0FF, k));
			}
		}
		if (p > 0.82f) {
			float b = (p - 0.82f) / 0.18f;
			ring(m, 4 + b * 44, 0, 1.5f, 3, 36, alpha(0xE9D5FF, 1 - b));
			for (int i = 0; i < 20; i++) {
				float a = i * TAU / 20;
				shard(m, cos(a) * b * 36, sin(i * 2f) * b * 18, sin(a) * b * 36, 2.5f * (1 - b) + 0.5f, b * 9, 0xFFC05BFF);
			}
		}
		m.pop();
	}

	private static void dragon(Mesh m, float p) {
		float head = out(p) * 3.2f * TAU;
		for (int i = 30; i >= 0; i--) {
			float a = head - i * 0.24f;
			if (a < 0) continue;
			float y = -a / (3.2f * TAU) * 54 - 2, rad = 14 + sin(a) * 2;
			float size = i == 0 ? 6.5f : 5.2f - i * 0.13f;
			m.push();
			m.translate(cos(a) * rad, y, sin(a) * rad);
			m.rotateY(-a);
			m.cube(0, 0, 0, size, i % 2 == 0 ? 0xFFB1122B : 0xFFE0394B);
			if (i % 2 == 0 && i > 0) m.glow(-0.5f, -size / 2 - 2, -0.5f, 0.5f, -size / 2, 0.5f, 0xFFFFC94A);
			if (i == 0) {
				m.glow(-2.2f, -0.5f, 3, 2.2f, 2.5f, 8, 0xFFE0394B); // Schnauze
				m.glow(-2, 3.2f + sin(p * 40), 3, 2, 4.2f + sin(p * 40), 7.5f, 0xFF8A0E22); // Kiefer
				for (int s = -1; s <= 1; s += 2) {
					m.glow(s * 3.3f, -2, 1, s * 3.6f, -0.6f, 2.6f, 0xFFFFF27A);
					line(m, s * 2, -3, 0, s * 3.5f, -8, -5, 0.6f, 0xFFF2E6C8);
				}
				for (int f = 0; f < 6; f++) shard(m, sin(f * 2f) * 2, 1 + cos(f * 3f), 9 + f * 2.2f, 2.8f - f * 0.3f, p * 20 + f, alpha(0xFF9A1F, 0.8f - f * 0.1f));
			}
			if (i == 8) {
				for (int s = -1; s <= 1; s += 2) {
					m.push();
					m.rotateZ(s * sin(p * 28) * 0.6f);
					for (int f = 0; f < 4; f++) {
						line(m, 0, 0, 0, s * (13 - f), -5 + f * 4, -2 - f, 0.45f, 0xFF6E0A1C);
						m.glow(s * (3 + f * 2), -2 + f * 0.8f, -1.6f, s * (5 + f * 2), 2 + f * 0.8f, -1, alpha(0xFF3A50, 0.7f));
					}
					m.pop();
				}
			}
			m.pop();
		}
		ring(m, 16, -0.3f, 0.5f, 1.5f, 32, alpha(0xFF3A50, 1 - p));
	}

	private static void sword(Mesh m, int glow) {
		// Spitze bei 0, Griff oben
		m.glow(-0.4f, -2, -0.25f, 0.4f, 0, 0.25f, WHITE);
		m.glow(-1.1f, -16, -0.3f, 1.1f, -2, 0.3f, 0xFFDDE6F2);
		m.glow(-0.25f, -15, -0.45f, 0.25f, -3, 0.45f, glow);
		m.box(-3.6f, -17.4f, -0.8f, 3.6f, -16, 0.8f, 0xFFE8C040);
		m.box(-0.7f, -22, -0.6f, 0.7f, -17.4f, 0.6f, 0xFF6A3B1E);
		m.cube(0, -23, 0, 2.2f, glow);
	}

	private static void swordRain(Mesh m, float p, Random r) {
		for (int i = 0; i < 8; i++) {
			float delay = i == 0 ? 0.3f : r.nextFloat() * 0.3f;
			float a = i * TAU / 7, rad = i == 0 ? 0 : 13 + r.nextFloat() * 8;
			float fall = clamp((p - delay) / 0.14f);
			if (p < delay) continue;
			m.push();
			m.translate(cos(a) * rad, -(1 - fall * fall) * 80 + 3, sin(a) * rad);
			m.rotateY(a);
			m.rotateX(i == 0 ? 0 : 0.18f);
			sword(m, i == 0 ? 0xFFFF4040 : 0xFF49E0E8);
			if (fall < 1) m.glow(-0.6f, -60, -0.15f, 0.6f, -24, 0.15f, alpha(0x9FF4FF, 0.4f));
			m.pop();
			if (fall >= 1) {
				float hit = (p - delay - 0.14f) * 4;
				if (hit < 1) ring(m, 2 + hit * (i == 0 ? 34 : 9), -0.2f, 0.4f, 1.2f, 20, alpha(0x9FF4FF, 1 - hit));
			}
		}
	}

	private static void tombstone(Mesh m, float p, Random r) {
		float up = out(p * 2.2f);
		m.push();
		m.translate(0, (1 - up) * 22, 0);
		m.box(-8, -18, -2, 8, 0, 2, 0xFF7D828C);
		m.box(-6.5f, -20.5f, -2, 6.5f, -18, 2, 0xFF7D828C);
		m.box(-4, -22, -2, 4, -20.5f, 2, 0xFF7D828C);
		for (int s = -1; s <= 1; s += 2) {
			float z = s * 2.3f;
			m.glow(-1, -18, z - 0.3f, 1, -7, z + 0.3f, 0xFF2A2D34);
			m.glow(-3.8f, -15.5f, z - 0.3f, 3.8f, -13.5f, z + 0.3f, 0xFF2A2D34);
		}
		m.pop();
		m.box(-10, -1.6f * up, -6, 10, 0, 6, 0xFF5A3B25);
		for (int s = -1; s <= 1; s += 2) {
			m.box(s * 11, -5 * up, -0.8f, s * 12.6f, 0, 0.8f, 0xFFF2EBDD);
			float flame = 2.2f + sin(p * 60 + s) * 0.6f;
			m.glow(s * 11.3f, -5 * up - flame, -0.5f, s * 12.3f, -5 * up, 0.5f, 0xFFFFB02E);
		}
		debris(m, clamp(p * 1.6f), r, 18, 20, 0, 2, 0xFF5A3B25, 0xFF3E8E3A, 0xFF6B4A30);
		for (int i = 0; i < 10; i++) {
			float k = (i / 10f + p) % 1f;
			shard(m, sin(i * 2.7f) * 12, -k * 34, cos(i * 1.9f) * 8, 1.3f, i + p * 5, alpha(0xB8FFC8, (1 - k) * up));
		}
	}

	private static void frost(Mesh m, float p, Random r) {
		if (p < 0.68f) {
			float grow = out(p * 3);
			for (int i = 0; i < 13; i++) {
				float a = i * 2.4f, rad = i == 0 ? 0 : 6 + r.nextFloat() * 6, h = (i == 0 ? 36 : 12 + r.nextFloat() * 20) * grow;
				m.push();
				m.translate(cos(a) * rad, 0, sin(a) * rad);
				m.rotateY(-a);
				m.rotateZ((r.nextFloat() - 0.3f) * 0.35f);
				float w = i == 0 ? 5 : 1.8f + r.nextFloat() * 1.6f;
				m.glow(-w, -h * 0.7f, -w, w, 0, w, alpha(0x7FD4FF, i == 0 ? 0.4f : 0.65f));
				m.glow(-w * 0.6f, -h * 0.9f, -w * 0.6f, w * 0.6f, -h * 0.7f, w * 0.6f, alpha(0xB8E8FF, 0.75f));
				m.glow(-w * 0.25f, -h, -w * 0.25f, w * 0.25f, -h * 0.9f, w * 0.25f, WHITE);
				m.pop();
			}
		} else {
			float b = (p - 0.68f) / 0.32f;
			for (int i = 0; i < 60; i++) {
				float a = r.nextFloat() * TAU, start = r.nextFloat() * 30, v = 8 + r.nextFloat() * 30;
				shard(m, cos(a) * (6 + v * b), Math.min(-1, -start - 14 * b + 55 * b * b), sin(a) * (6 + v * b),
					1 + r.nextFloat() * 2.5f, b * 10 + i, alpha(i % 3 == 0 ? 0xFFFFFF : 0x7FD4FF, 0.85f));
			}
		}
		ring(m, 8 + out(p) * 18, -0.3f, 0.5f, 3, 28, alpha(0xD6F4FF, 0.8f * (1 - p)));
	}

	private static void phoenix(Mesh m, float p, Random r) {
		float y = -8 - p * p * 60 - p * 8, flap = sin(p * 34) * 0.65f;
		m.push();
		m.translate(0, y, 0);
		m.rotateY(p * 3);
		m.glow(-2.5f, -4, -4, 2.5f, 2, 5, 0xFFFF9A1F);
		m.glow(-1.8f, -7, 3, 1.8f, -3, 7, 0xFFFFC53D);
		m.glow(-0.6f, -5.5f, 7, 0.6f, -4.2f, 9.5f, 0xFFFFF2B0);
		for (int i = -1; i <= 1; i++) line(m, i, 0, -4, i * 6, 8 + sin(p * 20 + i) * 3, -20, 0.9f - Math.abs(i) * 0.3f, alpha(0xFF5A1F, 0.85f));
		for (int s = -1; s <= 1; s += 2) {
			m.push();
			m.translate(s * 2.5f, -1, 0);
			m.rotateZ(s * flap);
			for (int i = 0; i < 9; i++) {
				float x = s * i * 2.6f, len = 12 - i * 0.7f;
				m.glow(x, -1 - i * 0.5f, -1, x + s * 2.6f, 1 - i * 0.5f, 2, 0xFFFFC53D);
				m.glow(x + s * 0.3f, -0.5f - i * 0.5f, -len * 0.6f, x + s * 2.2f, 0.5f - i * 0.5f, -1, 0xFFFF7A1F);
				m.glow(x + s * 0.7f, -0.3f - i * 0.5f, -len, x + s * 1.8f, 0.3f - i * 0.5f, -len * 0.6f, alpha(0xFF3B1F, 0.8f));
			}
			m.pop();
		}
		m.pop();
		for (int i = 0; i < 45; i++) {
			float k = (r.nextFloat() + p * 2) % 1f, a = r.nextFloat() * TAU;
			float yy = y + k * Math.min(-y, 40);
			shard(m, cos(a) * k * 12, yy, sin(a) * k * 12, 3 * (1 - k) + 0.3f, a + p * 9,
				alpha(k < 0.35f ? 0xFFE45C : k < 0.7f ? 0xFF8A1F : 0xD8321F, 1 - k));
		}
		ring(m, 4 + out(p) * 24, -0.3f, 0.6f, 2, 28, alpha(0xFF8A1F, 1 - p));
	}

	private static void fireworks(Mesh m, float p, Random r) {
		int[] colors = {0xFF4F8B, 0x49E0E8, 0xFFD23F, 0x7CF06A};
		for (int burst = 0; burst < 4; burst++) {
			float start = burst * 0.13f;
			float t = (p - start) / 0.6f;
			if (t < 0 || t > 1) continue;
			float x = (r.nextFloat() - 0.5f) * 34, z = (r.nextFloat() - 0.5f) * 34, top = -38 - r.nextFloat() * 18;
			if (t < 0.3f) {
				float y = out(t / 0.3f) * top;
				line(m, x, y + 9, z, x, y, z, 0.6f, alpha(colors[burst], 0.9f));
				m.cube(x, y, z, 1.8f, WHITE);
			} else {
				float b = (t - 0.3f) / 0.7f, far = out(b) * 20;
				for (int i = 0; i < 30; i++) {
					float h = 1 - 2 * (i + 0.5f) / 30, rad = (float) Math.sqrt(1 - h * h), a = i * 2.39996f;
					float dx = cos(a) * rad, dz = sin(a) * rad, drop = b * b * 12;
					line(m, x + dx * far * 0.7f, top + h * far * 0.7f + drop, z + dz * far * 0.7f,
						x + dx * far, top + h * far + drop, z + dz * far, 0.55f * (1 - b) + 0.15f,
						alpha(i % 5 == 0 ? 0xFFFFFF : colors[burst], 1 - b * b));
				}
			}
		}
	}

	private static void shockwave(Mesh m, float p) {
		for (int i = 0; i < 3; i++) {
			float t = clamp((p - i * 0.12f) / 0.65f);
			if (t <= 0 || t >= 1) continue;
			ring(m, 3 + out(t) * (46 - i * 6), -0.2f, 4 * (1 - t) + 0.4f, 2.5f, 40, alpha(i == 1 ? 0x9B4DFF : 0xE9F1FF, 1 - t));
		}
		for (int i = 0; i < 16; i++) {
			float a = i * TAU / 16, rad = out(p) * 30, h = sin(clamp(p * 1.4f) * (float) Math.PI) * (i % 2 == 0 ? 22 : 13);
			m.push();
			m.translate(cos(a) * rad, 0, sin(a) * rad);
			m.rotateY(-a);
			m.glow(-1, -h, -1, 1, 0, 1, alpha(0x9B4DFF, 0.7f));
			m.glow(-0.4f, -h - 2, -0.4f, 0.4f, -h, 0.4f, WHITE);
			m.pop();
		}
		if (p < 0.3f) m.glow(-3, -90, -3, 3, 0, 3, alpha(0xFFFFFF, 0.6f - p * 2));
	}

	public static void heart(Mesh m, float s, int color) {
		String[] shape = {".##.##.", "#######", "#######", ".#####.", "..###..", "...#..."};
		for (int y = 0; y < shape.length; y++) {
			for (int x = 0; x < 7; x++) {
				if (shape[y].charAt(x) != '#') continue;
				m.glow((x - 3.5f) * s, (y - 3) * s, -s * 0.8f, (x - 2.5f) * s, (y - 2) * s, s * 0.8f, color);
			}
		}
	}

	private static void hearts(Mesh m, float p, Random r) {
		if (p < 0.6f) {
			m.push();
			m.translate(0, -20 - p * 16, 0);
			m.rotateY(p * 10);
			heart(m, out(p * 3) * 2.6f * (1 + sin(p * 40) * 0.1f), 0xFFFF3B6B);
			m.pop();
		}
		for (int i = 0; i < 9; i++) {
			float t = clamp((p - 0.12f - i * 0.02f) * 1.4f), a = i * TAU / 9 + p * 3;
			if (t <= 0) continue;
			m.push();
			m.translate(cos(a) * (6 + out(t) * 18), -10 - t * 34 - r.nextFloat() * 8, sin(a) * (6 + out(t) * 18));
			m.rotateY(p * 8 + i);
			heart(m, 0.8f, i % 3 == 0 ? 0xFFFF9EC4 : 0xFFFF4F7E);
			m.pop();
		}
		ring(m, 6 + out(p) * 20, -0.3f, 0.5f, 1.5f, 28, alpha(0xFF7EAA, 1 - p));
	}

	private static void tornado(Mesh m, float p, Random r) {
		float grow = out(p * 2.5f);
		for (int i = 0; i < 16; i++) {
			m.push();
			m.translate(sin(p * 14 + i * 0.5f) * i * 0.25f, 0, cos(p * 11 + i * 0.5f) * i * 0.25f);
			m.rotateY(p * 30 + i * 0.6f);
			float rad = (3 + i * 1.15f) * grow;
			for (int k = 0; k < 6; k++) {
				m.rotateY(TAU / 6);
				m.glow(-rad * 0.4f, -i * 3.2f - 1.4f, rad, rad * 0.4f, -i * 3.2f, rad + 1.2f,
					alpha(i % 2 == 0 ? 0xD8E2F0 : 0x9AA8C0, 0.6f));
			}
			m.pop();
		}
		for (int i = 0; i < 22; i++) {
			float k = (r.nextFloat() + p * 1.3f) % 1f, a = p * 26 + i * 1.3f, rad = (6 + k * 20) * grow;
			shard(m, cos(a) * rad, -k * 50, sin(a) * rad, 1.6f + r.nextFloat() * 1.5f, a * 2, i % 2 == 0 ? 0xFF6B4A30 : 0xFF3E8E3A);
		}
	}

	private static void coins(Mesh m, float p, Random r) {
		for (int i = 0; i < 40; i++) {
			float delay = r.nextFloat() * 0.15f, a = r.nextFloat() * TAU, v = 6 + r.nextFloat() * 28, up = 55 + r.nextFloat() * 55;
			float t = p - delay;
			if (t < 0) continue;
			float y = -14 - up * t + 105 * t * t;
			boolean landed = y > -0.6f;
			float fly = landed ? Math.min(t, (up + (float) Math.sqrt(up * up + 420 * 13.4f)) / 210) : t;
			m.push();
			m.translate(cos(a) * v * fly, Math.min(-0.6f, y), sin(a) * v * fly);
			m.rotateY(a + (landed ? 0 : p * 20));
			if (landed) m.rotateX(1.5708f);
			m.glow(-1.8f, -1.2f, -0.4f, 1.8f, 1.2f, 0.4f, 0xFFF5B81F);
			m.glow(-1.2f, -1.8f, -0.4f, 1.2f, 1.8f, 0.4f, 0xFFF5B81F);
			m.glow(-0.4f, -1, -0.55f, 0.4f, 1, 0.55f, 0xFFFFF0A0);
			m.pop();
		}
		if (p < 0.25f) ring(m, 2 + p * 80, -12, 1, 2, 28, alpha(0xFFE45C, 1 - p * 4));
	}

	private static void angel(Mesh m, float p, Random r) {
		float open = out(p * 2.5f);
		m.glow(-9 * open, -100, -9 * open, 9 * open, 0, 9 * open, alpha(0xFFF4C0, 0.16f));
		m.glow(-4 * open, -100, -4 * open, 4 * open, 0, 4 * open, alpha(0xFFFFFF, 0.25f));
		m.push();
		m.translate(0, -20 - out(p) * 14, 0);
		for (int s = -1; s <= 1; s += 2) {
			m.push();
			m.translate(s * 2, 0, 0);
			m.rotateZ(s * (1.1f - open * 1.3f + sin(p * 20) * 0.12f));
			for (int i = 0; i < 10; i++) {
				float x = s * i * 2.5f, top = -i * 1.3f + Math.max(0, i - 6) * 2.4f, len = i < 6 ? 9 + i * 1.5f : 16 - (i - 6) * 2.5f;
				m.glow(x, top, -0.7f, x + s * 2.5f, top + 2.6f, 0.7f, WHITE);
				m.glow(x + s * 0.2f, top + 2.6f, -0.45f, x + s * 2.2f, top + len * 0.7f, 0.45f, 0xFFF4F1E4);
				m.glow(x + s * 0.5f, top + len * 0.7f, -0.3f, x + s * 1.8f, top + len, 0.3f, 0xFFE8DCB0);
			}
			m.pop();
		}
		ring(m, 5.5f, -12, 1, 1.4f, 20, 0xFFFFE45C);
		m.pop();
		for (int i = 0; i < 28; i++) {
			float k = (r.nextFloat() + p) % 1f, a = i * 2.4f + p * 3;
			shard(m, cos(a) * (8 + i % 5 * 3), -k * 60, sin(a) * (8 + i % 5 * 3), 1.2f, a, alpha(0xFFF0A0, (1 - k) * open));
		}
	}

	/** die Figur zerbricht in Wuerfel */
	private static void shatter(Mesh m, float p, Random r) {
		int[] colors = {0xFF35D6E8, 0xFF9B4DFF, 0xFFF0F0F5};
		for (int x = -2; x < 2; x++) {
			for (int y = 0; y < 11; y++) {
				float px = x * 3.4f + 1.7f, py = -y * 3 - 1.5f;
				float t = clamp((p - 0.12f - (10 - y) * 0.012f) / 0.88f);
				float vx = px * 2.4f + (r.nextFloat() - 0.5f) * 30, vz = (r.nextFloat() - 0.5f) * 44, up = r.nextFloat() * 30;
				float yy = Math.min(-1.5f, py - up * t + 70 * t * t);
				shard(m, px + vx * t, yy, vz * t, 3.1f * (1 - t * 0.5f), t * (6 + r.nextFloat() * 8),
					alpha(colors[r.nextInt(3)], p < 0.12f ? p * 6 : 0.95f));
			}
		}
		if (p > 0.1f && p < 0.35f) ring(m, (p - 0.1f) * 150, -16, 0.8f, 1.5f, 32, alpha(0xFFFFFF, (0.35f - p) * 4));
	}

	private static void meteor(Mesh m, float p, Random r) {
		float impact = 0.38f;
		if (p < impact) {
			float t = p / impact, x = 46 * (1 - t), y = -92 * (1 - t) - 4;
			shard(m, x, y, 0, 11, p * 30, 0xFF4A2A1E);
			shard(m, x, y, 0, 8, -p * 41, 0xFFB8461F);
			for (int i = 1; i < 14; i++) {
				shard(m, x + i * 2.6f, y - i * 5.2f, sin(i + p * 60) * i * 0.3f, 10 - i * 0.6f, p * 20 + i,
					alpha(i < 5 ? 0xFFE45C : i < 9 ? 0xFF8A1F : 0x55505A, 0.7f - i * 0.04f));
			}
		} else {
			float b = (p - impact) / (1 - impact);
			if (b < 0.35f) shard(m, 0, -4, 0, 8 + b * 90, b * 6, alpha(0xFFB02E, 0.7f - b * 2));
			ring(m, 4 + out(b) * 42, -0.2f, 3 * (1 - b) + 0.3f, 3, 36, alpha(0xFF8A1F, 1 - b));
			for (int i = 0; i < 11; i++) {
				float a = i * TAU / 11, len = 10 + r.nextFloat() * 14;
				line(m, cos(a) * 3, -0.4f, sin(a) * 3, cos(a + 0.25f) * len, -0.4f, sin(a + 0.25f) * len, 0.6f, alpha(0xFF5A1F, 1 - b));
			}
			debris(m, b, r, 34, 38, -2, 3, 0xFF4A2A1E, 0xFF6E5A4A, 0xFFFF8A1F);
			for (int i = 0; i < 12; i++) {
				float k = clamp(b * 1.2f - i * 0.02f);
				shard(m, sin(i * 2.1f) * 9 * k, -k * (14 + i * 3), cos(i * 1.7f) * 9 * k, 3 + k * 6, i + k, alpha(0x4A4650, 0.55f * (1 - k)));
			}
		}
	}

	private static void sakura(Mesh m, float p, Random r) {
		float grow = out(p * 2);
		for (int i = 0; i < 80; i++) {
			float k = (r.nextFloat() + p * (0.6f + r.nextFloat() * 0.5f)) % 1f;
			float a = r.nextFloat() * TAU + p * 9, rad = (7 + sin(k * 3.14f) * 17) * grow;
			m.push();
			m.translate(cos(a) * rad, -k * 46, sin(a) * rad);
			m.rotateY(a * 2);
			m.rotateX(p * 14 + i);
			m.glow(-1.4f, -0.15f, -1, 1.4f, 0.15f, 1, i % 4 == 0 ? 0xFFFFFFFF : i % 4 == 1 ? 0xFFFF8FBF : 0xFFFFB7D5);
			m.pop();
		}
		ring(m, 10 + p * 12, -0.3f, 0.5f, 1.5f, 32, alpha(0xFFB7D5, 1 - p));
	}
}
