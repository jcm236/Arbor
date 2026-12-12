package dev.jcm.arbor.menu;

import dev.jcm.arbor.Arbor;
import dev.jcm.arbor.network.ArborNetwork;
import dev.jcm.arbor.network.MenuActionPacket;
import dev.jcm.arbor.network.SyncValuePacket;
import dev.jcm.arbor.utils.ReadOnlyVariable;
import dev.jcm.arbor.utils.Variable;
import io.netty.buffer.Unpooled;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.network.PacketDistributor;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.function.*;

public class ArborContainerMenu extends AbstractContainerMenu {

    public final Level level;
    public final MenuContext context;

    private final Map<String, IndexedDataSlot> dataSlots;
    private final List<SlotGroup> slotGroups = new ArrayList<>();
    private final UIMenu menu;
    private final List<Synced<?>> synced = new ArrayList<>();
    private final Map<String, ReadOnlyVariable<?>> syncedByName = new HashMap<>();
    private final Player player;

    public ArborContainerMenu(ArborMenuHolder holder, Inventory playerInventory, int pContainerId, MenuContext context) {
        super(holder.get(), pContainerId);
        this.player = playerInventory.player;
        this.level = playerInventory.player.level();
        this.context = context;
        this.dataSlots = new HashMap<>();
        this.menu = holder.getMenu();
        menu.setupSync(this);
    }

    public UIMenu getMenu() {
        return menu;
    }

    public void sendAction(String name) {
        ArborNetwork.CHANNEL.sendToServer(new MenuActionPacket(containerId, name));
    }

    public @NotNull Slot addSlot(@NotNull Slot slot) {
        return addSlot(slot, SlotGroup.CONTAINER);
    }

    public Slot addSlot(Slot slot, SlotGroup group) {
        Slot added = super.addSlot(slot);
        slotGroups.add(group);
        return added;
    }

    @Override
    public void sendAllDataToRemote() {
        super.sendAllDataToRemote();
        if (player instanceof ServerPlayer serverPlayer) {
            for (int i = 0; i < synced.size(); i++)
                sendIfChanged(serverPlayer, i, true);
        }
    }

    @Override
    public void broadcastChanges() {
        super.broadcastChanges();
        if (player instanceof ServerPlayer serverPlayer) {
            for (int i = 0; i < synced.size(); i++)
                sendIfChanged(serverPlayer, i, false);
        }
    }

    @Override
    public @NotNull ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;

        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();
        SlotGroup from = slotGroups.get(index);

        boolean moved = switch (from) {
            // container to player
            case CONTAINER, OUTPUT -> moveTo(stack, EnumSet.of(SlotGroup.PLAYER_MAIN, SlotGroup.PLAYER_HOTBAR), true);
            // player to container slots (swap between main inventory and hotbar if container take nuffin)
            case PLAYER_MAIN ->
                    moveTo(stack, EnumSet.of(SlotGroup.CONTAINER), false) || moveTo(stack, EnumSet.of(SlotGroup.PLAYER_HOTBAR), false);
            case PLAYER_HOTBAR ->
                    moveTo(stack, EnumSet.of(SlotGroup.CONTAINER), false) || moveTo(stack, EnumSet.of(SlotGroup.PLAYER_MAIN), false);
        };
        if (!moved) return ItemStack.EMPTY;

        if (from == SlotGroup.OUTPUT) slot.onQuickCraft(stack, original);
        if (stack.isEmpty()) slot.set(ItemStack.EMPTY);
        else slot.setChanged();

