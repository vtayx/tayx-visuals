package de.tayx.visuals.gui;

import de.tayx.visuals.Config;
import de.tayx.visuals.HitSounds;
import de.tayx.visuals.model.Effects;
import de.tayx.visuals.Modules;
import de.tayx.visuals.PackMixer;
import de.tayx.visuals.Theme;
import de.tayx.visuals.model.Mesh;
import de.tayx.visuals.model.Models;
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
import net.minecraft.util.Formatting;
import net.minecraft.util.Util;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

public class ClickGuiScreen extends Screen {
	private static final int W = 460, H = 290, ROWS = 6;
	private static final String[] TABS = {"Modules", "Themes", "Configs", "Keybinds"};
	private static int tab, cat, mixCat;

	/** ein anklickbarer Bereich der Detailansicht; index < 0 = Ueberschrift */
	private record Chip(Modules.Group group, int index, int x, int y, int w, int h) {}

	private final Screen parent;
	private final Map<String, Float> anim = new HashMap<>();
	private Modules.Module detail;
	private Supplier<SkinTextures> skin;
	private String search = "";
	private String status = "";
	private boolean onlyInUse;
	private boolean dragging;
	private int scroll;
	private int waiting; // 1 = Menuetaste, 2 = Zoomtaste
	private float yaw = 0.5f;
	private float scale = 1;
	private float ox, oy;
	private long lastFrame = System.nanoTime();
	private final long openedAt = System.currentTimeMillis();
	private float dt, open, listAnim;
	private float tabX = -1, catY = -1;

	public ClickGuiScreen(Screen parent) {
		super(Text.literal("Tayx Visuals"));
		this.parent = parent;
	}

	private static Config c() {
		return Config.get();
	}

	private float age() {
		return (System.currentTimeMillis() - openedAt) / 50f; // in Ticks
	}

	private List<Modules.Module> visible() {
		String q = search.toLowerCase();
		return Modules.ALL.stream()
			.filter(m -> q.isEmpty() ? m.cat() == cat : m.name().toLowerCase().contains(q))
			.filter(m -> !onlyInUse || Config.on(m.id()))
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
		scale = Math.min(1.5f, Math.min((width - 12f) / W, (height - 12f) / H));
		ox = (width - W * scale) / 2;
		oy = (height - H * scale) / 2;
		skin = client.getSkinProvider().supplySkinTextures(client.getGameProfile(), false);
	}

	@Override
	public void renderBackground(DrawContext g, int mouseX, int mouseY, float delta) {
		if (client.world == null) g.fill(0, 0, width, height, 0xFF0B0B0E);
		else g.fill(0, 0, width, height, 0x90000000);
	}

	private float animate(String key, float target, float speed) {
		float value = Draw.approach(anim.getOrDefault(key, target), target, dt, speed);
		anim.put(key, value);
		return value;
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
		float t = open - 1;
		float pop = 0.82f + 0.18f * (1 + 2.7f * t * t * t + 1.7f * t * t);
		Fx.background(g, width, height);
		g.getMatrices().pushMatrix();
		g.getMatrices().translate(width / 2f, height / 2f);
		g.getMatrices().scale(scale * pop, scale * pop);
		g.getMatrices().translate(-W / 2f, -H / 2f);

		Draw.round(g, 0, 0, W, H, Theme.get().bg());
		g.fillGradient(2, 2, W - 2, 90, Draw.accent(0x1C), 0x00000000);
		g.fill(105, 34, 106, H - 8, 0x30FFFFFF);
		Fx.border(g, 0, 0, W, H);
		header(g, mx, my);
		sidebar(g, mx, my);

		if (tab == 1) themes(g, mx, my);
		else if (tab == 2) configs(g);
		else if (tab == 3) keybinds(g);
		else if (detail != null) detail(g, mx, my);
		else if (cat == Modules.MIXER) mixer(g, mx, my);
		else moduleList(g, mx, my);

		g.getMatrices().popMatrix();
		Fx.ripples(g);
	}

