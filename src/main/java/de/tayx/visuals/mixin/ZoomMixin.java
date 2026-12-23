package de.tayx.visuals.mixin;

import de.tayx.visuals.Config;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.util.InputUtil;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public class ZoomMixin {
	@Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
	private void tayx$zoom(Camera camera, float tickDelta, boolean changingFov, CallbackInfoReturnable<Float> cir) {
		MinecraftClient client = MinecraftClient.getInstance();
		Config c = Config.get();
		if (c.zoom && changingFov && client.currentScreen == null && InputUtil.isKeyPressed(client.getWindow(), c.zoomKey)) {
			cir.setReturnValue(cir.getReturnValueF() * 0.3f);
		}
	}
}
