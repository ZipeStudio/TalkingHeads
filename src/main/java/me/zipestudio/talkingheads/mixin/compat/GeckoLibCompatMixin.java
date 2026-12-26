package me.zipestudio.talkingheads.mixin.compat;

//? if <1.21.9 {
/*import com.mojang.blaze3d.vertex.VertexConsumer;
import me.zipestudio.talkingheads.client.render.HelmetAnimation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Pseudo
@Mixin(targets = "software.bernie.geckolib.renderer.GeoArmorRenderer", remap = false)
public class GeckoLibCompatMixin {

	@ModifyVariable(method = "actuallyRender*", at = @At("HEAD"), argsOnly = true, require = 0)
	private VertexConsumer talkingHeads$followHead(VertexConsumer buffer) {
		return HelmetAnimation.wrap(buffer);
	}

}
*///?}