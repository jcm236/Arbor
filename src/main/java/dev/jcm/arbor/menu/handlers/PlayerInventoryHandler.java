package dev.jcm.arbor.menu.handlers;

import dev.jcm.arbor.menu.ArborContainerMenu;
import dev.jcm.arbor.utils.ReadOnlyVariable;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

public class PlayerInventoryHandler implements ISlotHandler {

    private final ReadOnlyVariable<Boolean> enabled;

    public PlayerInventoryHandler(ReadOnlyVariable<Boolean> enabled) {
        this.enabled = enabled;
    }

    @Override
    public void setupSync(ArborContainerMenu menu, Inventory playerInv, int x, int y) {
        x += 1;
        y += 1;

        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 9; j++) {
                menu.addSlot(new DisablableSlot(playerInv, j + i * 9 + 9, x + j * 18, y + i * 18, enabled), ArborContainerMenu.SlotGroup.PLAYER_MAIN);
            }
        }

        for (int i = 0; i < 9; i++) {
            // skip the space of the first 3 rows and some gap
            menu.addSlot(new DisablableSlot(playerInv, i, x + i * 18, y + 58, enabled), ArborContainerMenu.SlotGroup.PLAYER_HOTBAR);
        }
    }

    private static class DisablableSlot extends Slot {

        private final ReadOnlyVariable<Boolean> enabled;

        public DisablableSlot(Container container, int slot, int x, int y, ReadOnlyVariable<Boolean> enabled) {
            super(container, slot, x, y);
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
