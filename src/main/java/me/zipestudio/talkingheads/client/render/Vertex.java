package me.zipestudio.talkingheads.client.render;

import com.mojang.blaze3d.vertex.VertexConsumer;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public record Vertex(float x, float y, float z, float u, float v, float normalX, float normalY, float normalZ) {

	public Vertex withY(float newY) {
		return new Vertex(x, newY, z, u, v, normalX, normalY, normalZ);
	}

	public Vertex withUv(float newU, float newV) {
		return new Vertex(x, y, z, newU, newV, normalX, normalY, normalZ);
	}

	public Vertex flipNormal() {
		return new Vertex(x, y, z, u, v, -normalX, -normalY, -normalZ);
	}

	public Vertex transform(Matrix4f pose, Matrix3f normal) {
		Vector3f position = pose.transformPosition(x, y, z, new Vector3f());
		Vector3f direction = normal.transform(normalX, normalY, normalZ, new Vector3f());
		return new Vertex(position.x(), position.y(), position.z(), u, v, direction.x(), direction.y(), direction.z());
	}

	public Vertex normalize() {
		Vector3f direction = new Vector3f(normalX, normalY, normalZ).normalize();
		return new Vertex(x, y, z, u, v, direction.x(), direction.y(), direction.z());
	}

	public Vertex lerp(Vertex to, float delta) {
		return new Vertex(
				lerp(x, to.x, delta), lerp(y, to.y, delta), lerp(z, to.z, delta),
				lerp(u, to.u, delta), lerp(v, to.v, delta),
				lerp(normalX, to.normalX, delta), lerp(normalY, to.normalY, delta), lerp(normalZ, to.normalZ, delta)
		);
	}

	private static float lerp(float from, float to, float delta) {
		return from + (to - from) * delta;
	}

	public void write(VertexConsumer out, int light, int overlay, int color) {
		//? if >=1.21 {
		out.addVertex(x, y, z, color, u, v, overlay, light, normalX, normalY, normalZ);
		//?} else {
		/*out.vertex(x, y, z,
				(color >> 16 & 0xFF) / 255.0F, (color >> 8 & 0xFF) / 255.0F, (color & 0xFF) / 255.0F, (color >>> 24) / 255.0F,
				u, v, overlay, light, normalX, normalY, normalZ);
		*///?}
	}

}