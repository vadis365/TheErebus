package erebus.item;

import erebus.entity.BotFlyLarva;
import erebus.events.BotFlyInfestationHandler;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;
import org.jspecify.annotations.NonNull;

public class BeetleJuiceBucketItem extends BucketItem {

    public BeetleJuiceBucketItem(Fluid content, Properties properties) {
        super(content, properties);
    }

    @Override
    public @NonNull InteractionResult use(@NonNull Level level, @NonNull Player player, @NonNull InteractionHand hand) {
        return Consumables.MILK_BUCKET.startConsuming(player, player.getItemInHand(hand), hand);
    }

    @Override
    public @NonNull ItemStack finishUsingItem(@NonNull ItemStack stack, @NonNull Level level, @NonNull LivingEntity user) {
        clearInfestation(level, user);
        return super.finishUsingItem(stack, level, user);
    }

    static void clearInfestation(Level level, LivingEntity user) {
        if (level.isClientSide()) return;
        if (user instanceof Player player) {
            int count = BotFlyInfestationHandler.count(player);
            if (count == 0) return;
            BotFlyInfestationHandler.ensureVisual(player);
            var larva = BotFlyInfestationHandler.getLarva(player);
            if (larva != null) larva.setABitDead();
            else BotFlyInfestationHandler.setCount(player, count - 1);
            return;
        }
        for (Entity passenger : user.getPassengers()) {
            if (passenger instanceof BotFlyLarva larva && larva.getParasiteCount() > 0) {
                larva.setABitDead();
                return;
            }
        }
    }
}
