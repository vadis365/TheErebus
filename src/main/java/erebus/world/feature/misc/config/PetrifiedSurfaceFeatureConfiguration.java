package erebus.world.feature.misc.config;

import erebus.registries.blocks.ModBlocks;
import erebus.registries.world.ModBiomes;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Noises;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public class PetrifiedSurfaceFeatureConfiguration extends Feature<NoneFeatureConfiguration> {
    public PetrifiedSurfaceFeatureConfiguration() {
        super(NoneFeatureConfiguration.CODEC);
    }

    public static boolean isPetrifiedGround(BlockState state) {
        return state.is(ModBlocks.VOLCANIC_ROCK) || state.is(ModBlocks.UMBERGRAVEL) || state.is(ModBlocks.DUST);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        var level = context.level();
        if (!level.getBiome(context.origin()).is(ModBiomes.PETRIFIED_FOREST_KEY)) return false;
        var surfaceNoise = level.getLevel().getChunkSource().randomState().getOrCreateNoise(Noises.SURFACE);
        var soil = new BlockPos.MutableBlockPos();
        boolean placed = false;
        int minX = context.origin().getX() + 8;
        int minZ = context.origin().getZ() + 8;
        int top = Math.min(level.getMinY() + 100, level.getMaxY() - 1);
        for (int x = minX; x < minX + 16; x++) {
            for (int z = minZ; z < minZ + 16; z++) {
                // Dust settles in the middle of the gravel patches selected by the surface rules.
                if (surfaceNoise.getValue(x, 0, z) < 0.38) continue;
                for (int y = level.getMinY() + 20; y < top; y++) {
                    soil.set(x, y, z);
                    if (level.getBlockState(soil).is(ModBlocks.UMBERGRAVEL) && level.isEmptyBlock(soil.above())
                            && level.getBiome(soil).is(ModBiomes.PETRIFIED_FOREST_KEY)) {
                        placed |= level.setBlock(soil, ModBlocks.DUST.get().defaultBlockState(), 2);
                    }
                }
            }
        }
        return placed;
    }
}
