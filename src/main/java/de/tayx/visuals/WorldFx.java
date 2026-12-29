package de.tayx.visuals;

import de.tayx.visuals.model.Effects;
import de.tayx.visuals.model.Mesh;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.border.WorldBorder;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/** Alle 3D-Effekte in der Welt: Kill-Animationen, Treffer, Sprungkreise, Band-Spur. */
public class WorldFx {
	private static final int KILL = 0, HIT = 1, JUMP = 2;

	private record Fx(int kind, int type, double x, double y, double z, long start, long seed) {}

	private static final List<Fx> ACTIVE = new ArrayList<>();
	private static final Deque<double[]> TRAIL = new ArrayDeque<>();
	private static long ticks;

	public static void kill(double x, double y, double z) {
		Modules.Group style = Modules.group("killfx.style");
		List<Integer> chosen = new ArrayList<>();
		for (int i = 0; i < style.options().length; i++) if (style.selected(i)) chosen.add(i);
		if (chosen.isEmpty()) return;
		long seed = (long) (Math.random() * 100000);
		if (Modules.group("killfx.mode").index() == 0) {
			add(new Fx(KILL, chosen.get((int) (seed % chosen.size())), x, y, z, ticks, seed));
		} else {
			for (int i = 0; i < Math.min(3, chosen.size()); i++) add(new Fx(KILL, chosen.get(i), x, y, z, ticks, seed));
		}
	}

	public static void hit(double x, double y, double z) {
		add(new Fx(HIT, 0, x, y, z, ticks, (long) (Math.random() * 100000)));
	}

	public static void jump(double x, double y, double z) {
		add(new Fx(JUMP, 0, x, y, z, ticks, 0));
	}

	private static void add(Fx fx) {
		if (ACTIVE.size() >= 12) ACTIVE.remove(0); // Obergrenze fuer schwache PCs
		ACTIVE.add(fx);
	}

	private static int duration(Fx fx) {
		if (fx.kind() == HIT) return 7;
		if (fx.kind() == JUMP) return 16;
		return (int) (Effects.DURATION * new float[]{1.5f, 1f, 0.7f}[Modules.group("killfx.speed").index()]);
	}

	public static void tick(MinecraftClient client) {
		if (client.world == null) {
			ACTIVE.clear();
			TRAIL.clear();
			return;
		}
		if (client.isPaused()) return;
		ticks++;
		ACTIVE.removeIf(fx -> ticks - fx.start() >= duration(fx));
		ClientPlayerEntity p = client.player;
		if (p != null && Config.on("ribbon")) {
			TRAIL.addFirst(new double[]{p.getX(), p.getY(), p.getZ()});
			while (TRAIL.size() > 16) TRAIL.removeLast();
		} else {
			TRAIL.clear();
		}
	}

	/** vom WorldRenderer aufgerufen; camera = Kameraposition */
	public static void render(MatrixStack matrices, Vec3d camera, OrderedRenderCommandQueue queue) {
		MinecraftClient client = MinecraftClient.getInstance();
		if (client.world == null) return;
		float partial = client.getRenderTickCounter().getTickProgress(false);

		for (Fx fx : ACTIVE) {
			float p = (ticks - fx.start() + partial) / duration(fx);
			if (p >= 1) continue;
			Mesh mesh = new Mesh();
			mesh.scale(1, -1, 1); // in der Welt zeigt y nach oben
			if (fx.kind() == KILL) {
				float size = new float[]{0.7f, 1f, 1.45f}[Modules.group("killfx.size").index()];
				mesh.scale(size, size, size);
				Effects.build(fx.type(), p, fx.seed(), mesh);
			} else if (fx.kind() == HIT) {
				impact(mesh, p, fx.seed());
			} else {
				jumpCircle(mesh, p);
			}
			place(matrices, queue, mesh, fx.x() - camera.x, fx.y() - camera.y, fx.z() - camera.z);
		}

		if (Config.on("border") && Modules.group("border.style").index() == 0 && client.player != null) {
			borderLines(matrices, camera, queue, client, partial);
		}

		if (TRAIL.size() > 2 && client.player != null && !client.options.getPerspective().isFirstPerson()) {
			Mesh mesh = new Mesh();
			int color = Modules.group("ribbon.color").argb();
			double[] head = TRAIL.peekFirst(), last = null;
			int i = 0;
			for (double[] at : TRAIL) {
				if (last != null) {
					float fade = 1 - i / (float) TRAIL.size();
					float x1 = (float) (last[0] - head[0]) * 16, y1 = (float) (last[1] - head[1]) * 16, z1 = (float) (last[2] - head[2]) * 16;
					float x2 = (float) (at[0] - head[0]) * 16, y2 = (float) (at[1] - head[1]) * 16, z2 = (float) (at[2] - head[2]) * 16;
					// nur zeichnen, wenn man sich bewegt hat (kein Teleport)
					float moved = Math.abs(x2 - x1) + Math.abs(y2 - y1) + Math.abs(z2 - z1);
					if (moved > 0.4f && moved < 80) {
						for (int h = 0; h < 3; h++) {
							Effects.line(mesh, x1, y1 + 3 + h * 5, z1, x2, y2 + 3 + h * 5, z2, 0.4f + fade * 0.6f,
								Effects.alpha(color, fade * 0.7f));
						}
					}
				}
				last = at;
				i++;
			}
			place(matrices, queue, mesh, head[0] - camera.x, head[1] - camera.y, head[2] - camera.z);
		}
	}

