package dev.jcm.arbor.overlay;

import dev.jcm.arbor.components.base.UIComponent;
import dev.jcm.arbor.utils.SimpleVec2i;
import org.jetbrains.annotations.Nullable;

public interface OverlayHost {
    OverlayHandle openOverlay(UIComponent content, @Nullable SimpleVec2i anchor, boolean modal, boolean closeOnOutsideClick);
}
