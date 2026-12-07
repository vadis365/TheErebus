package erebus.block.entity;

import erebus.registries.blocks.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

public class ErebusPortalBlockEntity extends BlockEntity {
    private @Nullable BlockPos keystone;

    public ErebusPortalBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.EREBUS_PORTAL.get(), pos, state);
    }

    public void setKeystone(BlockPos pos) {
        keystone = pos.immutable();
        setChanged();
    }

    public boolean belongsTo(BlockPos pos) {
        return pos.equals(keystone);
    }

    @Override
    protected void loadAdditional(@NonNull ValueInput input) {
        super.loadAdditional(input);
        keystone = input.read("keystone", BlockPos.CODEC).orElse(null);
    }

    @Override
    protected void saveAdditional(@NonNull ValueOutput output) {
        super.saveAdditional(output);
        output.storeNullable("keystone", BlockPos.CODEC, keystone);
    }
}
