package vg.skye.ccaddon;

import dan200.computercraft.shared.peripheral.speaker.SpeakerPosition;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.world.level.Level;
import vg.skye.ccaddon.speaker.net.SpeakerAudioClientMessage;
import vg.skye.ccaddon.speaker.net.SpeakerMoveClientMessage;
import vg.skye.ccaddon.speaker.net.SpeakerStopClientMessage;

import static vg.skye.ccaddon.SkyesPeripherals.id;

public class SkyesPeripheralsClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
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

		ModelLoadingPlugin.register(ctx -> {
			ctx.addModels(new ModelResourceLocation(id("turtle_speaker_upgrade_left"), "inventory"));
			ctx.addModels(new ModelResourceLocation(id("turtle_speaker_upgrade_right"), "inventory"));
		});
	}

	public static SpeakerPosition reifyPosition(SpeakerPosition.Message pos) {
		var minecraft = Minecraft.getInstance();
		Level level = minecraft.level;
		if (level != null && !level.dimension().location().equals(pos.level())) level = null;

		return new SpeakerPosition(
				level, pos.position(),
				level != null && pos.entity().isPresent() ? level.getEntity(pos.entity().getAsInt()) : null
		);
	}
}