package erebus.world.layer.biome;

import com.mojang.serialization.Codec;
import erebus.Erebus;
import erebus.registries.ModRegistries;
import erebus.registries.world.ModBiomeLayerTypes;
import erebus.registries.world.ModBiomes;
import erebus.world.biome.util.TerrainBuilder;
import erebus.world.layer.*;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.RegistryFileCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.level.biome.Biome;

import java.util.List;

public class BiomeLayerStack {
    public static final Codec<BiomeLayerFactory> DISPATCH_CODEC = ModBiomeLayerTypes.CODEC.dispatch("layer_type", BiomeLayerFactory::getType, BiomeLayerType::getCodec);
    public static final Codec<Holder<BiomeLayerFactory>> HOLDER_CODEC = RegistryFileCodec.create(ModRegistries.BIOME_STACK, DISPATCH_CODEC, true);

    public static final ResourceKey<BiomeLayerFactory> RANDOM_EREBUS_BIOMES = registerKey(ModRegistries.BIOME_STACK, "random_erebus_biomes");
    public static final ResourceKey<BiomeDensitySource> BIOME_GRID = registerKey(ModRegistries.BIOME_TERRAIN_DATA, "biome_grid");

    public static <T> ResourceKey<T> registerKey(ResourceKey<Registry<T>> registry, String name) {
        return ResourceKey.create(registry, Erebus.prefix(name));
    }

    public static void bootstrap(BootstrapContext<BiomeLayerFactory> context) {

        BiomeLayerFactory biomes = new WeightedBiomeLayer(100L, WeightedList.<ResourceKey<Biome>>builder()
                .add(ModBiomes.UNDERGROUND_JUNGLE_KEY, 22)
                .add(ModBiomes.VOLCANIC_DESERT_KEY, 16)
                .add(ModBiomes.SUBTERRANEAN_SAVANNAH_KEY, 20)
                .add(ModBiomes.ELYSIAN_FIELDS_KEY, 20)
                .add(ModBiomes.ULTERIOR_OUTBACK_KEY, 15)
                .add(ModBiomes.FUNGAL_FOREST_KEY, 12)
                .add(ModBiomes.SUBMERGED_SWAMP_KEY, 20)
                .add(ModBiomes.PETRIFIED_FOREST_KEY, 15)
                .build());
        biomes = new ZoomLayer.Factory(2000L, false, Holder.direct(biomes));
        biomes = new SubBiomeLayer(101L, ModBiomes.ELYSIAN_FIELDS_KEY, ModBiomes.ELYSIAN_FOREST_KEY, 10, Holder.direct(biomes));
        for (int zoom = 0; zoom < 5; zoom++) {
            biomes = new ZoomLayer.Factory(2100L + zoom, false, Holder.direct(biomes));
        }

        biomes = new TransitionBiomeLayer(9047L, List.of(
                new TransitionBiomeLayer.Border(ModBiomes.UNDERGROUND_JUNGLE_KEY, ModBiomes.SUBMERGED_SWAMP_KEY, ModBiomes.ROOTWATER_MARSH_KEY),
                new TransitionBiomeLayer.Border(ModBiomes.ULTERIOR_OUTBACK_KEY, ModBiomes.VOLCANIC_DESERT_KEY, ModBiomes.CINDER_SCRUB_KEY),
                new TransitionBiomeLayer.Border(ModBiomes.ELYSIAN_FIELDS_KEY, ModBiomes.FUNGAL_FOREST_KEY, ModBiomes.GLOWROT_GROVES_KEY),
                new TransitionBiomeLayer.Border(ModBiomes.ELYSIAN_FOREST_KEY, ModBiomes.FUNGAL_FOREST_KEY, ModBiomes.GLOWROT_GROVES_KEY),
                new TransitionBiomeLayer.Border(ModBiomes.SUBTERRANEAN_SAVANNAH_KEY, ModBiomes.UNDERGROUND_JUNGLE_KEY, ModBiomes.AMBER_THICKETS_KEY),
                new TransitionBiomeLayer.Border(ModBiomes.PETRIFIED_FOREST_KEY, ModBiomes.VOLCANIC_DESERT_KEY, ModBiomes.FOSSIL_BARRENS_KEY)
        ), Holder.direct(biomes));

        context.register(RANDOM_EREBUS_BIOMES, biomes);
    }

    public static void bootstrapData(BootstrapContext<BiomeDensitySource> context) {
        HolderGetter<Biome> biomeRegistry = context.lookup(Registries.BIOME);

        context.register(BIOME_GRID, new BiomeDensitySource(
                TerrainBuilder.getBiomeColumns(biomeRegistry),
                context.lookup(ModRegistries.BIOME_STACK).getOrThrow(BiomeLayerStack.RANDOM_EREBUS_BIOMES)
        ));
    }
}
