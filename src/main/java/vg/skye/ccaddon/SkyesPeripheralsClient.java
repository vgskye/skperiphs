package vg.skye.ccaddon;

import dan200.computercraft.fabric.events.CustomClientEvents;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.model.ModelLoadingRegistry;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.Util;
import net.minecraft.client.resources.model.ModelResourceLocation;
import vg.skye.ccaddon.speaker.client.SpeakerManager;
import vg.skye.ccaddon.speaker.net.SpeakerAudioClientMessage;
import vg.skye.ccaddon.speaker.net.SpeakerMoveClientMessage;
import vg.skye.ccaddon.speaker.net.SpeakerStopClientMessage;

import static vg.skye.ccaddon.SkyesPeripherals.id;

public class SkyesPeripheralsClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		CustomClientEvents.PLAY_STREAMING_AUDIO_EVENT.register(SpeakerManager::playStreaming);
		CustomClientEvents.CLIENT_UNLOAD_WORLD_EVENT.register(SpeakerManager::reset);

		ClientPlayNetworking.registerGlobalReceiver(id("speaker/play"), (client, handler, buf, responseSender) -> {
			buf.retain();
			Util.ioPool().execute(() -> {
				var message = new SpeakerAudioClientMessage(buf);
				message.handle();
				buf.release();
			});
        });

		ClientPlayNetworking.registerGlobalReceiver(id("speaker/move"), (client, handler, buf, responseSender) -> {
			var message = new SpeakerMoveClientMessage(buf);
			message.handle();
		});

		ClientPlayNetworking.registerGlobalReceiver(id("speaker/stop"), (client, handler, buf, responseSender) -> {
			var message = new SpeakerStopClientMessage(buf);
			message.handle();
		});

		ModelLoadingRegistry.INSTANCE.registerModelProvider((manager, out) -> {
			out.accept(new ModelResourceLocation(id("turtle_speaker_upgrade_left"), "inventory"));
			out.accept(new ModelResourceLocation(id("turtle_speaker_upgrade_right"), "inventory"));
		});
	}
}