package de.tayx.visuals;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public class Config {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static Config instance;

	public boolean titleScreen = true;
	public int menuKey = 344;  // Right Shift
	public int zoomKey = 67;   // C
	public int theme = 0;
	/** Modul-ID -> an/aus */
	public Map<String, Boolean> enabled = new HashMap<>();
	/** Einstellung -> Index (Einzelauswahl) oder Bitmaske (Mehrfachauswahl) */
	public Map<String, Integer> values = new HashMap<>();
	/** Pack-Mixer: Kategorie -> Pack */
	public Map<String, String> mix = new HashMap<>();
	/** FPS Boost: alte Grafikeinstellungen zum Zuruecksetzen */
	public Map<String, String> backup = new HashMap<>();

	public static Config get() {
		if (instance == null) instance = read(file("tayxvisuals"));
		if (instance == null) instance = new Config();
		return instance;
	}

	public static boolean on(String id) {
		if (id.equals("menu")) return get().titleScreen;
		Boolean value = get().enabled.get(id);
		if (value != null) return value;
		Modules.Module module = Modules.byId(id);
		return module != null && module.def();
	}

	public static void toggle(String id) {
		if (id.equals("menu")) get().titleScreen = !get().titleScreen;
		else get().enabled.put(id, !on(id));
		save();
	}

	public static int value(String key, int def) {
		Integer value = get().values.get(key);
		return value == null ? def : value;
	}

	private static Path file(String name) {
		return FabricLoader.getInstance().getConfigDir().resolve(name + ".json");
	}

	private static Config read(Path path) {
		try {
			if (!Files.exists(path)) return null;
			Config c = GSON.fromJson(Files.readString(path), Config.class);
			if (c == null) return null;
			if (c.enabled == null) c.enabled = new HashMap<>();
			if (c.values == null) c.values = new HashMap<>();
			if (c.mix == null) c.mix = new HashMap<>();
			if (c.backup == null) c.backup = new HashMap<>();
			return c;
		} catch (Exception e) {
			return null;
		}
	}

	private void write(Path path) {
		try {
			Files.createDirectories(path.getParent());
			Files.writeString(path, GSON.toJson(this));
		} catch (Exception e) {
			System.err.println("[Tayx Visuals] Could not save config: " + e);
		}
	}

	public static void save() {
		get().write(file("tayxvisuals"));
	}

	public static void saveSlot(int slot) {
		get().write(file("tayxvisuals-slot" + slot));
	}

	public static boolean loadSlot(int slot) {
		Config c = read(file("tayxvisuals-slot" + slot));
		if (c == null) return false;
		c.backup = get().backup; // gemerkte Originalwerte behalten
		instance = c;
		save();
		return true;
	}
}
