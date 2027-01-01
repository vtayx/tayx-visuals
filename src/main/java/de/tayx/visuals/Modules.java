package de.tayx.visuals;

import java.util.ArrayList;
import java.util.List;

/** Liste aller Module und ihrer Einstellungen. */
public class Modules {
	public static final String[] CATEGORIES = {"Cosmetics", "Effects", "HUD", "Visual", "Pack Mixer", "Utility"};
	public static final int MIXER = 4;

	public static final String[] COLOR_NAMES = {"Purple", "Gold", "Black", "Red", "White", "Blue", "Green", "Pink", "Cyan", "Orange", "Rainbow", "Custom"};
	public static final int[] COLORS = {0xFF9B4DFF, 0xFFE8B923, 0xFF2A2A30, 0xFFE0394B, 0xFFF0F0F5,
		0xFF3B82F6, 0xFF3DDC6B, 0xFFFF7EC1, 0xFF35D6E8, 0xFFFF8A2B, 0xFFFF4FD8, 0xFF9B4DFF};
	public static final int RAINBOW = 10;
	public static final int CUSTOM = 11;
	public static final String OWNER = "7clanqueue";
	private static final String[] DEVS = {"tp5qy", "tpadelete", "Bob1xZz"};

	private static final String[] FRIENDS = {"kofi_6"};

	/** "OWNER", "DEV", "FRIEND" oder null */
	public static String role(String name) {
		if (name.equalsIgnoreCase(OWNER)) return "OWNER";
		for (String dev : DEVS) if (name.equalsIgnoreCase(dev)) return "DEV";
		for (String friend : FRIENDS) if (name.equalsIgnoreCase(friend)) return "FRIEND";
		return null;
	}

	public static int roleColor(String role) {
		return "OWNER".equals(role) ? 0xFFFFD84A : "DEV".equals(role) ? 0xFF49E0E8 : 0xFF7CF06A;
	}

	public static int hue(float h) {
		h = (h % 1 + 1) % 1 * 6;
		float x = 1 - Math.abs(h % 2 - 1);
		float r = h < 1 || h >= 5 ? 1 : h < 2 || h >= 4 ? x : 0;
		float g = h >= 1 && h < 3 ? 1 : h < 1 ? x : h < 4 ? x : 0;
		float b = h >= 3 && h < 5 ? 1 : h >= 2 && h < 3 ? x : h >= 5 ? x : 0;
		return 0xFF000000 | (int) (r * 255) << 16 | (int) (g * 255) << 8 | (int) (b * 255);
	}

	public enum Preview { NONE, PLAYER, KILL }

	/** multi = mehrere gleichzeitig waehlbar */
	public record Group(String key, String label, String[] options, boolean multi, int def) {
		public boolean color() {
			return options == COLOR_NAMES;
		}

		public boolean selected(int index) {
			return multi ? (Config.value(key, def) & (1 << index)) != 0 : index() == index;
		}

		public int index() {
			return Math.floorMod(Config.value(key, def), options.length);
		}

		public void click(int index) {
			int next = multi ? Config.value(key, def) ^ (1 << index) : index;
			Config.get().values.put(key, next);
			Config.save();
		}

		public int argb() {
			if (index() == CUSTOM) return custom();
			return index() == RAINBOW ? hue(System.currentTimeMillis() % 4000 / 4000f) : COLORS[index()];
		}

		/** selbst gemischter Farbton */
		public int custom() {
			return 0xFF000000 | Config.value(key + ".custom", 0x9B4DFF);
		}
	}

	public record Module(String id, int cat, String name, String desc, boolean def, Preview preview, List<Group> groups) {}

	public static final List<Module> ALL = new ArrayList<>();

	private static Group multi(String key, String label, String... options) {
		return new Group(key, label, options, true, 1);
	}

	private static Group one(String key, String label, int def, String... options) {
		return new Group(key, label, options, false, def);
	}

	private static Group color(String key, int def) {
		return new Group(key, "Color", COLOR_NAMES, false, def);
	}

	private static void add(String id, int cat, String name, String desc, boolean def, Preview preview, Group... groups) {
		ALL.add(new Module(id, cat, name, desc, def, preview, List.of(groups)));
	}

	public static Module byId(String id) {
		for (Module m : ALL) if (m.id().equals(id)) return m;
		return null;
	}

