package dev.jcm.arbor.components.base;

import dev.jcm.arbor.layout.Layout;
import dev.jcm.arbor.theme.Theme;
import dev.jcm.arbor.utils.ReadOnlyVariable;

import java.util.Objects;

/**
 * A dynamic component that shows one variable and rebuilds whenever its value changes.
 */
public abstract class BoundComponent<T> extends DynamicUIComponent {

    protected final ReadOnlyVariable<T> value;
    private T shown;
    private boolean built;

    protected BoundComponent(ReadOnlyVariable<T> value) {
        this.value = value;
    }

    @Override
    public void tick() {
        if (!built || !Objects.equals(shown, value.getValue())) rebuild();
    }

    @Override
    public final UIComponent build(Layout layout, Theme theme) {
        shown = value.getValue();
        built = true;
        return buildFor(shown, layout, theme);
    }

    /**
     * Build the contents for this value.
     */
    protected abstract UIComponent buildFor(T current, Layout layout, Theme theme);

    /**
     * Treat the variable's current value as already shown, so the next tick doesn't rebuild.
     * Use it when the component itself made the change and already displays it, e.g. typing in a text field.
     */
    protected final void acceptCurrent() {
        shown = value.getValue();
    }
}
