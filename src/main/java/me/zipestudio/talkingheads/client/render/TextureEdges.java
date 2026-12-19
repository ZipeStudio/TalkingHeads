package me.zipestudio.talkingheads.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelPart;

import java.util.ArrayList;
import java.util.List;

public class TextureEdges {

	private static final int U = 3;
	private static final int V = 4;
	private static final float INSET = 0.005F;

	private static final VertexCapture CAPTURE = new VertexCapture();

	public static void render(List<ModelPart.Cube> cubes, PoseStack.Pose pose, VertexConsumer out, int light, int overlay, int color) {
		for (ModelPart.Cube cube : cubes) {
			CAPTURE.clear();
			compile(cube, pose, CAPTURE, light, overlay, color);

			List<float[]> captured = CAPTURE.vertices();
			for (int start = 0; start + 3 < captured.size(); start += 4) {
				for (float[] vertex : inset(captured.subList(start, start + 4))) {
					write(out, vertex[0], vertex[1], vertex[2], color, vertex[U], vertex[V], overlay, light, vertex[5], vertex[6], vertex[7]);
				}
			}
		}
	}

	static List<float[]> inset(List<float[]> polygon) {
		float minU = Float.POSITIVE_INFINITY;
		float maxU = Float.NEGATIVE_INFINITY;
		float minV = Float.POSITIVE_INFINITY;
		float maxV = Float.NEGATIVE_INFINITY;
		for (float[] vertex : polygon) {
			minU = Math.min(minU, vertex[U]);
			maxU = Math.max(maxU, vertex[U]);
			minV = Math.min(minV, vertex[V]);
			maxV = Math.max(maxV, vertex[V]);
		}

		float centerU = (minU + maxU) / 2;
		float centerV = (minV + maxV) / 2;

		List<float[]> result = new ArrayList<>(polygon.size());
		for (float[] vertex : polygon) {
			float[] moved = vertex.clone();
			moved[U] += (centerU - moved[U]) * INSET;
			moved[V] += (centerV - moved[V]) * INSET;
			result.add(moved);
		}
		return result;
	}

	static void compile(ModelPart.Cube cube, PoseStack.Pose pose, VertexConsumer out, int light, int overlay, int color) {
		//? if >=1.21 {
		cube.compile(pose, out, light, overlay, color);
		//?} else {
		/*cube.compile(pose, out, light, overlay, 1.0F, 1.0F, 1.0F, 1.0F);
		*///?}
	}

	static void write(VertexConsumer out, float x, float y, float z, int color, float u, float v, int overlay, int light, float normalX, float normalY, float normalZ) {
		//? if >=1.21 {
		out.addVertex(x, y, z, color, u, v, overlay, light, normalX, normalY, normalZ);
		//?} else {
		/*out.vertex(x, y, z,
				(color >> 16 & 0xFF) / 255.0F, (color >> 8 & 0xFF) / 255.0F, (color & 0xFF) / 255.0F, (color >>> 24) / 255.0F,
				u, v, overlay, light, normalX, normalY, normalZ);
		*///?}
	}

}