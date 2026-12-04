package com.punchylegacy.mixin;

import com.punchylegacy.PunchyAnimator;
import com.punchylegacy.PunchyConfig;
import com.punchylegacy.PunchyHand;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.render.model.json.ModelTransformation;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HeldItemRenderer.class)
public abstract class HeldItemRendererMixin {

	/**
	 * Wrap each hand render in its own matrix push/pop so our pose
	 * never leaks into the other hand's render.
	 */
	@Inject(method = "renderFirstPersonItem", at = @At("HEAD"))
	private void punchy$begin(AbstractClientPlayerEntity player, float tickDelta, float pitch, Hand hand,
							  float swingProgress, ItemStack item, float equipProgress, MatrixStack matrices,
							  VertexConsumerProvider vertexConsumers, int light, CallbackInfo ci) {
		matrices.push();
		PunchyConfig cfg = PunchyConfig.get();
		if (cfg.enabled && player == MinecraftClient.getInstance().player) {
			PunchyAnimator.apply(player, hand, tickDelta, equipProgress, matrices);
		}
	}

	@Inject(method = "renderFirstPersonItem", at = @At("RETURN"))
	private void punchy$end(AbstractClientPlayerEntity player, float tickDelta, float pitch, Hand hand,
							float swingProgress, ItemStack item, float equipProgress, MatrixStack matrices,
							VertexConsumerProvider vertexConsumers, int light, CallbackInfo ci) {
		matrices.pop();
	}

	/**
	 * HeldItemRenderer#renderItem is called with the matrices already in held-item space.
	 * Draw the player's arm there, before the item, so it appears gripping the item.
	 * Only first-person modes are handled (third person also uses renderItem).
	 */
	@Inject(method = "renderItem", at = @At("HEAD"))
	private void punchy$drawArm(LivingEntity entity, ItemStack stack, ModelTransformation.Mode renderMode,
								boolean leftHanded, MatrixStack matrices, VertexConsumerProvider vertexConsumers,
								int light, CallbackInfo ci) {
		PunchyConfig cfg = PunchyConfig.get();
		if (!cfg.enabled || !cfg.showHandWithItem) {
			return;
		}
		if (!renderMode.isFirstPerson() || stack.isEmpty()) {
			return;
		}
		if (!(entity instanceof AbstractClientPlayerEntity) || entity.isInvisible()) {
			return;
		}
		if (entity != MinecraftClient.getInstance().player) {
			return;
		}
		PunchyHand.renderArm((AbstractClientPlayerEntity) entity, leftHanded, matrices, vertexConsumers, light);
	}

	/**
	 * Float arguments of renderFirstPersonItem in order:
	 * 0 = tickDelta, 1 = pitch, 2 = swingProgress, 3 = equipProgress.
	 * Dampen vanilla's own swing because the punch animation replaces most of it.
	 */
	@ModifyVariable(method = "renderFirstPersonItem", at = @At("HEAD"), ordinal = 2, argsOnly = true)
	private float punchy$dampenVanillaSwing(float swingProgress) {
		PunchyConfig cfg = PunchyConfig.get();
		return cfg.enabled ? swingProgress * cfg.vanillaSwingScale : swingProgress;
	}
}
