package erebus.entity.ai;

import erebus.utils.Spiral;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import java.awt.*;
import java.util.EnumSet;
import java.util.List;


public abstract class FindFlowerGoal extends Goal {

    /**
     * The bigger you make this value the faster the AI will be. But performance will also decrease so be sensible
     */
    private static final int CHECKS_PER_TICK = 6;
    private static final int POLLINATION_PROGRESS_PER_TICK = 6;
    private static final int APPROACH_TIMEOUT = 100;
    private static final List<Point> SPIRAL = new Spiral(32, 32).spiral();
    protected final Mob entity;
    private final int collectSpeed;
    private final BlockState blockState;
    public int flowerX;
    public int flowerY;
    public int flowerZ;
    protected boolean hasTarget;
    private int spiralIndex;
    private int collectTicks;
    private int approachTicks;

    public FindFlowerGoal(Mob entity, BlockState state, int pollinateSpeed) {
        this.entity = entity;
        blockState = state;
        hasTarget = false;
        spiralIndex = 0;
        collectSpeed = pollinateSpeed * 20;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (!isEntityReady()) return false;
        var level = entity.level();
        var origin = entity.blockPosition();
        for (int i = 0; i < CHECKS_PER_TICK; i++) {
            Point offset = SPIRAL.get(spiralIndex);
            spiralIndex = (spiralIndex + 1) % SPIRAL.size();
            var column = origin.offset(offset.x, 0, offset.y);
            if (!level.hasChunkAt(column)) continue;
            for (int y = 15; y >= -16; y--) {
                var pos = column.above(y);
                if (!canPolinate(level.getBlockState(pos))) continue;
                flowerX = pos.getX();
                flowerY = pos.getY();
                flowerZ = pos.getZ();
                hasTarget = true;
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean canContinueToUse() {
        return hasTarget && isEntityReady() && canPolinate(getTargetBlock());
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void stop() {
        hasTarget = false;
        collectTicks = 0;
        approachTicks = 0;
        entity.getNavigation().stop();
        pollinationInterupted();
    }

    public void tick() {
        if (!canContinueToUse()) {
            stop();
            return;
        }
        entity.getLookControl().setLookAt(flowerX + 0.5D, flowerY + 0.5D, flowerZ + 0.5D, 30.0F, 8.0F);
        var flowerBounds = new AABB(flowerX, flowerY, flowerZ, flowerX + 1, flowerY + 1.25, flowerZ + 1);
        if (!entity.getBoundingBox().intersects(flowerBounds)) {
            boolean needsPath = approachTicks == 0 || entity.getNavigation().isDone();
            if (collectTicks > 0 || approachTicks++ >= APPROACH_TIMEOUT || needsPath && !moveToLocation()) stop();
            return;
        }
        entity.getNavigation().stop();
        prepareToPollinate();
        collectTicks += POLLINATION_PROGRESS_PER_TICK;
        if (collectTicks >= collectSpeed) {
            hasTarget = false;
            collectTicks = 0;
            approachTicks = 0;
            afterPollination();
        }
    }

    public BlockState getTargetBlock() {
        var pos = new BlockPos(flowerX, flowerY, flowerZ);
        return entity.level().hasChunkAt(pos) ? entity.level().getBlockState(pos) : Blocks.AIR.defaultBlockState();
    }

    protected boolean canPolinate(BlockState state) {
        return state == blockState;
    }

    protected abstract boolean isEntityReady();

    protected abstract boolean moveToLocation();

    protected abstract void prepareToPollinate();

    protected abstract void pollinationInterupted();

    protected abstract void afterPollination();

}
