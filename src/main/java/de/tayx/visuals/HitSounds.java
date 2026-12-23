package de.tayx.visuals;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;

public class HitSounds {
	public static final String[] NAMES = {"Orb", "Pling", "Bell", "Arrow", "Amethyst", "Anvil"};
	private static final String[] IDS = {
		"entity.experience_orb.pickup", "block.note_block.pling", "block.note_block.bell",
		"entity.arrow.hit_player", "block.amethyst_block.chime", "block.anvil.land"
	};
	public static final float[] PITCHES = {0.7f, 1.0f, 1.4f, 1.8f};

	public static void play(boolean test) {
		Config c = Config.get();
		if (!c.hitSound && !test) return;
		SoundEvent event = SoundEvent.of(Identifier.ofVanilla(IDS[Math.floorMod(c.sound, IDS.length)]));
		float pitch = PITCHES[Math.floorMod(c.pitch, PITCHES.length)];
		MinecraftClient.getInstance().getSoundManager().play(PositionedSoundInstance.ui(event, pitch, c.volume / 100f));
	}
}
