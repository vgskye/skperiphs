package vg.skye.ccaddon.speaker.net;

import dan200.computercraft.shared.peripheral.speaker.SpeakerPosition;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.resources.ResourceLocation;
import vg.skye.ccaddon.Packet;
import vg.skye.ccaddon.SkyesPeripheralsClient;
import vg.skye.ccaddon.speaker.client.SpeakerManager;

import java.util.UUID;

import static vg.skye.ccaddon.SkyesPeripherals.id;

/**
 * Starts a sound on the client.
 *
 * Used by speakers to play sounds.
 */
public class SpeakerMoveClientMessage implements Packet {
    private final UUID source;
    private final SpeakerPosition.Message pos;

    public SpeakerMoveClientMessage( UUID source, SpeakerPosition pos ) {
        this.source = source;
        this.pos = pos.asMessage();
    }

    public SpeakerMoveClientMessage( FriendlyByteBuf buf ) {
        source = buf.readUUID();
        pos = SpeakerPosition.Message.read( buf );
    }

    public void write(FriendlyByteBuf buf) {
        buf.writeUUID(source);
        pos.write(buf);
    }

    public void handle() {
        SpeakerManager.moveSound( source, SkyesPeripheralsClient.reifyPosition(pos) );
    }

    @Override
    public ResourceLocation getId() {
        return id("speaker/move");
    }
}