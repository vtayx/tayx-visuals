package de.tayx.visuals.gui;

import de.tayx.visuals.Config;
import de.tayx.visuals.Cosmetics;
import de.tayx.visuals.HitSounds;
import de.tayx.visuals.PackMixer;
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
	private static final String[] TABS = {"Modules", "Configs", "Keybinds"};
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
		toggle(0, "Hit Sound", "Spielt einen Sound bei jedem Treffer", () -> c().hitSound, () -> c().hitSound = !c().hitSound);
		choice(0, "Sound", "Klicken zum Wechseln und Anhoeren",
			() -> HitSounds.NAMES[Math.floorMod(c().sound, HitSounds.NAMES.length)],
			() -> { c().sound = (c().sound + 1) % HitSounds.NAMES.length; HitSounds.play(true); });
		choice(0, "Lautstaerke", "Lautstaerke vom Hit Sound", () -> c().volume + "%",
			() -> { c().volume = c().volume >= 100 ? 25 : c().volume + 25; HitSounds.play(true); });
		choice(0, "Tonhoehe", "Tief bis hoch", () -> HitSounds.PITCHES[Math.floorMod(c().pitch, 4)] + "x",
			() -> { c().pitch = (c().pitch + 1) % 4; HitSounds.play(true); });

		modules.add(new Module(1, "Cape", "Tayx Cape, nur du siehst es", () -> c().cape, () -> c().cape = !c().cape,
			() -> Cosmetics.CAPE_NAMES[Math.floorMod(c().capeColor, Cosmetics.CAPE_NAMES.length)],
			() -> c().capeColor = (c().capeColor + 1) % Cosmetics.CAPE_NAMES.length));
		toggle(1, "Heiligenschein", "Partikelring ueber dem Kopf (F5)", () -> c().halo, () -> c().halo = !c().halo);
		toggle(1, "Herzen", "Herzen-Spur hinter dir (F5)", () -> c().hearts, () -> c().hearts = !c().hearts);
		toggle(1, "Flammen", "Flamme kreist um deine Fuesse (F5)", () -> c().flames, () -> c().flames = !c().flames);

		toggle(3, "FPS Anzeige", "Zeigt deine FPS oben links", () -> c().fps, () -> c().fps = !c().fps);
		toggle(3, "Koordinaten", "Zeigt XYZ", () -> c().coords, () -> c().coords = !c().coords);
		toggle(3, "Keystrokes", "WASD und CPS auf dem Bildschirm", () -> c().keystrokes, () -> c().keystrokes = !c().keystrokes);
		toggle(3, "Zoom", "Taste gedrueckt halten", () -> c().zoom, () -> c().zoom = !c().zoom);
		toggle(3, "Hauptmenue", "Tayx Startbildschirm", () -> c().titleScreen, () -> c().titleScreen = !c().titleScreen);
		choice(3, "Akzentfarbe", "Farbe vom Menue", () -> Draw.ACCENT_NAMES[Math.floorMod(c().accent, 4)],
			() -> c().accent = (c().accent + 1) % 4);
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
		g.getMatrices().pushMatrix();
		g.getMatrices().translate(ox, oy);
		g.getMatrices().scale(scale, scale);

		Draw.round(g, 0, 0, W, H, 0xF4121215);
		g.fillGradient(2, 2, W - 2, 90, Draw.accent(0x1C), 0x00000000);
		g.fill(105, 34, 106, H - 8, 0x30FFFFFF);

		// Kopfzeile
		logo(g, 10, 12);
		Draw.scaled(g, "TAYX VISUALS", 24, 13, 0.9f, 0xFFFFFFFF, true);
		Draw.round(g, 148, 6, 196, 22, 0xFF1C1C21);
		for (int i = 0; i < TABS.length; i++) {
			int x = 151 + i * 64;
			if (i == tab) Draw.round(g, x, 8, 62, 18, Draw.accent(0x45));
			g.drawCenteredTextWithShadow(textRenderer, TABS[i], x + 31, 13, i == tab ? 0xFFFFFFFF : 0xFF9A9AA4);
		}
		Draw.round(g, W - 28, 7, 20, 20, Draw.in(mx, my, W - 28, 7, 20, 20) ? 0xFF4A2226 : 0xFF1C1C21);
		g.drawCenteredTextWithShadow(textRenderer, "x", W - 18, 13, 0xFFFFFFFF);

		sidebar(g, mx, my);

		if (tab == 1) configs(g, mx, my);
		else if (tab == 2) keybinds(g, mx, my);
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
		Draw.round(g, 8, 36, 90, 18, 0xFF1C1C21);
		Draw.text(g, search.isEmpty() ? "Suchen..." : Draw.trim(search, 78), 13, 41, search.isEmpty() ? 0xFF77777F : 0xFFFFFFFF);
		g.fill(14, 62, 92, 63, 0x30FFFFFF);
		for (int i = 0; i < CATS.length; i++) {
			int y = 70 + i * 23;
			final int index = i;
			boolean active = i == cat && tab == 0;
			if (active) Draw.round(g, 8, y, 90, 20, Draw.accent(0x50));
			else if (Draw.in(mx, my, 8, y, 90, 20)) Draw.round(g, 8, y, 90, 20, 0x20FFFFFF);
			Draw.text(g, CATS[i], 14, y + 6, active ? 0xFFFFFFFF : 0xFFAAAAB4);
			long count = i == MIXER ? PackMixer.packs().size() : modules.stream().filter(m -> m.cat() == index).count();
			Draw.scaled(g, String.valueOf(count), 87, y + 7, 0.75f, 0xFF77777F, false);
		}
		Draw.round(g, 8, H - 40, 90, 32, 0xFF1C1C21);
		if (skin != null) PlayerSkinDrawer.draw(g, skin.get(), 13, H - 35, 22);
		Draw.scaled(g, Draw.trim(client.getSession().getUsername(), 70), 40, H - 33, 0.85f, 0xFFFFFFFF, true);
		Draw.scaled(g, "Tayx Visuals 1.0", 40, H - 21, 0.65f, 0xFF8A8A94, false);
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
		title(g, CATS[cat], "Modules", list.size() + " Module - " + enabled + " aktiv");

		Draw.round(g, 360, 52, 88, 18, 0xFF1C1C21);
		Draw.round(g, onlyInUse ? 392 : 362, 54, onlyInUse ? 54 : 28, 14, Draw.accent(0x55));
		Draw.text(g, "All", 369, 57, 0xFFFFFFFF);
		Draw.text(g, "In Use", 402, 57, 0xFFFFFFFF);

		scroll = Math.max(0, Math.min(scroll, list.size() - 6));
		for (int i = 0; i + scroll < list.size() && i < 6; i++) {
			Module m = list.get(i + scroll);
			int y = 76 + i * 35;
			Draw.round(g, 112, y, 336, 31, Draw.in(mx, my, 112, y, 336, 31) ? 0xFF222228 : 0xFF1A1A1F);
			Draw.text(g, m.name(), 120, y + 6, 0xFFFFFFFF);
			Draw.scaled(g, m.desc(), 120, y + 19, 0.75f, 0xFF8A8A94, false);
			if (m.value() != null) {
				Draw.round(g, 338, y + 7, 66, 17, Draw.accent(0x35));
				g.drawCenteredTextWithShadow(textRenderer, m.value().get(), 371, y + 12, 0xFFFFFFFF);
			}
			if (m.enabled() != null) {
				boolean on = m.enabled().getAsBoolean();
				Draw.round(g, 414, y + 9, 26, 13, on ? Draw.accent() : 0xFF35353D);
				Draw.round(g, on ? 428 : 416, y + 11, 10, 9, on ? 0xFF121215 : 0xFFCCCCD4);
			}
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
			Draw.round(g, x, y, 52, 51, Draw.in(mx, my, x, y, 52, 51) ? 0xFF26262E : 0xFF1A1A1F);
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

		String[] buttons = {"Anwenden", "Zuruecksetzen", "Neu scannen", "Ordner"};
		for (int i = 0; i < buttons.length; i++) {
			int x = 112 + i * 85;
			Draw.round(g, x, 260, 81, 17, i == 0 ? Draw.accent(0x80) : 0xFF26262E);
			g.drawCenteredTextWithShadow(textRenderer, buttons[i], x + 40, 265, 0xFFFFFFFF);
		}
		String info = !status.isEmpty() ? status
			: PackMixer.packs().isEmpty() ? "Keine Packs gefunden - lege .zip Packs in den Ordner"
			: "Mausrad: scrollen - danach auf Anwenden klicken";
		Draw.scaled(g, info, 112, 280, 0.7f, 0xFF8A8A94, false);
	}

	private void configs(DrawContext g, double mx, double my) {
		title(g, "Deine", "Configs", status.isEmpty() ? "3 Speicherplaetze" : status);
		for (int i = 0; i < 3; i++) {
			int y = 76 + i * 35;
			Draw.round(g, 112, y, 336, 31, 0xFF1A1A1F);
			Draw.text(g, "Config " + (i + 1), 120, y + 12, 0xFFFFFFFF);
			Draw.round(g, 300, y + 7, 66, 17, Draw.accent(0x55));
			g.drawCenteredTextWithShadow(textRenderer, "Speichern", 333, y + 12, 0xFFFFFFFF);
			Draw.round(g, 374, y + 7, 66, 17, 0xFF35353D);
			g.drawCenteredTextWithShadow(textRenderer, "Laden", 407, y + 12, 0xFFFFFFFF);
		}
	}

	private void keybinds(DrawContext g, double mx, double my) {
		title(g, "Deine", "Keybinds", "Klicken, dann neue Taste druecken");
		String[] names = {"ClickGUI oeffnen", "Zoom"};
		int[] keys = {c().menuKey, c().zoomKey};
		for (int i = 0; i < 2; i++) {
			int y = 76 + i * 35;
			Draw.round(g, 112, y, 336, 31, 0xFF1A1A1F);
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
			if (Draw.in(mx, my, 151 + i * 64, 8, 62, 18)) {
				tab = i;
				status = "";
				waiting = 0;
				return true;
			}
		}
		for (int i = 0; i < CATS.length; i++) {
			if (Draw.in(mx, my, 8, 70 + i * 23, 90, 20)) {
				cat = i;
				tab = 0;
				scroll = 0;
				status = "";
				return true;
			}
		}
		if (tab == 1) {
			for (int i = 0; i < 3; i++) {
				int y = 76 + i * 35 + 7;
				if (Draw.in(mx, my, 300, y, 66, 17)) {
					Config.saveSlot(i);
					status = "Config " + (i + 1) + " gespeichert";
				} else if (Draw.in(mx, my, 374, y, 66, 17)) {
					status = Config.loadSlot(i) ? "Config " + (i + 1) + " geladen" : "Dieser Platz ist leer";
				}
			}
		} else if (tab == 2) {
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
				status = "Ausgewaehlt - jetzt auf Anwenden klicken";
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
			status = PackMixer.packs().size() + " Packs gefunden";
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
