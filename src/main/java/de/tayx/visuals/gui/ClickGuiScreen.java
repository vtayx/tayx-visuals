package de.tayx.visuals.gui;

import de.tayx.visuals.Config;
import de.tayx.visuals.Cosmetics;
import de.tayx.visuals.HitSounds;
import de.tayx.visuals.PackMixer;
import de.tayx.visuals.Theme;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.PlayerSkinDrawer;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.player.SkinTextures;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.Util;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

public class ClickGuiScreen extends Screen {
	private static final int W = 460, H = 290;
	private static final String[] TABS = {"Modules", "Themes", "Configs", "Keybinds"};
	private static final String[] CATS = {"Hit Sounds", "Cosmetics", "Pack Mixer", "Essentials"};
	private static final int MIXER = 2;
	private static int tab, cat, mixCat;

	/** enabled/toggle = Schalter, value/cycle = Auswahlknopf; beides optional */
	private record Module(int cat, String name, String desc, BooleanSupplier enabled, Runnable toggle,
						  Supplier<String> value, Runnable cycle) {}

	private final Screen parent;
	private final List<Module> modules = new ArrayList<>();
	private Supplier<SkinTextures> skin;
	private String search = "";
	private String status = "";
	private boolean onlyInUse;
	private int scroll;
	private int waiting; // 1 = Menuetaste, 2 = Zoomtaste
	private float scale = 1;
	private long lastFrame = System.nanoTime();
	private float dt;
	private float open;
	private float listAnim;
	private float tabX = -1, catY = -1;
	private final java.util.Map<String, Float> anim = new java.util.HashMap<>();
	private float ox, oy;

	public ClickGuiScreen(Screen parent) {
		super(Text.literal("Tayx Visuals"));
		this.parent = parent;
		buildModules();
	}

	private static Config c() {
		return Config.get();
	}

	private void toggle(int cat, String name, String desc, BooleanSupplier on, Runnable toggle) {
		modules.add(new Module(cat, name, desc, on, toggle, null, null));
	}

	private void choice(int cat, String name, String desc, Supplier<String> value, Runnable cycle) {
		modules.add(new Module(cat, name, desc, null, null, value, cycle));
	}

	private void buildModules() {
		toggle(0, "Hit Sound", "Plays a sound on every hit", () -> c().hitSound, () -> c().hitSound = !c().hitSound);
		choice(0, "Sound", "Click to switch and preview",
			() -> HitSounds.NAMES[Math.floorMod(c().sound, HitSounds.NAMES.length)],
			() -> { c().sound = (c().sound + 1) % HitSounds.NAMES.length; HitSounds.play(true); });
		choice(0, "Volume", "Hit sound volume", () -> c().volume + "%",
			() -> { c().volume = c().volume >= 100 ? 25 : c().volume + 25; HitSounds.play(true); });
		choice(0, "Pitch", "Low to high", () -> HitSounds.PITCHES[Math.floorMod(c().pitch, 4)] + "x",
			() -> { c().pitch = (c().pitch + 1) % 4; HitSounds.play(true); });

		modules.add(new Module(1, "Cape", "Tayx cape, only you can see it", () -> c().cape, () -> c().cape = !c().cape,
			() -> Cosmetics.CAPE_NAMES[Math.floorMod(c().capeColor, Cosmetics.CAPE_NAMES.length)],
			() -> c().capeColor = (c().capeColor + 1) % Cosmetics.CAPE_NAMES.length));
		modules.add(new Module(1, "Wings", "Flapping 3D wings (F5)", () -> c().wings, () -> c().wings = !c().wings,
			() -> Cosmetics.colorName(c().wingColor), () -> c().wingColor = (c().wingColor + 1) % 6));
		modules.add(new Module(1, "Glasses", "Glasses with colored lenses (F5)", () -> c().glasses, () -> c().glasses = !c().glasses,
			() -> Cosmetics.colorName(c().glassesColor), () -> c().glassesColor = (c().glassesColor + 1) % 6));
		modules.add(new Module(1, "Backpack", "A backpack with straps (F5)", () -> c().backpack, () -> c().backpack = !c().backpack,
			() -> Cosmetics.colorName(c().backpackColor), () -> c().backpackColor = (c().backpackColor + 1) % 6));
		modules.add(new Module(1, "Pet", "Floats next to your shoulder (F5)", () -> c().pet, () -> c().pet = !c().pet,
			() -> Cosmetics.PET_NAMES[Math.floorMod(c().petType, 3)], () -> c().petType = (c().petType + 1) % 3));
		toggle(1, "Halo", "Spinning halo over your head (F5)", () -> c().halo, () -> c().halo = !c().halo);
		toggle(1, "Hearts", "Heart trail behind you (F5)", () -> c().hearts, () -> c().hearts = !c().hearts);
		toggle(1, "Flames", "A flame circles your feet (F5)", () -> c().flames, () -> c().flames = !c().flames);

		toggle(3, "FPS Display", "Shows your FPS top left", () -> c().fps, () -> c().fps = !c().fps);
		toggle(3, "Coordinates", "Shows XYZ", () -> c().coords, () -> c().coords = !c().coords);
		toggle(3, "Keystrokes", "WASD and CPS on screen", () -> c().keystrokes, () -> c().keystrokes = !c().keystrokes);
		toggle(3, "Zoom", "Hold the zoom key", () -> c().zoom, () -> c().zoom = !c().zoom);
		toggle(3, "Main Menu", "Tayx title screen", () -> c().titleScreen, () -> c().titleScreen = !c().titleScreen);
	}

