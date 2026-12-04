package erebus.world.feature.misc.config;

import erebus.registries.blocks.ModBlocks;
import erebus.world.feature.PetrifiedOrePalette;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

import java.util.function.Supplier;

public class PetrifiedTreeFeatureConfiguration extends Feature<NoneFeatureConfiguration> {

    private final IntProvider height;
    private final int baseRadius;
    private final Supplier<? extends Block> bark;
    private final Supplier<? extends Block> core;
    private final Supplier<? extends Block> ore;

    public PetrifiedTreeFeatureConfiguration(IntProvider height, int baseRadius, Supplier<? extends Block> bark, Supplier<? extends Block> fillerBlock, Supplier<? extends Block> ore) {
        super(NoneFeatureConfiguration.CODEC);
        this.height = height;
        this.baseRadius = baseRadius;
        this.bark = bark;
        this.core = fillerBlock;
        this.ore = ore;
    }

    public PetrifiedTreeFeatureConfiguration(IntProvider height, int baseRadius, Supplier<? extends Block> bark) {
        super(NoneFeatureConfiguration.CODEC);
        this.height = height;
        this.baseRadius = baseRadius;
        this.bark = bark;
        this.core = bark;
        this.ore = bark;
    }

    private static boolean canReplaceRoot(BlockState state) {
        if (state.hasBlockEntity()) return false;
        boolean soil = state.is(BlockTags.DIRT) || state.is(BlockTags.GRASS_BLOCKS)
                || state.is(BlockTags.MUD) || state.is(BlockTags.MOSS_BLOCKS)
                || state.is(Blocks.PODZOL) || state.is(Blocks.MYCELIUM) || state.is(Blocks.FARMLAND);
        boolean vegetation = state.is(BlockTags.REPLACEABLE_BY_TREES) && !state.liquid();
        return state.isAir() || state.is(ModBlocks.DUST) || soil || vegetation;
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        var level = context.level();
        var pos = context.origin();
        var random = context.random();
        int height = this.height.sample(random);

        var ground = level.getBlockState(pos.below());
        if (!ground.is(ModBlocks.VOLCANIC_ROCK) && !(baseRadius == 1 && ground.is(ModBlocks.DUST))) return false;
        if (level.getBlockState(pos.below(3)).isAir()) return false;

        var oreState = ore.get().defaultBlockState();
        Supplier<BlockState> sampleOre = oreState.is(ModBlocks.ORE_PETRIFIED_QUARTZ)
                ? PetrifiedOrePalette.sampler(level, pos) : () -> oreState;
        boolean alternate = random.nextBoolean();
        var barkState = bark.get().defaultBlockState().setValue(BlockStateProperties.AXIS, Direction.Axis.Y);

        for (int x = -baseRadius; x <= baseRadius; x++) {
            for (int z = -baseRadius; z <= baseRadius; z++) {
                for (int y = 0; y <= height; y++) {
                    if (level.isOutsideBuildHeight(pos.offset(x, y, z))
                            || !level.getBlockState(pos.offset(x, y, z)).isAir()) return false;
                }
            }
        }

        for (int y = 0; y <= height; y++) {
            for (int x = -baseRadius; x <= baseRadius; x++) {
                for (int z = -baseRadius; z <= baseRadius; z++) {
                    double dSq = x * x + z * z;
                    if (Math.round(Math.sqrt(dSq)) == baseRadius) {
                        if (y <= height / 10 && height > 10) {
                            level.setBlock(pos.offset(x, y, z), barkState, 2);
                        }

                        if (y > height / 10 && y <= height - 1 && height > 14) {
                            if (random.nextInt(15) == 0) level.setBlock(pos.offset(0, y, baseRadius), barkState, 2);
                            if (random.nextInt(15) == 0) level.setBlock(pos.offset(baseRadius, y, 0), barkState, 2);
                            if (random.nextInt(15) == 0) level.setBlock(pos.offset(0, y, -baseRadius), barkState, 2);
                            if (random.nextInt(15) == 0) level.setBlock(pos.offset(-baseRadius, y, 0), barkState, 2);

                            if (random.nextInt(25) == 0)
                                level.setBlock(pos.offset(1 - random.nextInt(3), y, baseRadius), barkState, 2);
                            if (random.nextInt(25) == 0)
                                level.setBlock(pos.offset(baseRadius, y, 1 - random.nextInt(3)), barkState, 2);
                            if (random.nextInt(25) == 0)
                                level.setBlock(pos.offset(-1 + random.nextInt(3), y, -baseRadius), barkState, 2);
                            if (random.nextInt(25) == 0)
                                level.setBlock(pos.offset(-baseRadius, y, -1 + random.nextInt(3)), barkState, 2);
                        }

                        if (y == 1 + height / 10 && random.nextInt(4) == 0) {
                            level.setBlock(pos.offset(x, y, z), barkState, 2);
                        }
                    }

                    if (Math.round(Math.sqrt(dSq)) == baseRadius - 1) {
                        if (y == height && random.nextInt(3) == 0) {
                            level.setBlock(pos.offset(x, y, z), Blocks.AIR.defaultBlockState(), 2);
                        } else {
                            level.setBlock(pos.offset(x, y, z), barkState, 2);
                        }
                    }

                    if (Math.round(Math.sqrt(dSq)) < baseRadius - 1) {
                        level.setBlock(pos.offset(x, y, z), random.nextInt(8) == 0 ? sampleOre.get() : core.get().defaultBlockState(), 2);
                    }
                }
            }

            if (y == height - 1) {
                if (alternate) {
                    createBranch(level, pos.offset(baseRadius, y - random.nextInt(2), 0), Direction.NORTH, height / 8, false, height);
                    createBranch(level, pos.offset(-baseRadius, y - random.nextInt(2), 0), Direction.SOUTH, height / 8, false, height);
                    alternate = false;
                } else {
                    createBranch(level, pos.offset(0, y - random.nextInt(2), baseRadius), Direction.EAST, height / 8, false, height);
                    createBranch(level, pos.offset(0, y - random.nextInt(2), -baseRadius), Direction.WEST, height / 8, false, height);
                    alternate = true;
                }
            }

            if (y == height - height / 3 || y == height - height / 4) {
                if (alternate) {
                    createBranch(level, pos.offset(baseRadius, y - random.nextInt(2), 0), Direction.NORTH, height / 8, false, height);
                    createBranch(level, pos.offset(-baseRadius, y - random.nextInt(2), 0), Direction.SOUTH, height / 8, false, height);
                    alternate = false;
                } else {
                    createBranch(level, pos.offset(0, y - random.nextInt(2), baseRadius), Direction.EAST, height / 8, false, height);
                    createBranch(level, pos.offset(0, y - random.nextInt(2), -baseRadius), Direction.WEST, height / 8, false, height);
                    alternate = true;
                }
            }

            if (y == height - height / 2) {
                if (alternate) {
                    createBranch(level, pos.offset(baseRadius, y - random.nextInt(2), 0), Direction.NORTH, height / 6, false, height);
                    createBranch(level, pos.offset(-baseRadius, y - random.nextInt(2), 0), Direction.SOUTH, height / 6, false, height);
                    alternate = false;
                } else {
                    createBranch(level, pos.offset(0, y - random.nextInt(2), baseRadius), Direction.EAST, height / 6, false, height);
                    createBranch(level, pos.offset(0, y - random.nextInt(2), -baseRadius), Direction.WEST, height / 6, false, height);
                    alternate = true;
                }
            }

            if (y == 1) {
                createBranch(level, pos.offset(baseRadius, y - random.nextInt(2), 0), Direction.NORTH, height / 8, true, height);
                createBranch(level, pos.offset(-baseRadius, y - random.nextInt(2), 0), Direction.SOUTH, height / 8, true, height);
                createBranch(level, pos.offset(0, y - random.nextInt(2), baseRadius), Direction.EAST, height / 8, true, height);
                createBranch(level, pos.offset(0, y - random.nextInt(2), -baseRadius), Direction.WEST, height / 8, true, height);
            }
        }
        return true;
    }

    private void createBranch(WorldGenLevel level, BlockPos pos, Direction direction, int length, boolean down, int height) {
        int y = 0;

        for (int c = 0; c <= length; c++) {
            if (c >= height / 8) y += down ? -1 : 1;
            var target = switch (direction) {
                case NORTH -> pos.offset(c, y, 0);
                case SOUTH -> pos.offset(-c, y, 0);
                case EAST -> pos.offset(0, y, c);
                case WEST -> pos.offset(0, y, -c);
                default -> throw new IllegalArgumentException("Horizontal branch required");
            };
            if (level.isOutsideBuildHeight(target)) continue;
            var existing = level.getBlockState(target);
            if (down && !canReplaceRoot(existing)) continue;
            var axis = direction == Direction.NORTH || direction == Direction.SOUTH ? Direction.Axis.X : Direction.Axis.Z;
            level.setBlock(target, bark.get().defaultBlockState().setValue(BlockStateProperties.AXIS, axis), 2);
        }
    }
}
