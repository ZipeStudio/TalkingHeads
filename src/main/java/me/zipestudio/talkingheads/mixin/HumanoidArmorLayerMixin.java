package me.zipestudio.talkingheads.mixin;

import me.zipestudio.talkingheads.client.render.HelmetAnimation;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.world.entity.EquipmentSlot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

//? if >=1.21.9 {
import me.zipestudio.talkingheads.utils.talkingheads.interfaces.EdgeGuardedPart;
import me.zipestudio.talkingheads.utils.talkingheads.interfaces.ResizablePlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import org.spongepowered.asm.mixin.Shadow;
//?} else {
/*import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import me.zipestudio.talkingheads.client.TalkingHeadsManager;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
*///?}

@Mixin(value = HumanoidArmorLayer.class, priority = 500)
public abstract class HumanoidArmorLayerMixin {

	//? if >=1.21.9 {
	@Shadow
	protected abstract HumanoidModel<?> getArmorModel(HumanoidRenderState state, EquipmentSlot slot);

	@Inject(
			method = "submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/client/renderer/entity/state/HumanoidRenderState;FF)V",
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/client/renderer/entity/layers/HumanoidArmorLayer;renderArmorPiece(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/entity/EquipmentSlot;ILnet/minecraft/client/renderer/entity/state/HumanoidRenderState;)V",
					ordinal = 3
			)
	)
	private void animateHelmet(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords, HumanoidRenderState state, float yRot, float xRot, CallbackInfo ci) {
		if (state instanceof ResizablePlayer player) {
			((EdgeGuardedPart) this.getArmorModel(state, EquipmentSlot.HEAD).head).talkingHeads$markHelmet();
			HelmetAnimation.begin(poseStack, ((RenderLayer<?, ?>) (Object) this).getParentModel(), player.talkingHeads$getTransform().forHelmet());
		}
	}

	@Inject(
			method = "submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/client/renderer/entity/state/HumanoidRenderState;FF)V",
			at = @At("RETURN")
	)
	private void stopAnimatingHelmet(CallbackInfo ci) {
		HelmetAnimation.end();
	}
	//?} else {

	/*//? if neoforge {
	/^@ModifyArg(
			method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/world/entity/LivingEntity;FFFFFF)V",
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/client/renderer/entity/layers/HumanoidArmorLayer;renderArmorPiece(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/EquipmentSlot;ILnet/minecraft/client/model/HumanoidModel;FFFFFF)V",
					ordinal = 3
			),
			index = 1
	)
	private MultiBufferSource animateHelmet(
			PoseStack poseStack,
			MultiBufferSource bufferSource,
			LivingEntity livingEntity,
			EquipmentSlot slot,
			int packedLight,
			HumanoidModel<?> model,
			float limbSwing,
			float limbSwingAmount,
			float partialTick,
			float ageInTicks,
			float netHeadYaw,
			float headPitch
	) {
		if (livingEntity instanceof Player player) {
			TalkingHeadsManager.applyTransform(model, TalkingHeadsManager.transformOf(player.getUUID()).forHelmet());
		}

		return bufferSource;
	}

	@WrapWithCondition(
			method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/world/entity/LivingEntity;FFFFFF)V",
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/client/renderer/entity/layers/HumanoidArmorLayer;renderArmorPiece(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/EquipmentSlot;ILnet/minecraft/client/model/HumanoidModel;FFFFFF)V",
					ordinal = 3
			)
	)
	private boolean showHelmet(
			HumanoidArmorLayer<?, ?, ?> instance,
			PoseStack poseStack,
			MultiBufferSource bufferSource,
			LivingEntity livingEntity,
			EquipmentSlot slot,
			int packedLight,
			HumanoidModel<?> model,
			float limbSwing,
			float limbSwingAmount,
			float partialTick,
			float ageInTicks,
			float netHeadYaw,
			float headPitch
	) {
		return !(livingEntity instanceof Player player && TalkingHeadsManager.shouldHideHelmet(player.getUUID()));
	}
	^///?} else {
	@ModifyArg(
			method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/world/entity/LivingEntity;FFFFFF)V",
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/client/renderer/entity/layers/HumanoidArmorLayer;renderArmorPiece(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/EquipmentSlot;ILnet/minecraft/client/model/HumanoidModel;)V",
					ordinal = 3
			),
			index = 1
	)
	private MultiBufferSource animateHelmet(
			PoseStack poseStack,
			MultiBufferSource bufferSource,
			LivingEntity livingEntity,
			EquipmentSlot slot,
			int packedLight,
			HumanoidModel<?> model
	) {
		if (livingEntity instanceof Player player) {
			TalkingHeadsManager.applyTransform(model, TalkingHeadsManager.transformOf(player.getUUID()).forHelmet());
		}

		return bufferSource;
	}

	@WrapWithCondition(
			method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/world/entity/LivingEntity;FFFFFF)V",
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/client/renderer/entity/layers/HumanoidArmorLayer;renderArmorPiece(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/EquipmentSlot;ILnet/minecraft/client/model/HumanoidModel;)V",
					ordinal = 3
			)
	)
	private boolean showHelmet(
			HumanoidArmorLayer<?, ?, ?> instance,
			PoseStack poseStack,
			MultiBufferSource bufferSource,
			LivingEntity livingEntity,
			EquipmentSlot slot,
			int packedLight,
			HumanoidModel<?> model
	) {
		return !(livingEntity instanceof Player player && TalkingHeadsManager.shouldHideHelmet(player.getUUID()));
	}
	//?}

	@Inject(
			method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/world/entity/LivingEntity;FFFFFF)V",
			at = @At("RETURN")
	)
	private void stopAnimatingHelmet(CallbackInfo ci) {
		HelmetAnimation.end();
	}

	@ModifyVariable(
			method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/world/entity/LivingEntity;FFFFFF)V",
			at = @At("HEAD"),
			argsOnly = true
	)
	private MultiBufferSource startAnimatingHelmet(MultiBufferSource buffer, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, LivingEntity livingEntity) {
		if (!(livingEntity instanceof Player player)) {
			return buffer;
		}

		return HelmetAnimation.beginArmor(player, poseStack, ((RenderLayer<?, ?>) (Object) this).getParentModel(),
				TalkingHeadsManager.transformOf(player.getUUID()).forHelmet(), TalkingHeadsManager.shouldHideHelmet(player.getUUID()), buffer);
	}
	*///?}

}