	private List<Module> visible() {
		String q = search.toLowerCase();
		return modules.stream()
			.filter(m -> m.cat() == cat)
			.filter(m -> m.name().toLowerCase().contains(q))
			.filter(m -> !onlyInUse || m.enabled() == null || m.enabled().getAsBoolean())
			.toList();
	}

	private List<PackMixer.Pack> mixPacks() {
		String id = PackMixer.CATEGORIES.get(mixCat).id();
		String q = search.toLowerCase();
		return PackMixer.packs().stream()
			.filter(p -> p.categories().contains(id) && p.title().toLowerCase().contains(q))
			.toList();
	}

	@Override
	protected void init() {
		lastFrame = System.nanoTime();
		scale = Math.min(1.25f, Math.min((width - 12f) / W, (height - 12f) / H));
		ox = (width - W * scale) / 2;
		oy = (height - H * scale) / 2;
		skin = client.getSkinProvider().supplySkinTextures(client.getGameProfile(), false);
	}

	@Override
	public void renderBackground(DrawContext g, int mouseX, int mouseY, float delta) {
		if (client.world == null) g.fill(0, 0, width, height, 0xFF0B0B0E);
		else g.fill(0, 0, width, height, 0x90000000);
	}

	@Override
	public void render(DrawContext g, int mouseX, int mouseY, float delta) {
		double mx = (mouseX - ox) / scale, my = (mouseY - oy) / scale;
		PackMixer.loadBudget = 3;
		long now = System.nanoTime();
		dt = Math.min(0.05f, (now - lastFrame) / 1_000_000_000f);
		lastFrame = now;
		open = Math.min(1f, open + dt * 4.5f);
		listAnim = Math.min(1f, listAnim + dt * 2.5f);
		// Oeffnen: leicht hineinzoomen mit kleinem Ueberschwinger
		float t = open - 1;
		float pop = 0.82f + 0.18f * (1 + 2.7f * t * t * t + 1.7f * t * t);
		g.getMatrices().pushMatrix();
		g.getMatrices().translate(width / 2f, height / 2f);
		g.getMatrices().scale(scale * pop, scale * pop);
		g.getMatrices().translate(-W / 2f, -H / 2f);

		Draw.round(g, 0, 0, W, H, Theme.get().bg());
		g.fillGradient(2, 2, W - 2, 90, Draw.accent(0x1C), 0x00000000);
		g.fill(105, 34, 106, H - 8, 0x30FFFFFF);

		// Kopfzeile
		logo(g, 10, 12);
		Draw.scaled(g, "TAYX VISUALS", 24, 13, 0.9f, 0xFFFFFFFF, true);
		Draw.round(g, 140, 6, 260, 22, Theme.get().panel());
		tabX = tabX < 0 ? 143 + tab * 64 : Draw.approach(tabX, 143 + tab * 64, dt, 16);
		Draw.round(g, Math.round(tabX), 8, 62, 18, Draw.accent(0x55));
		for (int i = 0; i < TABS.length; i++) {
			int x = 143 + i * 64;
			g.drawCenteredTextWithShadow(textRenderer, TABS[i], x + 31, 13, i == tab ? 0xFFFFFFFF : 0xFF9A9AA4);
		}
		Draw.round(g, W - 28, 7, 20, 20, Draw.in(mx, my, W - 28, 7, 20, 20) ? 0xFF4A2226 : Theme.get().panel());
		g.drawCenteredTextWithShadow(textRenderer, "x", W - 18, 13, 0xFFFFFFFF);

		sidebar(g, mx, my);

		if (tab == 1) themes(g, mx, my);
		else if (tab == 2) configs(g, mx, my);
		else if (tab == 3) keybinds(g, mx, my);
		else if (cat == MIXER) mixer(g, mx, my);
		else moduleList(g, mx, my);

		g.getMatrices().popMatrix();
	}

