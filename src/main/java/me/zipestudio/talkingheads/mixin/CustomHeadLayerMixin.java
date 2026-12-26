package me.zipestudio.talkingheads.mixin;

import me.zipestudio.talkingheads.client.render.HelmetAnimation;
import net.minecraft.client.renderer.entity.layers.CustomHeadLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import com.mojang.blaze3d.vertex.PoseStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

//? if >=1.21.9 {
import me.zipestudio.talkingheads.utils.talkingheads.interfaces.ResizablePlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
//?} else {
/*import me.zipestudio.talkingheads.client.TalkingHeadsManager;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
*///?}

@Mixin(CustomHeadLayer.class)
public class CustomHeadLayerMixin {

	//? if >=1.21.9 {
	@Inject(
			method = "submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;FF)V",
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/client/model/HeadedModel;translateToHead(Lcom/mojang/blaze3d/vertex/PoseStack;)V"
			)
	)
	private void splitHeadItem(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords, LivingEntityRenderState state, float yRot, float xRot, CallbackInfo ci) {
		if (state instanceof ResizablePlayer player && player.talkingHeads$getTransform().isSplit()) {
			HelmetAnimation.begin(poseStack, ((RenderLayer<?, ?>) (Object) this).getParentModel(), player.talkingHeads$getTransform());
		}
	}

	@Inject(
			method = "submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;FF)V",
			at = @At("RETURN")
	)
	private void stopSplittingHeadItem(CallbackInfo ci) {
		HelmetAnimation.end();
	}
	//?} else {
	/*@ModifyVariable(
			method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/world/entity/LivingEntity;FFFFFF)V",
			at = @At("HEAD"),
			argsOnly = true
	)
	private MultiBufferSource splitHeadItem(MultiBufferSource bufferSource, PoseStack poseStack, MultiBufferSource originalSource, int packedLight, LivingEntity livingEntity) {
		if (livingEntity instanceof Player player && TalkingHeadsManager.transformOf(player.getUUID()).isSplit()) {
			HelmetAnimation.begin(poseStack, ((RenderLayer<?, ?>) (Object) this).getParentModel(), TalkingHeadsManager.transformOf(player.getUUID()));
		}

		return HelmetAnimation.wrap(bufferSource);
	}

	@Inject(
			method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/world/entity/LivingEntity;FFFFFF)V",
			at = @At("RETURN")
	)
	private void stopSplittingHeadItem(CallbackInfo ci) {
		HelmetAnimation.end();
	}
	*///?}

}