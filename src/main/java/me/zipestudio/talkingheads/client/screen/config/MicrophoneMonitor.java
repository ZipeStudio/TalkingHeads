package me.zipestudio.talkingheads.client.screen.config;

import me.zipestudio.talkingheads.client.PlasmoVoiceAddon;
import me.zipestudio.talkingheads.client.SimpleVoiceAddon;
import me.zipestudio.talkingheads.client.TalkingHeadsClient;
import me.zipestudio.talkingheads.config.TalkingHeadsConfig;
import me.zipestudio.talkingheads.utils.talkingheads.AudioUtils;
import org.lwjgl.openal.AL10;
import org.lwjgl.openal.ALC10;
import org.lwjgl.openal.ALC11;
import org.jetbrains.annotations.Nullable;

public class MicrophoneMonitor {

	private static final int SAMPLE_RATE = 48000;
	private static final int BUFFER_SAMPLES = SAMPLE_RATE / 2;
	private static final String PLASMO_VOICE_ID = "plasmovoice";
	private static final String SIMPLE_VOICE_CHAT_ID = "voicechat";

	private final short[] samples = new short[BUFFER_SAMPLES];
	private long device;

	public boolean isOpen() {
		return device != 0L;
	}

	public boolean open() {
		if (isOpen()) {
			return true;
		}

		String preferred = voiceModDevice();
		if (preferred != null && !preferred.isBlank()) {
			device = openDevice(preferred);
		}

		if (!isOpen()) {
			device = openDevice(null);
		}

		if (!isOpen()) {
			return false;
		}

		ALC11.alcCaptureStart(device);
		return true;
	}

	private static long openDevice(@Nullable String name) {
		try {
			return ALC11.alcCaptureOpenDevice(name, SAMPLE_RATE, AL10.AL_FORMAT_MONO16, BUFFER_SAMPLES);
		} catch (Throwable throwable) {
			TalkingHeadsClient.LOGGER.warn("Failed to open microphone {}", name == null ? "(default)" : name, throwable);
			return 0L;
		}
	}

	@Nullable
	private static String voiceModDevice() {
		TalkingHeadsConfig config = TalkingHeadsClient.getConfig();

		try {
			if (config.isUsePlasmoVoice() && TalkingHeadsClient.isModLoaded(PLASMO_VOICE_ID)) {
				String name = PlasmoVoiceAddon.inputDeviceName();
				if (name != null && !name.isBlank()) {
					return name;
				}
			}

			if (config.isUseSimpleVoiceChat() && TalkingHeadsClient.isModLoaded(SIMPLE_VOICE_CHAT_ID)) {
				return SimpleVoiceAddon.inputDeviceName();
			}
		} catch (Throwable throwable) {
			TalkingHeadsClient.LOGGER.warn("Failed to read the voice mod microphone", throwable);
		}

		return null;
	}

	public void close() {
		if (!isOpen()) {
			return;
		}

		ALC11.alcCaptureStop(device);
		ALC11.alcCaptureCloseDevice(device);
		device = 0L;
	}

	public double poll() {
		if (!isOpen()) {
			return AudioUtils.SILENCE;
		}

		int available = Math.min(ALC10.alcGetInteger(device, ALC11.ALC_CAPTURE_SAMPLES), BUFFER_SAMPLES);
		if (available <= 0) {
			return AudioUtils.SILENCE;
		}

		ALC11.alcCaptureSamples(device, samples, available);

		short[] captured = new short[available];
		System.arraycopy(samples, 0, captured, 0, available);
		return AudioUtils.calculateAudioLevel(captured);
	}

}