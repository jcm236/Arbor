package dev.jcm.arbor.components.display;

import dev.jcm.arbor.build.BuildContext;
import dev.jcm.arbor.components.base.PrimitiveUIComponent;
import dev.jcm.arbor.layout.Direction;
import dev.jcm.arbor.layout.Layout;
import dev.jcm.arbor.theme.Theme;
import dev.jcm.arbor.utils.ReadOnlyVariable;
import dev.jcm.arbor.utils.SimpleVec2i;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

public final class EnergyBar implements PrimitiveUIComponent {
    private final ReadOnlyVariable<Integer> stored, capacity;
    private final SimpleVec2i size;

    public EnergyBar(ReadOnlyVariable<Integer> stored, ReadOnlyVariable<Integer> capacity, SimpleVec2i size) {
        this.stored = stored;
        this.capacity = capacity;
        this.size = size;
    }

    @Override
    public SimpleVec2i measure(Layout layout, Theme theme) {
        return size;
    }

    @Override
    public SimpleVec2i build(Layout layout, Theme theme, BuildContext context) {
        SimpleVec2i pos = layout.getPosition(size);
        context.renderables().add((g, mx, my, pt) -> {
            float p = capacity.getValue() == 0 ? 0 : stored.getValue() / (float) capacity.getValue();
            theme.drawProgress(g, pos.x(), pos.y(), size.x(), size.y(), Mth.clamp(p, 0, 1), Direction.UP, 0xFFD02020);
        });
        context.tooltips().add((g, mx, my, pt) -> {
            if (SimpleVec2i.within(mx, my, pos, size)) {
                g.renderTooltip(Minecraft.getInstance().font, Component.literal(stored.getValue() + " / " + capacity.getValue() + " FE"), mx, my);
            }
        });
        return size;
    }
}