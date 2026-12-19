package me.zipestudio.talkingheads.client.screen.config;

import com.mojang.authlib.GameProfile;
import me.zipestudio.talkingheads.TalkingHeads;
import me.zipestudio.talkingheads.utils.EnumWithText;
import me.zipestudio.talkingheads.utils.talkingheads.AudioUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.PlayerModelPart;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.UUID;

public class PlayerPreview {

	private static final float ZOOM_MIN = 0.5F;
	private static final float ZOOM_MAX = 2.5F;
	private static final float ZOOM_STEP = 0.1F;
	private static final float PITCH_LIMIT = 30.0F;
	private static final float DEFAULT_YAW = 200.0F;
	private static final float FOCUS_HEIGHT = 1.55F;
	private static final float SHOWN_HEIGHT = 1.1F;
	private static final float SHOWN_WIDTH = 1.1F;
	private static final long MS_PER_TICK = 50L;
	private static final double SHOWCASE_LEVEL = -10D;
	private static final UUID PREVIEW_UUID = UUID.nameUUIDFromBytes("talkingheads:preview".getBytes(StandardCharsets.UTF_8));
	private static final Identifier MASCOT_SKIN = TalkingHeads.id("textures/skin/mascot.png");

	private static Subject subject = Subject.YOU;

	@Nullable
	private static RemotePlayer dummy;

	private final Minecraft minecraft;
	private final MicrophoneMonitor microphone = new MicrophoneMonitor();
	private final VoiceSimulator simulator = new VoiceSimulator();
	private final long bornAt = System.currentTimeMillis();

	private float yaw = DEFAULT_YAW;
	private float pitch;
	private float zoom = 1.0F;
	private boolean simulating;

	public PlayerPreview(Minecraft minecraft) {
		this.minecraft = minecraft;
	}

	public enum Subject implements EnumWithText {

		YOU,
		STEVE,
		MASCOT;

		@Override
		public Component getText() {
			return TalkingHeads.text("config.preview.subject." + name().toLowerCase(Locale.ROOT));
		}

	}

	public static Subject subject() {
		return subject;
	}

	public void setSubject(Subject value) {
		subject = value;
		dummy = null;
	}

	@Nullable
	public static Identifier customSkin(Object player) {
		if (player != dummy || subject != Subject.MASCOT) {
			return null;
		}

		if (Minecraft.getInstance().getResourceManager().getResource(MASCOT_SKIN).isEmpty()) {
			return null;
		}

		return MASCOT_SKIN;
	}

	public boolean unavailable() {
		return minecraft.level == null || minecraft.player == null;
	}

	public boolean isListening() {
		return microphone.isOpen();
	}

	public boolean toggleMicrophone() {
		if (microphone.isOpen()) {
			microphone.close();
			return true;
		}

		if (!microphone.open()) {
			return false;
		}

		simulating = false;
		return true;
	}

	public boolean isSimulating() {
		return simulating;
	}

	public void toggleSimulation() {
		simulating = !simulating;
		simulator.reset();
		if (simulating) {
			microphone.close();
		}
	}

	public void tick() {
		if (unavailable()) {
			return;
		}

		double level = AudioUtils.SILENCE;
		if (microphone.isOpen()) {
			level = microphone.poll();
		} else if (simulating) {
			level = simulator.tick();
		}

		AudioUtils.applyHeadVolume(animationUuid(), level);
	}

	public void showcase() {
		if (unavailable()) {
			return;
		}

		AudioUtils.applyHeadVolume(animationUuid(), SHOWCASE_LEVEL);
	}

	public void close() {
		microphone.close();
		dummy = null;
	}

	public void resetCamera() {
		yaw = DEFAULT_YAW;
		pitch = 0.0F;
		zoom = 1.0F;
	}

	public void zoom(double amount) {
		zoom = Math.clamp(zoom + (float) Math.signum(amount) * ZOOM_STEP, ZOOM_MIN, ZOOM_MAX);
	}

	public void rotate(double dragX, double dragY) {
		yaw -= (float) dragX;
		pitch = Math.clamp(pitch - (float) dragY, -PITCH_LIMIT, PITCH_LIMIT);
	}

	private static UUID animationUuid() {
		return subject == Subject.STEVE ? PreviewCompat.steveSkinUuid() : PREVIEW_UUID;
	}

	private UUID subjectUuid() {
		return switch (subject) {
			case YOU -> minecraft.player.getUUID();
			case STEVE -> PreviewCompat.steveSkinUuid();
			case MASCOT -> PREVIEW_UUID;
		};
	}

	@Nullable
	private RemotePlayer dummyPlayer() {
		if (dummy != null || unavailable()) {
			return dummy;
		}

		GameProfile profile = switch (subject) {
			case YOU -> minecraft.player.getGameProfile();
			case STEVE -> new GameProfile(subjectUuid(), "Steve");
			case MASCOT -> new GameProfile(subjectUuid(), "Mascot");
		};

		dummy = new PreviewDummy(minecraft.level, profile);
		dummy.setId(minecraft.player.getId());
		dummy.setCustomNameVisible(false);
		PreviewCompat.hideNameTag(dummy, minecraft.player);
		PreviewCompat.seedCape(dummy);

		return dummy;
	}

	public void render(ConfigPainter painter, int left, int top, int right, int bottom) {

		RemotePlayer entity = dummyPlayer();
		if (entity == null) {
			return;
		}

		int boxWidth = right - left;
		int boxHeight = bottom - top;
		float scale = Math.min(boxHeight / SHOWN_HEIGHT, boxWidth / SHOWN_WIDTH) * zoom;

		long age = System.currentTimeMillis() - bornAt;
		entity.tickCount = (int) (age / MS_PER_TICK);
		float partialTick = (age % MS_PER_TICK) / (float) MS_PER_TICK;
		entity.setOnGround(true);

		entity.yBodyRot = yaw;
		entity.yBodyRotO = yaw;
		entity.setYRot(yaw);
		entity.setXRot(0.0F);
		entity.yHeadRot = yaw;
		entity.yHeadRotO = yaw;
		entity.setOldPosAndRot();

		Quaternionf camera = new Quaternionf().rotateX(pitch * ((float) Math.PI / 180.0F));
		Quaternionf pose = new Quaternionf().rotateZ((float) Math.PI).mul(camera);
		Vector3f translate = new Vector3f(0.0F, FOCUS_HEIGHT, 0.0F);

		painter.entity(entity, partialTick, scale, translate, pose, camera, left, top, right, bottom);
	}

	private class PreviewDummy extends RemotePlayer {

		private PreviewDummy(ClientLevel level, GameProfile profile) {
			super(level, profile);
		}

		@Override
		public boolean isModelPartShown(PlayerModelPart part) {
			if (subject != Subject.YOU) {
				return true;
			}

			if (minecraft.player != null) {
				return minecraft.player.isModelPartShown(part);
			}

			return super.isModelPartShown(part);
		}

		@Override
		public UUID getUUID() {
			return animationUuid();
		}

		@Override
		@Nullable
		protected PlayerInfo getPlayerInfo() {
			if (subject != Subject.YOU || minecraft.player == null || minecraft.getConnection() == null) {
				return null;
			}

			return minecraft.getConnection().getPlayerInfo(minecraft.player.getUUID());
		}

		@Override
		public boolean isSpectator() {
			return false;
		}

	}

}