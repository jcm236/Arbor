package dev.jcm.arbor.components.interactable;

import dev.jcm.arbor.build.BuildContext;
import dev.jcm.arbor.build.UIBuilder;
import dev.jcm.arbor.components.base.PrimitiveUIComponent;
import dev.jcm.arbor.components.base.UIComponent;
import dev.jcm.arbor.components.layout.Center;
import dev.jcm.arbor.components.layout.Sized;
import dev.jcm.arbor.layout.Axis;
import dev.jcm.arbor.layout.Layout;
import dev.jcm.arbor.theme.Theme;
import dev.jcm.arbor.utils.*;
import net.minecraft.client.gui.ComponentPath;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.navigation.FocusNavigationEvent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

import java.util.function.Consumer;

public final class Button implements PrimitiveUIComponent, GuiEventListener {

    private static final int PAD_X = 8;
    private static final int MIN_HEIGHT = 20; // same as vanilla buttons
    private final Consumer<Integer> onPress;
    private final UIComponent child;
    private final FlexSizeBehaviour sizeBehaviour;
    private int width;
    private int height;
    private int x;
    private int y;
    private boolean focus;

    public Button(Consumer<Integer> onPress, UIComponent child, FlexSizeBehaviour sizeBehaviour) {
        this.onPress = onPress;
        this.child = child;
        this.sizeBehaviour = sizeBehaviour;
    }

    @Override
    public SimpleVec2i measure(Layout layout, Theme theme) {
        return sizeOf(layout, theme);
    }

    @Override
    public SimpleVec2i build(Layout layout, Theme theme, BuildContext buildContext) {
        SimpleVec2i size = sizeOf(layout, theme);
        width = size.x();
        height = size.y();
        x = layout.getPosition(Axis.HORIZONTAL, width);
        y = layout.getPosition(Axis.VERTICAL, height);

        buildContext.renderables().add((graphics, pMouseX, pMouseY, pPartialTicks) -> theme.drawButton(graphics, x, y, width, height, pPartialTicks, pMouseX, pMouseY, getInteractableState(pMouseX, pMouseY)));

        // The child gets exactly the button's box, centred, so labels sit in the middle.
        UIBuilder.build(new Layout(width, height, x, y), theme, new Center(child), buildContext);
        return size;
    }

    private InteractableState getInteractableState(int pMouseX, int pMouseY) {
        if (onPress == null) {
            return InteractableState.DISABLED;
        } else if (isHovered(pMouseX, pMouseY) || isFocused()) {
            return InteractableState.HOVERED;
        }

        return InteractableState.IDLE;
    }

    private boolean isHovered(int pMouseX, int pMouseY) {
        return pMouseX >= x && pMouseX < x + width && pMouseY >= y && pMouseY < y + height;
    }

    private SimpleVec2i sizeOf(Layout layout, Theme theme) {
        if (sizeBehaviour == FlexSizeBehaviour.MAX) return layout.getSize();
        SimpleVec2i content = UIBuilder.measure(layout, theme, child);
        int w = Math.min(content.x() + PAD_X * 2, layout.getWidth());
        int h = Math.min(Math.max(content.y(), MIN_HEIGHT), layout.getHeight());
        return new SimpleVec2i(w, h);
    }

    @Override
    public boolean mouseClicked(double pMouseX, double pMouseY, int pButton) {
        if (onPress != null && isHovered((int) pMouseX, (int) pMouseY)) {
            onPress.accept(pButton);
            ClientSoundHelper.playButtonClick();
            return true;
        }

        return false;
    }

    @Override
    public boolean keyPressed(int key, int scanCode, int modifiers) {
        if (!isFocused() || onPress == null) return false;
        if (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER || key == GLFW.GLFW_KEY_SPACE) {
            onPress.accept(0);
            ClientSoundHelper.playButtonClick();
            return true;
        }
        return false;
    }

    @Override
    public @Nullable ComponentPath nextFocusPath(@NotNull FocusNavigationEvent event) {
        return onPress != null && !isFocused() ? ComponentPath.leaf(this) : null;
    }

    public static final class Builder {
        private Consumer<Integer> onPress;
        private FlexSizeBehaviour sizeBehaviour = FlexSizeBehaviour.MIN;
        private Size size;

        public Builder() {
        }

        public Builder withOnPress(Consumer<Integer> onPress) {
            this.onPress = onPress;
            return this;
        }

        /**
         * Sets size of button. Overrides the size behaviour as MAX
         */
        public Builder withSize(Size size) {
            this.size = size;
            return this;
        }

        public Builder withSizeBehaviour(FlexSizeBehaviour sizeBehaviour) {
            this.sizeBehaviour = sizeBehaviour;
            return this;
        }

        public UIComponent build(UIComponent child) {
            if (size == null) return new Button(onPress, child, sizeBehaviour);
            return new Sized(size, new Button(onPress, child, FlexSizeBehaviour.MAX));
        }
    }

    @Override
    public void setFocused(boolean pFocused) {
        focus = pFocused;
    }


    @Override
    public boolean isFocused() {
        return focus;
    }


}
