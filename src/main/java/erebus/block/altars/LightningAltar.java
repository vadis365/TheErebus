package erebus.block.altars;

import com.mojang.serialization.MapCodec;
import erebus.block.entity.LightningAltarBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.NonNull;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public class LightningAltar extends AltarAbstract {

    public static final MapCodec<LightningAltar> CODEC = simpleCodec(LightningAltar::new);

    public LightningAltar(Properties properties) {
        super(properties);
    }

    @Override
    protected @NonNull MapCodec<LightningAltar> codec() {
        return CODEC;
    }

    @Override
    public BlockEntity newBlockEntity(@Nonnull BlockPos pos, @Nonnull BlockState state) {
        return new LightningAltarBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(@Nonnull Level pLevel, @Nonnull BlockState pState, @Nonnull BlockEntityType<T> pBlockEntityType) {
        return (level, pos, blockState, blockEntity) -> LightningAltarBlockEntity.tick(level, pos, blockEntity);
    }

    @Override
    protected void onPlace(@NonNull BlockState state, Level level, @NonNull BlockPos pos, @NonNull BlockState oldState, boolean movedByPiston) {
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity instanceof LightningAltarBlockEntity altar)
            altar.setActive(false);
    }
}
