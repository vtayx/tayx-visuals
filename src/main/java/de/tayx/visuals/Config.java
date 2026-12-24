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

	public boolean hitSound = true;
	public int sound = 0;
	public int volume = 75;
	public int pitch = 1;

	public boolean cape = false;
	public int capeColor = 0;
	public boolean halo = false;
	public boolean wings = false;
	public int wingColor = 0;
	public boolean glasses = false;
	public int glassesColor = 2;
	public boolean backpack = false;
	public int backpackColor = 3;
	public boolean pet = false;
	public int petType = 0;
	public boolean hearts = false;
	public boolean flames = false;

	public boolean fps = true;
	public boolean coords = false;
	public boolean keystrokes = false;
	public boolean zoom = true;

	/** Kategorie-ID -> Pack-Dateiname */
	public Map<String, String> mix = new HashMap<>();

	public static Config get() {
		if (instance == null) instance = read(file("tayxvisuals"));
		if (instance == null) instance = new Config();
		return instance;
	}

	private static Path file(String name) {
		return FabricLoader.getInstance().getConfigDir().resolve(name + ".json");
	}

	private static Config read(Path path) {
		try {
			if (!Files.exists(path)) return null;
			Config c = GSON.fromJson(Files.readString(path), Config.class);
			if (c != null && c.mix == null) c.mix = new HashMap<>();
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
			System.err.println("[Tayx Visuals] Config nicht gespeichert: " + e);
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
		instance = c;
		save();
		return true;
	}
}
