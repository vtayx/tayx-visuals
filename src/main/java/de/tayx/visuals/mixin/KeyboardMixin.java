package de.tayx.visuals.mixin;

import de.tayx.visuals.Config;
import de.tayx.visuals.gui.ClickGuiScreen;
import de.tayx.visuals.gui.TayxTitleScreen;
import net.minecraft.client.Keyboard;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.input.KeyInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Keyboard.class)
public class KeyboardMixin {
	@Inject(method = "onKey", at = @At("HEAD"), cancellable = true)
	private void tayx$openMenu(long window, int action, KeyInput input, CallbackInfo ci) {
		MinecraftClient client = MinecraftClient.getInstance();
		if (action != 1 || input.key() != Config.get().menuKey) return;
		boolean inGame = client.currentScreen == null && client.world != null;
		if (inGame || client.currentScreen instanceof TayxTitleScreen) {
			client.setScreen(new ClickGuiScreen(client.currentScreen));
			ci.cancel();
		}
	}
}