	/** nur ein paar Striche statt der Wand: hoechstens ein paar Dutzend kleine Boxen */
	private static void borderLines(MatrixStack matrices, Vec3d camera, OrderedRenderCommandQueue queue, MinecraftClient client, float partial) {
		WorldBorder border = client.world.getWorldBorder();
		double west = border.getBoundWest(), east = border.getBoundEast();
		double north = border.getBoundNorth(), south = border.getBoundSouth();
		double px = camera.x, pz = camera.z, base = Math.floor(client.player.getY());
		double reach = 24;
		int color = Modules.group("border.color").argb();
		Mesh mesh = new Mesh(); // Ursprung: (px, base, pz), 16 Einheiten = 1 Block
		for (int side = 0; side < 4; side++) {
			boolean alongZ = side < 2;
			double at = side == 0 ? west : side == 1 ? east : side == 2 ? north : south;
			if (Math.abs(at - (alongZ ? px : pz)) > reach) continue;
			double mid = alongZ ? pz : px;
			double from = Math.max(mid - reach, alongZ ? north : west), to = Math.min(mid + reach, alongZ ? south : east);
			if (from >= to) continue;
			float fixed = (float) (at - (alongZ ? px : pz)) * 16;
			// senkrechte Striche alle 4 Bloecke, fest an der Welt
			for (double along = Math.ceil(from / 4) * 4; along <= to; along += 4) {
				float o = (float) (along - mid) * 16;
				if (alongZ) Effects.line(mesh, fixed, -16, o, fixed, 80, o, 0.7f, color);
				else Effects.line(mesh, o, -16, fixed, o, 80, fixed, 0.7f, color);
			}
			// eine Linie auf Augenhoehe
			float a = (float) (from - mid) * 16, b = (float) (to - mid) * 16;
			if (alongZ) Effects.line(mesh, fixed, 24, a, fixed, 24, b, 0.7f, color);
			else Effects.line(mesh, a, 24, fixed, b, 24, fixed, 0.7f, color);
		}
		if (!mesh.cubes.isEmpty()) place(matrices, queue, mesh, 0, base - camera.y, 0);
	}

	private static void place(MatrixStack matrices, OrderedRenderCommandQueue queue, Mesh mesh, double x, double y, double z) {
		matrices.push();
		matrices.translate(x, y, z);
		MeshRenderer.submit(matrices, queue, 0xF000F0, mesh);
		matrices.pop();
	}

	/** drei Schnitte und Funken am getroffenen Ziel */
	static void impact(Mesh m, float p, long seed) {
		int color = Modules.group("impact.color").argb();
		int style = Modules.group("impact.style").index();
		java.util.Random r = new java.util.Random(seed);
		float spin = r.nextFloat() * 6;
		if (style != 2) {
			for (int i = 0; i < (style == 0 ? 3 : 2); i++) {
				float a = spin + i * 2.1f, len = 6 + p * 16;
				float x = (float) Math.cos(a) * len, y = (float) Math.sin(a) * len * 0.8f, z = (float) Math.sin(a * 2) * 4;
				Effects.line(m, -x, -y, -z, x, y, z, (1 - p) * 0.9f + 0.1f, Effects.alpha(color, 1 - p));
				Effects.line(m, -x * 0.8f, -y * 0.8f, -z, x * 0.8f, y * 0.8f, z, (1 - p) * 0.35f, Effects.alpha(0xFFFFFF, 1 - p));
			}
		}
		for (int i = 0; i < (style == 2 ? 26 : 10); i++) {
			float a = r.nextFloat() * 6.283f, b = r.nextFloat() * 6.283f, far = 4 + p * (10 + r.nextFloat() * 12);
			float x = (float) (Math.cos(a) * Math.cos(b)), y = (float) Math.sin(b), z = (float) (Math.sin(a) * Math.cos(b));
			m.cube(x * far, y * far, z * far, (1 - p) * 2 + 0.3f, Effects.alpha(i % 3 == 0 ? 0xFFFFFF : color, 1 - p));
		}
	}

	static void jumpCircle(Mesh m, float p) {
		int color = Modules.group("jumpcircle.color").argb();
		float grow = 1 - (1 - p) * (1 - p);
		Effects.ring(m, 3 + grow * 18, 0.6f, 0.4f, 1.6f, 36, Effects.alpha(color, 1 - p));
		Effects.ring(m, 2 + grow * 11, 0.6f, 0.4f, 0.7f, 28, Effects.alpha(0xFFFFFF, (1 - p) * 0.7f));
		for (int i = 0; i < 8; i++) {
			float a = i * 0.785f + p * 3, rad = 3 + grow * 19;
			m.cube((float) Math.cos(a) * rad, -p * 8, (float) Math.sin(a) * rad, (1 - p) * 1.6f + 0.2f, Effects.alpha(color, 1 - p));
		}
	}
}
