package me.zipestudio.talkingheads.config.option;

import com.mojang.serialization.Codec;
import me.zipestudio.talkingheads.TalkingHeads;
import me.zipestudio.talkingheads.config.TalkingHeadsConfig;
import me.zipestudio.talkingheads.utils.CodecUtils;
import me.zipestudio.talkingheads.utils.EnumWithText;
import me.zipestudio.talkingheads.utils.talkingheads.AudioUtils;
import me.zipestudio.talkingheads.utils.talkingheads.HeadTransform;
import net.minecraft.network.chat.Component;

import java.util.Locale;

public enum HeadAnimation implements EnumWithText {

	SCALE,
	SQUISH,
	NOD,
	BOUNCE,
	SPLIT_JAW,
	SPLIT_LIFT;

	public static final Codec<HeadAnimation> CODEC = CodecUtils.enumCodec(values(), SCALE);

	public HeadTransform transform(double volume, TalkingHeadsConfig config) {

		double loudness = Math.min(volume / AudioUtils.MAX_VOLUME, 1.0D);

		return switch (this) {
			case SCALE -> HeadTransform.scale(
					1 + config.getScaleX() * volume,
					1 + config.getScaleY() * volume,
					1 + config.getScaleZ() * volume
			);
			case SQUISH -> {
				double height = 1 - config.getSquishAmount() * loudness;
				double width = 1 / Math.sqrt(height);
				yield HeadTransform.scale(width, height, width);
			}
			case NOD -> new HeadTransform(1, 1, 1, Math.toRadians(config.getNodAngle()) * loudness, 0);
			case BOUNCE -> new HeadTransform(1, 1, 1, 0, config.getBounceHeight() * loudness);
			case SPLIT_JAW -> HeadTransform.split(config.getJawSplitHeight(), Math.toRadians(config.getSplitAngle()) * loudness, 0);
			case SPLIT_LIFT -> HeadTransform.split(config.getLiftSplitHeight(), 0, config.getSplitLift() * loudness);
		};
	}

	@Override
	public Component getText() {
		return TalkingHeads.text("animation." + name().toLowerCase(Locale.ROOT));
	}

}