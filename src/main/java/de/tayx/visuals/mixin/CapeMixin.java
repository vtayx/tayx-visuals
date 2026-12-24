package de.tayx.visuals.mixin;

import de.tayx.visuals.Config;
import de.tayx.visuals.Cosmetics;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.entity.player.SkinTextures;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractClientPlayerEntity.class)
public class CapeMixin {
	@Inject(method = "getSkin", at = @At("RETURN"), cancellable = true)
	private void tayx$cape(CallbackInfoReturnable<SkinTextures> cir) {
		if (!Config.on("cape") || (Object) this != MinecraftClient.getInstance().player) return;
		SkinTextures s = cir.getReturnValue();
		cir.setReturnValue(new SkinTextures(s.body(), Cosmetics.cape(), s.elytra(), s.model(), s.secure()));
	}
}
