package ru.butterflyfx;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.client.util.InputUtil;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ButterflyFxClient implements ClientModInitializer {
	public static final String MOD_ID = "butterflyfx";
	public static final Logger LOGGER = LoggerFactory.getLogger("ButterflyFX");
	public static final Identifier FLIP_SOUND = Identifier.of(MOD_ID, "butterfly_flip");

	private static KeyBinding flipKey;

	@Override
	public void onInitializeClient() {
		ButterflyConfig.load();
		flipKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
				"key.butterflyfx.flip",
				InputUtil.Type.KEYSYM,
				GLFW.GLFW_KEY_R,
				"category.butterflyfx"
		));

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (flipKey.wasPressed()) {
				ButterflyFlipState.trigger();
			}
		});

		LOGGER.info("ButterflyFX загружен: клавиша раскрутки по умолчанию R");
	}

	public static void playFlipSound() {
		if (!ButterflyConfig.get().playSound) return;
		MinecraftClient mc = MinecraftClient.getInstance();
		if (mc == null) return;
		mc.getSoundManager().play(PositionedSoundInstance.master(
				SoundEvent.of(FLIP_SOUND), ButterflyConfig.get().soundPitch));
	}
}
