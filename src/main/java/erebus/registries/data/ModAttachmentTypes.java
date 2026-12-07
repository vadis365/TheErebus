package erebus.registries.data;

import com.mojang.serialization.Codec;
import erebus.Erebus;
import erebus.block.entity.AdventurersArmchairBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.storage.LevelData;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.function.Supplier;
import java.util.UUID;

public final class ModAttachmentTypes {
    public static final DeferredRegister<AttachmentType<?>> TYPES = DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, Erebus.MODID);
    public static final Supplier<AttachmentType<Boolean>> GLIDER_BOOST_INPUT = TYPES.register("glider_boost_input",
            () -> AttachmentType.builder(() -> false).build());
    public static final Supplier<AttachmentType<Integer>> GLIDER_FUEL_TICKS = TYPES.register("glider_fuel_ticks",
            () -> AttachmentType.builder(() -> 0).serialize(Codec.intRange(0, 79).fieldOf("fuel_ticks")).build());
    public static final Supplier<AttachmentType<GlobalPos>> EREBUS_PORTAL_ORIGIN = TYPES.register("erebus_portal_origin",
            () -> AttachmentType.<GlobalPos>builder(() -> GlobalPos.of(net.minecraft.world.level.Level.OVERWORLD, net.minecraft.core.BlockPos.ZERO))
                    .serialize(GlobalPos.CODEC.fieldOf("origin")).copyOnDeath().build());
    public static final Supplier<AttachmentType<LevelData.RespawnData>> EREBUS_RESPAWN = TYPES.register("erebus_respawn",
            () -> AttachmentType.builder(() -> LevelData.RespawnData.DEFAULT)
                    .serialize(LevelData.RespawnData.MAP_CODEC).copyOnDeath().build());
    public static final Supplier<AttachmentType<AdventurersArmchairBlockEntity.Checkpoint>> EREBUS_ARMCHAIR = TYPES.register("erebus_armchair",
            () -> AttachmentType.builder(() -> new AdventurersArmchairBlockEntity.Checkpoint(BlockPos.ZERO, new UUID(0, 0)))
                    .serialize(AdventurersArmchairBlockEntity.Checkpoint.CODEC).copyOnDeath().build());
    public static final Supplier<AttachmentType<Direction>> CLIMBING_SURFACE = TYPES.register("climbing_surface",
            () -> AttachmentType.builder(() -> Direction.DOWN).serialize(Direction.CODEC.fieldOf("direction"))
                    .sync(Direction.STREAM_CODEC).build());
}
