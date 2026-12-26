package me.zipestudio.talkingheads.mixin;

//? if >=1.21.9 {
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import me.zipestudio.talkingheads.client.render.HelmetAnimation;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.SubmitNodeCollection;
import net.minecraft.client.renderer.SubmitNodeCollector.CustomGeometryRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

//? if >=26.1 {
import com.mojang.blaze3d.vertex.QuadInstance;
import net.minecraft.client.resources.model.geometry.BakedQuad;
//?} else {
/*import net.minecraft.client.renderer.block.model.BakedQuad;
*///?}

//? if >=26.3 {
import net.minecraft.client.renderer.texture.UvMapping;
import net.minecraft.client.resources.model.geometry.ItemQuads;
//?} else {
/*import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import java.util.List;
*///?}

@Mixin(SubmitNodeCollection.class)
public abstract class SubmitNodeCollectionMixin {

	@Shadow
	public abstract void submitCustomGeometry(PoseStack poseStack, RenderType renderType, CustomGeometryRenderer customGeometryRenderer);

	@ModifyVariable(method = "submitCustomGeometry", at = @At("HEAD"), argsOnly = true)
	private CustomGeometryRenderer followHead(CustomGeometryRenderer customGeometryRenderer, PoseStack poseStack, RenderType renderType) {
		return HelmetAnimation.wrap(customGeometryRenderer, renderType);
	}

	@Inject(method = "submitModel", at = @At("HEAD"), cancellable = true)
	private void splitHeadModel(
			CallbackInfo ci,
			@Local(argsOnly = true) Model<?> model,
			@Local(argsOnly = true) Object state,
			@Local(argsOnly = true) PoseStack poseStack,
			@Local(argsOnly = true) RenderType renderType,
			@Local(argsOnly = true, ordinal = 0) int lightCoords,
			@Local(argsOnly = true, ordinal = 1) int overlayCoords,
			@Local(argsOnly = true, ordinal = 2) int tintedColor,
			//? if >=26.3 {
			@Local(argsOnly = true) UvMapping sprite
			//?} else {
			/*@Local(argsOnly = true) TextureAtlasSprite sprite
			*///?}
	) {
		if (!HelmetAnimation.isActive() || model instanceof HumanoidModel) {
			return;
		}

		this.submitCustomGeometry(poseStack, renderType, (pose, buffer) -> {
			PoseStack modelPose = new PoseStack();
			modelPose.last().set(pose);
			((Model<Object>) model).setupAnim(state);
			model.renderToBuffer(modelPose, sprite == null ? buffer : sprite.wrap(buffer), lightCoords, overlayCoords, tintedColor);
		});
		ci.cancel();
	}

	@Inject(method = "submitItem", at = @At("HEAD"), cancellable = true)
	private void splitHeadItem(
			CallbackInfo ci,
			@Local(argsOnly = true) PoseStack poseStack,
			@Local(argsOnly = true, ordinal = 0) int lightCoords,
			@Local(argsOnly = true, ordinal = 1) int overlayCoords,
			@Local(argsOnly = true) int[] tintLayers,
			//? if >=26.3 {
			@Local(argsOnly = true) ItemQuads quads
			//?} else {
			/*@Local(argsOnly = true) List<BakedQuad> quads
			*///?}
			//? if <26.1 {
			/*, @Local(argsOnly = true) RenderType renderType
			*///?}
	) {
		if (!HelmetAnimation.isActive()) {
			return;
		}

		//? if >=26.3 {
		for (BakedQuad quad : quads.all()) {
		//?} else {
		/*for (BakedQuad quad : quads) {
		*///?}
			//? if >=26.1 {
			RenderType renderType = quad.materialInfo().itemRenderType();
			int tintIndex = quad.materialInfo().tintIndex();
			//?} else {
			/*int tintIndex = quad.tintIndex();
			*///?}
			int color = tintIndex >= 0 && tintIndex < tintLayers.length ? tintLayers[tintIndex] : -1;
			this.submitCustomGeometry(poseStack, renderType, (pose, buffer) -> putQuad(pose, buffer, quad, color, lightCoords, overlayCoords));
		}
		ci.cancel();
	}

	@Unique
	private static void putQuad(PoseStack.Pose pose, VertexConsumer buffer, BakedQuad quad, int color, int lightCoords, int overlayCoords) {
		//? if >=26.1 {
		QuadInstance instance = new QuadInstance();
		instance.setColor(color);
		instance.setLightCoords(lightCoords);
		instance.setOverlayCoords(overlayCoords);
		buffer.putBakedQuad(pose, quad, instance);
		//?} else {
		/*buffer.putBulkData(pose, quad, (color >> 16 & 0xFF) / 255.0F, (color >> 8 & 0xFF) / 255.0F, (color & 0xFF) / 255.0F, (color >>> 24) / 255.0F, lightCoords, overlayCoords);
		*///?}
	}

}
//?}