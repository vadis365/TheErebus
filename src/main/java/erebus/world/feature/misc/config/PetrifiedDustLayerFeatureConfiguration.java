package erebus.world.feature.misc.config;

import erebus.registries.blocks.ModBlocks;
import erebus.registries.world.ModBiomes;
import erebus.world.BiomeSurfaceRule;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Noises;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.neoforged.neoforge.common.Tags;

public class PetrifiedDustLayerFeatureConfiguration extends Feature<NoneFeatureConfiguration> {
    private static final int COLUMN_ATTEMPTS = 240;

    public PetrifiedDustLayerFeatureConfiguration() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        var level = context.level();
        var chunk = level instanceof WorldGenRegion region ? region.getCenter() : ChunkPos.containing(context.origin());
        var surfaceNoise = level.getLevel().getChunkSource().randomState().getOrCreateNoise(Noises.SURFACE_SECONDARY);
        var random = context.random();
        int minY = level.getMinY();
        int maxY = level.getMaxY() - 1;
        var soil = new BlockPos.MutableBlockPos();
        var surface = new BlockPos.MutableBlockPos();
        var biomeSample = new BlockPos.MutableBlockPos();
        var dust = ModBlocks.DUST_LAYER.get().defaultBlockState();

        // Use the legacy random column and upward floor search across the Erebus's full height.
        boolean placed = false;
        for (int attempt = 0; attempt < COLUMN_ATTEMPTS; attempt++) {
            int x = chunk.getMinBlockX() + random.nextInt(SectionPos.SECTION_SIZE);
            int z = chunk.getMinBlockZ() + random.nextInt(SectionPos.SECTION_SIZE);
            for (int y = minY; y < maxY; y += 1 + random.nextInt(2)) {
                surface.set(x, y + 1, z);
                if (!level.isEmptyBlock(surface)) continue;

                var ground = level.getBlockState(soil.set(x, y, z));
                if (!canCoat(ground) || !dust.canSurvive(level, surface)) continue;

                if (!level.getBiome(surface).is(ModBiomes.PETRIFIED_FOREST_KEY)) {
                    // Keep a lighter scattering on the neighboring terrain that uses the forest palette.
                    BiomeSurfaceRule.setBlendedPosition(surfaceNoise, biomeSample, x, y, z);
                    if (!level.getBiome(biomeSample).is(ModBiomes.PETRIFIED_FOREST_KEY)) continue;
                    if (random.nextBoolean()) break;
                }

                var layer = dust.setValue(SnowLayerBlock.LAYERS, 1 + random.nextInt(3));
                placed |= level.setBlock(surface, layer, Block.UPDATE_CLIENTS);
                break;
            }
        }
        return placed;
    }

    private static boolean canCoat(BlockState state) {
        return PetrifiedSurfaceFeatureConfiguration.isPetrifiedGround(state)
                || state.is(ModBlocks.UMBERSTONE) || state.is(ModBlocks.ORE_TEMPLE) || state.is(Tags.Blocks.ORES)
                || state.is(ModBlocks.PETRIFIED_LOG_INNER)
                || state.is(ModBlocks.PETRIFIED_WOOD_ROCK) || state.is(ModBlocks.PETRIFIED_WOOD_ROCK_2)
                || state.is(ModBlocks.PETRIFIED_WOOD_ROCK_3) || state.is(ModBlocks.PETRIFIED_WOOD_ROCK_4)
                || state.is(ModBlocks.PETRIFIED_WOOD_ROCK_5) || state.is(ModBlocks.PETRIFIED_WOOD_ROCK_6)
                || state.is(ModBlocks.PETRIFIED_BARK_RED) || state.is(ModBlocks.PETRIFIED_BARK_BROWN);
    }
}
