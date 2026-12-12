package dev.jcm.arbor.components.inventory;

import dev.jcm.arbor.build.BuildContext;
import dev.jcm.arbor.components.base.PrimitiveUIComponent;
import dev.jcm.arbor.layout.Layout;
import dev.jcm.arbor.menu.MenuSlot;
import dev.jcm.arbor.menu.handlers.SlotGridHandler;
import dev.jcm.arbor.theme.Theme;
import dev.jcm.arbor.utils.SimpleVec2i;

public final class SlotGrid implements PrimitiveUIComponent {
    private final SlotGridHandler handler;
    private final SimpleVec2i size;

    public SlotGrid(SlotGridHandler handler) {
        this.handler = handler;
        this.size = new SimpleVec2i(handler.columns() * 18, handler.rows() * 18);
    }

    @Override
    public SimpleVec2i measure(Layout layout, Theme theme) {
        return size;
    }

    @Override
    public SimpleVec2i build(Layout layout, Theme theme, BuildContext context) {
        SimpleVec2i pos = layout.getPosition(size);
        context.renderables().add((g, mx, my, pt) -> {
            for (int r = 0; r < handler.rows(); r++)
                for (int c = 0; c < handler.columns(); c++)
                    theme.drawSlot(g, pos.x() + c * 18, pos.y() + r * 18);
        });
        context.slots().add(new MenuSlot<>(pos, handler));
        return size;
    }
}
