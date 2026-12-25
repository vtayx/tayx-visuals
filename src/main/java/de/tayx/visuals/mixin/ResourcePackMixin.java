package de.tayx.visuals.mixin;

import de.tayx.visuals.Config;
import de.tayx.visuals.Modules;
import net.minecraft.client.network.ClientCommonNetworkHandler;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.packet.c2s.common.ResourcePackStatusC2SPacket;
import net.minecraft.network.packet.s2c.common.ResourcePackSendS2CPacket;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Server-Resourcepacks nicht laden, dem Server aber eine Antwort schicken. */
@Mixin(ClientCommonNetworkHandler.class)
public class ResourcePackMixin {
	@Shadow
	@Final
	protected ClientConnection connection;

	@Inject(method = "onResourcePackSend", at = @At("HEAD"), cancellable = true)
	private void tayx$blockPack(ResourcePackSendS2CPacket packet, CallbackInfo ci) {
		if (!Config.on("serverpacks")) return;
		if (Modules.group("serverpacks.answer").index() == 0) {
			tayx$answer(packet, ResourcePackStatusC2SPacket.Status.ACCEPTED);
			tayx$answer(packet, ResourcePackStatusC2SPacket.Status.DOWNLOADED);
			tayx$answer(packet, ResourcePackStatusC2SPacket.Status.SUCCESSFULLY_LOADED);
		} else {
			tayx$answer(packet, ResourcePackStatusC2SPacket.Status.DECLINED);
		}
		ci.cancel();
	}

	private void tayx$answer(ResourcePackSendS2CPacket packet, ResourcePackStatusC2SPacket.Status status) {
		connection.send(new ResourcePackStatusC2SPacket(packet.id(), status));
	}
}
