package dev.jcm.arbor.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/**
 * Every synced value that changed this tick
 */
public record SyncValuePacket(int containerId, List<Entry> entries) {

    public static SyncValuePacket decode(FriendlyByteBuf buf) {
        int containerId = buf.readVarInt();
        int count = buf.readVarInt();
        List<Entry> entries = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            entries.add(new Entry(buf.readVarInt(), buf.readByteArray()));
        }
        return new SyncValuePacket(containerId, entries);
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeVarInt(containerId);
        buf.writeVarInt(entries.size());
        for (Entry entry : entries) {
            buf.writeVarInt(entry.index());
            buf.writeByteArray(entry.data());
        }
    }

    public void handle(Supplier<NetworkEvent.Context> ctx) {
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientPackets.sync(this));
        ctx.get().setPacketHandled(true);
    }

    public record Entry(int index, byte[] data) {
    }
}