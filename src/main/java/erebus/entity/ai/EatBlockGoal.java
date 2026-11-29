package erebus.entity.ai;

import erebus.utils.Spiral;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.event.EventHooks;

import java.awt.*;
import java.util.EnumSet;
import java.util.List;

public abstract class EatBlockGoal extends Goal {

    /**
     * The bigger you make this value the faster the AI will be. But performance will also decrease so be sensible
     */
    private static final int CHECKS_PER_TICK = 3;
    protected static final int EATING_PROGRESS_PER_TICK = 3;
    private static final int APPROACH_TIMEOUT = 100;
    private static final List<Point> SPIRAL = new Spiral(16, 16).spiral();
    protected final Mob entity;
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

    public EatBlockGoal(Mob entity, BlockState state, double moveSpeed, int eatSpeed, boolean shouldDropItem) {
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
        var level = entity.level();
        if (!EventHooks.canEntityGrief(getServerLevel(level), entity)) return false;
        var origin = entity.blockPosition();
        for (int i = 0; i < CHECKS_PER_TICK; i++) {
            Point offset = SPIRAL.get(spiralIndex);
            spiralIndex = (spiralIndex + 1) % SPIRAL.size();
            var column = origin.offset(offset.x, 0, offset.y);
            if (!level.hasChunkAt(column)) continue;
            for (int y = 3; y >= -4; y--) {
                var pos = column.above(y);
                if (!canEatBlock(level.getBlockState(pos))) continue;
                targetX = pos.getX();
                targetY = pos.getY();
                targetZ = pos.getZ();
                hasTarget = true;
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean canContinueToUse() {
        return hasTarget && isEntityReady() && canEatBlock(getTargetBlock())
                && EventHooks.canEntityGrief(getServerLevel(entity.level()), entity);
    }

    @Override
    public void stop() {
        if (hasTarget) entity.level().destroyBlockProgress(entity.getId(), new BlockPos(targetX, targetY, targetZ), -1);
        entity.getNavigation().stop();
        eatingInterupted();
        hasTarget = false;
        eatTicks = 0;
        approachTicks = 0;
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    public void tick() {
        if (!canContinueToUse()) {
            stop();
            return;
        }
        entity.getLookControl().setLookAt(targetX + 0.5D, targetY + 0.5D, targetZ + 0.5D, 30.0F, 8.0F);
        var pos = new BlockPos(targetX, targetY, targetZ);
        if (!entity.getBoundingBox().intersects(new AABB(pos).inflate(0.3625D))) {
            if (eatTicks > 0 || approachTicks++ >= APPROACH_TIMEOUT) stop();
            else moveToLocation();
            return;
        }
        entity.getNavigation().stop();
        prepareToEat();
        eatTicks += EATING_PROGRESS_PER_TICK;
        entity.level().destroyBlockProgress(entity.getId(), pos, getScaledEatTicks());
        if (eatTicks >= eatSpeed) {
            if (dropItem) dropItem();
            afterEaten();
            stop();
        }
    }

    protected int getScaledEatTicks() {
        return Math.min(9, (int) ((float) eatTicks / (float) eatSpeed * 10.0F));
    }

    public BlockState getTargetBlock() {
        var pos = new BlockPos(targetX, targetY, targetZ);
        return entity.level().hasChunkAt(pos) ? entity.level().getBlockState(pos) : Blocks.AIR.defaultBlockState();
    }

    /**
     * Override this if you wish to do a more advanced checking on which blocks should be eaten
     *
     * @param state
     * @return true is should eat block, false is it shouldn't
     */
    protected boolean canEatBlock(BlockState state) {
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

}
