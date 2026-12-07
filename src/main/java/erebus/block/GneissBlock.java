package erebus.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import org.jspecify.annotations.NonNull;

public class GneissBlock extends Block {
    public static final MapCodec<GneissBlock> CODEC = simpleCodec(GneissBlock::new);

    public GneissBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected @NonNull MapCodec<? extends GneissBlock> codec() {
        return CODEC;
    }

    @Override
    public boolean onDestroyedByPlayer(@NonNull BlockState state, @NonNull Level level, @NonNull BlockPos pos, @NonNull Player player,
                                       @NonNull ItemStack tool, boolean willHarvest, @NonNull FluidState fluid) {
        boolean removed = super.onDestroyedByPlayer(state, level, pos, player, tool, willHarvest, fluid);
        if (removed && !level.isClientSide()) level.setBlockAndUpdate(pos, Blocks.LAVA.defaultBlockState());
        return removed;
    }
}
