package dev.jcm.arbor.network;

import dev.jcm.arbor.Arbor;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

@Mod.EventBusSubscriber(modid = Arbor.MOD_ID)
public final class ArborNetwork {
    private static final String VERSION = "1";
    public static final SimpleChannel CHANNEL =
            NetworkRegistry.newSimpleChannel(
                    new ResourceLocation(Arbor.MOD_ID, "main"), () -> VERSION,
                    VERSION::equals, VERSION::equals);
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

    @SubscribeEvent
    public static void setup(FMLCommonSetupEvent event) {
        event.enqueueWork(ArborNetwork::register);
    }
}
