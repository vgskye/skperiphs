package vg.skye.ccaddon.speaker.peripheral;

import dan200.computercraft.api.peripheral.IComputerAccess;
import org.jetbrains.annotations.NotNull;
import vg.skye.ccaddon.SkyesPeripherals;
import vg.skye.ccaddon.speaker.net.SpeakerStopClientMessage;

/**
 * A speaker peripheral which is used on an upgrade, and so is only attached to one computer.
 */
public abstract class UpgradeSpeakerPeripheral extends SpeakerPeripheral
{
    public static final String ADJECTIVE = "upgrade.skyes-peripherals.speaker.adjective";

    @Override
    public void detach( @NotNull IComputerAccess computer )
    {
        super.detach(computer);

        // We could be in the process of shutting down the server, so we can't send packets in this case.
        var level = getPosition().level();
        if (level == null) return;
        var server = level.getServer();
        if (server == null || server.isStopped()) return;

        SkyesPeripherals.sendToAllPlayers(new SpeakerStopClientMessage(getSource()), server);
    }
}