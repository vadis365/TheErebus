package erebus.world.feature.plant.config.population;

import erebus.registries.blocks.ModBlocks;
import erebus.registries.world.ModBiomes;
import erebus.world.feature.plant.GroundCoverPlacement;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Noises;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public class GrassPopulationFeatureConfiguration extends Feature<NoneFeatureConfiguration> {
    public GrassPopulationFeatureConfiguration() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        var level = context.level();
        var biome = level.getBiome(context.origin());
        if (biome.is(ModBiomes.SUBTERRANEAN_SAVANNAH_KEY)) {
            return placeSavannahGroundCover(context);
        }
        if (biome.is(ModBiomes.ELYSIAN_FIELDS_KEY) || biome.is(ModBiomes.ELYSIAN_FOREST_KEY)) {
            return ElysianGroundCoverFeatureConfiguration.placeGroundCover(context);
        }
        if (!biome.is(ModBiomes.UNDERGROUND_JUNGLE_KEY)) return false;
        // The biome anchor can be in a neighboring chunk. Keep the patch near the chunk being decorated.
        var origin = level instanceof WorldGenRegion region ? region.getCenter().getWorldPosition() : context.origin();
        var flower = Blocks.BLUE_ORCHID.defaultBlockState();
        var random = context.random();
        boolean placed = false;
        for (int attempt = 0; attempt < 250; attempt++) {
            int x = origin.getX() + 8 + random.nextInt(16);
            random.nextInt(80);
            int z = origin.getZ() + 8 + random.nextInt(16);
            for (int y = random.nextInt(3) == 0 ? 40 + random.nextInt(35) : 22;
                 y < 100; y += random.nextBoolean() ? 2 : 1) {
                var soil = new BlockPos(x, level.getMinY() + y, z);
                if (level.isOutsideBuildHeight(soil)) continue;
                var surface = level.getBlockState(soil);
                if (surface.is(Blocks.GRASS_BLOCK) || surface.is(Blocks.MYCELIUM)) {
                    var pos = soil.above();
                    if (level.isOutsideBuildHeight(pos)) break;
                    var targetBiome = level.getBiome(pos);
                    var groundFlower = targetBiome.is(ModBiomes.ELYSIAN_FIELDS_KEY) || targetBiome.is(ModBiomes.ELYSIAN_FOREST_KEY)
                            ? ElysianGroundCoverFeatureConfiguration.flowerAt(level.getSeed(), pos) : flower;
                    placed |= placeGroundPlant(level, pos, random.nextInt(10) == 0, groundFlower, 16, random);
                    break;
                }
            }
        }
        return placed;
    }

    private static boolean placeSavannahGroundCover(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        var level = context.level();
        var chunk = level instanceof WorldGenRegion region ? region.getCenter() : ChunkPos.containing(context.origin());
        var coverNoise = level.getLevel().getChunkSource().randomState().getOrCreateNoise(Noises.SURFACE_SECONDARY);
        var random = context.random();
        var soil = new BlockPos.MutableBlockPos();
        var pos = new BlockPos.MutableBlockPos();
        var shortGrass = Blocks.SHORT_GRASS.defaultBlockState();
        boolean placed = false;
        for (int x = chunk.getMinBlockX(); x <= chunk.getMaxBlockX(); x++) {
            for (int z = chunk.getMinBlockZ(); z <= chunk.getMaxBlockZ(); z++) {
                double cover = coverNoise.getValue(x, 0, z);
                int chance = cover > 0.10 ? 76 : cover < -0.12 ? 36 : 60;
                if (random.nextInt(100) >= chance) continue;

                for (int y = level.getMinY() + 1; y < level.getMaxY(); y++) {
                    var ground = level.getBlockState(soil.set(x, y - 1, z));
                    if (!ground.is(Blocks.GRASS_BLOCK) && !ground.is(Blocks.MYCELIUM) && !ground.is(BlockTags.DIRT)) continue;
                    pos.set(x, y, z);
                    if (!level.isEmptyBlock(pos) || !level.getBiome(pos).is(ModBiomes.SUBTERRANEAN_SAVANNAH_KEY)) continue;

                    var plant = switch (random.nextInt(20)) {
                        case 1 -> ModBlocks.FERN.get().defaultBlockState();
                        case 2, 3 -> ModBlocks.DESERT_SHRUB.get().defaultBlockState();
                        case 4 -> ModBlocks.DROUGHTED_SHRUB.get().defaultBlockState();
                        case 5, 6, 7, 8 -> Blocks.TALL_GRASS.defaultBlockState();
                        default -> shortGrass;
                    };
                    placed |= GroundCoverPlacement.place(level, pos, plant)
                            || plant.getBlock() instanceof DoublePlantBlock && GroundCoverPlacement.place(level, pos, shortGrass);
                }
            }
        }
        return placed;
    }

    static boolean placeGroundPlant(WorldGenLevel level, BlockPos pos, boolean tall, BlockState flower, int flowerChance, RandomSource random) {
        if (level.isOutsideBuildHeight(pos) || level.isOutsideBuildHeight(pos.below())
                || !level.isEmptyBlock(pos) || !(level.getBlockState(pos.below()).is(Blocks.GRASS_BLOCK) || level.getBlockState(pos.below()).is(Blocks.MYCELIUM))) return false;
        if (tall && GroundCoverPlacement.place(level, pos, Blocks.TALL_GRASS.defaultBlockState())) return true;
        if (!tall && random.nextInt(flowerChance) == 0 && GroundCoverPlacement.place(level, pos, flower)) return true;
        return GroundCoverPlacement.place(level, pos, Blocks.SHORT_GRASS.defaultBlockState());
    }
}
