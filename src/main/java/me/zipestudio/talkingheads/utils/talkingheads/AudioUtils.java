package me.zipestudio.talkingheads.utils.talkingheads;

import me.zipestudio.talkingheads.client.TalkingHeadsManager;

import java.util.Map;
import java.util.UUID;

public class AudioUtils {

	public static final double SILENCE = -127D;
	public static final double TALKING_THRESHOLD = -40D;
	public static final double MAX_VOLUME = 0.8D;

	private static final Map<UUID, PlayerVoiceProfile> ACTIVE_PLAYERS_MAP = TalkingHeadsManager.PLAYERS_MAP;

	public static double calculateAudioLevel(short[] samples) {

		if (samples == null || samples.length == 0) {
			return SILENCE;
		}

		double sum = 0D;
		for (short sample : samples) {
			double normalized = sample / (double) Short.MAX_VALUE;
			sum += normalized * normalized;
		}

		double rms = Math.sqrt(sum / samples.length);
		return (rms > 0D) ? Math.max(20D * Math.log10(rms), SILENCE) : SILENCE;
	}

	public static void applyHeadVolume(UUID playerUuid, double audioLevel) {

		if (!isTalking(audioLevel)) {
			PlayerVoiceProfile profile = ACTIVE_PLAYERS_MAP.get(playerUuid);
			if (profile != null) {
				profile.hear(0D);
			}
			return;
		}

		double voiceVolume = MAX_VOLUME * (1D - (Math.abs(audioLevel) / 60D));
		ACTIVE_PLAYERS_MAP.computeIfAbsent(playerUuid, PlayerVoiceProfile::new).hear(voiceVolume);
	}

	public static boolean isTalking(double audioLevel) {
		return audioLevel > TALKING_THRESHOLD;
	}

}