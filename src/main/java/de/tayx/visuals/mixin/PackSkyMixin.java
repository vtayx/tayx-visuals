package de.tayx.visuals.mixin;

import de.tayx.visuals.PackSky;
import net.minecraft.resource.DirectoryResourcePack;
import net.minecraft.resource.InputSupplier;
import net.minecraft.resource.ResourcePack;
import net.minecraft.resource.ResourceType;
import net.minecraft.resource.ZipResourcePack;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.io.InputStream;

/** Nur Zip- und Ordner-Packs, das Vanilla-Pack bleibt unberuehrt. */
@Mixin({ZipResourcePack.class, DirectoryResourcePack.class})
public class PackSkyMixin {
	@Inject(method = "open(Lnet/minecraft/resource/ResourceType;Lnet/minecraft/util/Identifier;)Lnet/minecraft/resource/InputSupplier;",
		at = @At("HEAD"), cancellable = true)
	private void tayx$open(ResourceType type, Identifier id, CallbackInfoReturnable<InputSupplier<InputStream>> cir) {
		if (PackSky.blocked(id)) cir.setReturnValue(null);
	}

	@ModifyVariable(method = "findResources(Lnet/minecraft/resource/ResourceType;Ljava/lang/String;Ljava/lang/String;Lnet/minecraft/resource/ResourcePack$ResultConsumer;)V",
		at = @At("HEAD"), argsOnly = true)
	private ResourcePack.ResultConsumer tayx$find(ResourcePack.ResultConsumer consumer) {
		return PackSky.filter(consumer);
	}
}
