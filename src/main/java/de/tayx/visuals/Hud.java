package de.tayx.visuals;

import de.tayx.visuals.gui.Draw;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayDeque;

public class Hud {
	private static final ArrayDeque<Long> CLICKS = new ArrayDeque<>();
	private static boolean wasDown;

	public static void render(DrawContext g) {
		MinecraftClient mc = MinecraftClient.getInstance();
		Config c = Config.get();
		if (mc.player == null || mc.options.hudHidden) return;
		int y = 4;
		if (c.fps) y = line(g, "FPS " + mc.getCurrentFps(), y);
		if (c.coords) {
			y = line(g, "XYZ " + mc.player.getBlockX() + " " + mc.player.getBlockY() + " " + mc.player.getBlockZ(), y);
		}
		if (c.keystrokes) {
			boolean down = GLFW.glfwGetMouseButton(mc.getWindow().getHandle(), 0) == GLFW.GLFW_PRESS;
			long now = System.currentTimeMillis();
			if (down && !wasDown && mc.currentScreen == null) CLICKS.add(now);
			wasDown = down;
			while (!CLICKS.isEmpty() && now - CLICKS.peek() > 1000) CLICKS.poll();
			key(g, "W", 26, y, 20, mc.options.forwardKey.isPressed());
			key(g, "A", 4, y + 22, 20, mc.options.leftKey.isPressed());
			key(g, "S", 26, y + 22, 20, mc.options.backKey.isPressed());
			key(g, "D", 48, y + 22, 20, mc.options.rightKey.isPressed());
			key(g, CLICKS.size() + " CPS", 4, y + 44, 64, down);
		}
	}

	private static int line(DrawContext g, String text, int y) {
		MinecraftClient mc = MinecraftClient.getInstance();
		Draw.round(g, 4, y, mc.textRenderer.getWidth(text) + 10, 14, 0x90101014);
		g.drawTextWithShadow(mc.textRenderer, text, 9, y + 3, Draw.accent());
		return y + 16;
	}

	private static void key(DrawContext g, String text, int x, int y, int w, boolean pressed) {
		Draw.round(g, x, y, w, 20, pressed ? Draw.accent() : 0x90101014);
		g.drawCenteredTextWithShadow(MinecraftClient.getInstance().textRenderer, text, x + w / 2, y + 6, 0xFFFFFFFF);
	}
}
