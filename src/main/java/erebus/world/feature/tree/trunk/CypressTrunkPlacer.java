package erebus.world.feature.tree.trunk;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import erebus.registries.world.tree.ModTrunkPlacers;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer;
import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacer;
import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacerType;
import org.apache.commons.compress.utils.Lists;
import org.jspecify.annotations.NonNull;

import java.util.List;
import java.util.function.BiConsumer;

public class CypressTrunkPlacer extends TrunkPlacer {

    public static final MapCodec<CypressTrunkPlacer> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    Codec.intRange(0, 32).fieldOf("base_height").forGetter(placer -> placer.baseHeight),
                    Codec.intRange(0, 32).fieldOf("height_rand_a").forGetter(placer -> placer.heightRandA),
                    Codec.intRange(0, 32).fieldOf("height_rand_b").forGetter(placer -> placer.heightRandB)
            ).apply(instance, CypressTrunkPlacer::new)
    );

    private static final int[] offsetX = {-1, 1, 0, 0};
    private static final int[] offsetZ = {0, 0, -1, 1};

    public CypressTrunkPlacer(int baseHeight, int heightRandA, int heightRandB) {
        super(baseHeight, heightRandA, heightRandB);
    }

    @Override
    protected @NonNull TrunkPlacerType<?> type() {
        return ModTrunkPlacers.CYPRESS_TRUNK_PLACER.get();
    }

    @Override
    public @NonNull List<FoliagePlacer.FoliageAttachment> placeTrunk(@NonNull WorldGenLevel level, @NonNull BiConsumer<BlockPos, BlockState> trunkSetter, RandomSource random, int treeHeight, @NonNull BlockPos origin, @NonNull TreeConfiguration config) {
        List<FoliagePlacer.FoliageAttachment> list = Lists.newArrayList();
        float chance = random.nextFloat();

        if (chance >= 0.5F) {
            generateMediumTree(level, trunkSetter, random, origin, config, list);
        } else if (chance >= 0.3F) {
            generateLargeTree(level, trunkSetter, random, origin, config, list);
        } else {
            generateSmallTree(level, trunkSetter, random, origin, config, list);
        }

        return list;
    }

    private boolean canPlaceAt(WorldGenLevel level, BlockPos pos, int height, int radius) {
        if (level.isOutsideBuildHeight(pos.above(height))
                || !level.isStateAtPosition(pos, BlockBehaviour.BlockStateBase::isAir)) return false;

        for (int x = -radius; x <= radius; x++) {
            for (int z = -radius; z <= radius; z++) {
                for (int y = 1; y <= height; y++) {
                    if (!level.isStateAtPosition(pos.offset(x, y, z), BlockBehaviour.BlockStateBase::isAir)) return false;
                }
            }
        }

        return true;
    }

    private void placeLeaf(List<FoliagePlacer.FoliageAttachment> list, BlockPos pos) {
        list.add(new FoliagePlacer.FoliageAttachment(pos, 0, false));
    }

    private void placeOuterLeaves(List<FoliagePlacer.FoliageAttachment> list, RandomSource random, BlockPos pos, int x, int z, int y, boolean canSkip) {
        if (!canSkip || random.nextInt(10) != 0) placeLeaf(list, pos.offset(-2 + 4 * x, y, -1 + 2 * z));
        if (!canSkip || random.nextInt(10) != 0) placeLeaf(list, pos.offset(-1 + 2 * x, y, -2 + 4 * z));
    }

    private void generateSmallTree(WorldGenLevel level, BiConsumer<BlockPos, BlockState> setter, RandomSource random, BlockPos pos, TreeConfiguration config, List<FoliagePlacer.FoliageAttachment> list) {
        int height = random.nextInt(4) + 5;
        int trunkHeight = random.nextInt(2) + 1;
        int leafHeight = height - trunkHeight;

        if (canPlaceAt(level, pos, height + 2, 2)) {
            for (int y = 0; y <= height; y++) placeLog(level, setter, random, pos.above(y), config);
            for (int y = height + 1; y <= height + 2; y++) placeLeaf(list, pos.above(y));

            for (int c = 0; c < 4; c++) {
                for (int y = trunkHeight; y <= height; y++) placeLeaf(list, pos.offset(offsetX[c], y, offsetZ[c]));

                if (leafHeight - 4 > 1) {
                    for (int y = trunkHeight + 2; y <= height - 2; y++) {
                        if ((y == trunkHeight + 2 || y == height - 2) && leafHeight - 4 > 3 && random.nextInt(11) == 0)
                            continue;
                        placeLeaf(list, pos.offset(offsetX[c] * 2, y, offsetZ[c] * 2));
                    }
                }
            }

            for (int x = 0; x < 2; x++) {
                for (int z = 0; z < 2; z++) {
                    for (int y = trunkHeight + 1; y <= height - 1; y++) {
                        if ((y == trunkHeight + 1 || y == height - 1) && leafHeight - 2 > 3 && random.nextInt(8) == 0)
                            continue;
                        placeLeaf(list, pos.offset(-1 + 2 * x, y, -1 + 2 * z));
                    }
                }
            }
        }
    }

    private void generateMediumTree(WorldGenLevel level, BiConsumer<BlockPos, BlockState> setter, RandomSource random, BlockPos pos, TreeConfiguration config, List<FoliagePlacer.FoliageAttachment> list) {
        int height = random.nextInt(5) + 8;
        int trunkHeight = random.nextInt(3) + 1;
        int leafHeight = height - trunkHeight;

        if (canPlaceAt(level, pos, height + 3, 3)) {
            for (int y = 0; y <= height; y++) placeLog(level, setter, random, pos.above(y), config);
            for (int y = height + 1; y <= height + 3; y++) placeLeaf(list, pos.above(y));

            for (int c = 0; c < 4; c++) {
                for (int y = trunkHeight; y <= height + 1; y++) placeLeaf(list, pos.offset(offsetX[c], y, offsetZ[c]));
                for (int y = trunkHeight + 1; y <= height - 2; y++) placeLeaf(list, pos.offset(offsetX[c] * 2, y, offsetZ[c] * 2));

                if (leafHeight - 7 > 1) {
                    for (int y = trunkHeight + 3; y <= height - 4; y++) {
                        if ((y == trunkHeight + 3 || y == height - 4) && leafHeight - 7 > 3 && random.nextInt(10) == 0)
                            continue;
                        placeLeaf(list, pos.offset(offsetX[c] * 3, y, offsetZ[c] * 3));
                    }
                }
            }

            for (int x = 0; x < 2; x++) {
                for (int z = 0; z < 2; z++) {
                    for (int y = trunkHeight + 1; y <= height - 1; y++) {
                        if ((y == trunkHeight + 1 || y == height - 1) && random.nextInt(14) == 0)
                            continue;
                        placeLeaf(list, pos.offset(-1 + 2 * x, y, -1 + 2 * z));
                    }

                    for (int y = trunkHeight + 2; y <= height - 3; y++) {
                        boolean canSkip = y == trunkHeight + 2 || y == height - 3;
                        placeOuterLeaves(list, random, pos, x, z, y, canSkip);
                    }
                }
            }
        }
    }

    private void generateLargeTree(WorldGenLevel level, BiConsumer<BlockPos, BlockState> setter, RandomSource random, BlockPos pos, TreeConfiguration config, List<FoliagePlacer.FoliageAttachment> list) {
        int height = random.nextInt(6) + 12;
        int trunkHeight = random.nextInt(3) + 2;
        int leafHeight = height - trunkHeight;

        if (canPlaceAt(level, pos, height + 4, 3)) {
            for (int y = 0; y <= height; y++) {
                placeLog(level, setter, random, pos.above(y), config);

                if (y <= height - 2) {
                    for (int c = 0; c < 4; c++) {
                        placeLeaf(list, pos.offset(offsetX[c], y, offsetZ[c]));
                    }
                }
            }

            for (int y = height + 1; y <= height + 4; y++) placeLeaf(list, pos.above(y));

            for (int c = 0; c < 4; c++) {
                for (int y = height - 1; y <= height + 2; y++) {
                    if (y == height + 2 && random.nextInt(5) == 0) continue;
                    placeLeaf(list, pos.offset(offsetX[c], y, offsetZ[c]));
                }

                for (int y = trunkHeight; y <= height; y++) {
                    if (y == height && random.nextInt(6) == 0) continue;
                    placeLeaf(list, pos.offset(offsetX[c] * 2, y, offsetZ[c] * 2));
                }

                for (int y = trunkHeight + 2; y <= height - 3; y++) {
                    placeLeaf(list, pos.offset(offsetX[c] * 3, y, offsetZ[c] * 3));
                }
            }

            for (int x = 0; x < 2; x++) {
                for (int z = 0; z < 2; z++) {
                    for (int y = trunkHeight; y <= height + 1; y++) placeLeaf(list, pos.offset(-1 + 2 * x, y, -1 + 2 * z));

                    for (int y = trunkHeight + 1; y <= height - 2; y++) {
                        boolean canSkip = y == trunkHeight + 1 || y == height - 2;
                        placeOuterLeaves(list, random, pos, x, z, y, canSkip);
                    }

                    for (int y = trunkHeight + 3; y <= height - 3; y++) {
                        if (y == height - 3 && random.nextInt(7) == 0) continue;
                        placeLeaf(list, pos.offset(-2 + 4 * x, y, -2 + 4 * z));
                    }

                    if (leafHeight - 9 > 1) {
                        for (int y = trunkHeight + 4; y <= height - 5; y++) {
                            boolean canSkip = (y == trunkHeight + 4 || y == height - 5) && leafHeight - 9 > 2;
                            if (!canSkip || random.nextInt(12) != 0) placeLeaf(list, pos.offset(-3 + 6 * x, y, -1 + 2 * z));
                            if (!canSkip || random.nextInt(12) != 0) placeLeaf(list, pos.offset(-1 + 2 * x, y, -3 + 6 * z));
                        }
                    }
                }
            }
        }
    }
}
