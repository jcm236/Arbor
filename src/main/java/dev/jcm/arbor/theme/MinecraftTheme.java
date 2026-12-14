package dev.jcm.arbor.theme;

import dev.jcm.arbor.Arbor;
import dev.jcm.arbor.layout.Direction;
import dev.jcm.arbor.utils.Color;
import dev.jcm.arbor.utils.InteractableState;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipPositioner;
import net.minecraft.client.gui.screens.inventory.tooltip.TooltipRenderUtil;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.joml.Vector2i;
import org.joml.Vector2ic;

import java.util.List;
import java.util.Optional;

public class MinecraftTheme implements Theme {
    public static final Theme INSTANCE = new MinecraftTheme();

    private static final ResourceLocation TEXTURE = new ResourceLocation(Arbor.MOD_ID, "textures/gui/container.png");
    private static final ResourceLocation SLOT_TEXTURE = new ResourceLocation(Arbor.MOD_ID, "textures/gui/slot.png");
    private static final ResourceLocation SLIDER_TEXTURE = new ResourceLocation("textures/gui/slider.png");

    private static final Color TEXT = new Color(0xFFE8E8E8);

    @Override
    public void drawButton(GuiGraphics graphics, int x, int y, int width, int height, float partialTicks, int mouseX, int mouseY, InteractableState state) {
        graphics.blitWithBorder(TEXTURE, x, y, 0, 166 + state.getNumber() * 20, width, height, 200, 20, 2, 3, 2, 2);
    }

    @Override
    public void drawContainer(GuiGraphics graphics, int x, int y, int width, int height, float partialTicks, int mouseX, int mouseY) {
        graphics.blitWithBorder(TEXTURE, x, y, 0, 0, width, height, 176, 166, 4);
    }

    @Override
    public void drawScrollbar(GuiGraphics graphics, int x, int y, int width, int height, float partialTicks, int mouseX, int mouseY) {
        graphics.fill(x, y, x + width, y + height, 0xFF8B8B8B);
        graphics.fill(x, y, x + width - 1, y + height - 1, 0xFFC6C6C6);
    }

    @Override
    public void drawProgress(GuiGraphics g, int x, int y, int w, int h, float progress, Direction direction, int color) {
        g.fill(x, y, x + w, y + h, 0xFF373737);
        int fw = Math.round(w * progress), fh = Math.round(h * progress);
        switch (direction) {
            case RIGHT -> g.fill(x, y, x + fw, y + h, color);
            case LEFT -> g.fill(x + w - fw, y, x + w, y + h, color);
            case UP -> g.fill(x, y + h - fh, x + w, y + h, color);
            case DOWN -> g.fill(x, y, x + w, y + fh, color);
        }
    }

