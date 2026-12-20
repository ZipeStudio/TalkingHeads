package me.zipestudio.talkingheads.client.screen.config;

import com.mojang.authlib.GameProfile;
import me.zipestudio.talkingheads.TalkingHeads;
import me.zipestudio.talkingheads.client.TalkingHeadsClient;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.Nullable;

//? if >=1.21.9 {
import net.minecraft.core.ClientAsset;
import net.minecraft.world.entity.player.PlayerModelType;
import net.minecraft.world.entity.player.PlayerSkin;
//?} elif >=1.21 {
/*import net.minecraft.client.resources.PlayerSkin;
*///?} else {
/*import com.mojang.authlib.minecraft.MinecraftProfileTexture;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.core.UUIDUtil;

import java.util.Map;
*///?}

public record PreviewSkin(Identifier texture, @Nullable Identifier cape, boolean slim) {

	public static final PreviewSkin STEVE =
			new PreviewSkin(Identifier.tryBuild("minecraft", "textures/entity/player/wide/steve.png"), null, false);
	public static final PreviewSkin MASCOT =
			new PreviewSkin(TalkingHeads.id("textures/skin/mascot.png"), TalkingHeadsClient.CAPE_ID, true);

	//? if >=1.21 {
	public static PreviewSkin own(Minecraft minecraft) {
		if (minecraft.player != null) {
			return of(minecraft.player.getSkin());
		}

		GameProfile profile = minecraft.getGameProfile();
		//? if >=1.21.9 {
		PreviewSkin skin = of(minecraft.getSkinManager().createLookup(profile, false).get());
		//?} else {
		/*PreviewSkin skin = of(minecraft.getSkinManager().getInsecureSkin(profile));
		*///?}
		return skin.withDevCape(profile);
	}

	private static PreviewSkin of(PlayerSkin skin) {
		//? if >=1.21.9 {
		ClientAsset.Texture cape = skin.cape();
		return new PreviewSkin(skin.body().texturePath(), cape == null ? null : cape.texturePath(), skin.model() == PlayerModelType.SLIM);
		//?} else {
		/*return new PreviewSkin(skin.texture(), skin.capeTexture(), skin.model() == PlayerSkin.Model.SLIM);
		*///?}
	}
	//?} else {
	/*public static PreviewSkin own(Minecraft minecraft) {
		LocalPlayer player = minecraft.player;
		if (player != null) {
			return new PreviewSkin(player.getSkinTextureLocation(), player.getCloakTextureLocation(), player.getModelName().equals("slim"));
		}

		GameProfile profile = minecraft.getUser().getGameProfile();
		profile.getProperties().putAll(minecraft.getProfileProperties());

		Map<MinecraftProfileTexture.Type, MinecraftProfileTexture> textures = minecraft.getSkinManager().getInsecureSkinInformation(profile);
		MinecraftProfileTexture skin = textures.get(MinecraftProfileTexture.Type.SKIN);
		MinecraftProfileTexture cape = textures.get(MinecraftProfileTexture.Type.CAPE);

		String model = skin == null ? DefaultPlayerSkin.getSkinModelName(UUIDUtil.getOrCreatePlayerUUID(profile)) : skin.getMetadata("model");
		Identifier capeTexture = cape == null ? null : minecraft.getSkinManager().registerTexture(cape, MinecraftProfileTexture.Type.CAPE);
		return new PreviewSkin(minecraft.getSkinManager().getInsecureSkinLocation(profile), capeTexture, "slim".equals(model)).withDevCape(profile);
	}
	*///?}

	private PreviewSkin withDevCape(GameProfile profile) {
		return TalkingHeadsClient.hasDevCape(profile) ? new PreviewSkin(texture, TalkingHeadsClient.CAPE_ID, slim) : this;
	}

	//? if >=1.21.9 {
	public PlayerSkin toPlayerSkin() {
		ClientAsset.Texture capeTexture = cape == null ? null : new ClientAsset.ResourceTexture(cape, cape);
		return PlayerSkin.insecure(new ClientAsset.ResourceTexture(texture, texture), capeTexture, null,
				slim ? PlayerModelType.SLIM : PlayerModelType.WIDE);
	}
	//?}

}