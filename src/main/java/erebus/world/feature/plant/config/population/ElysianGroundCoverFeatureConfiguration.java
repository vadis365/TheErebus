package erebus.world.feature.plant.config.population;

import erebus.registries.blocks.ModBlocks;
import erebus.registries.world.ModBiomes;
import erebus.world.feature.plant.GroundCoverPlacement;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.RandomSupport;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import org.jspecify.annotations.NonNull;

import java.util.List;
import java.util.function.Supplier;

public class ElysianGroundCoverFeatureConfiguration extends Feature<NoneFeatureConfiguration> {
    private static final List<Supplier<? extends Block>> FLOWERS = List.of(
            ModBlocks.FLOWER_BLACK, ModBlocks.FLOWER_RED, ModBlocks.FLOWER_BROWN, ModBlocks.FLOWER_BLUE,
            ModBlocks.FLOWER_PURPLE, ModBlocks.FLOWER_CYAN, ModBlocks.FLOWER_LIGHT_GRAY, ModBlocks.FLOWER_GRAY,
            ModBlocks.FLOWER_PINK, ModBlocks.FLOWER_YELLOW, ModBlocks.FLOWER_LIGHT_BLUE, ModBlocks.FLOWER_MAGENTA,
            ModBlocks.FLOWER_ORANGE, ModBlocks.FLOWER_WHITE
    );

    public ElysianGroundCoverFeatureConfiguration() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(@NonNull FeaturePlaceContext<NoneFeatureConfiguration> context) {
        return placeGroundCover(context);
    }

    static boolean placeGroundCover(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        var level = context.level();
        var chunk = ChunkPos.containing(context.origin());
        var random = context.random();
        var soil = new BlockPos.MutableBlockPos();
        var shortGrass = Blocks.SHORT_GRASS.defaultBlockState();
        boolean placed = false;
        for (int x = chunk.getMinBlockX(); x <= chunk.getMaxBlockX(); x++) {
            for (int z = chunk.getMinBlockZ(); z <= chunk.getMaxBlockZ(); z++) {
                int columnRoll = random.nextInt(8);
                if (columnRoll >= 4) continue;

                for (int y = level.getMinY(); y < level.getMaxY() - 1; y++) {
                    var surface = level.getBlockState(soil.set(x, y, z));
                    boolean turf = surface.is(Blocks.GRASS_BLOCK) || surface.is(Blocks.MYCELIUM);
                    if (!turf && !surface.is(BlockTags.DIRT)) continue;

                    var pos = soil.above();
                    if (!level.isEmptyBlock(pos)) continue;

                    // Use the biome on each shelf so mixed chunks get continuous ground cover.
                    var biome = level.getBiome(pos);
                    if (biome.is(ModBiomes.FUNGAL_FOREST_KEY)) {
                        if (columnRoll < 3) {
                            int plantRoll = Math.floorMod(RandomSupport.mixStafford13(level.getSeed() ^ pos.asLong()), 12);
                            var plant = switch (plantRoll) {
                                case 0 -> ModBlocks.TALL_FERN.get().defaultBlockState();
                                case 1, 2, 3 -> ModBlocks.FERN.get().defaultBlockState();
                                default -> shortGrass;
                            };
                            placed |= GroundCoverPlacement.place(level, pos, plant)
                                    || !plant.is(Blocks.SHORT_GRASS) && GroundCoverPlacement.place(level, pos, shortGrass);
                        }
                        continue;
                    }
                    if (!turf) continue;

                    BlockState occasionalPlant;
                    if (biome.is(ModBiomes.ELYSIAN_FIELDS_KEY) || columnRoll < 3 && biome.is(ModBiomes.ELYSIAN_FOREST_KEY)) {
                        occasionalPlant = flowerAt(level.getSeed(), pos);
                    } else if (columnRoll < 2 && biome.is(ModBiomes.GLOWROT_GROVES_KEY)) {
                        occasionalPlant = ModBlocks.FERN.get().defaultBlockState();
                    } else {
                        continue;
                    }
                    placed |= GrassPopulationFeatureConfiguration.placeGroundPlant(
                            level, pos, random.nextInt(10) == 0, occasionalPlant, 48, random);
                }
            }
        }
        return placed;
    }

    static BlockState flowerAt(long seed, BlockPos pos) {
        // Choose a color independently of the ground-cover placement rolls.
        int color = Math.floorMod(RandomSupport.mixStafford13(seed ^ pos.asLong()), FLOWERS.size());
        return FLOWERS.get(color).get().defaultBlockState();
    }
}
