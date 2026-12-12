package dev.jcm.arbor;

import dev.jcm.arbor.network.ArborNetwork;
import net.minecraftforge.fml.common.Mod;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(Arbor.MOD_ID)
public class Arbor {
    public static final String MOD_ID = "arbor";
    public static final Logger LOGGER = LogManager.getLogger(MOD_ID);

    public Arbor() {
        ArborNetwork.register();
    }
}
