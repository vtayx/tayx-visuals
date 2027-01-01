package de.tayx.visuals;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.resource.ResourcePackManager;
import net.minecraft.util.Identifier;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/** Sucht Texturen in deinen Packs und baut daraus das Pack "TayxMix". */
public class PackMixer {
	/** files: relativ zu assets/minecraft/textures/, die erste vorhandene ist die Vorschau */
	public record Category(String id, String name, Item icon, String... files) {}

	public record Pack(String name, Path path, List<String> categories) {
		public String title() {
			return name.replaceAll("§.", "").replaceAll("\\.zip$", "").trim();
		}
	}

	public record Preview(Identifier id, int width, int height) {}

	public static final List<Category> CATEGORIES = List.of(
		new Category("crystal", "CRYSTALS", Items.END_CRYSTAL, "item/end_crystal.png", "entity/end_crystal/end_crystal.png"),
		new Category("obsidian", "OBSIDIAN", Items.OBSIDIAN, "block/obsidian.png", "block/crying_obsidian.png"),
		new Category("anchor", "ANCHOR", Items.RESPAWN_ANCHOR, "block/respawn_anchor_side0.png", "block/respawn_anchor_side1.png",
			"block/respawn_anchor_side2.png", "block/respawn_anchor_side3.png", "block/respawn_anchor_side4.png",
			"block/respawn_anchor_top.png", "block/respawn_anchor_top_off.png", "block/respawn_anchor_bottom.png"),
		new Category("glowstone", "GLOWSTONE", Items.GLOWSTONE, "block/glowstone.png"),
		new Category("totem", "TOTEMS", Items.TOTEM_OF_UNDYING, "item/totem_of_undying.png"),
		new Category("sword", "SWORDS", Items.DIAMOND_SWORD, "item/diamond_sword.png", "item/netherite_sword.png",
			"item/iron_sword.png", "item/golden_sword.png", "item/stone_sword.png", "item/wooden_sword.png", "item/copper_sword.png"),
		new Category("apple", "GOLDEN APPLES", Items.GOLDEN_APPLE, "item/golden_apple.png", "item/enchanted_golden_apple.png"),
		new Category("pearl", "PEARLS", Items.ENDER_PEARL, "item/ender_pearl.png"),
		new Category("xp", "XP BOTTLES", Items.EXPERIENCE_BOTTLE, "item/experience_bottle.png", "entity/experience_orb.png"),
		new Category("armor", "ARMOR", Items.DIAMOND_CHESTPLATE, "item/diamond_chestplate.png", "item/diamond_helmet.png",
			"item/diamond_leggings.png", "item/diamond_boots.png", "item/netherite_chestplate.png", "item/netherite_helmet.png",
			"item/netherite_leggings.png", "item/netherite_boots.png", "entity/equipment/humanoid/diamond.png",
			"entity/equipment/humanoid_leggings/diamond.png", "entity/equipment/humanoid/netherite.png",
			"entity/equipment/humanoid_leggings/netherite.png"),
		new Category("bow", "BOWS", Items.BOW, "item/bow.png", "item/bow_pulling_0.png", "item/bow_pulling_1.png",
			"item/bow_pulling_2.png", "item/crossbow_standby.png", "item/crossbow_pulling_0.png", "item/crossbow_pulling_1.png",
			"item/crossbow_pulling_2.png", "item/crossbow_arrow.png", "item/arrow.png"),
		new Category("mace", "MACE", Items.MACE, "item/mace.png"),
		new Category("pickaxe", "PICKAXE", Items.NETHERITE_PICKAXE, "item/netherite_pickaxe.png", "item/diamond_pickaxe.png"),
		new Category("axe", "AXES", Items.NETHERITE_AXE, "item/netherite_axe.png", "item/diamond_axe.png"),
		new Category("web", "COBWEBS", Items.COBWEB, "block/cobweb.png"),
		new Category("shield", "SHIELDS", Items.SHIELD, "entity/shield_base_nopattern.png", "entity/shield_base.png"),
		new Category("grass", "GRASS", Items.GRASS_BLOCK, "block/grass_block_side.png", "block/grass_block_top.png",
			"block/grass_block_side_overlay.png", "block/dirt.png")
	);

	private static final String OUTPUT = "TayxMix";
	private static final String MARKER = "tayx_generated.txt";
	private static final String ROOT = "assets/minecraft/textures/";
	private static final Map<String, Preview> PREVIEWS = new HashMap<>();
	private static final List<Pack> packs = new ArrayList<>();
	private static boolean scanned;
	private static int textureCounter;
	public static int loadBudget;

	private static Path dir() {
		return MinecraftClient.getInstance().getResourcePackDir();
	}

	public static List<Pack> packs() {
		if (!scanned) scan();
		return packs;
	}

