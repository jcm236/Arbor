package dev.jcm.arbor.components.interactable;

import dev.jcm.arbor.components.base.DynamicUIComponent;
import dev.jcm.arbor.components.base.UIComponent;
import dev.jcm.arbor.components.layout.Center;
import dev.jcm.arbor.components.utils.Text;
import dev.jcm.arbor.layout.Layout;
import dev.jcm.arbor.theme.Theme;
import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;

public final class CycleButton<V> extends DynamicUIComponent {
    private final List<V> options;
    private final Function<V, Component> label;
    private final Consumer<V> onChange;
    private int index;

    public CycleButton(List<V> options, Function<V, Component> label, V current, Consumer<V> onChange) {
        this.options = options;
        this.label = label;
        this.onChange = onChange;
        this.index = Math.max(0, options.indexOf(current));
    }

    public static CycleButton<Boolean> trueFalse(boolean initial, Consumer<Boolean> onChange) {
        return new CycleButton<>(List.of(true, false), (b) -> Component.literal(b ? "True" : "False"), initial, onChange);
    }

    public static CycleButton<Boolean> onOff(boolean initial, Consumer<Boolean> onChange) {
        return new CycleButton<>(List.of(true, false), (b) -> Component.literal(b ? "On" : "Off"), initial, onChange);
    }

    @Override
    public UIComponent build(Layout layout, Theme theme) {
        return new Button.Builder().withOnPress(mouseButton -> {
            int step = mouseButton == 1 ? options.size() - 1 : 1;   // right-click goes back
            index = (index + step) % options.size();
            onChange.accept(options.get(index));
            rebuild();
        }).build(new Center(new Text.Builder(label.apply(options.get(index))).build()));
    }
}
