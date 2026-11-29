package erebus.world.feature.plant.config;

import erebus.block.RottenLogBlock;
import erebus.registries.blocks.ModBlocks;
import erebus.registries.data.ModLootTables;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public class RottenTreeStumpFeatureConfiguration extends Feature<NoneFeatureConfiguration> {

    private final int maxRadius = 6;
    private final int maxHeight = 16;
    private final int height;
    private final int baseRadius;

    public RottenTreeStumpFeatureConfiguration(int height, int radius) {
        super(NoneFeatureConfiguration.CODEC);
        this.height = height;
        this.baseRadius = radius;
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos pos = context.origin();
        RandomSource random = context.random();
        BlockState log = ModBlocks.LOG_ROTTEN.get().defaultBlockState();

        int clearance = Math.max(height, 1);
        for (int x = -baseRadius - 1; x <= baseRadius; x++) {
            for (int y = 0; y <= clearance; y++) {
                for (int z = -baseRadius - 1; z <= baseRadius; z++) {
                    BlockPos target = pos.offset(x, y, z);
                    if (level.isOutsideBuildHeight(target) || !level.isEmptyBlock(target)) return false;
                }
            }
        }

        if (baseRadius >= maxRadius && clearance < 3) {
            BlockPos upperWeb = pos.above(3);
            if (level.isOutsideBuildHeight(upperWeb) || !level.isEmptyBlock(upperWeb)) return false;
        }

        if (!level.getBlockState(pos.below()).is(Blocks.GRASS_BLOCK)
                && !level.getBlockState(pos.below()).is(Blocks.MYCELIUM)) return false;

        generateTrunk(level, pos, random, log);
        generateRoots(level, pos, random, log.setValue(RottenLogBlock.ALL_BARK, true));

        if (baseRadius >= maxRadius) {
            generateLowerSpawner(level, pos);
            generateUpperSpawner(level, pos);
            addChests(level, pos, random, log);
        }

        return true;
    }

    private void generateTrunk(WorldGenLevel level, BlockPos pos, RandomSource random, BlockState log) {
        int radius = baseRadius - 1;
        BlockState air = Blocks.AIR.defaultBlockState();

        for (int y = 0; y <= height; y++) {
            for (int x = -radius; x <= radius; x++) {
                for (int z = -radius; z <= radius; z++) {
                    double dSq = x * x + z * z;
                    long rounded = Math.round(Math.sqrt(dSq));
                    BlockPos check = pos.offset(x, y, z);

                    if (rounded == radius) {
                        setBlock(level, check, log);
                        if (y >= 5 && random.nextInt(20) == 0) {
                            setBlock(level, check, air);
                        }

                        if (y == height && random.nextInt(2) == 0) {
                            setBlock(level, check, air);
                        }
                    } else {
                        setBlock(level, check, air);
                    }

                    if (rounded <= radius - 1 && baseRadius >= maxRadius && height >= maxHeight) {
                        if (y == 10) {
                            setBlock(level, check, log);
                        }
                    }
                }
            }
        }
    }

    private void generateRoots(WorldGenLevel level, BlockPos pos, RandomSource random, BlockState log) {
        for (int x = -baseRadius; x <= baseRadius; x++) {
            for (int z = -baseRadius; z <= baseRadius; z++) {
                double dSq = x * x + z * z;
                long rounded = Math.round(Math.sqrt(dSq));

                if (rounded <= baseRadius) {
                    setBlock(level, pos.offset(x, 0, z), log);
                    setBlock(level, pos.offset(x + random.nextInt(2) - 1, 0, z + random.nextInt(2) - 1), log);
                    setBlock(level, pos.offset(x, random.nextInt(2), z), log);
                }

                if (rounded == baseRadius) {
                    for (int y = 0; y < height; y++) {
                        if (y < height - 1 && y > 5 && random.nextInt(12) == 0) {
                            setBlock(level, pos.offset(x, y, z), log);
                            setBlock(level, pos.offset(x + random.nextInt(2) - 1, y, z + random.nextInt(2) - 1), log);
                        }
                    }
                }
            }
        }
    }

    private void generateLowerSpawner(WorldGenLevel level, BlockPos pos) {
        BlockState web = Blocks.COBWEB.defaultBlockState();
        BlockState spawner = ModBlocks.JUMPING_SPIDER_SPAWNER.get().defaultBlockState();

        setBlock(level, pos.above(2).north(), web);
        setBlock(level, pos.above(2).south(), web);
        setBlock(level, pos.above(2).east(), web);
        setBlock(level, pos.above(2).west(), web);
        setBlock(level, pos.above(), web);
        setBlock(level, pos.above(2), spawner);
        setBlock(level, pos.above(3), web);
    }

    private void generateUpperSpawner(WorldGenLevel level, BlockPos pos) {
        BlockState web = Blocks.COBWEB.defaultBlockState();
        BlockState spawner = ModBlocks.TARANTULA_SPAWNER.get().defaultBlockState();

        if (height >= maxHeight - 3) {
            setBlock(level, pos.above(11), web);
            setBlock(level, pos.above(12).north(), web);
            setBlock(level, pos.above(12).south(), web);
            setBlock(level, pos.above(12).east(), web);
            setBlock(level, pos.above(12).west(), web);
            setBlock(level, pos.above(12), spawner);
            setBlock(level, pos.above(13), web);
        }
    }

    private void addChests(WorldGenLevel level, BlockPos pos, RandomSource random, BlockState log) {
        BlockState chest = Blocks.CHEST.defaultBlockState();

        setBlock(level, pos, chest);

        ChestBlockEntity chest1 = (ChestBlockEntity) level.getBlockEntity(pos);
        if (chest1 != null) chest1.setLootTable(ModLootTables.ROTTEN_LOG);

        if (height < maxHeight - 3) return;

        int z = random.nextInt(5) - 2;
        BlockPos chest2Pos = pos.offset(-4, 11, z);
        BlockPos chest3Pos = pos.offset(4, 11, z);

        setBlock(level, chest2Pos, chest);
        setBlock(level, chest3Pos, chest);
        setBlock(level, chest2Pos.above(), Blocks.AIR.defaultBlockState());
        setBlock(level, chest3Pos.above(), Blocks.AIR.defaultBlockState());

        ChestBlockEntity chest2 = (ChestBlockEntity) level.getBlockEntity(chest2Pos);
        ChestBlockEntity chest3 = (ChestBlockEntity) level.getBlockEntity(chest3Pos);

        if (chest2 != null) chest2.setLootTable(ModLootTables.ROTTEN_LOG);
        if (chest3 != null) chest3.setLootTable(ModLootTables.ROTTEN_LOG);
    }
}
