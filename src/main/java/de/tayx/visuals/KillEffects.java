package de.tayx.visuals;


/**
 * Die Kill-Animationen als reine Mathematik: Punkte in Bloecken relativ zu den Fuessen (y nach oben).
 * Welt (Partikel) und 3D-Vorschau benutzen dieselben Punkte.
 */
public class KillEffects {
	public static final int DURATION = 24;
	/** Farbe je Partikelart, Reihenfolge wie in Combat.PARTICLES */
	public static final int[] COLORS = {0xFFFF9A2E, 0xFF49E0E8, 0xFFF4F4FF, 0xFFFF5C8A, 0xFF7CF06A,
		0xFF8FE3FF, 0xFFD9D9E0, 0xFFFFFFFF, 0xFFFFB7D5, 0xFFE8D94A};
	private static final int FLAME = 0, SOUL = 1, ROD = 2, HEART = 3, TOTEM = 4, SPARK = 5, CLOUD = 6, SNOW = 7,
		CHERRY = 8, FIREWORK = 9;

	public interface Sink {
		void point(double x, double y, double z, int kind);
	}

	public static void emit(int tick, Sink out) {
		Modules.Group style = Modules.group("killfx.style");
		for (int i = 0; i < style.options().length; i++) {
			if (style.selected(i)) frame(i, tick, out);
		}
	}

	private static void ring(Sink out, int count, double radius, double y, double turn, int kind) {
		for (int i = 0; i < count; i++) {
			double a = turn + i * Math.PI * 2 / count;
			out.point(Math.cos(a) * radius, y, Math.sin(a) * radius, kind);
		}
	}

	private static void sphere(Sink out, int count, double radius, double y, int kind) {
		for (int i = 0; i < count; i++) {
			double h = 1 - 2 * (i + 0.5) / count, r = Math.sqrt(1 - h * h), a = i * 2.39996;
			out.point(Math.cos(a) * r * radius, y + h * radius, Math.sin(a) * r * radius, kind);
		}
	}

	private static void frame(int type, int tick, Sink out) {
		double t = tick / (double) DURATION;
		switch (type) {
			case 0 -> { // Explosion
				if (tick % 2 == 0 && tick < 14) sphere(out, 18, 0.2 + t * 2.2, 1, FLAME);
			}
			case 1 -> { // Tornado
				for (int i = 0; i < 4; i++) {
					double a = tick * 0.7 + i * Math.PI / 2, y = (t * 2.4 + i * 0.15) % 2.6;
					out.point(Math.cos(a) * (0.3 + y * 0.35), y, Math.sin(a) * (0.3 + y * 0.35), ROD);
				}
			}
			case 2 -> { // Seele steigt auf
				out.point(Math.sin(tick * 0.5) * 0.25, 0.8 + t * 2.4, Math.cos(tick * 0.5) * 0.25, SOUL);
				if (tick % 3 == 0) ring(out, 4, 0.35, 0.8 + t * 2, tick * 0.2, SOUL);
			}
			case 3 -> { // Herzen
				if (tick % 3 == 0) ring(out, 5, 0.6 + t * 0.6, 0.6 + t * 1.6, tick * 0.3, HEART);
			}
			case 4 -> { // Blitz
				if (tick < 6) {
					for (int i = 0; i < 16; i++) {
						double off = ((i * 7 + tick * 3) % 5 - 2) * 0.12;
						out.point(off, i * 0.28, -off * 0.7, SPARK);
					}
				}
			}
			case 5 -> { // Feuerwerk
				if (tick < 8) out.point(0, 1 + tick * 0.22, 0, FIREWORK);
				else if (tick == 8 || tick == 12) sphere(out, 36, (tick - 6) * 0.22, 2.8, FIREWORK);
			}
			case 6 -> { // Totem
				if (tick % 2 == 0 && tick < 18) {
					ring(out, 6, 0.3 + t, t * 2.2, tick * 0.4, TOTEM);
				}
			}
			case 7 -> { // Schockwelle
				if (tick < 14 && tick % 2 == 0) ring(out, 24, 0.3 + tick * 0.18, 0.1, 0, CLOUD);
			}
			case 8 -> { // Schneesturm
				for (int i = 0; i < 4; i++) {
					double a = i * 1.57 + tick * 0.35, r = 0.4 + (i + tick) % 4 * 0.25;
					out.point(Math.cos(a) * r, 2.4 - t * 2.2 + i * 0.1, Math.sin(a) * r, SNOW);
				}
			}
			default -> { // Bluete
				if (tick % 3 == 0) {
					ring(out, 8, 0.2 + t * 1.4, 1.2 + Math.sin(t * Math.PI) * 0.8, tick * 0.15, CHERRY);
				}
			}
		}
	}
}
