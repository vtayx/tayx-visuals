package de.tayx.visuals;

import de.tayx.visuals.model.Mesh;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;

/** Schickt ein Mesh an Minecraft: deckende Wuerfel normal, durchsichtige leuchtend und weich. */
public class MeshRenderer {
	private static final Identifier WHITE = Identifier.of("tayxvisuals", "white");
	private static boolean whiteReady;

	private static void createTexture() {
		if (whiteReady) return;
		NativeImage image = new NativeImage(1, 1, true);
		image.setColorArgb(0, 0, 0xFFFFFFFF);
		MinecraftClient.getInstance().getTextureManager()
			.registerTexture(WHITE, new NativeImageBackedTexture(() -> "tayx white", image));
		whiteReady = true;
	}

	public static void submit(MatrixStack matrices, OrderedRenderCommandQueue queue, int light, Mesh mesh) {
		createTexture();
		boolean solid = false, clear = false;
		for (Mesh.Cube cube : mesh.cubes) {
			if ((cube.color() >>> 24) == 255) solid = true;
			else clear = true;
		}
		if (solid) queue.submitCustom(matrices, RenderLayers.entityCutoutNoCull(WHITE), (entry, buffer) -> draw(entry, buffer, mesh, light, true));
		if (clear) queue.submitCustom(matrices, RenderLayers.entityTranslucentEmissive(WHITE), (entry, buffer) -> draw(entry, buffer, mesh, light, false));
	}

	private static void draw(MatrixStack.Entry entry, VertexConsumer buffer, Mesh mesh, int light, boolean solid) {
		for (Mesh.Cube cube : mesh.cubes) {
			if (((cube.color() >>> 24) == 255) != solid) continue;
			int l = cube.glow() ? 0xF000F0 : light;
			float[] c = cube.corners();
			if (cube.quad()) {
				for (int i = 0; i < 4; i++) vertex(buffer, entry, c, i, cube.color(), l);
				continue;
			}
			for (int f = 0; f < 6; f++) {
				int color = Mesh.shade(cube.color(), Mesh.LIGHT[f]);
				for (int i : Mesh.FACES[f]) vertex(buffer, entry, c, i, color, l);
			}
		}
	}

	private static void vertex(VertexConsumer buffer, MatrixStack.Entry entry, float[] c, int i, int color, int light) {
		buffer.vertex(entry, c[i * 3] / 16f, c[i * 3 + 1] / 16f, c[i * 3 + 2] / 16f)
			.color(color)
			.texture(0.5f, 0.5f)
			.overlay(OverlayTexture.DEFAULT_UV)
			.light(light)
			.normal(entry, 0, 1, 0);
	}
}
