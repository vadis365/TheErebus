package erebus.entity.projectile;

import erebus.registries.entity.ModEntities;
import erebus.registries.item.ModItems;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.NonNull;

public final class WoodlouseBall extends ThrowableItemProjectile {
    public WoodlouseBall(EntityType<? extends WoodlouseBall> type, Level level) {
        super(type, level);
    }

    @Override
    protected @NonNull Item getDefaultItem() {
        return ModItems.WOODLOUSE_BALL.get();
    }

    @Override
    protected void onHitEntity(@NonNull EntityHitResult hit) {
        super.onHitEntity(hit);
        if (!(level() instanceof ServerLevel level)) return;
        var target = hit.getEntity();
        if (!target.hurtServer(level, damageSources().thrown(this, getOwner()), 4)) return;
        if (isOnFire() && !(target instanceof EnderMan)) target.igniteForSeconds(5);
        var movement = getDeltaMovement();
        var direction = new Vec3(movement.x, 0, movement.z).normalize();
        target.push(direction.x * 0.5, 0.1, direction.z * 0.5);
        target.hurtMarked = true;
    }

    @Override
    protected void onHit(@NonNull HitResult hit) {
        if (isRemoved() || hit.getType() == HitResult.Type.MISS) return;
        super.onHit(hit);
        if (level() instanceof ServerLevel level) {
            var woodlouse = ModEntities.WOODLOUSE.get().create(level, EntitySpawnReason.TRIGGERED);
            if (woodlouse != null) {
                woodlouse.setPos(position());
                level.addFreshEntity(woodlouse);
            }
            discard();
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide() && !isRemoved()) level().addParticle(new DustParticleOptions(0xFFFFFF, 1),
                getX(), getY(), getZ(), 0, 0, 0);
    }
}
