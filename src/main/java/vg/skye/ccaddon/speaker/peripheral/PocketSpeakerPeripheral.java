/*
 * This file is part of ComputerCraft - http://www.computercraft.info
 * Copyright Daniel Ratcliffe, 2011-2022. Do not distribute without permission.
 * Send enquiries to dratcliffe@gmail.com
 */
package vg.skye.ccaddon.speaker.peripheral;

import dan200.computercraft.api.peripheral.IPeripheral;
import dan200.computercraft.api.pocket.IPocketAccess;
import dan200.computercraft.shared.peripheral.speaker.SpeakerPosition;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

public class PocketSpeakerPeripheral extends UpgradeSpeakerPeripheral
{
    private final IPocketAccess access;
    private Level level;
    private Vec3 position = Vec3.ZERO;

    public PocketSpeakerPeripheral( IPocketAccess access )
    {
        this.access = access;
    }

    @NotNull
    @Override
    public SpeakerPosition getPosition()
    {
        Entity entity = access.getEntity();
        return entity == null ? SpeakerPosition.of( level, position ) : SpeakerPosition.of( entity );
    }

    @Override
    public boolean equals( IPeripheral other )
    {
        return other instanceof PocketSpeakerPeripheral;
    }

    @Override
    public void update()
    {
        Entity entity = access.getEntity();
        if( entity != null )
        {
            level = entity.level();
            position = entity.position();
        }

        super.update();

        access.setLight(-1);
    }
}