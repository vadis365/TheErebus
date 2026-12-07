package erebus.entity.ai;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.PathNavigationRegion;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.level.pathfinder.PathFinder;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.pathfinder.PathfindingContext;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

public class AboveWaterNavigation extends GroundPathNavigation {
    public AboveWaterNavigation(Mob mob, Level level) {
        super(mob, level);
        setCanFloat(true);
    }

    public static boolean isWaterSurface(BlockGetter level, BlockPos pos) {
        var fluid = level.getFluidState(pos);
        var above = pos.above();
        return fluid.is(FluidTags.WATER) && fluid.isSource()
                && level.getFluidState(above).isEmpty()
                && level.getBlockState(above).isPathfindable(PathComputationType.LAND);
    }

    public static boolean isOverWater(BlockGetter level, Mob mob) {
        var pos = mob.blockPosition();
        return mob.isInWater() || isWaterSurface(level, pos) || isWaterSurface(level, pos.below());
    }

    @Override
    protected @NonNull PathFinder createPathFinder(int maxVisitedNodes) {
        nodeEvaluator = new SurfaceNodes();
        return new PathFinder(nodeEvaluator, maxVisitedNodes);
    }

    @Override
    public boolean isStableDestination(@NonNull BlockPos pos) {
        return isWaterSurface(level, pos);
    }

    @Override
    public @Nullable Path createPath(Entity target, int reachRange) {
        var pos = target.blockPosition().mutable();
        while (level.getFluidState(pos).is(FluidTags.WATER) && level.getFluidState(pos.above()).is(FluidTags.WATER)) {
            pos.move(Direction.UP);
        }
        return createPath(pos, reachRange);
    }

    @Override
    protected boolean hasValidPathType(@NonNull PathType type) {
        return type == PathType.WATER || super.hasValidPathType(type);
    }

    @Override
    public boolean canCutCorner(@NonNull PathType type) {
        return type != PathType.WATER && super.canCutCorner(type);
    }

    @Override
    protected double getGroundY(@NonNull Vec3 target) {
        var pos = BlockPos.containing(target);
        return isWaterSurface(level, pos) ? waterSurfaceY(mob, pos) : super.getGroundY(target);
    }

    private static double waterSurfaceY(Mob mob, BlockPos pos) {
        return pos.getY() + mob.getLiquidCollisionShape().bounds().maxY;
    }

    private static class SurfaceNodes extends WalkNodeEvaluator {
        private boolean stayOnWater;

        @Override
        public void prepare(@NonNull PathNavigationRegion level, @NonNull Mob mob) {
            super.prepare(level, mob);
            stayOnWater = isOverWater(level, mob);
        }

        @Override
        public @NonNull PathType getPathTypeOfMob(@NonNull PathfindingContext context, int x, int y, int z, @NonNull Mob mob) {
            var type = super.getPathTypeOfMob(context, x, y, z, mob);
            // Land is available for the return trip when the skater starts ashore.
            return stayOnWater && type != PathType.WATER && type != PathType.OPEN ? PathType.BLOCKED : type;
        }

        @Override
        public @NonNull PathType getPathType(PathfindingContext context, int x, int y, int z) {
            var pos = new BlockPos(x, y, z);
            if (context.level().getFluidState(pos).is(FluidTags.WATER)) {
                return isWaterSurface(context.level(), pos) ? PathType.WATER : PathType.BLOCKED;
            }
            return super.getPathType(context, x, y, z);
        }

        @Override
        protected double getFloorLevel(@NonNull BlockPos pos) {
            return isWaterSurface(currentContext.level(), pos) ? waterSurfaceY(mob, pos) : super.getFloorLevel(pos);
        }
    }
}
