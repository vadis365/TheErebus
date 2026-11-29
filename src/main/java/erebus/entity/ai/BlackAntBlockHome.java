package erebus.entity.ai;

import erebus.entity.BlackAnt;
import erebus.utils.Spiral;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.event.EventHooks;

import java.awt.*;
import java.util.EnumSet;
import java.util.List;

public abstract class BlackAntBlockHome extends Goal {

    /**
     * The bigger you make this value the faster the AI will be. But performance will also decrease so be sensible
     */
    private static final int CHECKS_PER_TICK = 3;
    private static final List<Point> SPIRAL = new Spiral(8, 8).spiral();
    protected final BlackAnt entity;
    private final int eatSpeed;
    private final BlockState blockState;
    public boolean hasTarget;
    public int targetX;
    public int targetY;
    public int targetZ;
    public int eatTicks;
    public boolean dropItem;
    private int spiralIndex;
    private int approachTicks;
    private BlockPos lastUnreachable;
    private long retryAt;

    public BlackAntBlockHome(BlackAnt entity, BlockState state, double moveSpeed, int eatSpeed, boolean shouldDropItem) {
        this.entity = entity;
        this.blockState = state;
        this.eatSpeed = eatSpeed * 20;
        this.dropItem = shouldDropItem;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        hasTarget = false;
        spiralIndex = 0;
    }

    @Override
    public boolean canUse() {
        var silo = entity.getDropPoint().orElse(null);
        if (silo == null || !entity.level().hasChunkAt(silo) || !isEntityReady()
                || !EventHooks.canEntityGrief(getServerLevel(entity.level()), entity) || eatTicks != 0) return false;
        return findTarget(silo.below());
    }

    @Override
    public boolean canContinueToUse() {
        var silo = entity.getDropPoint().orElse(null);
        return hasTarget && silo != null && entity.level().hasChunkAt(silo) && isEntityReady()
                && hasAvailableTarget() && EventHooks.canEntityGrief(getServerLevel(entity.level()), entity);
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void stop() {
        if (hasTarget && dropItem && entity.level().hasChunkAt(targetPos()))
            entity.level().destroyBlockProgress(entity.getId(), targetPos(), -1);
        entity.getNavigation().stop();
        eatingInterupted();
        hasTarget = false;
        eatTicks = 0;
        approachTicks = 0;
    }

    @Override
    public void tick() {
        if (!canContinueToUse()) {
            stop();
            return;
        }
        var bounds = getBlockAABB(targetX, targetY, targetZ).inflate(0.0625D);
        var position = entity.getBoundingBox();
        boolean reached = position.maxY >= bounds.minY && position.minY <= bounds.maxY
                && position.maxX >= bounds.minX && position.minX <= bounds.maxX
                && position.maxZ >= bounds.minZ && position.minZ <= bounds.maxZ;
        entity.getLookControl().setLookAt(targetX + 0.5D, targetY + 0.5D, targetZ + 0.5D, 30.0F, 8.0F);
        if (!reached) {
            if (++approachTicks >= 100) {
                lastUnreachable = targetPos();
                retryAt = entity.level().getGameTime() + 200;
                stop();
            } else if (eatTicks > 0) {
                stop();
            } else if (approachTicks == 1 || approachTicks % 10 == 0) {
                moveToLocation();
            }
            return;
        }

        approachTicks = 0;
        entity.getNavigation().stop();
        // Preserve the work rate from the old three-iteration farming loop.
        for (int i = 0; i < CHECKS_PER_TICK && hasTarget; i++) {
            prepareToEat();
            eatTicks++;
            if (dropItem) entity.level().destroyBlockProgress(entity.getId(), targetPos(), getScaledEatTicks());
            if (eatSpeed <= eatTicks) {
                if (dropItem) dropItem();
                afterEaten();
                stop();
            }
        }
    }

    private boolean findTarget(BlockPos center) {
        var level = entity.level();
        for (int i = 0; i < CHECKS_PER_TICK; i++) {
            increment();
            Point point = getNextPoint();
            for (int y = -1; y < 1; y++) {
                var candidate = center.offset(point.x, y, point.y);
                if (!level.hasChunkAt(candidate)
                        || candidate.equals(lastUnreachable) && level.getGameTime() < retryAt
                        || !canEatBlock(candidate, level.getBlockState(candidate))) continue;
                targetX = candidate.getX();
                targetY = candidate.getY();
                targetZ = candidate.getZ();
                hasTarget = true;
                return true;
            }
        }
        return false;
    }

    private BlockPos targetPos() {
        return new BlockPos(targetX, targetY, targetZ);
    }

    private boolean hasAvailableTarget() {
        var target = targetPos();
        return entity.level().hasChunkAt(target) && canEatBlock(target, entity.level().getBlockState(target));
    }

    protected int getScaledEatTicks() {
        return Math.min(9, (int) ((float) eatTicks / (float) eatSpeed * 10.0F));
    }

    private void increment() {
        spiralIndex++;
        if (spiralIndex >= SPIRAL.size())
            spiralIndex = 0;
    }

    private Point getNextPoint() {
        return SPIRAL.get(spiralIndex);
    }

    public BlockState getTargetBlock() {
        var target = targetPos();
        return entity.level().hasChunkAt(target) ? entity.level().getBlockState(target) : Blocks.AIR.defaultBlockState();
    }

    /**
     * Override this if you wish to do a more advanced checking on which blocks should be eaten
     *
     * @param state
     * @return true is should eat block, false is it shouldn't
     */
    protected boolean canEatBlock(BlockPos pos, BlockState state) {
        return state == blockState && state.getBlock() != Blocks.AIR;
    }

    /**
     * Test if entity is ready to eat block
     *
     * @return true to allow block to be eaten. false to deny it.
     */
    protected abstract boolean isEntityReady();

    /**
     * Allows you to set mob specific move tasks.
     */
    protected abstract void moveToLocation();

    /**
     * Allows any other tasks to be cancelled just before block has been eaten.
     */
    protected abstract void prepareToEat();

    /**
     * Allows any other tasks to be cancelled if the block cannot be eaten.
     */
    protected abstract void eatingInterupted();

    /**
     * Gets called just after block has been eaten, if dropItem is true.
     */
    protected abstract void dropItem();

    /**
     * Gets called just after block has been eaten.
     */
    protected abstract void afterEaten();

    protected AABB getBlockAABB(int x, int y, int z) {
        return new AABB(targetX, targetY, targetZ, targetX + 1D, targetY + 1D, targetZ + 1D);
    }
}
