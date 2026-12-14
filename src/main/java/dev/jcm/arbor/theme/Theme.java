package dev.jcm.arbor.theme;

import dev.jcm.arbor.layout.Direction;
import dev.jcm.arbor.utils.Color;
import dev.jcm.arbor.utils.InteractableState;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipPositioner;

import java.util.List;
import java.util.Optional;

public interface Theme {
    void drawButton(GuiGraphics graphics, int x, int y, int width, int height, float partialTicks, int mouseX, int mouseY, InteractableState state);

    void drawContainer(GuiGraphics graphics, int x, int y, int width, int height, float partialTicks, int mouseX, int mouseY);

    void drawScrollbar(GuiGraphics graphics, int x, int y, int width, int height, float partialTicks, int mouseX, int mouseY);

    void drawProgress(GuiGraphics g, int x, int y, int w, int h, float progress, Direction direction, int color);

    void drawTank(GuiGraphics g, int x, int y, int w, int h);

    void drawEnergy(GuiGraphics g, int x, int y, int w, int h, float fill);

    void drawSlider(double sliderValue, GuiGraphics graphics, int x, int y, int width, int height, float partialTicks, int mouseX, int mouseY, boolean isHoveredOrFocused);

    void drawTooltip(GuiGraphics graphics, int mouseX, int mouseY, Font font, List<ClientTooltipComponent> tooltips, Optional<ClientTooltipPositioner> positioner);

    void drawSlot(GuiGraphics graphics, int x, int y);

    Color getTextColor();
}
