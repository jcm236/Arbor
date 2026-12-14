package dev.jcm.arbor.components.display;

import dev.jcm.arbor.build.BuildContext;
import dev.jcm.arbor.components.base.PrimitiveUIComponent;
import dev.jcm.arbor.layout.Layout;
import dev.jcm.arbor.theme.Theme;
import dev.jcm.arbor.utils.ReadOnlyVariable;
import dev.jcm.arbor.utils.SimpleVec2i;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.world.item.ItemStack;

public final class ItemDisplay implements PrimitiveUIComponent {
    private static final SimpleVec2i SIZE = new SimpleVec2i(16, 16);
    private final ReadOnlyVariable<ItemStack> stack;

    public ItemDisplay(ReadOnlyVariable<ItemStack> stack) {
        this.stack = stack;
    }

    @Override
    public SimpleVec2i measure(Layout layout, Theme theme) {
        return SIZE;
    }

    @Override
    public SimpleVec2i build(Layout layout, Theme theme, BuildContext context) {
        SimpleVec2i pos = layout.getPosition(SIZE);
        Font font = Minecraft.getInstance().font;
        context.renderables().add((g, mx, my, pt) -> {
            ItemStack item = stack.getValue();
            g.renderItem(item, pos.x(), pos.y());
            g.renderItemDecorations(font, item, pos.x(), pos.y());
        });
        context.tooltips().add((g, mx, my, pt) -> {
            ItemStack item = stack.getValue();
            if (!item.isEmpty() && SimpleVec2i.within(mx, my, pos, SIZE)) g.renderTooltip(font, item, mx, my);
        });
        return SIZE;
    }
}