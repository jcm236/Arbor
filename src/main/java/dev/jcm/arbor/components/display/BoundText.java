package dev.jcm.arbor.components.display;

import dev.jcm.arbor.components.base.BoundComponent;
import dev.jcm.arbor.components.base.UIComponent;
import dev.jcm.arbor.layout.Layout;
import dev.jcm.arbor.theme.Theme;
import dev.jcm.arbor.utils.ReadOnlyVariable;

import java.util.function.Function;

/**
 * Text that follows a variable.
 */
public final class BoundText<T> extends BoundComponent<T> {
    private final Function<T, String> format;

    public BoundText(ReadOnlyVariable<T> value, Function<T, String> format) {
        super(value);
        this.format = format;
    }

    @Override
    protected UIComponent buildFor(T current, Layout layout, Theme theme) {
        return new Text.Builder(format.apply(current)).build();
    }
}
