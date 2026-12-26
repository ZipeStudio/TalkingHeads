package me.zipestudio.talkingheads.mixin.compat;

//? if <1.21.9 {
/*import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import me.zipestudio.talkingheads.client.render.HelmetAnimation;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;

@Pseudo
@Mixin(targets = "io.wispforest.accessories.client.AccessoriesRenderLayer", remap = false)
public class AccessoriesCompatMixin {

	@Unique
	private String talkingHeads$slot = "";

	@ModifyExpressionValue(
			method = "render",
			at = @At(value = "INVOKE", target = "Lio/wispforest/accessories/api/AccessoriesContainer;getSlotName"),
			require = 0
	)
	private String talkingHeads$rememberSlot(String slot) {
		talkingHeads$slot = slot;
		return slot;
	}

	@WrapOperation(
			method = "render",
			at = @At(value = "INVOKE", target = "Lio/wispforest/accessories/api/client/AccessoryRenderer;render"),
			require = 0
	)
	private void talkingHeads$followHead(
			@Coerce Object renderer,
			ItemStack stack,
			@Coerce Object reference,
			PoseStack poseStack,
			EntityModel<?> model,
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
		HelmetAnimation.beginAccessory(talkingHeads$slot, poseStack, model);
		try {
			original.call(renderer, stack, reference, poseStack, model, HelmetAnimation.wrap(buffer), packedLight, limbSwing, limbSwingAmount, partialTick, ageInTicks, netHeadYaw, headPitch);
		} finally {
			HelmetAnimation.end();
		}
	}

}
*///?}