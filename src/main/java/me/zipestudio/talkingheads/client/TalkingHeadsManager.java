package me.zipestudio.talkingheads.client;

import lombok.Getter;
import lombok.Setter;
import me.zipestudio.talkingheads.config.TalkingHeadsConfig;
import me.zipestudio.talkingheads.utils.talkingheads.HeadTransform;
import me.zipestudio.talkingheads.utils.talkingheads.interfaces.ResizablePlayer;
import me.zipestudio.talkingheads.utils.talkingheads.PlayerVoiceProfile;
import net.minecraft.client.model.HumanoidModel;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

//? if >=1.21.9 {
import me.zipestudio.talkingheads.utils.talkingheads.interfaces.EdgeGuardedPart;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.item.ItemStack;
//?}

@Getter
@Setter
public class TalkingHeadsManager {

	public static final Map<UUID, PlayerVoiceProfile> PLAYERS_MAP = new ConcurrentHashMap<>();

	public static final HashMap<UUID, Long> LAST_TALK_TIME = new HashMap<>();

	private static double MIN_VOICE_VALUE = 0.01;

	private static final TalkingHeadsConfig CONFIG = TalkingHeadsConfig.getInstance();

	private static final double NANOS_PER_SECOND = 1_000_000_000D;
	private static final double MAX_FRAME_SECONDS = 0.1D;
	private static final double ATTACK_SECONDS = 0.04D;
	private static final double MIN_RELEASE_SECONDS = 0.01D;
	private static final double RELEASE_SPAN = 3D;
	private static final long HOLD_NANOS = 120_000_000L;

	private static long lastDecayNanos = System.nanoTime();

	public static boolean isPlayerTalking(UUID uuid) {
		PlayerVoiceProfile profile = PLAYERS_MAP.get(uuid);
		return profile != null && profile.getPlayerVolume() > MIN_VOICE_VALUE;
	}

	public static void decrementAll() {
		long now = System.nanoTime();
		double seconds = Math.min((now - lastDecayNanos) / NANOS_PER_SECOND, MAX_FRAME_SECONDS);
		lastDecayNanos = now;

		double attack = 1D - Math.exp(-seconds / ATTACK_SECONDS);
		double release = 1D - Math.exp(-seconds * RELEASE_SPAN / Math.max(CONFIG.getFadeTime(), MIN_RELEASE_SECONDS));

		Iterator<Map.Entry<UUID, PlayerVoiceProfile>> iterator = PLAYERS_MAP.entrySet().iterator();
		while (iterator.hasNext()) {
			PlayerVoiceProfile profile = iterator.next().getValue();

			double target = now - profile.getLastHeardNanos() > HOLD_NANOS ? 0D : profile.getTargetVolume();
			double current = profile.getPlayerVolume();
			double volume = current + (target - current) * (target > current ? attack : release);

			if (target <= 0D && volume <= MIN_VOICE_VALUE) {
				iterator.remove();
			} else {
				profile.setPlayerVolume(volume);
			}
		}
	}

	public static HeadTransform transformOf(UUID uuid) {

		if (isPlayerTalking(uuid)) {
			LAST_TALK_TIME.put(uuid, System.currentTimeMillis());
		}

		PlayerVoiceProfile profile = PLAYERS_MAP.get(uuid);
		if (profile == null || profile.getPlayerVolume() <= MIN_VOICE_VALUE) {
			return HeadTransform.DEFAULT;
		}

		return CONFIG.getAnimation().transform(profile.getPlayerVolume(), CONFIG);
	}

	public static boolean shouldHideHelmet(UUID uuid) {
		if (!CONFIG.isHelmetHideWhileTalking()) {
			return false;
		}

		Long lastTalk = LAST_TALK_TIME.get(uuid);
		long delay = (long) (CONFIG.getHelmetShowDelay() * 1000);
		return isPlayerTalking(uuid) || lastTalk != null && System.currentTimeMillis() - lastTalk < delay;
	}

	//? if >=1.21.9 {
	public static void renderHead(UUID uuid, AvatarRenderState renderState) {
		((ResizablePlayer) renderState).talkingHeads$setTransform(transformOf(uuid));

		if (shouldHideHelmet(uuid)) {
			renderState.headEquipment = ItemStack.EMPTY;
		}
	}

	public static void applyTransform(HumanoidModel<?> model, HeadTransform transform) {
		((ResizablePlayer) model.head).talkingHeads$setTransform(transform);
		((ResizablePlayer) model.hat).talkingHeads$setTransform(transform.splitOnly());
		((EdgeGuardedPart) model.hat).talkingHeads$guardEdges(!transform.isDefault());
	}
	//?} else {
	/*public static void renderHead(UUID uuid, HumanoidModel<?> model) {
		applyTransform(model, transformOf(uuid));
	}

	public static void applyTransform(HumanoidModel<?> model, HeadTransform transform) {
		((ResizablePlayer) model.head).talkingHeads$setTransform(transform);
		((ResizablePlayer) model.hat).talkingHeads$setTransform(transform);
	}
	*///?}

}