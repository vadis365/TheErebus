package erebus.world.biome;

import erebus.registries.client.ModParticles;
import erebus.registries.entity.ModEntities;
import erebus.registries.world.ModBiomes;
import erebus.registries.world.carver.ModCarvers;
import erebus.registries.world.feature.DecorationFeatures;
import erebus.registries.world.feature.OreFeatures;
import erebus.registries.world.feature.PlantFeatures;
import erebus.world.biome.util.ErebusBiome;
import net.minecraft.core.HolderGetter;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.attribute.AmbientParticle;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeGenerationSettings;
import net.minecraft.world.level.biome.BiomeSpecialEffects;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.levelgen.carver.ConfiguredWorldCarver;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

import static net.minecraft.world.level.levelgen.GenerationStep.Decoration.SURFACE_STRUCTURES;
import static net.minecraft.world.level.levelgen.GenerationStep.Decoration.UNDERGROUND_ORES;

public class PetrifiedForestBiome extends ErebusBiome {

    public PetrifiedForestBiome(int color, int fogColor) {
        super(color, fogColor);
    }

    @Override
    public ResourceKey<Biome> getResourceKey() {
        return ModBiomes.PETRIFIED_FOREST_KEY;
    }

    @Override
    public Biome getBiome(HolderGetter<PlacedFeature> featureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
        return biomeBuilder()
                .setAttribute(EnvironmentAttributes.AMBIENT_PARTICLES, AmbientParticle.of(ModParticles.PETRIFIED_DUST.get(), 0.118093334F))
                .temperature(1.1F)
                .hasPrecipitation(false)
                .downfall(0)
                .specialEffects(new BiomeSpecialEffects.Builder()
                        .waterColor(COLOR)
                        .foliageColorOverride(COLOR)
                        .grassColorOverride(COLOR)
                        .build()
                )
                .mobSpawnSettings(new MobSpawnSettings.Builder()
                        .addSpawn(MobCategory.MONSTER, 10, new MobSpawnSettings.SpawnerData(ModEntities.FLY.get(), 8, 8))
                        .addSpawn(MobCategory.MONSTER, 10, new MobSpawnSettings.SpawnerData(ModEntities.BOT_FLY.get(), 2, 3))
                        .addSpawn(MobCategory.MONSTER, 30, new MobSpawnSettings.SpawnerData(ModEntities.CHAMELEON_TICK.get(), 1, 2))
                        .addSpawn(MobCategory.MONSTER, 5, new MobSpawnSettings.SpawnerData(ModEntities.BLACK_WIDOW.get(), 1, 1))
                        .addSpawn(MobCategory.CREATURE, 8, new MobSpawnSettings.SpawnerData(ModEntities.GLOW_WORM.get(), 1, 4))
                        .addSpawn(MobCategory.MONSTER, 15, new MobSpawnSettings.SpawnerData(ModEntities.MOTH.get(), 2, 3))
                        .addSpawn(MobCategory.MONSTER, 20, new MobSpawnSettings.SpawnerData(ModEntities.SCYTODES.get(), 1, 4))
                        .addSpawn(MobCategory.MONSTER, 10, new MobSpawnSettings.SpawnerData(ModEntities.JUMPING_SPIDER.get(), 2, 4))
                        .build()
                )
                .generationSettings(new BiomeGenerationSettings.Builder(featureGetter, carverGetter)
                        .addCarver(ModCarvers.CAVE)
                        .addCarver(ModCarvers.CANYON)
                        .addFeature(SURFACE_STRUCTURES, DecorationFeatures.ACID_LAKE.getPlacedResourceKey())
                        .addFeature(SURFACE_STRUCTURES, DecorationFeatures.PETRIFIED_SURFACE.getPlacedResourceKey())
                        .addFeature(SURFACE_STRUCTURES, DecorationFeatures.ROCK_SPIKE.getPlacedResourceKey())
                        .addFeature(SURFACE_STRUCTURES, PlantFeatures.PETRIFIED_FALLEN_LOGS.getPlacedResourceKey())
                        .addFeature(SURFACE_STRUCTURES, PlantFeatures.WILD_MANDRAKE.getPlacedResourceKey())
                        .addFeature(SURFACE_STRUCTURES, DecorationFeatures.SCORCHED_WOOD.getPlacedResourceKey())
                        .addFeature(SURFACE_STRUCTURES, DecorationFeatures.PETRIFIED_TREE_BROWN_SMALL.getPlacedResourceKey())
                        .addFeature(SURFACE_STRUCTURES, DecorationFeatures.PETRIFIED_TREE_BROWN_MEDIUM.getPlacedResourceKey())
                        .addFeature(SURFACE_STRUCTURES, DecorationFeatures.PETRIFIED_TREE_BROWN_LARGE.getPlacedResourceKey())
                        .addFeature(SURFACE_STRUCTURES, DecorationFeatures.PETRIFIED_TREE_RED_SMALL.getPlacedResourceKey())
                        .addFeature(SURFACE_STRUCTURES, DecorationFeatures.PETRIFIED_TREE_RED_MEDIUM.getPlacedResourceKey())
                        .addFeature(SURFACE_STRUCTURES, DecorationFeatures.PETRIFIED_TREE_RED_LARGE.getPlacedResourceKey())
                        .addFeature(SURFACE_STRUCTURES, DecorationFeatures.PETRIFIED_DUST_LAYER.getPlacedResourceKey())
                        .addFeature(SURFACE_STRUCTURES, DecorationFeatures.HANGING_WEB.getPlacedResourceKey())
                        .addFeature(UNDERGROUND_ORES, DecorationFeatures.RED_GEM.getPlacedResourceKey())
                        .addFeature(UNDERGROUND_ORES, OreFeatures.IRON_ORE.getPlacedResourceKey())
                        .addFeature(UNDERGROUND_ORES, OreFeatures.LAPIS_ORE.getPlacedResourceKey())
                        .addFeature(UNDERGROUND_ORES, OreFeatures.EMERALD_ORE.getPlacedResourceKey())
                        .addFeature(UNDERGROUND_ORES, OreFeatures.PETRIFIED_WOOD_ORE.getPlacedResourceKey())
                        .addFeature(UNDERGROUND_ORES, OreFeatures.ALUMINUM_ORE.getPlacedResourceKey())
                        .addFeature(UNDERGROUND_ORES, OreFeatures.COPPER_ORE.getPlacedResourceKey())
                        .addFeature(UNDERGROUND_ORES, OreFeatures.LEAD_ORE.getPlacedResourceKey())
                        .addFeature(UNDERGROUND_ORES, OreFeatures.SILVER_ORE.getPlacedResourceKey())
                        .addFeature(UNDERGROUND_ORES, OreFeatures.TIN_ORE.getPlacedResourceKey())
                        .addFeature(UNDERGROUND_ORES, OreFeatures.QUARTZ_ORE.getPlacedResourceKey())
                        .addFeature(UNDERGROUND_ORES, OreFeatures.GNEISS_ORE.getPlacedResourceKey())
                        .addFeature(UNDERGROUND_ORES, OreFeatures.TEMPLE_ORE.getPlacedResourceKey())
                        .addFeature(UNDERGROUND_ORES, OreFeatures.GOLD_ORE_PETRIFIED_FOREST.getPlacedResourceKey())
                        .addFeature(UNDERGROUND_ORES, OreFeatures.ENCRUSTED_DIAMOND_ORE_PETRIFIED_FOREST.getPlacedResourceKey())
                        .addFeature(UNDERGROUND_ORES, OreFeatures.JADE_ORE_PETRIFIED_FOREST.getPlacedResourceKey())
                        .addFeature(UNDERGROUND_ORES, OreFeatures.FOSSIL_ORE_PETRIFIED_FOREST.getPlacedResourceKey())
                        .build())
                .build();
    }
}
