package vg.skye.ccaddon.speaker.client;

import com.mojang.blaze3d.audio.Channel;
import dan200.computercraft.shared.peripheral.speaker.SpeakerPosition;
import net.minecraft.client.resources.sounds.AbstractSoundInstance;
import net.minecraft.client.resources.sounds.TickableSoundInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;

import java.util.concurrent.Executor;

public class SpeakerSound extends AbstractSoundInstance implements TickableSoundInstance
{
    Channel channel;
    Executor executor;
    OpusStream stream;

    private Entity entity;

    private boolean stopped = false;

    SpeakerSound(ResourceLocation sound, OpusStream stream, SpeakerPosition position, float volume, float pitch )
    {
        super( sound, SoundSource.RECORDS, RandomSource.create() );
        setPosition( position );
        this.stream = stream;
        this.volume = volume;
        this.pitch = pitch;
        attenuation = Attenuation.LINEAR;
    }

    void setPosition( SpeakerPosition position )
    {
        x = position.position().x;
        y = position.position().y;
        z = position.position().z;
        entity = position.entity();
    }

    @Override
    public boolean isStopped()
    {
        return stopped;
    }

    @Override
    public void tick()
    {
        if( entity == null ) return;
        if( !entity.isAlive() )
        {
            stopped = true;
            looping = false;
        }
        else
        {
            x = entity.getX();
            y = entity.getY();
            z = entity.getZ();
        }
    }
}