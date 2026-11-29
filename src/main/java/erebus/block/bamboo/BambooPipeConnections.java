package erebus.block.bamboo;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.function.UnaryOperator;

final class BambooPipeConnections {
    private static final VoxelShape BODY = Block.box(5, 5, 5, 11, 11, 11);
    private static final Direction[] DIRECTIONS = Direction.values();
    private static final VoxelShape[] SHAPES = createShapes();

    private BambooPipeConnections() {}

    static VoxelShape shape(BlockState state) {
        int mask = 1 << state.getValue(BlockStateProperties.FACING).ordinal();
        for (Direction direction : DIRECTIONS) {
            if (state.getValue(connection(direction))) mask |= 1 << direction.ordinal();
        }
        return SHAPES[mask];
    }

    static BlockState transform(BlockState state, UnaryOperator<Direction> transform) {
        var result = state.setValue(BlockStateProperties.FACING, transform.apply(state.getValue(BlockStateProperties.FACING)));
        for (Direction direction : DIRECTIONS) {
            result = result.setValue(connection(transform.apply(direction)), state.getValue(connection(direction)));
        }
        return result;
    }

    private static BooleanProperty connection(Direction direction) {
        return switch (direction) {
            case DOWN -> BambooPipe.CONNECTED_DOWN;
            case UP -> BambooPipe.CONNECTED_UP;
            case NORTH -> BambooPipe.CONNECTED_NORTH;
            case SOUTH -> BambooPipe.CONNECTED_SOUTH;
            case WEST -> BambooPipe.CONNECTED_WEST;
            case EAST -> BambooPipe.CONNECTED_EAST;
        };
    }

    private static VoxelShape[] createShapes() {
        var shapes = new VoxelShape[1 << DIRECTIONS.length];
        shapes[0] = BODY;
        for (int mask = 1; mask < shapes.length; mask++) {
            int firstArm = Integer.lowestOneBit(mask);
            var direction = DIRECTIONS[Integer.numberOfTrailingZeros(firstArm)];
            shapes[mask] = Shapes.or(shapes[mask ^ firstArm], arm(direction));
        }
        return shapes;
    }

    private static VoxelShape arm(Direction direction) {
        return switch (direction) {
            case DOWN -> Block.box(5, 0, 5, 11, 5, 11);
            case UP -> Block.box(5, 11, 5, 11, 16, 11);
            case NORTH -> Block.box(5, 5, 0, 11, 11, 5);
            case SOUTH -> Block.box(5, 5, 11, 11, 11, 16);
            case WEST -> Block.box(0, 5, 5, 5, 11, 11);
            case EAST -> Block.box(11, 5, 5, 16, 11, 11);
        };
    }
}
