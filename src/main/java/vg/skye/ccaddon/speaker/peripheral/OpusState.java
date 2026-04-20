package vg.skye.ccaddon.speaker.peripheral;

import dan200.computercraft.api.lua.LuaException;
import dan200.computercraft.api.lua.LuaTable;
import dan200.computercraft.shared.util.PauseAwareTimer;
import de.maxhenkel.opus4j.OpusEncoder;
import io.netty.buffer.Unpooled;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;
import vg.skye.ccaddon.SkyesPeripherals;

import java.nio.ByteBuffer;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

import static vg.skye.ccaddon.speaker.client.OpusStream.SAMPLE_RATE;

/**
 * Internal state of the Opus encoder and the state of playback.
 */
class OpusState
{
    private static final long SECOND = TimeUnit.SECONDS.toNanos( 1 );

    /**
     * The minimum size of the client's audio buffer. Once we have less than this on the client, we should send another
     * batch of audio.
     */
    private static final long CLIENT_BUFFER = (long) (SECOND * 0.5);

    private boolean unplayed = true;
    private long clientEndTime = PauseAwareTimer.getTime();
    private float pendingVolume = 1.0f;
    private int pendingDuration;
    private ByteBuffer pendingAudio;
    private final OpusEncoder encoder;

    OpusState() {
        try {
            encoder = new OpusEncoder(48000, 1, OpusEncoder.Application.AUDIO);
            encoder.setBitrate(48000);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    synchronized boolean pushBuffer( LuaTable<?, ?> table, int size, @NotNull Optional<Double> volume ) throws LuaException
    {
        long start = System.nanoTime();
        if( pendingAudio != null ) return false;

        int numPackets = size / 960;
        FriendlyByteBuf buffer = new FriendlyByteBuf(Unpooled.buffer());

        for( int i = 0; i < numPackets; i++ )
        {
            short[] packet = new short[960];
            for( int j = 0; j < 960; j++ )
            {
                int level = table.getInt( i * 960 + j + 1 );
                if( level < -32768 || level > 32767 )
                {
                    throw new LuaException( "table item #" + (i * 8 + j) + " must be between -32768 and 32767" );
                }
                packet[j] = (short) level;
            }
            byte[] encoded = encoder.encode(packet);
            buffer.writeInt(encoded.length);
            buffer.writeBytes(encoded);
        }


        pendingAudio = buffer.nioBuffer();
        pendingDuration = size;
        pendingVolume = Mth.clamp( volume.orElse( (double) pendingVolume ).floatValue(), 0.0f, 3.0f );

        long end = System.nanoTime();

        SkyesPeripherals.LOGGER.info("Encoding took {} ms", (end - start) / 1000000.0);
        return true;
    }

    boolean shouldSendPending( long now )
    {
        return pendingAudio != null && now >= clientEndTime - CLIENT_BUFFER;
    }

    ByteBuffer pullPending( long now )
    {
        ByteBuffer audio = pendingAudio;
        pendingAudio = null;
        // Compute when we should consider sending the next packet.
        clientEndTime = Math.max( now, clientEndTime ) + (pendingDuration * SECOND / SAMPLE_RATE);
        unplayed = false;
        return audio;
    }

    boolean isPlaying()
    {
        return unplayed || clientEndTime >= PauseAwareTimer.getTime();
    }

    float getVolume()
    {
        return pendingVolume;
    }
}