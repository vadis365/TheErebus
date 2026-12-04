package erebus.world.feature.structure.pieces;

import erebus.registries.blocks.ModBlocks;
import erebus.registries.data.ModLootTables;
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
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.VegetationBlock;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.ScatteredFeaturePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.NonNull;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Predicate;

public class DragonflyDungeonPiece extends ScatteredFeaturePiece implements TerrainCheckedPiece {
    private static final int POOL_RADIUS = 6;
    private static final int BANK_RADIUS = POOL_RADIUS + 1;

    private final Direction opening;
    private boolean validated;
    private boolean rejected;

    public DragonflyDungeonPiece(RandomSource random, BlockPos center) {
        super(ModStructurePieces.DRAGONFLY_DUNGEON.get(), center.getX() - BANK_RADIUS, center.getY() - 2, center.getZ() - BANK_RADIUS,
                BANK_RADIUS * 2 + 1, 6, BANK_RADIUS * 2 + 1, Direction.SOUTH);
        opening = Direction.Plane.HORIZONTAL.getRandomDirection(random);
    }

    public DragonflyDungeonPiece(StructurePieceSerializationContext ignoredContext, CompoundTag tag) {
        super(ModStructurePieces.DRAGONFLY_DUNGEON.get(), tag);
        opening = Direction.from2DDataValue(tag.getIntOr("Opening", 0));
        validated = tag.getBooleanOr("Validated", false);
        rejected = tag.getBooleanOr("Rejected", false);
        if (!tag.getBooleanOr("Pool", false)) rejected = true;
    }

    public static boolean validSite(BlockPos center, Function<BlockPos, BlockState> blocks,
                                    Predicate<BlockPos> inBounds) {
        if (!inBounds.test(center.below(3)) || !inBounds.test(center.above(3))
                || !clearAboveWater(blocks.apply(center))) return false;
        var middle = blocks.apply(center.below());
        if (!AdaptedStructureTerrain.ground(middle) && !middle.is(Blocks.WATER)) return false;
        for (int x = -BANK_RADIUS; x <= BANK_RADIUS; x++)
            for (int z = -BANK_RADIUS; z <= BANK_RADIUS; z++) {
                int distance = x * x + z * z;
                if (distance > BANK_RADIUS * BANK_RADIUS) continue;
                var surface = center.offset(x, -1, z);
                if (!canShapePool(blocks.apply(surface))) return false;
                var floor = surface.below();
                var floorState = blocks.apply(floor);
                if (!solidBank(floorState, floor)
                        && (!canShapePool(floorState) || !solidFoundation(blocks.apply(floor.below()), floor.below()))) return false;
                if (distance <= POOL_RADIUS * POOL_RADIUS) {
                    for (int y = 0; y <= 3; y++)
                        if (!clearAboveWater(blocks.apply(center.offset(x, y, z)))) return false;
                }
            }
        return true;
    }

    private static boolean clearAboveWater(BlockState state) {
        return !state.hasBlockEntity() && state.getFluidState().isEmpty()
                && (state.isAir() || state.canBeReplaced() || state.getBlock() instanceof VegetationBlock
                || state.is(Blocks.LILY_PAD) || isSwampDecoration(state));
    }

    private static boolean isSwampDecoration(BlockState state) {
        return state.is(BlockTags.LOGS) || state.is(BlockTags.LEAVES) || state.is(Blocks.COCOA) || state.is(ModBlocks.SWAMP_VENT);
    }

    private static boolean canShapePool(BlockState state) {
        return clearAboveWater(state) || state.is(Blocks.WATER) || AdaptedStructureTerrain.ground(state);
    }

    private static boolean solidBank(BlockState state, BlockPos pos) {
        return AdaptedStructureTerrain.ground(state) && state.isCollisionShapeFullBlock(EmptyBlockGetter.INSTANCE, pos);
    }

    private static boolean solidFoundation(BlockState state, BlockPos pos) {
        return solidBank(state, pos)
                || state.is(BlockTags.LOGS) && state.getFluidState().isEmpty() && state.isCollisionShapeFullBlock(EmptyBlockGetter.INSTANCE, pos);
    }

    private static void generateMainLilyPad(Map<BlockPos, BlockState> plan, BlockPos pos) {
        for (int x = -6; x <= 6; x++) {
            for (int z = -6; z <= 6; z++) {
                double dSqCylinder = Math.pow(x, 2) + Math.pow(z, 2);
                long rounded = Math.round(Math.sqrt(dSqCylinder));

                if (rounded < 6) {
                    if (dSqCylinder <= Math.pow(6, 2)) {
                        setBlock(plan, pos.offset(x, 0, z), ModBlocks.GIANT_LILY_PAD.get().defaultBlockState());
                    }
                }

                if (rounded == 5) {
                    if (dSqCylinder <= Math.pow(6, 2)) {
                        setBlock(plan, pos.offset(x, 1, z), ModBlocks.GIANT_LILY_PAD.get().defaultBlockState());
                    }
                }
            }
        }
    }

