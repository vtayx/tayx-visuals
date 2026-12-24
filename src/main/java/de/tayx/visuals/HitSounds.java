package de.tayx.visuals;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;

public class HitSounds {
	private static final String[] HIT = {
		"entity.experience_orb.pickup", "block.note_block.pling", "block.note_block.bell",
		"entity.arrow.hit_player", "block.amethyst_block.chime", "block.anvil.land"
	};
	private static final String[] KILL = {
		"entity.player.levelup", "entity.ender_dragon.growl", "entity.lightning_bolt.thunder",
		"item.totem.use", "block.bell.use"
	};
	private static final float[] PITCHES = {0.7f, 1.0f, 1.4f, 1.8f};

	public static void hit() {
		if (Config.on("hitsound")) random("hitsound.style", HIT);
	}

	public static void kill() {
		if (Config.on("killsound")) random("killsound.style", KILL);
	}

	/** spielt einen zufaelligen der ausgewaehlten Sounds */
	private static void random(String key, String[] ids) {
		Modules.Group group = Modules.group(key);
		int[] picked = new int[ids.length];
		int count = 0;
		for (int i = 0; i < ids.length; i++) if (group.selected(i)) picked[count++] = i;
		if (count > 0) play(ids[picked[(int) (Math.random() * count)]]);
	}

	/** Anhoeren beim Anklicken im Menue */
	public static void preview(String key, int index) {
		if (key.equals("hitsound.style")) play(HIT[index]);
		if (key.equals("killsound.style")) play(KILL[index]);
		if (key.equals("hitsound.volume") || key.equals("hitsound.pitch")) play(HIT[0]);
	}

	private static void play(String id) {
		float volume = (Modules.group("hitsound.volume").index() + 1) * 0.25f;
		float pitch = PITCHES[Modules.group("hitsound.pitch").index()];
		SoundEvent event = SoundEvent.of(Identifier.ofVanilla(id));
		MinecraftClient.getInstance().getSoundManager().play(PositionedSoundInstance.ui(event, pitch, volume));
	}
}
