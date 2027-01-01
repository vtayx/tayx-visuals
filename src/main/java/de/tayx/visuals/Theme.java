package de.tayx.visuals;

/** Farben fuer ClickGUI und Hauptmenue, mit weichem Wechsel. */
public record Theme(String name, int accent, int accent2, int bg, int panel, int row, int hover) {
	public static final Theme[] ALL = {
		of("Gold", 0xFFE8B923, 0xFFFF7A18),
		of("Purple", 0xFFB565FF, 0xFF5B4BFF),
		of("Ocean", 0xFF35C2FF, 0xFF1E5BFF),
		of("Crimson", 0xFFFF4D5E, 0xFFB3124F),
		of("Emerald", 0xFF3DE08F, 0xFF0FA3A3),
		of("Sakura", 0xFFFF8FC8, 0xFFC56BFF),
		of("Mono", 0xFFE8E8EE, 0xFF6E6E78),
		of("Rainbow", 0, 0),
		of("Sunset", 0xFFFF8A3D, 0xFFFF3D81),
		of("Ice", 0xFFA8E8FF, 0xFF6C8CFF),
		of("Toxic", 0xFFB6FF2E, 0xFF00C46A),
		of("Galaxy", 0xFF7C7CFF, 0xFFD04BFF),
		of("Aurora", 0xFF5CFFC9, 0xFF8A5CFF),
		of("Lava", 0xFFFF5A1F, 0xFFFFC01F),
		of("Neon", 0xFFFF2FD6, 0xFF2FF3FF),
		of("Abyss", 0xFF2F7BFF, 0xFF00E0B8),
		of("Candy", 0xFFFF6FA8, 0xFF6FE3FF),
		of("Blood", 0xFFE0122F, 0xFF4A0010),
		of("Mint", 0xFF8CFFD9, 0xFF4FB6FF),
		of("Royal", 0xFF8F6BFF, 0xFFFFD25A),
		of("Vapor", 0xFFFF71CE, 0xFF01CDFE),
		of("Forest", 0xFF7BD66A, 0xFF1F7A4D),
		of("Peach", 0xFFFFB08A, 0xFFFF6A88),
		of("Plasma", 0xFFC13CFF, 0xFFFF4040)
	};

	/** echtes Schwarz wie auf OLED, die Flaechen nur leicht in der Themenfarbe */
	private static Theme of(String name, int accent, int accent2) {
		int tint = accent == 0 ? 0xFF8888AA : accent;
		return new Theme(name, accent, accent2, 0xFF000000, mix(0xFF0D0D10, tint, 0.07f),
			mix(0xFF0A0A0C, tint, 0.05f), mix(0xFF17171C, tint, 0.16f));
	}

	/** zweite Farbe fuer die fliessenden Lichter */
	public int second() {
		if (accent2 != 0) return accent2;
		float hue = (System.currentTimeMillis() % 6000L) / 6000f + 0.33f;
		return 0xFF000000 | java.awt.Color.HSBtoRGB(hue, 0.7f, 1f);
	}

	private static final long FADE = 450;
	private static Theme from, shown;
	private static int target = -1;
	private static long changedAt;

	public static int selected() {
		return Math.floorMod(Config.get().theme, ALL.length);
	}

	/** Das sichtbare Theme, waehrend eines Wechsels gemischt. */
	public static Theme get() {
		int index = selected();
		long now = System.currentTimeMillis();
		if (index != target) {
			from = shown == null ? ALL[index] : shown;
			target = index;
			changedAt = now;
		}
		Theme to = ALL[index];
		float t = Math.min(1f, (now - changedAt) / (float) FADE);
		shown = new Theme(to.name(), mix(from.color(), to.color(), t), mix(from.second(), to.second(), t), mix(from.bg(), to.bg(), t),
			mix(from.panel(), to.panel(), t), mix(from.row(), to.row(), t), mix(from.hover(), to.hover(), t));
		if (t >= 1) shown = to;
		return shown;
	}

	private static int mix(int a, int b, float t) {
		int out = 0;
		for (int shift = 0; shift < 32; shift += 8) {
			int x = (a >>> shift) & 255, y = (b >>> shift) & 255;
			out |= (int) (x + (y - x) * t) << shift;
		}
		return out;
	}

	/** Aktuelle Akzentfarbe, Rainbow wechselt laufend. */
	public int color() {
		if (accent != 0) return accent;
		float hue = (System.currentTimeMillis() % 6000L) / 6000f;
		return 0xFF000000 | java.awt.Color.HSBtoRGB(hue, 0.6f, 1f);
	}
}