    private static void northAirGap(Map<BlockPos, BlockState> plan, BlockPos pos) {
        for (int z = -5; z < -1; z++) {
            zAirGap(plan, pos, z);
        }
    }

    private static void southAirGap(Map<BlockPos, BlockState> plan, BlockPos pos) {
        for (int z = 5; z > 1; z--) {
            zAirGap(plan, pos, z);
        }
    }

    private static void eastAirGap(Map<BlockPos, BlockState> plan, BlockPos pos) {
        for (int x = 5; x > 1; x--) {
            xAirGap(plan, pos, x);
        }
    }

    private static void westAirGap(Map<BlockPos, BlockState> plan, BlockPos pos) {
        for (int x = -5; x < -1; x++) {
            xAirGap(plan, pos, x);
        }
    }

    private static void generateStem(Map<BlockPos, BlockState> plan, BlockPos pos) {
        setBlock(plan, pos.offset(1, 1, 0), ModBlocks.GIANT_LILY_PAD.get().defaultBlockState());
        setBlock(plan, pos.offset(0, 1, 1), ModBlocks.GIANT_LILY_PAD.get().defaultBlockState());
        setBlock(plan, pos.offset(-1, 1, 0), ModBlocks.GIANT_LILY_PAD.get().defaultBlockState());
        setBlock(plan, pos.offset(0, 1, -1), ModBlocks.GIANT_LILY_PAD.get().defaultBlockState());
    }

    private static void generateFlower(Map<BlockPos, BlockState> plan, BlockPos pos) {
        setBlock(plan, pos.offset(1, 2, 0), ModBlocks.PETAL_WHITE.get().defaultBlockState());
        setBlock(plan, pos.offset(0, 2, 1), ModBlocks.PETAL_WHITE.get().defaultBlockState());
        setBlock(plan, pos.offset(-1, 2, 0), ModBlocks.PETAL_WHITE.get().defaultBlockState());
        setBlock(plan, pos.offset(0, 2, -1), ModBlocks.PETAL_WHITE.get().defaultBlockState());
        setBlock(plan, pos.offset(1, 2, 1), ModBlocks.PETAL_WHITE.get().defaultBlockState());
        setBlock(plan, pos.offset(1, 2, -1), ModBlocks.PETAL_WHITE.get().defaultBlockState());
        setBlock(plan, pos.offset(-1, 2, 1), ModBlocks.PETAL_WHITE.get().defaultBlockState());
        setBlock(plan, pos.offset(-1, 2, -1), ModBlocks.PETAL_WHITE.get().defaultBlockState());
        setBlock(plan, pos.offset(2, 2, 0), ModBlocks.PETAL_WHITE.get().defaultBlockState());
        setBlock(plan, pos.offset(0, 2, 2), ModBlocks.PETAL_WHITE.get().defaultBlockState());
        setBlock(plan, pos.offset(-2, 2, 0), ModBlocks.PETAL_WHITE.get().defaultBlockState());
        setBlock(plan, pos.offset(0, 2, -2), ModBlocks.PETAL_WHITE.get().defaultBlockState());
        setBlock(plan, pos.offset(2, 3, 0), ModBlocks.PETAL_WHITE.get().defaultBlockState());
        setBlock(plan, pos.offset(0, 3, 2), ModBlocks.PETAL_WHITE.get().defaultBlockState());
        setBlock(plan, pos.offset(-2, 3, 0), ModBlocks.PETAL_WHITE.get().defaultBlockState());
        setBlock(plan, pos.offset(0, 3, -2), ModBlocks.PETAL_WHITE.get().defaultBlockState());
    }

    private static void zAirGap(Map<BlockPos, BlockState> plan, BlockPos pos, int z) {
        setBlock(plan, pos.offset(0, 0, z), Blocks.AIR.defaultBlockState());
        setBlock(plan, pos.offset(0, 1, z), Blocks.AIR.defaultBlockState());
        setBlock(plan, pos.offset(-1, 1, z), ModBlocks.GIANT_LILY_PAD.get().defaultBlockState());
        setBlock(plan, pos.offset(1, 1, z), ModBlocks.GIANT_LILY_PAD.get().defaultBlockState());
    }

    private static void xAirGap(Map<BlockPos, BlockState> plan, BlockPos pos, int x) {
        setBlock(plan, pos.offset(x, 0, 0), Blocks.AIR.defaultBlockState());
        setBlock(plan, pos.offset(x, 1, 0), Blocks.AIR.defaultBlockState());
        setBlock(plan, pos.offset(x, 1, -1), ModBlocks.GIANT_LILY_PAD.get().defaultBlockState());
        setBlock(plan, pos.offset(x, 1, 1), ModBlocks.GIANT_LILY_PAD.get().defaultBlockState());
    }

