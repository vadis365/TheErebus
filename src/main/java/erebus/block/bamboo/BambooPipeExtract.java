package erebus.block.bamboo;

import com.mojang.serialization.MapCodec;
import erebus.block.entity.BambooPipeExtractBlockEntity;
import erebus.registries.item.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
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
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.capabilities.Capabilities;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import org.jspecify.annotations.NonNull;

public class BambooPipeExtract extends DirectionalBlock implements EntityBlock {
    public static final MapCodec<BambooPipeExtract> CODEC = simpleCodec(BambooPipeExtract::new);
    public static final BooleanProperty CONNECTED_DOWN = BambooPipe.CONNECTED_DOWN;
    public static final BooleanProperty CONNECTED_UP = BambooPipe.CONNECTED_UP;
    public static final BooleanProperty CONNECTED_NORTH = BambooPipe.CONNECTED_NORTH;
    public static final BooleanProperty CONNECTED_SOUTH = BambooPipe.CONNECTED_SOUTH;
    public static final BooleanProperty CONNECTED_WEST = BambooPipe.CONNECTED_WEST;
    public static final BooleanProperty CONNECTED_EAST = BambooPipe.CONNECTED_EAST;
    public static final BooleanProperty ACTIVE = BooleanProperty.create("active");

    public BambooPipeExtract(Properties properties) {
        super(properties);
        registerDefaultState(this.stateDefinition.any().setValue(CONNECTED_DOWN, Boolean.FALSE).setValue(CONNECTED_EAST, Boolean.FALSE).setValue(CONNECTED_NORTH, Boolean.FALSE).setValue(CONNECTED_SOUTH, Boolean.FALSE).setValue(CONNECTED_UP, Boolean.FALSE).setValue(CONNECTED_WEST, Boolean.FALSE).setValue(ACTIVE, Boolean.FALSE));
    }

    @Override
    protected @NonNull MapCodec<BambooPipeExtract> codec() {
        return CODEC;
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level pLevel, @Nonnull BlockState pState, @Nonnull BlockEntityType<T> pBlockEntityType) {
        return pLevel.isClientSide() ? null : BambooPipeExtractBlockEntity::serverTick;
    }

    @Nonnull
    @Override
    public RenderShape getRenderShape(@Nonnull BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    protected boolean skipRendering(@NonNull BlockState state, BlockState adjacentState, @NonNull Direction direction) {
        return adjacentState.is(this) || super.skipRendering(state, adjacentState, direction);
    }

    @Nonnull
    @Override
    public VoxelShape getShape(@NonNull BlockState state, @Nonnull BlockGetter worldIn, @Nonnull BlockPos pos, @Nonnull CollisionContext context) {
        return BambooPipeConnections.shape(state);
    }

    @Nonnull
    @Override
    public VoxelShape getInteractionShape(@NonNull BlockState state, @Nonnull BlockGetter worldIn, @Nonnull BlockPos pos) {
        return BambooPipeConnections.shape(state);
    }

    @Override
    protected @NonNull BlockState rotate(@NonNull BlockState state, Rotation rotation) {
        return BambooPipeConnections.transform(state, rotation::rotate);
    }

    @Override
    protected @NonNull BlockState mirror(@NonNull BlockState state, Mirror mirror) {
        return BambooPipeConnections.transform(state, mirror::mirror);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, CONNECTED_DOWN, CONNECTED_UP, CONNECTED_NORTH, CONNECTED_SOUTH, CONNECTED_WEST, CONNECTED_EAST, ACTIVE);
    }

    @Override
    protected @NonNull BlockState updateShape(@NonNull BlockState state, @NonNull LevelReader level, @NonNull ScheduledTickAccess ticks, @NonNull BlockPos currentPos, @NonNull Direction directionToNeighbour, @NonNull BlockPos neighbourPos, @NonNull BlockState neighbourState, @NonNull RandomSource random) {
        return withConnections(state, level, currentPos);
    }

    public BlockState withConnections(BlockState state, LevelReader level, BlockPos pos) {
        return state.setValue(CONNECTED_DOWN, this.isSideConnectable(level, pos, Direction.DOWN)).setValue(CONNECTED_EAST, this.isSideConnectable(level, pos, Direction.EAST)).setValue(CONNECTED_NORTH, this.isSideConnectable(level, pos, Direction.NORTH)).setValue(CONNECTED_SOUTH, this.isSideConnectable(level, pos, Direction.SOUTH)).setValue(CONNECTED_UP, this.isSideConnectable(level, pos, Direction.UP)).setValue(CONNECTED_WEST, this.isSideConnectable(level, pos, Direction.WEST));
    }

    private boolean isSideConnectable(LevelReader level, BlockPos pos, Direction side) {
        return level instanceof Level world && world.hasChunkAt(pos.relative(side))
                && world.getCapability(Capabilities.Fluid.BLOCK, pos.relative(side), side.getOpposite()) != null;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction direction = context.getClickedFace().getOpposite();
        return withConnections(defaultBlockState().setValue(FACING, direction).setValue(ACTIVE, false), context.getLevel(), context.getClickedPos());
    }

    @Override
    public @NonNull InteractionResult useItemOn(ItemStack stack, @NonNull BlockState state, @NonNull Level level, @NonNull BlockPos pos, @NonNull Player player, @NonNull InteractionHand hand, @NonNull BlockHitResult hit) {
        if (stack.is(ModItems.BAMBOO_PIPE_WRENCH)
                || hand == InteractionHand.MAIN_HAND && player.getOffhandItem().is(ModItems.BAMBOO_PIPE_WRENCH))
            return InteractionResult.PASS;
        return toggle(state, level, pos);
    }

    @Override
    protected @NonNull InteractionResult useWithoutItem(@NonNull BlockState state, @NonNull Level level, @NonNull BlockPos pos, @NonNull Player player, @NonNull BlockHitResult hit) {
        return toggle(state, level, pos);
    }

    private InteractionResult toggle(BlockState state, Level level, BlockPos pos) {
        if (!level.isClientSide()) {
            var toggled = state.cycle(ACTIVE);
            level.setBlock(pos, withConnections(toggled, level, pos), Block.UPDATE_ALL);
            level.playSound(null, pos, SoundEvents.LEVER_CLICK, SoundSource.BLOCKS, 0.3F, toggled.getValue(ACTIVE) ? 0.6F : 0.5F);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public BlockEntity newBlockEntity(@Nonnull BlockPos pos, @Nonnull BlockState state) {
        return new BambooPipeExtractBlockEntity(pos, state);
    }
}
