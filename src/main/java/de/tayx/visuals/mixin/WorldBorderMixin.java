package de.tayx.visuals.mixin;

import de.tayx.visuals.Config;
import net.minecraft.client.render.WorldBorderRendering;
import net.minecraft.client.render.state.WorldBorderRenderState;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Teure Weltgrenze (samt Texturen/Shader aus Server-Packs) nicht zeichnen. */
@Mixin(WorldBorderRendering.class)
public class WorldBorderMixin {
	@Inject(method = "render", at = @At("HEAD"), cancellable = true)
	private void tayx$lightBorder(WorldBorderRenderState state, Vec3d cameraPos, double viewDistanceBlocks, double farPlaneDistance, CallbackInfo ci) {
		if (Config.on("border")) ci.cancel();
	}
}
