package de.tayx.visuals.mixin;

import de.tayx.visuals.Config;
import de.tayx.visuals.Modules;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** FPS Boost: nur jedes dritte Partikel anzeigen. */
@Mixin(ParticleManager.class)
public class ParticleLimitMixin {
	private int tayx$count;

	@Inject(method = "addParticle(Lnet/minecraft/client/particle/Particle;)V", at = @At("HEAD"), cancellable = true)
	private void tayx$limit(Particle particle, CallbackInfo ci) {
		if (Config.on("fpsboost") && Modules.group("fpsboost.what").selected(13) && ++tayx$count % 3 != 0) ci.cancel();
	}
}
