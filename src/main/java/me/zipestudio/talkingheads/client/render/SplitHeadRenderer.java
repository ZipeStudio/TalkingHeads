package me.zipestudio.talkingheads.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import me.zipestudio.talkingheads.utils.talkingheads.HeadTransform;
import net.minecraft.client.model.geom.ModelPart;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;

public class SplitHeadRenderer {

	private static final float PIXEL = 1.0F / 16.0F;
	private static final float HINGE_Z = 4.0F * PIXEL;
	private static final int X = 0;
	private static final int Y = 1;
	private static final int Z = 2;
	private static final int U = 3;
	private static final int V = 4;
	private static final int NORMAL = 5;
	private static final int STRIDE = 8;
	private static final float EPSILON = 1.0E-4F;

	private static final VertexCapture CAPTURE = new VertexCapture();
	private static final PoseStack.Pose IDENTITY = new PoseStack().last();

	public static void render(List<ModelPart.Cube> cubes, PoseStack.Pose pose, VertexConsumer out, int light, int overlay, int color, HeadTransform transform) {

		float planeY = (float) -transform.splitHeight() * PIXEL;
		float angle = (float) transform.splitAngle();

		Matrix4f bottomPose = new Matrix4f(pose.pose());
		Matrix3f bottomNormal = new Matrix3f(pose.normal());

		Matrix4f topPose = new Matrix4f(pose.pose())
				.translate(0, (float) -transform.splitLift() * PIXEL, 0)
				.translate(0, planeY, HINGE_Z)
				.rotateX(-angle)
				.translate(0, -planeY, -HINGE_Z);
		Matrix3f topNormal = new Matrix3f(pose.normal()).rotateX(-angle);

		Target top = new Target(out, topPose, topNormal, light, overlay, color);
		Target bottom = new Target(out, bottomPose, bottomNormal, light, overlay, color);

		for (ModelPart.Cube cube : cubes) {
			CAPTURE.clear();
			TextureEdges.compile(cube, IDENTITY, CAPTURE, light, overlay, color);

			List<float[]> captured = CAPTURE.vertices();
			float minY = Float.POSITIVE_INFINITY;
			float maxY = Float.NEGATIVE_INFINITY;
			for (float[] vertex : captured) {
				minY = Math.min(minY, vertex[Y]);
				maxY = Math.max(maxY, vertex[Y]);
			}

			float cutY = cutFor(cube, minY, maxY, (float) transform.splitHeight() * PIXEL, planeY);

			for (int start = 0; start + 3 < captured.size(); start += 4) {
				List<float[]> quad = captured.subList(start, start + 4);

				emit(top, clip(quad, cutY, true));
				emit(bottom, clip(quad, cutY, false));

				if (isFlatAt(quad, maxY)) {
					cap(top, bottom, quad, cutY);
				}
			}
		}
	}

	private static float cutFor(ModelPart.Cube cube, float minY, float maxY, float splitHeight, float fallback) {
		float textureHeight = (cube.maxY - cube.minY) * PIXEL;
		if (textureHeight <= 0 || maxY <= minY) {
			return fallback;
		}

		return maxY - splitHeight / textureHeight * (maxY - minY);
	}

	private static boolean isFlatAt(List<float[]> quad, float y) {
		for (float[] vertex : quad) {
			if (Math.abs(vertex[Y] - y) > EPSILON) {
				return false;
			}
		}
		return true;
	}

	private static void cap(Target top, Target bottom, List<float[]> face, float planeY) {
		List<float[]> topCap = new ArrayList<>();
		List<float[]> bottomCap = new ArrayList<>();

		for (float[] vertex : face) {
			float[] moved = vertex.clone();
			moved[Y] = planeY;
			topCap.add(moved);

			float[] flipped = moved.clone();
			flipped[NORMAL] = -flipped[NORMAL];
			flipped[NORMAL + 1] = -flipped[NORMAL + 1];
			flipped[NORMAL + 2] = -flipped[NORMAL + 2];
			bottomCap.add(0, flipped);
		}

		emit(top, topCap);
		emit(bottom, bottomCap);
	}

	private static List<float[]> clip(List<float[]> polygon, float planeY, boolean keepAbove) {
		List<float[]> result = new ArrayList<>(6);

		for (int index = 0; index < polygon.size(); index++) {
			float[] current = polygon.get(index);
			float[] next = polygon.get((index + 1) % polygon.size());

			boolean currentIn = inside(current, planeY, keepAbove);
			boolean nextIn = inside(next, planeY, keepAbove);

			if (currentIn) {
				result.add(current);
			}

			if (currentIn != nextIn) {
				result.add(lerp(current, next, (planeY - current[Y]) / (next[Y] - current[Y])));
			}
		}

		return result;
	}

	private static boolean inside(float[] vertex, float planeY, boolean keepAbove) {
		return keepAbove ? vertex[Y] <= planeY : vertex[Y] >= planeY;
	}

	private static float[] lerp(float[] from, float[] to, float delta) {
		float[] result = new float[STRIDE];
		for (int index = 0; index < STRIDE; index++) {
			result[index] = from[index] + (to[index] - from[index]) * delta;
		}
		return result;
	}

	private static void emit(Target target, List<float[]> source) {
		int count = source.size();
		if (count < 3) {
			return;
		}

		List<float[]> polygon = TextureEdges.inset(source);

		for (int index = 1; index < count - 1; index += 2) {
			target.vertex(polygon.get(0));
			target.vertex(polygon.get(index));
			target.vertex(polygon.get(index + 1));
			target.vertex(polygon.get(Math.min(index + 2, count - 1)));
		}
	}

	private record Target(VertexConsumer out, Matrix4f pose, Matrix3f normal, int light, int overlay, int color) {

		private void vertex(float[] vertex) {
			Vector3f position = pose.transformPosition(vertex[X], vertex[Y], vertex[Z], new Vector3f());
			Vector3f direction = normal.transform(vertex[NORMAL], vertex[NORMAL + 1], vertex[NORMAL + 2], new Vector3f()).normalize();

			TextureEdges.write(out, position.x(), position.y(), position.z(), color, vertex[U], vertex[V], overlay, light,
					direction.x(), direction.y(), direction.z());
		}

	}

}