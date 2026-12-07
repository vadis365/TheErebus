package erebus.entity;

import erebus.entity.ai.AboveWaterNavigation;
import erebus.registries.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.EnumSet;

public class PondSkater extends Monster {
    private static final VoxelShape WATER_SURFACE = Block.column(16.0, 0.0, 14.0);

    public PondSkater(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        setPathfindingMalus(PathType.WALKABLE, 8);
        setPathfindingMalus(PathType.WATER_BORDER, 8);
        setPathfindingMalus(PathType.LAVA, -8);
        setPathfindingMalus(PathType.WATER, 0);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 15)
                .add(Attributes.MOVEMENT_SPEED, 1.2)
                .add(Attributes.ATTACK_DAMAGE, 2)
                .add(Attributes.FOLLOW_RANGE, 16)
                .add(Attributes.STEP_HEIGHT, 0);
    }

    public static boolean checkSkaterSpawnRules(EntityType<PondSkater> type, ServerLevelAccessor level,
                                                EntitySpawnReason reason, BlockPos pos, RandomSource random) {
        return level.getDifficulty() != Difficulty.PEACEFUL && validHabitat(level, pos);
    }

    public static boolean validHabitat(LevelAccessor level, BlockPos pos) {
        return pos.getY() <= level.getMinY() + 24 && level.getFluidState(pos).is(FluidTags.WATER);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(1, new MeleeAttackGoal(this, 0.5, true) {
            @Override
            protected boolean canPerformAttack(@NonNull LivingEntity target) {
                return isTimeToAttack() && mob.distanceToSqr(target) <= 4 + target.getBbWidth()
                        && mob.getSensing().hasLineOfSight(target);
            }
        });
        goalSelector.addGoal(2, new ReturnToWaterGoal(this));
        goalSelector.addGoal(3, new RandomStrollGoal(this, 0.5, 10) {
            @Override
            protected @Nullable Vec3 getPosition() {
                return AboveWaterNavigation.isOverWater(level(), PondSkater.this) ? DefaultRandomPos.getPos(mob, 16, 1) : null;
            }
        });
        goalSelector.addGoal(4, new LookAtPlayerGoal(this, Player.class, 6));
        goalSelector.addGoal(5, new RandomLookAroundGoal(this));
        targetSelector.addGoal(0, new HurtByTargetGoal(this).setAlertOthers());
        targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, true, (target, level) -> target.isInWater()));
    }

    @Override
    protected @NonNull PathNavigation createNavigation(@NonNull Level level) {
        return new AboveWaterNavigation(this, level);
    }

    @Override
    public boolean canStandOnFluid(FluidState fluid) {
        return fluid.is(FluidTags.WATER);
    }

    @Override
    public @NonNull VoxelShape getLiquidCollisionShape() {
        return WATER_SURFACE;
    }

    @Override
    public void tick() {
        super.tick();
        if (isInWater()) {
            if (AboveWaterNavigation.isWaterSurface(level(), blockPosition())
                    && CollisionContext.of(this).isAbove(WATER_SURFACE, blockPosition(), true)) {
                setOnGround(true);
            } else {
                setDeltaMovement(getDeltaMovement().scale(0.5).add(0, 0.1, 0));
            }
            resetFallDistance();
        }
        if (!level().isClientSide() && getTarget() != null && !getTarget().isInWater()) setTarget(null);
    }

    @Override
    public boolean doHurtTarget(@NonNull ServerLevel level, Entity target) {
        if (!target.isInWater() || !hasLineOfSight(target) || !super.doHurtTarget(level, target)) return false;
        int duration = switch (level.getDifficulty()) {
            case NORMAL -> 140;
            case HARD -> 300;
            default -> 0;
        };
        if (duration > 0 && target instanceof LivingEntity living) {
            living.addEffect(new MobEffectInstance(MobEffects.POISON, duration, 0), this);
            living.addEffect(new MobEffectInstance(MobEffects.NAUSEA, duration, 0), this);
        }
        return true;
    }

    @Override
    public boolean checkSpawnRules(@NonNull LevelAccessor level, @NonNull EntitySpawnReason reason) {
        return validHabitat(level, blockPosition());
    }

    @Override
    public boolean checkSpawnObstruction(LevelReader level) {
        return level.isUnobstructed(this) && level.noCollision(this);
    }

    @Override
    public int getMaxSpawnClusterSize() {
        return 6;
    }

    @Override
    protected void playStepSound(@NonNull BlockPos pos, @NonNull BlockState state) {
        playSound(SoundEvents.GENERIC_SWIM, 0.125F, 0.125F);
    }

    @Override
    protected @NonNull SoundEvent getDeathSound() {
        return ModSounds.SQUISH.get();
    }

    private static class ReturnToWaterGoal extends Goal {
        private final PondSkater skater;
        private @Nullable Path path;
        private long nextSearchTick;

        private ReturnToWaterGoal(PondSkater skater) {
            this.skater = skater;
            setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            var level = skater.level();
            if (AboveWaterNavigation.isOverWater(level, skater) || !skater.onGround() || level.getGameTime() < nextSearchTick) return false;
            nextSearchTick = level.getGameTime() + 40;
            path = skater.getNavigation().createPath(BlockPos.withinManhattanStream(skater.blockPosition(), 8, 3, 8)
                    .filter(level::hasChunkAt)
                    .filter(skater::isWithinHome)
                    .filter(pos -> AboveWaterNavigation.isWaterSurface(level, pos))
                    .map(BlockPos::immutable), 0);
            return path != null && path.canReach();
        }

        @Override
        public void start() {
            skater.getNavigation().moveTo(path, 0.5);
        }

        @Override
        public boolean canContinueToUse() {
            return !AboveWaterNavigation.isOverWater(skater.level(), skater) && !skater.getNavigation().isDone();
        }

        @Override
        public void stop() {
            skater.getNavigation().stop();
            path = null;
        }
    }
}