    @Override
    public void drawTank(GuiGraphics g, int x, int y, int w, int h) {
        g.fill(x, y, x + w, y + h, 0xFF373737);
        g.fill(x + 1, y + 1, x + w, y + h, 0xFFFFFFFF);
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, 0xFF8B8B8B);
    }

    @Override
    public void drawEnergy(GuiGraphics g, int x, int y, int w, int h, float fill) {
        drawTank(g, x, y, w, h);
        int innerX = x + 1, innerY = y + 1, innerW = w - 2, innerH = h - 2;
        g.fill(innerX, innerY, innerX + innerW, innerY + innerH, 0xFF2A0A0A); // dark empty part

        int filled = Math.round(innerH * fill);
        if (filled <= 0) return;
        int top = innerY + innerH - filled;
        g.fillGradient(innerX, top, innerX + innerW, innerY + innerH, 0xFFFF5040, 0xFF8A1010);
        g.fill(innerX, top, innerX + innerW, top + 1, 0xFFFFA090);
    }

    @Override
    public void drawSlider(double sliderValue, GuiGraphics graphics, int x, int y, int width, int height, float partialTicks, int mouseX, int mouseY, boolean hoveredOrFocused) {
        graphics.blitNineSliced(SLIDER_TEXTURE, x, y, width, height, 20, 4, 200, 20, 0, 0);
        graphics.blitNineSliced(SLIDER_TEXTURE, x + (int) (sliderValue * (width - 8)), y, 8, height, 20, 4, 200, 20, 0, hoveredOrFocused ? 60 : 40);
    }

    @Override
    public void drawTooltip(GuiGraphics graphics, int mouseX, int mouseY, Font font, List<ClientTooltipComponent> tooltips, Optional<ClientTooltipPositioner> positioner) {
        renderTooltipInternal(graphics, font, tooltips, mouseX, mouseY, positioner.orElse(this::positionTooltip));
    }

    @Override
    public void drawSlot(GuiGraphics graphics, int x, int y) {
        graphics.blit(SLOT_TEXTURE, x, y, 0, 0, 18, 18, 18, 18);
    }

    @Override
    public Color getTextColor() {
        return TEXT;
    }

    // Copied from GuiGraphics
    private void renderTooltipInternal(GuiGraphics graphics, Font pFont, List<ClientTooltipComponent> pComponents, int pMouseX, int pMouseY, ClientTooltipPositioner pTooltipPositioner) {
        if (!pComponents.isEmpty()) {
            net.minecraftforge.client.event.RenderTooltipEvent.Pre preEvent = net.minecraftforge.client.ForgeHooksClient.onRenderTooltipPre(ItemStack.EMPTY, graphics, pMouseX, pMouseY, graphics.guiWidth(), graphics.guiHeight(), pComponents, pFont, pTooltipPositioner);
            if (preEvent.isCanceled()) return;
            int i = 0;
            int j = pComponents.size() == 1 ? -2 : 0;

            for (ClientTooltipComponent clienttooltipcomponent : pComponents) {
                int k = clienttooltipcomponent.getWidth(preEvent.getFont());
                if (k > i) {
                    i = k;
                }

                j += clienttooltipcomponent.getHeight();
            }

            int i2 = i;
            int j2 = j;
            Vector2ic vector2ic = pTooltipPositioner.positionTooltip(graphics.guiWidth(), graphics.guiHeight(), preEvent.getX(), preEvent.getY(), i2, j2);
            int l = vector2ic.x();
            int i1 = vector2ic.y();
            graphics.pose().pushPose();
            int j1 = 400;
            net.minecraftforge.client.event.RenderTooltipEvent.Color colorEvent = net.minecraftforge.client.ForgeHooksClient.onRenderTooltipColor(ItemStack.EMPTY, graphics, l, i1, preEvent.getFont(), pComponents);
            graphics.drawManaged(() -> TooltipRenderUtil.renderTooltipBackground(graphics, l, i1, i2, j2, 400, colorEvent.getBackgroundStart(), colorEvent.getBackgroundEnd(), colorEvent.getBorderStart(), colorEvent.getBorderEnd()));
            graphics.pose().translate(0.0F, 0.0F, 400.0F);
            int k1 = i1;

            for (int l1 = 0; l1 < pComponents.size(); ++l1) {
                ClientTooltipComponent clienttooltipcomponent1 = pComponents.get(l1);
                clienttooltipcomponent1.renderText(preEvent.getFont(), l, k1, graphics.pose().last().pose(), graphics.bufferSource());
                k1 += clienttooltipcomponent1.getHeight() + (l1 == 0 ? 2 : 0);
            }

            k1 = i1;

            for (int k2 = 0; k2 < pComponents.size(); ++k2) {
                ClientTooltipComponent clienttooltipcomponent2 = pComponents.get(k2);
                clienttooltipcomponent2.renderImage(preEvent.getFont(), l, k1, graphics);
                k1 += clienttooltipcomponent2.getHeight() + (k2 == 0 ? 2 : 0);
            }

            graphics.pose().popPose();
        }
    }

    private Vector2ic positionTooltip(int screenWidth, int screenHeight, int pMouseX, int pMouseY, int pWidth, int pHeight) {
        Vector2i vector2i = (new Vector2i(pMouseX, pMouseY)).add(12, -12);
        this.positionTooltip(screenWidth, screenHeight, vector2i, pWidth, pHeight);
        return vector2i;
    }

    private void positionTooltip(int screenWidth, int screenHeight, Vector2i pPosition, int pWidth, int pHeight) {
        if (pPosition.x + pWidth > screenWidth) {
            pPosition.x = Math.max(pPosition.x - 24 - pWidth, 4);
        }

        int i = pHeight + 3;
        if (pPosition.y + i > screenHeight) {
            pPosition.y = screenHeight - i;
        }
    }
}
