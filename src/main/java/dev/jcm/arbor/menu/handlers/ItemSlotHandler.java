package dev.jcm.arbor.menu.handlers;

import dev.jcm.arbor.menu.ArborContainerMenu;
import dev.jcm.arbor.utils.ReadOnlyVariable;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.SlotItemHandler;
import org.jetbrains.annotations.NotNull;

public class ItemSlotHandler implements ISlotHandler {

    private final IItemHandler inventory;
    private final int index;
    private final ReadOnlyVariable<Boolean> enabled;
    private final ArborContainerMenu.SlotGroup group;

    public ItemSlotHandler(IItemHandler inventory, int index, ReadOnlyVariable<Boolean> enabled, ArborContainerMenu.SlotGroup group) {
        this.inventory = inventory;
        this.index = index;
        this.enabled = enabled;
        this.group = group;
    }

    public ItemSlotHandler(IItemHandler inventory, int index, ReadOnlyVariable<Boolean> enabled) {
        this(inventory, index, enabled, ArborContainerMenu.SlotGroup.CONTAINER);
    }

    @Override
    public void setupSync(ArborContainerMenu menu, Inventory playerInv, int x, int y) {
        menu.addSlot(new DisablableSlot(inventory, index, x + 1, y + 1, enabled), group);
    }

    private static class DisablableSlot extends SlotItemHandler {
        private final ReadOnlyVariable<Boolean> enabled;

        public DisablableSlot(IItemHandler itemHandler, int index, int xPosition, int yPosition, ReadOnlyVariable<Boolean> enabled) {
            super(itemHandler, index, xPosition, yPosition);
            this.enabled = enabled;
        }

        @Override
        public boolean isActive() {
            return enabled.getValue();
        }

        @Override
        public boolean mayPlace(@NotNull ItemStack stack) {
            return enabled.getValue() && super.mayPlace(stack);
        }

        @Override
        public boolean mayPickup(Player playerIn) {
            return enabled.getValue() && super.mayPickup(playerIn);
        }
    }
}
