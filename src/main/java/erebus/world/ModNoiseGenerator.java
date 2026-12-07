package erebus.world;

import com.mojang.serialization.MapCodec;
import erebus.Erebus;
import erebus.registries.ModRegistries;
import erebus.registries.blocks.ModBlocks;
import erebus.registries.world.ModBiomes;
import erebus.world.biome.util.ErebusBiomeProvider;
import erebus.world.layer.biome.BiomeDensitySource;
import erebus.world.layer.biome.BiomeLayerStack;
import net.minecraft.SharedConstants;
import net.minecraft.core.QuartPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.OverworldBiomeBuilder;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Aquifer;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.NoiseSettings;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModNoiseGenerator {
    public static final DeferredRegister<MapCodec<? extends DensityFunction>> DENSITY_TYPES =
            DeferredRegister.create(Registries.DENSITY_FUNCTION_TYPE, Erebus.MODID);
    public static final ResourceKey<NoiseGeneratorSettings> NOISE_GENERATOR = ResourceKey.create(Registries.NOISE_SETTINGS, Erebus.prefix(Erebus.MODID));
    public static final int SWAMP_WATER_SURFACE = 24;
    private static final NoiseSettings EREBUS_NOISE_SETTINGS = NoiseSettings.create(0, 128, 1, 2);

    static {
        DENSITY_TYPES.register("swamp_shore_height", () -> SwampShoreHeight.CODEC);
    }

    public static void bootstrap(BootstrapContext<NoiseGeneratorSettings> context) {
        context.register(NOISE_GENERATOR, erebus(context));
    }

    private static NoiseGeneratorSettings erebus(BootstrapContext<?> context) {
        return new NoiseGeneratorSettings(
                EREBUS_NOISE_SETTINGS,
                ModBlocks.UMBERSTONE.get().defaultBlockState(),
                Blocks.WATER.defaultBlockState(),
                ModNoiseRouter.erebus(context.lookup(Registries.DENSITY_FUNCTION), context.lookup(Registries.NOISE),
                        context.lookup(ModRegistries.BIOME_TERRAIN_DATA).getOrThrow(BiomeLayerStack.BIOME_GRID)),
                ModSurfaceRules.erebus(),
                (new OverworldBiomeBuilder()).spawnTarget(),
                0,
                false,
                false,
                true,
                false
        );
    }

    static boolean isFloodedSwamp(BiomeDensitySource terrain, int quartX, int quartZ) {
        return terrain.getBiomeColumnKey(quartX, quartZ).is(ModBiomes.SUBMERGED_SWAMP_KEY);
    }

    public static Aquifer.FluidPicker withSwampWater(ErebusBiomeProvider biomes, Aquifer.FluidPicker fallback) {
        var swampWater = new Aquifer.FluidStatus(SWAMP_WATER_SURFACE + 1, Blocks.WATER.defaultBlockState());
        return (x, y, z) -> {
            if (!SharedConstants.DEBUG_DISABLE_FLUID_GENERATION && y <= SWAMP_WATER_SURFACE
                    && biomes.getMainBiome(QuartPos.fromBlock(x), QuartPos.fromBlock(z)).is(ModBiomes.SUBMERGED_SWAMP_KEY)) {
                return swampWater;
            }
            return fallback.computeFluid(x, y, z);
        };
    }

    public interface FluidPickerAccess {
        Aquifer.FluidPicker erebus$fluidPicker();
    }
}
