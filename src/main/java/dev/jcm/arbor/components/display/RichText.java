package dev.jcm.arbor.components.display;

import dev.jcm.arbor.build.BuildContext;
import dev.jcm.arbor.components.base.PrimitiveUIComponent;
import dev.jcm.arbor.layout.Layout;
import dev.jcm.arbor.theme.Theme;
import dev.jcm.arbor.utils.SimpleVec2i;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public final class RichText implements PrimitiveUIComponent, GuiEventListener {
    private final Component text;
    private List<FormattedCharSequence> lines = List.of();
    private SimpleVec2i pos = SimpleVec2i.zero(), size = SimpleVec2i.zero();
    private boolean focused;

    public RichText(Component text) {
        this.text = text;
    }

    @Override
    public SimpleVec2i measure(Layout layout, Theme theme) {
        return new SimpleVec2i(layout.getWidth(), split(text, layout.getWidth()).size() * 9);
    }

    private static List<FormattedCharSequence> split(Component text, int width) {
        return Minecraft.getInstance().font.split(text, width);
    }

    @Override
    public SimpleVec2i build(Layout layout, Theme theme, BuildContext context) {
        lines = split(text, layout.getWidth());
        size = new SimpleVec2i(layout.getWidth(), lines.size() * 9);
        pos = layout.getPosition(size);
        Font font = Minecraft.getInstance().font;

        context.renderables().add((g, mx, my, pt) -> {
            for (int i = 0; i < lines.size(); i++)
                g.drawString(font, lines.get(i), pos.x(), pos.y() + i * 9, 0xFFFFFFFF);
        });
        context.tooltips().add((g, mx, my, pt) -> g.renderComponentHoverEffect(font, styleAt(mx, my), mx, my));
        return size;
    }

    private @Nullable Style styleAt(double mx, double my) {
        if (!SimpleVec2i.within((int) mx, (int) my, pos, size)) return null;
        int line = (int) (my - pos.y()) / 9;
        if (line < 0 || line >= lines.size()) return null;
        return Minecraft.getInstance().font.getSplitter().componentStyleAtWidth(lines.get(line), (int) (mx - pos.x()));
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        Style style = styleAt(mx, my);
        Screen screen = Minecraft.getInstance().screen;
        return style != null && style.getClickEvent() != null && screen != null && screen.handleComponentClicked(style);
    }

    @Override
    public void setFocused(boolean focused) {
        this.focused = focused;
    }

    @Override
    public boolean isFocused() {
        return focused;
    }
}
