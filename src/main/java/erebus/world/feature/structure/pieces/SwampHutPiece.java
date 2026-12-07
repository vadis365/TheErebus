package erebus.world.feature.structure.pieces;

import erebus.registries.blocks.ModBlocks;
import erebus.registries.world.structure.ModStructurePieces;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.ScatteredFeaturePiece;
import net.minecraft.world.level.levelgen.structure.TerrainAdjustment;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.neoforged.neoforge.common.world.PieceBeardifierModifier;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Predicate;
import org.jspecify.annotations.NonNull;

public class SwampHutPiece extends ScatteredFeaturePiece implements TerrainCheckedPiece, PieceBeardifierModifier {

    private final long layoutSeed;
    private final boolean adaptTerrain;
    private BlockState LOG;
    private BlockState PLANK;
    private BlockState STAIR;
    private BlockState BRICKS;
    private BlockState FENCE;
    private BlockState DOOR;
    private boolean validated, rejected;

    public SwampHutPiece(RandomSource random, BlockPos origin) {
        super(ModStructurePieces.SWAMP_HUT.get(), origin.getX(), origin.getY(), origin.getZ(), 16, 12, 16, Direction.SOUTH);
        layoutSeed = random.nextLong();
        adaptTerrain = true;
    }

    public SwampHutPiece(StructurePieceSerializationContext context, CompoundTag tag) {
        super(ModStructurePieces.SWAMP_HUT.get(), tag);
        layoutSeed = tag.getLongOr("LayoutSeed", 0);
        adaptTerrain = tag.getBooleanOr("AdaptTerrain", false);
        validated = tag.getBooleanOr("Validated", false);
        rejected = tag.getBooleanOr("Rejected", false) || !tag.contains("LayoutSeed");
    }

    public static boolean soil(BlockState state) {
        return (state.is(BlockTags.DIRT) || state.is(BlockTags.GRASS_BLOCKS))
                && state.getFluidState().isEmpty() && !state.hasBlockEntity();
    }

    public static boolean validSite(BlockPos origin, Function<BlockPos, BlockState> blocks,
                                    Predicate<BlockPos> inBounds) {
        for (int x = 0; x < 16; x++)
            for (int z = 0; z < 16; z++) {
                var below = origin.offset(x, -1, z);
                if (!inBounds.test(below) || !soil(blocks.apply(below))
                        || !blocks.apply(below).isCollisionShapeFullBlock(EmptyBlockGetter.INSTANCE, below)) return false;
                for (int y = 0; y < 12; y++) {
                    var pos = origin.offset(x, y, z);
                    if (!inBounds.test(pos) || !blocks.apply(pos).isAir()) return false;
                }
            }
        return true;
    }

    public static boolean canAdaptSite(BlockPos origin, Function<BlockPos, BlockState> blocks,
                                       Predicate<BlockPos> inBounds) {
        for (int x = 0; x < 16; x++)
            for (int z = 0; z < 16; z++) {
                var floor = origin.offset(x, -1, z);
                if (!AdaptedStructureTerrain.supported(floor, blocks, inBounds)) return false;
                for (int height = 1; height <= 12; height++) {
                    var pos = floor.above(height);
                    if (!inBounds.test(pos) || !AdaptedStructureTerrain.clearable(blocks.apply(pos), height)) return false;
                }
            }
        return true;
    }

    @Override
    public @NonNull BoundingBox getBeardifierBox() {
        return boundingBox;
    }

    @Override
    public @NonNull TerrainAdjustment getTerrainAdjustment() {
        return adaptTerrain ? TerrainAdjustment.BEARD_THIN : TerrainAdjustment.NONE;
    }

    @SuppressWarnings("removal")
    @Override
    public int getGroundLevelDelta() {
        return 0;
    }

    @Override
    protected void addAdditionalSaveData(@NonNull StructurePieceSerializationContext context, @NonNull CompoundTag tag) {
        super.addAdditionalSaveData(context, tag);
        tag.putLong("LayoutSeed", layoutSeed);
        tag.putBoolean("AdaptTerrain", adaptTerrain);
        tag.putBoolean("Validated", validated);
        tag.putBoolean("Rejected", rejected);
    }

