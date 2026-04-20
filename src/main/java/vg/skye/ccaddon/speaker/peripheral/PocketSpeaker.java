package vg.skye.ccaddon.speaker.peripheral;

import dan200.computercraft.api.peripheral.IPeripheral;
import dan200.computercraft.api.pocket.AbstractPocketUpgrade;
import dan200.computercraft.api.pocket.IPocketAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class PocketSpeaker extends AbstractPocketUpgrade
{
    public PocketSpeaker( ResourceLocation id, ItemStack item )
    {
        super( id, UpgradeSpeakerPeripheral.ADJECTIVE, item );
    }

    @Nullable
    @Override
    public IPeripheral createPeripheral( @NotNull IPocketAccess access )
    {
        return new PocketSpeakerPeripheral( access );
    }

    @Override
    public void update( @NotNull IPocketAccess access, @Nullable IPeripheral peripheral )
    {
        if( !(peripheral instanceof PocketSpeakerPeripheral) ) return;
        ((PocketSpeakerPeripheral) peripheral).update();
    }
}