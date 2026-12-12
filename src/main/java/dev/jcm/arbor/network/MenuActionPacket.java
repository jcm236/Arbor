package dev.jcm.arbor.network;

import dev.jcm.arbor.menu.ArborContainerMenu;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record MenuActionPacket(int containerId, String action) {
    public static MenuActionPacket decode(FriendlyByteBuf buf) {
        return new MenuActionPacket(buf.readVarInt(), buf.readUtf(64));
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeVarInt(containerId);
        buf.writeUtf(action, 64);
    }

    public void handle(Supplier<NetworkEvent.Context> ctx) {
        ServerPlayer player = ctx.get().getSender();
        if (player != null && player.containerMenu instanceof ArborContainerMenu menu && menu.containerId == containerId && menu.stillValid(player)) {
            menu.handleAction(action, player);
        }
        ctx.get().setPacketHandled(true);
    }
}
