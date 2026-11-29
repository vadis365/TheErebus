package erebus.entity;

import erebus.block.entity.HoneyCombBlockEntity;
import erebus.entity.ai.BeePollinateGoal;
import erebus.entity.ai.FlyingWanderGoal;
import erebus.registries.ModSounds;
import erebus.registries.data.ModDataComponents;
import erebus.registries.item.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import org.jspecify.annotations.NonNull;

public class WorkerBee extends Animal {
    private static final EntityDataAccessor<Integer> NECTAR_POINTS = SynchedEntityData.defineId(WorkerBee.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> TAME_STATE = SynchedEntityData.defineId(WorkerBee.class, EntityDataSerializers.BOOLEAN);
    public boolean beeFlying;
    public boolean beePollinating = false;
    public boolean beeCollecting = false;
    private FlyingWanderGoal aiFlyingWander;
    private static final int DELIVERY_TIMEOUT = 200;
    private static final int DELIVERY_RETRY_DELAY = 100;
    private GlobalPos dropPoint;
    private int deliveryTicks;
    private int deliveryCooldown;

    public WorkerBee(EntityType<? extends WorkerBee> type, Level level) {
        super(type, level);
        this.moveControl = new FlyingMoveControl(this, 10, false);
        setPathfindingMalus(PathType.WATER, -8F);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 30D)
                .add(Attributes.FOLLOW_RANGE, 64D)
                .add(Attributes.MOVEMENT_SPEED, 0.25D)
                .add(Attributes.FLYING_SPEED, 1D)
                .add(Attributes.ATTACK_DAMAGE, 4D);
    }

    public static boolean canSpawnHere(EntityType<WorkerBee> entity, LevelAccessor level, EntitySpawnReason spawn, BlockPos pos, RandomSource random) {
        float light = level.getLightLevelDependentMagicValue(pos);
        return light >= 0F;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.@NonNull Builder builder) {
        super.defineSynchedData(builder);
        builder.define(NECTAR_POINTS, 0);
        builder.define(TAME_STATE, false);
    }

