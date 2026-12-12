package dev.jcm.arbor.components.display;

import dev.jcm.arbor.build.BuildContext;
import dev.jcm.arbor.components.base.PrimitiveUIComponent;
import dev.jcm.arbor.layout.Layout;
import dev.jcm.arbor.theme.Theme;
import dev.jcm.arbor.utils.ReadOnlyVariable;
import dev.jcm.arbor.utils.SimpleVec2i;
import net.minecraft.util.Mth;

public final class ProgressBar implements PrimitiveUIComponent {
    private final ReadOnlyVariable<Float> progress;
    private final SimpleVec2i size;
    private final Direction direction;
    private final int color;

    public ProgressBar(ReadOnlyVariable<Float> progress, SimpleVec2i size, Direction direction, int color) {
        this.progress = progress;
        this.size = size;
        this.direction = direction;
        this.color = color;
    }

    @Override
    public SimpleVec2i measure(Layout layout, Theme theme) {
        return size;
    }

    @Override
    public SimpleVec2i build(Layout layout, Theme theme, BuildContext context) {
        SimpleVec2i pos = layout.getPosition(size);
        context.renderables().add((g, mx, my, pt) -> theme.drawProgress(g, pos.x(), pos.y(), size.x(), size.y(), Mth.clamp(progress.getValue(), 0f, 1f), direction, color));
        return size;
    }

    public enum Direction {RIGHT, LEFT, UP, DOWN}
}
