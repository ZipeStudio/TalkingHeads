package me.zipestudio.talkingheads.entrypoint;

//? if fabric {

import me.zipestudio.talkingheads.TalkingHeads;
import net.fabricmc.api.ModInitializer;

public class CommonEntrypoint implements ModInitializer {

	@Override
	public void onInitialize() {
		TalkingHeads.onInitialize();
	}

}

//?} elif neoforge {

/*import me.zipestudio.talkingheads.TalkingHeads;
import net.neoforged.fml.common.Mod;

@Mod(TalkingHeads.MOD_ID)
public class CommonEntrypoint {

	public CommonEntrypoint() {
		TalkingHeads.onInitialize();
	}

}

*///?} elif forge {

/*import me.zipestudio.talkingheads.TalkingHeads;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.common.Mod;

@Mod(TalkingHeads.MOD_ID)
public class CommonEntrypoint {

	public CommonEntrypoint() {
		TalkingHeads.onInitialize();
		DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> ClientEntrypoint::onInitializeClient);
	}

}

*///?}