    private static void setBlock(Map<BlockPos, BlockState> plan, BlockPos pos, BlockState state) {
        plan.put(pos.immutable(), state);
    }

    @Override
    public synchronized boolean isRejected() {
        return rejected;
    }

    @Override
    protected void addAdditionalSaveData(@NonNull StructurePieceSerializationContext context, @NonNull CompoundTag tag) {
        super.addAdditionalSaveData(context, tag);
        tag.putInt("Opening", opening.get2DDataValue());
        tag.putBoolean("Pool", true);
        tag.putBoolean("Validated", validated);
        tag.putBoolean("Rejected", rejected);
    }

    public BlockPos center() {
        return new BlockPos(boundingBox.minX() + BANK_RADIUS, boundingBox.minY() + 2, boundingBox.minZ() + BANK_RADIUS);
    }

    public Map<BlockPos, BlockState> layout() {
        var plan = new LinkedHashMap<BlockPos, BlockState>();
        var pos = center();
        generateMainLilyPad(plan, pos);
        switch (opening) {
            case NORTH -> northAirGap(plan, pos);
            case SOUTH -> southAirGap(plan, pos);
            case EAST -> eastAirGap(plan, pos);
            case WEST -> westAirGap(plan, pos);
            default -> throw new IllegalStateException("Non-horizontal dungeon opening");
        }
        generateStem(plan, pos);
        generateFlower(plan, pos);
        plan.put(pos.above(), Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, opening));
        plan.put(pos.relative(opening.getOpposite(), 2).above(2), ModBlocks.DRAGON_FLY_SPAWNER.get().defaultBlockState());
        plan.put(pos.above(3), ModBlocks.DRAGON_FLY_SPAWNER.get().defaultBlockState());
        return Collections.unmodifiableMap(plan);
    }

    @Override
    public synchronized void postProcess(@NotNull WorldGenLevel level, @NotNull StructureManager manager, @NotNull ChunkGenerator generator, @NotNull RandomSource random, @NotNull BoundingBox chunkBounds, @NotNull ChunkPos chunkPos, @NotNull BlockPos ignoredReference) {
        if (rejected) return;
        if (!validated) {
            if (!validSite(center(), level::getBlockState, p -> !level.isOutsideBuildHeight(p))) {
                rejected = true;
                return;
            }
            validated = true;
        }
        buildPool(level, chunkBounds);
        for (var entry : layout().entrySet()) {
            var pos = entry.getKey();
            if (!chunkBounds.isInside(pos)) continue;
            var existing = level.getBlockState(pos);
            if (!clearAboveWater(existing)) continue;
            if (entry.getValue().isAir() && existing.isAir()) continue;
            if (level.setBlock(pos, entry.getValue(), Block.UPDATE_CLIENTS) && entry.getValue().is(Blocks.CHEST)
                    && level.getBlockEntity(pos) instanceof ChestBlockEntity chest) {
                chest.setLootTable(ModLootTables.DRAGONFLY_DUNGEON);
            }
        }
    }

    private void buildPool(WorldGenLevel level, BoundingBox clip) {
        var center = center();
        var bank = Blocks.DIRT.defaultBlockState();
        var water = Blocks.WATER.defaultBlockState();
        for (int x = -BANK_RADIUS; x <= BANK_RADIUS; x++)
            for (int z = -BANK_RADIUS; z <= BANK_RADIUS; z++) {
                int distance = x * x + z * z;
                var surface = center.offset(x, -1, z);
                if (distance > BANK_RADIUS * BANK_RADIUS || !clip.isInside(surface)) continue;
                var floor = surface.below();
                if (!solidBank(level.getBlockState(floor), floor)) level.setBlock(floor, bank, Block.UPDATE_CLIENTS);
                if (distance <= POOL_RADIUS * POOL_RADIUS) {
                    level.setBlock(surface, water, Block.UPDATE_CLIENTS);
                    level.scheduleTick(surface, water.getFluidState().getType(), 0);
                    // Neighboring chunks can decorate before this structure piece runs.
                    for (int y = 1; y <= 4; y++) {
                        var pos = surface.above(y);
                        var existing = level.getBlockState(pos);
                        if (isSwampDecoration(existing) && clearAboveWater(existing)) {
                            level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
                        }
                    }
                } else {
                    var existing = level.getBlockState(surface);
                    // The later swamp decoration turns exposed grass into partial-height mud.
                    if (existing.is(Blocks.GRASS_BLOCK) || !solidBank(existing, surface))
                        level.setBlock(surface, bank, Block.UPDATE_CLIENTS);
                }
            }
    }
}
