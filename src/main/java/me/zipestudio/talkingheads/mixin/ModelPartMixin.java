package me.zipestudio.talkingheads.mixin;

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

@Mixin(ModelPart.class)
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

	@Override
	public void talkingHeads$setTransform(HeadTransform transform) {
		this.transform = transform;
		guardEdges = !transform.isDefault();
	}

	@Override
	public void talkingHeads$guardEdges(boolean guard) {
		guardEdges = guard;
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

	//? if >=1.21 {
	@Inject(method = "compile",
			at = @At(value = "HEAD"),
			cancellable = true
	)
	private void renderAnimatedHead(PoseStack.Pose pose, VertexConsumer consumer, int light, int overlay, int color, CallbackInfo ci) {
		if (!guardEdges) {
			return;
		}

		renderAnimated(pose, consumer, light, overlay, color);
		ci.cancel();
	}
	//?} else {
	/*@Inject(method = "compile",
			at = @At(value = "HEAD"),
			cancellable = true
	)
	private void renderAnimatedHead(PoseStack.Pose pose, VertexConsumer consumer, int light, int overlay, float red, float green, float blue, float alpha, CallbackInfo ci) {
		if (!guardEdges) {
			return;
		}

		int color = Math.round(alpha * 255) << 24 | Math.round(red * 255) << 16 | Math.round(green * 255) << 8 | Math.round(blue * 255);
		renderAnimated(pose, consumer, light, overlay, color);
		ci.cancel();
	}
	*///?}

}