package me.zipestudio.talkingheads.mixin;

import me.zipestudio.talkingheads.client.TalkingHeadsClient;
import me.zipestudio.talkingheads.TalkingHeads;
import me.zipestudio.talkingheads.client.screen.config.PlayerPreview;
import me.zipestudio.talkingheads.client.screen.config.PreviewCompat;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

//? if >=1.21.9 {
import com.llamalad7.mixinextras.injector.wrapoperation.*;
import net.minecraft.world.entity.player.PlayerSkin;
import net.minecraft.core.ClientAsset;
import net.minecraft.core.ClientAsset.*;
import net.minecraft.client.resources.DefaultPlayerSkin;
//?} elif >1.20.1 {
/*import com.llamalad7.mixinextras.injector.wrapoperation.*;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.client.resources.DefaultPlayerSkin;
*///?}

@Mixin(AbstractClientPlayer.class)
public abstract class AbstractClientPlayerEntityMixin {

    @Unique
    private static final Identifier CAPE_ID = Identifier.tryBuild(TalkingHeads.MOD_ID, "textures/cape/talking_heads_cape.png");

    //? if >=1.21.9 {
    @WrapOperation(at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/PlayerInfo;getSkin()Lnet/minecraft/world/entity/player/PlayerSkin;"), method = "getSkin")
    private PlayerSkin customCape(PlayerInfo instance, Operation<PlayerSkin> original) {

        PlayerSkin call = original.call(instance);
        if (!TalkingHeadsClient.hasDevCape(instance.getProfile())) {
            return call;
        }

        return new PlayerSkin(call.body(), new ResourceTexture(CAPE_ID, CAPE_ID), call.elytra(), call.model(), call.secure());
    }

    @Inject(method = "getSkin", at = @At("RETURN"), cancellable = true)
    private void previewSkin(CallbackInfoReturnable<PlayerSkin> cir) {

        Identifier skin = PlayerPreview.customSkin(this);
        if (skin == null) {
            return;
        }

        PlayerSkin base = cir.getReturnValue();
        PlayerSkin slim = DefaultPlayerSkin.get(PreviewCompat.alexSkinUuid());
        cir.setReturnValue(new PlayerSkin(new ResourceTexture(skin, skin), new ResourceTexture(CAPE_ID, CAPE_ID), base.elytra(), slim.model(), base.secure()));
    }
    //?} elif >1.20.1 {
	/*@WrapOperation(at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/PlayerInfo;getSkin()Lnet/minecraft/client/resources/PlayerSkin;"), method = "getSkin")
	private PlayerSkin customCape(PlayerInfo instance, Operation<PlayerSkin> original) {

		PlayerSkin call = original.call(instance);
		if (!TalkingHeadsClient.hasDevCape(instance.getProfile())) {
			return call;
		}

		return new PlayerSkin(call.texture(), call.textureUrl(), CAPE_ID, call.elytraTexture(), call.model(), call.secure());
	}

	@Inject(method = "getSkin", at = @At("RETURN"), cancellable = true)
	private void previewSkin(CallbackInfoReturnable<PlayerSkin> cir) {

		Identifier skin = PlayerPreview.customSkin(this);
		if (skin == null) {
			return;
		}

		PlayerSkin base = cir.getReturnValue();
		PlayerSkin slim = DefaultPlayerSkin.get(PreviewCompat.alexSkinUuid());
		cir.setReturnValue(new PlayerSkin(skin, null, CAPE_ID, base.elytraTexture(), slim.model(), base.secure()));
	}
	*///?} else {

	/*@Shadow @Nullable protected abstract PlayerInfo getPlayerInfo();

	@Inject(method = {"getCloakTextureLocation", "getElytraTextureLocation"}, at = @At("RETURN"), cancellable = true)
	private void customCape(CallbackInfoReturnable<Identifier> cir) {

		if (PlayerPreview.customSkin(this) != null) {
			cir.setReturnValue(CAPE_ID);
			return;
		}

		PlayerInfo playerListEntry = this.getPlayerInfo();
		if (playerListEntry == null) {
			return;
		}

		if (TalkingHeadsClient.hasDevCape(playerListEntry.getProfile())) {
			cir.setReturnValue(CAPE_ID);
		}

	}

	@Inject(method = "getSkinTextureLocation", at = @At("RETURN"), cancellable = true)
	private void previewSkin(CallbackInfoReturnable<Identifier> cir) {
		Identifier skin = PlayerPreview.customSkin(this);
		if (skin != null) {
			cir.setReturnValue(skin);
		}
	}

	@Inject(method = "getModelName", at = @At("RETURN"), cancellable = true)
	private void previewModel(CallbackInfoReturnable<String> cir) {
		if (PlayerPreview.customSkin(this) != null) {
			cir.setReturnValue("slim");
		}
	}
	*///?}

}