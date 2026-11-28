package erebus.inventory.slot;

import net.minecraft.world.Container;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import java.util.function.Predicate;

public class FluidContainerSlot extends Slot {
    private final Predicate<ItemStack> accepted;

    public FluidContainerSlot(Container container, int slot, int x, int y, Predicate<ItemStack> accepted) {
        super(container, slot, x, y);
        this.accepted = accepted;
    }

    @Override
    public boolean mayPlace(ItemStack stack) {
        return accepted.test(stack);
    }
}