	public static Group group(String key) {
		for (Module m : ALL) {
			for (Group g : m.groups()) if (g.key().equals(key)) return g;
		}
		throw new IllegalArgumentException(key);
	}

	static {
		Preview p = Preview.PLAYER;
		add("wings", 0, "Wings", "Flapping 3D wings", false, p,
			multi("wings.style", "Style (pick several)", "Angel", "Demon", "Butterfly", "Crystal", "Fairy", "Phoenix", "Mecha", "Neon Blades"), color("wings.color", 4),
			one("wings.speed", "Flap speed", 1, "Slow", "Normal", "Fast"), one("wings.size", "Size", 1, "Small", "Normal", "Big"));
		add("hat", 0, "Hats", "3D hats and ears", false, p,
			multi("hat.style", "Style (pick several)", "Top Hat", "Crown", "Santa", "Cat Ears", "Bunny Ears", "Horns", "Witch", "Headphones"),
			color("hat.color", 3));
		add("face", 0, "Face", "Glasses, mask and more", false, p,
			multi("face.style", "Style (pick several)", "Glasses", "Shades", "Monocle", "Mask", "Beard"), color("face.color", 8));
		add("back", 0, "Back Items", "Things on your back", false, p,
			multi("back.style", "Style (pick several)", "Backpack", "Katana", "Jetpack", "Quiver"), color("back.color", 3));
		add("tail", 0, "Tail", "A wagging tail", false, p,
			multi("tail.style", "Style (pick several)", "Fox", "Devil", "Cat"), color("tail.color", 9));
		add("halo", 0, "Halo", "Spinning halo", false, p,
			multi("halo.style", "Style (pick several)", "Ring", "Double", "Spikes"), color("halo.color", 1));
		add("pet", 0, "Pets", "Little friends next to you", false, p,
			multi("pet.style", "Pets (pick several)", "Cat", "Slime", "Bee", "Ghost", "Dog", "Drone", "Mini Dragon"));
		add("aura", 0, "Aura", "3D shapes around you", false, p,
			multi("aura.style", "Style (pick several)", "Orbit", "Rings", "Crystals", "Rising", "Lightning", "Galaxy"), color("aura.color", 0));
		add("chinahat", 0, "Cone Hat", "See-through glowing hat", false, p, color("chinahat.color", 10));
		add("rankhat", 0, "Rank Straw Hat", "For Owner, Dev and Friend only", true, p);
		add("cape", 0, "Cape", "Tayx cape", false, p, color("cape.color", 0));
		add("trail", 0, "Particle Trail", "Particles behind you (F5)", false, Preview.NONE,
			multi("trail.style", "Particles (pick several)", "Hearts", "Flames", "Notes", "Sparkles", "Snow", "Cherry", "Souls"));

		add("headwear", 0, "Headwear", "Even more things for your head", false, p,
			multi("headwear.style", "Style (pick several)", "Cowboy", "Chef", "Propeller", "Antennae", "Flowers", "Mohawk"),
			color("headwear.color", 9));
		add("scarf", 0, "Scarf", "A scarf blowing in the wind", false, p, color("scarf.color", 3));
		add("chest", 0, "Chest Items", "Ties, chains and medals", false, p,
			multi("chest.style", "Style (pick several)", "Tie", "Bow Tie", "Chain", "Medal", "Belt"), color("chest.color", 3));
		add("shoulders", 0, "Shoulders", "Shoulder gear", false, p,
			multi("shoulders.style", "Style (pick several)", "Pads", "Spikes", "Lanterns"), color("shoulders.color", 1));
		add("swords", 0, "Floating Swords", "Swords circling you", false, p,
			one("swords.count", "Amount", 1, "2", "4", "6"), color("swords.color", 8));
		add("ground", 0, "Ground Circle", "Magic circle at your feet", false, p,
			multi("ground.style", "Style (pick several)", "Ring", "Star", "Pillars"), color("ground.color", 0));

		add("jumpfx", 1, "Jump Effects", "Particles when you jump", false, Preview.NONE,
			multi("jumpfx.style", "Particles (pick several)", "Cloud", "Flames", "Sparkles", "Hearts", "Souls"));
		add("landfx", 1, "Landing Effects", "Particles when you land", false, Preview.NONE,
			multi("landfx.style", "Particles (pick several)", "Cloud", "Flames", "Sparkles", "Hearts", "Souls"));
		add("stepfx", 1, "Step Effects", "Particles while you walk", false, Preview.NONE,
			multi("stepfx.style", "Particles (pick several)", "Cloud", "Flames", "Sparkles", "Hearts", "Souls"));

		add("killfx", 1, "Kill Effects", "Animation when your target dies", true, Preview.KILL,
			multi("killfx.style", "Animations (pick several)", de.tayx.visuals.model.Effects.NAMES),
			one("killfx.mode", "When several are picked", 0, "Random", "Up to 3 at once"),
			one("killfx.size", "Size", 1, "Small", "Normal", "Big"), one("killfx.speed", "Speed", 1, "Slow", "Normal", "Fast"));
		add("impact", 1, "Hit Impact", "3D slashes and sparks on your hits", false, Preview.NONE,
			one("impact.style", "Style", 0, "Slashes", "Cross", "Sparks"), color("impact.color", 8));
		add("jumpcircle", 1, "Jump Circles", "Glowing 3D circle when you jump", false, Preview.NONE, color("jumpcircle.color", 10));
		add("ribbon", 1, "Ribbon Trail", "Glowing ribbon behind you (F5)", false, Preview.NONE, color("ribbon.color", 10));
		add("killsound", 1, "Kill Sound", "Sound when your target dies", false, Preview.NONE,
			multi("killsound.style", "Sounds (random pick)", "Level Up", "Dragon", "Thunder", "Totem", "Bell"));
		add("hitsound", 1, "Hit Sounds", "Sound on every hit", true, Preview.NONE,
			multi("hitsound.style", "Sounds (random pick)", "Orb", "Pling", "Bell", "Arrow", "Amethyst", "Anvil"),
			one("hitsound.volume", "Volume", 2, "25%", "50%", "75%", "100%"),
			one("hitsound.pitch", "Pitch", 1, "Low", "Normal", "High", "Very high"));
		add("hitfx", 1, "Hit Particles", "Extra particles on hit", false, Preview.NONE,
			multi("hitfx.style", "Particles (pick several)", "Crit", "Magic", "Hearts", "Sparks", "Snow", "Notes"),
			one("hitfx.amount", "Amount", 1, "Few", "Normal", "Many"));

		add("fpsboost", 5, "FPS Boost", "Lowers costly graphics settings", false, Preview.NONE,
			new Group("fpsboost.what", "What to lower (pick several)", new String[]{"No Clouds", "Few Particles",
				"No Shadows", "Close Entities", "Flat Lighting", "Fast Leaves", "No Blending", "Less Rain", "No Vignette",
				"VSync Off", "No Menu Blur", "Fast Glass", "Hide Far Items", "Cut Particles"}, true, 16383),
			one("fpsboost.distance", "Render distance", 0, "Keep", "8 Chunks", "6 Chunks", "4 Chunks"));
		add("serverpacks", 5, "Block Server Packs", "Keeps your textures; rejoin the server", false, Preview.NONE,
			one("serverpacks.answer", "Tell the server", 0, "Pack loaded", "Declined"));
		add("border", 5, "Light Border", "Simple stripes instead of the laggy wall", false, Preview.NONE,
			one("border.style", "Show as", 0, "Stripes", "Hidden"),
			color("border.color", 3),
			one("border.displays", "Server decorations", 0, "Keep", "Hide"));
		add("packsky", 5, "No Pack Sky", "Normal sky with any texture pack", false, Preview.NONE,
			one("packsky.shaders", "Pack shaders", 0, "Block", "Keep"));
		add("hitcolor", 3, "Hit Color", "Color of the flash on hits", false, Preview.NONE,
			color("hitcolor.color", 0), one("hitcolor.strength", "Strength", 1, "Soft", "Normal", "Strong"));
		add("hitmarker", 3, "Hit Marker", "A marker flashes when you hit", false, Preview.NONE, color("hitmarker.color", 4));
		add("killbanner", 3, "Kill Banner", "Animated banner after a kill", false, Preview.NONE, color("killbanner.color", 1));
		add("screenfx", 3, "Screen Particles", "Snow, petals and more on screen", false, Preview.NONE,
			multi("screenfx.style", "Particles (pick several)", "Snow", "Petals", "Embers", "Bubbles"));
		add("speedlines", 3, "Speed Lines", "Lines at the edges while sprinting", false, Preview.NONE);
		add("hotbarglow", 3, "Hotbar Glow", "Lights up the selected slot", false, Preview.NONE, color("hotbarglow.color", 0));
		add("watermark", 2, "Watermark", "Tayx Visuals on screen", true, Preview.NONE);
		add("fps", 2, "FPS Display", "Your frames per second", true, Preview.NONE);
		add("coords", 2, "Coordinates", "Your XYZ position", false, Preview.NONE);
		add("direction", 2, "Direction", "Where you are facing", false, Preview.NONE);
		add("keys", 2, "Keystrokes", "WASD, space and clicks per second", false, Preview.NONE);
		add("clock", 2, "Clock", "Real time", false, Preview.NONE);
		add("day", 2, "Day Counter", "Current Minecraft day", false, Preview.NONE);
		add("ping", 2, "Ping", "Your connection delay", false, Preview.NONE);
		add("armor", 2, "Armor Status", "Armor and durability", false, Preview.NONE);
		add("held", 2, "Held Item", "Item in your hand", false, Preview.NONE);
		add("speed", 2, "Speed", "Blocks per second", false, Preview.NONE);
		add("session", 2, "Session Time", "How long you are playing", false, Preview.NONE);
		add("memory", 2, "Memory", "RAM used by the game", false, Preview.NONE);
		add("combo", 2, "Combo Counter", "Hits in a row", false, Preview.NONE);
		add("kills", 2, "Kill Counter", "Kills this session", false, Preview.NONE);

		add("compass", 2, "Compass Bar", "Compass at the top of the screen", false, Preview.NONE);
		add("angle", 2, "Yaw", "Your view angle", false, Preview.NONE);
		add("health", 2, "Health", "Health as a number", false, Preview.NONE);
		add("food", 2, "Food", "Hunger as a number", false, Preview.NONE);
		add("xp", 2, "XP Level", "Your experience level", false, Preview.NONE);
		add("air", 2, "Air", "Air left under water", false, Preview.NONE);
		add("arrows", 2, "Arrow Counter", "Arrows in your inventory", false, Preview.NONE);
		add("totems", 2, "Totem Counter", "Totems in your inventory", false, Preview.NONE);
		add("gapples", 2, "Apple Counter", "Golden apples in your inventory", false, Preview.NONE);
		add("pearls", 2, "Pearl Counter", "Ender pearls in your inventory", false, Preview.NONE);
		add("slots", 2, "Free Slots", "Empty inventory slots", false, Preview.NONE);
		add("nether", 2, "Portal Coords", "XZ divided and times 8", false, Preview.NONE);
		add("date", 2, "Date", "Today's date", false, Preview.NONE);

		add("vignette", 3, "Vignette", "Darker or colored screen edges", false, Preview.NONE,
			color("vignette.color", 2), one("vignette.strength", "Strength", 1, "Soft", "Normal", "Strong"));
		add("cinema", 3, "Cinematic Bars", "Black bars like in a movie", false, Preview.NONE,
			one("cinema.size", "Size", 1, "Thin", "Normal", "Wide"));
		add("tint", 3, "Color Filter", "Tints the screen", false, Preview.NONE,
			color("tint.color", 0), one("tint.strength", "Strength", 0, "Soft", "Normal", "Strong"));
		add("lowhp", 3, "Low Health Warning", "Red pulse below 3 hearts", false, Preview.NONE);
		add("durability", 3, "Durability Warning", "Warns before a tool breaks", false, Preview.NONE);

		add("crosshair", 3, "Crosshair", "Extra crosshair on top", false, Preview.NONE,
			multi("crosshair.style", "Shape (pick several)", "Dot", "Cross", "Circle", "Square"), color("crosshair.color", 6),
			one("crosshair.size", "Size", 1, "Small", "Normal", "Big"));
		add("zoom", 3, "Zoom", "Hold the zoom key", true, Preview.NONE,
			one("zoom.strength", "Strength", 1, "2x", "3x", "5x", "8x"));
		add("hudstyle", 3, "HUD Style", "Look of the HUD boxes", true, Preview.NONE,
			one("hud.back", "Background", 0, "Dark", "Accent", "None"));
		add("menufx", 3, "Menu Animations", "Effects in the menus", true, Preview.NONE,
			new Group("menufx.style", "Animations (pick several)",
				new String[]{"Particles", "Waves", "Shooting Stars", "Matrix Rain", "3D Cubes", "Glow Border", "Click Ripples"},
				true, 1 | 2 | 4 | 16 | 32 | 64));
		add("menu", 3, "Main Menu", "Tayx title screen", true, Preview.NONE);
	}
}
