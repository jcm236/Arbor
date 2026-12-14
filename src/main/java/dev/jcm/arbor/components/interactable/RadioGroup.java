package dev.jcm.arbor.components.interactable;

import dev.jcm.arbor.components.base.BoundComponent;
import dev.jcm.arbor.components.base.UIComponent;
import dev.jcm.arbor.components.layout.Column;
import dev.jcm.arbor.components.display.Text;
import dev.jcm.arbor.layout.Layout;
import dev.jcm.arbor.theme.Theme;
import dev.jcm.arbor.utils.SimpleVec2i;
import dev.jcm.arbor.utils.Variable;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;

public final class RadioGroup<T> extends BoundComponent<T> {
    private final List<T> options;
    private final Function<T, Component> label;
    private final Variable<T> selected;

    public RadioGroup(List<T> options, Function<T, Component> label, Variable<T> selected) {
        super(selected);
        this.options = options;
        this.label = label;
        this.selected = selected;
    }

    @Override
    protected UIComponent buildFor(T current, Layout layout, Theme theme) {
        List<UIComponent> rows = new ArrayList<>();
        for (T option : options) {
            boolean on = Objects.equals(option, current);
            rows.add(new Button.Builder()
                    .withSize(max -> new SimpleVec2i(max.x(), 16))
                    .withOnPress(b -> {
                        selected.setValue(option);
                        rebuild();
                    })
                    .build(new Text.Builder(Component.literal(on ? "● " : "○ ").append(label.apply(option))).build()));
        }
        return new Column.Builder().withSpacing(2).build(rows);
    }
}