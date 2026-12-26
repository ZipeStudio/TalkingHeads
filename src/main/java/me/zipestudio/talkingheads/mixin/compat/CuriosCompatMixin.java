package me.zipestudio.talkingheads.mixin.compat;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import me.zipestudio.talkingheads.client.render.HelmetAnimation;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;

//? if >=1.21.9 {
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
//?} else {
/*import net.minecraft.client.renderer.MultiBufferSource;
*///?}

@Pseudo
//? if >=1.21.9 {
@Mixin(targets = "top.theillusivec4.curios.client.CuriosLayer", remap = false)
//?} else {
/*@Mixin(targets = "top.theillusivec4.curios.client.render.CuriosLayer", remap = false)
*///?}
public class CuriosCompatMixin {

	//? if >=1.21.9 {
	@WrapOperation(
			method = "submit",
			at = @At(value = "INVOKE", target = "Ltop/theillusivec4/curios/api/client/ICurioRenderer;render"),
			require = 0
	)
	private void talkingHeads$followHead(
			@Coerce Object renderer,
			ItemStack stack,
			@Coerce Object slotContext,
			PoseStack poseStack,
			SubmitNodeCollector submitNodeCollector,
			int packedLight,
			LivingEntityRenderState renderState,
			RenderLayerParent<?, ?> renderLayerParent,
			EntityRendererProvider.Context context,
			float yRotation,
			float xRotation,
			Operation<Void> original
	) {
		HelmetAnimation.beginAccessory(HelmetAnimation.readSlot(slotContext, "identifier"), poseStack, renderLayerParent.getModel());
		try {
			original.call(renderer, stack, slotContext, poseStack, submitNodeCollector, packedLight, renderState, renderLayerParent, context, yRotation, xRotation);
		} finally {
			HelmetAnimation.end();
		}
	}
	//?} else {
	/*@WrapOperation(
			method = {"lambda$render$0", "lambda$render$1"},
			at = @At(value = "INVOKE", target = "Ltop/theillusivec4/curios/api/client/ICurioRenderer;render"),
			require = 0
	)
	private void talkingHeads$followHead(
			@Coerce Object renderer,
			ItemStack stack,
			@Coerce Object slotContext,
			PoseStack poseStack,
			RenderLayerParent<?, ?> renderLayerParent,
			MultiBufferSource buffer,
			int packedLight,
			float limbSwing,
			float limbSwingAmount,
			float partialTick,
			float ageInTicks,
			float netHeadYaw,
			float headPitch,
			Operation<Void> original
	) {
		HelmetAnimation.beginAccessory(HelmetAnimation.readSlot(slotContext, "identifier"), poseStack, renderLayerParent.getModel());
		try {
			original.call(renderer, stack, slotContext, poseStack, renderLayerParent, HelmetAnimation.wrap(buffer), packedLight, limbSwing, limbSwingAmount, partialTick, ageInTicks, netHeadYaw, headPitch);
		} finally {
			HelmetAnimation.end();
		}
	}
	*///?}

}