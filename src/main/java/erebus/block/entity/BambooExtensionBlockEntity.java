package erebus.block.entity;

import erebus.registries.blocks.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.NonNull;

import java.util.UUID;

public class BambooExtensionBlockEntity extends BlockEntity {
    private UUID deployment;
    private int distance;

    public BambooExtensionBlockEntity(BlockPos pos, BlockState state) {
        this(ModBlockEntities.DEPLOYED_BAMBOO_POLE.get(), pos, state);
    }

    protected BambooExtensionBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    boolean belongsTo(UUID owner, int offset) {
        return offset == distance && owner.equals(deployment);
    }

    void setExtender(UUID owner, int offset) {
        deployment = owner;
        distance = offset;
        setChanged();
    }

    @Override
    protected void saveAdditional(@NonNull ValueOutput output) {
        super.saveAdditional(output);
        output.storeNullable("deployment", UUIDUtil.CODEC, deployment);
        output.putInt("distance", distance);
    }

    @Override
    protected void loadAdditional(@NonNull ValueInput input) {
        super.loadAdditional(input);
        deployment = input.read("deployment", UUIDUtil.CODEC).orElse(null);
        distance = input.getIntOr("distance", 0);
    }
}
