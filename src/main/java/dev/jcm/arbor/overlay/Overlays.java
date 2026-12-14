package dev.jcm.arbor.overlay;

import dev.jcm.arbor.components.base.UIComponent;
import dev.jcm.arbor.utils.SimpleVec2i;
import net.minecraft.client.Minecraft;
import org.jetbrains.annotations.Nullable;

public final class Overlays {
    public static OverlayHandle open(UIComponent content, @Nullable SimpleVec2i anchor, boolean modal, boolean closeOnOutsideClick) {
        if (Minecraft.getInstance().screen instanceof OverlayHost host) {
            return host.openOverlay(content, anchor, modal, closeOnOutsideClick);
        }
        throw new IllegalStateException("The current screen doesn't support overlays");
    }
}
