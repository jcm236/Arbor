package dev.jcm.arbor.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record SyncValuePacket(int containerId, int index, byte[] data) {
    static SyncValuePacket decode(FriendlyByteBuf buf) {
        return new SyncValuePacket(buf.readVarInt(), buf.readVarInt(), buf.readByteArray());
    }

    void encode(FriendlyByteBuf buf) {
        buf.writeVarInt(containerId);
        buf.writeVarInt(index);
        buf.writeByteArray(data);
    }

    void handle(Supplier<NetworkEvent.Context> ctx) {
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientPackets.sync(this));
        ctx.get().setPacketHandled(true);
    }
}
