package me.zipestudio.talkingheads.utils.talkingheads;

import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter @Setter
public class PlayerVoiceProfile {

	private volatile double playerVolume;
	private volatile double targetVolume;
	private volatile long lastHeardNanos;
	private UUID playerUuid;

	public PlayerVoiceProfile(UUID uuid) {
		setPlayerUuid(uuid);
	}

	public void hear(double volume) {
		targetVolume = volume;
		lastHeardNanos = System.nanoTime();
	}

}