        if (stack.getCount() == original.getCount()) return ItemStack.EMPTY;
        slot.onTake(player, stack);
        return original;
    }

    private boolean moveTo(ItemStack stack, Set<SlotGroup> targets, boolean reverse) {
        List<Span> spans = spans(targets);
        if (reverse) Collections.reverse(spans);
        boolean moved = false;
        for (Span span : spans) {
            if (stack.isEmpty()) break;
            moved |= moveItemStackTo(stack, span.start(), span.end(), reverse);
        }
        return moved;
    }

    private List<Span> spans(Set<SlotGroup> wanted) {
        List<Span> spans = new ArrayList<>();
        int start = -1;
        for (int i = 0; i <= slotGroups.size(); i++) {
            boolean in = i < slotGroups.size() && wanted.contains(slotGroups.get(i)) && slots.get(i).isActive();
            if (in && start < 0) start = i;
            if (!in && start >= 0) {
                spans.add(new Span(start, i));
                start = -1;
            }
        }
        return spans;
    }

    @Override
    public boolean stillValid(Player pPlayer) {
        return menu.stillValid(this, pPlayer);
    }

    @Override
    public boolean moveItemStackTo(ItemStack stack, int startIndex, int endIndex, boolean reverseDirection) {
        return super.moveItemStackTo(stack, startIndex, endIndex, reverseDirection);
    }

    @SuppressWarnings("unchecked")
    private <T> void sendIfChanged(ServerPlayer player, int index, boolean force) {
        Synced<T> s = (Synced<T>) synced.get(index);
        T now = s.getter().get();
        T last = (T) s.lastSent()[0];
        if (!force && last != null && s.same().test(now, last)) return;
        s.lastSent()[0] = s.copy().apply(now);
        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        s.writer().accept(buf, now);
        byte[] bytes = new byte[buf.readableBytes()];
        buf.readBytes(bytes);
        ArborNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new SyncValuePacket(containerId, index, bytes));
    }

    public void addDataSlot(String name, Supplier<Integer> getter, Consumer<Integer> setter) {
        addDataSlot(name, new DataSlot() {
            @Override
            public int get() {
                return getter.get();
            }

            @Override
            public void set(int value) {
                setter.accept(value);
            }
        });
    }

    public void addDataSlot(String name, DataSlot slot) {
        if (dataSlots.containsKey(name)) {
            Arbor.LOGGER.error("Duplicated data slot key: {}", name);
            return;
        }

        dataSlots.put(name, new IndexedDataSlot(dataSlots.size(), slot));
        addDataSlot(slot);
    }

    public Optional<Supplier<Integer>> getGetterForDataSlot(String name) {
        if (!dataSlots.containsKey(name)) {
            Arbor.LOGGER.error("Unknown data slot key: {}", name);
            return Optional.empty();
        }

        return Optional.of(dataSlots.get(name).dataSlot()::get);
    }

    public <T extends BlockEntity> Optional<T> getBlockEntity(Class<T> type) {
        return getBlockPos().map(level::getBlockEntity).filter(type::isInstance).map(type::cast);
    }

    public Optional<BlockPos> getBlockPos() {
        return context instanceof MenuContext.Block b ? Optional.of(b.pos()) : Optional.empty();
    }

    public Optional<Entity> getEntity() {
        if (context instanceof MenuContext.EntityTarget e) {
            return Optional.ofNullable(level.getEntity(e.entityId()));
        }
        return Optional.empty();
    }

    public ReadOnlyVariable<Integer> syncInt(String name, Supplier<Integer> getter) {
        return sync(name, getter, FriendlyByteBuf::writeVarInt, FriendlyByteBuf::readVarInt, Objects::equals, i -> i, 0);
    }

    public <T> ReadOnlyVariable<T> sync(String name, Supplier<T> serverGetter, BiConsumer<FriendlyByteBuf, T> writer, Function<FriendlyByteBuf, T> reader, BiPredicate<T, T> same, UnaryOperator<T> copy, T initial) {
        Synced<T> s = new Synced<>(serverGetter, writer, reader, same, copy, new Variable<>(initial), new Object[1]);
        synced.add(s);
        syncedByName.put(name, s.value());
        return s.value();
    }

    public ReadOnlyVariable<String> syncString(String name, Supplier<String> getter) {
        return sync(name, getter, FriendlyByteBuf::writeUtf, FriendlyByteBuf::readUtf, Objects::equals, s -> s, "");
    }

    public ReadOnlyVariable<ItemStack> syncItem(String name, Supplier<ItemStack> getter) {
        return sync(name, getter, FriendlyByteBuf::writeItem, FriendlyByteBuf::readItem, ItemStack::matches, ItemStack::copy, ItemStack.EMPTY);
    }

    public ReadOnlyVariable<FluidStack> syncFluid(String name, Supplier<FluidStack> getter) {
        return sync(name, getter, (buf, f) -> f.writeToPacket(buf), FluidStack::readFromPacket, FluidStack::isFluidStackIdentical, FluidStack::copy, FluidStack.EMPTY);
    }

    public ReadOnlyVariable<CompoundTag> syncTag(String name, Supplier<CompoundTag> getter) {
        return sync(name, getter, FriendlyByteBuf::writeNbt, FriendlyByteBuf::readNbt, Objects::equals, CompoundTag::copy, new CompoundTag());
    }

    @SuppressWarnings("unchecked")
    public <T> ReadOnlyVariable<T> synced(String name) {
        return (ReadOnlyVariable<T>) syncedByName.get(name);
    }

    @SuppressWarnings("unchecked")
    public void receiveSynced(int index, FriendlyByteBuf buf) {
        if (index >= synced.size()) return;
        Synced<Object> s = (Synced<Object>) synced.get(index);
        s.value().setValue(s.reader().apply(buf));
    }

    public enum SlotGroup {
        PLAYER_MAIN, PLAYER_HOTBAR, CONTAINER, OUTPUT
    }

    /**
     * @param start inclusive
     * @param end   exclusive
     */
    private record Span(int start, int end) {
    }

    private record IndexedDataSlot(int index, DataSlot dataSlot) {
    }

    private record Synced<T>(Supplier<T> getter, BiConsumer<FriendlyByteBuf, T> writer,
                             Function<FriendlyByteBuf, T> reader, BiPredicate<T, T> same, UnaryOperator<T> copy,
                             Variable<T> value, Object[] lastSent) {
    }
}
