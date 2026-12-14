package dev.jcm.arbor.components.display;

import dev.jcm.arbor.build.BuildContext;
import dev.jcm.arbor.components.base.PrimitiveUIComponent;
import dev.jcm.arbor.layout.Layout;
import dev.jcm.arbor.theme.Theme;
import dev.jcm.arbor.utils.SimpleVec2i;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.world.entity.LivingEntity;

import java.util.function.Supplier;

public final class EntityPreview implements PrimitiveUIComponent {
    private final Supplier<LivingEntity> entity;
    private final SimpleVec2i size;

    public EntityPreview(Supplier<LivingEntity> entity, SimpleVec2i size) {
        this.entity = entity;
        this.size = size;
    }

    @Override
    public SimpleVec2i build(Layout layout, Theme theme, BuildContext context) {
        SimpleVec2i pos = layout.getPosition(size);
        context.renderables().add((g, mx, my, pt) -> {
            LivingEntity e = entity.get();
            if (e == null) return;
            int scale = Math.round(size.y() / (e.getBbHeight() * 1.1f));
            int centerX = pos.x() + size.x() / 2;
            int feetY = pos.y() + size.y() - 2;
            float eyeY = feetY - e.getEyeHeight() * scale;
            InventoryScreen.renderEntityInInventoryFollowsMouse(g, centerX, feetY, scale, centerX - mx, eyeY - my, e);
        });
        return size;
    }

    @Override
    public SimpleVec2i measure(Layout layout, Theme theme) {
        return size;
    }
}
