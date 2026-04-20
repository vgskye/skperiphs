package vg.skye.ccaddon.speaker.net;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import vg.skye.ccaddon.Packet;
import vg.skye.ccaddon.speaker.client.SpeakerManager;

import java.util.UUID;

import static vg.skye.ccaddon.SkyesPeripherals.id;

public class SpeakerStopClientMessage implements Packet {
    private final UUID source;

    public SpeakerStopClientMessage( UUID source )
    {
        this.source = source;
    }

    public SpeakerStopClientMessage( FriendlyByteBuf buf )
    {
        source = buf.readUUID();
    }

    public void write(FriendlyByteBuf buf)
    {
        buf.writeUUID( source );
    }

    public void handle()
    {
        SpeakerManager.stopSound( source );
    }

    @Override
    public ResourceLocation getId() {
        return id("speaker/stop");
    }
}