package dev.jcm.arbor.renderer;

import dev.jcm.arbor.build.BuiltUI;
import dev.jcm.arbor.components.base.UIComponent;
import dev.jcm.arbor.layout.Layout;
import dev.jcm.arbor.overlay.OverlayHandle;
import dev.jcm.arbor.overlay.OverlayHost;
import dev.jcm.arbor.theme.MinecraftTheme;
import dev.jcm.arbor.theme.Theme;
import dev.jcm.arbor.utils.SimpleVec2i;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class ScreenUIRenderer extends Screen implements OverlayHost {

    private final UIComponent uiComponent;
    private final BuiltUI ui = new BuiltUI((List<GuiEventListener>) this.children());
    private final boolean renderBackground;
    private final Theme theme;

    public ScreenUIRenderer(UIComponent uiComponent) {
        this(uiComponent, true);
    }

    public ScreenUIRenderer(UIComponent uiComponent, boolean renderBackground) {
        this(uiComponent, renderBackground, MinecraftTheme.INSTANCE);
    }

    public ScreenUIRenderer(UIComponent uiComponent, boolean renderBackground, Theme theme) {
        super(Component.empty());
        this.uiComponent = uiComponent;
        this.renderBackground = renderBackground;
        this.theme = theme;
    }

    @Override
    public void render(GuiGraphics graphics, int pMouseX, int pMouseY, float pPartialTicks) {
        if (renderBackground) {
            this.renderBackground(graphics);
        }

        ui.render(graphics, pMouseX, pMouseY, pPartialTicks);

        ui.renderTooltips(graphics, pMouseX, pMouseY, pPartialTicks);
    }

    @Override
    protected void init() {
        ui.build(new Layout(width, height), theme, uiComponent);
    }

    @Override
    public void tick() {
        ui.tick();
    }

    @Override
    public void removed() {
        ui.destroy();
        super.removed();
    }

    @Override
    public OverlayHandle openOverlay(UIComponent content, @Nullable SimpleVec2i anchor, boolean modal, boolean closeOnOutsideClick) {
        return ui.openOverlay(content, anchor, modal, closeOnOutsideClick);
    }
}
