package erebus.world.feature.plant.config.population;

import erebus.registries.world.ModBiomes;
import erebus.world.feature.plant.config.PricklyPearPatchFeatureConfiguration;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public class PricklyPearPopulationFeatureConfiguration extends Feature<NoneFeatureConfiguration> {
    private final PricklyPearPatchFeatureConfiguration patch = new PricklyPearPatchFeatureConfiguration();

    public PricklyPearPopulationFeatureConfiguration() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        var level = context.level();
        var biome = level.getBiome(context.origin());
        boolean scrub = biome.is(ModBiomes.CINDER_SCRUB_KEY);
        if (!scrub && !biome.is(ModBiomes.VOLCANIC_DESERT_KEY)) return false;
        var random = context.random();
        if (random.nextInt(scrub ? 12 : 20) != 0) return false;
        boolean placed = false;
        for (int attempt = 0; attempt < random.nextInt(4); attempt++) {
            int x = context.origin().getX() + 8 + random.nextInt(16);
            int startY = 25 + random.nextInt(75);
            int z = context.origin().getZ() + 8 + random.nextInt(16);
            for (int y = startY; y > 20; y--) {
                var soil = new BlockPos(x, level.getMinY() + y, z);
                var anchor = soil.above();
                if (level.isOutsideBuildHeight(soil) || level.isOutsideBuildHeight(anchor)) continue;
                var host = level.getBlockState(soil);
                if ((host.is(Blocks.SAND) || host.is(Blocks.RED_SAND)) && level.isEmptyBlock(anchor)) {
                    placed |= placePatch(context, anchor);
                    break;
                }
            }
        }
        return placed;
    }

    protected boolean placePatch(FeaturePlaceContext<NoneFeatureConfiguration> context, BlockPos pos) {
        return patch.place(NoneFeatureConfiguration.INSTANCE, context.level(), context.chunkGenerator(), context.random(), pos);
    }
}
