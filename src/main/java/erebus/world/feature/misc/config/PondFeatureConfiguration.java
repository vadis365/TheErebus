package erebus.world.feature.misc.config;

import erebus.registries.blocks.ModBlocks;
import erebus.registries.world.ModBiomes;
import erebus.world.feature.plant.GroundCoverPlacement;
import erebus.world.feature.structure.DragonflyDungeon;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import org.jetbrains.annotations.NotNull;

public class PondFeatureConfiguration extends Feature<NoneFeatureConfiguration> {
    private static final int WATER_SURFACE_LAYER = 3;

    public PondFeatureConfiguration() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(@NotNull FeaturePlaceContext<NoneFeatureConfiguration> context) {
        var level = context.level();
        var originPos = context.origin();
        var random = context.random();

        double size = level.getBiome(originPos).is(ModBiomes.SUBTERRANEAN_SAVANNAH.getResourceKey())
                ? (random.nextDouble() + 0.75D) * 1.2D
                : (random.nextDouble() + 0.7D) * 1.5D;

        if (level.isOutsideBuildHeight(originPos.below(5))) return false;

        var basePos = originPos.below(4);
        boolean[] waterBlockPositions = new boolean[2048];
        random.nextInt(4); // Retain the unused legacy draw before the ellipsoids.

        for (int ellipsoidCount = 0, totalEllipsoids = random.nextInt(3) + 5; ellipsoidCount < totalEllipsoids; ellipsoidCount++) {
            double ellipsoidWidth = (random.nextDouble() * 6.0D + 3.0D) * size * (0.4D + random.nextDouble() * 0.6D);
            double ellipsoidHeight = (random.nextDouble() * 4.0D + 2.0D) * size / 2.5D;
            double ellipsoidDepth = (random.nextDouble() * 6.0D + 3.0D) * size * (0.4D + random.nextDouble() * 0.6D);

            double centerX = random.nextDouble() * (16.0D - ellipsoidWidth - 2.0D) + 1.0D + ellipsoidWidth / 2.0D;
            double centerY = random.nextDouble() * (8.0D - ellipsoidHeight - 4.0D) + 2.0D + ellipsoidHeight / 2.0D;
            double centerZ = random.nextDouble() * (16.0D - ellipsoidDepth - 2.0D) + 1.0D + ellipsoidDepth / 2.0D;

            for (int x = 1; x < 15; x++) {
                for (int z = 1; z < 15; z++) {
                    for (int y = 1; y < 7; y++) {
                        double normalizedX = (x - centerX) / (ellipsoidWidth / 2.0D);
                        double normalizedY = (y - centerY) / (ellipsoidHeight / 2.0D);
                        double normalizedZ = (z - centerZ) / (ellipsoidDepth / 2.0D);

                        double squaredDistance = normalizedX * normalizedX + normalizedY * normalizedY + normalizedZ * normalizedZ;

                        if (squaredDistance < 1.0D) {
                            waterBlockPositions[(x * 16 + z) * 8 + y] = true;
                        }
                    }
                }
            }
        }

        if (!BasinShape.hasConnectedFluid(waterBlockPositions, WATER_SURFACE_LAYER)) return false;
        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                for (int y = 0; y < 8; y++) {
                    boolean isEdgeBlock = !waterBlockPositions[(x * 16 + z) * 8 + y] && (
                            (x < 15 && waterBlockPositions[((x + 1) * 16 + z) * 8 + y]) ||
                                    (x > 0 && waterBlockPositions[((x - 1) * 16 + z) * 8 + y]) ||
                                    (z < 15 && waterBlockPositions[(x * 16 + z + 1) * 8 + y]) ||
                                    (z > 0 && waterBlockPositions[(x * 16 + z - 1) * 8 + y]) ||
                                    (y < 7 && waterBlockPositions[(x * 16 + z) * 8 + y + 1]) ||
                                    (y > 0 && waterBlockPositions[(x * 16 + z) * 8 + y - 1])
                    );
                    boolean inCavity = waterBlockPositions[(x * 16 + z) * 8 + y];
                    if (!inCavity && !isEdgeBlock) continue;

                    var target = basePos.offset(x, y, z);
                    if (level.isOutsideBuildHeight(target)) return false;
                    BlockState state = level.getBlockState(target);
                    if (state.hasBlockEntity() || state.is(BlockTags.FEATURES_CANNOT_REPLACE)) return false;
                    if (isEdgeBlock && (y > WATER_SURFACE_LAYER && !state.getFluidState().isEmpty()
                            || y <= WATER_SURFACE_LAYER && !state.isSolid() && !state.is(Blocks.WATER))) return false;
                }
            }
        }

        if (DragonflyDungeon.overlaps(level, BoundingBox.fromCorners(basePos.below(4), basePos.offset(15, 13, 15)))) return false;
        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                for (int y = 0; y < 8; y++) {
                    if (waterBlockPositions[(x * 16 + z) * 8 + y]) {
                        BlockPos waterPos = basePos.offset(x, y, z);
                        level.setBlock(waterPos, y > WATER_SURFACE_LAYER ? Blocks.AIR.defaultBlockState() : Blocks.WATER.defaultBlockState(), 3);
                    }
                }
            }
        }

        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                for (int y = 0; y < 8; y++) {
                    if (waterBlockPositions[(x * 16 + z) * 8 + y]) {
                        BlockPos belowWaterPos = basePos.offset(x, y, z).below();
                        BlockState state = level.getBlockState(belowWaterPos);
                        if (state.is(Blocks.DIRT) && level.isEmptyBlock(belowWaterPos.above())) {
                            if (level.getBiome(belowWaterPos).is(ModBiomes.FUNGAL_FOREST.getResourceKey())) {
                                level.setBlock(belowWaterPos, Blocks.MYCELIUM.defaultBlockState(), 2);
                            } else {
                                level.setBlock(belowWaterPos, Blocks.GRASS_BLOCK.defaultBlockState(), 2);
                            }
                        }
                    }
                }
            }
        }

        var biome = level.getBiome(basePos);

        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                for (int y = 0; y < 8; y++) {
                    boolean isEdgeBlock = !waterBlockPositions[(x * 16 + z) * 8 + y] && (
                            (x < 15 && waterBlockPositions[((x + 1) * 16 + z) * 8 + y]) ||
                                    (x > 0 && waterBlockPositions[((x - 1) * 16 + z) * 8 + y]) ||
                                    (z < 15 && waterBlockPositions[(x * 16 + z + 1) * 8 + y]) ||
                                    (z > 0 && waterBlockPositions[(x * 16 + z - 1) * 8 + y]) ||
                                    (y < 7 && waterBlockPositions[(x * 16 + z) * 8 + y + 1]) ||
                                    (y > 0 && waterBlockPositions[(x * 16 + z) * 8 + y - 1])
                    );
                    if (!isEdgeBlock) continue;

                    boolean underwater = y <= WATER_SURFACE_LAYER;
                    if (!underwater && !random.nextBoolean()) continue;

                    var bank = basePos.offset(x, y, z);
                    var surface = level.getBlockState(bank);
                    if (!surface.isSolid()) continue;
                    if (!underwater && (surface.is(Blocks.GRASS_BLOCK) || surface.is(Blocks.MYCELIUM)
                            || surface.is(Blocks.COARSE_DIRT))) continue;
                    level.setBlock(bank, bankMaterial(level, bank, surface).defaultBlockState(), 2);
                }
            }
        }

        if (random.nextBoolean()) {
            for (int clayCount = 0, clayX, clayZ; clayCount < 2 + random.nextInt(6); clayCount++) {
                clayX = basePos.getX() + random.nextInt(8) + 4;
                clayZ = basePos.getZ() + random.nextInt(8) + 4;

                for (int y = 0; y < 8; y++) {
                    var clayPos = new BlockPos(clayX, basePos.getY() + y, clayZ);
                    if (level.getBlockState(clayPos).is(Blocks.SAND)) {
                        double clayRadius = random.nextDouble() * 1.3D + 1.8D;
                        int clayRange = (int) Math.ceil(clayRadius);

                        for (int px = clayX - clayRange; px <= clayX + clayRange; px++) {
                            for (int pz = clayZ - clayRange; pz <= clayZ + clayRange; pz++) {
                                for (int py = basePos.getY() + y - clayRange; py <= basePos.getY() + y + clayRange; py++) {
                                    var checkPos = new BlockPos(px, py, pz);
                                    if (level.getBlockState(checkPos).is(Blocks.SAND) && Math.sqrt(Math.pow(px - clayX, 2) + Math.pow(py - (basePos.getY() + y), 2) + Math.pow(pz - clayZ, 2)) <= clayRadius + random.nextFloat() * 0.3F) {
                                        level.setBlock(checkPos, Blocks.CLAY.defaultBlockState(), 2);
                                    }
                                }
                            }
                        }
                        break;
                    }
                }
            }
        }

        for (int lilyCount = 0; lilyCount < 5; lilyCount++) {
            var lilyPadPos = new BlockPos(
                    basePos.getX() + random.nextInt(8) - random.nextInt(8) + 8,
                    basePos.getY() + 2 + random.nextInt(6),
                    basePos.getZ() + random.nextInt(8) - random.nextInt(8) + 8
            );

            if (level.isEmptyBlock(lilyPadPos) && Blocks.LILY_PAD.defaultBlockState().canSurvive(level, lilyPadPos)) {
                level.setBlock(lilyPadPos, Blocks.LILY_PAD.defaultBlockState(), 2);
            }
        }

        for (int caneCount = 0; caneCount < 30; caneCount++) {
            int x = basePos.getX() + random.nextInt(16);
            int y = basePos.getY() + 3 + random.nextInt(5);
            int z = basePos.getZ() + random.nextInt(16);
            var groundPos = new BlockPos(x, y, z).below();
            var state = level.getBlockState(groundPos);

            var cane = Blocks.SUGAR_CANE.defaultBlockState();
            if ((state.is(Blocks.GRASS_BLOCK) || state.is(BlockTags.SAND) || state.is(ModBlocks.MUD.get()))
                    && cane.canSurvive(level, groundPos.above())) {
                for (int height = 0; height < 1 + random.nextInt(7); height++) {
                    var canePos = new BlockPos(x, y + height, z);
                    if (!level.isOutsideBuildHeight(canePos) && level.isEmptyBlock(canePos)) {
                        level.setBlock(canePos, cane, 2);
                    } else {
                        break;
                    }
                }
            }
        }

        for (int rushCount = 0; rushCount < 50; rushCount++) {
            int x = basePos.getX() + random.nextInt(16);
            int y = basePos.getY() + 3 + random.nextInt(5);
            int z = basePos.getZ() + random.nextInt(16);
            var groundPos = new BlockPos(x, y, z).below();
            var state = level.getBlockState(groundPos);

            if (state.is(BlockTags.SAND) || state.is(ModBlocks.MUD.get())) {
                var rushPos = new BlockPos(x, y, z);
                var rush = ModBlocks.BULLRUSH.get().defaultBlockState();
                if (!level.isOutsideBuildHeight(rushPos.above()) && level.isEmptyBlock(rushPos)
                        && level.isEmptyBlock(rushPos.above()) && rush.canSurvive(level, rushPos)) {
                    DoublePlantBlock.placeAt(level, rush, rushPos, 2);
                    level.getChunk(rushPos).markPosForPostprocessing(rushPos);
                    level.getChunk(rushPos.above()).markPosForPostprocessing(rushPos.above());
                }
            }
        }

        if (biome.is(ModBiomes.ELYSIAN_FIELDS_KEY) || biome.is(ModBiomes.ELYSIAN_FOREST_KEY)) {
            placeBankGrass(level, basePos, waterBlockPositions);
        }
        return true;
    }

    private static Block bankMaterial(WorldGenLevel level, BlockPos bank, BlockState surface) {
        boolean unsupported = FallingBlock.isFree(level.getBlockState(bank.below()));
        var biome = level.getBiome(bank);
        if (surface.is(Blocks.RED_SAND) || surface.is(Blocks.RED_SANDSTONE)
                || biome.is(ModBiomes.ULTERIOR_OUTBACK_KEY)) {
            return unsupported ? Blocks.RED_SANDSTONE : Blocks.RED_SAND;
        }
        if (surface.is(ModBlocks.MUD) || biome.is(ModBiomes.UNDERGROUND_JUNGLE_KEY)
                || biome.is(ModBiomes.SUBMERGED_SWAMP_KEY) || biome.is(ModBiomes.ROOTWATER_MARSH_KEY)) {
            return ModBlocks.MUD.get();
        }
        return unsupported ? Blocks.SANDSTONE : Blocks.SAND;
    }

    private static void placeBankGrass(WorldGenLevel level, BlockPos base, boolean[] cavity) {
        // Give bank vegetation its own seed to preserve the pond layout.
        var random = RandomSource.create(level.getSeed()).forkPositional().at(base);
        var shortGrass = Blocks.SHORT_GRASS.defaultBlockState();
        var tallGrass = Blocks.TALL_GRASS.defaultBlockState();
        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                if (cavity[(x * 16 + z) * 8 + WATER_SURFACE_LAYER]
                        || !isNearWater(cavity, x, z) || random.nextBoolean()) continue;

                for (int y = 7; y >= WATER_SURFACE_LAYER; y--) {
                    var soil = base.offset(x, y, z);
                    var plant = soil.above();
                    if (level.isOutsideBuildHeight(plant) || !level.getBlockState(soil).is(Blocks.GRASS_BLOCK)
                            || !level.isEmptyBlock(plant) || !level.ensureCanWrite(plant)) continue;

                    if (random.nextInt(6) == 0 && GroundCoverPlacement.place(level, plant, tallGrass)
                            || GroundCoverPlacement.place(level, plant, shortGrass)) break;
                }
            }
        }
    }

    private static boolean isNearWater(boolean[] cavity, int x, int z) {
        for (int checkX = Math.max(0, x - 2); checkX <= Math.min(15, x + 2); checkX++) {
            for (int checkZ = Math.max(0, z - 2); checkZ <= Math.min(15, z + 2); checkZ++) {
                if (cavity[(checkX * 16 + checkZ) * 8 + WATER_SURFACE_LAYER]) return true;
            }
        }
        return false;
    }

}
