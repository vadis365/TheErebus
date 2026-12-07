package erebus.inventory.server;

import erebus.registries.client.ModMenuTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

public class ColossalCrateMenu extends AbstractContainerMenu {
    private final @Nullable ColossalCrateInventory storage;
    public int page = 1;

    public ColossalCrateMenu(int id, Inventory inventory) {
        this(id, inventory, BlockPos.ZERO);
    }

    public ColossalCrateMenu(int id, Inventory inventory, BlockPos anchor) {
        super(ModMenuTypes.COLOSSAL_CRATE.get(), id);
        var level = inventory.player.level();
        storage = level.isClientSide() ? null : ColossalCrateInventory.find(level, anchor);
        // Client slots hold only the visible page; incoming item packets must not depend on page-data packet order.
        Container visible = storage != null ? new PageContainer(storage) : new SimpleContainer(72);
        for (int slot = 0; slot < 72; slot++) {
            addSlot(new Slot(visible, slot, 8 + slot % 12 * 18, 18 + slot / 12 * 18) {
                @Override
                public boolean mayPlace(@NonNull ItemStack stack) {
                    return stack.canFitInsideContainerItems();
                }
            });
        }
        for (int row = 0; row < 3; row++)
            for (int column = 0; column < 9; column++)
                addSlot(new Slot(inventory, column + row * 9 + 9, 35 + column * 18, 138 + row * 18));
        for (int slot = 0; slot < 9; slot++) addSlot(new Slot(inventory, slot, 35 + slot * 18, 196));
        addDataSlot(new DataSlot() {
            @Override
            public int get() {
                return page;
            }

            @Override
            public void set(int value) {
                changePage(value);
            }
        });
    }

    public void changePage(int requested) {
        if (requested >= 1 && requested <= 3) page = requested;
    }

    @Override
    public boolean stillValid(Player player) {
        return player.level().isClientSide() || storage != null && storage.stillValid(player);
    }

    @Override
    public @NonNull ItemStack quickMoveStack(@NonNull Player player, int index) {
        if (!stillValid(player) || index < 0 || index >= slots.size()) return ItemStack.EMPTY;
        var slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        var stack = slot.getItem();
        var original = stack.copy();
        if (index < 72 ? !moveItemStackTo(stack, 72, slots.size(), true) : !moveItemStackTo(stack, 0, 72, false)) return ItemStack.EMPTY;
        if (stack.isEmpty()) slot.set(ItemStack.EMPTY);
        else slot.setChanged();
        return original;
    }

    private final class PageContainer implements Container {
        private final Container inventory;

        private PageContainer(Container inventory) {
            this.inventory = inventory;
        }

        private int globalSlot(int slot) {
            return (page - 1) * 72 + slot;
        }

        @Override
        public int getContainerSize() {
            return 72;
        }

        @Override
        public @NonNull ItemStack getItem(int slot) {
            return inventory.getItem(globalSlot(slot));
        }

        @Override
        public @NonNull ItemStack removeItem(int slot, int count) {
            return inventory.removeItem(globalSlot(slot), count);
        }

        @Override
        public @NonNull ItemStack removeItemNoUpdate(int slot) {
            return inventory.removeItemNoUpdate(globalSlot(slot));
        }

        @Override
        public void setItem(int slot, @NonNull ItemStack stack) {
            inventory.setItem(globalSlot(slot), stack);
        }

        @Override
        public void setChanged() {
            inventory.setChanged();
        }

        @Override
        public boolean stillValid(@NonNull Player player) {
            return ColossalCrateMenu.this.stillValid(player);
        }

        @Override
        public boolean isEmpty() {
            for (int slot = 0; slot < 72; slot++) if (!getItem(slot).isEmpty()) return false;
            return true;
        }

        @Override
        public void clearContent() {
            for (int slot = 0; slot < 72; slot++) setItem(slot, ItemStack.EMPTY);
        }
    }
}
