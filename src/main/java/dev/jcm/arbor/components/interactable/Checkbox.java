package dev.jcm.arbor.components.interactable;

import dev.jcm.arbor.components.base.UIComponent;
import dev.jcm.arbor.components.utils.Sized;
import dev.jcm.arbor.components.utils.WidgetWrapper;
import dev.jcm.arbor.layout.Layout;
import dev.jcm.arbor.theme.Theme;
import dev.jcm.arbor.utils.Size;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

import java.util.function.Consumer;

public final class Checkbox implements UIComponent {
    private final Component label;
    private final boolean initial;
    private final Consumer<Boolean> onChange;
    private Size size;

    public Checkbox(Component label, boolean initial, Consumer<Boolean> onChange) {
        this.label = label;
        this.initial = initial;
        this.onChange = onChange;
    }

    public void withSize(Size size) {
        this.size = size;
    }

    @Override
    public UIComponent build(Layout layout, Theme theme) {
        WidgetWrapper wrapper = new WidgetWrapper(new net.minecraft.client.gui.components.Checkbox(0, 0, 0, 20, label, initial) {
            @Override
            public void onPress() {
                super.onPress();
                onChange.accept(selected());
            }
        });
        Size defaultSize = Size.staticSize(24 + Minecraft.getInstance().font.width(label), 20);
        return new Sized(size == null ? defaultSize : size, wrapper);
    }
}