package me.zipestudio.talkingheads.client.screen.config;

import net.minecraft.client.player.RemotePlayer;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.world.entity.player.Player;
//? if >=1.21.9 {
import net.minecraft.world.phys.Vec3;
//?}

import java.util.UUID;

public class PreviewCompat {

	private static final double NAME_TAG_RANGE = 64.0;

	private static UUID steveUuid;
	private static UUID alexUuid;

	public static void hideNameTag(RemotePlayer dummy, Player real) {
		//? if <1.21.9 {
		/*dummy.setPos(real.getX() + NAME_TAG_RANGE * 2.0, real.getY(), real.getZ());
		*///?}
	}

	public static void seedCape(RemotePlayer dummy) {
		dummy.setOldPosAndRot();

		//? if >=1.21.9 {
		Vec3 position = dummy.position();
		dummy.avatarState().tick(position, Vec3.ZERO);
		dummy.avatarState().tick(position, Vec3.ZERO);
		//?} else {
		/*dummy.xCloak = dummy.xCloakO = dummy.getX();
		dummy.yCloak = dummy.yCloakO = dummy.getY();
		dummy.zCloak = dummy.zCloakO = dummy.getZ();
		*///?}
	}

	private static String skinPath(UUID candidate) {
		//? if >=1.21.9 {
		return DefaultPlayerSkin.get(candidate).body().texturePath().toString();
		//?} else if >=1.21 {
		/*return DefaultPlayerSkin.get(candidate).texture().toString();
		*///?} else {
		/*return DefaultPlayerSkin.getDefaultSkin(candidate).toString();
		*///?}
	}

	public static UUID steveSkinUuid() {
		if (steveUuid == null) {
			steveUuid = findSkin("wide/steve");
		}
		return steveUuid;
	}

	public static UUID alexSkinUuid() {
		if (alexUuid == null) {
			alexUuid = findSkin("slim/alex");
		}
		return alexUuid;
	}

	private static UUID findSkin(String path) {
		for (int index = 0; index < 512; index++) {
			UUID candidate = new UUID(0L, index);
			if (skinPath(candidate).contains(path)) {
				return candidate;
			}
		}

		return new UUID(0L, 0L);
	}

}