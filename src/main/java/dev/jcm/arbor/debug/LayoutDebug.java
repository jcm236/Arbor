package dev.jcm.arbor.debug;

import com.mojang.blaze3d.platform.InputConstants;
import dev.jcm.arbor.Arbor;
import dev.jcm.arbor.build.BuildContext;
import dev.jcm.arbor.components.base.UIComponent;
import dev.jcm.arbor.layout.Layout;
import dev.jcm.arbor.utils.SimpleVec2i;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.common.util.Lazy;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLEnvironment;
import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(modid = Arbor.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class LayoutDebug {
    public static final Lazy<KeyMapping> DEBUG_TOGGLE = Lazy.of(() -> new KeyMapping(
                    "key.arbor.layout", // Will be localized using this translation key
                    InputConstants.Type.KEYSYM, // Default mapping is on the keyboard
                    GLFW.GLFW_KEY_F8, // Default key is P
                    "key.categories.misc" // Mapping will be in the misc category
            )
    );

    public static boolean enabled;

    public static void outline(BuildContext context, Layout layout, SimpleVec2i size, UIComponent component) {
        SimpleVec2i pos = layout.getPosition(size);
        int color = 0xFF000000 | (component.getClass().getName().hashCode() & 0xFFFFFF);
        String label = component.getClass().getSimpleName() + " " + size.x() + "x" + size.y();
        context.renderables().add((g, mx, my, pt) -> g.renderOutline(pos.x(), pos.y(), size.x(), size.y(), color));
        context.tooltips().add((g, mx, my, pt) -> {
            if (SimpleVec2i.within(mx, my, pos, size))
                g.drawString(Minecraft.getInstance().font, label, mx + 8, my - 10, color);
        });
    }

    @SubscribeEvent
    public static void screenKeyPress(ScreenEvent.KeyPressed.Pre event) {
        if (!FMLEnvironment.production) {
            if (DEBUG_TOGGLE.get().matches(event.getKeyCode(), event.getScanCode())) {
                enabled = !enabled;
                Screen screen = event.getScreen();
                screen.resize(Minecraft.getInstance(), screen.width, screen.height);
            }
        }
    }


    @Mod.EventBusSubscriber(modid = Arbor.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class Registerer {
        @SubscribeEvent
        public static void registerBindings(RegisterKeyMappingsEvent event) {
            if (!FMLEnvironment.production) {
                event.register(DEBUG_TOGGLE.get());
            }
        }
    }
}
