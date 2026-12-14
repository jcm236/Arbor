package dev.jcm.arbor.components.interactable;

import dev.jcm.arbor.components.base.UIComponent;
import dev.jcm.arbor.components.utils.WidgetWrapper;
import dev.jcm.arbor.layout.Layout;
import dev.jcm.arbor.theme.Theme;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Predicate;

public final class TextField implements UIComponent {

    private final Component message;
    private final Component hintText;
    private final Consumer<String> onChange;
    private final Predicate<String> validator;
    private final BiFunction<String, Integer, FormattedCharSequence> formatter;
    private final String value;
    private final int maxLength;

    public TextField(Component message, Consumer<String> onChange, Predicate<String> validator, Component hintText, BiFunction<String, Integer, FormattedCharSequence> formatter) {
        this(message, onChange, validator, hintText, formatter, "", 32);
    }

    public TextField(Component message, Consumer<String> onChange, Predicate<String> validator, Component hintText, BiFunction<String, Integer, FormattedCharSequence> formatter, String value, int maxLength) {
        this.value = value == null ? "" : value;
        this.maxLength = maxLength;
        this.message = message;
        this.onChange = onChange;
        this.validator = validator;
        this.hintText = hintText;
        this.formatter = formatter;
    }

    @Override
    public UIComponent build(Layout layout, Theme theme) {
        return new WidgetWrapper(new TextFieldWidget(
                message,
                hintText,
                onChange,
                validator,
                formatter,
                value,
                maxLength
        ));
    }

    private static final class TextFieldWidget extends EditBox {
        public TextFieldWidget(Component message, Component hintText, Consumer<String> onChange, Predicate<String> validator, BiFunction<String, Integer, FormattedCharSequence> formatter, String value, int maxLength) {
            super(Minecraft.getInstance().font, 0, 0, maxLength, 0, message);
            this.setMaxLength(maxLength);
            this.setWidth(maxLength);
            this.setValue(value);
            if (validator != null) this.setFilter(validator);
            if (hintText != null && value.isEmpty()) this.setSuggestion(hintText.getString());
            if (formatter != null) this.setFormatter(formatter);

            this.setResponder(text -> {
                if (onChange != null) {
                    onChange.accept(text);
                }

                if (!text.isEmpty()) {
                    this.setSuggestion("");
                } else {
                    if (hintText != null) this.setSuggestion(hintText.getString());
                }
            });
        }

        // hacky
        @Override
        public void setWidth(int width) {
            super.setWidth(width);
            this.setCursorPosition(this.getCursorPosition());
        }
    }

    public static final class Builder {
        private Component message;
        private Component hintText;
        private Consumer<String> onChange;
        private Predicate<String> validator;
        private BiFunction<String, Integer, FormattedCharSequence> formatter;
        private String value = "";
        private int maxLength = 32;

        public Builder() {
        }

        public Builder withValue(String value) {
            this.value = value;
            return this;
        }

        public Builder withMaxLength(int maxLength) {
            this.maxLength = maxLength;
            return this;
        }

        public Builder withMessage(Component message) {
            this.message = message;
            return this;
        }

        public Builder withHintText(Component hintText) {
            this.hintText = hintText;
            return this;
        }

        public Builder withOnChange(Consumer<String> onChange) {
            this.onChange = onChange;
            return this;
        }

        public Builder withValidator(Predicate<String> validator) {
            this.validator = validator;
            return this;
        }

        public Builder withFormatter(BiFunction<String, Integer, FormattedCharSequence> formatter) {
            this.formatter = formatter;
            return this;
        }

        public TextField build() {
            return new TextField(message == null ? Component.empty() : message, onChange, validator, hintText, formatter, value, maxLength);
        }
    }
}
