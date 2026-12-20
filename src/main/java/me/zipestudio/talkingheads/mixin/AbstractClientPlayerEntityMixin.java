package me.zipestudio.talkingheads.mixin;

import me.zipestudio.talkingheads.client.TalkingHeadsClient;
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
//?} elif >1.20.1 {
/*import com.llamalad7.mixinextras.injector.wrapoperation.*;
import net.minecraft.client.resources.PlayerSkin;
*///?}

@Mixin(AbstractClientPlayer.class)
public abstract class AbstractClientPlayerEntityMixin {

	//? if >=1.21.9 {
	@WrapOperation(at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/PlayerInfo;getSkin()Lnet/minecraft/world/entity/player/PlayerSkin;"), method = "getSkin")
	private PlayerSkin customCape(PlayerInfo instance, Operation<PlayerSkin> original) {

		PlayerSkin call = original.call(instance);
		if (!TalkingHeadsClient.hasDevCape(instance.getProfile())) {
			return call;
		}

		return new PlayerSkin(call.body(), new ResourceTexture(TalkingHeadsClient.CAPE_ID, TalkingHeadsClient.CAPE_ID), call.elytra(), call.model(), call.secure());
	}
	//?} elif >1.20.1 {
	/*@WrapOperation(at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/PlayerInfo;getSkin()Lnet/minecraft/client/resources/PlayerSkin;"), method = "getSkin")
	private PlayerSkin customCape(PlayerInfo instance, Operation<PlayerSkin> original) {

		PlayerSkin call = original.call(instance);
		if (!TalkingHeadsClient.hasDevCape(instance.getProfile())) {
			return call;
		}

		return new PlayerSkin(call.texture(), call.textureUrl(), TalkingHeadsClient.CAPE_ID, call.elytraTexture(), call.model(), call.secure());
	}
	*///?} else {

	/*@Shadow @Nullable protected abstract PlayerInfo getPlayerInfo();

	@Inject(method = {"getCloakTextureLocation", "getElytraTextureLocation"}, at = @At("RETURN"), cancellable = true)
	private void customCape(CallbackInfoReturnable<Identifier> cir) {

		PlayerInfo playerListEntry = this.getPlayerInfo();
		if (playerListEntry == null) {
			return;
		}

		if (TalkingHeadsClient.hasDevCape(playerListEntry.getProfile())) {
			cir.setReturnValue(TalkingHeadsClient.CAPE_ID);
		}

	}
	*///?}

}