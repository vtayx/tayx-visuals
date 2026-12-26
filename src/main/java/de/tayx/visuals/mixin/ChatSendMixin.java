package de.tayx.visuals.mixin;

import de.tayx.visuals.Chat;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Nachrichten mit # bleiben in der Mod. */
@Mixin(ClientPlayNetworkHandler.class)
public class ChatSendMixin {
	@Inject(method = "sendChatMessage", at = @At("HEAD"), cancellable = true)
	private void tayx$clientChat(String content, CallbackInfo ci) {
		if (Chat.intercept(content)) ci.cancel();
	}
}
