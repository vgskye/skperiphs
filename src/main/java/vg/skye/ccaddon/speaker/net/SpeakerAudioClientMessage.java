package vg.skye.ccaddon.speaker.net;

import dan200.computercraft.shared.peripheral.speaker.SpeakerPosition;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.resources.ResourceLocation;
import vg.skye.ccaddon.Packet;
import vg.skye.ccaddon.SkyesPeripheralsClient;
import vg.skye.ccaddon.speaker.client.SpeakerManager;

import java.nio.ByteBuffer;
import java.util.UUID;

import static vg.skye.ccaddon.SkyesPeripherals.id;

/**
 * Starts a sound on the client.
 *
 * Used by speakers to play sounds.
 *
 * @see dan200.computercraft.shared.peripheral.speaker.SpeakerBlockEntity
 */
public class SpeakerAudioClientMessage implements Packet {
    private final UUID source;
    private final SpeakerPosition.Message pos;
    private final ByteBuffer content;
    private final float volume;

    public SpeakerAudioClientMessage(UUID source, SpeakerPosition pos, float volume, ByteBuffer content) {
        this.source = source;
        this.pos = pos.asMessage();
        this.content = content;
        this.volume = volume;
    }

    public SpeakerAudioClientMessage(FriendlyByteBuf buf) {
        source = buf.readUUID();
        pos = SpeakerPosition.Message.read( buf );
        volume = buf.readFloat();

        SpeakerManager.getSound( source ).pushAudio( buf );
        content = null;
    }

    public void write(FriendlyByteBuf buf) {
        buf.writeUUID( source );
        pos.write( buf );
        buf.writeFloat( volume );
        buf.writeBytes( content.duplicate() );
    }

    public void handle() {
        SpeakerManager.getSound(source).playAudio(SkyesPeripheralsClient.reifyPosition(pos), volume);
    }

    @Override
    public ResourceLocation getId() {
        return id("speaker/play");
    }
}