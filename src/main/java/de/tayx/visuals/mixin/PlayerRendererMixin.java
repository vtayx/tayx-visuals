package de.tayx.visuals.mixin;

import de.tayx.visuals.CosmeticsFeature;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerEntityRenderer.class)
public class PlayerRendererMixin {
	@SuppressWarnings("unchecked")
	@Inject(method = "<init>", at = @At("TAIL"))
	private void tayx$addCosmetics(CallbackInfo ci) {
		FeatureRendererContext<PlayerEntityRenderState, PlayerEntityModel> context =
			(FeatureRendererContext<PlayerEntityRenderState, PlayerEntityModel>) (Object) this;
		((AddFeatureInvoker) this).tayx$addFeature(new CosmeticsFeature(context));
	}
}
