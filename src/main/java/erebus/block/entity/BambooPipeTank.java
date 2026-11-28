package erebus.block.entity;

import net.minecraft.core.Direction;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.fluid.FluidStacksResourceHandler;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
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

    ResourceHandler<FluidResource> forSide(@Nullable Direction side) {
        return side == null ? this : sides.get(side);
    }

    private record Side(BambooPipeTank tank, Direction side, Supplier<Direction> input) implements ResourceHandler<FluidResource> {
        @Override
        public int size() {
            return tank.size();
        }

        @Override
        public FluidResource getResource(int index) {
            return tank.getResource(index);
        }

        @Override
        public long getAmountAsLong(int index) {
            return tank.getAmountAsLong(index);
        }

        @Override
        public long getCapacityAsLong(int index, FluidResource resource) {
            return tank.getCapacityAsLong(index, resource);
        }

        @Override
        public boolean isValid(int index, FluidResource resource) {
            return side == input.get() && tank.isValid(index, resource);
        }

        @Override
        public int insert(int index, FluidResource resource, int amount, TransactionContext transaction) {
            return side == input.get() ? tank.insert(index, resource, amount, transaction) : 0;
        }

        @Override
        public int extract(int index, FluidResource resource, int amount, TransactionContext transaction) {
            return side != input.get() ? tank.extract(index, resource, amount, transaction) : 0;
        }
    }
}
