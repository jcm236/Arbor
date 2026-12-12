package dev.jcm.arbor.network;

import dev.jcm.arbor.menu.ArborContainerMenu;
import io.netty.buffer.Unpooled;
import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Player;

public final class ClientPackets {
    static void sync(SyncValuePacket packet) {
        Player player = Minecraft.getInstance().player;
        if (player != null && player.containerMenu instanceof ArborContainerMenu menu && menu.containerId == packet.containerId()) {
            for (SyncValuePacket.Entry entry : packet.entries()) {
                menu.receiveSynced(entry.index(), new FriendlyByteBuf(Unpooled.wrappedBuffer(entry.data())));
            }
        }
    }
}
