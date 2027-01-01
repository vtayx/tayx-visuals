package de.tayx.visuals;

import de.tayx.visuals.gui.Draw;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

/** Kleine Bildschirm-Effekte. Nur Anzeige, nichts davon macht etwas im Spiel. */
public class ScreenFx {
	public static void render(DrawContext g, MinecraftClient mc, long now) {
		int w = g.getScaledWindowWidth(), h = g.getScaledWindowHeight();
		float t = (now % 3_600_000L) / 1000f;
		if (Config.on("screenfx")) particles(g, w, h, t);
		if (Config.on("speedlines") && mc.player.isSprinting()) {
			for (int i = 0; i < 16; i++) {
				float p = (t * 2.2f + i * 0.37f) % 1f;
				int y = (i * 61) % h, len = 14 + i % 4 * 10, shift = (int) (p * 46);
				int color = (int) ((1 - p) * 110) << 24 | 0xFFFFFF;
				if (i % 2 == 0) g.fill(46 - shift, y, 46 - shift + len, y + 1, color);
				else g.fill(w - 46 + shift - len, y, w - 46 + shift, y + 1, color);
			}
		}
		if (Config.on("hitmarker") && now - Combat.lastHit < 250) {
			float p = (now - Combat.lastHit) / 250f;
			int color = (int) ((1 - p) * 255) << 24 | Modules.group("hitmarker.color").argb() & 0xFFFFFF;
			int gap = 3 + (int) (p * 4);
			for (int i = 0; i < 4; i++) {
				int dx = i % 2 == 0 ? -1 : 1, dy = i < 2 ? -1 : 1;
				for (int k = gap; k < gap + 4; k++) g.fill(w / 2 + dx * k, h / 2 + dy * k, w / 2 + dx * k + 1, h / 2 + dy * k + 1, color);
			}
		}
		if (Config.on("killbanner") && now - Combat.lastKill < 2000) {
			float age = (now - Combat.lastKill) / 1000f;
			float in = Math.min(1, age * 5), out = Math.min(1, (2 - age) * 3);
			int alpha = (int) (out * 255);
			int color = Modules.group("killbanner.color").argb() & 0xFFFFFF;
			int half = (int) (60 * (1 - (1 - in) * (1 - in) * (1 - in)));
			int y = h / 4;
			Draw.round(g, w / 2 - half, y, half * 2, 20, 10, (int) (out * 190) << 24);
			g.fill(w / 2 - half + 10, y + 19, w / 2 + half - 10, y + 20, alpha << 24 | color);
			// sehr kleine Deckkraft zeichnet Minecraft als voll, deshalb erst ab 8
			if (in >= 1 && alpha >= 8) g.drawCenteredTextWithShadow(mc.textRenderer, "KILL  x" + Combat.kills, w / 2, y + 6, alpha << 24 | color);
		}
		if (Config.on("hotbarglow")) {
			int x = w / 2 - 91 + mc.player.getInventory().getSelectedSlot() * 20;
			int color = Modules.group("hotbarglow.color").argb() & 0xFFFFFF;
			int alpha = 150 + (int) (80 * Math.sin(t * 4));
			g.fill(x, h - 25, x + 22, h - 23, alpha << 24 | color);
			g.fill(x + 2, h - 27, x + 20, h - 25, alpha / 3 << 24 | color);
		}
	}

	private static void particles(DrawContext g, int w, int h, float t) {
		Modules.Group style = Modules.group("screenfx.style");
		int[] colors = {0xC0FFFFFF, 0xD0FF9FCB, 0xD0FF8A2B, 0x909FE8FF};
		for (int kind = 0; kind < 4; kind++) {
			if (!style.selected(kind)) continue;
			boolean rising = kind >= 2;
			for (int i = 0; i < 22; i++) {
				float travel = (t * (14 + i % 5 * 6) + i * 97 + kind * 41) % (h + 10);
				int y = (int) (rising ? h - travel : travel - 5);
				int x = (int) (((i * 149 + kind * 67) % 997) / 997f * w + Math.sin(t * 0.9f + i) * 10);
				int s = 2 + i % 2;
				Draw.round(g, x, y, kind == 1 ? s + 2 : s, s, s, colors[kind]);
			}
		}
	}
}
