package me.zipestudio.talkingheads.client.screen.config;

import me.zipestudio.talkingheads.client.screen.config.ConfigOption.Choice;
import me.zipestudio.talkingheads.client.screen.config.ConfigOption.Slider;
import me.zipestudio.talkingheads.client.screen.config.ConfigOption.Toggle;
import me.zipestudio.talkingheads.config.TalkingHeadsConfig;
import me.zipestudio.talkingheads.config.option.HeadAnimation;
import me.zipestudio.talkingheads.utils.EnumWithText;

public class ConfigOptions {

	public static final Toggle ENABLE_MOD =
			new Toggle("enableMod", TalkingHeadsConfig::isEnableMod, TalkingHeadsConfig::setEnableMod);
	public static final Toggle PLASMO_VOICE =
			new Toggle("use_plasmo_voice", TalkingHeadsConfig::isUsePlasmoVoice, TalkingHeadsConfig::setUsePlasmoVoice);
	public static final Toggle SIMPLE_VOICE_CHAT =
			new Toggle("use_simple_voice_chat", TalkingHeadsConfig::isUseSimpleVoiceChat, TalkingHeadsConfig::setUseSimpleVoiceChat);

	public static final Choice<HeadAnimation> ANIMATION = new Choice<>("animation", HeadAnimation::values,
			EnumWithText::getText, TalkingHeadsConfig::getAnimation, TalkingHeadsConfig::setAnimation);
	public static final Slider SCALE_X = new Slider("scaleX", 0.0, 1.5, 0.05,
			value -> String.format("%.2f", value), TalkingHeadsConfig::getScaleX, TalkingHeadsConfig::setScaleX);
	public static final Slider SCALE_Y = new Slider("scaleY", 0.0, 1.5, 0.05,
			value -> String.format("%.2f", value), TalkingHeadsConfig::getScaleY, TalkingHeadsConfig::setScaleY);
	public static final Slider SCALE_Z = new Slider("scaleZ", 0.0, 1.5, 0.05,
			value -> String.format("%.2f", value), TalkingHeadsConfig::getScaleZ, TalkingHeadsConfig::setScaleZ);
	public static final Slider NOD_ANGLE = new Slider("nodAngle", 5.0, 60.0, 1.0,
			value -> String.format("%.0f\u00b0", value), TalkingHeadsConfig::getNodAngle, TalkingHeadsConfig::setNodAngle);
	public static final Slider SQUISH_AMOUNT = new Slider("squishAmount", 0.05, 0.6, 0.05,
			value -> String.format("%.0f%%", value * 100), TalkingHeadsConfig::getSquishAmount, TalkingHeadsConfig::setSquishAmount);
	public static final Slider BOUNCE_HEIGHT = new Slider("bounceHeight", 0.02, 0.5, 0.01,
			value -> String.format("%.2f", value), TalkingHeadsConfig::getBounceHeight, TalkingHeadsConfig::setBounceHeight);
	public static final Slider JAW_SPLIT_HEIGHT = new Slider("jawSplitHeight", 1.0, 7.0, 0.5,
			value -> String.format("%.1f px", value), TalkingHeadsConfig::getJawSplitHeight, TalkingHeadsConfig::setJawSplitHeight);
	public static final Slider LIFT_SPLIT_HEIGHT = new Slider("liftSplitHeight", 1.0, 7.0, 0.5,
			value -> String.format("%.1f px", value), TalkingHeadsConfig::getLiftSplitHeight, TalkingHeadsConfig::setLiftSplitHeight);
	public static final Slider SPLIT_ANGLE = new Slider("splitAngle", 5.0, 60.0, 1.0,
			value -> String.format("%.0f\u00b0", value), TalkingHeadsConfig::getSplitAngle, TalkingHeadsConfig::setSplitAngle);
	public static final Slider SPLIT_LIFT = new Slider("splitLift", 0.5, 6.0, 0.5,
			value -> String.format("%.1f px", value), TalkingHeadsConfig::getSplitLift, TalkingHeadsConfig::setSplitLift);
	public static final Slider FADE_TIME = new Slider("fadeTime", 0.05, 1.5, 0.05,
			value -> String.format("%.2f s", value), TalkingHeadsConfig::getFadeTime, TalkingHeadsConfig::setFadeTime);

	public static final Toggle HIDE_HELMET =
			new Toggle("helmetHideWhileTalking", TalkingHeadsConfig::isHelmetHideWhileTalking, TalkingHeadsConfig::setHelmetHideWhileTalking);
	public static final Slider HELMET_DELAY = new Slider("helmetShowDelay", 0.0, 2.0, 0.05,
			value -> String.format("%.2f s", value), TalkingHeadsConfig::getHelmetShowDelay, TalkingHeadsConfig::setHelmetShowDelay);

}