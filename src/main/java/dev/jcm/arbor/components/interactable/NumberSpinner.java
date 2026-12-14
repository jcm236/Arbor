package dev.jcm.arbor.components.interactable;

import dev.jcm.arbor.components.base.BoundComponent;
import dev.jcm.arbor.components.base.UIComponent;
import dev.jcm.arbor.components.layout.Row;
import dev.jcm.arbor.components.layout.Sized;
import dev.jcm.arbor.components.display.Text;
import dev.jcm.arbor.layout.Layout;
import dev.jcm.arbor.theme.Theme;
import dev.jcm.arbor.utils.Size;
import dev.jcm.arbor.utils.Variable;
import net.minecraft.util.Mth;

public final class NumberSpinner extends BoundComponent<Integer> {
    private final Variable<Integer> number;
    private final int min, max, step;

    public NumberSpinner(Variable<Integer> number, int min, int max, int step) {
        super(number);
        this.number = number;
        this.min = min;
        this.max = max;
        this.step = step;
    }

    @Override
    protected UIComponent buildFor(Integer current, Layout layout, Theme theme) {
        return new Row.Builder().withSpacing(2).build(stepButton("-", -step), new Sized(Size.staticSize(50, 20), new TextField.Builder().withValue(String.valueOf(current)).withValidator(s -> s.matches("-?\\d*")).withOnChange(this::typed).build()), stepButton("+", step));
    }

    private UIComponent stepButton(String label, int delta) {
        return new Button.Builder().withSize(Size.staticSize(20, 20)).withOnPress(b -> {
            number.setValue(Mth.clamp(number.getValue() + delta, min, max));
            rebuild();
        }).build(new Text.Builder(label).build());
    }

    private void typed(String text) {
        int parsed;
        try {
            parsed = Integer.parseInt(text);
        } catch (NumberFormatException e) {
            return;
        }
        int clamped = Mth.clamp(parsed, min, max);
        number.setValue(clamped);
        if (clamped == parsed) {
            acceptCurrent();
        } else {
            rebuild();
        }
    }
}