	public static void scan() {
		scanned = true;
		packs.clear();
		for (Preview p : PREVIEWS.values()) {
			if (p != null) MinecraftClient.getInstance().getTextureManager().destroyTexture(p.id());
		}
		PREVIEWS.clear();
		if (!Files.isDirectory(dir())) return;
		try (Stream<Path> list = Files.list(dir())) {
			list.sorted().forEach(path -> {
				String name = path.getFileName().toString();
				if (name.startsWith(OUTPUT)) return;
				boolean zip = name.toLowerCase().endsWith(".zip");
				if (!zip && !Files.isDirectory(path)) return;
				List<String> found = new ArrayList<>();
				try (ZipFile z = zip ? new ZipFile(path.toFile()) : null) {
					String inner = z != null ? inner(z) : "";
					for (Category c : CATEGORIES) {
						for (String file : c.files()) {
							if (z != null ? z.getEntry(inner + ROOT + file) != null : Files.exists(path.resolve(ROOT + file))) {
								found.add(c.id());
								break;
							}
						}
					}
				} catch (IOException e) {
					System.err.println("[Tayx Visuals] Pack nicht lesbar: " + name);
				}
				if (!found.isEmpty()) packs.add(new Pack(name, path, found));
			});
		} catch (IOException e) {
			System.err.println("[Tayx Visuals] Scan fehlgeschlagen: " + e);
		}
	}

	/** "" oder "Ordner/", falls das Pack in der ZIP noch einmal in einem Ordner steckt */
	private static String inner(ZipFile zip) {
		if (zip.getEntry("pack.mcmeta") != null) return "";
		return zip.stream().map(ZipEntry::getName)
			.filter(n -> n.endsWith("/pack.mcmeta") && n.indexOf('/') == n.lastIndexOf('/'))
			.findFirst().map(n -> n.substring(0, n.length() - "pack.mcmeta".length())).orElse("");
	}

	private static byte[] read(Pack pack, String relative) throws IOException {
		if (Files.isDirectory(pack.path())) {
			Path file = pack.path().resolve(relative);
			return Files.exists(file) ? Files.readAllBytes(file) : null;
		}
		try (ZipFile zip = new ZipFile(pack.path().toFile())) {
			ZipEntry entry = zip.getEntry(inner(zip) + relative);
			if (entry == null) return null;
			try (InputStream in = zip.getInputStream(entry)) {
				return in.readAllBytes();
			}
		}
	}

	/** Vorschaubild, pro Frame werden nur wenige neu geladen. */
	public static Preview preview(Pack pack, Category category) {
		String key = category.id() + "/" + pack.name();
		if (PREVIEWS.containsKey(key)) return PREVIEWS.get(key);
		if (loadBudget <= 0) return null;
		loadBudget--;
		Preview result = null;
		try {
			for (String file : category.files()) {
				byte[] data = read(pack, ROOT + file);
				if (data == null) continue;
				NativeImage image = NativeImage.read(new ByteArrayInputStream(data));
				Identifier id = Identifier.of("tayxvisuals", "preview/" + textureCounter++);
				result = new Preview(id, image.getWidth(), image.getHeight());
				MinecraftClient.getInstance().getTextureManager()
					.registerTexture(id, new NativeImageBackedTexture(() -> "tayx preview", image));
				break;
			}
		} catch (Exception e) {
			System.err.println("[Tayx Visuals] Vorschau fehlgeschlagen: " + pack.name() + " " + e);
		}
		PREVIEWS.put(key, result);
		return result;
	}

	/** Schreibt die Auswahl in resourcepacks/TayxMix und aktiviert es. Gibt eine Statusmeldung zurueck. */
	public static String apply() {
		MinecraftClient client = MinecraftClient.getInstance();
		Path out = dir().resolve(OUTPUT);
		try {
			if (Files.exists(out) && !Files.exists(out.resolve(MARKER))) {
				// unbekannter Ordner: nicht loeschen, nur zur Seite legen
				Files.move(out, dir().resolve(OUTPUT + "-old-" + System.currentTimeMillis()));
			}
			delete(out);
			// zuerst die Markierung, damit auch ein halb fertiger Ordner erkannt wird
			Files.createDirectories(out);
			Files.writeString(out.resolve(MARKER), "Generated by Tayx Visuals.");
			int count = 0;
			Map<String, String> mix = Config.get().mix;
			for (Category c : CATEGORIES) {
				String chosen = mix.get(c.id());
				for (Pack pack : packs()) {
					if (!pack.name().equals(chosen)) continue;
					for (String file : c.files()) {
						for (String relative : new String[]{ROOT + file, ROOT + file + ".mcmeta"}) {
							byte[] data = read(pack, relative);
							if (data == null) continue;
							Path target = out.resolve(relative);
							Files.createDirectories(target.getParent());
							Files.write(target, data);
							count++;
						}
					}
				}
			}
			if (count > 0) {
				Files.writeString(out.resolve("pack.mcmeta"),
					"{\"pack\":{\"description\":\"Tayx Visuals Mix\",\"pack_format\":75,\"min_format\":65,\"max_format\":999}}");
			}
			if (count == 0) delete(out);
			ResourcePackManager manager = client.getResourcePackManager();
			List<String> before = List.copyOf(client.options.resourcePacks);
			manager.scanPacks();
			List<String> enabled = new ArrayList<>(manager.getEnabledIds());
			enabled.remove("file/" + OUTPUT);
			if (count > 0) enabled.add("file/" + OUTPUT);
			manager.setEnabledProfiles(enabled);
			client.options.refreshResourcePacks(manager);
			if (before.equals(client.options.resourcePacks)) client.reloadResources();
			return count > 0 ? "Mix applied (" + count + " files)" : "Mix removed";
		} catch (IOException e) {
			return "Error: " + e.getMessage();
		}
	}

	private static void delete(Path root) throws IOException {
		if (!Files.exists(root)) return;
		try (Stream<Path> walk = Files.walk(root)) {
			for (Path p : walk.sorted(Comparator.reverseOrder()).toList()) Files.delete(p);
		}
	}
}
