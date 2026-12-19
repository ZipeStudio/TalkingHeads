package me.zipestudio.talkingheads.config;

import lombok.*;
import me.zipestudio.talkingheads.TalkingHeads;
import me.zipestudio.talkingheads.config.option.HeadAnimation;
import me.zipestudio.talkingheads.utils.CodecUtils;
import me.zipestudio.talkingheads.utils.ConfigUtils;
import org.slf4j.*;

import com.mojang.serialization.*;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.nio.file.Path;

import java.io.*;
import java.util.concurrent.CompletableFuture;

import static me.zipestudio.talkingheads.utils.CodecUtils.option;

@Getter
@Setter
public class TalkingHeadsConfig {

	private static final MapCodec<Tuning> TUNING_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
			option("nodAngle", 25.0D, Codec.DOUBLE, Tuning::nodAngle),
			option("bounceHeight", 0.15D, Codec.DOUBLE, Tuning::bounceHeight),
			option("squishAmount", 0.3D, Codec.DOUBLE, Tuning::squishAmount),
			option("jawSplitHeight", 2.0D, Codec.DOUBLE, Tuning::jawSplitHeight),
			option("liftSplitHeight", 1.5D, Codec.DOUBLE, Tuning::liftSplitHeight),
			option("splitAngle", 30.0D, Codec.DOUBLE, Tuning::splitAngle),
			option("splitLift", 2.5D, Codec.DOUBLE, Tuning::splitLift)
	).apply(instance, Tuning::new));

	public static final Codec<TalkingHeadsConfig> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			option("enableMod", true, Codec.BOOL, TalkingHeadsConfig::isEnableMod),
			option("usePlasmoVoice", true, Codec.BOOL, TalkingHeadsConfig::isUsePlasmoVoice),
			option("useSimpleVoiceChat", true, Codec.BOOL, TalkingHeadsConfig::isUseSimpleVoiceChat),
			option("fadeTime", 0.35D, Codec.DOUBLE, TalkingHeadsConfig::getFadeTime),
			option("animation", HeadAnimation.SCALE, HeadAnimation.CODEC, TalkingHeadsConfig::getAnimation),
			option("scaleX", 0.3D, Codec.DOUBLE, TalkingHeadsConfig::getScaleX),
			option("scaleY", 0.3D, Codec.DOUBLE, TalkingHeadsConfig::getScaleY),
			option("scaleZ", 0.3D, Codec.DOUBLE, TalkingHeadsConfig::getScaleZ),
			TUNING_CODEC.forGetter(TalkingHeadsConfig::tuning),
			option("helmetHideWhileTalking", false, Codec.BOOL, TalkingHeadsConfig::isHelmetHideWhileTalking),
			option("helmetShowDelay", 0.15D, Codec.DOUBLE, TalkingHeadsConfig::getHelmetShowDelay)
	).apply(instance, TalkingHeadsConfig::new));

	private static final File CONFIG_FILE = getConfigDir().resolve(TalkingHeads.MOD_ID + ".json5").toFile();

	private static final Logger LOGGER = LoggerFactory.getLogger(TalkingHeads.MOD_NAME + "/Config");
	private static TalkingHeadsConfig INSTANCE;

	private boolean enableMod;
	private boolean usePlasmoVoice;
	private boolean useSimpleVoiceChat;
	private double fadeTime;
	private HeadAnimation animation;
	private double scaleX;
	private double scaleY;
	private double scaleZ;
	private double nodAngle;
	private double bounceHeight;
	private double squishAmount;
	private double jawSplitHeight;
	private double liftSplitHeight;
	private double splitAngle;
	private double splitLift;
	private boolean helmetHideWhileTalking;
	private double helmetShowDelay;

	public TalkingHeadsConfig(boolean enableMod, boolean usePlasmoVoice, boolean useSimpleVoiceChat, double fadeTime,
			HeadAnimation animation, double scaleX, double scaleY, double scaleZ, Tuning tuning,
			boolean helmetHideWhileTalking, double helmetShowDelay) {
		this.enableMod = enableMod;
		this.usePlasmoVoice = usePlasmoVoice;
		this.useSimpleVoiceChat = useSimpleVoiceChat;
		this.fadeTime = fadeTime;
		this.animation = animation;
		this.scaleX = scaleX;
		this.scaleY = scaleY;
		this.scaleZ = scaleZ;
		nodAngle = tuning.nodAngle();
		bounceHeight = tuning.bounceHeight();
		squishAmount = tuning.squishAmount();
		jawSplitHeight = tuning.jawSplitHeight();
		liftSplitHeight = tuning.liftSplitHeight();
		splitAngle = tuning.splitAngle();
		splitLift = tuning.splitLift();
		this.helmetHideWhileTalking = helmetHideWhileTalking;
		this.helmetShowDelay = helmetShowDelay;
	}

	private Tuning tuning() {
		return new Tuning(nodAngle, bounceHeight, squishAmount, jawSplitHeight, liftSplitHeight, splitAngle, splitLift);
	}

	private record Tuning(double nodAngle, double bounceHeight, double squishAmount, double jawSplitHeight,
			double liftSplitHeight, double splitAngle, double splitLift) {

	}

	public static TalkingHeadsConfig getInstance() {
		return INSTANCE == null ? reload() : INSTANCE;
	}

	public static TalkingHeadsConfig reload() {
		return INSTANCE = TalkingHeadsConfig.read();
	}

	public static TalkingHeadsConfig getNewInstance() {
		return CodecUtils.parseNewInstanceHacky(CODEC);
	}

	private static TalkingHeadsConfig read() {
		return ConfigUtils.readConfig(CODEC, CONFIG_FILE, LOGGER);
	}

	public void saveAsync() {
		CompletableFuture.runAsync(this::save);
	}

	public void save() {
		ConfigUtils.saveConfig(this, CODEC, CONFIG_FILE, LOGGER);
	}

	public static Path getConfigDir() {
		//? if fabric {
		return net.fabricmc.loader.api.FabricLoader.getInstance().getConfigDir();
		//?} elif neoforge {
		/*return net.neoforged.fml.loading.FMLPaths.CONFIGDIR.get();
		*///?} elif forge {
		/*return net.minecraftforge.fml.loading.FMLPaths.CONFIGDIR.get();
		*///?}
	}

}