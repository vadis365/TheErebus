package erebus.block.portal;

import erebus.registries.blocks.ModBlocks;
import erebus.registries.world.ModPOIs;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiRecord;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import java.util.Comparator;
import java.util.Optional;
import java.util.stream.Stream;

public class ErebusPortalForcer {

    private static final byte F = 1, L = 2, END = -1;
    private static final byte[] portalFrame = new byte[]{
            0, F, F, F, 0, END,
            F, L, L, L, F, END,
            F, L, L, L, F, END,
            F, L, L, L, F, END,
            0, F, F, F, 0, END,
    };
    protected final ServerLevel level;

    public ErebusPortalForcer(ServerLevel level) {
        this.level = level;
    }

    private static Stream<BlockPos> findKeystones(ServerLevel level, BlockPos exitPos, WorldBorder border) {
        PoiManager poiManager = level.getPoiManager();
        int scale = 128;
        return poiManager.getInSquare(type -> type.is(ModPOIs.GAEAN_KEYSTONE), exitPos, scale, PoiManager.Occupancy.ANY)
                .map(PoiRecord::getPos)
                .filter(border::isWithinBounds)
                .filter(pos -> pos.distSqr(exitPos) < 128 * 128)
                .sorted(Comparator.<BlockPos>comparingDouble(pos -> pos.distSqr(exitPos)).thenComparingInt(Vec3i::getY));
    }

    public static @Nullable TeleportTransition getDestination(ServerLevel level, Entity entity, BlockPos exitPos) {
        var anchors = findKeystones(level, exitPos, level.getWorldBorder()).iterator();
        while (anchors.hasNext()) {
            var anchor = anchors.next();
            if (!level.getBlockState(anchor).is(ModBlocks.GAEAN_KEYSTONE)) continue;
            var destination = findArrival(level, entity, anchor);
            if (destination != null) return destination;
        }
        var created = createPortal(level, exitPos, Axis.X);
        return created.isEmpty() ? null : findArrival(level, entity, created.get());
    }

    private static @Nullable TeleportTransition findArrival(ServerLevel level, Entity entity, BlockPos anchor) {
        Vec3 arrival = anchor.above().getBottomCenter();
        var dimensions = entity.getDimensions(entity.getPose());

        while (arrival.y + dimensions.height() <= level.getMaxY() + 1) {
            var bounds = dimensions.makeBoundingBox(arrival);
            if (level.getWorldBorder().isWithinBounds(bounds) && level.noCollision(entity, bounds)
                    && isSafeLanding(level, bounds)) {
                return new TeleportTransition(level, arrival, Vec3.ZERO, entity.getYRot(), entity.getXRot(),
                        TeleportTransition.PLAY_PORTAL_SOUND.then(TeleportTransition.PLACE_PORTAL_TICKET));
            }
            arrival = arrival.add(0, 1, 0);
        }
        return null;
    }

    private static boolean isSafeLanding(ServerLevel level, AABB bounds) {
        if (level.containsAnyLiquid(bounds)) return false;
        BlockPos min = BlockPos.containing(bounds.minX, bounds.minY - 1, bounds.minZ);
        BlockPos max = BlockPos.containing(bounds.maxX - 1.0E-7, bounds.maxY - 1.0E-7, bounds.maxZ - 1.0E-7);
        boolean supported = false;
        for (var part : BlockPos.betweenClosed(min, max)) {
            var state = level.getBlockState(part);
            var path = level.getPathTypeCache().getOrCompute(level, part);
            if ((path != PathType.OPEN && path != PathType.WALKABLE && path != PathType.BLOCKED)
                    || !state.getFluidState().isEmpty()) return false;
            if (part.getY() == min.getY() && state.isFaceSturdy(level, part, Direction.UP)) supported = true;
        }
        return supported;
    }

