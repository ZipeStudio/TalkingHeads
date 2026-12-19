package me.zipestudio.talkingheads.entrypoint;

//? if fabric {

import me.zipestudio.talkingheads.client.PlasmoVoiceAddon;
import me.zipestudio.talkingheads.client.TalkingHeadsClient;
import me.zipestudio.talkingheads.client.TalkingHeadsKeybinding;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.KeyMapping;

public class ClientEntrypoint implements ClientModInitializer {

	@Override
	public void onInitializeClient() {
		TalkingHeadsClient.onInitializeClient();

		TalkingHeadsKeybinding.ALL.forEach(ClientEntrypoint::registerKey);
		ClientTickEvents.START_CLIENT_TICK.register(TalkingHeadsKeybinding::handle);

		if (TalkingHeadsClient.isModLoaded("plasmovoice")) {
			su.plo.voice.api.client.PlasmoVoiceClient.getAddonsLoader().load(new PlasmoVoiceAddon());
		}
	}

	private static void registerKey(KeyMapping key) {
		//? if >=26.1 {
		net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper.registerKeyMapping(key);
		//?} else {
		/*net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper.registerKeyBinding(key);
		*///?}
	}

}

//?} elif neoforge {

/*import me.zipestudio.talkingheads.TalkingHeads;
import me.zipestudio.talkingheads.client.TalkingHeadsClient;
import me.zipestudio.talkingheads.client.TalkingHeadsKeybinding;
import me.zipestudio.talkingheads.utils.modmenu.ModMenuIntegration;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.common.NeoForge;

@Mod(value = TalkingHeads.MOD_ID, dist = Dist.CLIENT)
public class ClientEntrypoint {

	public ClientEntrypoint(IEventBus modBus, ModContainer container) {
		TalkingHeadsClient.onInitializeClient();

		new ModMenuIntegration().register(container);

		modBus.addListener(RegisterKeyMappingsEvent.class, event -> TalkingHeadsKeybinding.ALL.forEach(event::register));
		NeoForge.EVENT_BUS.addListener(ClientTickEvent.Pre.class, event -> TalkingHeadsKeybinding.handle(Minecraft.getInstance()));

		if (TalkingHeadsClient.isModLoaded("plasmovoice")) {
			su.plo.voice.api.client.PlasmoVoiceClient.getAddonsLoader().load(new me.zipestudio.talkingheads.client.PlasmoVoiceAddon());
		}
	}

}

*///?} elif forge {

/*import me.zipestudio.talkingheads.client.TalkingHeadsClient;
import me.zipestudio.talkingheads.client.TalkingHeadsKeybinding;
import me.zipestudio.talkingheads.utils.modmenu.ModMenuIntegration;
import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

public class ClientEntrypoint {

	public static void onInitializeClient() {
		TalkingHeadsClient.onInitializeClient();

		new ModMenuIntegration().register(ModLoadingContext.get().getContainer());

		FMLJavaModLoadingContext.get().getModEventBus()
				.addListener((RegisterKeyMappingsEvent event) -> TalkingHeadsKeybinding.ALL.forEach(event::register));
		MinecraftForge.EVENT_BUS.addListener((TickEvent.ClientTickEvent event) -> {
			if (event.phase == TickEvent.Phase.START) {
				TalkingHeadsKeybinding.handle(Minecraft.getInstance());
			}
		});

		if (TalkingHeadsClient.isModLoaded("plasmovoice")) {
			su.plo.voice.api.client.PlasmoVoiceClient.getAddonsLoader().load(new me.zipestudio.talkingheads.client.PlasmoVoiceAddon());
		}
	}

}

*///?}