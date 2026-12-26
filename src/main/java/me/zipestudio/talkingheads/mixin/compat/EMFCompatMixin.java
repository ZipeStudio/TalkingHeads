package me.zipestudio.talkingheads.mixin.compat;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import me.zipestudio.talkingheads.client.render.HeadDeformation;
import me.zipestudio.talkingheads.client.render.HeadVertexConsumer;
import me.zipestudio.talkingheads.client.render.TextureEdges;
import me.zipestudio.talkingheads.utils.talkingheads.interfaces.EdgeGuardedPart;
import net.minecraft.client.model.geom.ModelPart;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "traben.entity_model_features.models.parts.EMFModelPart", remap = false, priority = 100)
public class EMFCompatMixin {

	@ModifyVariable(method = "renderWithTextureOverride", at = @At("HEAD"), argsOnly = true, require = 0)
	private VertexConsumer talkingHeads$unwrapBuffer(VertexConsumer buffer) {
		return HeadDeformation.parent() == null ? buffer : HeadVertexConsumer.unwrap(buffer);
	}

	//? if >=1.21 {
	@Inject(method = {"render", "method_22699"}, at = @At("HEAD"), cancellable = true, require = 0)
	private void talkingHeads$renderAnimated(PoseStack poseStack, VertexConsumer buffer, int lightCoords, int overlayCoords, int color, CallbackInfo ci) {
		ModelPart part = (ModelPart) (Object) this;
		if (((EdgeGuardedPart) this).talkingHeads$render(poseStack, buffer, out -> part.render(poseStack, out, lightCoords, overlayCoords, color))) {
			ci.cancel();
		}
	}

	@Inject(method = {"compile", "method_22702"}, at = @At("HEAD"), cancellable = true, require = 0)
	private void talkingHeads$compileAnimated(PoseStack.Pose pose, VertexConsumer buffer, int lightCoords, int overlayCoords, int color, CallbackInfo ci) {
		if (((EdgeGuardedPart) this).talkingHeads$compile(pose, buffer, lightCoords, overlayCoords, color)) {
			ci.cancel();
		}
	}
	//?} else {
	/*@Inject(method = {"render", "method_22699", "m_104306_"}, at = @At("HEAD"), cancellable = true, require = 0)
	private void talkingHeads$renderAnimated(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay, float red, float green, float blue, float alpha, CallbackInfo ci) {
		ModelPart part = (ModelPart) (Object) this;
		if (((EdgeGuardedPart) this).talkingHeads$render(poseStack, buffer, out -> part.render(poseStack, out, packedLight, packedOverlay, red, green, blue, alpha))) {
			ci.cancel();
		}
	}

	@Inject(method = {"compile", "method_22702", "m_104290_"}, at = @At("HEAD"), cancellable = true, require = 0)
	private void talkingHeads$compileAnimated(PoseStack.Pose pose, VertexConsumer buffer, int packedLight, int packedOverlay, float red, float green, float blue, float alpha, CallbackInfo ci) {
		if (((EdgeGuardedPart) this).talkingHeads$compile(pose, buffer, packedLight, packedOverlay, TextureEdges.pack(red, green, blue, alpha))) {
			ci.cancel();
		}
	}
	*///?}

}