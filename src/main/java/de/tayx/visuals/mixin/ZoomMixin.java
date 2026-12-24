package de.tayx.visuals.mixin;

import de.tayx.visuals.Config;
import de.tayx.visuals.Modules;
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
		if (Config.on("zoom") && changingFov && client.currentScreen == null
			&& InputUtil.isKeyPressed(client.getWindow(), Config.get().zoomKey)) {
			cir.setReturnValue(cir.getReturnValueF() / new float[]{2f, 3f, 5f, 8f}[Modules.group("zoom.strength").index()]);
		}
	}
}
