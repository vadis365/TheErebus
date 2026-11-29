package erebus.registries.data;

import com.mojang.serialization.Codec;
import erebus.Erebus;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.Direction;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.function.Supplier;

public final class ModAttachmentTypes {
    public static final DeferredRegister<AttachmentType<?>> TYPES = DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, Erebus.MODID);
    public static final Supplier<AttachmentType<Boolean>> GLIDER_BOOST_INPUT = TYPES.register("glider_boost_input",
            () -> AttachmentType.builder(() -> false).build());
    public static final Supplier<AttachmentType<Integer>> GLIDER_FUEL_TICKS = TYPES.register("glider_fuel_ticks",
            () -> AttachmentType.builder(() -> 0).serialize(Codec.intRange(0, 79).fieldOf("fuel_ticks")).build());
    public static final Supplier<AttachmentType<GlobalPos>> EREBUS_PORTAL_ORIGIN = TYPES.register("erebus_portal_origin",
            () -> AttachmentType.<GlobalPos>builder(() -> GlobalPos.of(net.minecraft.world.level.Level.OVERWORLD, net.minecraft.core.BlockPos.ZERO))
                    .serialize(GlobalPos.CODEC.fieldOf("origin")).build());
    public static final Supplier<AttachmentType<Direction>> CLIMBING_SURFACE = TYPES.register("climbing_surface",
            () -> AttachmentType.builder(() -> Direction.DOWN).serialize(Direction.CODEC.fieldOf("direction"))
                    .sync(Direction.STREAM_CODEC).build());
}