	private void header(DrawContext g, double mx, double my) {
		for (int i = 0; i < 5; i++) {
			g.fill(14 - i, 12 + i, 15 + i, 13 + i, Draw.accent());
			g.fill(14 - i, 20 - i, 15 + i, 21 - i, Draw.accent());
		}
		Fx.wave(g, "TAYX VISUALS", 24, 13, 0.9f);
		Draw.round(g, 140, 6, 260, 22, Theme.get().panel());
		tabX = tabX < 0 ? 143 + tab * 64 : Draw.approach(tabX, 143 + tab * 64, dt, 16);
		Draw.round(g, Math.round(tabX), 8, 62, 18, Draw.accent(0x55));
		for (int i = 0; i < TABS.length; i++) {
			g.drawCenteredTextWithShadow(textRenderer, TABS[i], 174 + i * 64, 13, i == tab ? 0xFFFFFFFF : 0xFF9A9AA4);
		}
		Draw.round(g, W - 28, 7, 20, 20, Draw.in(mx, my, W - 28, 7, 20, 20) ? 0xFF4A2226 : Theme.get().panel());
		g.drawCenteredTextWithShadow(textRenderer, "x", W - 18, 13, 0xFFFFFFFF);
	}

	private void sidebar(DrawContext g, double mx, double my) {
		Draw.round(g, 8, 36, 90, 18, Theme.get().panel());
		Draw.text(g, search.isEmpty() ? "Search..." : Draw.trim(search, 78), 13, 41, search.isEmpty() ? 0xFF77777F : 0xFFFFFFFF);
		g.fill(14, 62, 92, 63, 0x30FFFFFF);
		float targetY = 70 + cat * 23;
		catY = catY < 0 ? targetY : Draw.approach(catY, targetY, dt, 16);
		if (tab == 0) Draw.round(g, 8, Math.round(catY), 90, 20, Draw.accent(0x55));
		for (int i = 0; i < Modules.CATEGORIES.length; i++) {
			int y = 70 + i * 23;
			final int index = i;
			boolean active = i == cat && tab == 0;
			if (!active && Draw.in(mx, my, 8, y, 90, 20)) Draw.round(g, 8, y, 90, 20, 0x20FFFFFF);
			Draw.text(g, Modules.CATEGORIES[i], 14, y + 6, active ? 0xFFFFFFFF : 0xFFAAAAB4);
			long count = i == Modules.MIXER ? PackMixer.packs().size() : Modules.ALL.stream().filter(m -> m.cat() == index).count();
			Draw.scaled(g, String.valueOf(count), 87, y + 7, 0.75f, 0xFF77777F, false);
		}
		Draw.round(g, 8, H - 40, 90, 32, Theme.get().panel());
		if (skin != null) PlayerSkinDrawer.draw(g, skin.get(), 13, H - 35, 22);
		Draw.scaled(g, Draw.trim(client.getSession().getUsername(), 62), 40, H - 33, 0.85f, 0xFFFFFFFF, true);
		boolean owner = client.getSession().getUsername().equalsIgnoreCase(Modules.OWNER);
		Draw.scaled(g, owner ? "OWNER" : "Version 1.6", 40, H - 21, 0.65f, owner ? 0xFFFFD84A : 0xFF8A8A94, owner);
	}

	private void title(DrawContext g, String grey, String white, String sub) {
		Draw.scaled(g, grey, 112, 39, 1.6f, 0xFF8E8E98, true);
		int offset = (int) (textRenderer.getWidth(Text.literal(grey + " ").formatted(Formatting.BOLD)) * 1.6f);
		Draw.scaled(g, white, 112 + offset, 39, 1.6f, 0xFFFFFFFF, true);
		Draw.scaled(g, sub, 112, 57, 0.8f, 0xFF8A8A94, false);
	}

	private void toggleSwitch(DrawContext g, String id, int x, int y) {
		float on = animate("s" + id, Config.on(id) ? 1 : 0, 14);
		Draw.round(g, x, y, 26, 13, Draw.mix(0xFF45454F, Draw.accent(), on));
		Draw.round(g, x + 2 + Math.round(12 * on), y + 2, 10, 9, Draw.mix(0xFFDDDDE4, 0xFF121215, on));
	}

