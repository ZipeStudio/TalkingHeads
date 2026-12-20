package me.zipestudio.talkingheads.client;

import com.mojang.authlib.GameProfile;
import lombok.Getter;
import me.zipestudio.talkingheads.TalkingHeads;
import me.zipestudio.talkingheads.config.TalkingHeadsConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Set;
import java.util.UUID;

public class TalkingHeadsClient {

	public static final Set<UUID> AUTHORS = Set.of(
			UUID.fromString("192a434a-83dd-447b-b437-89d403ffc770")
	);

	public static final Set<String> AUTHOR_NAMES = Set.of(
			"ZipeStudio"
	);

	public static final Identifier CAPE_ID = TalkingHeads.id("textures/cape/talking_heads_cape.png");

	@Getter
	private static TalkingHeadsConfig config;

	public static final Logger LOGGER = LoggerFactory.getLogger(TalkingHeads.MOD_NAME + "/Client");

	public static void onInitializeClient() {
		config = TalkingHeadsConfig.getInstance();
		LOGGER.info("{} Client Initialized", TalkingHeads.MOD_NAME);
	}

	public static boolean isModLoaded(String modId) {
		//? if fabric {
		return net.fabricmc.loader.api.FabricLoader.getInstance().isModLoaded(modId);
		//?} elif neoforge && >=1.21.9 {
		/*return net.neoforged.fml.loading.FMLLoader.getCurrent().getLoadingModList().getModFileById(modId) != null;
		*///?} elif neoforge {
		/*return net.neoforged.fml.loading.FMLLoader.getLoadingModList().getModFileById(modId) != null;
		*///?} elif forge {
		/*return net.minecraftforge.fml.loading.FMLLoader.getLoadingModList().getModFileById(modId) != null;
		*///?}
	}

	public static boolean hasDevCape(GameProfile profile) {
		//? if >=1.21.9 {
		return AUTHORS.contains(profile.id()) || AUTHOR_NAMES.contains(profile.name());
		//?} else {
		/*return AUTHORS.contains(profile.getId()) || AUTHOR_NAMES.contains(profile.getName());
		*///?}
	}

	public static void actionBar(Minecraft client, Component message) {
		if (client.player == null) {
			return;
		}

		//? if >=26.1 {
		client.player.sendOverlayMessage(message);
		//?} else {
		/*client.player.displayClientMessage(message, true);
		*///?}
	}

	public static Screen getScreen(Minecraft client) {
		//? if >=26.2 {
		return client.gui.screen();
		//?} else {
		/*return client.screen;
		*///?}
	}

	public static void setScreen(Minecraft client, Screen screen) {
		//? if >=26.2 {
		client.setScreenAndShow(screen);
		//?} else {
		/*client.setScreen(screen);
		*///?}
	}

}