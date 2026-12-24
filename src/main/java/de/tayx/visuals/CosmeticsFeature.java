package de.tayx.visuals;

import de.tayx.visuals.model.Mesh;
import de.tayx.visuals.model.Models;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;

/** Zeichnet die 3D-Cosmetics am eigenen Spieler. */
public class CosmeticsFeature extends FeatureRenderer<PlayerEntityRenderState, PlayerEntityModel> {
	public CosmeticsFeature(FeatureRendererContext<PlayerEntityRenderState, PlayerEntityModel> context) {
		super(context);
	}

	@Override
	public void render(MatrixStack matrices, OrderedRenderCommandQueue queue, int light,
					   PlayerEntityRenderState state, float limbAngle, float limbDistance) {
		MinecraftClient client = MinecraftClient.getInstance();
		if (client.player == null || state.id != client.player.getId() || state.invisible || state.spectator) return;

		Mesh head = new Mesh(), body = new Mesh(), root = new Mesh();
		Models.build(Config::on, state.age, head, body, root);

		if (!head.cubes.isEmpty()) {
			matrices.push();
			getContextModel().head.applyTransform(matrices);
			MeshRenderer.submit(matrices, queue, light, head);
			matrices.pop();
		}
		if (!body.cubes.isEmpty()) {
			matrices.push();
			getContextModel().body.applyTransform(matrices);
			MeshRenderer.submit(matrices, queue, light, body);
			matrices.pop();
		}
		if (!root.cubes.isEmpty()) MeshRenderer.submit(matrices, queue, light, root);
	}
}