	private void logo(DrawContext g, int x, int y) {
		for (int i = 0; i < 5; i++) {
			g.fill(x + 4 - i, y + i, x + 5 + i, y + i + 1, Draw.accent());
			g.fill(x + 4 - i, y + 8 - i, x + 5 + i, y + 9 - i, Draw.accent());
		}
	}

	private void sidebar(DrawContext g, double mx, double my) {
		Draw.round(g, 8, 36, 90, 18, Theme.get().panel());
		Draw.text(g, search.isEmpty() ? "Search..." : Draw.trim(search, 78), 13, 41, search.isEmpty() ? 0xFF77777F : 0xFFFFFFFF);
		g.fill(14, 62, 92, 63, 0x30FFFFFF);
		float targetY = 70 + cat * 23;
		catY = catY < 0 ? targetY : Draw.approach(catY, targetY, dt, 16);
		if (tab == 0) Draw.round(g, 8, Math.round(catY), 90, 20, Draw.accent(0x55));
		for (int i = 0; i < CATS.length; i++) {
			int y = 70 + i * 23;
			final int index = i;
			boolean active = i == cat && tab == 0;
			if (!active && Draw.in(mx, my, 8, y, 90, 20)) Draw.round(g, 8, y, 90, 20, 0x20FFFFFF);
			Draw.text(g, CATS[i], 14, y + 6, active ? 0xFFFFFFFF : 0xFFAAAAB4);
			long count = i == MIXER ? PackMixer.packs().size() : modules.stream().filter(m -> m.cat() == index).count();
			Draw.scaled(g, String.valueOf(count), 87, y + 7, 0.75f, 0xFF77777F, false);
		}
		Draw.round(g, 8, H - 40, 90, 32, Theme.get().panel());
		if (skin != null) PlayerSkinDrawer.draw(g, skin.get(), 13, H - 35, 22);
		Draw.scaled(g, Draw.trim(client.getSession().getUsername(), 70), 40, H - 33, 0.85f, 0xFFFFFFFF, true);
		Draw.scaled(g, "Tayx Visuals 1.1", 40, H - 21, 0.65f, 0xFF8A8A94, false);
	}

	private void title(DrawContext g, String grey, String white, String sub) {
		Draw.scaled(g, grey, 112, 39, 1.6f, 0xFF8E8E98, true);
		int offset = (int) (textRenderer.getWidth(Text.literal(grey + " ").formatted(net.minecraft.util.Formatting.BOLD)) * 1.6f);
		Draw.scaled(g, white, 112 + offset, 39, 1.6f, 0xFFFFFFFF, true);
		Draw.scaled(g, sub, 112, 57, 0.8f, 0xFF8A8A94, false);
	}

