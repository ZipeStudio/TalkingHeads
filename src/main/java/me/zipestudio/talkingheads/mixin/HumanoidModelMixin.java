package me.zipestudio.talkingheads.mixin;

//? if >=1.21.9 {
import me.zipestudio.talkingheads.client.TalkingHeadsManager;
import me.zipestudio.talkingheads.utils.talkingheads.HeadTransform;
import me.zipestudio.talkingheads.utils.talkingheads.interfaces.ResizablePlayer;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HumanoidModel.class)
public class HumanoidModelMixin {

	@Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/HumanoidRenderState;)V", at = @At("HEAD"))
	private void animateArmorModel(HumanoidRenderState state, CallbackInfo ci) {
		if ((Object) this instanceof PlayerModel) {
			return;
		}

		HeadTransform transform = state instanceof ResizablePlayer player ? player.talkingHeads$getTransform() : HeadTransform.DEFAULT;
		TalkingHeadsManager.applyTransform((HumanoidModel<?>) (Object) this, transform.forHelmet());
	}

}
//?}