package dev.jcm.arbortest.tests;

import dev.jcm.arbor.components.base.UIComponent;
import dev.jcm.arbor.components.display.BoundText;
import dev.jcm.arbor.components.display.Text;
import dev.jcm.arbor.components.interactable.*;
import dev.jcm.arbor.components.layout.Center;
import dev.jcm.arbor.components.layout.Column;
import dev.jcm.arbor.components.layout.Row;
import dev.jcm.arbor.components.layout.Sized;
import dev.jcm.arbor.layout.Layout;
import dev.jcm.arbor.theme.Theme;
import dev.jcm.arbor.utils.Size;
import dev.jcm.arbor.utils.Variable;
import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.Random;

public class TestInputs implements UIComponent {

    private final Variable<Boolean> enabled = new Variable<>(true);
    private final Variable<Integer> count = new Variable<>(5);
    private final Variable<Mode> mode = new Variable<>(Mode.OFF);
    private final Random random = new Random();

    @Override
    public UIComponent build(Layout layout, Theme theme) {
        return new Center(new Row.Builder().withSpacing(16).build(
                new Column.Builder().withSpacing(6).build(
                        new Checkbox.Builder(Component.literal("Enabled"), enabled).build(),
                        new NumberSpinner(count, 0, 64, 1),
                        new CycleButton<>(List.of(Mode.values()), m -> Component.literal("Mode: " + m), mode),
                        new Sized(Size.staticSize(100, 52),
                                new RadioGroup<>(List.of(Mode.values()), m -> Component.literal(m.name()), mode))
                ),
                new Column.Builder().withSpacing(6).build(
                        new BoundText<>(enabled, v -> "enabled = " + v),
                        new BoundText<>(count, v -> "count = " + v),
                        new BoundText<>(mode, v -> "mode = " + v),
                        new Button.Builder()
                                .withSize(Size.staticSize(120, 20))
                                .withOnPress(b -> {
                                    enabled.setValue(random.nextBoolean());
                                    count.setValue(random.nextInt(65));
                                    mode.setValue(Mode.values()[random.nextInt(Mode.values().length)]);
                                })
                                .build(new Text.Builder("Randomize from code").build())
                )
        ));
    }

    enum Mode {OFF, LOW, HIGH}
}
