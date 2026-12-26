package me.zipestudio.talkingheads.utils.talkingheads.interfaces;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import java.util.function.Consumer;

public interface EdgeGuardedPart {

	void talkingHeads$guardEdges(boolean guard);

	void talkingHeads$markHelmet();

	boolean talkingHeads$render(PoseStack poseStack, VertexConsumer buffer, Consumer<VertexConsumer> renderer);

	boolean talkingHeads$compile(PoseStack.Pose pose, VertexConsumer consumer, int light, int overlay, int color);

}