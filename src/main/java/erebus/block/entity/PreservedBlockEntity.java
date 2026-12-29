package erebus.block.entity;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import erebus.registries.blocks.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.TypedEntityData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.jspecify.annotations.NonNull;

import java.util.Arrays;
import java.util.List;

public class PreservedBlockEntity extends BlockEntity {

    public byte rotation = 0;
    private CompoundTag entityData;
    private List<PartPose> partPoses = List.of();
    private Entity trappedEntity;

    private record PartPose(Vec3 offset, Vec2 rotation) {
        private static final Codec<List<PartPose>> LIST_CODEC = RecordCodecBuilder.<PartPose>create(instance -> instance.group(
                Vec3.CODEC.fieldOf("offset").forGetter(PartPose::offset),
                Vec2.CODEC.fieldOf("rotation").forGetter(PartPose::rotation)
        ).apply(instance, PartPose::new)).listOf();
    }

    public PreservedBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.PRESERVED_BLOCK.get(), pos, state);
    }

    public boolean setTrappedEntity(Entity entity) {
        TagValueOutput output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, entity.registryAccess());
        if (!entity.save(output)) return false;
        entityData = output.buildResult();
        var parts = entity.isMultipartEntity() ? entity.getParts() : null;
        partPoses = parts == null ? List.of() : Arrays.stream(parts)
                .map(part -> new PartPose(part.position().subtract(entity.position()), new Vec2(part.getYRot(), part.getXRot())))
                .toList();
        trappedEntity = null;
        setChanged();
        if (level != null && !level.isClientSide()) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        return true;
    }

    public @Nullable Entity getTrappedEntity() {
        if (trappedEntity == null && entityData != null && level != null) {
            trappedEntity = loadSpecimen(level, entityData);
        }
        return trappedEntity;
    }

    private @Nullable Entity loadSpecimen(Level level, CompoundTag data) {
        ValueInput input = TagValueInput.create(ProblemReporter.DISCARDING, level.registryAccess(), data);
        Entity entity = EntityType.create(input, level, EntitySpawnReason.LOAD).orElse(null);
        if (entity == null || partPoses.isEmpty() || !entity.isMultipartEntity()) return entity;

        var parts = entity.getParts();
        // Part poses follow the order supplied by the parent entity.
        if (parts == null || parts.length != partPoses.size()) return entity;

        for (int i = 0; i < parts.length; i++) {
            PartPose pose = partPoses.get(i);
            Vec3 position = entity.position().add(pose.offset());
            Vec2 rotation = pose.rotation();
            if (position.isFinite() && Float.isFinite(rotation.x) && Float.isFinite(rotation.y)) {
                parts[i].snapTo(position, rotation.x, rotation.y);
            }
        }
        return entity;
    }

    public boolean hasSpecimen() {
        return entityData != null;
    }

    public ItemStack preservedItem() {
        ItemStack stack = new ItemStack(getBlockState().getBlock());
        if (level != null) {
            stack.set(DataComponents.BLOCK_ENTITY_DATA, TypedEntityData.of(getType(), saveWithoutMetadata(level.registryAccess())));
        }
        return stack;
    }

    public boolean releaseEntity(ServerLevel level, BlockPos pos) {
        if (entityData == null) return true;
        var releasedData = entityData.copy();
        releasedData.store("Pos", Vec3.CODEC, pos.getBottomCenter());
        Entity entity = loadSpecimen(level, releasedData);
        if (entity == null) return false;
        if (!level.getWorldBorder().isWithinBounds(entity.getBoundingBox())
                || !level.noCollision(entity) || !level.addFreshEntity(entity)) return false;
        entityData = null;
        partPoses = List.of();
        trappedEntity = null;
        setChanged();
        return true;
    }

    public void setGeneratedContents(CompoundTag data, byte rotation) {
        entityData = data.copy();
        partPoses = List.of();
        trappedEntity = null;
        this.rotation = rotation;
    }

    @Override
    protected void saveAdditional(@NonNull ValueOutput output) {
        super.saveAdditional(output);
        if (entityData != null) output.store("EntityNBT", CompoundTag.CODEC, entityData);
        if (!partPoses.isEmpty()) output.store("PartPoses", PartPose.LIST_CODEC, partPoses);
        output.putByte("rotation", rotation);
    }

    @Override
    protected void loadAdditional(@NonNull ValueInput input) {
        super.loadAdditional(input);
        entityData = input.read("EntityNBT", CompoundTag.CODEC).orElse(null);
        partPoses = input.read("PartPoses", PartPose.LIST_CODEC).orElseGet(List::of);
        trappedEntity = null;
        rotation = input.getByteOr("rotation", (byte) 0);
    }

    @Override
    public @NonNull CompoundTag getUpdateTag(HolderLookup.@NonNull Provider registries) {
        return saveWithoutMetadata(registries);
    }

    @Override
    public @NonNull ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
