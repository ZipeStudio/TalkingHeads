package me.zipestudio.talkingheads.client;

import me.zipestudio.talkingheads.TalkingHeads;
import me.zipestudio.talkingheads.client.screen.ConfigScreen;
import me.zipestudio.talkingheads.config.TalkingHeadsConfig;
import net.minecraft.client.KeyMapping;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

import java.util.List;

public class TalkingHeadsKeybinding {

	//? if >=26.3 {
	private static final InputConstants.Type KEY_TYPE = InputConstants.Type.KEYBOARD;
	//?} else {
	/*private static final InputConstants.Type KEY_TYPE = InputConstants.Type.KEYSYM;
	*///?}

	//? if >=1.21.9 {
	private static final KeyMapping.Category TALKING_HEADS_CATEGORY = KeyMapping.Category.register(TalkingHeads.id(TalkingHeads.MOD_ID));

	public static final KeyMapping MOD_TOGGLE = new KeyMapping(
			TalkingHeads.MOD_ID + ".keybinding.modToggle",
			KEY_TYPE,
			InputConstants.KEY_H,
			TALKING_HEADS_CATEGORY
	);
	public static final KeyMapping OPEN_CONFIG_SCREEN = new KeyMapping(
			TalkingHeads.MOD_ID + ".keybinding.config",
			KEY_TYPE,
			InputConstants.UNKNOWN.getValue(),
			TALKING_HEADS_CATEGORY
	);
	//?} else {
	/*public static final KeyMapping MOD_TOGGLE = new KeyMapping(
			TalkingHeads.MOD_ID + ".keybinding.modToggle",
			KEY_TYPE, InputConstants.KEY_H,
			TalkingHeads.MOD_NAME
	);
	public static final KeyMapping OPEN_CONFIG_SCREEN = new KeyMapping(
			TalkingHeads.MOD_ID + ".keybinding.config",
			KEY_TYPE, InputConstants.UNKNOWN.getValue(),
			TalkingHeads.MOD_NAME
	);
	*///?}

	public static final List<KeyMapping> ALL = List.of(MOD_TOGGLE, OPEN_CONFIG_SCREEN);

	public static void handle(Minecraft client) {
		if (client.player == null) {
			return;
		}

		while (MOD_TOGGLE.consumeClick()) {
			TalkingHeadsConfig config = TalkingHeadsClient.getConfig();
			boolean toggle = !config.isEnableMod();
			config.setEnableMod(toggle);

			TalkingHeadsClient.actionBar(client, Component.translatable(TalkingHeads.MOD_NAME)
					.append(" ")
					.append(Component.translatable(TalkingHeads.MOD_ID + ".keybinding.modToggle.actionbar." + toggle)));
		}

		while (OPEN_CONFIG_SCREEN.consumeClick()) {
			TalkingHeadsClient.setScreen(client, new ConfigScreen(TalkingHeadsClient.getScreen(client)));
		}
	}

}