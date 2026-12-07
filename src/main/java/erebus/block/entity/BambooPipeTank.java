package erebus.block.entity;

import erebus.registries.data.ModDataComponents;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.fluid.FluidStacksResourceHandler;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Supplier;

class BambooPipeTank extends FluidStacksResourceHandler {
    private final Map<Direction, ResourceHandler<FluidResource>> sides = new EnumMap<>(Direction.class);

    BambooPipeTank(Supplier<Direction> input) {
        super(1, 100);
        for (Direction side : Direction.values()) {
            sides.put(side, new Side(this, side, input));
        }
    }

    void restoreContents(DataComponentGetter components) {
        var fluid = components.getOrDefault(ModDataComponents.FLUID, FluidResource.EMPTY);
        int amount = Math.clamp(components.getOrDefault(ModDataComponents.FLUID_AMOUNT, 0), 0, 100);
        if (fluid.isEmpty() || amount == 0) return;
        try (var transaction = Transaction.openRoot()) {
            if (insert(fluid, amount, transaction) == amount) transaction.commit();
        }
    }

    void collectContents(DataComponentMap.Builder components) {
        if (getAmountAsInt(0) == 0) return;
        components.set(ModDataComponents.FLUID, getResource(0));
        components.set(ModDataComponents.FLUID_AMOUNT, getAmountAsInt(0));
    }

    ResourceHandler<FluidResource> forSide(@Nullable Direction side) {
        return side == null ? this : sides.get(side);
    }

    private record Side(BambooPipeTank tank, Direction side, Supplier<Direction> input) implements ResourceHandler<FluidResource> {
        @Override
        public int size() {
            return tank.size();
        }

        @Override
        public @NonNull FluidResource getResource(int index) {
            return tank.getResource(index);
        }

        @Override
        public long getAmountAsLong(int index) {
            return tank.getAmountAsLong(index);
        }

        @Override
        public long getCapacityAsLong(int index, @NonNull FluidResource resource) {
            return tank.getCapacityAsLong(index, resource);
        }

        @Override
        public boolean isValid(int index, @NonNull FluidResource resource) {
            return side == input.get() && tank.isValid(index, resource);
        }

        @Override
        public int insert(int index, @NonNull FluidResource resource, int amount, @NonNull TransactionContext transaction) {
            return side == input.get() ? tank.insert(index, resource, amount, transaction) : 0;
        }

        @Override
        public int extract(int index, @NonNull FluidResource resource, int amount, @NonNull TransactionContext transaction) {
            return side != input.get() ? tank.extract(index, resource, amount, transaction) : 0;
        }
    }
}
