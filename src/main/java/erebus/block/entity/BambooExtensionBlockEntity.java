package erebus.block.entity;

import erebus.registries.blocks.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.NonNull;

public class BambooExtensionBlockEntity extends BlockEntity {
    private BlockPos extender;

    public BambooExtensionBlockEntity(BlockPos pos, BlockState state) {
        this(ModBlockEntities.DEPLOYED_BAMBOO_POLE.get(), pos, state);
    }

    protected BambooExtensionBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    boolean belongsTo(BlockPos pos) {
        return pos.equals(extender);
    }

    void setExtender(BlockPos pos) {
        extender = pos.immutable();
        setChanged();
    }

    @Override
    protected void saveAdditional(@NonNull ValueOutput output) {
        super.saveAdditional(output);
        if (extender != null) output.store("extender", BlockPos.CODEC, extender);
    }

    @Override
    protected void loadAdditional(@NonNull ValueInput input) {
        super.loadAdditional(input);
        extender = input.read("extender", BlockPos.CODEC).orElse(null);
    }
}
