package me.zipestudio.talkingheads.mixin.state;

//? if >=1.21.9 {
import me.zipestudio.talkingheads.utils.talkingheads.HeadTransform;
import me.zipestudio.talkingheads.utils.talkingheads.interfaces.PlayerRenderStateWithParent;
import me.zipestudio.talkingheads.utils.talkingheads.interfaces.ResizablePlayer;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

import net.minecraft.client.renderer.entity.state.AvatarRenderState;

@Mixin(AvatarRenderState.class)
public class AvatarRenderStateMixin implements PlayerRenderStateWithParent, ResizablePlayer {

	@Unique
	private HeadTransform transform = HeadTransform.DEFAULT;

	@Unique
	private Player talkingheads$entity;

	@Override
	public void talkingHeads$setTransform(HeadTransform transform) {
		this.transform = transform;
	}

	@Override
	public HeadTransform talkingHeads$getTransform() {
		return transform;
	}

	@Override
	public void talkingheads$setEntity(Player entity) {
		if (entity == null) {
			return;
		}
		talkingheads$entity = entity;
	}

	@Override
	public Player talkingheads$getEntity() {
		return talkingheads$entity;
	}

}
//?}