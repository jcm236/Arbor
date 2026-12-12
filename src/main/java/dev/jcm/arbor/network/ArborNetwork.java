package dev.jcm.arbor.network;

import dev.jcm.arbor.Arbor;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

public final class ArborNetwork {
    public static final SimpleChannel CHANNEL =
            NetworkRegistry.newSimpleChannel(
                    new ResourceLocation(Arbor.MOD_ID, "main"), () -> VERSION,
                    VERSION::equals, VERSION::equals);
    private static final String VERSION = "1";

    public static void register() {
        int id = 0;
        CHANNEL.messageBuilder(MenuActionPacket.class, id++,
                        NetworkDirection.PLAY_TO_SERVER)
                .encoder(MenuActionPacket::encode).decoder(MenuActionPacket::decode)
                .consumerMainThread(MenuActionPacket::handle).add();
        CHANNEL.messageBuilder(SyncValuePacket.class, id++,
                        NetworkDirection.PLAY_TO_CLIENT)
                .encoder(SyncValuePacket::encode).decoder(SyncValuePacket::decode)
                .consumerMainThread(SyncValuePacket::handle).add();
    }
}
