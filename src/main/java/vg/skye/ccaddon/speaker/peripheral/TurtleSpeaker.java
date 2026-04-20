package vg.skye.ccaddon.speaker.peripheral;

import dan200.computercraft.api.client.TransformedModel;
import dan200.computercraft.api.peripheral.IPeripheral;
import dan200.computercraft.api.turtle.AbstractTurtleUpgrade;
import dan200.computercraft.api.turtle.ITurtleAccess;
import dan200.computercraft.api.turtle.TurtleSide;
import dan200.computercraft.api.turtle.TurtleUpgradeType;
import dan200.computercraft.shared.peripheral.speaker.SpeakerPosition;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

import static vg.skye.ccaddon.SkyesPeripherals.id;

public class TurtleSpeaker extends AbstractTurtleUpgrade
{
    @Environment( EnvType.CLIENT )
    private static class Models
    {
        private static ModelResourceLocation leftModel = new ModelResourceLocation(id("turtle_speaker_upgrade_left"), "inventory");
        private static ModelResourceLocation rightModel = new ModelResourceLocation(id("turtle_speaker_upgrade_right"), "inventory");
    }

    private static class Peripheral extends UpgradeSpeakerPeripheral
    {
        final ITurtleAccess turtle;

        Peripheral( ITurtleAccess turtle )
        {
            this.turtle = turtle;
        }

        @NotNull
        @Override
        public SpeakerPosition getPosition()
        {
            return SpeakerPosition.of( turtle.getLevel(), Vec3.atCenterOf( turtle.getPosition() ) );
        }

        @Override
        public boolean equals( IPeripheral other )
        {
            return this == other || (other instanceof Peripheral speaker && turtle == speaker.turtle);
        }
    }

    public TurtleSpeaker( ResourceLocation id, ItemStack item )
    {
        super( id, TurtleUpgradeType.PERIPHERAL, UpgradeSpeakerPeripheral.ADJECTIVE, item );
    }

    @Override
    public IPeripheral createPeripheral( @NotNull ITurtleAccess turtle, @NotNull TurtleSide side )
    {
        return new TurtleSpeaker.Peripheral( turtle );
    }

//    @NotNull
//    @Override
//    @Environment( EnvType.CLIENT )
//    public TransformedModel getModel( ITurtleAccess turtle, @NotNull TurtleSide side )
//    {
//        return TransformedModel.of( side == TurtleSide.LEFT ? Models.leftModel : Models.rightModel );
//    }

    @Override
    public void update( @NotNull ITurtleAccess turtle, @NotNull TurtleSide turtleSide )
    {
        IPeripheral peripheral = turtle.getPeripheral( turtleSide );
        if( peripheral instanceof Peripheral speaker ) speaker.update();
    }
}