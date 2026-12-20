package me.zipestudio.talkingheads.client.screen.config;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;

//? if >=1.21.9 {
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
//?} else {
/*import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
*///?}

public class ConfigPainter {

	public static final int SCROLLBAR_WIDTH = 3;

	private static final int COLOR_BACKDROP = 0xC0101010;
	private static final int COLOR_BORDER = 0xFF555555;
	private static final int COLOR_HEADING = 0xFFB0B0B0;
	private static final int COLOR_TITLE = 0xFFFFFFFF;
	private static final int COLOR_SCROLLBAR = 0xFF808080;
	private static final int COLOR_SCROLLBAR_ACTIVE = 0xFFE0E0E0;
	private static final int MIN_THUMB = 10;
	private static final int COLOR_SCROLL_TRACK = 0x40000000;

	//? if <1.21.9 {
	/*private static final float PLAYER_SCALE = 0.9375F;
	private static final float MODEL_OFFSET = -1.501F;
	*///?}

	private final Font font;
	private final List<Box> panels = new ArrayList<>();
	private final List<Box> rules = new ArrayList<>();
	private final List<Heading> headings = new ArrayList<>();
	private Heading title;
	private int clipTop;
	private int clipBottom = Integer.MAX_VALUE;
	private GuiGraphicsExtractor graphics;

	public ConfigPainter(Font font) {
		this.font = font;
	}

	public void target(GuiGraphicsExtractor graphics) {
		this.graphics = graphics;
	}

	public void clear() {
		panels.clear();
		rules.clear();
		headings.clear();
		title = null;
	}

	public void panel(int left, int top, int right, int bottom) {
		panels.add(new Box(left, top, right, bottom));
	}

	public void rule(int x, int y, int width) {
		rules.add(new Box(x, y, x + width, y + 1));
	}

	public void heading(Component label, int centerX, int y) {
		headings.add(new Heading(label, centerX - font.width(label) / 2, y));
	}

	public void title(Component label, int centerX, int y) {
		title = new Heading(label, centerX - font.width(label) / 2, y);
	}

	public void clip(int top, int bottom) {
		clipTop = top;
		clipBottom = bottom;
	}

	public void drawBackdrops() {
		for (Box panel : panels) {
			graphics.fill(panel.left(), panel.top(), panel.right(), panel.bottom(), COLOR_BACKDROP);
		}
	}

	public void drawForeground() {
		for (Box panel : panels) {
			frame(panel.left(), panel.top(), panel.right(), panel.bottom(), COLOR_BORDER);
		}

		for (Box rule : rules) {
			graphics.fill(rule.left(), rule.top(), rule.right(), rule.bottom(), COLOR_BORDER);
		}

		for (Heading heading : headings) {
			if (heading.y() < clipTop || heading.y() + font.lineHeight > clipBottom) {
				continue;
			}

			text(heading.label(), heading.x(), heading.y(), COLOR_HEADING);
		}

		if (title != null) {
			text(title.label(), title.x(), title.y(), COLOR_TITLE);
		}
	}

	public static int thumbHeight(int view, int contentHeight) {
		return Math.max(MIN_THUMB, view * view / contentHeight);
	}

	public static int thumbTop(int top, int view, int scroll, int contentHeight) {
		return top + (view - thumbHeight(view, contentHeight)) * scroll / (contentHeight - view);
	}

	public void drawScrollbar(int x, int top, int bottom, int scroll, int contentHeight, boolean active) {
		int view = bottom - top;
		if (contentHeight <= view) {
			return;
		}

		int height = thumbHeight(view, contentHeight);
		int thumbTop = thumbTop(top, view, scroll, contentHeight);

		graphics.fill(x, top, x + SCROLLBAR_WIDTH, bottom, COLOR_SCROLL_TRACK);
		graphics.fill(x, thumbTop, x + SCROLLBAR_WIDTH, thumbTop + height, active ? COLOR_SCROLLBAR_ACTIVE : COLOR_SCROLLBAR);
	}

