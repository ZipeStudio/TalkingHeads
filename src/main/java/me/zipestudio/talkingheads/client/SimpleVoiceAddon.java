package me.zipestudio.talkingheads.client;

import de.maxhenkel.voicechat.api.*;
import de.maxhenkel.voicechat.api.events.*;

import lombok.Getter;
import me.zipestudio.talkingheads.TalkingHeads;
import me.zipestudio.talkingheads.config.TalkingHeadsConfig;
import me.zipestudio.talkingheads.utils.talkingheads.AudioUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

//? if (!fabric) {
/*import de.maxhenkel.voicechat.api.ForgeVoicechatPlugin;
@ForgeVoicechatPlugin
*///?}
public class SimpleVoiceAddon implements VoicechatPlugin {

	private static final String MICROPHONE_KEY = "microphone";

	@Getter
	private static VoicechatApi voicechatApi;

	@Nullable
	private static VoicechatClientApi clientApi;

	@Override
	public String getPluginId() {
		return "vc-addon-" + TalkingHeads.MOD_ID;
	}

	@Override
	public void initialize(VoicechatApi api) {
		voicechatApi = api;
		if (api instanceof VoicechatClientApi client) {
			clientApi = client;
		}
	}

	@Nullable
	public static String inputDeviceName() {
		if (clientApi == null) {
			return null;
		}

		return clientApi.getClientConfig().getString(MICROPHONE_KEY, null);
	}

	@Override
	public void registerEvents(EventRegistration registration) {
		registration.registerEvent(ClientReceiveSoundEvent.EntitySound.class, this::onAnotherPlayerSoundEvent);
		registration.registerEvent(ClientReceiveSoundEvent.StaticSound.class, this::onAnotherPlayerSoundEvent);
		registration.registerEvent(ClientReceiveSoundEvent.LocationalSound.class, this::onAnotherPlayerSoundEvent);
		registration.registerEvent(ClientSoundEvent.class, this::onClientPlayerSoundEvent);
		registration.registerEvent(ClientVoicechatInitializationEvent.class, event -> clientApi = event.getVoicechat());
	}

	public void onAnotherPlayerSoundEvent(ClientReceiveSoundEvent event) {

		TalkingHeadsConfig config = TalkingHeadsClient.getConfig();
		if (!config.isEnableMod() || !config.isUseSimpleVoiceChat()) {
			return;
		}

		VoicechatClientApi voicechat = event.getVoicechat();
		if (voicechat.getVolumeConfig().getVolume(event.getId()) <= 0.0D) {
			return;
		}

		UUID sourceUuid = event.getId();
		double audioLevel = AudioUtils.calculateAudioLevel(event.getRawAudio());

		AudioUtils.applyHeadVolume(sourceUuid, audioLevel);
	}

	public void onClientPlayerSoundEvent(ClientSoundEvent event) {

		TalkingHeadsConfig config = TalkingHeadsClient.getConfig();
		if (!config.isEnableMod() || !config.isUseSimpleVoiceChat()) {
			return;
		}

		LocalPlayer player = Minecraft.getInstance().player;
		if (player == null) {
			return;
		}

		UUID sourceUuid = player.getUUID();
		double audioLevel = AudioUtils.calculateAudioLevel(event.getRawAudio());

		AudioUtils.applyHeadVolume(sourceUuid, audioLevel);
	}

}