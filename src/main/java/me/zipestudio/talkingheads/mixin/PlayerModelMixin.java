package me.zipestudio.talkingheads.mixin;

//? if >=1.21.9 {
import me.zipestudio.talkingheads.utils.talkingheads.HeadTransform;
import me.zipestudio.talkingheads.utils.talkingheads.interfaces.EdgeGuardedPart;
import me.zipestudio.talkingheads.utils.talkingheads.interfaces.ResizablePlayer;
import net.minecraft.client.model.HumanoidModel;

import net.minecraft.client.model.geom.ModelPart;

import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.model.player.PlayerModel;

@Mixin(PlayerModel.class)
public class PlayerModelMixin extends HumanoidModel<@NotNull AvatarRenderState> {

	public PlayerModelMixin(ModelPart modelPart) {
		super(modelPart);
	}

	@Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;)V",
			at = @At("HEAD"))
	private void saveScaleToModel(AvatarRenderState state, CallbackInfo ci) {
		HeadTransform transform = ((ResizablePlayer) state).talkingHeads$getTransform();
		((ResizablePlayer) head).talkingHeads$setTransform(transform);
		((ResizablePlayer) hat).talkingHeads$setTransform(transform.splitOnly());
		((EdgeGuardedPart) hat).talkingHeads$guardEdges(!transform.isDefault());
	}

}
//?}