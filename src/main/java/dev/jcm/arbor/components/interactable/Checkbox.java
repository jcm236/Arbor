package dev.jcm.arbor.components.interactable;

import dev.jcm.arbor.components.base.BoundComponent;
import dev.jcm.arbor.components.base.UIComponent;
import dev.jcm.arbor.components.layout.Sized;
import dev.jcm.arbor.components.utils.WidgetWrapper;
import dev.jcm.arbor.layout.Layout;
import dev.jcm.arbor.theme.Theme;
import dev.jcm.arbor.utils.Size;
import dev.jcm.arbor.utils.Variable;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

public final class Checkbox extends BoundComponent<Boolean> {
    private final Component label;
    private final Variable<Boolean> checked;
    private final Size size;

    private Checkbox(Component label, Variable<Boolean> checked, Size size) {
        super(checked);
        this.label = label;
        this.checked = checked;
        this.size = size;
    }

    @Override
    protected UIComponent buildFor(Boolean current, Layout layout, Theme theme) {
        WidgetWrapper wrapper = new WidgetWrapper(new net.minecraft.client.gui.components.Checkbox(0, 0, 0, 20, label, current) {
            @Override
            public void onPress() {
                super.onPress();
                checked.setValue(selected());
                acceptCurrent(); // the vanilla box already shows the new state, no rebuild needed
            }
        });
        Size natural = Size.staticSize(24 + Minecraft.getInstance().font.width(label), 20);
        return new Sized(size == null ? natural : size, wrapper);
    }

    public static final class Builder {
        private final Component label;
        private final Variable<Boolean> checked;
        private Size size;

        public Builder(Component label, Variable<Boolean> checked) {
            this.label = label;
            this.checked = checked;
        }

        public Builder withSize(Size size) {
            this.size = size;
            return this;
        }

        public Checkbox build() {
            return new Checkbox(label, checked, size);
        }
    }
}