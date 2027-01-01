package de.tayx.visuals.gui;

import de.tayx.visuals.Config;
import de.tayx.visuals.Modules;
import de.tayx.visuals.Theme;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.client.gui.widget.PlayerSkinWidget;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

/** Hauptmenue: Panel links, eigener Skin rechts, Strudel im Hintergrund. */
public class TayxTitleScreen extends Screen {
	private static final Identifier SWIRL = Identifier.of("tayxvisuals", "swirl");
	private static int swirlTheme = -1;
	private final float[] hoverAnim = new float[5];
	private long openedAt;
	private long lastFrame = System.nanoTime();
	private static final String[][] BUTTONS = {
		{"Singleplayer", "Local worlds"},
		{"Multiplayer", "Server"},
		{"Tayx ClickGUI", "Modules & packs"},
		{"Options", "Video, sound & controls"},
		{"Quit Game", "Exit Minecraft"}
	};
	private float scale = 1;
	private int panelX, panelY;

	public TayxTitleScreen() {
		super(Text.literal("Tayx Visuals"));
	}

	@Override
	protected void init() {
		createSwirl();
		if (openedAt == 0) openedAt = System.currentTimeMillis();
		scale = Math.min(1f, (height - 16) / 210f);
		panelX = Math.max(8, width / 2 - 170);
		panelY = (int) ((height - 200 * scale) / 2);

		int w = 80, h = Math.min(150, height - 80);
		PlayerSkinWidget skin = new PlayerSkinWidget(w, h, client.getLoadedEntityModels(),
			client.getSkinProvider().supplySkinTextures(client.getGameProfile(), false));
		skin.setX(Math.min(width - w - 8, width / 2 + 55));
		skin.setY((height - h) / 2 - 10);
		addDrawableChild(skin);
	}

	private void createSwirl() {
		int theme = Theme.selected();
		if (swirlTheme == theme) return;
		int tint = Theme.ALL[theme].color();
		int size = 256;
		NativeImage image = new NativeImage(size, size, true);
		for (int y = 0; y < size; y++) {
			for (int x = 0; x < size; x++) {
				double dx = x - size / 2.0, dy = y - size / 2.0;
				double r = Math.sqrt(dx * dx + dy * dy);
				double wave = 0.5 + 0.5 * Math.sin(Math.atan2(dy, dx) * 2 + r * 0.075);
				double core = Math.min(1, r / 45.0);
				double v = wave * core * 0.85 + 0.08;
				int red = (int) (8 + ((tint >> 16) & 255) * v * 0.75), green = (int) (6 + ((tint >> 8) & 255) * v * 0.75),
					blue = (int) (12 + (tint & 255) * v * 0.75);
				image.setColorArgb(x, y, 0xFF000000 | red << 16 | green << 8 | blue);
			}
		}
		client.getTextureManager().registerTexture(SWIRL, new NativeImageBackedTexture(() -> "tayx swirl", image));
		swirlTheme = theme;
	}

	@Override
	public void renderBackground(DrawContext g, int mouseX, int mouseY, float delta) {
		int size = (int) Math.ceil(Math.sqrt((double) width * width + (double) height * height));
		float angle = (System.currentTimeMillis() % 60000L) / 60000f * (float) (Math.PI * 2);
		g.fill(0, 0, width, height, 0xFF120820);
		g.getMatrices().pushMatrix();
		g.getMatrices().translate(width / 2f, height / 2f);
		g.getMatrices().rotate(angle);
		g.drawTexture(RenderPipelines.GUI_TEXTURED, SWIRL, -size / 2, -size / 2, 0f, 0f, size, size, 256, 256, 256, 256);
		g.getMatrices().popMatrix();
		Fx.background(g, width, height);
	}

