package me.zipestudio.talkingheads.mixin;

import me.zipestudio.talkingheads.client.TalkingHeadsManager;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public abstract class MinecraftTickMixin {

	@Inject(
			method = "runTick",
			at = @At("HEAD")
	)
	private void onRunTick(CallbackInfo ci) {
		TalkingHeadsManager.decrementAll();
	}

}