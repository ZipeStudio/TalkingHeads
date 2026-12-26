package me.zipestudio.talkingheads.mixin.compat;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import me.zipestudio.talkingheads.client.render.HelmetAnimation;
import net.minecraft.client.model.EntityModel;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;

//? if >=1.21.9 {
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
//?} else {
/*import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.entity.LivingEntity;
*///?}

//? if >=26.1 {
import net.minecraft.client.model.Model;
import org.joml.Vector3fc;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;
//?}

@Pseudo
//? if >=26.1 {
@Mixin(targets = "eu.pb4.trinkets.impl.client.render.TrinketRenderLayer", remap = false)
//?} else {
/*@Mixin(targets = "dev.emi.trinkets.TrinketFeatureRenderer", remap = false)
*///?}
public class TrinketsCompatMixin {

	//? if >=1.21.9 {
	@WrapOperation(
			//? if >=26.1 {
			method = "submit",
			at = @At(value = "INVOKE", target = "Leu/pb4/trinkets/api/client/TrinketRenderer;submit"),
			//?} else {
			/*method = {"lambda$render$0", "lambda$render$1"},
			at = @At(value = "INVOKE", target = "Ldev/emi/trinkets/api/client/TrinketRenderer;render"),
			*///?}
			require = 0
	)
	private void talkingHeads$followHead(
			@Coerce Object renderer,
			ItemStack stack,
			@Coerce Object slot,
			EntityModel<?> model,
			PoseStack poseStack,
			SubmitNodeCollector submitNodeCollector,
			int lightCoords,
			LivingEntityRenderState state,
			float limbAngle,
			float limbDistance,
			Operation<Void> original
	) {
		//? if >=26.1 {
		HelmetAnimation.beginAccessory(HelmetAnimation.readSlot(slot, "getSerializedName"), poseStack, model);
		//?} else {
		/*HelmetAnimation.beginAccessory(HelmetAnimation.readSlot(slot, "inventory", "getSlotType", "getGroup"), poseStack, model);
		*///?}
		try {
			original.call(renderer, stack, slot, model, poseStack, submitNodeCollector, lightCoords, state, limbAngle, limbDistance);
		} finally {
			HelmetAnimation.end();
		}
	}
	//?} else {
	/*@WrapOperation(
			method = {"lambda$render$0", "lambda$render$1"},
			at = @At(value = "INVOKE", target = "Ldev/emi/trinkets/api/client/TrinketRenderer;render"),
			require = 0
	)
	private void talkingHeads$followHead(
			@Coerce Object renderer,
			ItemStack stack,
			@Coerce Object slot,
			EntityModel<?> model,
			PoseStack poseStack,
			MultiBufferSource buffer,
			int packedLight,
			LivingEntity livingEntity,
			float limbSwing,
			float limbSwingAmount,
			float partialTick,
			float ageInTicks,
			float netHeadYaw,
			float headPitch,
			Operation<Void> original
	) {
		HelmetAnimation.beginAccessory(HelmetAnimation.readSlot(slot, "inventory", "getSlotType", "getGroup"), poseStack, model);
		try {
			original.call(renderer, stack, slot, model, poseStack, HelmetAnimation.wrap(buffer), packedLight, livingEntity, limbSwing, limbSwingAmount, partialTick, ageInTicks, netHeadYaw, headPitch);
		} finally {
			HelmetAnimation.end();
		}
	}
	*///?}

	//? if >=26.1 {
	@WrapOperation(
			method = "submitAttached",
			at = @At(value = "INVOKE", target = "Leu/pb4/trinkets/impl/client/render/ModelAttachementImpl;translateToModelPart"),
			require = 0
	)
	private static boolean talkingHeads$attachToHead(Model<?> model, String source, String modelPart, List<String> parts, Vector3fc offset, PoseStack poseStack, Operation<Boolean> original) {
		if (parts.contains("head")) {
			HelmetAnimation.beginAccessory("head", poseStack, model);
		}

		return original.call(model, source, modelPart, parts, offset, poseStack);
	}

	@Inject(method = "submitAttached", at = @At("RETURN"), require = 0)
	private static void talkingHeads$stopFollowingHead(CallbackInfo ci) {
		HelmetAnimation.end();
	}
	//?}

}