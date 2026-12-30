package ru.butterflyfx;

import com.google.gson.Gson;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Настройки раскрутки. Правятся в config/butterflyfx.json
 * без пересборки мода — достаточно перезапустить игру.
 */
public class ButterflyConfig {
	public int turns = 2;            // число оборотов (360 градусов) за одну раскрутку
	public int durationMs = 450;     // длительность раскрутки в миллисекундах
	public boolean reverse = false;  // крутить в обратную сторону по умолчанию
	public float tilt = 25.0F;       // наклон ножа во время раскрутки (градусы)
	public boolean playSound = true; // играть ли звук
	public float soundPitch = 1.0F;  // высота звука

	private static final Gson GSON = new Gson();
	private static ButterflyConfig instance = new ButterflyConfig();

	public static ButterflyConfig get() {
		return instance;
	}

	public static void load() {
		try {
			Path dir = FabricLoader.getInstance().getConfigDir();
			Path file = dir.resolve("butterflyfx.json");
			if (Files.exists(file)) {
				instance = GSON.fromJson(Files.readString(file), ButterflyConfig.class);
				if (instance == null) instance = new ButterflyConfig();
			} else {
				Files.createDirectories(dir);
				Files.writeString(file, GSON.toJson(new ButterflyConfig()));
			}
			// защита от абсурдных значений
			instance.turns = Math.max(1, Math.min(10, instance.turns));
			instance.durationMs = Math.max(150, Math.min(2000, instance.durationMs));
			instance.tilt = Math.max(0.0F, Math.min(60.0F, instance.tilt));
			instance.soundPitch = Math.max(0.5F, Math.min(2.0F, instance.soundPitch));
		} catch (Exception e) {
			LOGGER.warn("Не удалось загрузить конфиг ButterflyFX, взяты значения по умолчанию", e);
			instance = new ButterflyConfig();
		}
	}

	private static final org.slf4j.Logger LOGGER =
			org.slf4j.LoggerFactory.getLogger("ButterflyFX");
}
