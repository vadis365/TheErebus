package erebus.block.plants;

import erebus.Config;
import erebus.registries.blocks.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.common.IShearable;
import org.jetbrains.annotations.Nullable;
import org.jspecify.annotations.NonNull;

import javax.annotation.Nonnull;
import java.util.ArrayList;
import java.util.List;

public abstract class WallPlantsAbstract extends DirectionalBlock implements IShearable {
    protected static final VoxelShape UP_AABB = Block.box(0D, 0D, 0D, 16D, 3D, 16D);
    protected static final VoxelShape DOWN_AABB = Block.box(0D, 13D, 0D, 16D, 16D, 16D);
    protected static final VoxelShape WEST_AABB = Block.box(13D, 0D, 0D, 16D, 16D, 16D);
    protected static final VoxelShape EAST_AABB = Block.box(0D, 0D, 0D, 3D, 16D, 16D);
    protected static final VoxelShape SOUTH_AABB = Block.box(0D, 0D, 0D, 16D, 16D, 3D);
    protected static final VoxelShape NORTH_AABB = Block.box(0D, 0D, 13D, 16D, 16D, 16D);
    private static final Direction[] LEGACY_SUPPORT_SIDES = {
            Direction.UP, Direction.DOWN, Direction.SOUTH, Direction.NORTH, Direction.EAST, Direction.WEST
    };
    public int tickRate = 100;

    protected WallPlantsAbstract(Properties properties) {
        super(properties);
    }

    public int getScheduledTickRate() {
        return tickRate;
    }

    public boolean shouldScheduleTick() {
        return true;
    }

    @Nonnull
    @Override
    public VoxelShape getShape(@Nonnull BlockState state, @Nonnull BlockGetter worldIn, @Nonnull BlockPos pos, @Nonnull CollisionContext context) {
        return getVoxelShape(state);
    }

    @Nonnull
    @Override
    public VoxelShape getInteractionShape(@Nonnull BlockState state, @Nonnull BlockGetter worldIn, @Nonnull BlockPos pos) {
        return getVoxelShape(state);
    }

    @Nonnull
    @Override
    public RenderShape getRenderShape(@Nonnull BlockState state) {
        return RenderShape.INVISIBLE;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction direction = context.getClickedFace();
        return this.defaultBlockState().setValue(FACING, direction);
    }

