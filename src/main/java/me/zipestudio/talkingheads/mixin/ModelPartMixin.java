package me.zipestudio.talkingheads.mixin;

import me.zipestudio.talkingheads.client.render.HeadDeformation;
import me.zipestudio.talkingheads.client.render.HeadVertexConsumer;
import me.zipestudio.talkingheads.client.render.SplitHeadRenderer;
import me.zipestudio.talkingheads.client.render.TextureEdges;
import me.zipestudio.talkingheads.utils.talkingheads.HeadTransform;
import me.zipestudio.talkingheads.utils.talkingheads.interfaces.EdgeGuardedPart;
import me.zipestudio.talkingheads.utils.talkingheads.interfaces.ResizablePlayer;
import net.minecraft.client.model.geom.ModelPart;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;
import java.util.function.Consumer;

@Mixin(value = ModelPart.class, priority = 100)
public abstract class ModelPartMixin implements ResizablePlayer, EdgeGuardedPart {

	@Unique
	private static final double MAX_PITCH = Math.toRadians(100);

	@Shadow
	public float xRot;

	@Shadow
	@Final
	private List<ModelPart.Cube> cubes;

	@Unique
	private HeadTransform transform = HeadTransform.DEFAULT;

	@Unique
	private boolean guardEdges;

	@Unique
	private boolean helmet;

	@Unique
	private boolean rendering;

	@Override
	public void talkingHeads$setTransform(HeadTransform transform) {
		this.transform = helmet ? transform.forHelmet() : transform;
		guardEdges = !transform.isDefault();
	}

	@Override
	public void talkingHeads$guardEdges(boolean guard) {
		guardEdges = guard;
	}

	@Override
	public void talkingHeads$markHelmet() {
		helmet = true;
	}

	@Override
	public HeadTransform talkingHeads$getTransform() {
		return transform;
	}

	@Inject(method = "translateAndRotate",
			at = @At(value = "HEAD")
	)
	private void scaleHeadNew(PoseStack matrices, CallbackInfo ci) {

		if (transform.isDefault()) {
			return;
		}

		matrices.translate(0, -transform.lift(), 0);
		matrices.scale(
				(float) transform.scaleX(),
				(float) transform.scaleY(),
				(float) transform.scaleZ()
		);

	}

	@Inject(method = "translateAndRotate",
			at = @At(value = "TAIL")
	)
	private void nodHead(PoseStack matrices, CallbackInfo ci) {
		double pitch = Math.min(transform.pitch(), Math.max(MAX_PITCH - xRot, 0));
		if (pitch == 0) {
			return;
		}

		//? if >=26.3 {
		matrices.rotateDegrees(Axis.XP, (float) Math.toDegrees(pitch));
		//?} else {
		/*matrices.mulPose(Axis.XP.rotation((float) pitch));
		*///?}
	}

	@Unique
	private void renderAnimated(PoseStack.Pose pose, VertexConsumer consumer, int light, int overlay, int color) {
		if (transform.isSplit()) {
			SplitHeadRenderer.render(cubes, pose, consumer, light, overlay, color, transform);
		} else {
			TextureEdges.render(cubes, pose, consumer, light, overlay, color);
		}
	}

	@Override
	public boolean talkingHeads$compile(PoseStack.Pose pose, VertexConsumer consumer, int light, int overlay, int color) {
		if (guardEdges) {
			renderAnimated(pose, HeadVertexConsumer.unwrap(consumer), light, overlay, color);
			return true;
		}

		HeadDeformation parent = HeadDeformation.parent();
		if (parent == null) {
			return false;
		}

		parent.render(cubes, pose, HeadVertexConsumer.unwrap(consumer), light, overlay, color);
		return true;
	}

	@Override
	public boolean talkingHeads$render(PoseStack poseStack, VertexConsumer buffer, Consumer<VertexConsumer> renderer) {
		if (rendering || transform.isDefault()) {
			return false;
		}

		HeadDeformation parent = HeadDeformation.parent();
		VertexConsumer out = buffer;
		if (transform.isSplit()) {
			HeadDeformation deformation = HeadDeformation.ofAnimated(poseStack, (ModelPart) (Object) this, transform);
			HeadDeformation.setParent(deformation);
			out = deformation.consumer(HeadVertexConsumer.unwrap(buffer));
		}

		boolean passThrough = HeadVertexConsumer.setPassThrough(true);
		rendering = true;
		try {
			renderer.accept(out);
		} finally {
			rendering = false;
			HeadVertexConsumer.setPassThrough(passThrough);
			HeadDeformation.setParent(parent);
		}

		return true;
	}

	//? if >=1.21 {
	@Shadow
	public abstract void render(PoseStack poseStack, VertexConsumer buffer, int lightCoords, int overlayCoords, int color);

	@Inject(method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;III)V",
			at = @At(value = "HEAD"),
			cancellable = true
	)
	private void renderAnimatedPart(PoseStack poseStack, VertexConsumer buffer, int lightCoords, int overlayCoords, int color, CallbackInfo ci) {
		if (talkingHeads$render(poseStack, buffer, out -> this.render(poseStack, out, lightCoords, overlayCoords, color))) {
			ci.cancel();
		}
	}

	@Inject(method = "compile",
			at = @At(value = "HEAD"),
			cancellable = true
	)
	private void renderAnimatedHead(PoseStack.Pose pose, VertexConsumer consumer, int light, int overlay, int color, CallbackInfo ci) {
		if (talkingHeads$compile(pose, consumer, light, overlay, color)) {
			ci.cancel();
		}
	}
	//?} else {
	/*@Shadow
	public abstract void render(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay, float red, float green, float blue, float alpha);

	@Inject(method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;IIFFFF)V",
			at = @At(value = "HEAD"),
			cancellable = true
	)
	private void renderAnimatedPart(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay, float red, float green, float blue, float alpha, CallbackInfo ci) {
		if (talkingHeads$render(poseStack, buffer, out -> this.render(poseStack, out, packedLight, packedOverlay, red, green, blue, alpha))) {
			ci.cancel();
		}
	}

	@Inject(method = "compile",
			at = @At(value = "HEAD"),
			cancellable = true
	)
	private void renderAnimatedHead(PoseStack.Pose pose, VertexConsumer consumer, int light, int overlay, float red, float green, float blue, float alpha, CallbackInfo ci) {
		if (talkingHeads$compile(pose, consumer, light, overlay, TextureEdges.pack(red, green, blue, alpha))) {
			ci.cancel();
		}
	}
	*///?}

}