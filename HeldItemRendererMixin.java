package ru.butterflyfx.mixin;

import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.util.math.RotationAxis;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemDisplayContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.butterflyfx.ButterflyConfig;
import ru.butterflyfx.ButterflyFlipState;

/**
 * Раскрутка: перехватываем рендер предмета в руках и на время анимации
 * вращаем модель вокруг оси. Только клиент — сервер ничего не видит.
 */
@Mixin(HeldItemRenderer.class)
public class HeldItemRendererMixin {

	private static final String RENDER_ITEM = "renderItem(Lnet/minecraft/entity/LivingEntity;Lnet/minecraft/item/ItemStack;Lnet/minecraft/item/ItemDisplayContext;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V";

	private boolean butterflyfx$pushed = false;

	@Inject(method = RENDER_ITEM, at = @At("HEAD"))
	private void butterflyfx$beforeRender(LivingEntity entity, ItemStack stack, ItemDisplayContext mode,
			MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light, CallbackInfo ci) {
		butterflyfx$pushed = false;
		if (!ButterflyFlipState.animating) return;
		if (mode != ItemDisplayContext.FIRST_PERSON_RIGHT_HAND
				&& mode != ItemDisplayContext.FIRST_PERSON_LEFT_HAND) return;
		if (!stack.isOf(Items.IRON_SWORD)) return;

		float t = ButterflyFlipState.peek();
		if (t <= 0.0F) return;
		float ease = ButterflyFlipState.ease(t);
		float angle = ButterflyFlipState.mode() * 360.0F * ButterflyConfig.get().turns * ease;

		matrices.push();
		// вращение вокруг точки чуть ниже руки — так флип выглядит естественно
		matrices.translate(0.0, -0.20, -0.30);
		matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(angle));
		matrices.translate(0.0, 0.20, 0.30);
		matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(
				ButterflyConfig.get().tilt * ease * ButterflyFlipState.mode()));
		butterflyfx$pushed = true;
	}

	@Inject(method = RENDER_ITEM, at = @At("RETURN"))
	private void butterflyfx$afterRender(LivingEntity entity, ItemStack stack, ItemDisplayContext mode,
			MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light, CallbackInfo ci) {
		if (butterflyfx$pushed) {
			matrices.pop();
			butterflyfx$pushed = false;
		}
	}
}
