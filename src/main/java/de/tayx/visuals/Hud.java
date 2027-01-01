package de.tayx.visuals;

import de.tayx.visuals.gui.Draw;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import org.lwjgl.glfw.GLFW;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayDeque;

public class Hud {
	private static final ArrayDeque<Long> CLICKS = new ArrayDeque<>();
	private static final long START = System.currentTimeMillis();
	private static boolean wasDown;
	private static double lastX, lastZ, speed;
	private static long lastSample;

	private static int column = 4, widest, limit;

	public static void render(DrawContext g) {
		MinecraftClient mc = MinecraftClient.getInstance();
		if (mc.player == null || mc.world == null || mc.options.hudHidden) return;
		long now = System.currentTimeMillis();
		Draw.pixelScale = mc.getWindow().getScaleFactor();
		ScreenFx.render(g, mc, now);
		if (Config.on("crosshair") && mc.options.getPerspective().isFirstPerson()) crosshair(g);

		overlays(g, mc, now);
		column = 4;
		widest = 0;
		limit = g.getScaledWindowHeight() - 110;
		int y = Config.on("compass") ? compass(g, mc) : 4;
		if (Config.on("watermark")) y = line(g, "TAYX VISUALS", y);
		if (Config.on("fps")) y = line(g, "FPS " + mc.getCurrentFps(), y);
		if (Config.on("ping") && mc.getNetworkHandler() != null) {
			PlayerListEntry entry = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
			if (entry != null) y = line(g, "Ping " + entry.getLatency() + " ms", y);
		}
		if (Config.on("coords")) {
			y = line(g, "XYZ " + mc.player.getBlockX() + " " + mc.player.getBlockY() + " " + mc.player.getBlockZ(), y);
		}
		if (Config.on("direction")) y = line(g, "Facing " + mc.player.getHorizontalFacing().getId(), y);
		if (Config.on("speed")) {
			if (now - lastSample >= 250) {
				double dx = mc.player.getX() - lastX, dz = mc.player.getZ() - lastZ;
				speed = Math.sqrt(dx * dx + dz * dz) / ((now - lastSample) / 1000.0);
				lastX = mc.player.getX();
				lastZ = mc.player.getZ();
				lastSample = now;
				if (speed > 200) speed = 0;
			}
			y = line(g, String.format("Speed %.1f b/s", speed), y);
		}
		if (Config.on("day")) y = line(g, "Day " + (mc.world.getTimeOfDay() / 24000L + 1), y);
		if (Config.on("clock")) y = line(g, LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm")), y);
		if (Config.on("session")) {
			long s = (now - START) / 1000;
			y = line(g, String.format("Session %d:%02d:%02d", s / 3600, s / 60 % 60, s % 60), y);
		}
		if (Config.on("memory")) {
			Runtime r = Runtime.getRuntime();
			y = line(g, "RAM " + (r.totalMemory() - r.freeMemory()) / 1048576 + " / " + r.maxMemory() / 1048576 + " MB", y);
		}
		if (Config.on("combo")) y = line(g, "Combo " + Combat.currentCombo(), y);
		if (Config.on("kills")) y = line(g, "Kills " + Combat.kills, y);
		if (Config.on("held")) {
			ItemStack held = mc.player.getMainHandStack();
			if (!held.isEmpty()) y = line(g, held.getName().getString(), y);
		}
		if (Config.on("angle")) y = line(g, String.format("Yaw %.0f", wrap(mc.player.getYaw())), y);
		if (Config.on("health")) y = line(g, String.format("Health %.1f", mc.player.getHealth()), y);
		if (Config.on("food")) y = line(g, "Food " + mc.player.getHungerManager().getFoodLevel(), y);
		if (Config.on("xp")) y = line(g, "Level " + mc.player.experienceLevel, y);
		if (Config.on("air")) y = line(g, "Air " + Math.max(0, mc.player.getAir() / 20) + " s", y);
		if (Config.on("arrows")) y = line(g, "Arrows " + count(mc, Items.ARROW), y);
		if (Config.on("totems")) y = line(g, "Totems " + count(mc, Items.TOTEM_OF_UNDYING), y);
		if (Config.on("gapples")) y = line(g, "Apples " + count(mc, Items.GOLDEN_APPLE), y);
		if (Config.on("pearls")) y = line(g, "Pearls " + count(mc, Items.ENDER_PEARL), y);
		if (Config.on("slots")) {
			int free = 0;
			for (int i = 0; i < 36; i++) if (mc.player.getInventory().getStack(i).isEmpty()) free++;
			y = line(g, "Free slots " + free, y);
		}
		if (Config.on("nether")) {
			int px = mc.player.getBlockX(), pz = mc.player.getBlockZ();
			y = line(g, "/8 " + Math.floorDiv(px, 8) + " " + Math.floorDiv(pz, 8) + "  x8 " + px * 8 + " " + pz * 8, y);
		}
		if (Config.on("date")) y = line(g, LocalDate.now().format(DateTimeFormatter.ofPattern("dd.MM.yyyy")), y);
		if (Config.on("keys")) {
			if (y + 90 > limit + 100) {
				column += widest + 6;
				y = 4;
			}
			keys(g, mc, y, now);
		}
		if (Config.on("armor")) armor(g, mc);
	}

	private static void keys(DrawContext g, MinecraftClient mc, int y, long now) {
		boolean down = GLFW.glfwGetMouseButton(mc.getWindow().getHandle(), 0) == GLFW.GLFW_PRESS;
		if (down && !wasDown && mc.currentScreen == null) CLICKS.add(now);
		wasDown = down;
		while (!CLICKS.isEmpty() && now - CLICKS.peek() > 1000) CLICKS.poll();
		key(g, "W", column + 22, y, 20, mc.options.forwardKey.isPressed());
		key(g, "A", column, y + 22, 20, mc.options.leftKey.isPressed());
		key(g, "S", column + 22, y + 22, 20, mc.options.backKey.isPressed());
		key(g, "D", column + 44, y + 22, 20, mc.options.rightKey.isPressed());
		key(g, "SPACE", column, y + 44, 64, mc.options.jumpKey.isPressed());
		key(g, CLICKS.size() + " CPS", column, y + 66, 64, down);
	}

	private static void armor(DrawContext g, MinecraftClient mc) {
		EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
		int y = g.getScaledWindowHeight() - 90;
		int x = g.getScaledWindowWidth() - 54;
		for (EquipmentSlot slot : slots) {
			ItemStack stack = mc.player.getEquippedStack(slot);
			if (!stack.isEmpty()) {
				g.drawItem(stack, x, y);
				if (stack.isDamageable()) {
					int percent = 100 - stack.getDamage() * 100 / Math.max(1, stack.getMaxDamage());
					Draw.text(g, percent + "%", x + 20, y + 4, percent < 25 ? 0xFFFF5555 : 0xFFFFFFFF);
				}
			}
			y += 18;
		}
	}

	private static float wrap(float yaw) {
		return ((yaw % 360) + 540) % 360 - 180;
	}

	private static int count(MinecraftClient mc, Item item) {
		int total = 0;
		for (int i = 0; i < mc.player.getInventory().size(); i++) {
			ItemStack stack = mc.player.getInventory().getStack(i);
			if (stack.isOf(item)) total += stack.getCount();
		}
		return total;
	}

	/** Minecraft: Yaw 0 = Sueden, 90 = Westen */
	private static int compass(DrawContext g, MinecraftClient mc) {
		int center = g.getScaledWindowWidth() / 2;
		float yaw = wrap(mc.player.getYaw());
		Draw.round(g, center - 90, 4, 180, 16, background());
		String[] names = {"S", "SW", "W", "NW", "N", "NE", "E", "SE"};
		for (int i = 0; i < 8; i++) {
			float diff = wrap(i * 45 - yaw);
			if (Math.abs(diff) > 80) continue;
			g.drawCenteredTextWithShadow(mc.textRenderer, names[i], center + (int) diff, 8,
				i % 2 == 0 ? 0xFFFFFFFF : 0xFFAAAAB4);
		}
		g.fill(center, 18, center + 1, 22, Draw.accent());
		return 4;
	}

	private static void overlays(DrawContext g, MinecraftClient mc, long now) {
		int w = g.getScaledWindowWidth(), h = g.getScaledWindowHeight();
		if (Config.on("tint")) {
			int alpha = new int[]{20, 40, 65}[Modules.group("tint.strength").index()];
			g.fill(0, 0, w, h, (Modules.group("tint.color").argb() & 0xFFFFFF) | alpha << 24);
		}
		if (Config.on("vignette")) {
			int alpha = new int[]{6, 11, 18}[Modules.group("vignette.strength").index()];
			edges(g, w, h, (Modules.group("vignette.color").argb() & 0xFFFFFF) | alpha << 24);
		}
		if (Config.on("lowhp") && mc.player.getHealth() <= 6) {
			int alpha = 14 + (int) (10 * Math.sin(now / 150.0));
			edges(g, w, h, 0x00FF2030 | alpha << 24);
		}
		if (Config.on("cinema")) {
			int bar = h * new int[]{6, 10, 14}[Modules.group("cinema.size").index()] / 100;
			g.fill(0, 0, w, bar, 0xFF000000);
			g.fill(0, h - bar, w, h, 0xFF000000);
		}
		if (Config.on("durability")) {
			ItemStack held = mc.player.getMainHandStack();
			if (held.isDamageable() && held.getMaxDamage() - held.getDamage() <= held.getMaxDamage() / 10) {
				g.drawCenteredTextWithShadow(mc.textRenderer, "Tool is almost broken!", w / 2, h / 2 + 20, 0xFFFF5555);
			}
		}
	}

	/** weicher Rand aus uebereinanderliegenden Streifen */
	private static void edges(DrawContext g, int w, int h, int color) {
		for (int i = 1; i <= 10; i++) {
			int t = i * 4;
			g.fill(0, 0, w, t, color);
			g.fill(0, h - t, w, h, color);
			g.fill(0, t, t, h - t, color);
			g.fill(w - t, t, w, h - t, color);
		}
	}

	private static void crosshair(DrawContext g) {
		int x = g.getScaledWindowWidth() / 2, y = g.getScaledWindowHeight() / 2;
		Modules.Group style = Modules.group("crosshair.style");
		int color = Modules.group("crosshair.color").argb();
		int s = new int[]{3, 5, 8}[Modules.group("crosshair.size").index()];
		if (style.selected(0)) g.fill(x - 1, y - 1, x + 1, y + 1, color);
		if (style.selected(1)) {
			g.fill(x - s - 1, y, x - 1, y + 1, color);
			g.fill(x + 2, y, x + s + 2, y + 1, color);
			g.fill(x, y - s - 1, x + 1, y - 1, color);
			g.fill(x, y + 2, x + 1, y + s + 2, color);
		}
		if (style.selected(2)) {
			for (int i = 0; i < 24; i++) {
				double a = i * Math.PI / 12;
				int px = x + (int) Math.round(Math.cos(a) * (s + 2)), py = y + (int) Math.round(Math.sin(a) * (s + 2));
				g.fill(px, py, px + 1, py + 1, color);
			}
		}
		if (style.selected(3)) {
			g.fill(x - s, y - s, x + s + 1, y - s + 1, color);
			g.fill(x - s, y + s, x + s + 1, y + s + 1, color);
			g.fill(x - s, y - s + 1, x - s + 1, y + s, color);
			g.fill(x + s, y - s + 1, x + s + 1, y + s, color);
		}
	}

	private static int background() {
		int style = Modules.group("hud.back").index();
		if (!Config.on("hudstyle") || style == 0) return 0x90101014;
		return style == 1 ? Draw.accent(0x60) : 0;
	}

	private static int line(DrawContext g, String text, int y) {
		MinecraftClient mc = MinecraftClient.getInstance();
		if (y > limit) { // neue Spalte
			column += widest + 6;
			widest = 0;
			y = 4;
		}
		int width = mc.textRenderer.getWidth(text) + 10;
		widest = Math.max(widest, width);
		Draw.round(g, column, y, width, 14, background());
		Draw.text(g, text, column + 5, y + 3, Draw.accent());
		return y + 16;
	}

	private static void key(DrawContext g, String text, int x, int y, int w, boolean pressed) {
		Draw.round(g, x, y, w, 20, pressed ? Draw.accent() : background());
		g.drawCenteredTextWithShadow(MinecraftClient.getInstance().textRenderer, text, x + w / 2, y + 6, 0xFFFFFFFF);
	}
}
