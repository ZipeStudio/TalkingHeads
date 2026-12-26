package me.zipestudio.talkingheads.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import me.zipestudio.talkingheads.client.TalkingHeadsManager;
import me.zipestudio.talkingheads.utils.talkingheads.HeadTransform;
import me.zipestudio.talkingheads.utils.talkingheads.interfaces.ResizablePlayer;
import net.minecraft.client.model.HumanoidModel;
import org.jetbrains.annotations.Nullable;

import java.util.Set;

//? if >=1.21.9 {
import net.minecraft.client.renderer.SubmitNodeCollector.CustomGeometryRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
//?} else {
/*import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
*///?}

public class HelmetAnimation {

	private static final Set<String> HEAD_SLOTS = Set.of("head", "hat", "face");

	@Nullable
	private static HeadDeformation active;
	@Nullable
	private static HumanoidModel<?> restingModel;
	private static HeadTransform restingTransform = HeadTransform.DEFAULT;
	//? if <1.21.9 {
	/*@Nullable
	private static HeadDeformation helmet;
	@Nullable
	private static LivingEntity wearer;
	private static boolean hideHelmet;
	private static boolean hidden;
	*///?}

	public static void begin(PoseStack poseStack, Object wearerModel, HeadTransform transform) {
		active = !transform.isDefault() && wearerModel instanceof HumanoidModel<?> model
				? HeadDeformation.of(poseStack, model.head, transform)
				: null;
	}

	public static String readSlot(Object slot, String... getters) {
		try {
			Object value = slot;
			for (String getter : getters) {
				value = value.getClass().getMethod(getter).invoke(value);
			}

			return String.valueOf(value);
		} catch (ReflectiveOperationException e) {
			return "";
		}
	}

	public static void beginAccessory(String slot, PoseStack poseStack, Object wearerModel) {
		if (!HEAD_SLOTS.contains(slot.split("/")[0]) || !(wearerModel instanceof HumanoidModel<?> model)) {
			return;
		}

		HeadTransform transform = ((ResizablePlayer) model.head).talkingHeads$getTransform();
		if (transform.isDefault()) {
			return;
		}

		begin(poseStack, model, transform);
		restingModel = model;
		restingTransform = transform;
		TalkingHeadsManager.applyTransform(model, HeadTransform.DEFAULT);
	}

	public static void end() {
		active = null;
		if (restingModel != null) {
			TalkingHeadsManager.applyTransform(restingModel, restingTransform);
			restingModel = null;
		}
		//? if <1.21.9 {
		/*helmet = null;
		wearer = null;
		hidden = false;
		*///?}
	}

	public static boolean isActive() {
		return active != null;
	}

	public static VertexConsumer wrap(VertexConsumer consumer) {
		if (active == null || consumer == null || consumer instanceof HeadVertexConsumer) {
			return consumer;
		}

		return new HeadVertexConsumer(consumer, active, true);
	}

	private static boolean isQuads(RenderType type) {
		//? if >=26.2 {
		return type.primitiveTopology().name().equals("QUADS");
		//?} else {
		/*return type.mode().name().equals("QUADS");
		*///?}
	}

	//? if >=1.21.9 {
	public static CustomGeometryRenderer wrap(CustomGeometryRenderer renderer, RenderType type) {
		HeadDeformation deformation = active;
		if (deformation == null || !isQuads(type)) {
			return renderer;
		}

		return (pose, consumer) -> renderer.render(pose, new HeadVertexConsumer(consumer, deformation, true));
	}
	//?} else {
	/*public static MultiBufferSource wrap(MultiBufferSource source) {
		if (active == null) {
			return source;
		}

		return wrapQuads(source);
	}

	private static MultiBufferSource wrapQuads(MultiBufferSource source) {
		return type -> {
			VertexConsumer consumer = source.getBuffer(type);
			if (!isQuads(type)) {
				return consumer;
			}

			return hidden ? new HeadVertexConsumer(consumer, null, false) : wrap(consumer);
		};
	}

	public static MultiBufferSource beginArmor(LivingEntity livingEntity, PoseStack poseStack, Object wearerModel, HeadTransform transform, boolean hide, MultiBufferSource source) {
		begin(poseStack, wearerModel, transform);
		helmet = active;
		active = null;
		wearer = livingEntity;
		hideHelmet = hide;
		return helmet == null && !hide ? source : wrapQuads(source);
	}

	public static void selectSlot(LivingEntity livingEntity, EquipmentSlot slot) {
		if (livingEntity != wearer) {
			return;
		}

		boolean isHelmet = slot == EquipmentSlot.HEAD;
		active = isHelmet ? helmet : null;
		hidden = isHelmet && hideHelmet;
	}
	*///?}

}