package erebus.entity.ai;

import erebus.Config;
import erebus.entity.BeetleLarva;
import erebus.registries.ModSounds;
import erebus.registries.blocks.ModBlocks;
import erebus.registries.data.tags.ModBlockTags;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.state.BlockState;

public class LarvaEatWoodenBlocksGoal extends EatBlockGoal {
    private final BeetleLarva beetleLarva;
    private final double moveSpeed;

    public LarvaEatWoodenBlocksGoal(BeetleLarva beetleLarva, double moveSpeed, int eatSpeed) {
        super(beetleLarva, null, moveSpeed, eatSpeed, false);
        this.beetleLarva = beetleLarva;
        this.moveSpeed = moveSpeed;
    }

    @Override
    protected boolean canEatBlock(BlockState state) {
        if (state.isAir() || state.getBlock().defaultDestroyTime() < 0
                || state.is(ModBlocks.LOG_SCORCHED) || state.is(ModBlocks.LOG_ROTTEN) || state.is(ModBlocks.PLANKS_ROTTEN)
                || state.is(ModBlocks.SLAB_PLANKS_BAMBOO) || state.is(ModBlocks.STAIRS_BAMBOO) || state.is(ModBlocks.PLANKS_BAMBOO)) {
            return false;
        }

        int mode = Config.beetleLarvaEating;
        return mode == 2 || (state.is(ModBlockTags.BEETLE_LARVA_FOOD) && !state.is(BlockTags.LOGS)
                && (mode == 1 || !state.hasBlockEntity()));
    }

    @Override
    protected boolean isEntityReady() {
        return hasTarget;
    }

    @Override
    public boolean canUse() {
        return !beetleLarva.getMoveControl().hasWanted() && !beetleLarva.isEating && super.canUse();
    }

    @Override
    protected void moveToLocation() {
        beetleLarva.getMoveControl().setWantedPosition(targetX + 0.5D, targetY + 0.5D, targetZ + 0.5D, moveSpeed);
    }

    @Override
    public void prepareToEat() {
        if (eatTicks % 100 < EATING_PROGRESS_PER_TICK)
            beetleLarva.level().playSound(null, beetleLarva.blockPosition(), ModSounds.BEETLE_LARVA_MUNCH.get(), SoundSource.NEUTRAL, 0.5F, 1F);
        beetleLarva.setIsEating(true);
    }

    @Override
    protected void eatingInterupted() {
        beetleLarva.setIsEating(false);
    }

    @Override
    protected void afterEaten() {
        beetleLarva.setIsEating(false);
        if (beetleLarva.level().destroyBlock(new BlockPos(targetX, targetY, targetZ), dropItem, beetleLarva))
            beetleLarva.setLarvaSize(beetleLarva.getLarvaSize() + 0.1F);
    }

    @Override
    protected void dropItem() {
    }

}
