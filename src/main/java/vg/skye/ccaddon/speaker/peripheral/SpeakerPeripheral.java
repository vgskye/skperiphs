package vg.skye.ccaddon.speaker.peripheral;

import dan200.computercraft.api.lua.ILuaContext;
import dan200.computercraft.api.lua.LuaException;
import dan200.computercraft.api.lua.LuaFunction;
import dan200.computercraft.api.lua.LuaTable;
import dan200.computercraft.api.peripheral.IComputerAccess;
import dan200.computercraft.api.peripheral.IPeripheral;
import dan200.computercraft.core.util.Nullability;
import dan200.computercraft.shared.peripheral.speaker.SpeakerPosition;
import dan200.computercraft.shared.util.PauseAwareTimer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import vg.skye.ccaddon.SkyesPeripherals;
import vg.skye.ccaddon.speaker.net.SpeakerAudioClientMessage;
import vg.skye.ccaddon.speaker.net.SpeakerMoveClientMessage;
import vg.skye.ccaddon.speaker.net.SpeakerStopClientMessage;

import java.util.*;

import static dan200.computercraft.api.lua.LuaValues.checkFinite;

/**
 * The advanced speaker peirpheral allows your computer to play high-fidelity audio.
 */
public abstract class SpeakerPeripheral implements IPeripheral
{

    private final UUID source = UUID.randomUUID();
    private final Set<IComputerAccess> computers = new HashSet<>();

    private long clock = 0;
    private long lastPositionTime;
    private SpeakerPosition lastPosition;

    private final Object lock = new Object();
    private boolean shouldStop;
    private OpusState opusState;

    public void update()
    {
        clock++;

        SpeakerPosition position = getPosition();
        Level level = position.level();
        Vec3 pos = position.position();
        if( level == null ) return;
        var server = Nullability.assertNonNull(level.getServer());

        // The audio dispatch logic here is pretty messy, which I'm not proud of. The general logic here is that we hold
        // the main "lock" when modifying the dfpwmState/pendingSound variables and no other time.
        // dfpwmState will only ever transition from having a buffer to not having a buffer on the main thread (so this
        // method), so we don't need to bother locking that.
        boolean shouldStop;
        OpusState opusState;
        synchronized( lock )
        {
            opusState = this.opusState;

            shouldStop = this.shouldStop;
            if( shouldStop )
            {
                opusState = this.opusState = null;
                this.shouldStop = false;
            }
        }

        // Stop the speaker and nuke the position, so we don't update it again.
        if( shouldStop && lastPosition != null )
        {
            lastPosition = null;
            SkyesPeripherals.sendToAllPlayers( new SpeakerStopClientMessage( getSource() ), server);
            return;
        }

        long now = PauseAwareTimer.getTime();
        if( opusState != null && opusState.shouldSendPending( now ) )
        {
            // If clients need to receive another batch of audio, send it and then notify computers our internal buffer is
            // free again.
            SkyesPeripherals.sendToAllTracking(
                    new SpeakerAudioClientMessage( getSource(), position, opusState.getVolume(), opusState.pullPending( now ) ),
                    level.getChunkAt(BlockPos.containing(pos))
            );
            syncedPosition( position );

            // And notify computers that we have space for more audio.
            synchronized( computers )
            {
                for( IComputerAccess computer : computers )
                {
                    computer.queueEvent( "speaker_audio_empty", computer.getAttachmentName() );
                }
            }
        }

        // Push position updates to any speakers which have ever played a note,
        // have moved by a non-trivial amount and haven't had a position update
        // in the last second.
        if( lastPosition != null && (clock - lastPositionTime) >= 20 && !lastPosition.withinDistance( position, 0.1 ) )
        {
            // TODO: What to do when entities move away? How do we notify people left behind that they're gone.
            SkyesPeripherals.sendToAllTracking(
                    new SpeakerMoveClientMessage( getSource(), position ),
                    level.getChunkAt(BlockPos.containing(pos))
            );
            syncedPosition( position );
        }
    }

    @NotNull
    public abstract SpeakerPosition getPosition();

    @NotNull
    public UUID getSource()
    {
        return source;
    }

    @NotNull
    @Override
    public String getType()
    {
        return "adv_speaker";
    }

    /**
     * Attempt to stream some audio data to the speaker.
     *
     * This accepts a list of audio samples as amplitudes between -32768 and 32767. These are stored in an internal buffer
     * and played back at 48kHz. If this buffer is full, this function will return {@literal false}. You should wait for
     * a @{speaker_audio_empty} event before trying again.
     *
     * :::note
     * The speaker only buffers a single call to {@link #playAudio} at once. This means if you try to play a small
     * number of samples, you'll have a lot of stutter. You should try to play as many samples in one call as possible
     * (up to 192×960), as this reduces the chances of audio stuttering or halting, especially when the server or
     * computer is lagging.
     * :::
     *
     * {@literal @}{speaker_audio} provides a more complete guide to using speakers
     *
     * @param context The Lua context.
     * @param audio   The audio data to play.
     * @param volume  The volume to play this audio at.
     * @return If there was room to accept this audio data.
     * @throws LuaException If the audio data is malformed.
     * @cc.tparam {number...} audio A list of amplitudes.
     * @cc.tparam [opt] number volume The volume to play this audio at. If not given, defaults to the previous volume
     * given to {@link #playAudio}.
     */
    @LuaFunction( unsafe = true )
    public final boolean playAudio( ILuaContext context, LuaTable<?, ?> audio, Optional<Double> volume ) throws LuaException
    {
        checkFinite( 1, volume.orElse( 0.0 ) );

        // TODO: Use ArgumentHelpers instead?
        int length = audio.length();
        if( length <= 0 ) throw new LuaException( "Cannot play empty audio" );
        if( length > 192 * 960 ) throw new LuaException( "Audio data is too large" );
        if ( length % 960 != 0 ) throw new LuaException( "number of samples must be a multiple of 960" );

        OpusState state;
        synchronized( lock )
        {
            if( opusState == null || !opusState.isPlaying() ) opusState = new OpusState();
            state = opusState;

        }

        return state.pushBuffer( audio, length, volume );
    }

    /**
     * Stop all audio being played by this speaker.
     *
     * This clears any audio that {@link #playAudio} had queued and stops the latest sound played by {@link #playSound}.
     *
     * @cc.since 1.100
     */
    @LuaFunction
    public final void stop()
    {
        shouldStop = true;
    }

    private void syncedPosition( SpeakerPosition position )
    {
        lastPosition = position;
        lastPositionTime = clock;
    }

    @Override
    public void attach( @NotNull IComputerAccess computer )
    {
        synchronized( computers )
        {
            computers.add( computer );
        }
    }

    @Override
    public void detach( @NotNull IComputerAccess computer )
    {
        synchronized( computers )
        {
            computers.remove( computer );
        }
    }
}