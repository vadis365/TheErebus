package erebus.inventory.server;

import erebus.registries.client.ModMenuTypes;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.Slot;
import org.jspecify.annotations.NonNull;

public final class LargePetrifiedChestMenu extends ChestMenu {
    public static final int COLUMNS = 12;
    public static final int ROWS = 6;
    private static final int CAPACITY = COLUMNS * ROWS;

    public LargePetrifiedChestMenu(int id, Inventory inventory) {
        this(id, inventory, new SimpleContainer(CAPACITY));
    }

    public LargePetrifiedChestMenu(int id, Inventory inventory, Container chest) {
        // ChestMenu counts slots in groups of nine for shift-clicking and lid tracking.
        super(ModMenuTypes.LARGE_PETRIFIED_CHEST.get(), id, inventory, chest, CAPACITY / 9);
    }

    @Override
    protected @NonNull Slot addSlot(@NonNull Slot slot) {
        if (slots.size() < CAPACITY) {
            int index = slot.getContainerSlot();
            return super.addSlot(new Slot(slot.container, index, 8 + index % COLUMNS * 18, 18 + index / COLUMNS * 18));
        }
        return super.addSlot(slot);
    }

    @Override
    protected void addStandardInventorySlots(@NonNull Container inventory, int left, int top) {
        super.addStandardInventorySlots(inventory, left + (COLUMNS - 9) * 9, 18 + ROWS * 18 + 13);
    }
}
