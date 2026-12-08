package erebus.entity;

import erebus.block.entity.AdventurersArmchairBlockEntity;
import erebus.block.entity.AdventurersArmchairBlockEntity.Checkpoint;
import erebus.world.ErebusSpawn;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

public final class ArmchairSeat extends Entity {
    public static final float CUSHION_OFFSET = -9.0F / 16.0F;
    private @Nullable AdventurersArmchairBlockEntity chair;
    private @Nullable Checkpoint checkpoint;

    public ArmchairSeat(EntityType<? extends ArmchairSeat> type, Level level) {
        super(type, level);
        setNoGravity(true);
    }

    public void bind(AdventurersArmchairBlockEntity chair) {
        this.chair = chair;
        checkpoint = new Checkpoint(chair.getBlockPos(), chair.chairId());
        var facing = chair.getBlockState().getValue(BlockStateProperties.HORIZONTAL_FACING);
        snapTo(chair.getBlockPos().above().getBottomCenter(), facing.toYRot(), 0);
    }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide() && (!isVehicle() || chair == null || chair.isRemoved())) discard();
    }

    @Override
    protected void positionRider(@NonNull Entity passenger, MoveFunction move) {
        // The mount stays above the block for dismounting. The seated pose starts at the block's base.
        move.accept(passenger, getX(), getY() - 1.0, getZ());
    }

    @Override
    protected boolean couldAcceptPassenger() {
        if (isVehicle()) return false;
        // A seat saved with a logging-out player can be restored only to the original free armchair.
        if (chair == null && level() instanceof ServerLevel server) {
            if (checkpoint == null || !(server.getBlockEntity(checkpoint.pos()) instanceof AdventurersArmchairBlockEntity original)
                    || !checkpoint.chairId().equals(original.chairId()) || !original.restoreSeat(this)) return false;
            bind(original);
        }
        return true;
    }

    @Override
    public @NonNull Vec3 getDismountLocationForPassenger(@NonNull LivingEntity passenger) {
        if (level() instanceof ServerLevel server && chair != null) {
            var facing = chair.getBlockState().getValue(BlockStateProperties.HORIZONTAL_FACING);
            var exit = ErebusSpawn.findArmchairExit(server, chair.getBlockPos(), facing);
            if (exit != null) return exit.getBottomCenter();
        }
        return super.getDismountLocationForPassenger(passenger);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.@NonNull Builder builder) {
    }

    @Override
    public boolean hurtServer(@NonNull ServerLevel level, @NonNull DamageSource source, float amount) {
        return false;
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        checkpoint = input.read("chair", Checkpoint.CODEC.codec()).orElse(null);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        output.storeNullable("chair", Checkpoint.CODEC.codec(), checkpoint);
    }

    @Override
    public boolean shouldBeSaved() {
        return false;
    }
}
