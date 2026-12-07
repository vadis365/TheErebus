package erebus.world.feature.misc.config;

import erebus.registries.world.ModBiomes;
import erebus.registries.world.feature.PlantFeatures;
import erebus.world.feature.misc.BasinSpacing;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public class PondPopulationFeature extends Feature<NoneFeatureConfiguration> {
    private final PondFeatureConfiguration pond = new PondFeatureConfiguration();

    public PondPopulationFeature() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        var level = context.level();
        var biome = level.getBiome(context.origin());
        var random = context.random();
        if (biome.is(ModBiomes.SUBMERGED_SWAMP_KEY)) {
            return BasinSpacing.PRIMARY.allows(level) && pass(context, 160, 0, 120, true);
        }
        if (biome.is(ModBiomes.UNDERGROUND_JUNGLE_KEY)) {
            return BasinSpacing.PRIMARY.allows(level) && pass(context, 35, 0, 120, false);
        }
        if (biome.is(ModBiomes.SUBTERRANEAN_SAVANNAH_KEY)) {
            boolean tryBamboo = random.nextBoolean() && random.nextBoolean();
            boolean placed = BasinSpacing.ANY.allows(level) && pass(context, 8, 0, 120, false);
            if (tryBamboo && random.nextInt(3) != 0) {
                for (int y = 100; y > 20; y--) {
                    var soil = new BlockPos(context.origin().getX() + 8 + random.nextInt(16),
                            level.getMinY() + y, context.origin().getZ() + 8 + random.nextInt(16));
                    if (level.isOutsideBuildHeight(soil) || level.isOutsideBuildHeight(soil.above())) continue;
                    var state = level.getBlockState(soil);
                    if (state == Blocks.GRASS_BLOCK.defaultBlockState() || state == Blocks.MYCELIUM.defaultBlockState()) {
                        placed |= placeBamboo(context, soil.above());
                    }
                }
            }
            return placed;
        }
        boolean forest = biome.is(ModBiomes.ELYSIAN_FOREST_KEY);
        return (forest || biome.is(ModBiomes.ELYSIAN_FIELDS_KEY))
                && BasinSpacing.ANY.allows(level) && pass(context, forest ? 45 : 25, 20, 90, false);
    }

    private boolean pass(FeaturePlaceContext<NoneFeatureConfiguration> context, int attempts, int minY, int range, boolean mixed) {
        var level = context.level();
        var random = context.random();
        for (int i = 0; i < attempts; i++) {
            BlockPos probe = new BlockPos(context.origin().getX() + 16, level.getMinY() + minY + random.nextInt(range), context.origin().getZ() + 16);
            if (level.isOutsideBuildHeight(probe)) continue;
            var state = level.getBlockState(probe);
            boolean matches = state.is(Blocks.GRASS_BLOCK) || (mixed
                    ? state.is(Blocks.DIRT) || state.is(Blocks.SAND) || state.is(Blocks.RED_SAND)
                    : state.is(Blocks.MYCELIUM));
            if (!matches) continue;
            BlockPos surface = probe.offset(-8, 1, -8);
            while (surface.getY() > level.getMinY() + 5 && level.isEmptyBlock(surface)) {
                surface = surface.below();
            }
            if (placePond(context, surface)) return true;
        }
        return false;
    }

    protected boolean placeBamboo(FeaturePlaceContext<NoneFeatureConfiguration> context, BlockPos pos) {
        return context.level().registryAccess().lookupOrThrow(Registries.CONFIGURED_FEATURE)
                .getOrThrow(PlantFeatures.BAMBOO_SAVANNAH.getConfiguredResourceKey()).value()
                .place(context.level(), context.chunkGenerator(), context.random(), pos);
    }

    protected boolean placePond(FeaturePlaceContext<NoneFeatureConfiguration> context, BlockPos surface) {
        return pond.place(NoneFeatureConfiguration.INSTANCE, context.level(), context.chunkGenerator(),
                context.random(), surface);
    }
}
