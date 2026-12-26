package me.zipestudio.talkingheads;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import org.slf4j.*;

public class TalkingHeads {

	public static final String MOD_NAME = /*$ mod_name*/ "Talking Heads";
	public static final String MOD_ID = /*$ mod_id*/ "talkingheads";
	public static final String MOD_VERSION = /*$ mod_version*/ "1.2.1+26.4+fabric";
	public static final String MOD_AUTHORS = /*$ mod_authors*/ "ZipeStudio";

	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_NAME);

	public static Identifier id(String path) {
		//? if >=1.21 {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
		//?} else {
		/*return Identifier.tryBuild(MOD_ID, path);
		*///?}
	}

	public static MutableComponent text(String path, Object... args) {
		return Component.translatable(String.format("%s.%s", MOD_ID, path), args);
	}

	public static void onInitialize() {
		LOGGER.info("{} Initialized", MOD_NAME);
	}

}