	private void moduleList(DrawContext g, double mx, double my) {
		List<Modules.Module> list = visible();
		long enabled = list.stream().filter(m -> Config.on(m.id())).count();
		title(g, search.isEmpty() ? Modules.CATEGORIES[cat] : "Search", "Modules",
			list.size() + " modules - " + enabled + " enabled - right click for settings");

		Draw.round(g, 360, 36, 88, 18, Theme.get().panel());
		Draw.round(g, onlyInUse ? 392 : 362, 38, onlyInUse ? 54 : 28, 14, Draw.accent(0x55));
		Draw.text(g, "All", 369, 41, 0xFFFFFFFF);
		Draw.text(g, "In Use", 402, 41, 0xFFFFFFFF);

		scroll = Math.max(0, Math.min(scroll, list.size() - ROWS));
		for (int i = 0; i + scroll < list.size() && i < ROWS; i++) {
			Modules.Module m = list.get(i + scroll);
			int y = 70 + i * 35;
			float in = Math.max(0, Math.min(1, listAnim * 2.5f - i * 0.18f));
			g.getMatrices().pushMatrix();
			g.getMatrices().translate((1 - in) * (1 - in) * (1 - in) * 360, 0f);
			float hover = animate("h" + m.id(), Draw.in(mx, my, 112, y, 332, 31) ? 1 : 0, 14);
			Draw.round(g, 112, y, 332, 31, Draw.mix(Theme.get().row(), Theme.get().hover(), hover));
			g.fill(112, y + 15 - (int) (hover * 9), 114, y + 16 + (int) (hover * 9), Draw.accent((int) (hover * 255)));
			Draw.text(g, m.name(), 120, y + 6, 0xFFFFFFFF);
			Draw.scaled(g, m.desc(), 120, y + 19, 0.75f, 0xFF8A8A94, false);
			toggleSwitch(g, m.id(), 388, y + 9);
			if (!m.groups().isEmpty()) Draw.text(g, ">", 429, y + 12, 0xFFBBBBC4);
			g.getMatrices().popMatrix();
		}
		if (list.size() > ROWS) {
			int track = ROWS * 35 - 4, bar = Math.max(12, track * ROWS / list.size());
			Draw.round(g, 450, 70 + (track - bar) * scroll / (list.size() - ROWS), 4, bar, Draw.accent(0xAA));
		}
	}

	/** Positionen aller Auswahlknoepfe, zum Zeichnen und Klicken */
	private List<Chip> chips() {
		boolean preview = detail.preview() != Modules.Preview.NONE;
		int right = preview ? 278 : 446;
		List<Chip> chips = new ArrayList<>();
		int y = 72;
		for (Modules.Group group : detail.groups()) {
			chips.add(new Chip(group, -1, 112, y, right - 112, 9));
			y += 10;
			int w = group.color() ? 14 : 54, h = 14, x = 112;
			for (int i = 0; i < group.options().length; i++) {
				if (x + w > right) {
					x = 112;
					y += h + 2;
				}
				chips.add(new Chip(group, i, x, y, w, h));
				x += w + (group.color() ? 2 : 1);
			}
			y += h + 5;
		}
		return chips;
	}

	private int detailScroll(List<Chip> chips) {
		int bottom = chips.isEmpty() ? 0 : chips.get(chips.size() - 1).y() + chips.get(chips.size() - 1).h();
		int max = Math.max(0, bottom - 282);
		scroll = Math.max(0, Math.min(scroll, (max + 11) / 12));
		return Math.min(max, scroll * 12);
	}

