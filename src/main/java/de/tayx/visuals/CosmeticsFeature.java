package de.tayx.visuals;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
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
import net.minecraft.util.math.RotationAxis;

/** 3D-Cosmetics am eigenen Spieler. Einheiten sind Modell-Pixel, y zeigt nach unten, +z nach hinten. */
public class CosmeticsFeature extends FeatureRenderer<PlayerEntityRenderState, PlayerEntityModel> {
	private static final Identifier WHITE = Identifier.of("tayxvisuals", "white");
	private static boolean whiteReady;

	public CosmeticsFeature(FeatureRendererContext<PlayerEntityRenderState, PlayerEntityModel> context) {
		super(context);
	}

	private static RenderLayer layer() {
		if (!whiteReady) {
			NativeImage image = new NativeImage(1, 1, true);
			image.setColorArgb(0, 0, 0xFFFFFFFF);
			MinecraftClient.getInstance().getTextureManager()
				.registerTexture(WHITE, new NativeImageBackedTexture(() -> "tayx white", image));
			whiteReady = true;
		}
		return RenderLayers.entityCutoutNoCull(WHITE);
	}

	@Override
	public void render(MatrixStack matrices, OrderedRenderCommandQueue queue, int light,
					   PlayerEntityRenderState state, float limbAngle, float limbDistance) {
		MinecraftClient client = MinecraftClient.getInstance();
		if (client.player == null || state.id != client.player.getId() || state.invisible || state.spectator) return;
		Config c = Config.get();
		float age = state.age;

		if (c.wings) {
			int color = Cosmetics.color(c.wingColor);
			for (int side = -1; side <= 1; side += 2) {
				matrices.push();
				getContextModel().body.applyTransform(matrices);
				matrices.translate(side / 16f, 3 / 16f, 2.4f / 16f);
				float flap = 0.45f + 0.35f * (float) Math.sin(age * 0.15f);
				matrices.multiply(RotationAxis.POSITIVE_Y.rotation(-side * flap));
				for (int i = 0; i < 7; i++) {
					float near = side * i * 2f, far = side * (i + 1) * 2f;
					float top = -i * 0.9f + (i > 4 ? (i - 4) * 1.6f : 0);
					float length = i < 4 ? 6 + i * 1.6f : 12 - (i - 4) * 2.2f;
					box(matrices, queue, light, Math.min(near, far), top, 0, Math.max(near, far), top + 2, 0.8f, color);
					box(matrices, queue, light, Math.min(near, far) + 0.15f, top + 2, 0.2f,
						Math.max(near, far) - 0.15f, top + length, 0.6f, shade(color, i % 2 == 0 ? 0.85f : 0.65f));
				}
				matrices.pop();
			}
		}

		if (c.backpack) {
			int color = Cosmetics.color(c.backpackColor);
			matrices.push();
			getContextModel().body.applyTransform(matrices);
			box(matrices, queue, light, -3.5f, 1, 2.1f, 3.5f, 10.5f, 5.2f, color);
			box(matrices, queue, light, -2.5f, 6, 5.2f, 2.5f, 9.5f, 6.4f, shade(color, 0.7f));
			box(matrices, queue, light, -3.6f, 1, 2f, 3.6f, 3.2f, 5.4f, shade(color, 0.8f));
			box(matrices, queue, light, -0.5f, 3, 5.4f, 0.5f, 4.2f, 5.7f, 0xFFE8C45A);
			box(matrices, queue, light, -3.3f, -0.4f, -2.5f, -2.1f, 8, -2.1f, shade(color, 0.55f));
			box(matrices, queue, light, 2.1f, -0.4f, -2.5f, 3.3f, 8, -2.1f, shade(color, 0.55f));
			matrices.pop();
		}

		if (c.glasses) {
			int lens = Cosmetics.color(c.glassesColor);
			int frame = 0xFF101014;
			matrices.push();
			getContextModel().head.applyTransform(matrices);
			for (int side = -1; side <= 1; side += 2) {
				float a = side * 0.5f, b = side * 3.7f;
				float x1 = Math.min(a, b), x2 = Math.max(a, b);
				box(matrices, queue, light, x1, -4.6f, -4.75f, x2, -2.4f, -4.55f, frame);
				box(matrices, queue, light, x1 + 0.35f, -4.25f, -4.85f, x2 - 0.35f, -2.75f, -4.75f, lens);
				box(matrices, queue, light, side * 4.55f - 0.15f, -4.3f, -4.7f, side * 4.55f + 0.15f, -3.7f, 0.5f, frame);
				box(matrices, queue, light, Math.min(side * 3.7f, side * 4.7f), -4.3f, -4.75f,
					Math.max(side * 3.7f, side * 4.7f), -3.7f, -4.55f, frame);
			}
			box(matrices, queue, light, -0.5f, -4.1f, -4.75f, 0.5f, -3.6f, -4.55f, frame);
			matrices.pop();
		}

		if (c.halo) {
			matrices.push();
			getContextModel().head.applyTransform(matrices);
			matrices.translate(0, (-11.5f + (float) Math.sin(age * 0.1f) * 0.5f) / 16f, 0);
			matrices.multiply(RotationAxis.POSITIVE_Y.rotation(age * 0.05f));
			for (int i = 0; i < 16; i++) {
				matrices.push();
				matrices.multiply(RotationAxis.POSITIVE_Y.rotation((float) (i * Math.PI / 8)));
				box(matrices, queue, 0xF000F0, -1.05f, -0.4f, 4.4f, 1.05f, 0.4f, 5.4f, 0xFFFFE066);
				matrices.pop();
			}
			matrices.pop();
		}

		if (c.pet) pet(matrices, queue, light, age, Math.floorMod(c.petType, Cosmetics.PET_NAMES.length));
	}

