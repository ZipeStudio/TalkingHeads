package me.zipestudio.talkingheads.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelPart;

import java.util.ArrayList;
import java.util.List;

public class TextureEdges {

	private static final float INSET = 0.005F;

	private static final VertexCapture CAPTURE = new VertexCapture();

	public static void render(List<ModelPart.Cube> cubes, PoseStack.Pose pose, VertexConsumer out, int light, int overlay, int color) {
		for (ModelPart.Cube cube : cubes) {
			CAPTURE.clear();
			compile(cube, pose, CAPTURE, light, overlay, color);

			List<Vertex> captured = CAPTURE.vertices();
			for (int start = 0; start + 3 < captured.size(); start += 4) {
				for (Vertex vertex : inset(captured.subList(start, start + 4))) {
					vertex.write(out, light, overlay, color);
				}
			}
		}
	}

	public static int pack(float red, float green, float blue, float alpha) {
		return Math.round(alpha * 255) << 24 | Math.round(red * 255) << 16 | Math.round(green * 255) << 8 | Math.round(blue * 255);
	}

	static List<Vertex> inset(List<Vertex> polygon) {
		float minU = Float.POSITIVE_INFINITY;
		float maxU = Float.NEGATIVE_INFINITY;
		float minV = Float.POSITIVE_INFINITY;
		float maxV = Float.NEGATIVE_INFINITY;
		for (Vertex vertex : polygon) {
			minU = Math.min(minU, vertex.u());
			maxU = Math.max(maxU, vertex.u());
			minV = Math.min(minV, vertex.v());
			maxV = Math.max(maxV, vertex.v());
		}

		float centerU = (minU + maxU) / 2;
		float centerV = (minV + maxV) / 2;

		List<Vertex> result = new ArrayList<>(polygon.size());
		for (Vertex vertex : polygon) {
			result.add(vertex.withUv(
					vertex.u() + (centerU - vertex.u()) * INSET,
					vertex.v() + (centerV - vertex.v()) * INSET
			));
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

}