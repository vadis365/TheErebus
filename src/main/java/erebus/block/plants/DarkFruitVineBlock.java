package erebus.block.plants;

import com.mojang.serialization.MapCodec;
import erebus.registries.item.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.NonNull;

public class DarkFruitVineBlock extends BushBlock {
    public static final IntegerProperty AGE = IntegerProperty.create("age", 0, 6);
    public static final MapCodec<DarkFruitVineBlock> CODEC = simpleCodec(DarkFruitVineBlock::new);
    private static final int MATURE_AGE = 4;
    private static final VoxelShape[] SHAPES = {
            Block.box(6, 14, 6, 10, 16, 10),
            Block.box(3, 10, 3, 13, 16, 13),
            Block.box(3, 6, 3, 13, 16, 13),
            Block.box(3, 3, 3, 13, 16, 13),
            Block.box(3, 0, 3, 13, 16, 13),
            Block.box(1, 0, 1, 15, 16, 15),
            Block.box(2, 0, 2, 14, 16, 14)
    };

    public DarkFruitVineBlock(Properties properties) {
        super(properties);
        registerDefaultState(getStateDefinition().any().setValue(AGE, 0));
    }

    @Override
    protected @NonNull VoxelShape getShape(BlockState state, @NonNull BlockGetter level, @NonNull BlockPos pos, @NonNull CollisionContext context) {
        return SHAPES[state.getValue(AGE)];
    }

    @Override
    protected @NonNull InteractionResult useWithoutItem(BlockState state, @NonNull Level level, @NonNull BlockPos pos, @NonNull Player player, @NonNull BlockHitResult hitResult) {
        int age = state.getValue(AGE);

        if (age == 5 || age == 6) {
            if (!level.isClientSide()) {
                ItemStack stack = new ItemStack(age == 5 ? ModItems.DARK_FRUIT.get() : ModItems.DARK_FRUIT_SEEDS.get());
                if (!player.getInventory().add(stack)) popResource(level, pos, stack);
                level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.5F, 2.0F);
                level.setBlockAndUpdate(pos, state.setValue(AGE, MATURE_AGE));
            }
            return InteractionResult.SUCCESS;
        }

        return super.useWithoutItem(state, level, pos, player, hitResult);
    }

    @Override
    protected boolean canSurvive(@NonNull BlockState state, LevelReader level, BlockPos pos) {
        var support = level.getBlockState(pos.above());
        return support.is(this) ? support.getValue(AGE) >= MATURE_AGE : support.isSolid();
    }

    @Override
    protected void randomTick(BlockState state, @NonNull ServerLevel level, @NonNull BlockPos pos, @NonNull RandomSource random) {
        if (!state.canSurvive(level, pos)) {
            level.destroyBlock(pos, true);
            return;
        }

        int age = state.getValue(AGE);
        if (age < MATURE_AGE) {
            level.setBlockAndUpdate(pos, state.setValue(AGE, age + 1));
            return;
        }

        var below = pos.below();
        if (!level.isOutsideBuildHeight(below) && level.isEmptyBlock(below)) {
            level.setBlockAndUpdate(below, defaultBlockState());
        }

        if (age == MATURE_AGE && random.nextInt(50) == 0) level.setBlockAndUpdate(pos, state.setValue(AGE, 5));
        if (age == 5 && random.nextInt(10) == 0) level.setBlockAndUpdate(pos, state.setValue(AGE, 6));
        if (age == 6 && random.nextInt(10) == 0) level.setBlockAndUpdate(pos, state.setValue(AGE, MATURE_AGE));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AGE);
    }
}
