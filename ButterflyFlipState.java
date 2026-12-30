package ru.butterflyfx;

/** Состояние анимации раскрутки: тайминг и направление. */
public class ButterflyFlipState {
	public static boolean animating = false;
	private static long startNanos = 0L;
	private static int mode = 1; // 1 — вперёд, -1 — назад

	public static void trigger() {
		if (animating) {
			// повторное нажатие во время анимации — крутим в обратную сторону с текущего места
			float p = peek();
			mode = -mode;
			startNanos = System.nanoTime() - (long) ((1.0F - p) * ButterflyConfig.get().durationMs * 1_000_000L);
			return;
		}
		animating = true;
		mode = ButterflyConfig.get().reverse ? -1 : 1;
		startNanos = System.nanoTime();
		ButterflyFxClient.playFlipSound();
	}

	/** Прогресс анимации с завершением (0..1). */
	public static float progress() {
		float t = peek();
		if (t >= 1.0F) animating = false;
		return t;
	}

	/** Прогресс без завершения анимации — для рендера (0..1). */
	public static float peek() {
		if (!animating) return 0.0F;
		float t = (System.nanoTime() - startNanos) / (ButterflyConfig.get().durationMs * 1_000_000.0F);
		if (t < 0.0F) t = 0.0F;
		if (t > 1.0F) t = 1.0F;
		return t;
	}

	public static int mode() {
		return mode;
	}

	/** Сглаживание ease-in-out, чтобы раскрутка не дёргалась. */
	public static float ease(float t) {
		return t * t * (3.0F - 2.0F * t);
	}
}
