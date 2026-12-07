package erebus.registries.world;

import erebus.Erebus;
import erebus.world.ChunkBiomeAnchorPlacement;
import erebus.world.OreCountPlacement;
import erebus.world.OreExposurePlacement;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.levelgen.placement.PlacementModifierType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModPlacements {
    public static final DeferredRegister<PlacementModifierType<?>> TYPES = DeferredRegister.create(BuiltInRegistries.PLACEMENT_MODIFIER_TYPE, Erebus.MODID);
    public static final DeferredHolder<PlacementModifierType<?>, PlacementModifierType<OreCountPlacement>> ORE_COUNT = TYPES.register("ore_count", () -> () -> OreCountPlacement.CODEC);
    public static final DeferredHolder<PlacementModifierType<?>, PlacementModifierType<OreExposurePlacement>> ORE_EXPOSURE = TYPES.register("ore_exposure", () -> () -> OreExposurePlacement.CODEC);
    public static final DeferredHolder<PlacementModifierType<?>, PlacementModifierType<ChunkBiomeAnchorPlacement>> CHUNK_BIOME_ANCHOR =
            TYPES.register("chunk_biome_anchor", () -> () -> ChunkBiomeAnchorPlacement.CODEC);

    private ModPlacements() {
    }
}
