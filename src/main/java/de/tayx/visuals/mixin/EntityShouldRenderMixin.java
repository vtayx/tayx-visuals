package de.tayx.visuals.mixin;

import de.tayx.visuals.Config;
import de.tayx.visuals.Modules;
import net.minecraft.client.render.Frustum;
import net.minecraft.client.render.entity.EntityRenderManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.decoration.ItemFrameEntity;
import net.minecraft.entity.decoration.DisplayEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Light Border: Server-Deko aus Item-/Block-Displays auf Wunsch nicht zeichnen. */
@Mixin(EntityRenderManager.class)
public class EntityShouldRenderMixin {
	@Inject(method = "shouldRender", at = @At("HEAD"), cancellable = true)
	private void tayx$hideDisplays(Entity entity, Frustum frustum, double x, double y, double z, CallbackInfoReturnable<Boolean> cir) {
		// FPS Boost: Kleinkram weiter als 24 Bloecke weg nicht zeichnen
		if ((entity instanceof ItemEntity || entity instanceof ExperienceOrbEntity || entity instanceof ItemFrameEntity
				|| entity instanceof ArmorStandEntity) && Config.on("fpsboost") && Modules.group("fpsboost.what").selected(12)
				&& entity.squaredDistanceTo(x, y, z) > 24 * 24) {
			cir.setReturnValue(false);
		}
		if ((entity instanceof DisplayEntity.ItemDisplayEntity || entity instanceof DisplayEntity.BlockDisplayEntity)
				&& Config.on("border") && Modules.group("border.displays").index() == 1) {
			cir.setReturnValue(false);
		}
	}
}
