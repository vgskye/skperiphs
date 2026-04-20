package vg.skye.ccaddon.speaker.peripheral;

import dan200.computercraft.api.peripheral.IComputerAccess;
import dan200.computercraft.shared.network.NetworkHandler;
import dan200.computercraft.shared.network.client.SpeakerStopClientMessage;
import dan200.computercraft.fabric.util.GameInstanceUtils;
import net.minecraft.server.MinecraftServer;
import org.jetbrains.annotations.NotNull;

/**
 * A speaker peripheral which is used on an upgrade, and so is only attached to one computer.
 */
public abstract class UpgradeSpeakerPeripheral extends SpeakerPeripheral
{
    public static final String ADJECTIVE = "upgrade.skyes-peripherals.speaker.adjective";

    @Override
    public void detach( @NotNull IComputerAccess computer )
    {
        super.detach( computer );

        // We could be in the process of shutting down the server, so we can't send packets in this case.
        MinecraftServer server = GameInstanceUtils.getServer();
        if( server == null || server.isStopped() ) return;

        NetworkHandler.sendToAllPlayers( new SpeakerStopClientMessage( getSource() ) );
    }
}