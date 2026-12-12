package dev.jcm.arbor.menu.handlers;

import dev.jcm.arbor.menu.ArborContainerMenu;
import net.minecraft.world.entity.player.Inventory;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.SlotItemHandler;

public record SlotGridHandler(IItemHandler inventory, int firstIndex, int columns, int rows,
                              ArborContainerMenu.SlotGroup group) implements ISlotHandler {
    @Override
    public void setupSync(ArborContainerMenu menu, Inventory playerInv, int x, int y) {
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < columns; c++) {
                menu.addSlot(new SlotItemHandler(inventory, firstIndex + c + r * columns, x + 1 + c * 18, y + 1 + r * 18), group);
            }
        }
    }
}
