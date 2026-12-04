package dev.jcm.arbor.components.utils;

import dev.jcm.arbor.build.BuildContext;
import dev.jcm.arbor.build.UIBuilder;
import dev.jcm.arbor.components.base.PrimitiveUIComponent;
import dev.jcm.arbor.components.base.UIComponent;
import dev.jcm.arbor.layout.Layout;
import dev.jcm.arbor.theme.Theme;
import dev.jcm.arbor.utils.SimpleVec2i;
import dev.jcm.arbor.utils.Size;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.events.AbstractContainerEventHandler;
import net.minecraft.client.gui.components.events.GuiEventListener;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

public final class Clip implements PrimitiveUIComponent {

    private final UIComponent child;
    private final SimpleVec2i offset;
    private final Size size;

    public Clip(UIComponent child, SimpleVec2i offset, Size size) {
        this.child = child;
        this.offset = offset;
        this.size = size;
    }

    @Override
    public SimpleVec2i build(Layout layout, Theme theme, BuildContext context) {

        List<Renderable> childrenRenderables = new ArrayList<>();
        List<GuiEventListener> childListeners = new ArrayList<>();
        List<Renderable> childrenTooltips = new ArrayList<>();

        BuildContext innerContext = new BuildContext(childrenRenderables, childrenTooltips, context.dynamicUIComponents(), childListeners, context.slots());
        SimpleVec2i childSize = UIBuilder.build(layout, theme, child, innerContext);

        SimpleVec2i scaledClipSize = size.get(childSize);
        SimpleVec2i scaledPosition = layout.getPosition(childSize).addNew(offset);

        context.eventListeners().add(new AbstractContainerEventHandler() {
            @Override
            public @NotNull List<? extends GuiEventListener> children() {
                return childListeners;
            }

            @Override
            public boolean mouseClicked(double x, double y, int button) {
                return inside(x, y) && super.mouseClicked(x, y, button);
            }

            @Override
            public boolean mouseScrolled(double x, double y, double delta) {
                return inside(x, y) && super.mouseScrolled(x, y, delta);
            }

            @Override
            public boolean isMouseOver(double x, double y) {
                return inside(x, y);
            }

            private boolean inside(double x, double y) {
                return SimpleVec2i.within((int) x, (int) y, scaledPosition, scaledClipSize);
            }
        });

        context.renderables().add((graphics, pMouseX, pMouseY, pPartialTicks) -> {
            boolean mouseInside = SimpleVec2i.within(pMouseX, pMouseY, scaledPosition, scaledClipSize);
            int mx = mouseInside ? pMouseX : -1000000;
            int my = mouseInside ? pMouseY : -1000000;

            graphics.enableScissor(scaledPosition.x(), scaledPosition.y(),
                    scaledPosition.x() + scaledClipSize.x(), scaledPosition.y() + scaledClipSize.y());

            for (Renderable renderable : childrenRenderables) {
                renderable.render(graphics, mx, my, pPartialTicks);
            }
            if (mouseInside) {
                for (Renderable renderable : childrenTooltips) {
                    renderable.render(graphics, pMouseX, pMouseY, pPartialTicks);
                }
            }

            graphics.disableScissor();
        });

        return childSize;
    }

    @Override
    public SimpleVec2i measure(Layout layout, Theme theme) {
        return UIBuilder.measure(layout, theme, child);
    }

    public static final class Builder {
        private SimpleVec2i offset;
        private Size size;

        public Builder() {
        }

        public Builder withOffset(SimpleVec2i offset) {
            this.offset = offset;
            return this;
        }

        public Builder withSize(Size size) {
            this.size = size;
            return this;
        }

        public Clip build(UIComponent child) {
            return new Clip(child, offset == null ? SimpleVec2i.zero() : offset, size == null ? Size.percentage(1f) : size);
        }
    }
}
