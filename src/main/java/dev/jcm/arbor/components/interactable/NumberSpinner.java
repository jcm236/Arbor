package dev.jcm.arbor.components.interactable;

import dev.jcm.arbor.components.base.DynamicUIComponent;
import dev.jcm.arbor.components.base.UIComponent;
import dev.jcm.arbor.components.layout.Center;
import dev.jcm.arbor.components.layout.Row;
import dev.jcm.arbor.components.utils.Sized;
import dev.jcm.arbor.components.utils.Text;
import dev.jcm.arbor.layout.Layout;
import dev.jcm.arbor.theme.Theme;
import dev.jcm.arbor.utils.Size;
import dev.jcm.arbor.utils.Variable;
import net.minecraft.util.Mth;

public final class NumberSpinner extends DynamicUIComponent {
    private final Variable<Integer> value;
    private final int min, max, step;

    public NumberSpinner(Variable<Integer> value, int min, int max, int step) {
        this.value = value;
        this.min = min;
        this.max = max;
        this.step = step;
    }

    @Override
    public UIComponent build(Layout layout, Theme theme) {
        return new Row.Builder().withSpacing(2).build(new Sized(Size.staticSize(20, 20), new Button.Builder().withOnPress(b -> {
            set(value.getValue() - step);
            rebuild();
        }).build(new Center(new Text.Builder("-").build()))), new Sized(Size.staticSize(50, 20), new TextField.Builder().withValue(String.valueOf(value.getValue())).withValidator(s -> s.matches("-?\\d*")).withOnChange(s -> {
            try {
                set(Integer.parseInt(s));
            } catch (NumberFormatException ignored) {
            }
        }).build()), new Sized(Size.staticSize(20, 20), new Button.Builder().withOnPress(b -> {
            set(value.getValue() + step);
            rebuild();
        }).build(new Center(new Text.Builder("+").build()))));
    }

    private void set(int v) {
        value.setValue(Mth.clamp(v, min, max));
    }
}
