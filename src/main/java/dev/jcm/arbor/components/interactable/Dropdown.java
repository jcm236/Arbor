package dev.jcm.arbor.components.interactable;

import dev.jcm.arbor.components.base.DynamicUIComponent;
import dev.jcm.arbor.components.base.UIComponent;
import dev.jcm.arbor.components.layout.Center;
import dev.jcm.arbor.components.overlay.ContextMenu;
import dev.jcm.arbor.components.display.Text;
import dev.jcm.arbor.layout.Axis;
import dev.jcm.arbor.layout.Layout;
import dev.jcm.arbor.theme.Theme;
import dev.jcm.arbor.utils.SimpleVec2i;
import dev.jcm.arbor.utils.Variable;
import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.function.Function;

public final class Dropdown<T> extends DynamicUIComponent {
    private final List<T> options;
    private final Function<T, Component> label;
    private final Variable<T> selected;

    public Dropdown(List<T> options, Function<T, Component> label, Variable<T> selected) {
        this.options = options;
        this.label = label;
        this.selected = selected;
    }

    @Override
    public UIComponent build(Layout layout, Theme theme) {
        int x = layout.getPosition(Axis.HORIZONTAL, layout.getWidth());
        int y = layout.getPosition(Axis.VERTICAL, layout.getHeight());
        SimpleVec2i below = new SimpleVec2i(x, y + layout.getHeight());

        return new Button.Builder().withOnPress(b -> ContextMenu.open(below, options.stream()
                        .map(o -> new ContextMenu.Item(label.apply(o), () -> {
                            selected.setValue(o);
                            rebuild();
                        }))
                        .toList()))
                .build(new Center(new Text.Builder(label.apply(selected.getValue()).copy().append(" ▾")).build()));
    }
}
