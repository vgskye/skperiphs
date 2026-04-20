/*
 * This file is part of ComputerCraft - http://www.computercraft.info
 * Copyright Daniel Ratcliffe, 2011-2022. Do not distribute without permission.
 * Send enquiries to dratcliffe@gmail.com
 */
package vg.skye.ccaddon.speaker.peripheral;

import dan200.computercraft.api.peripheral.IPeripheral;
import dan200.computercraft.core.util.Nullability;
import dan200.computercraft.shared.peripheral.speaker.SpeakerPosition;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import vg.skye.ccaddon.SkyesPeripherals;
import vg.skye.ccaddon.speaker.net.SpeakerStopClientMessage;

public class SpeakerBlockEntity extends BlockEntity {
    private final SpeakerPeripheral peripheral;

    public SpeakerBlockEntity(BlockEntityType<SpeakerBlockEntity> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        peripheral = new SpeakerBlockEntity.Peripheral(this);
    }

    protected void serverTick() {
        peripheral.update();
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        if (level != null && !level.isClientSide) {
            SkyesPeripherals.sendToAllPlayers(new SpeakerStopClientMessage(peripheral.getSource()), Nullability.assertNonNull(getLevel().getServer()));
        }
    }

    public IPeripheral peripheral() {
        return peripheral;
    }

    private static final class Peripheral extends SpeakerPeripheral {
        private final SpeakerBlockEntity speaker;

        private Peripheral(SpeakerBlockEntity speaker) {
            this.speaker = speaker;
        }

        @Override
        public SpeakerPosition getPosition() {
            return SpeakerPosition.of(speaker.getLevel(), Vec3.atCenterOf(speaker.getBlockPos()));
        }

        @Override
        public boolean equals(@Nullable IPeripheral other) {
            return this == other || (other instanceof SpeakerBlockEntity.Peripheral && speaker == ((SpeakerBlockEntity.Peripheral) other).speaker);
        }
    }
}