    @Override
    public synchronized boolean isRejected() {
        return rejected;
    }

    public BlockPos origin() {
        return new BlockPos(boundingBox.minX(), boundingBox.minY(), boundingBox.minZ());
    }

    @Override
    public synchronized void postProcess(@NonNull WorldGenLevel level, @NonNull StructureManager manager, @NonNull ChunkGenerator generator,
                                         @NonNull RandomSource random, @NonNull BoundingBox clip, @NonNull ChunkPos chunk, @NonNull BlockPos ignored) {
        if (rejected) return;
        if (!validated) {
            boolean valid = adaptTerrain
                    ? canAdaptSite(origin(), level::getBlockState, p -> !level.isOutsideBuildHeight(p))
                    : validSite(origin(), level::getBlockState, p -> !level.isOutsideBuildHeight(p));
            if (!valid) {
                rejected = true;
                return;
            }
            validated = true;
        }
        if (adaptTerrain) {
            for (int x = 0; x < 16; x++)
                for (int z = 0; z < 16; z++)
                    AdaptedStructureTerrain.prepareColumn(level, clip, origin().offset(x, -1, z), 12,
                            Blocks.GRASS_BLOCK.defaultBlockState(), Blocks.DIRT.defaultBlockState());
        }
        for (var entry : layout().entrySet()) {
            var pos = entry.getKey();
            if (clip.isInside(pos) && level.isEmptyBlock(pos) && !entry.getValue().isAir()
                    && level.setBlock(pos, entry.getValue(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE)) {
                if (entry.getValue().getBlock() instanceof FenceBlock || entry.getValue().getBlock() instanceof StairBlock
                        || entry.getValue().getBlock() instanceof DoorBlock) level.getChunk(pos).markPosForPostprocessing(pos);
            }
        }
    }

    private void setupBlockStates() {
        LOG = ModBlocks.LOG_MOSSBARK.get().defaultBlockState();
        PLANK = ModBlocks.PLANKS_MOSSBARK.get().defaultBlockState();
        STAIR = ModBlocks.STAIRS_MOSSBARK.get().defaultBlockState();
        BRICKS = ModBlocks.UMBERCOBBLE.get().defaultBlockState();
        FENCE = ModBlocks.FENCE_MOSSBARK.get().defaultBlockState();
        DOOR = ModBlocks.DOOR_MOSSBARK.get().defaultBlockState();
    }

    public synchronized Map<BlockPos, BlockState> layout() {
        var level = new LinkedHashMap<BlockPos, BlockState>();
        var pos = origin();
        var random = RandomSource.create(layoutSeed);
        setupBlockStates();
        verticalBeam(level, pos.offset(5, 0, 5), LOG, 4);
        verticalBeam(level, pos.offset(10, 0, 5), LOG, 4);
        verticalBeam(level, pos.offset(5, 0, 10), LOG, 4);
        verticalBeam(level, pos.offset(10, 0, 10), LOG, 4);

        verticalBeam(level, pos.offset(4, 4, 4), LOG, 3);
        verticalBeam(level, pos.offset(11, 4, 4), LOG, 3);
        verticalBeam(level, pos.offset(4, 4, 11), LOG, 3);
        verticalBeam(level, pos.offset(11, 4, 11), LOG, 3);

        verticalBeam(level, pos.offset(4, 5, 5), LOG, 4);
        verticalBeam(level, pos.offset(11, 5, 5), LOG, 4);
        verticalBeam(level, pos.offset(4, 5, 10), LOG, 4);
        verticalBeam(level, pos.offset(11, 5, 10), LOG, 4);

        verticalBeam(level, pos.offset(5, 5, 4), LOG, 4);
        verticalBeam(level, pos.offset(10, 5, 4), LOG, 4);
        verticalBeam(level, pos.offset(5, 5, 11), LOG, 4);
        verticalBeam(level, pos.offset(10, 5, 11), LOG, 4);

        verticalBeam(level, pos.offset(4, 8, 6), LOG, 2);
        verticalBeam(level, pos.offset(11, 8, 6), LOG, 2);
        verticalBeam(level, pos.offset(4, 8, 9), LOG, 2);
        verticalBeam(level, pos.offset(11, 8, 9), LOG, 2);

        verticalBeam(level, pos.offset(6, 8, 4), LOG, 2);
        verticalBeam(level, pos.offset(9, 8, 4), LOG, 2);
        verticalBeam(level, pos.offset(6, 8, 11), LOG, 2);
        verticalBeam(level, pos.offset(9, 8, 11), LOG, 2);

        verticalBeam(level, pos.offset(4, 9, 7), LOG, 2);
        verticalBeam(level, pos.offset(11, 9, 7), LOG, 2);
        verticalBeam(level, pos.offset(4, 9, 8), LOG, 2);
        verticalBeam(level, pos.offset(11, 9, 8), LOG, 2);

        verticalBeam(level, pos.offset(7, 9, 4), LOG, 2);
        verticalBeam(level, pos.offset(7, 9, 11), LOG, 2);
        verticalBeam(level, pos.offset(8, 9, 4), LOG, 2);
        verticalBeam(level, pos.offset(8, 9, 11), LOG, 2);

        for (int direction = 0; direction < 4; direction++) {
            rotatedBeam(level, pos, 6, 5, BRICKS, 4, direction);

            // bottom window
            rotatedBeam(level, pos.above(), 6, 5, PLANK, 1, direction);
            rotatedBeam(level, pos.above(), 7, 5, FENCE, 2, direction);
            rotatedBeam(level, pos.above(), 9, 5, PLANK, 1, direction);

            rotatedBeam(level, pos.above(2), 6, 5, PLANK, 4, direction);
            rotatedBeam(level, pos.above(3), 6, 5, PLANK, 4, direction);
            rotatedBeam(level, pos.above(4), 5, 5, PLANK, 6, direction);
            rotatedBeam(level, pos.above(4), 5, 4, PLANK, 6, direction);
            rotatedBeam(level, pos.above(3), 4, 4, getStairRotations(STAIR, direction == 0 ? 6 : direction == 1 ? 4 : direction == 2 ? 7 : 5), 8, direction);

            // mid window
            rotatedBeam(level, pos.above(5), 6, 4, PLANK, 1, direction);
            rotatedBeam(level, pos.above(5), 7, 4, FENCE, 2, direction);
            rotatedBeam(level, pos.above(5), 9, 4, PLANK, 1, direction);
            rotatedBeam(level, pos.above(6), 6, 4, FENCE, 4, direction);
            rotatedBeam(level, pos.above(7), 6, 4, PLANK, 4, direction);

            // top window
            rotatedBeam(level, pos.above(8), 7, 4, FENCE, 2, direction);

            rotatedBeam(level, pos.above(7), 4, 4, PLANK, 1, direction);
            rotatedBeam(level, pos.above(7), 11, 4, PLANK, 1, direction);

            // STAIR left
            int dir = direction == 0 ? 2 : direction == 1 ? 0 : direction == 2 ? 3 : 1;
            rotatedBeam(level, pos.above(11), 3, 7, getStairRotations(STAIR, dir), 4, direction);
            rotatedBeam(level, pos.above(10), 3, 6, getStairRotations(STAIR, dir), 4, direction);
            rotatedBeam(level, pos.above(9), 3, 5, getStairRotations(STAIR, dir), 3, direction);
            rotatedBeam(level, pos.above(8), 3, 4, getStairRotations(STAIR, dir), 2, direction);
            dir = direction == 0 ? 7 : direction == 1 ? 5 : direction == 2 ? 6 : 4;
            rotatedBeam(level, pos.above(10), 3, 7, getStairRotations(STAIR, dir), 1, direction);
            rotatedBeam(level, pos.above(9), 3, 6, getStairRotations(STAIR, dir), 1, direction);
            rotatedBeam(level, pos.above(8), 3, 5, getStairRotations(STAIR, dir), 1, direction);

            // STAIR right
            dir = direction == 0 ? 3 : direction == 1 ? 1 : direction == 2 ? 2 : 0;
            rotatedBeam(level, pos.above(11), 3, 8, getStairRotations(STAIR, dir), 4, direction);
            rotatedBeam(level, pos.above(10), 3, 9, getStairRotations(STAIR, dir), 4, direction);
            rotatedBeam(level, pos.above(9), 3, 10, getStairRotations(STAIR, dir), 3, direction);
            rotatedBeam(level, pos.above(8), 3, 11, getStairRotations(STAIR, dir), 2, direction);
            dir = direction == 0 ? 6 : direction == 1 ? 4 : direction == 2 ? 7 : 5;
            rotatedBeam(level, pos.above(10), 3, 8, getStairRotations(STAIR, dir), 1, direction);
            rotatedBeam(level, pos.above(9), 3, 9, getStairRotations(STAIR, dir), 1, direction);
            rotatedBeam(level, pos.above(8), 3, 10, getStairRotations(STAIR, dir), 1, direction);

            //STAIR apex
            rotatedBeam(level, pos.above(11), 7, 7, PLANK, 1, direction);
            rotatedBeam(level, pos.above(11), 7, 8, PLANK, 1, direction);
        }

        boolean leftExtension = random.nextBoolean();
        boolean rightExtension = random.nextBoolean();
        boolean backExtension = random.nextBoolean();

        if (!leftExtension && !rightExtension && !backExtension) {
            int direction = random.nextInt(4);

            rotatedBeam(level, pos, 7, 5, getDoorRotations(DOOR, direction == 1 ? 1 : direction == 3 ? 3 : direction == 2 ? 2 : 0).setValue(DoorBlock.HINGE, direction == 0 || direction == 2 ? DoorHingeSide.RIGHT : DoorHingeSide.LEFT), 1, direction);
            rotatedBeam(level, pos.above(), 7, 5, getDoorRotations(DOOR, direction == 1 ? 5 : direction == 3 ? 7 : direction == 2 ? 6 : 4).setValue(DoorBlock.HINGE, direction == 0 || direction == 2 ? DoorHingeSide.RIGHT : DoorHingeSide.LEFT), 1, direction);
            rotatedBeam(level, pos, 8, 5, getDoorRotations(DOOR, direction == 1 ? 1 : direction == 3 ? 3 : direction == 2 ? 2 : 0).setValue(DoorBlock.HINGE, direction == 0 || direction == 2 ? DoorHingeSide.LEFT : DoorHingeSide.RIGHT), 1, direction);
            rotatedBeam(level, pos.above(), 8, 5, getDoorRotations(DOOR, direction == 1 ? 5 : direction == 3 ? 7 : direction == 2 ? 6 : 4).setValue(DoorBlock.HINGE, direction == 0 || direction == 2 ? DoorHingeSide.LEFT : DoorHingeSide.RIGHT), 1, direction);
        }

        if (leftExtension) addExtension(level, pos, 1);
        if (backExtension) addExtension(level, pos, 2);
        if (rightExtension) addExtension(level, pos, 3);
        return Collections.unmodifiableMap(level);
    }

    private void addExtension(Map<BlockPos, BlockState> level, BlockPos pos, int direction) {
        rotatedBeam(level, pos.above(2), 2, 6, getLogRotations(LOG, direction == 0 || direction == 2 ? 4 : 8), 3, direction);
        rotatedBeam(level, pos.above(2), 2, 9, getLogRotations(LOG, direction == 0 || direction == 2 ? 4 : 8), 3, direction);

        for (int beamHeight = 0; beamHeight < 2; beamHeight++) {
            rotatedBeam(level, pos.above(beamHeight), 1, 6, LOG, 1, direction);
            rotatedBeam(level, pos.above(beamHeight), 1, 9, LOG, 1, direction);
            rotatedBeam(level, pos.above(beamHeight), 4, 6, LOG, 1, direction);
            rotatedBeam(level, pos.above(beamHeight), 4, 9, LOG, 1, direction);
        }

        for (int l = 0; l < 4; l++) {
            rotatedBeam(level, pos.above(2), 1, 6 + l, getLogRotations(LOG, direction == 0 || direction == 2 ? 4 : 8), 1, direction);
        }

        for (int l = 0; l < 2; l++) {
            rotatedBeam(level, pos.above(3), 1, 7 + l, PLANK, 1, direction);
        }

        for (int l = 0; l < 2; l++) {
            for (int h = 0; h < 3; h++) {
                rotatedBeam(level, pos.above(h), 5, 7 + l, Blocks.AIR.defaultBlockState(), 1, direction);
            }
        }

        for (int l = 0; l < 2; l++) {
            rotatedBeam(level, pos, 1, 7 + l, BRICKS, 1, direction);
            rotatedBeam(level, pos.above(), 1, 7 + l, FENCE, 1, direction);
        }

        rotatedBeam(level, pos, 2, 6, BRICKS, 2, direction);
        rotatedBeam(level, pos.above(), 2, 6, FENCE, 2, direction);

        rotatedBeam(level, pos, 2, 9, BRICKS, 1, direction);
        rotatedBeam(level, pos.above(), 2, 9, PLANK, 1, direction);

        rotatedBeam(level, pos, 3, 9, getDoorRotations(DOOR, direction == 1 ? 1 : direction == 2 ? 2 : direction == 3 ? 3 : 0).setValue(DoorBlock.HINGE, direction == 0 || direction == 2 ? DoorHingeSide.RIGHT : DoorHingeSide.LEFT), 1, direction);
        rotatedBeam(level, pos.above(), 3, 9, getDoorRotations(DOOR, direction == 1 ? 5 : direction == 2 ? 6 : direction == 3 ? 7 : 4).setValue(DoorBlock.HINGE, direction == 0 || direction == 2 ? DoorHingeSide.RIGHT : DoorHingeSide.LEFT), 1, direction);

        int lower = direction == 0 ? 2 : direction == 1 ? 0 : direction == 2 ? 3 : 1;
        int upper = direction == 0 ? 7 : direction == 1 ? 5 : direction == 2 ? 6 : 4;
        rotatedBeam(level, pos.above(2), 0, 5, getStairRotations(STAIR, lower), 5, direction);
        rotatedBeam(level, pos.above(3), 0, 6, getStairRotations(STAIR, lower), 5, direction);
        rotatedBeam(level, pos.above(4), 0, 7, getStairRotations(STAIR, lower), 5, direction);
        rotatedBeam(level, pos.above(2), 0, 8, getStairRotations(STAIR, upper), 5, direction);
        rotatedBeam(level, pos.above(3), 0, 9, getStairRotations(STAIR, upper), 5, direction);

        lower = direction == 0 ? 3 : direction == 1 ? 1 : direction == 2 ? 2 : 0;
        upper = direction == 0 ? 6 : direction == 1 ? 4 : direction == 2 ? 7 : 5;
        rotatedBeam(level, pos.above(4), 0, 8, getStairRotations(STAIR, lower), 4, direction);
        rotatedBeam(level, pos.above(3), 0, 9, getStairRotations(STAIR, lower), 4, direction);
        rotatedBeam(level, pos.above(2), 0, 10, getStairRotations(STAIR, lower), 5, direction);
        rotatedBeam(level, pos.above(3), 0, 8, getStairRotations(STAIR, upper), 1, direction);
        rotatedBeam(level, pos.above(2), 0, 9, getStairRotations(STAIR, upper), 1, direction);

        rotatedBeam(level, pos.above(3), 4, 6, PLANK, 1, direction);
        rotatedBeam(level, pos.above(3), 4, 9, PLANK, 1, direction);
    }

    private void rotatedBeam(Map<BlockPos, BlockState> level, BlockPos pos, int a, int b, BlockState block, int size, int direction) {
        int LENGTH = 16;
        switch (direction) {
            case 0 -> {
                for (int x = a; x < a + size; x++) setBlock(level, pos.offset(x, 0, b), block);
            }
            case 1 -> {
                for (int z = a; z < a + size; z++) setBlock(level, pos.offset(b, 0, z), block);
            }
            case 2 -> {
                for (int x = LENGTH - a - 1; x > LENGTH - a - size - 1; x--) setBlock(level, pos.offset(x, 0, LENGTH - b - 1), block);
            }
            case 3 -> {
                for (int z = LENGTH - a - 1; z > LENGTH - a - size - 1; z--) setBlock(level, pos.offset(LENGTH - b - 1, 0, z), block);
            }
        }
    }

    private void verticalBeam(Map<BlockPos, BlockState> level, BlockPos pos, BlockState block, int size) {
        for (int y = 0; y < size; y++) {
            setBlock(level, pos.above(y), block);
        }
    }

    private void horizontalBeam(Map<BlockPos, BlockState> level, BlockPos pos, BlockState block, int size, Direction.Axis axis) {
        switch (axis) {
            case X -> {
                for (int x = 0; x < size; x++) {
                    setBlock(level, pos.offset(x, 0, 0), block);
                }
            }
            case Z -> {
                for (int z = 0; z < size; z++) {
                    setBlock(level, pos.offset(0, 0, z), block);
                }
            }
        }
    }

    private BlockState getStairRotations(BlockState state, int direction) {
        return switch (direction) {
            case 0 -> state.setValue(StairBlock.FACING, Direction.EAST);
            case 1 -> state.setValue(StairBlock.FACING, Direction.WEST);
            case 2 -> state.setValue(StairBlock.FACING, Direction.SOUTH);
            case 3 -> state.setValue(StairBlock.FACING, Direction.NORTH);
            case 4 -> state.setValue(StairBlock.FACING, Direction.EAST).setValue(StairBlock.HALF, Half.TOP);
            case 5 -> state.setValue(StairBlock.FACING, Direction.WEST).setValue(StairBlock.HALF, Half.TOP);
            case 6 -> state.setValue(StairBlock.FACING, Direction.SOUTH).setValue(StairBlock.HALF, Half.TOP);
            case 7 -> state.setValue(StairBlock.FACING, Direction.NORTH).setValue(StairBlock.HALF, Half.TOP);
            default -> state;
        };
    }

    private BlockState getDoorRotations(BlockState state, int direction) {
        return switch (direction) {
            case 0 -> state.setValue(DoorBlock.FACING, Direction.SOUTH).setValue(DoorBlock.HALF, DoubleBlockHalf.LOWER);
            case 1 -> state.setValue(DoorBlock.FACING, Direction.EAST).setValue(DoorBlock.HALF, DoubleBlockHalf.LOWER);
            case 2 -> state.setValue(DoorBlock.FACING, Direction.NORTH).setValue(DoorBlock.HALF, DoubleBlockHalf.LOWER);
            case 3 -> state.setValue(DoorBlock.FACING, Direction.WEST).setValue(DoorBlock.HALF, DoubleBlockHalf.LOWER);
            case 4 -> state.setValue(DoorBlock.FACING, Direction.SOUTH).setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER);
            case 5 -> state.setValue(DoorBlock.FACING, Direction.EAST).setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER);
            case 6 -> state.setValue(DoorBlock.FACING, Direction.NORTH).setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER);
            case 7 -> state.setValue(DoorBlock.FACING, Direction.WEST).setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER);
            default -> state;
        };
    }

    private BlockState getLogRotations(BlockState state, int axis) {
        return switch (axis) {
            case 0 -> state.setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
            case 4 -> state.setValue(RotatedPillarBlock.AXIS, Direction.Axis.X);
            case 8 -> state.setValue(RotatedPillarBlock.AXIS, Direction.Axis.Z);
            default -> state;
        };
    }

    private void setBlock(Map<BlockPos, BlockState> level, BlockPos pos, BlockState block) {
        level.put(pos.immutable(), block);
    }
}
