package me.zipestudio.talkingheads.client.render;

import me.zipestudio.talkingheads.utils.talkingheads.HeadTransform;
import net.minecraft.client.model.geom.ModelPart;

import java.util.List;

public class PixelCut {

	private static final float PIXEL = SplitHeadRenderer.PIXEL;
	private static final float EPSILON = SplitHeadRenderer.EPSILON;

	private static final float CHIN_TOLERANCE = PIXEL / 2;
	private static final float MIN_PIECE_HEIGHT = 1.5F * PIXEL;
	private static final float INNER_HEAD_RADIUS = 3.0F * PIXEL;
	private static final float MAX_CUT_DISTANCE = 12.0F * PIXEL;

	private static final int MIN_TEXTURE_SIZE = 16;
	private static final int MAX_TEXTURE_SIZE = 8192;
	private static final float ROUNDING_TOLERANCE = 0.05F;
	private static final double MAX_PIXEL_SCALE = 2.1D;

	static float find(List<Vertex> vertices, HeadTransform transform) {
		return find(vertices, SplitHeadRenderer.splitY(transform), 0, 1, transform);
	}

	static float findInHead(ModelPart.Cube cube, List<Vertex> vertices, HeadTransform transform) {
		float minY = minY(vertices);
		float maxY = maxY(vertices);
		float splitY = toCube(cube, minY, maxY, SplitHeadRenderer.splitY(transform));
		float chinY = toCube(cube, minY, maxY, 0);
		return find(vertices, splitY, chinY, 0, transform);
	}

	private static float toCube(ModelPart.Cube cube, float minY, float maxY, float y) {
		float cubeHeight = cube.maxY - cube.minY;
		if (cubeHeight <= 0 || maxY <= minY) {
			return y;
		}

		return minY + (y / PIXEL - cube.minY) / cubeHeight * (maxY - minY);
	}

	private static float find(List<Vertex> vertices, float splitY, float chinY, int rimPixels, HeadTransform transform) {
		if (isFarFromHead(vertices)) {
			return moveOutside(vertices, splitY);
		}

		float step = transform.splitHeight() % 1 == 0 ? 1.0F : 0.5F;

		for (int index = 0; index < vertices.size(); index++) {
			Vertex first = vertices.get(index);
			Vertex second = nextInQuad(vertices, index);
			Vertex upper = first.y() < second.y() ? first : second;
			Vertex lower = first.y() < second.y() ? second : first;
			if (upper.y() >= splitY || lower.y() <= splitY || !isVertical(upper, lower)) {
				continue;
			}

			float height = lower.y() - upper.y();
			int pixels = countPixels(upper, lower, height / PIXEL);
			if (pixels < step * 2) {
				continue;
			}

			float pixelsBelowCut;
			if (lower.y() > chinY - CHIN_TOLERANCE) {
				int pixelsBelowChin = Math.max(0, Math.round((lower.y() - chinY) / height * pixels) - rimPixels);
				pixelsBelowCut = (float) transform.splitHeight() + pixelsBelowChin;
			} else {
				pixelsBelowCut = Math.round((lower.y() - splitY) / height * pixels / step - ROUNDING_TOLERANCE) * step;
			}

			return lower.y() - Math.max(step, Math.min(pixelsBelowCut, pixels - step)) / pixels * height;
		}

		return avoidThinPiece(vertices, splitY);
	}

	private static boolean isFarFromHead(List<Vertex> vertices) {
		float x = 0;
		float z = 0;
		for (Vertex vertex : vertices) {
			x += vertex.x() / vertices.size();
			z += vertex.z() / vertices.size();
		}
		return x * x + z * z > MAX_CUT_DISTANCE * MAX_CUT_DISTANCE;
	}

	private static float moveOutside(List<Vertex> vertices, float splitY) {
		float above = splitY - minY(vertices);
		float below = maxY(vertices) - splitY;
		if (above <= 0 || below <= 0) {
			return splitY;
		}

		return below < above ? maxY(vertices) + EPSILON : minY(vertices) - EPSILON;
	}

	private static float avoidThinPiece(List<Vertex> vertices, float splitY) {
		float above = splitY - minY(vertices);
		float below = maxY(vertices) - splitY;
		if (Math.min(above, below) >= MIN_PIECE_HEIGHT) {
			return splitY;
		}

		for (int index = 0; index < vertices.size(); index++) {
			Vertex vertex = vertices.get(index);
			boolean inThinPiece = below < above ? vertex.y() > splitY : vertex.y() < splitY;
			if (isVertical(vertex, nextInQuad(vertices, index)) || inThinPiece && isInsideHead(vertex)) {
				return splitY;
			}
		}

		return moveOutside(vertices, splitY);
	}

	private static boolean isInsideHead(Vertex vertex) {
		return Math.abs(vertex.x()) < INNER_HEAD_RADIUS && Math.abs(vertex.z()) < INNER_HEAD_RADIUS;
	}

	private static Vertex nextInQuad(List<Vertex> vertices, int index) {
		return vertices.get(index % 4 == 3 ? index - 3 : index + 1);
	}

	private static boolean isVertical(Vertex from, Vertex to) {
		return Math.abs(from.x() - to.x()) <= EPSILON && Math.abs(from.z() - to.z()) <= EPSILON && Math.abs(from.y() - to.y()) > EPSILON;
	}

	private static int countPixels(Vertex from, Vertex to, float length) {
		boolean alongV = Math.abs(to.v() - from.v()) > Math.abs(to.u() - from.u());
		float start = alongV ? from.v() : from.u();
		float end = alongV ? to.v() : to.u();
		int pixels = 0;
		double bestScale = Math.log(MAX_PIXEL_SCALE);

		for (int textureSize = MIN_TEXTURE_SIZE; textureSize <= MAX_TEXTURE_SIZE; textureSize *= 2) {
			float first = start * textureSize;
			float count = Math.abs(end * textureSize - first);
			double scale = Math.abs(Math.log(length / count));
			if (isWhole(first) && isWhole(count) && scale < bestScale) {
				pixels = Math.round(count);
				bestScale = scale;
			}
		}

		return pixels;
	}

	private static boolean isWhole(float value) {
		return Math.abs(value - Math.round(value)) < ROUNDING_TOLERANCE;
	}

	static float minY(List<Vertex> vertices) {
		float minY = Float.POSITIVE_INFINITY;
		for (Vertex vertex : vertices) {
			minY = Math.min(minY, vertex.y());
		}
		return minY;
	}

	static float maxY(List<Vertex> vertices) {
		float maxY = Float.NEGATIVE_INFINITY;
		for (Vertex vertex : vertices) {
			maxY = Math.max(maxY, vertex.y());
		}
		return maxY;
	}

}