    @Override
    protected @NonNull BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected @NonNull BlockState mirror(BlockState state, Mirror mirror) {
        return state.setValue(FACING, mirror.mirror(state.getValue(FACING)));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    protected void onPlace(BlockState state, @NonNull Level level, @NonNull BlockPos pos, BlockState oldState, boolean isMoving) {
        if (!state.is(oldState.getBlock())) {
            if (!level.isClientSide() && shouldScheduleTick() && !level.getBlockTicks().hasScheduledTick(pos, this)) {
                level.scheduleTick(pos, this, getScheduledTickRate());
            }
        }
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return level.getBlockState(pos.relative(state.getValue(FACING).getOpposite())).isFaceSturdy(level, pos.relative(state.getValue(FACING).getOpposite()), state.getValue(FACING)) && isValidBlock(level.getBlockState(pos.relative(state.getValue(FACING).getOpposite())));
    }

    public boolean isValidBlock(BlockState state) {
        return state.is(ModBlocks.LOG_ROTTEN.get()) || state.is(ModBlocks.UMBERSTONE.get());
    }

    @Override
    protected @NonNull BlockState updateShape(@NonNull BlockState state, @NonNull LevelReader level, @NonNull ScheduledTickAccess ticks, @NonNull BlockPos pos, @NonNull Direction directionToNeighbour, @NonNull BlockPos neighbourPos, @NonNull BlockState neighbourState, @NonNull RandomSource random) {
        if (shouldScheduleTick())
            if (!ticks.getBlockTicks().hasScheduledTick(pos, this))
                ticks.scheduleTick(pos, this, getScheduledTickRate());
        return canSurvive(state, level, pos) ? super.updateShape(state, level, ticks, pos, directionToNeighbour, neighbourPos, neighbourState, random) : Blocks.AIR.defaultBlockState();
    }

    @Override
    public boolean isShearable(@Nullable Player player, @NonNull ItemStack item, @NonNull Level level, @NonNull BlockPos pos) {
        return true;
    }

    @Override
    public @NonNull List<ItemStack> onSheared(@Nullable Player player, @NonNull ItemStack item, Level level, @NonNull BlockPos pos) {
        Direction type = level.getBlockState(pos).getValue(FACING);
        ArrayList<ItemStack> ret = new ArrayList<ItemStack>();
        switch (type) {
            case EAST:
            case WEST:
            case SOUTH:
            case NORTH:
            case UP:
            case DOWN:
                ret.add(new ItemStack(this, 1));
                break;
        }
        return ret;
    }

    @Override
    protected void randomTick(@NonNull BlockState state, @NonNull ServerLevel level, @NonNull BlockPos pos, @NonNull RandomSource random) {
        this.tick(state, level, pos, random);
    }

    @Override
    protected void tick(@NonNull BlockState state, @NonNull ServerLevel level, @NonNull BlockPos pos, @NonNull RandomSource random) {
        if (!shouldScheduleTick()) {
            tickNatural(state, level, pos, random);
            return;
        }
        if (shouldScheduleTick())
            if (!level.getBlockTicks().hasScheduledTick(pos, this))
                level.scheduleTick(pos, this, getScheduledTickRate());

        BlockPos.MutableBlockPos checkPos = new BlockPos.MutableBlockPos();
        byte radius = 2;
        int maxNearby = 6;
        for (int xx = pos.getX() - radius; xx <= pos.getX() + radius; ++xx)
            for (int zz = pos.getZ() - radius; zz <= pos.getZ() + radius; ++zz)
                for (int yy = pos.getY() - radius; yy <= pos.getY() + radius; ++yy)
                    if (level.isLoaded(checkPos.set(xx, yy, zz)) && level.getBlockState(checkPos.set(xx, yy, zz)).getBlock() == this) {
                        --maxNearby;
                        if (maxNearby <= 0)
                            return;
                    }

        BlockPos growingOnBlock = pos.relative(state.getValue(FACING).getOpposite());
        Direction randomiseDirection = Direction.getRandom(random);
        BlockPos blockToGrowOnPos = growingOnBlock.relative(randomiseDirection);

        if (level.isEmptyBlock(blockToGrowOnPos))
            blockToGrowOnPos = growingOnBlock;

        if (isValidBlock(level.getBlockState(blockToGrowOnPos))) {
            for (int attempt = 0; attempt < 6; attempt++) {
                Direction randomiseSide = Direction.getRandom(random);
                if (level.isEmptyBlock(blockToGrowOnPos.relative(randomiseSide)) && level.getBlockState(blockToGrowOnPos).isFaceSturdy(level, blockToGrowOnPos, randomiseSide))
                    level.setBlockAndUpdate(blockToGrowOnPos.relative(randomiseSide), this.defaultBlockState().setValue(FACING, randomiseSide));
            }
        }
        if (random.nextInt(25) == 0) level.removeBlock(pos, false);
    }

    private void tickNatural(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (state.is(ModBlocks.MOSS) ? !Config.mossSpread : !Config.mouldSpread) return;
        if (random.nextInt(2) != 0) return;
        BlockPos target = pos.offset(random.nextInt(3) - 1, random.nextInt(3) - 1, random.nextInt(3) - 1);
        if (level.isOutsideBuildHeight(target) || !level.isLoaded(target) || !level.isEmptyBlock(target)) return;

        for (int attempt = 0; attempt < 6; attempt++) {
            Direction side = LEGACY_SUPPORT_SIDES[random.nextInt(6)];
            BlockPos support = target.relative(side);
            if (level.isOutsideBuildHeight(support) || !level.isLoaded(support)) continue;
            BlockState host = level.getBlockState(support);
            if (isValidBlock(host) && host.isFaceSturdy(level, support, side.getOpposite())) {
                level.setBlock(target, defaultBlockState().setValue(FACING, side.getOpposite()), 2);
            }
        }
    }

    @NonNull
    private VoxelShape getVoxelShape(@Nonnull BlockState state) {
        return switch (state.getValue(FACING)) {
            case EAST -> EAST_AABB;
            case WEST -> WEST_AABB;
            case SOUTH -> SOUTH_AABB;
            case NORTH -> NORTH_AABB;
            case UP -> UP_AABB;
            case DOWN -> DOWN_AABB;
        };
    }
}
