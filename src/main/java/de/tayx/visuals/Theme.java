package de.tayx.visuals;

/** Farben fuer ClickGUI und Hauptmenue. */
public record Theme(String name, int accent, int bg, int panel, int row, int hover) {
	public static final Theme[] ALL = {
		new Theme("Gold", 0xFFE8B923, 0xF4121215, 0xFF1C1C21, 0xFF1A1A1F, 0xFF26262E),
		new Theme("Purple", 0xFFB565FF, 0xF4150C22, 0xFF231436, 0xFF1F1230, 0xFF311D4A),
		new Theme("Ocean", 0xFF35C2FF, 0xF40A1420, 0xFF112234, 0xFF0F1E2E, 0xFF183049),
		new Theme("Crimson", 0xFFFF4D5E, 0xF4170B0E, 0xFF281218, 0xFF221015, 0xFF371A21),
		new Theme("Emerald", 0xFF3DE08F, 0xF40A1611, 0xFF11261C, 0xFF0F2118, 0xFF183527),
		new Theme("Sakura", 0xFFFF8FC8, 0xF41B1019, 0xFF2E1B2A, 0xFF281724, 0xFF402538),
		new Theme("Mono", 0xFFE8E8EE, 0xF4090909, 0xFF171717, 0xFF131313, 0xFF232323),
		new Theme("Rainbow", 0, 0xF4101014, 0xFF1C1C24, 0xFF18181F, 0xFF262632)
	};

	public static Theme get() {
		return ALL[Math.floorMod(Config.get().theme, ALL.length)];
	}

	/** Aktuelle Akzentfarbe, Rainbow wechselt laufend. */
	public int color() {
		if (accent != 0) return accent;
		float hue = (System.currentTimeMillis() % 6000L) / 6000f;
		return 0xFF000000 | java.awt.Color.HSBtoRGB(hue, 0.6f, 1f);
	}
}
