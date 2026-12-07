package erebus.block.entity;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import erebus.entity.ArmchairSeat;
import erebus.registries.blocks.ModBlockEntities;
import erebus.registries.entity.ModEntities;
import erebus.world.ErebusSpawn;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.UUID;

public final class AdventurersArmchairBlockEntity extends BlockEntity {
    private UUID chairId = UUID.randomUUID();
    private @Nullable ArmchairSeat seat;

    public AdventurersArmchairBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ADVENTURERS_ARMCHAIR.get(), pos, state);
    }

    public boolean trySit(ServerPlayer player) {
        if (!(level instanceof ServerLevel server) || isRemoved() || player.level() != server
                || player.isSpectator() || player.isPassenger() || seat != null && seat.isVehicle()) return false;

        if (!hasSittingRoom(server, player)) return false;

        var mount = ModEntities.ARMCHAIR_SEAT.get().create(server, EntitySpawnReason.TRIGGERED);
        if (mount == null) return false;
        mount.bind(this);
        if (!server.addFreshEntity(mount) || !player.startRiding(mount, true, true)) {
            mount.discard();
            return false;
        }
        releaseSeat();
        seat = mount;
        ErebusSpawn.rememberArmchair(player, new Checkpoint(worldPosition, chairId));
        return true;
    }

    public boolean restoreSeat(ArmchairSeat mount) {
        if (!(level instanceof ServerLevel server) || isRemoved() || seat != null && seat.isVehicle()
                || !hasSittingRoom(server, null)) return false;
        releaseSeat();
        seat = mount;
        return true;
    }

    private boolean hasSittingRoom(ServerLevel server, @Nullable ServerPlayer player) {
        var bounds = EntityType.PLAYER.getDimensions().makeBoundingBox(worldPosition.above().getBottomCenter());
        return server.getWorldBorder().isWithinBounds(bounds) && server.noCollision(player, bounds)
                && !server.containsAnyLiquid(bounds);
    }

    public UUID chairId() {
        return chairId;
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        releaseSeat();
    }

    private void releaseSeat() {
        if (seat != null) {
            seat.ejectPassengers();
            seat.discard();
            seat = null;
        }
    }

    @Override
    protected void saveAdditional(@NonNull ValueOutput output) {
        super.saveAdditional(output);
        output.store("chair_id", UUIDUtil.CODEC, chairId);
    }

    @Override
    protected void loadAdditional(@NonNull ValueInput input) {
        super.loadAdditional(input);
        chairId = input.read("chair_id", UUIDUtil.CODEC).orElse(chairId);
    }

    public record Checkpoint(BlockPos pos, UUID chairId) {
        public static final MapCodec<Checkpoint> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                BlockPos.CODEC.fieldOf("pos").forGetter(Checkpoint::pos),
                UUIDUtil.CODEC.fieldOf("chair_id").forGetter(Checkpoint::chairId)
        ).apply(instance, Checkpoint::new));
    }
}