    @Override
    protected void registerGoals() {
        aiFlyingWander = new FlyingWanderGoal(this, 0.5D, 0.02F);
        goalSelector.addGoal(0, new BeePollinateGoal(this, 10));
        goalSelector.addGoal(1, new FloatGoal(this));
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 0.3D, true));
        //tasks.addTask(3, new EntityAITempt(this, 0.5D, Items.SUGAR, false));
        goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 6.0F));
        goalSelector.addGoal(6, new RandomLookAroundGoal(this));
        targetSelector.addGoal(0, new HurtByTargetGoal(this).setAlertOthers(WorkerBee.class));
        targetSelector.addGoal(1, new NearestAttackableTargetGoal<Wasp>(this, Wasp.class, true, false));
    }

    @Override
    public boolean checkSpawnObstruction(LevelReader world) {
        return !world.containsAnyLiquid(getBoundingBox()) && world.noCollision(this);
    }

    @Override
    public int getMaxSpawnClusterSize() {
        return 3;
    }

    @Override
    public boolean isPersistenceRequired() {
        return isTamedBee() || super.isPersistenceRequired();
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return !isTamedBee();
    }

    public boolean isFlying() {
        return !onGround();
    }

    @Override
    public void tick() {
        super.tick();

        Vec3 vec3 = this.getDeltaMovement();
        if (!this.onGround() && vec3.y < 0.0D)
            this.setDeltaMovement(vec3.multiply(1.0D, 0.7D, 1.0D));

        if (!level().isClientSide()) {
            if (tickCount == 1)
                if (!isTamedBee())
                    goalSelector.addGoal(3, aiFlyingWander);

            if (deliveryCooldown > 0) deliveryCooldown--;
            if (!beePollinating && getTarget() == null) {
                if (!beeCollecting && deliveryCooldown == 0 && !getMoveControl().hasWanted() && getNectarPoints() > 0)
                    setBeeCollecting(true);
                if (beeCollecting) deliverNectar();
            }

            if (isInWater())
                getNavigation().moveTo(getX(), getY() + 1D, getZ(), 0.5D);
        }
    }

    private void deliverNectar() {
        if (dropPoint == null || !dropPoint.dimension().equals(level().dimension())) {
            setBeeCollecting(false);
            getNavigation().stop();
            return;
        }
        BlockPos home = dropPoint.pos();
        if (!level().hasChunkAt(home)) {
            deferDelivery();
            return;
        }
        if (!(level().getBlockEntity(home) instanceof HoneyCombBlockEntity)) {
            dropPoint = null;
            setBeeCollecting(false);
            getNavigation().stop();
            return;
        }
        if (distanceToSqr(home.getCenter()) <= 1D) {
            if (getNectarPoints() > 0) addHoneyToInventory(home);
            if (getNectarPoints() > 0) deferDelivery();
            else {
                setBeeCollecting(false);
                getNavigation().stop();
            }
            return;
        }
        if (++deliveryTicks > DELIVERY_TIMEOUT || deliveryTicks > 1 && getNavigation().isDone()) {
            deferDelivery();
        } else if (deliveryTicks == 1) {
            var path = getNavigation().createPath(home.above(), 0);
            if (path == null || !path.canReach() || !getNavigation().moveTo(path, 1D)) deferDelivery();
        }
    }

    private void deferDelivery() {
        deliveryCooldown = DELIVERY_RETRY_DELAY;
        setBeeCollecting(false);
        getNavigation().stop();
    }

    private void addHoneyToInventory(BlockPos pos) {
        var target = level().getCapability(Capabilities.Item.BLOCK, pos, Direction.UP);
        if (target == null) return;
        int inserted;
        try (var transaction = Transaction.openRoot()) {
            inserted = target.insert(ItemResource.of(ModItems.NECTAR.get()), getNectarPoints(), transaction);
            transaction.commit();
        }
        setNectarPoints(getNectarPoints() - inserted);
    }

    public void setBeeFlying(boolean state) {
        beeFlying = state;
    }

    public void setBeePollinating(boolean state) {
        beePollinating = state;
    }

    public void setBeeCollecting(boolean state) {
        beeCollecting = state && deliveryCooldown == 0 && isTamedBee()
                && dropPoint != null && dropPoint.dimension().equals(level().dimension());
        if (!beeCollecting) deliveryTicks = 0;
    }

    @Override
    protected @NonNull PathNavigation createNavigation(@NonNull Level level) {
        return new FlyingPathNavigation(this, level);
    }

    @Override
    public boolean causeFallDamage(double fallDistance, float damageModifier, @NonNull DamageSource damageSource) {
        return false;
    }

    @Override
    public boolean isIgnoringBlockTriggers() {
        return true;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.WASP_SOUND.get();
    }

    @Override
    protected SoundEvent getHurtSound(@NonNull DamageSource source) {
        return ModSounds.WASP_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.SQUISH.get();
    }

    @Override
    protected void playStepSound(@NonNull BlockPos pos, @NonNull BlockState blockIn) {
        this.playSound(SoundEvents.SPIDER_STEP, 0.15F, 1.0F);
    }

    @Override
    public @NonNull InteractionResult mobInteract(Player player, @NonNull InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (stack.is(ModItems.NECTAR_COLLECTOR) && getNectarPoints() > 0) {
            if (!level().isClientSide()) {
                int amount = Math.min(2, getNectarPoints());
                spawnAtLocation((ServerLevel) level(), new ItemStack(ModItems.NECTAR.get(), amount), 0.0F);
                stack.hurtAndBreak(1, player, hand.asEquipmentSlot());
                setNectarPoints(getNectarPoints() - amount);
            }
            return InteractionResult.SUCCESS;
        }

        if (stack.is(ModItems.BEE_TAMING_AMULET)) {
            GlobalPos target = stack.get(ModDataComponents.BEE_TAMING_AMULET);
            if (target == null || !target.dimension().equals(level().dimension())) return InteractionResult.FAIL;
            if (!level().isClientSide()) {
                if (!level().hasChunkAt(target.pos()) || !(level().getBlockEntity(target.pos()) instanceof HoneyCombBlockEntity)) return InteractionResult.FAIL;
                dropPoint = target;
                deliveryCooldown = 0;
                deliveryTicks = 0;
                setTameState(true);
                setBeeCollecting(getNectarPoints() > 0);
                goalSelector.removeGoal(aiFlyingWander);
                getNavigation().stop();
                setTarget(null);
                level().broadcastEntityEvent(this, (byte) 18);
            }
            return InteractionResult.SUCCESS;
        }
        return super.mobInteract(player, hand);
    }

    public void setTameState(boolean state) {
        entityData.set(TAME_STATE, state);
    }

    public boolean isTamedBee() {
        return entityData.get(TAME_STATE);
    }

    public int getNectarPoints() {
        return entityData.get(NECTAR_POINTS);
    }

    public void setNectarPoints(int count) {
        entityData.set(NECTAR_POINTS, Math.max(0, count));
    }

    @Override
    public AgeableMob getBreedOffspring(@NonNull ServerLevel level, @NonNull AgeableMob otherParent) {
        return null;
    }

    @Override
    protected void addAdditionalSaveData(@NonNull ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt("nectarPoints", getNectarPoints());
        output.putBoolean("tameState", isTamedBee());
        if (dropPoint != null) output.store("dropPoint", GlobalPos.CODEC, dropPoint);
    }

    @Override
    protected void readAdditionalSaveData(@NonNull ValueInput input) {
        super.readAdditionalSaveData(input);
        setNectarPoints(input.getIntOr("nectarPoints", 0));
        setTameState(input.getBooleanOr("tameState", false));
        dropPoint = input.read("dropPoint", GlobalPos.CODEC).orElse(null);
        setBeeCollecting(isTamedBee() && getNectarPoints() > 0);
    }

    @Override
    public boolean isFood(@NonNull ItemStack stack) {
        return false;
    }
}