	private static void pet(MatrixStack m, OrderedRenderCommandQueue q, int light, float age, int type) {
		m.push();
		m.translate(11 / 16f, (-5 + (float) Math.sin(age * 0.12f) * 1.3f) / 16f, 1 / 16f);
		m.multiply(RotationAxis.POSITIVE_Y.rotation((float) Math.sin(age * 0.04f) * 0.35f));
		int body = type == 0 ? 0xFFE8943A : type == 1 ? 0xFF6FD35B : 0xFFFFD23F;
		box(m, q, light, -3, -3, -3, 3, 3, 3, body);
		// Augen
		box(m, q, light, -2, -1.2f, -3.2f, -0.8f, 0.3f, -3f, 0xFF15151A);
		box(m, q, light, 0.8f, -1.2f, -3.2f, 2, 0.3f, -3f, 0xFF15151A);
		if (type == 0) { // Katze: Ohren, Nase, Schwanz
			box(m, q, light, -3, -4.6f, -2, -1.4f, -3, -0.8f, body);
			box(m, q, light, 1.4f, -4.6f, -2, 3, -3, -0.8f, body);
			box(m, q, light, -0.4f, 0.7f, -3.2f, 0.4f, 1.3f, -3, 0xFFFF9AAE);
			box(m, q, light, -0.6f, -1.5f, 3, 0.6f, 1.5f, 4.2f, shade(body, 0.8f));
		} else if (type == 1) { // Slime: Mund
			box(m, q, light, -0.8f, 1, -3.2f, 0.8f, 1.8f, -3, 0xFF2E6B28);
		} else { // Biene: Streifen und Fluegel
			box(m, q, light, -3.1f, -3.1f, -0.6f, 3.1f, 3.1f, 0.6f, 0xFF25201A);
			box(m, q, light, -3.1f, -3.1f, 1.8f, 3.1f, 3.1f, 3.1f, 0xFF25201A);
			float up = (float) Math.sin(age * 1.4f) * 1.2f;
			box(m, q, light, -5.5f, -4 - up, -1, -1, -3.6f - up, 2, 0xFFEAF6FF);
			box(m, q, light, 1, -4 - up, -1, 5.5f, -3.6f - up, 2, 0xFFEAF6FF);
		}
		m.pop();
	}

	private static int shade(int argb, float f) {
		return 0xFF000000 | (int) (((argb >> 16) & 255) * f) << 16
			| (int) (((argb >> 8) & 255) * f) << 8 | (int) ((argb & 255) * f);
	}

	private static void box(MatrixStack matrices, OrderedRenderCommandQueue queue, int light,
							float x1, float y1, float z1, float x2, float y2, float z2, int color) {
		float a = x1 / 16f, b = y1 / 16f, c = z1 / 16f, d = x2 / 16f, e = y2 / 16f, f = z2 / 16f;
		queue.submitCustom(matrices, layer(), (entry, vc) -> {
			quad(vc, entry, light, color, 0, 0, -1, a, b, c, d, b, c, d, e, c, a, e, c);
			quad(vc, entry, light, color, 0, 0, 1, d, b, f, a, b, f, a, e, f, d, e, f);
			quad(vc, entry, light, color, -1, 0, 0, a, b, f, a, b, c, a, e, c, a, e, f);
			quad(vc, entry, light, color, 1, 0, 0, d, b, c, d, b, f, d, e, f, d, e, c);
			quad(vc, entry, light, color, 0, -1, 0, a, b, f, d, b, f, d, b, c, a, b, c);
			quad(vc, entry, light, color, 0, 1, 0, a, e, c, d, e, c, d, e, f, a, e, f);
		});
	}

	private static void quad(VertexConsumer vc, MatrixStack.Entry entry, int light, int color,
							 float nx, float ny, float nz, float... p) {
		for (int i = 0; i < 4; i++) {
			vc.vertex(entry, p[i * 3], p[i * 3 + 1], p[i * 3 + 2])
				.color(color)
				.texture(0.5f, 0.5f)
				.overlay(OverlayTexture.DEFAULT_UV)
				.light(light)
				.normal(entry, nx, ny, nz);
		}
	}
}