	private void detail(DrawContext g, double mx, double my) {
		Draw.round(g, 112, 36, 38, 18, Draw.in(mx, my, 112, 36, 38, 18) ? Theme.get().hover() : Theme.get().panel());
		Draw.text(g, "< Back", 115, 41, 0xFFFFFFFF);
		Draw.scaled(g, detail.name(), 158, 39, 1.5f, 0xFFFFFFFF, true);
		toggleSwitch(g, detail.id(), 418, 39);
		Draw.scaled(g, detail.desc(), 112, 60, 0.8f, 0xFF8A8A94, false);

		List<Chip> chips = chips();
		int offset = detailScroll(chips);
		for (Chip chip : chips) {
			int y = chip.y() - offset;
			if (y < 70 || y + chip.h() > 284) continue;
			Modules.Group group = chip.group();
			if (chip.index() < 0) {
				Draw.scaled(g, group.label(), chip.x(), y + 1, 0.75f, Draw.accent(), false);
				continue;
			}
			boolean selected = group.selected(chip.index());
			boolean hover = Draw.in(mx, my, chip.x(), y, chip.w(), chip.h());
			if (group.color()) {
				if (selected) Draw.round(g, chip.x() - 1, y - 1, 16, 16, 0xFFFFFFFF);
				Draw.round(g, chip.x(), y, 14, 14, chip.index() == Modules.RAINBOW ? Modules.hue(age() / 80f) : Modules.COLORS[chip.index()]);
			} else {
				Draw.round(g, chip.x(), y, chip.w(), chip.h(),
					selected ? Draw.accent(0x90) : hover ? Theme.get().hover() : Theme.get().panel());
				String label = group.options()[chip.index()];
				float s = Math.min(0.8f, (chip.w() - 4f) / textRenderer.getWidth(label));
				Draw.scaled(g, label, chip.x() + (int) ((chip.w() - textRenderer.getWidth(label) * s) / 2), y + 4, s,
					selected ? 0xFFFFFFFF : 0xFFAAAAB4, false);
			}
		}

		if (detail.preview() != Modules.Preview.NONE) preview(g);
		else if (detail.groups().isEmpty()) Draw.text(g, "Use the switch to turn it on or off.", 112, 80, 0xFFAAAAB4);
	}

	private void preview(DrawContext g) {
		Draw.round(g, 284, 66, 164, 216, Theme.get().row());
		if (!dragging) yaw += dt * 0.7f;
		boolean kill = detail.preview() == Modules.Preview.KILL;
		float age = age();
		Preview3D view = new Preview3D(366, kill ? 205 : 178, kill ? 1.45f : 3.6f, 8, yaw);
		SkinTextures textures = skin == null ? null : skin.get();

		if (kill) {
			// Schleife: alle gewaehlten Animationen nacheinander
			Modules.Group style = Modules.group("killfx.style");
			java.util.List<Integer> chosen = new java.util.ArrayList<>();
			for (int n = 0; n < style.options().length; n++) if (style.selected(n)) chosen.add(n);
			float length = Effects.DURATION + 10;
			Mesh effect = new Mesh();
			effect.translate(0, 24, 0);
			float time = age % length - 6;
			String name = "Pick an animation";
			if (!chosen.isEmpty()) {
				int now = chosen.get((int) (age / length) % chosen.size());
				name = Effects.NAMES[now];
				if (time >= 0 && time < Effects.DURATION) Effects.build(now, time / Effects.DURATION, 7, effect);
			}
			if (textures != null && time < 4) view.player(textures.body().texturePath(), false);
			view.add(effect);
			g.drawCenteredTextWithShadow(textRenderer, name, 366, 72, Draw.accent());
		} else {
			if (textures != null) view.player(textures.body().texturePath(), false);
			Mesh head = new Mesh(), body = new Mesh(), root = new Mesh();
			Models.build(detail.id()::equals, age, head, body, root);
			if (detail.id().equals("cape")) {
				body.push();
				body.translate(0, 0, 2.2f);
				body.rotateX(0.15f + (float) Math.sin(age * 0.1f) * 0.06f);
				int color = Modules.group("cape.color").argb();
				body.box(-5, 0, 0, 5, 16, 1, color);
				body.box(-2, 3, 1, 2, 4, 1.2f, 0xFFFFFFFF);
				body.box(-0.5f, 4, 1, 0.5f, 8, 1.2f, 0xFFFFFFFF);
				body.pop();
			}
			view.add(head);
			view.add(body);
			view.add(root);
		}
		g.enableScissor(285, 67, 447, 281);
		view.draw(g);
		g.disableScissor();
		Draw.scaled(g, kill ? "Live preview - drag to rotate" : "3D preview - drag to rotate", 290, 272, 0.7f, 0xFF8A8A94, false);
	}

