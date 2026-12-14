package dev.jcm.arbor.components.interactable;

import dev.jcm.arbor.components.base.BoundComponent;
import dev.jcm.arbor.components.base.UIComponent;
import dev.jcm.arbor.components.display.Text;
import dev.jcm.arbor.layout.Layout;
import dev.jcm.arbor.theme.Theme;
import dev.jcm.arbor.utils.Variable;
import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.function.Function;

public final class CycleButton<V> extends BoundComponent<V> {
    private final List<V> options;
    private final Function<V, Component> label;
    private final Variable<V> selected;

    public CycleButton(List<V> options, Function<V, Component> label, Variable<V> selected) {
        super(selected);
        this.options = options;
        this.label = label;
        this.selected = selected;
    }

    public static CycleButton<Boolean> trueFalse(Variable<Boolean> value) {
        return new CycleButton<>(List.of(true, false), b -> Component.literal(b ? "True" : "False"), value);
    }

    public static CycleButton<Boolean> onOff(Variable<Boolean> value) {
        return new CycleButton<>(List.of(true, false), b -> Component.literal(b ? "On" : "Off"), value);
    }

    @Override
    protected UIComponent buildFor(V current, Layout layout, Theme theme) {
        int index = Math.max(0, options.indexOf(current));
        return new Button.Builder().withOnPress(mouseButton -> {
            int step = mouseButton == 1 ? options.size() - 1 : 1; // right-click goes back
            selected.setValue(options.get((index + step) % options.size()));
            rebuild();
        }).build(new Text.Builder(label.apply(options.get(index))).build());
    }
}