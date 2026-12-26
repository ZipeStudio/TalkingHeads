package me.zipestudio.talkingheads.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import me.zipestudio.talkingheads.utils.talkingheads.HeadTransform;
import me.zipestudio.talkingheads.utils.talkingheads.interfaces.ResizablePlayer;
import net.minecraft.client.model.geom.ModelPart;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.List;

public class HeadDeformation {

	@Nullable
	private static HeadDeformation parent;

	private final HeadTransform transform;
	private final Matrix4f toHead;
	private final Matrix3f toHeadNormal;
	private final Matrix4f pose;
	private final Matrix3f normal;
	private final Matrix4f topPose;
	private final Matrix3f topNormal;

	private HeadDeformation(PoseStack.Pose resting, PoseStack.Pose animated, HeadTransform transform) {
		this.transform = transform;
		toHead = new Matrix4f(resting.pose()).invert();
		toHeadNormal = new Matrix3f(resting.normal()).invert();
		pose = new Matrix4f(animated.pose());
		normal = new Matrix3f(animated.normal());
		topPose = SplitHeadRenderer.topPose(pose, transform);
		topNormal = SplitHeadRenderer.topNormal(normal, transform);
	}

	public static HeadDeformation of(PoseStack poseStack, ModelPart head, HeadTransform transform) {
		return new HeadDeformation(place(poseStack, head, HeadTransform.DEFAULT), place(poseStack, head, transform), transform);
	}

	public static HeadDeformation ofAnimated(PoseStack poseStack, ModelPart head, HeadTransform transform) {
		PoseStack.Pose animated = place(poseStack, head, transform);
		return new HeadDeformation(animated, animated, transform);
	}

	@Nullable
	public static HeadDeformation parent() {
		return parent;
	}

	public static void setParent(@Nullable HeadDeformation value) {
		parent = value;
	}

	public VertexConsumer consumer(VertexConsumer out) {
		return new HeadVertexConsumer(out, this, false);
	}

	private static PoseStack.Pose place(PoseStack poseStack, ModelPart head, HeadTransform transform) {
		PoseStack placed = new PoseStack();
		placed.last().pose().set(poseStack.last().pose());
		placed.last().normal().set(poseStack.last().normal());

		ResizablePlayer resizable = (ResizablePlayer) head;
		HeadTransform previous = resizable.talkingHeads$getTransform();
		resizable.talkingHeads$setTransform(transform);
		head.translateAndRotate(placed);
		resizable.talkingHeads$setTransform(previous);

		return placed.last();
	}

	public void render(List<ModelPart.Cube> cubes, PoseStack.Pose part, VertexConsumer out, int light, int overlay, int color) {
		PoseStack.Pose relative = new PoseStack().last();
		relative.pose().set(toHead).mul(part.pose());
		relative.normal().set(toHeadNormal).mul(part.normal());

		SplitHeadRenderer.Target top = new SplitHeadRenderer.Target(out, topPose, topNormal, light, overlay, color);
		SplitHeadRenderer.Target bottom = new SplitHeadRenderer.Target(out, pose, normal, light, overlay, color);
		SplitHeadRenderer.render(cubes, relative, top, bottom, transform, true);
	}

	void render(List<Vertex> quad, VertexConsumer out, int light, int overlay, int color) {
		List<Vertex> local = new ArrayList<>(quad.size());
		for (Vertex vertex : quad) {
			local.add(vertex.transform(toHead, toHeadNormal));
		}

		SplitHeadRenderer.Target bottom = new SplitHeadRenderer.Target(out, pose, normal, light, overlay, color);
		if (!transform.isSplit()) {
			bottom.draw(local);
			return;
		}

		SplitHeadRenderer.Target top = new SplitHeadRenderer.Target(out, topPose, topNormal, light, overlay, color);
		SplitHeadRenderer.renderQuad(local, top, bottom, transform);
	}

}