	private void themes(DrawContext g, double mx, double my) {
		title(g, "Your", "Themes", "Click a theme to use it");
		for (int i = 0; i < Theme.ALL.length; i++) {
			Theme theme = Theme.ALL[i];
			int x = 112 + (i % 3) * 113, y = 72 + (i / 3) * 53;
			boolean over = Draw.in(mx, my, x, y, 108, 48);
			float hover = animate("t" + i, over ? 1 : 0, 14);
			// Karten fliegen nacheinander ein
			float in = Math.max(0, Math.min(1, listAnim * 3f - i * 0.16f));
			float back = in - 1;
			float grow = 1 + 2.7f * back * back * back + 1.7f * back * back;
			g.getMatrices().pushMatrix();
			g.getMatrices().translate(x + 54f, y + 24f);
			g.getMatrices().scale(Math.max(0.01f, grow) * (1 + hover * 0.05f), Math.max(0.01f, grow) * (1 + hover * 0.05f));
			g.getMatrices().translate(-54f, -24f);
			if (i == Theme.selected()) {
				float pulse = 0.5f + 0.5f * (float) Math.sin(age() * 0.25f);
				Draw.round(g, -2, -2, 112, 52, Draw.mix(theme.color(), 0xFFFFFFFF, pulse * 0.5f));
			}
			Draw.round(g, 0, 0, 108, 48, theme.bg() | 0xFF000000);
			Draw.round(g, 7, 8, 20, 20, theme.color());
			Draw.text(g, theme.name(), 33, 14, 0xFFFFFFFF);
			Draw.round(g, 7, 34, 94, 7, theme.panel());
			int shine = (int) ((age() * 3 + i * 20) % 140) - 20;
			g.fill(7 + Math.max(0, shine), 34, 7 + Math.max(0, Math.min(94, shine + 20)), 41, theme.color());
			g.getMatrices().popMatrix();
		}
	}

