package dev.jcm.arbor.components.display;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.jcm.arbor.build.BuildContext;
import dev.jcm.arbor.components.base.PrimitiveUIComponent;
import dev.jcm.arbor.layout.Layout;
import dev.jcm.arbor.theme.Theme;
import dev.jcm.arbor.utils.ReadOnlyVariable;
import dev.jcm.arbor.utils.SimpleVec2i;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions;
import net.minecraftforge.fluids.FluidStack;

import java.util.List;

public final class FluidTank implements PrimitiveUIComponent {
    private final ReadOnlyVariable<FluidStack> fluid;
    private final int capacity;
    private final SimpleVec2i size;

    public FluidTank(ReadOnlyVariable<FluidStack> fluid, int capacity, SimpleVec2i size) {
        this.fluid = fluid;
        this.capacity = capacity;
        this.size = size;
    }

    @Override
    public SimpleVec2i measure(Layout layout, Theme theme) {
        return size;
    }

    @Override
    public SimpleVec2i build(Layout layout, Theme theme, BuildContext context) {
        SimpleVec2i pos = layout.getPosition(size);
        context.renderables().add((g, mx, my, pt) -> {
            theme.drawTank(g, pos.x(), pos.y(), size.x(), size.y());
            FluidStack stack = fluid.getValue();
            if (stack.isEmpty()) return;

            int left = pos.x() + 1, top = pos.y() + 1, w = size.x() - 2, h = size.y() - 2;
            IClientFluidTypeExtensions ext = IClientFluidTypeExtensions.of(stack.getFluid());
            TextureAtlasSprite sprite = Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(ext.getStillTexture(stack));
            int tint = ext.getTintColor(stack);
            int filled = Math.round(h * Math.min(1f, stack.getAmount() / (float) capacity));
            int bottom = top + h;

            g.enableScissor(left, bottom - filled, left + w, bottom);
            RenderSystem.setShaderColor((tint >> 16 & 255) / 255f, (tint >> 8 & 255) / 255f, (tint & 255) / 255f, (tint >>> 24) / 255f);
            for (int ty = bottom - 16; ty > bottom - filled - 16; ty -= 16) {
                for (int tx = left; tx < left + w; tx += 16) {
                    g.blit(tx, ty, 0, 16, 16, sprite);
                }
            }
            RenderSystem.setShaderColor(1, 1, 1, 1);
            g.disableScissor();
        });
        context.tooltips().add((g, mx, my, pt) -> {
            FluidStack stack = fluid.getValue();
            if (!stack.isEmpty() && SimpleVec2i.within(mx, my, pos, size)) {
                g.renderComponentTooltip(Minecraft.getInstance().font, List.of(stack.getDisplayName(), Component.literal(stack.getAmount() + " / " + capacity + " mB")), mx, my);
            }
        });
        return size;
    }
}
