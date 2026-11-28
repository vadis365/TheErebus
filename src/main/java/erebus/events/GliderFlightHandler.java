package erebus.events;

import erebus.Erebus;
import erebus.item.armour.GliderItem;
import erebus.network.data.GliderData;
import erebus.registries.data.ModAttachmentTypes;
import erebus.registries.data.ModDataComponents;
import erebus.registries.data.tags.ModItemTags;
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
    public static void controls(Player player, boolean powered) {
        if (powered) player.setData(ModAttachmentTypes.GLIDER_BOOST_INPUT, true);
        else player.removeData(ModAttachmentTypes.GLIDER_BOOST_INPUT);
    }

    @SubscribeEvent
    public static void tick(PlayerTickEvent.Post event) {
        var player = event.getEntity();
        if (player.level().isClientSide() && !player.isLocalPlayer()) return;
        var stack = player.getItemBySlot(EquipmentSlot.CHEST);
        if (!(stack.getItem() instanceof GliderItem item) || !item.powered()) return;
        boolean boosting = player.isAlive() && !player.isSpectator() && !player.isPassenger() && !player.onGround()
                && player.isFallFlying() && LivingEntity.canGlideUsing(stack, EquipmentSlot.CHEST)
                && Boolean.TRUE.equals(player.getExistingDataOrNull(ModAttachmentTypes.GLIDER_BOOST_INPUT));
        var fuel = boosting && !player.isCreative() ? fuel(player) : ItemStack.EMPTY;
        boolean powered = boosting && (player.isCreative() || !fuel.isEmpty());
        if (powered) {
            // Match the acceleration of a firework attached to a vanilla gliding player.
            player.setDeltaMovement(player.getDeltaMovement().scale(0.5).add(player.getLookAngle().scale(0.85)));
        }
        if (player.level().isClientSide()) return;
        var data = stack.getOrDefault(ModDataComponents.GLIDER, GliderData.EMPTY);
        int ticks = data.fuelTicks();
        if (powered && !player.isCreative() && ++ticks >= 80) {
            ticks = 0;
            fuel.shrink(1);
        }
        var next = new GliderData(powered, ticks);
        if (!next.equals(data)) stack.set(ModDataComponents.GLIDER, next);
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
