package de.tayx.visuals.mixin;

import de.tayx.visuals.Chat;
import de.tayx.visuals.Combat;
import de.tayx.visuals.Config;
import de.tayx.visuals.Cosmetics;
import de.tayx.visuals.HitColor;
import de.tayx.visuals.PackSky;
import de.tayx.visuals.WorldFx;
import de.tayx.visuals.Optimizer;
import de.tayx.visuals.gui.TayxTitleScreen;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.TitleScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MinecraftClient.class)
public class ClientMixin {
	@Inject(method = "tick", at = @At("TAIL"))
	private void tayx$tick(CallbackInfo ci) {
		MinecraftClient client = (MinecraftClient) (Object) this;
		if (Config.get().titleScreen && client.currentScreen instanceof TitleScreen && client.getOverlay() == null) {
			client.setScreen(new TayxTitleScreen());
		}
		Cosmetics.tick(client);
		Combat.tick(client);
		WorldFx.tick(client);
		Optimizer.tick(client);
		Chat.tick(client);
		PackSky.tick(client);
		HitColor.tick(client);
	}
}