	public void frame(int left, int top, int right, int bottom, int color) {
		graphics.fill(left, top, right, top + 1, color);
		graphics.fill(left, bottom - 1, right, bottom, color);
		graphics.fill(left, top + 1, left + 1, bottom - 1, color);
		graphics.fill(right - 1, top + 1, right, bottom - 1, color);
	}

	public void fill(int left, int top, int right, int bottom, int color) {
		graphics.fill(left, top, right, bottom, color);
	}

	public void icon(Identifier texture, int x, int y, int size, int color) {
		//? if >=26.4 {
		graphics.blit(net.minecraft.client.gui.GuiPipeline.TEXTURED, texture, x, y, 0.0F, 0.0F, size, size, size, size, color);
		//?} elif >=1.21.6 {
		/*graphics.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, texture, x, y, 0.0F, 0.0F, size, size, size, size, color);
		*///?} else {
		/*com.mojang.blaze3d.systems.RenderSystem.enableBlend();
		graphics.setColor((color >> 16 & 255) / 255.0F, (color >> 8 & 255) / 255.0F, (color & 255) / 255.0F, 1.0F);
		graphics.blit(texture, x, y, 0.0F, 0.0F, size, size, size, size);
		graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
		*///?}
	}

	public void raise() {
		//? if >=1.21.6 {
		graphics.nextStratum();
		//?} else {
		/*graphics.pose().pushPose();
		graphics.pose().translate(0, 0, 400);
		*///?}
	}

	public void lower() {
		//? if <1.21.6 {
		/*graphics.pose().popPose();
		*///?}
	}

	public void text(Component label, int x, int y, int color) {
		//? if >=26.1 {
		graphics.text(font, label, x, y, color, true);
		//?} else {
		/*graphics.drawString(font, label, x, y, color, true);
		*///?}
	}

	//? if >=1.21.9 {
	public void player(AvatarRenderState state, float scale, Vector3f translate, Quaternionf pose, Quaternionf camera,
			int left, int top, int right, int bottom) {
		//? if >=26.1 {
		graphics.entity(state, scale, translate, pose, camera, left, top, right, bottom);
		//?} else {
		/*graphics.submitEntityRenderState(state, scale, translate, pose, camera, left, top, right, bottom);
		*///?}
	}
	//?} else {
	/*public void player(PlayerModel<?> model, PreviewSkin skin, boolean showCape, float yaw, float scale, Vector3f translate, Quaternionf pose,
			int left, int top, int right, int bottom) {

		PoseStack poseStack = graphics.pose();
		poseStack.pushPose();
		poseStack.translate((left + right) / 2.0F, (top + bottom) / 2.0F, scale + 50.0F);
		//? if >=1.21 {
		poseStack.scale(scale, scale, -scale);
		//?} else {
		/^poseStack.mulPoseMatrix(new org.joml.Matrix4f().scaling(scale, scale, -scale));
		^///?}
		poseStack.translate(translate.x(), translate.y(), translate.z());
		poseStack.mulPose(pose);

		poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - yaw));
		poseStack.scale(-1.0F, -1.0F, 1.0F);
		poseStack.scale(PLAYER_SCALE, PLAYER_SCALE, PLAYER_SCALE);
		poseStack.translate(0.0F, MODEL_OFFSET, 0.0F);

		graphics.enableScissor(left, top, right, bottom);
		Lighting.setupForEntityInInventory();

		VertexConsumer body = graphics.bufferSource().getBuffer(RenderType.entityTranslucent(skin.texture()));
		//? if >=1.21 {
		model.renderToBuffer(poseStack, body, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
		//?} else {
		/^model.renderToBuffer(poseStack, body, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
		^///?}

		if (showCape && skin.cape() != null) {
			poseStack.translate(0.0F, 0.0F, 0.125F);
			poseStack.mulPose(Axis.XP.rotationDegrees(6.0F));
			poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));

			VertexConsumer cape = graphics.bufferSource().getBuffer(RenderType.entitySolid(skin.cape()));
			model.renderCloak(poseStack, cape, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
		}

		graphics.flush();
		Lighting.setupFor3DItems();
		graphics.disableScissor();
		poseStack.popPose();
	}
	*///?}

	private record Heading(Component label, int x, int y) {

	}

	private record Box(int left, int top, int right, int bottom) {

	}

}