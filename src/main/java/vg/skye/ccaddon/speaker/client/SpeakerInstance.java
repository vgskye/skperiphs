package vg.skye.ccaddon.speaker.client;

import dan200.computercraft.core.util.Nullability;
import dan200.computercraft.shared.peripheral.speaker.SpeakerPosition;
import io.netty.buffer.ByteBuf;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;

/**
 * An instance of a speaker, which is either playing a {@link OpusStream} stream or a normal sound.
 */
public class SpeakerInstance
{
    private OpusStream currentStream;
    private SpeakerSound sound;

    SpeakerInstance()
    {
    }

    public synchronized void pushAudio( ByteBuf buffer )
    {
        SpeakerSound sound = this.sound;

        OpusStream stream = currentStream;
        if( stream == null ) stream = currentStream = new OpusStream();
        boolean exhausted = stream.isEmpty();
        currentStream.push( buffer );

        // If we've got nothing left in the buffer, enqueue an additional one just in case.
        if (exhausted && sound != null && sound.stream == stream && stream.channel != null && stream.executor != null) {
            var actualStream = sound.stream;
            stream.executor.execute(() -> {
                var channel = Nullability.assertNonNull(actualStream.channel);
                if (!channel.stopped()) channel.pumpBuffers(1);
            });
        }
    }

    public void playAudio( SpeakerPosition position, float volume )
    {
        var soundManager = Minecraft.getInstance().getSoundManager();

        if( sound != null && sound.stream != currentStream )
        {
            soundManager.stop( sound );
            sound = null;
        }

        if( sound != null && !soundManager.isActive( sound ) ) sound = null;

        if( sound == null && currentStream != null )
        {
            sound = new SpeakerSound(dan200.computercraft.client.sound.SpeakerInstance.DFPWM_STREAM, currentStream, position, volume, 1.0f );
            soundManager.play( sound );
        }
    }

    void setPosition( SpeakerPosition position )
    {
        if( sound != null ) sound.setPosition( position );
    }

    void stop()
    {
        if( sound != null ) Minecraft.getInstance().getSoundManager().stop( sound );

        currentStream.reallyClose();
        currentStream = null;
        sound = null;
    }
}