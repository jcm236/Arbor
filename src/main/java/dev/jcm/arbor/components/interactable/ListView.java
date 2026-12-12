package dev.jcm.arbor.components.interactable;

import dev.jcm.arbor.build.BuildContext;
import dev.jcm.arbor.build.UIBuilder;
import dev.jcm.arbor.components.base.DynamicUIComponent;
import dev.jcm.arbor.components.base.PrimitiveUIComponent;
import dev.jcm.arbor.components.base.UIComponent;
import dev.jcm.arbor.components.layout.Column;
import dev.jcm.arbor.components.render.Transform;
import dev.jcm.arbor.components.utils.Clip;
import dev.jcm.arbor.layout.Layout;
import dev.jcm.arbor.layout.LayoutSetting;
import dev.jcm.arbor.theme.Theme;
import dev.jcm.arbor.utils.FlexSizeBehaviour;
import dev.jcm.arbor.utils.ScrollTranslation;
import dev.jcm.arbor.utils.SimpleVec2i;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.util.Mth;

import java.util.Arrays;
import java.util.List;

public final class ListView extends DynamicUIComponent implements PrimitiveUIComponent, GuiEventListener {

    private static final int scrollSensitivity = 8;

    private final List<UIComponent> children;
    private final LayoutSetting childrenAlignment;
    private final int spacing;

    private final ScrollTranslation scroll = new ScrollTranslation();
    private int maxScroll;

    private SimpleVec2i size;
    private SimpleVec2i position;

    private boolean focus;

    public ListView(List<UIComponent> children, LayoutSetting childrenAlignment, int spacing) {
        this.children = children;
        this.childrenAlignment = childrenAlignment;
        this.spacing = spacing;
    }

    @Override
    public boolean mouseScrolled(double pMouseX, double pMouseY, double pScroll) {
        scroll.setOffset(Mth.clamp(scroll.getOffset() + (pScroll > 0 ? 8 : -8), -maxScroll, 0));
        return true;
    }

    @Override
    public boolean isMouseOver(double pMouseX, double pMouseY) {
        return SimpleVec2i.within((int) pMouseX, (int) pMouseY, position, size);
    }

    private int clamp(int x, int min, int max) {
        if (x < min) {
            return min;
        }

        return Math.min(x, max);
    }

    @Override
    public SimpleVec2i measure(Layout layout, Theme theme) {
        return layout.getSize();
    }

    @Override
    public SimpleVec2i build(Layout layout, Theme theme, BuildContext context) {
        size = layout.getSize();
        position = layout.getPosition(size);

        int scrollbarWidth = 6;
        Layout inner = new Layout(size.x() - scrollbarWidth, size.y(), position.x(), position.y());
        Column.Builder column = new Column.Builder().withSpacing(spacing).withAlignment(childrenAlignment);
        int contentHeight = UIBuilder.measure(inner, theme, column.build(children)).y();
        maxScroll = Math.max(0, contentHeight - size.y());
        scroll.setOffset(Math.max(-maxScroll, scroll.getOffset()));

        UIBuilder.build(inner, theme, new Clip.Builder().build(new Transform(column.withSizeBehaviour(FlexSizeBehaviour.MAX).build(children), scroll)), context);
        if (maxScroll > 0) {
            context.renderables().add((g, mx, my, pt) -> {
                int thumb = Math.max(10, size.y() * size.y() / contentHeight);
                int thumbY = position.y() + (-scroll.getOffset()) * (size.y() - thumb) / maxScroll;
                theme.drawScrollbar(g, position.x() + size.x() - scrollbarWidth, thumbY, scrollbarWidth, thumb, pt, mx, my);
            });
        }
        return size;
    }

    public static final class Builder {
        private int spacing;
        private LayoutSetting childrenAlignment;

        public Builder() {
        }

        public Builder withSpacing(int spacing) {
            this.spacing = spacing;
            return this;
        }

        public Builder withAlignment(LayoutSetting alignment) {
            childrenAlignment = alignment;
            return this;
        }

        public ListView build(UIComponent... children) {
            return build(Arrays.asList(children));
        }

        public ListView build(List<UIComponent> children) {
            return new ListView(children, childrenAlignment == null ? LayoutSetting.CENTER : childrenAlignment, spacing);
        }
    }

    @Override
    public void setFocused(boolean pFocused) {
        focus = pFocused;
    }


    @Override
    public boolean isFocused() {
        return focus;
    }


}