	private void moduleList(DrawContext g, double mx, double my) {
		List<Module> list = visible();
		long enabled = list.stream().filter(m -> m.enabled() != null && m.enabled().getAsBoolean()).count();
		title(g, CATS[cat], "Modules", list.size() + " modules - " + enabled + " enabled");

		Draw.round(g, 360, 52, 88, 18, Theme.get().panel());
		Draw.round(g, onlyInUse ? 392 : 362, 54, onlyInUse ? 54 : 28, 14, Draw.accent(0x55));
		Draw.text(g, "All", 369, 57, 0xFFFFFFFF);
		Draw.text(g, "In Use", 402, 57, 0xFFFFFFFF);

		scroll = Math.max(0, Math.min(scroll, list.size() - 6));
		for (int i = 0; i + scroll < list.size() && i < 6; i++) {
			Module m = list.get(i + scroll);
			int y = 76 + i * 35;
			float in = Math.max(0, Math.min(1, listAnim * 2.5f - i * 0.18f));
			float slide = (1 - in) * (1 - in) * (1 - in) * 360;
			g.getMatrices().pushMatrix();
			g.getMatrices().translate(slide, 0f);
			float hover = animate("h" + m.name(), Draw.in(mx, my, 112, y, 336, 31) ? 1 : 0, 14);
			Draw.round(g, 112, y, 336, 31, Draw.mix(Theme.get().row(), Theme.get().hover(), hover));
			g.fill(112, y + 15 - (int) (hover * 9), 114, y + 16 + (int) (hover * 9), Draw.accent((int) (hover * 255)));
			Draw.text(g, m.name(), 120, y + 6, 0xFFFFFFFF);
			Draw.scaled(g, m.desc(), 120, y + 19, 0.75f, 0xFF8A8A94, false);
			if (m.value() != null) {
				Draw.round(g, 338, y + 7, 66, 17, Draw.accent(0x35));
				g.drawCenteredTextWithShadow(textRenderer, m.value().get(), 371, y + 12, 0xFFFFFFFF);
			}
			if (m.enabled() != null) {
				float on = animate("s" + m.name(), m.enabled().getAsBoolean() ? 1 : 0, 14);
				Draw.round(g, 414, y + 9, 26, 13, Draw.mix(0xFF45454F, Draw.accent(), on));
				Draw.round(g, 416 + Math.round(12 * on), y + 11, 10, 9, Draw.mix(0xFFDDDDE4, 0xFF121215, on));
			}
			g.getMatrices().popMatrix();
		}
	}

	private float animate(String key, float target, float speed) {
		float value = Draw.approach(anim.getOrDefault(key, target), target, dt, speed);
		anim.put(key, value);
		return value;
	}

	private void themes(DrawContext g, double mx, double my) {
		title(g, "Your", "Themes", "Click a theme to use it");
		for (int i = 0; i < Theme.ALL.length; i++) {
			Theme theme = Theme.ALL[i];
			int x = 112 + (i % 2) * 170, y = 76 + (i / 2) * 44;
			float hover = animate("t" + i, Draw.in(mx, my, x, y, 166, 40) ? 1 : 0, 14);
			int lift = Math.round(hover * 2);
			if (theme == Theme.get()) Draw.round(g, x - 1, y - 1 - lift, 168, 42, theme.color());
			Draw.round(g, x, y - lift, 166, 40, theme.bg() | 0xFF000000);
			Draw.round(g, x + 8, y + 8 - lift, 24, 24, theme.color());
			Draw.text(g, theme.name(), x + 40, y + 10 - lift, 0xFFFFFFFF);
			Draw.round(g, x + 40, y + 24 - lift, 50, 8, theme.panel());
			Draw.round(g, x + 94, y + 24 - lift, 30, 8, theme.hover());
		}
	}

