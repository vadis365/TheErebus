package erebus.world.feature.mushroom.config.population;

import erebus.registries.blocks.ModBlocks;
import erebus.registries.world.ModBiomes;
import erebus.world.biome.util.ErebusBiomeProvider;
import erebus.world.biome.util.TerrainBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.QuartPos;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.status.ChunkPyramid;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public class SmallMushroomPopulationFeatureConfiguration extends Feature<NoneFeatureConfiguration> {
    public SmallMushroomPopulationFeatureConfiguration() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        var level = context.level();
        var biome = level.getBiome(context.origin());
        if (!biome.is(ModBiomes.UNDERGROUND_JUNGLE_KEY) && !biome.is(ModBiomes.FUNGAL_FOREST_KEY)) return false;
        boolean layeredGrove = ErebusBiomeProvider.isColumn(context.chunkGenerator(), context.origin(), ModBiomes.GLOWROT_GROVES_KEY);
        var targetBiomes = layeredGrove ? getTargetBiomeManager(level) : level.getBiomeManager();
        var random = context.random();
        boolean placed = biome.is(ModBiomes.FUNGAL_FOREST_KEY) && placeErebusMushrooms(context, layeredGrove, targetBiomes);
        int centerRange = layeredGrove ? TerrainBuilder.GLOWROT_UPPER_START_Y - 11 : 120;
        for (var mushroom : new BlockState[]{Blocks.BROWN_MUSHROOM.defaultBlockState(), Blocks.RED_MUSHROOM.defaultBlockState()}) {
            var center = new BlockPos(context.origin().getX() + 8 + random.nextInt(16),
                    level.getMinY() + (layeredGrove ? 8 : 0) + random.nextInt(centerRange), context.origin().getZ() + 8 + random.nextInt(16));
            for (int attempt = 0; attempt < 76; attempt++) {
                var target = center.offset(random.nextInt(8) - random.nextInt(8),
                        random.nextInt(4) - random.nextInt(4), random.nextInt(8) - random.nextInt(8));
                if (layeredGrove && !targetBiomes.getBiome(target).is(ModBiomes.FUNGAL_FOREST_KEY)) continue;
                placed |= placeMushroom(level, target, mushroom);
            }
        }
        return placed;
    }

    private boolean placeErebusMushrooms(FeaturePlaceContext<NoneFeatureConfiguration> context, boolean layeredGrove, BiomeManager targetBiomes) {
        var level = context.level();
        var random = context.random();
        var mushrooms = new BlockState[]{ModBlocks.DUTCH_CAP_MUSHROOM.get().defaultBlockState(),
                ModBlocks.KAIZERS_FINGERS_MUSHROOM.get().defaultBlockState(), ModBlocks.SARCASTIC_CZECH_MUSHROOM.get().defaultBlockState(),
                ModBlocks.GRANDMAS_SHOES_MUSHROOM.get().defaultBlockState(), ModBlocks.DARK_CAPPED_MUSHROOM.get().defaultBlockState()};
        boolean placed = false;
        for (int attempt = 0; attempt < 256; attempt++) {
            int x = context.origin().getX() + 8 + random.nextInt(16);
            int y = level.getMinY() + random.nextInt(120);
            int z = context.origin().getZ() + 8 + random.nextInt(16);
            var soil = new BlockPos(x, y, z);
            var target = soil.above();
            if (level.isOutsideBuildHeight(soil) || level.isOutsideBuildHeight(target)) continue;
            if (layeredGrove && !targetBiomes.getBiome(target).is(ModBiomes.FUNGAL_FOREST_KEY)) continue;
            var surface = level.getBlockState(soil);
            if (surface.is(Blocks.MYCELIUM) || surface.is(Blocks.GRASS_BLOCK)) {
                placed |= placeMushroom(level, target, mushrooms[random.nextInt(mushrooms.length)]);
            }
        }
        return placed;
    }

    private static BiomeManager getTargetBiomeManager(WorldGenLevel level) {
        var biomes = level.getBiomeManager();
        if (!(level instanceof WorldGenRegion region)) return biomes;

        var center = region.getCenter();
        int biomeRadius = ChunkPyramid.GENERATION_PYRAMID.getStepTo(ChunkStatus.FEATURES)
                .directDependencies().getRadiusOf(ChunkStatus.BIOMES);
        // Biome zoom can select a sample outside the decoration step's biome dependencies.
        return biomes.withDifferentSource((x, y, z) ->
                center.getChessboardDistance(QuartPos.toSection(x), QuartPos.toSection(z)) <= biomeRadius
                        ? region.getNoiseBiome(x, y, z)
                        : region.getUncachedNoiseBiome(x, y, z));
    }

    public boolean placeMushroom(WorldGenLevel level, BlockPos pos, BlockState state) {
        return !level.isOutsideBuildHeight(pos) && !level.isOutsideBuildHeight(pos.below())
                && level.ensureCanWrite(pos)
                && level.isEmptyBlock(pos) && state.canSurvive(level, pos) && level.setBlock(pos, state, 2);
    }
}
