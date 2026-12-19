package me.zipestudio.talkingheads.client.screen.config;

import me.zipestudio.talkingheads.utils.talkingheads.AudioUtils;

import java.util.Random;

public class VoiceSimulator {

	private static final double QUIET_LEVEL = -32D;
	private static final double LOUD_LEVEL = -6D;

	private final Random random = new Random();

	private boolean talking;
	private int ticksLeft;
	private double level = AudioUtils.SILENCE;

	public double tick() {

		if (--ticksLeft <= 0) {
			talking = !talking;
			ticksLeft = talking ? 6 + random.nextInt(25) : 3 + random.nextInt(14);
		}

		if (!talking) {
			return AudioUtils.SILENCE;
		}

		if (random.nextInt(3) == 0 || level == AudioUtils.SILENCE) {
			level = QUIET_LEVEL + random.nextDouble() * (LOUD_LEVEL - QUIET_LEVEL);
		}

		return level;
	}

	public void reset() {
		talking = false;
		ticksLeft = 0;
		level = AudioUtils.SILENCE;
	}

}