    public static Optional<BlockPos> createPortal(ServerLevel level, BlockPos pos, Axis axis) {
        if (axis == Axis.Y) return Optional.empty();
        WorldBorder border = level.getWorldBorder();
        int top = Math.min(level.getMaxY(), level.getMinY() + level.getLogicalHeight() - 1);
        BlockPos base = null;
        double closest = Double.POSITIVE_INFINITY;
        MutableBlockPos cursor = new MutableBlockPos();

        for (MutableBlockPos column : BlockPos.spiralAround(pos, 16, Direction.EAST, Direction.SOUTH)) {
            int startY = Math.min(top - 4, level.getHeight(Heightmap.Types.MOTION_BLOCKING, column.getX(), column.getZ()));
            for (int y = startY; y > level.getMinY(); y--) {
                cursor.set(column.getX(), y, column.getZ());
                if (!canPortalReplaceBlock(level, cursor)) continue;
                while (y > level.getMinY() && canPortalReplaceBlock(level, cursor.below())) {
                    cursor.setY(--y);
                }
                if (!fitsWorld(level, border, cursor, top) || !canHostFrame(level, cursor)) continue;
                double distance = pos.distSqr(cursor);
                if (distance < closest) {
                    closest = distance;
                    base = cursor.immutable();
                }
            }
        }

        if (base == null) {
            int minBuild = level.getMinY() + 1;
            if (minBuild > top - 4) return Optional.empty();
            int bottom = Math.clamp(32, minBuild, top - 4);
            int minX = Mth.ceil(border.getMinX());
            int minZ = Mth.ceil(border.getMinZ());
            int maxX = Mth.floor(border.getMaxX()) - 5;
            int maxZ = Mth.floor(border.getMaxZ()) - 5;
            if (maxX < minX || maxZ < minZ) return Optional.empty();
            base = new BlockPos(Mth.clamp(pos.getX(), minX, maxX),
                    Mth.clamp(pos.getY(), bottom, Math.clamp(70, bottom, top - 4)), Mth.clamp(pos.getZ(), minZ, maxZ));
            if (!fitsWorld(level, border, base, top)) return Optional.empty();

            for (BlockPos check : BlockPos.betweenClosed(base.below(), base.offset(4, 4, 4))) {
                BlockState state = level.getBlockState(check);
                if (state.hasBlockEntity() || state.getDestroySpeed(level, check) < 0) return Optional.empty();
            }
            for (BlockPos check : BlockPos.betweenClosed(base, base.offset(4, 4, 4))) {
                level.setBlockAndUpdate(check, Blocks.AIR.defaultBlockState());
            }
            for (int x = 0; x < 5; x++)
                for (int z = 0; z < 5; z++) {
                    level.setBlockAndUpdate(base.offset(x, -1, z), ModBlocks.UMBERSTONE.get().defaultBlockState());
                }
        }

        int width = 0, height = 0;
        for (byte part : portalFrame) {
            if (part == END) {
                height++;
                width = 0;
                continue;
            }
            if (part == F || part == L) {
                BlockState state = part == F
                        ? (level.getRandom().nextBoolean() ? ModBlocks.UMBERTILE_SMOOTH : ModBlocks.UMBERTILE_SMOOTH_SMALL).get().defaultBlockState()
                        : level.getDifficulty() == Difficulty.HARD ? Blocks.AIR.defaultBlockState()
                        : Blocks.OAK_LEAVES.defaultBlockState().setValue(BlockStateProperties.PERSISTENT, true);
                level.setBlockAndUpdate(offset(base, axis, width, height, 0), state);
            }
            width++;
        }
        BlockPos anchor = offset(base, axis, 2, 0, 3);
        level.setBlockAndUpdate(anchor, ModBlocks.GAEAN_KEYSTONE.get().defaultBlockState());
        return Optional.of(anchor);
    }

    private static BlockPos offset(BlockPos base, Axis axis, int width, int height, int depth) {
        return axis == Axis.X ? base.offset(width, height, depth) : base.offset(depth, height, width);
    }

    private static boolean fitsWorld(ServerLevel level, WorldBorder border, BlockPos base, int top) {
        return base.getY() > level.getMinY() && base.getY() + 4 <= top
                && border.isWithinBounds(base) && border.isWithinBounds(base.offset(4, 0, 4));
    }

    private static boolean canPortalReplaceBlock(ServerLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return state.canBeReplaced() && state.getFluidState().isEmpty() && !state.hasBlockEntity();
    }

    private static boolean canHostFrame(ServerLevel level, BlockPos base) {
        for (int x = 0; x < 5; x++)
            for (int z = 0; z < 5; z++) {
                BlockPos floor = base.offset(x, -1, z);
                if (!level.getBlockState(floor).isCollisionShapeFullBlock(level, floor)) return false;
                for (int y = 0; y < 5; y++) {
                    if (!canPortalReplaceBlock(level, base.offset(x, y, z))) return false;
                }
            }
        return true;
    }
}
