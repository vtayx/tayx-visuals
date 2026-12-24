package de.tayx.visuals;

import de.tayx.visuals.model.Mesh;
import de.tayx.visuals.model.Models;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;

/** Zeichnet die 3D-Cosmetics am eigenen Spieler. */
public class CosmeticsFeature extends FeatureRenderer<PlayerEntityRenderState, PlayerEntityModel> {
	private static final Identifier WHITE = Identifier.of("tayxvisuals", "white");
	private static boolean whiteReady;

	public CosmeticsFeature(FeatureRendererContext<PlayerEntityRenderState, PlayerEntityModel> context) {
		super(context);
	}

	private static void createTexture() {
		if (whiteReady) return;
		NativeImage image = new NativeImage(1, 1, true);
		image.setColorArgb(0, 0, 0xFFFFFFFF);
		MinecraftClient.getInstance().getTextureManager()
			.registerTexture(WHITE, new NativeImageBackedTexture(() -> "tayx white", image));
		whiteReady = true;
	}

	@Override
	public void render(MatrixStack matrices, OrderedRenderCommandQueue queue, int light,
					   PlayerEntityRenderState state, float limbAngle, float limbDistance) {
		MinecraftClient client = MinecraftClient.getInstance();
		if (client.player == null || state.id != client.player.getId() || state.invisible || state.spectator) return;
		createTexture();

		Mesh head = new Mesh(), body = new Mesh(), root = new Mesh();
		Models.build(Config::on, state.age, head, body, root);

		if (!head.cubes.isEmpty()) {
			matrices.push();
			getContextModel().head.applyTransform(matrices);
			submit(matrices, queue, light, head);
			matrices.pop();
		}
		if (!body.cubes.isEmpty()) {
			matrices.push();
			getContextModel().body.applyTransform(matrices);
			submit(matrices, queue, light, body);
			matrices.pop();
		}
		if (!root.cubes.isEmpty()) submit(matrices, queue, light, root);
	}

	private static void submit(MatrixStack matrices, OrderedRenderCommandQueue queue, int light, Mesh mesh) {
		queue.submitCustom(matrices, RenderLayers.entityCutoutNoCull(WHITE), (entry, buffer) -> {
			for (Mesh.Cube cube : mesh.cubes) {
				int l = cube.glow() ? 0xF000F0 : light;
				for (int f = 0; f < 6; f++) {
					int color = Mesh.shade(cube.color(), Mesh.LIGHT[f]);
					for (int corner : Mesh.FACES[f]) vertex(buffer, entry, cube.corners(), corner, color, l);
				}
			}
		});
	}

	private static void vertex(VertexConsumer buffer, MatrixStack.Entry entry, float[] c, int i, int color, int light) {
		buffer.vertex(entry, c[i * 3] / 16f, c[i * 3 + 1] / 16f, c[i * 3 + 2] / 16f)
			.color(color)
			.texture(0.5f, 0.5f)
			.overlay(OverlayTexture.DEFAULT_UV)
			.light(light)
			.normal(entry, 0, -1, 0);
	}
}
