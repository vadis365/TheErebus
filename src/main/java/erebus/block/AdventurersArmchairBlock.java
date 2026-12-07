package erebus.block;

import com.mojang.serialization.MapCodec;
import erebus.block.entity.AdventurersArmchairBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;
import org.jspecify.annotations.NonNull;

public final class AdventurersArmchairBlock extends HorizontalDirectionalBlock implements EntityBlock {
    public static final MapCodec<AdventurersArmchairBlock> CODEC = simpleCodec(AdventurersArmchairBlock::new);

    public AdventurersArmchairBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected @NonNull MapCodec<AdventurersArmchairBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    public AdventurersArmchairBlockEntity newBlockEntity(@NonNull BlockPos pos, @NonNull BlockState state) {
        return new AdventurersArmchairBlockEntity(pos, state);
    }

    @Override
    protected @NonNull InteractionResult useWithoutItem(@NonNull BlockState state, @NonNull Level level, @NonNull BlockPos pos, Player player, @NonNull BlockHitResult hit) {
        if (player.isSpectator() || player.isPassenger()) return InteractionResult.PASS;
        if (level.isClientSide()) return InteractionResult.SUCCESS;
        if (player instanceof ServerPlayer serverPlayer && level.getBlockEntity(pos) instanceof AdventurersArmchairBlockEntity chair
                && chair.trySit(serverPlayer)) return InteractionResult.SUCCESS_SERVER;
        return InteractionResult.FAIL;
    }
}