	private void mixer(DrawContext g, double mx, double my) {
		List<PackMixer.Category> cats = PackMixer.CATEGORIES;
		PackMixer.Category current = cats.get(mixCat);
		List<PackMixer.Pack> list = mixPacks();
		title(g, "Tayx Visuals", "Mixer", current.name() + " - " + list.size() + " Styles");

		for (int i = 0; i < cats.size(); i++) {
			int x = 112 + i * 19;
			if (i == mixCat) Draw.round(g, x, 68, 18, 20, Draw.accent(0x70));
			else if (Draw.in(mx, my, x, 68, 18, 20)) Draw.round(g, x, 68, 18, 20, 0x25FFFFFF);
			g.drawItem(new ItemStack(cats.get(i).icon()), x + 1, 70);
		}

		String chosen = c().mix.get(current.id());
		int rows = (list.size() + 1 + 5) / 6;
		scroll = Math.max(0, Math.min(scroll, rows - 3));
		for (int slot = 0; slot < 18; slot++) {
			int index = slot + scroll * 6; // 0 = Original
			if (index > list.size()) break;
			int x = 112 + (slot % 6) * 56, y = 94 + (slot / 6) * 54;
			PackMixer.Pack pack = index == 0 ? null : list.get(index - 1);
			boolean selected = pack == null ? chosen == null : pack.name().equals(chosen);
			if (selected) Draw.round(g, x - 1, y - 1, 54, 53, Draw.accent());
			Draw.round(g, x, y, 52, 51, Draw.in(mx, my, x, y, 52, 51) ? Theme.get().hover() : Theme.get().row());
			if (pack == null) {
				g.drawItem(new ItemStack(current.icon()), x + 18, y + 12);
			} else {
				PackMixer.Preview p = PackMixer.preview(pack, current);
				if (p != null) {
					// bei Animationen nur das erste Bild
					int frame = Math.min(p.width(), p.height());
					g.drawTexture(RenderPipelines.GUI_TEXTURED, p.id(), x + 10, y + 4, 0f, 0f, 32, 32,
						frame, frame, p.width(), p.height());
				}
			}
			String name = pack == null ? "Original" : pack.title();
			Draw.scaled(g, Draw.trim(name, 64), x + 3, y + 40, 0.75f, 0xFFBBBBC4, false);
		}

		String[] buttons = {"Apply", "Reset", "Rescan", "Folder"};
		for (int i = 0; i < buttons.length; i++) {
			int x = 112 + i * 85;
			Draw.round(g, x, 260, 81, 17, i == 0 ? Draw.accent(0x80) : Theme.get().hover());
			g.drawCenteredTextWithShadow(textRenderer, buttons[i], x + 40, 265, 0xFFFFFFFF);
		}
		String info = !status.isEmpty() ? status
			: PackMixer.packs().isEmpty() ? "No packs found - put .zip packs into the folder"
			: "Mouse wheel to scroll - then click Apply";
		Draw.scaled(g, info, 112, 280, 0.7f, 0xFF8A8A94, false);
	}

	private void configs(DrawContext g, double mx, double my) {
		title(g, "Your", "Configs", status.isEmpty() ? "3 save slots" : status);
		for (int i = 0; i < 3; i++) {
			int y = 76 + i * 35;
			Draw.round(g, 112, y, 336, 31, Theme.get().row());
			Draw.text(g, "Config " + (i + 1), 120, y + 12, 0xFFFFFFFF);
			Draw.round(g, 300, y + 7, 66, 17, Draw.accent(0x55));
			g.drawCenteredTextWithShadow(textRenderer, "Save", 333, y + 12, 0xFFFFFFFF);
			Draw.round(g, 374, y + 7, 66, 17, 0xFF35353D);
			g.drawCenteredTextWithShadow(textRenderer, "Load", 407, y + 12, 0xFFFFFFFF);
		}
	}

	private void keybinds(DrawContext g, double mx, double my) {
		title(g, "Your", "Keybinds", "Click, then press a new key");
		String[] names = {"Open ClickGUI", "Zoom"};
		int[] keys = {c().menuKey, c().zoomKey};
		for (int i = 0; i < 2; i++) {
			int y = 76 + i * 35;
			Draw.round(g, 112, y, 336, 31, Theme.get().row());
			Draw.text(g, names[i], 120, y + 12, 0xFFFFFFFF);
			Draw.round(g, 350, y + 7, 90, 17, Draw.accent(0x45));
			String key = waiting == i + 1 ? "..." : InputUtil.Type.KEYSYM.createFromCode(keys[i]).getLocalizedText().getString();
			g.drawCenteredTextWithShadow(textRenderer, Draw.trim(key, 86), 395, y + 12, 0xFFFFFFFF);
		}
	}

