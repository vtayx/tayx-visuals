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
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;

/** Zeichnet die 3D-Cosmetics am eigenen Spieler, den Strohhut bei allen mit Rang. */
public class CosmeticsFeature extends FeatureRenderer<PlayerEntityRenderState, PlayerEntityModel> {
	public CosmeticsFeature(FeatureRendererContext<PlayerEntityRenderState, PlayerEntityModel> context) {
		super(context);
	}

	@Override
	public void render(MatrixStack matrices, OrderedRenderCommandQueue queue, int light,
					   PlayerEntityRenderState state, float limbAngle, float limbDistance) {
		MinecraftClient client = MinecraftClient.getInstance();
		if (client.player == null || client.world == null || state.invisible || state.spectator) return;
		boolean self = state.id == client.player.getId();
		Entity entity = client.world.getEntityById(state.id);
		boolean straw = Config.on("rankhat") && entity instanceof PlayerEntity player
			&& Modules.role(player.getName().getString()) != null;
		if (!self && !straw) return;

		Mesh head = new Mesh(), body = new Mesh(), root = new Mesh();
		// unter dem Strohhut keine anderen Huete
		Models.build(id -> id.equals("rankhat") ? straw : self && Config.on(id)
			&& !(straw && (id.equals("hat") || id.equals("chinahat") || id.equals("headwear"))), state.age, head, body, root);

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