	private void mixer(DrawContext g, double mx, double my) {
		List<PackMixer.Category> cats = PackMixer.CATEGORIES;
		PackMixer.Category current = cats.get(mixCat);
		List<PackMixer.Pack> list = mixPacks();
		title(g, "Tayx Visuals", "Mixer", current.name() + " - " + list.size() + " styles");

		for (int i = 0; i < cats.size(); i++) {
			int x = 112 + i * 19;
			if (i == mixCat) Draw.round(g, x, 68, 18, 20, Draw.accent(0x70));
			else if (Draw.in(mx, my, x, 68, 18, 20)) Draw.round(g, x, 68, 18, 20, 0x25FFFFFF);
			g.drawItem(new ItemStack(cats.get(i).icon()), x + 1, 70);
		}

		boolean block = current.files()[0].startsWith("block/") && !current.id().equals("web");
		String chosen = c().mix.get(current.id());
		int rows = (list.size() + 1 + 5) / 6;
		scroll = Math.max(0, Math.min(scroll, rows - 3));
		for (int slot = 0; slot < 18; slot++) {
			int index = slot + scroll * 6; // 0 = Original
			if (index > list.size()) break;
			int x = 112 + (slot % 6) * 56, y = 94 + (slot / 6) * 54;
			PackMixer.Pack pack = index == 0 ? null : list.get(index - 1);
			boolean selected = pack == null ? chosen == null : pack.name().equals(chosen);
			boolean hover = Draw.in(mx, my, x, y, 52, 51);
			if (selected) Draw.round(g, x - 1, y - 1, 54, 53, Draw.accent());
			Draw.round(g, x, y, 52, 51, hover ? Theme.get().hover() : Theme.get().row());
			if (pack == null) {
				g.drawItem(new ItemStack(current.icon()), x + 18, y + 12);
			} else {
				PackMixer.Preview p = PackMixer.preview(pack, current);
				if (p != null) {
					// alles in 3D: Bloecke als Wuerfel, Items als drehende Platte
					Preview3D view = new Preview3D(x + 26, y + 21, 1f, 0, hover ? age() * 0.12f : 0.6f);
					if (block) view.texturedCube(p.id(), 21, p.width(), p.height());
					else item(view, p, hover);
					view.draw(g);
				}
			}
			String name = pack == null ? "Original" : pack.title();
			Draw.scaled(g, Draw.trim(name, 62), x + 3, y + 41, 0.75f, 0xFFBBBBC4, false);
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

	/** Item-Textur als leicht gedrehte Platte */
	private void item(Preview3D view, PackMixer.Preview p, boolean hover) {
		view.plate(p.id(), hover ? 30 : 28, p.width(), p.height());
	}

	private void configs(DrawContext g) {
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

	private void keybinds(DrawContext g) {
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

	private void openDetail(Modules.Module module) {
		detail = module;
		scroll = 0;
		// Sachen auf dem Ruecken zuerst von hinten zeigen
		boolean behind = List.of("wings", "back", "tail", "cape", "scarf").contains(module.id());
		yaw = behind ? 3.6f : 0.5f;
	}

	private void leaveDetail() {
		detail = null;
		scroll = 0;
		listAnim = 0;
	}

	@Override
	public boolean mouseClicked(Click click, boolean doubled) {
		int button = click.button();
		if (button != 0 && button != 1) return false;
		Fx.click(click.x(), click.y());
		double mx = (click.x() - ox) / scale, my = (click.y() - oy) / scale;
		if (button == 0 && Draw.in(mx, my, W - 28, 7, 20, 20)) {
			close();
			return true;
		}
		for (int i = 0; i < TABS.length; i++) {
			if (Draw.in(mx, my, 143 + i * 64, 8, 62, 18)) {
				tab = i;
				status = "";
				waiting = 0;
				leaveDetail();
				return true;
			}
		}
		for (int i = 0; i < Modules.CATEGORIES.length; i++) {
			if (Draw.in(mx, my, 8, 70 + i * 23, 90, 20)) {
				cat = i;
				tab = 0;
				status = "";
				search = "";
				leaveDetail();
				return true;
			}
		}
		if (tab == 1) {
			for (int i = 0; i < Theme.ALL.length; i++) {
				if (Draw.in(mx, my, 112 + (i % 3) * 113, 72 + (i / 3) * 53, 108, 48)) {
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
		} else if (detail != null) {
			clickDetail(mx, my, button);
		} else if (cat == Modules.MIXER) {
			if (button == 0) clickMixer(mx, my);
		} else {
			clickModules(mx, my, button);
		}
		return true;
	}

	private void clickDetail(double mx, double my, int button) {
		if (button == 1 || Draw.in(mx, my, 112, 36, 38, 18)) {
			leaveDetail();
			return;
		}
		if (Draw.in(mx, my, 418, 39, 26, 13)) {
			Config.toggle(detail.id());
			return;
		}
		if (detail.preview() != Modules.Preview.NONE && Draw.in(mx, my, 284, 66, 164, 216)) {
			dragging = true;
			return;
		}
		List<Chip> chips = chips();
		int offset = detailScroll(chips);
		for (Chip chip : chips) {
			int y = chip.y() - offset;
			if (chip.index() < 0 || y < 70 || y + chip.h() > 284) continue;
			if (!Draw.in(mx, my, chip.x(), y, chip.w(), chip.h())) continue;
			chip.group().click(chip.index());
			// beim Aussuchen gleich einschalten und anhoeren
			if (!Config.on(detail.id()) && chip.group().selected(chip.index())) Config.toggle(detail.id());
			HitSounds.preview(chip.group().key(), chip.index());
			return;
		}
	}

	private void clickModules(double mx, double my, int button) {
		if (Draw.in(mx, my, 362, 38, 28, 14)) onlyInUse = false;
		if (Draw.in(mx, my, 392, 38, 54, 14)) onlyInUse = true;
		List<Modules.Module> list = visible();
		for (int i = 0; i + scroll < list.size() && i < ROWS; i++) {
			Modules.Module m = list.get(i + scroll);
			int y = 70 + i * 35;
			if (!Draw.in(mx, my, 112, y, 332, 31)) continue;
			if (button == 1 || (!m.groups().isEmpty() && mx >= 420)) openDetail(m);
			else Config.toggle(m.id());
			return;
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
	public boolean mouseDragged(Click click, double offsetX, double offsetY) {
		if (!dragging) return false;
		yaw += (float) (offsetX * 0.04);
		return true;
	}

	@Override
	public boolean mouseReleased(Click click) {
		dragging = false;
		return true;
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
		if (input.key() == 256 && detail != null) {
			leaveDetail();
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
		if (input.isValidChar() && search.length() < 24 && detail == null) {
			search += input.asString();
			scroll = 0;
			if (tab != 0) tab = 0;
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
