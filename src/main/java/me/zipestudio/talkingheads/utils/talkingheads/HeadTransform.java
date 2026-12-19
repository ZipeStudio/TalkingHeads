package me.zipestudio.talkingheads.utils.talkingheads;

public record HeadTransform(double scaleX, double scaleY, double scaleZ, double pitch, double lift,
		double splitHeight, double splitAngle, double splitLift) {

	public static final HeadTransform DEFAULT = new HeadTransform(1, 1, 1, 0, 0);

	public HeadTransform(double scaleX, double scaleY, double scaleZ, double pitch, double lift) {
		this(scaleX, scaleY, scaleZ, pitch, lift, 0, 0, 0);
	}

	public static HeadTransform scale(double scaleX, double scaleY, double scaleZ) {
		return new HeadTransform(scaleX, scaleY, scaleZ, 0, 0);
	}

	public static HeadTransform split(double splitHeight, double splitAngle, double splitLift) {
		return new HeadTransform(1, 1, 1, 0, 0, splitHeight, splitAngle, splitLift);
	}

	public boolean isDefault() {
		return equals(DEFAULT);
	}

	public boolean isScaled() {
		return scaleX != 1 || scaleY != 1 || scaleZ != 1;
	}

	public boolean isSplit() {
		return splitAngle != 0 || splitLift != 0;
	}

	public HeadTransform splitOnly() {
		return isSplit() ? split(splitHeight, splitAngle, splitLift) : DEFAULT;
	}

}