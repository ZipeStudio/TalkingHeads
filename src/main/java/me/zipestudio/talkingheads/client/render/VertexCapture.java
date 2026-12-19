package me.zipestudio.talkingheads.client.render;

import com.mojang.blaze3d.vertex.VertexConsumer;

import java.util.ArrayList;
import java.util.List;

public class VertexCapture implements VertexConsumer {

	private final List<float[]> vertices = new ArrayList<>();

	public List<float[]> vertices() {
		return vertices;
	}

	public void clear() {
		vertices.clear();
	}

	private void capture(float x, float y, float z, float u, float v, float normalX, float normalY, float normalZ) {
		vertices.add(new float[]{x, y, z, u, v, normalX, normalY, normalZ});
	}

	//? if >=1.21 {
	@Override
	public void addVertex(float x, float y, float z, int color, float u, float v, int overlay, int light, float normalX, float normalY, float normalZ) {
		capture(x, y, z, u, v, normalX, normalY, normalZ);
	}

	@Override
	public VertexConsumer addVertex(float x, float y, float z) {
		return this;
	}

	@Override
	public VertexConsumer setColor(int red, int green, int blue, int alpha) {
		return this;
	}

	public VertexConsumer setColor(int color) {
		return this;
	}

	@Override
	public VertexConsumer setUv(float u, float v) {
		return this;
	}

	@Override
	public VertexConsumer setUv1(int u, int v) {
		return this;
	}

	@Override
	public VertexConsumer setUv2(int u, int v) {
		return this;
	}

	public VertexConsumer setUv3(float u, float v) {
		return this;
	}

	@Override
	public VertexConsumer setNormal(float x, float y, float z) {
		return this;
	}

	public VertexConsumer setLineWidth(float width) {
		return this;
	}
	//?} else {
	/*@Override
	public void vertex(float x, float y, float z, float red, float green, float blue, float alpha, float u, float v, int overlay, int light, float normalX, float normalY, float normalZ) {
		capture(x, y, z, u, v, normalX, normalY, normalZ);
	}

	@Override
	public VertexConsumer vertex(double x, double y, double z) {
		return this;
	}

	@Override
	public VertexConsumer color(int red, int green, int blue, int alpha) {
		return this;
	}

	@Override
	public VertexConsumer uv(float u, float v) {
		return this;
	}

	@Override
	public VertexConsumer overlayCoords(int u, int v) {
		return this;
	}

	@Override
	public VertexConsumer uv2(int u, int v) {
		return this;
	}

	@Override
	public VertexConsumer normal(float x, float y, float z) {
		return this;
	}

	@Override
	public void endVertex() {

	}

	@Override
	public void defaultColor(int red, int green, int blue, int alpha) {

	}

	@Override
	public void unsetDefaultColor() {

	}
	*///?}

}