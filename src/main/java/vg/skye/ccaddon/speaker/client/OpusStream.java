package vg.skye.ccaddon.speaker.client;

import com.mojang.blaze3d.audio.Channel;
import dan200.computercraft.client.sound.SpeakerInstance;
import de.maxhenkel.opus4j.OpusDecoder;
import io.netty.buffer.ByteBuf;
import net.minecraft.client.sounds.AudioStream;
import net.minecraft.client.sounds.SoundEngine;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.BufferUtils;
import vg.skye.ccaddon.SkyesPeripherals;

import javax.sound.sampled.AudioFormat;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.ShortBuffer;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.Executor;

public class OpusStream implements AudioStream
{
    public static final int SAMPLE_RATE = 48000;

    private static final AudioFormat MONO_16 = new AudioFormat( SAMPLE_RATE, 16, 1, true, false );

    private final Queue<ByteBuffer> buffers = new ArrayDeque<>( 2 );

    private final OpusDecoder decoder;

    /**
     * The {@link Channel} which this sound is playing on.
     *
     * @see SpeakerInstance#pushAudio(ByteBuf)
     */
    @Nullable
    Channel channel;

    /**
     * The underlying {@link SoundEngine} executor.
     *
     * @see SpeakerInstance#pushAudio(ByteBuf)
     * @see SoundEngine#executor
     */
    @Nullable
    Executor executor;

    OpusStream() {
        try {
            decoder = new OpusDecoder(48000, 1);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    void push( @NotNull ByteBuf input ) {
        long start = System.nanoTime();
        List<short[]> samples = new ArrayList<>();
        int totalSamples = 0;
        while (input.isReadable()) {
            int packetLength = input.readInt();

            byte[] packet = new byte[packetLength];
            input.readBytes(packetLength).readBytes(packet);

            short[] decoded = decoder.decode(packet);


            samples.add(decoded);

            totalSamples += decoded.length;
        }

        short[] output = new short[totalSamples];

        int position = 0;

        for (short[] packet : samples) {
            System.arraycopy(packet, 0, output, position, packet.length);
            position += packet.length;
        }

        ByteBuffer outputBuf = ByteBuffer.allocate(output.length * 2).order(ByteOrder.LITTLE_ENDIAN);

        ShortBuffer shortBuffer = outputBuf.asShortBuffer();
        shortBuffer.put(output);
        outputBuf.position(shortBuffer.position() * 2);

        outputBuf.flip();

        synchronized (this) {
            buffers.add(outputBuf);
        }
        long end = System.nanoTime();

        SkyesPeripherals.LOGGER.info("Decoding took {} ms", (end - start) / 1000000.0);
    }

    @NotNull
    @Override
    public AudioFormat getFormat()
    {
        return MONO_16;
    }

    @Override
    public synchronized ByteBuffer read( int capacity )
    {
        ByteBuffer result = BufferUtils.createByteBuffer( capacity );
        while( result.hasRemaining() )
        {
            ByteBuffer head = buffers.peek();
            if( head == null ) break;

            int toRead = Math.min( head.remaining(), result.remaining() );
            result.put( result.position(), head, head.position(), toRead );
            result.position( result.position() + toRead );
            head.position( head.position() + toRead );

            if( head.hasRemaining() ) break;
            buffers.remove();
        }

        result.flip();

        // This is naughty, but ensures we're not enqueuing empty buffers when the stream is exhausted.
        return result.remaining() == 0 ? null : result;
    }

    public void reallyClose() {
        decoder.close();
        buffers.clear();
    }

    @Override
    public void close() {
        buffers.clear();
    }

    public boolean isEmpty()
    {
        return buffers.isEmpty();
    }
}