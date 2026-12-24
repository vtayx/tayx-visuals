package de.tayx.visuals.mixin;

import de.tayx.visuals.Combat;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayerInteractionManager.class)
public class AttackMixin {
	@Inject(method = "attackEntity", at = @At("HEAD"))
	private void tayx$attack(PlayerEntity player, Entity target, CallbackInfo ci) {
		if (target instanceof LivingEntity living) Combat.attack(living);
	}
}
