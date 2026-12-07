package erebus.world.feature.plant.config.population;

import erebus.registries.blocks.ModBlocks;
import erebus.registries.world.ModBiomes;
import erebus.world.feature.plant.GroundCoverPlacement;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public class OutbackGrassFeatureConfiguration extends Feature<NoneFeatureConfiguration> {
    public OutbackGrassFeatureConfiguration() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        var level = context.level();
        var chunk = ChunkPos.containing(context.origin());
        var random = context.random();
        var soil = new BlockPos.MutableBlockPos();
        boolean placed = false;
        for (int x = chunk.getMinBlockX(); x <= chunk.getMaxBlockX(); x++) {
            for (int z = chunk.getMinBlockZ(); z <= chunk.getMaxBlockZ(); z++) {
                int coverRoll = random.nextInt(24);
                if (coverRoll >= 14) continue;

                for (int y = level.getMinY(); y < level.getMaxY(); y++) {
                    var surface = level.getBlockState(soil.set(x, y, z));
                    boolean sand = surface.is(Blocks.RED_SAND);
                    boolean soilPatch = surface.is(Blocks.GRASS_BLOCK)
                            || coverRoll < 6 && (surface.is(Blocks.DIRT) || surface.is(Blocks.COARSE_DIRT));
                    if (!soilPatch && !(sand && coverRoll == 0)) continue;

                    var pos = soil.above();
                    if (level.isEmptyBlock(pos) && level.getBiome(pos).is(ModBiomes.ULTERIOR_OUTBACK_KEY)) {
                        placed |= placePlant(level, pos, sand, random);
                    }
                }
            }
        }
        return placed;
    }

    private static boolean placePlant(WorldGenLevel level, BlockPos pos, boolean sand, RandomSource random) {
        var plant = sand ? Blocks.DEAD_BUSH.defaultBlockState() : switch (random.nextInt(48)) {
            case 0 -> ModBlocks.FIRE_BLOOM.get().defaultBlockState();
            case 1, 2, 3 -> ModBlocks.DESERT_SHRUB.get().defaultBlockState();
            case 4, 5 -> ModBlocks.DROUGHTED_SHRUB.get().defaultBlockState();
            case 6, 7, 8, 9, 10 -> Blocks.TALL_GRASS.defaultBlockState();
            default -> Blocks.SHORT_GRASS.defaultBlockState();
        };
        return GroundCoverPlacement.place(level, pos, plant) || plant.getBlock() instanceof DoublePlantBlock
                && GroundCoverPlacement.place(level, pos, Blocks.SHORT_GRASS.defaultBlockState());
    }
}
