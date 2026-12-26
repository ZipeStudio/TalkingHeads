package me.zipestudio.talkingheads.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import me.zipestudio.talkingheads.utils.talkingheads.HeadTransform;
import net.minecraft.client.model.geom.ModelPart;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.List;

public class SplitHeadRenderer {

	static final float PIXEL = 1.0F / 16.0F;
	static final float EPSILON = 1.0E-4F;
	private static final float HINGE_Z = 4.0F * PIXEL;
	private static final float SEAM_OVERLAP = 0.02F * PIXEL;

	private static final VertexCapture CAPTURE = new VertexCapture();
	private static final PoseStack.Pose IDENTITY = new PoseStack().last();

	public static void render(List<ModelPart.Cube> cubes, PoseStack.Pose pose, VertexConsumer out, int light, int overlay, int color, HeadTransform transform) {

		Target top = new Target(out, topPose(pose.pose(), transform), topNormal(pose.normal(), transform), light, overlay, color);
		Target bottom = new Target(out, new Matrix4f(pose.pose()), new Matrix3f(pose.normal()), light, overlay, color);

		render(cubes, IDENTITY, top, bottom, transform, false);
	}

	static void render(List<ModelPart.Cube> cubes, PoseStack.Pose pose, Target top, Target bottom, HeadTransform transform, boolean attached) {
		for (ModelPart.Cube cube : cubes) {
			CAPTURE.clear();
			TextureEdges.compile(cube, pose, CAPTURE, top.light(), top.overlay(), top.color());
			renderCube(cube, CAPTURE.vertices(), top, bottom, transform, attached);
		}
	}

	private static void renderCube(ModelPart.Cube cube, List<Vertex> vertices, Target top, Target bottom, HeadTransform transform, boolean attached) {

		if (transform.liftWhole()) {
			for (int start = 0; start + 3 < vertices.size(); start += 4) {
				top.draw(vertices.subList(start, start + 4));
			}
			return;
		}

		float cutY = attached ? PixelCut.find(vertices, transform) : PixelCut.findInHead(cube, vertices, transform);
		float minY = PixelCut.minY(vertices);
		float maxY = PixelCut.maxY(vertices);
		boolean needsCaps = minY < cutY - EPSILON && maxY > cutY + EPSILON;

		for (int start = 0; start + 3 < vertices.size(); start += 4) {
			List<Vertex> quad = vertices.subList(start, start + 4);

			top.draw(clip(quad, cutY, true));
			bottom.draw(clip(quad, cutY, false));

			if (needsCaps && isFlatAt(quad, maxY)) {
				drawCaps(top, bottom, quad, cutY);
			}
		}
	}

	static void renderQuad(List<Vertex> quad, Target top, Target bottom, HeadTransform transform) {
		if (transform.liftWhole()) {
			top.draw(quad);
			return;
		}

		float cutY = PixelCut.find(quad, transform);
		float overlap = isFlatAt(quad, quad.get(0).y()) ? 0 : SEAM_OVERLAP;
		top.draw(clip(quad, cutY - overlap, true));
		bottom.draw(clip(quad, cutY + overlap, false));
	}

	static float splitY(HeadTransform transform) {
		return (float) -transform.splitHeight() * PIXEL;
	}

	static Matrix4f topPose(Matrix4f pose, HeadTransform transform) {
		float splitY = splitY(transform);
		return new Matrix4f(pose)
				.translate(0, (float) -transform.splitLift() * PIXEL, 0)
				.translate(0, splitY, HINGE_Z)
				.rotateX((float) -transform.splitAngle())
				.translate(0, -splitY, -HINGE_Z);
	}

	static Matrix3f topNormal(Matrix3f normal, HeadTransform transform) {
		return new Matrix3f(normal).rotateX((float) -transform.splitAngle());
	}

	private static boolean isFlatAt(List<Vertex> quad, float y) {
		for (Vertex vertex : quad) {
			if (Math.abs(vertex.y() - y) > EPSILON) {
				return false;
			}
		}
		return true;
	}

	private static void drawCaps(Target top, Target bottom, List<Vertex> face, float cutY) {
		List<Vertex> topCap = new ArrayList<>();
		List<Vertex> bottomCap = new ArrayList<>();

		for (Vertex vertex : face) {
			Vertex moved = vertex.withY(cutY);
			topCap.add(moved);
			bottomCap.add(0, moved.flipNormal());
		}

		top.draw(topCap);
		bottom.draw(bottomCap);
	}

	private static List<Vertex> clip(List<Vertex> polygon, float cutY, boolean keepAbove) {
		List<Vertex> result = new ArrayList<>(6);

		for (int index = 0; index < polygon.size(); index++) {
			Vertex current = polygon.get(index);
			Vertex next = polygon.get((index + 1) % polygon.size());

			boolean keepCurrent = isKept(current, cutY, keepAbove);
			boolean keepNext = isKept(next, cutY, keepAbove);

			if (keepCurrent) {
				result.add(current);
			}

			if (keepCurrent != keepNext) {
				result.add(current.lerp(next, (cutY - current.y()) / (next.y() - current.y())));
			}
		}

		return result;
	}

	private static boolean isKept(Vertex vertex, float cutY, boolean keepAbove) {
		return keepAbove ? vertex.y() <= cutY : vertex.y() >= cutY;
	}

	record Target(VertexConsumer out, Matrix4f pose, Matrix3f normal, int light, int overlay, int color) {

		void draw(List<Vertex> polygon) {
			int count = polygon.size();
			if (count < 3) {
				return;
			}

			List<Vertex> corners = TextureEdges.inset(polygon);

			for (int index = 1; index < count - 1; index += 2) {
				draw(corners.get(0));
				draw(corners.get(index));
				draw(corners.get(index + 1));
				draw(corners.get(Math.min(index + 2, count - 1)));
			}
		}

		private void draw(Vertex vertex) {
			vertex.transform(pose, normal).normalize().write(out, light, overlay, color);
		}

	}

}