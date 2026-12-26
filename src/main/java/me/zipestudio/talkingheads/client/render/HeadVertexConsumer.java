package me.zipestudio.talkingheads.client.render;

import com.mojang.blaze3d.vertex.VertexConsumer;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class HeadVertexConsumer implements VertexConsumer {

	private static final int QUAD = 4;
	private static final int COLOR = 1;
	private static final int UV = 2;
	private static final int OVERLAY = 4;
	private static final int LIGHT = 8;
	private static final int NORMAL = 16;
	private static final int COMPLETE = COLOR | UV | OVERLAY | LIGHT | NORMAL;

	private static boolean passThrough;

	private final VertexConsumer out;
	@Nullable
	private final HeadDeformation deformation;
	private final boolean canPassThrough;
	private final List<Vertex> quad = new ArrayList<>(QUAD);

	private boolean building;
	private int filled;
	private float x;
	private float y;
	private float z;
	private float u;
	private float v;
	private float normalX;
	private float normalY;
	private float normalZ;
	private int color = -1;
	private int overlay;
	private int light;

	HeadVertexConsumer(VertexConsumer out, @Nullable HeadDeformation deformation, boolean canPassThrough) {
		this.out = out;
		this.deformation = deformation;
		this.canPassThrough = canPassThrough;
	}

	public static boolean setPassThrough(boolean value) {
		boolean previous = passThrough;
		passThrough = value;
		return previous;
	}

	public static VertexConsumer unwrap(VertexConsumer consumer) {
		return consumer instanceof HeadVertexConsumer wrapped ? unwrap(wrapped.out) : consumer;
	}

	private void begin(float x, float y, float z) {
		if (building) {
			finish();
		}

		building = true;
		filled = 0;
		this.x = x;
		this.y = y;
		this.z = z;
		u = 0;
		v = 0;
		normalX = 0;
		normalY = 1;
		normalZ = 0;
	}

	private void finish() {
		quad.add(new Vertex(x, y, z, u, v, normalX, normalY, normalZ));
		building = false;

		if (quad.size() < QUAD) {
			return;
		}

		if (canPassThrough && passThrough) {
			for (Vertex vertex : quad) {
				vertex.write(out, light, overlay, color);
			}
		} else if (deformation != null) {
			deformation.render(quad, out, light, overlay, color);
		}

		quad.clear();
	}

	private HeadVertexConsumer fill(int attribute) {
		filled |= attribute;
		//? if >=1.21 {
		if (filled == COMPLETE && building) {
			finish();
		}
		//?}
		return this;
	}

	private HeadVertexConsumer putColor(int value) {
		color = value;
		return fill(COLOR);
	}

	private HeadVertexConsumer putTexture(float u, float v) {
		this.u = u;
		this.v = v;
		return fill(UV);
	}

	private HeadVertexConsumer putOverlay(int u, int v) {
		overlay = u & 0xFFFF | (v & 0xFFFF) << 16;
		return fill(OVERLAY);
	}

	private HeadVertexConsumer putLight(int u, int v) {
		light = u & 0xFFFF | (v & 0xFFFF) << 16;
		return fill(LIGHT);
	}

	private HeadVertexConsumer putNormal(float x, float y, float z) {
		normalX = x;
		normalY = y;
		normalZ = z;
		return fill(NORMAL);
	}

	private static int pack(int red, int green, int blue, int alpha) {
		return (alpha & 0xFF) << 24 | (red & 0xFF) << 16 | (green & 0xFF) << 8 | blue & 0xFF;
	}

	//? if >=1.21 {
	@Override
	public VertexConsumer addVertex(float x, float y, float z) {
		begin(x, y, z);
		return this;
	}

	@Override
	public VertexConsumer setColor(int red, int green, int blue, int alpha) {
		return putColor(pack(red, green, blue, alpha));
	}

	public VertexConsumer setColor(int color) {
		return putColor(color);
	}

	@Override
	public VertexConsumer setUv(float u, float v) {
		return putTexture(u, v);
	}

	@Override
	public VertexConsumer setUv1(int u, int v) {
		return putOverlay(u, v);
	}

	@Override
	public VertexConsumer setUv2(int u, int v) {
		return putLight(u, v);
	}

	public VertexConsumer setUv3(float u, float v) {
		return this;
	}

	@Override
	public VertexConsumer setNormal(float x, float y, float z) {
		return putNormal(x, y, z);
	}

	public VertexConsumer setLineWidth(float width) {
		return this;
	}
	//?} else {
	/*@Override
	public VertexConsumer vertex(double x, double y, double z) {
		begin((float) x, (float) y, (float) z);
		return this;
	}

	@Override
	public VertexConsumer color(int red, int green, int blue, int alpha) {
		return putColor(pack(red, green, blue, alpha));
	}

	@Override
	public VertexConsumer uv(float u, float v) {
		return putTexture(u, v);
	}

	@Override
	public VertexConsumer overlayCoords(int u, int v) {
		return putOverlay(u, v);
	}

	@Override
	public VertexConsumer uv2(int u, int v) {
		return putLight(u, v);
	}

	@Override
	public VertexConsumer normal(float x, float y, float z) {
		return putNormal(x, y, z);
	}

	@Override
	public void endVertex() {
		if (building) {
			finish();
		}
	}

	@Override
	public void defaultColor(int red, int green, int blue, int alpha) {
		out.defaultColor(red, green, blue, alpha);
	}

	@Override
	public void unsetDefaultColor() {
		out.unsetDefaultColor();
	}
	*///?}

}