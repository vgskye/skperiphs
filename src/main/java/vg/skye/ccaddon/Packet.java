package vg.skye.ccaddon;

import dan200.computercraft.shared.network.NetworkMessage;
import io.netty.buffer.Unpooled;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

public interface Packet {
    void write(FriendlyByteBuf buf);
    default FriendlyByteBuf encode() {
        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        this.write(buf);
        return buf;
    }
    ResourceLocation getId();
}