	@Override
	public boolean mouseClicked(Click click, boolean doubled) {
		if (click.button() != 0) return false;
		double mx = (click.x() - ox) / scale, my = (click.y() - oy) / scale;
		if (Draw.in(mx, my, W - 28, 7, 20, 20)) {
			close();
			return true;
		}
		for (int i = 0; i < TABS.length; i++) {
			if (Draw.in(mx, my, 143 + i * 64, 8, 62, 18)) {
				tab = i;
				listAnim = 0;
				status = "";
				waiting = 0;
				return true;
			}
		}
		for (int i = 0; i < CATS.length; i++) {
			if (Draw.in(mx, my, 8, 70 + i * 23, 90, 20)) {
				cat = i;
				tab = 0;
				listAnim = 0;
				scroll = 0;
				status = "";
				return true;
			}
		}
		if (tab == 1) {
			for (int i = 0; i < Theme.ALL.length; i++) {
				if (Draw.in(mx, my, 112 + (i % 2) * 170, 76 + (i / 2) * 44, 166, 40)) {
					c().theme = i;
					Config.save();
				}
			}
		} else if (tab == 2) {
			for (int i = 0; i < 3; i++) {
				int y = 76 + i * 35 + 7;
				if (Draw.in(mx, my, 300, y, 66, 17)) {
					Config.saveSlot(i);
					status = "Config " + (i + 1) + " saved";
				} else if (Draw.in(mx, my, 374, y, 66, 17)) {
					status = Config.loadSlot(i) ? "Config " + (i + 1) + " loaded" : "This slot is empty";
				}
			}
		} else if (tab == 3) {
			for (int i = 0; i < 2; i++) {
				if (Draw.in(mx, my, 350, 76 + i * 35 + 7, 90, 17)) waiting = i + 1;
			}
		} else if (cat == MIXER) {
			clickMixer(mx, my);
		} else {
			clickModules(mx, my);
		}
		return true;
	}

	private void clickModules(double mx, double my) {
		if (Draw.in(mx, my, 362, 54, 28, 14)) onlyInUse = false;
		if (Draw.in(mx, my, 392, 54, 54, 14)) onlyInUse = true;
		List<Module> list = visible();
		for (int i = 0; i + scroll < list.size() && i < 6; i++) {
			Module m = list.get(i + scroll);
			int y = 76 + i * 35;
			if (!Draw.in(mx, my, 112, y, 336, 31)) continue;
			if (m.cycle() != null && (m.toggle() == null || Draw.in(mx, my, 338, y + 7, 66, 17))) m.cycle().run();
			else if (m.toggle() != null) m.toggle().run();
			Config.save();
		}
	}

	private void clickMixer(double mx, double my) {
		for (int i = 0; i < PackMixer.CATEGORIES.size(); i++) {
			if (Draw.in(mx, my, 112 + i * 19, 68, 18, 20)) {
				mixCat = i;
				scroll = 0;
				status = "";
				return;
			}
		}
		List<PackMixer.Pack> list = mixPacks();
		String id = PackMixer.CATEGORIES.get(mixCat).id();
		for (int slot = 0; slot < 18; slot++) {
			int index = slot + scroll * 6;
			if (index > list.size()) break;
			if (Draw.in(mx, my, 112 + (slot % 6) * 56, 94 + (slot / 6) * 54, 52, 51)) {
				if (index == 0) c().mix.remove(id);
				else c().mix.put(id, list.get(index - 1).name());
				status = "Selected - now click Apply";
				Config.save();
				return;
			}
		}
		if (Draw.in(mx, my, 112, 260, 81, 17)) {
			status = PackMixer.apply();
		} else if (Draw.in(mx, my, 197, 260, 81, 17)) {
			c().mix.clear();
			Config.save();
			status = PackMixer.apply();
		} else if (Draw.in(mx, my, 282, 260, 81, 17)) {
			PackMixer.scan();
			status = PackMixer.packs().size() + " packs found";
		} else if (Draw.in(mx, my, 367, 260, 81, 17)) {
			Util.getOperatingSystem().open(client.getResourcePackDir());
		}
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
		scroll = Math.max(0, scroll - (int) Math.signum(vertical));
		return true;
	}

	@Override
	public boolean keyPressed(KeyInput input) {
		if (waiting != 0) {
			if (input.key() != 256) { // Esc bricht ab
				if (waiting == 1) c().menuKey = input.key();
				else c().zoomKey = input.key();
				Config.save();
			}
			waiting = 0;
			return true;
		}
		if (input.key() == c().menuKey) {
			close();
			return true;
		}
		if (input.key() == 259 && !search.isEmpty()) { // Backspace
			search = search.substring(0, search.length() - 1);
			return true;
		}
		return super.keyPressed(input);
	}

	@Override
	public boolean charTyped(CharInput input) {
		if (input.isValidChar() && search.length() < 24) {
			search += input.asString();
			scroll = 0;
		}
		return true;
	}

	@Override
	public void removed() {
		Config.save();
	}

	@Override
	public void close() {
		client.setScreen(parent);
	}

	@Override
	public boolean shouldPause() {
		return false;
	}
}
