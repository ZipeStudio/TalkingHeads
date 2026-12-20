package me.zipestudio.talkingheads.client.screen.config;

import me.zipestudio.talkingheads.TalkingHeads;
import me.zipestudio.talkingheads.client.TalkingHeadsManager;
import me.zipestudio.talkingheads.utils.EnumWithText;
import me.zipestudio.talkingheads.utils.talkingheads.AudioUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.PlayerModelPart;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.UUID;

//? if >=1.21.9 {
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
//?} else {
/*import net.minecraft.client.model.AnimationUtils;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.player.AbstractClientPlayer;
*///?}

public class PlayerPreview {

	private static final float ZOOM_MIN = 0.5F;
	private static final float ZOOM_MAX = 2.5F;
	private static final float ZOOM_STEP = 0.1F;
	private static final float PITCH_LIMIT = 30.0F;
	private static final float DEFAULT_YAW = 200.0F;
	private static final float FOCUS_HEIGHT = 1.55F;
	private static final float SHOWN_HEIGHT = 1.1F;
	private static final float SHOWN_WIDTH = 1.1F;
	private static final float MS_PER_TICK = 50.0F;
	private static final double SHOWCASE_LEVEL = -10D;
	private static final UUID PREVIEW_UUID = UUID.nameUUIDFromBytes("talkingheads:preview".getBytes(StandardCharsets.UTF_8));

	private static Subject subject = Subject.YOU;

	private final Minecraft minecraft;
	private final MicrophoneMonitor microphone = new MicrophoneMonitor();
	private final VoiceSimulator simulator = new VoiceSimulator();
	private final long bornAt = System.currentTimeMillis();

	private float yaw = DEFAULT_YAW;
	private float pitch;
	private float zoom = 1.0F;
	private boolean simulating;

	//? if <1.21.9 {
	/*private PlayerModel<AbstractClientPlayer> model;
	private boolean slimModel;
	*///?}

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

	public void stopMicrophone() {
		microphone.close();
	}

	public void stopSimulation() {
		simulating = false;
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
		double level = AudioUtils.SILENCE;
		if (microphone.isOpen()) {
			level = microphone.poll();
		} else if (simulating) {
			level = simulator.tick();
		}

		AudioUtils.applyHeadVolume(PREVIEW_UUID, level);
	}

	public void showcase() {
		AudioUtils.applyHeadVolume(PREVIEW_UUID, SHOWCASE_LEVEL);
	}

	public void close() {
		microphone.close();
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

	private PreviewSkin skin() {
		return switch (subject) {
			case YOU -> PreviewSkin.own(minecraft);
			case STEVE -> PreviewSkin.STEVE;
			case MASCOT -> PreviewSkin.MASCOT;
		};
	}

	private boolean isShown(PlayerModelPart part) {
		return subject != Subject.YOU || minecraft.options.isModelPartEnabled(part);
	}

	public void render(ConfigPainter painter, int left, int top, int right, int bottom) {

		float scale = Math.min((bottom - top) / SHOWN_HEIGHT, (right - left) / SHOWN_WIDTH) * zoom;
		float age = (System.currentTimeMillis() - bornAt) / MS_PER_TICK;

		Quaternionf camera = new Quaternionf().rotateX(pitch * ((float) Math.PI / 180.0F));
		Quaternionf pose = new Quaternionf().rotateZ((float) Math.PI).mul(camera);
		Vector3f translate = new Vector3f(0.0F, FOCUS_HEIGHT, 0.0F);

		//? if >=1.21.9 {
		painter.player(createState(age), scale, translate, pose, camera, left, top, right, bottom);
		//?} else {
		/*PreviewSkin skin = skin();
		preparePlayerModel(skin.slim(), age);
		painter.player(model, skin, isShown(PlayerModelPart.CAPE), yaw, scale, translate, pose, left, top, right, bottom);
		*///?}
	}

	//? if >=1.21.9 {
	private AvatarRenderState createState(float age) {

		AvatarRenderState state = new AvatarRenderState();
		//? if >=26.2 {
		state.entityType = net.minecraft.world.entity.EntityTypes.PLAYER;
		//?} else {
		/*state.entityType = net.minecraft.world.entity.EntityType.PLAYER;
		*///?}
		state.skin = skin().toPlayerSkin();
		state.ageInTicks = age;
		state.bodyRot = yaw;

		state.showHat = isShown(PlayerModelPart.HAT);
		state.showJacket = isShown(PlayerModelPart.JACKET);
		state.showLeftSleeve = isShown(PlayerModelPart.LEFT_SLEEVE);
		state.showRightSleeve = isShown(PlayerModelPart.RIGHT_SLEEVE);
		state.showLeftPants = isShown(PlayerModelPart.LEFT_PANTS_LEG);
		state.showRightPants = isShown(PlayerModelPart.RIGHT_PANTS_LEG);
		state.showCape = isShown(PlayerModelPart.CAPE);

		TalkingHeadsManager.renderHead(PREVIEW_UUID, state);
		return state;
	}
	//?} else {
	/*private void preparePlayerModel(boolean slim, float age) {

		if (model == null || slimModel != slim) {
			model = new PlayerModel<>(minecraft.getEntityModels().bakeLayer(slim ? ModelLayers.PLAYER_SLIM : ModelLayers.PLAYER), slim);
			model.young = false;
			slimModel = slim;
		}

		model.rightArm.resetPose();
		model.leftArm.resetPose();
		AnimationUtils.bobArms(model.rightArm, model.leftArm, age);
		model.rightSleeve.copyFrom(model.rightArm);
		model.leftSleeve.copyFrom(model.leftArm);

		model.hat.visible = isShown(PlayerModelPart.HAT);
		model.jacket.visible = isShown(PlayerModelPart.JACKET);
		model.leftSleeve.visible = isShown(PlayerModelPart.LEFT_SLEEVE);
		model.rightSleeve.visible = isShown(PlayerModelPart.RIGHT_SLEEVE);
		model.leftPants.visible = isShown(PlayerModelPart.LEFT_PANTS_LEG);
		model.rightPants.visible = isShown(PlayerModelPart.RIGHT_PANTS_LEG);

		TalkingHeadsManager.renderHead(PREVIEW_UUID, model);
	}
	*///?}

}