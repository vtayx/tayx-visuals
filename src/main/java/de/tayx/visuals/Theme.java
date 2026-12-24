package de.tayx.visuals;

/** Farben fuer ClickGUI und Hauptmenue, mit weichem Wechsel. */
public record Theme(String name, int accent, int bg, int panel, int row, int hover) {
	public static final Theme[] ALL = {
		new Theme("Gold", 0xFFE8B923, 0xF4121215, 0xFF1C1C21, 0xFF1A1A1F, 0xFF26262E),
		new Theme("Purple", 0xFFB565FF, 0xF4150C22, 0xFF231436, 0xFF1F1230, 0xFF311D4A),
		new Theme("Ocean", 0xFF35C2FF, 0xF40A1420, 0xFF112234, 0xFF0F1E2E, 0xFF183049),
		new Theme("Crimson", 0xFFFF4D5E, 0xF4170B0E, 0xFF281218, 0xFF221015, 0xFF371A21),
		new Theme("Emerald", 0xFF3DE08F, 0xF40A1611, 0xFF11261C, 0xFF0F2118, 0xFF183527),
		new Theme("Sakura", 0xFFFF8FC8, 0xF41B1019, 0xFF2E1B2A, 0xFF281724, 0xFF402538),
		new Theme("Mono", 0xFFE8E8EE, 0xF4090909, 0xFF171717, 0xFF131313, 0xFF232323),
		new Theme("Rainbow", 0, 0xF4101014, 0xFF1C1C24, 0xFF18181F, 0xFF262632),
		new Theme("Sunset", 0xFFFF8A3D, 0xF41A0E14, 0xFF2E1720, 0xFF27131C, 0xFF42212B),
		new Theme("Ice", 0xFFA8E8FF, 0xF40E151C, 0xFF192632, 0xFF15202A, 0xFF243747),
		new Theme("Toxic", 0xFFB6FF2E, 0xF40C1008, 0xFF182010, 0xFF141B0D, 0xFF243018),
		new Theme("Galaxy", 0xFF7C7CFF, 0xF4090920, 0xFF14143A, 0xFF101030, 0xFF1F1F55)
	};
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
		shown = new Theme(to.name(), mix(from.color(), to.color(), t), mix(from.bg(), to.bg(), t),
			mix(from.panel(), to.panel(), t), mix(from.row(), to.row(), t), mix(from.hover(), to.hover(), t));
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