	@Override
	public void render(DrawContext g, int mouseX, int mouseY, float delta) {
		createSwirl();
		double mx = (mouseX - panelX) / scale, my = (mouseY - panelY) / scale;
		long now = System.nanoTime();
		float dt = Math.min(0.05f, (now - lastFrame) / 1_000_000_000f);
		lastFrame = now;
		float age = (System.currentTimeMillis() - openedAt) / 1000f;
		float panelIn = Math.min(1, age * 2.2f);
		float panelSlide = (1 - panelIn) * (1 - panelIn) * (1 - panelIn) * -220;
		g.getMatrices().pushMatrix();
		g.getMatrices().translate(panelX + panelSlide, (float) panelY);
		g.getMatrices().scale(scale, scale);
		Draw.round(g, -1, -1, 162, 202, Draw.accent(0x90));
		Draw.round(g, 0, 0, 160, 200, Theme.get().bg());
		Fx.wave(g, "TAYX VISUALS", 12, 12, 1.3f);
		Fx.border(g, 0, 0, 160, 200);
		Draw.text(g, "v2.4.1 - Fabric 1.21.11", 12, 28, 0xFFAAAAB8);
		for (int i = 0; i < BUTTONS.length; i++) {
			float in = Math.max(0, Math.min(1, age * 3f - 0.4f - i * 0.25f));
			hoverAnim[i] = Draw.approach(hoverAnim[i], Draw.in(mx, my, 10, 44 + i * 30, 140, 26) ? 1 : 0, dt, 14);
			int y = 44 + i * 30;
			int x = 10 + Math.round(hoverAnim[i] * 5) - Math.round((1 - in) * (1 - in) * 190);
			Draw.round(g, x, y, 140, 26, Draw.mix(Theme.get().panel(), Theme.get().hover(), hoverAnim[i]));
			g.fill(x + 3, y + 4, x + 5 + Math.round(hoverAnim[i] * 2), y + 22, Draw.accent());
			Draw.text(g, BUTTONS[i][0], x + 12, y + 4, 0xFFFFFFFF);
			Draw.scaled(g, BUTTONS[i][1], x + 12, y + 16, 0.75f, 0xFFAAAAB8, false);
		}
		g.getMatrices().popMatrix();

		super.render(g, mouseX, mouseY, delta);
		Fx.ripples(g);

		String name = client.getSession().getUsername();
		String role = Modules.role(name);
		String welcome = "Welcome, " + name + (role == null ? "" : "  " + role);
		int wx = Math.min(width - textRenderer.getWidth(welcome) - 14, width / 2 + 95 - textRenderer.getWidth(welcome) / 2);
		int wy = (height + Math.min(150, height - 80)) / 2;
		Draw.round(g, wx - 6, wy - 4, textRenderer.getWidth(welcome) + 12, 16, Theme.get().bg());
		Draw.text(g, "Welcome, " + name, wx, wy, 0xFFFFFFFF);
		if (role != null) Draw.text(g, role, wx + textRenderer.getWidth("Welcome, " + name + "  "), wy, Modules.roleColor(role));
		g.drawCenteredTextWithShadow(textRenderer, "Right Shift -> ClickGUI", width / 2, height - 12, 0xFFAA99C0);
	}

	@Override
	public boolean mouseClicked(Click click, boolean doubled) {
		double mx = (click.x() - panelX) / scale, my = (click.y() - panelY) / scale;
		Fx.click(click.x(), click.y());
		if (click.button() == 0) {
			for (int i = 0; i < BUTTONS.length; i++) {
				if (Draw.in(mx, my, 10, 44 + i * 30, 140, 26)) {
					switch (i) {
						case 0 -> client.setScreen(new SelectWorldScreen(this));
						case 1 -> client.setScreen(new MultiplayerScreen(this));
						case 2 -> client.setScreen(new ClickGuiScreen(this));
						case 3 -> client.setScreen(new OptionsScreen(this, client.options));
						default -> client.scheduleStop();
					}
					return true;
				}
			}
		}
		return super.mouseClicked(click, doubled);
	}

	@Override
	public void tick() {
		if (!Config.get().titleScreen) client.setScreen(new TitleScreen());
	}

	@Override
	public boolean shouldCloseOnEsc() {
		return false;
	}
}
