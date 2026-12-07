package erebus.entity;

import net.minecraft.tags.DamageTypeTags;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.NonNull;

abstract class DungeonGuardian extends Monster {
    protected DungeonGuardian(EntityType<? extends Monster> type, Level level) {
        super(type, level);
    }

    protected final boolean isDormant() {
        return level().getDifficulty() == Difficulty.PEACEFUL;
    }

    @Override
    public boolean isEffectiveAi() {
        return !isDormant() && super.isEffectiveAi();
    }

    @Override
    public void aiStep() {
        if (!level().isClientSide() && isDormant()) {
            if (getTarget() != null) setTarget(null);
            getNavigation().stop();
        }
        super.aiStep();
    }

    @Override
    public boolean hurtServer(@NonNull ServerLevel level, @NonNull DamageSource source, float damage) {
        return (!isDormant() || source.is(DamageTypeTags.BYPASSES_INVULNERABILITY))
                && super.hurtServer(level, source, damage);
    }
}
