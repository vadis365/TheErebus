package erebus.events;

import erebus.Erebus;
import erebus.item.armour.GliderItem;
import erebus.network.data.GliderData;
import erebus.registries.data.ModAttachmentTypes;
import erebus.registries.data.ModDataComponents;
import erebus.registries.data.tags.ModItemTags;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

@EventBusSubscriber(modid = Erebus.MODID)
public final class GliderFlightHandler {
    // Vanilla fall flight has less drag than legacy airborne movement. Limit the
    // boost's contribution so holding the key cannot build runaway speed.
    private static final double MAX_BOOST_HORIZONTAL_SPEED = 1.7;
    private static final double MAX_BOOST_UPWARD_SPEED = 1.1;

    public static void controls(Player player, boolean powered) {
        if (!powered) {
            player.removeData(ModAttachmentTypes.GLIDER_BOOST_INPUT);
            return;
        }
        if (Boolean.TRUE.equals(player.getExistingDataOrNull(ModAttachmentTypes.GLIDER_BOOST_INPUT))) return;
        player.setData(ModAttachmentTypes.GLIDER_BOOST_INPUT, true);

        var stack = player.getItemBySlot(EquipmentSlot.CHEST);
        if (!canBoost(player, stack) || (!player.isCreative() && fuel(player).isEmpty())) return;
        if (player.onGround()) {
            player.jumpFromGround();
            if (player.getDeltaMovement().y <= 0) return;
            player.setOnGround(false);
        }
        player.tryToStartFallFlying();
    }

    @SubscribeEvent
    public static void tick(PlayerTickEvent.Post event) {
        var player = event.getEntity();
        if (player.level().isClientSide() && !player.isLocalPlayer()) return;
        var stack = player.getItemBySlot(EquipmentSlot.CHEST);
        if (!(stack.getItem() instanceof GliderItem item) || !item.powered()) return;
        boolean boosting = !player.onGround() && player.isFallFlying() && canBoost(player, stack)
                && Boolean.TRUE.equals(player.getExistingDataOrNull(ModAttachmentTypes.GLIDER_BOOST_INPUT));
        var fuel = boosting && !player.isCreative() ? fuel(player) : ItemStack.EMPTY;
        boolean powered = boosting && (player.isCreative() || !fuel.isEmpty());
        if (powered) {
            var motion = player.getDeltaMovement();
            double speed = motion.horizontalDistance();
            double multiplier = speed > 0 && speed < MAX_BOOST_HORIZONTAL_SPEED
                    ? Math.min(1.05, MAX_BOOST_HORIZONTAL_SPEED / speed) : 1.0;
            double lift = Math.clamp(MAX_BOOST_UPWARD_SPEED - motion.y, 0.0, 0.1);
            player.setDeltaMovement(motion.multiply(multiplier, 1.0, multiplier).add(0, lift, 0));
        }
        if (player.level().isClientSide()) return;
        if (powered && !player.isCreative()) {
            int ticks = player.getData(ModAttachmentTypes.GLIDER_FUEL_TICKS) + 1;
            if (ticks >= 80) {
                fuel.shrink(1);
                ticks = 0;
            }
            player.setData(ModAttachmentTypes.GLIDER_FUEL_TICKS, ticks);
        }
        var data = stack.getOrDefault(ModDataComponents.GLIDER, GliderData.EMPTY);
        if (powered != data.powered()) {
            if (powered) stack.set(ModDataComponents.GLIDER, new GliderData(true));
            else stack.remove(ModDataComponents.GLIDER);
        }
    }

    private static boolean canBoost(Player player, ItemStack stack) {
        return stack.getItem() instanceof GliderItem glider && glider.powered()
                && LivingEntity.canGlideUsing(stack, EquipmentSlot.CHEST)
                && player.isAlive() && !player.isSpectator() && !player.isPassenger()
                && !player.getAbilities().flying && !player.isInWater() && !player.hasEffect(MobEffects.LEVITATION);
    }

    private static ItemStack fuel(Player player) {
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            var stack = player.getInventory().getItem(i);
            if (stack.is(ModItemTags.GLIDER_FUEL)) return stack;
        }
        return ItemStack.EMPTY;
    }

    @SubscribeEvent
    public static void dimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        controls(event.getEntity(), false);
    }
}
