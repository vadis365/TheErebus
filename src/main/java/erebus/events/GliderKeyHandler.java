package erebus.events;

import erebus.Erebus;
import erebus.item.armour.GliderItem;
import erebus.network.server.GliderControls;
import erebus.registries.client.ModKeyMappings;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

@EventBusSubscriber(modid = Erebus.MODID, value = Dist.CLIENT)
public final class GliderKeyHandler {
    private static Player previousPlayer;
    private static ClientLevel previousLevel;
    private static boolean sentPower;

    @SubscribeEvent
    public static void tick(ClientTickEvent.Pre event) {
        var client = Minecraft.getInstance();
        var player = client.player;
        boolean usable = player != null && client.screen == null && player.isAlive() && !player.isSpectator() && !player.isPassenger();
        boolean power = usable && ModKeyMappings.GLIDER_BOOST.isDown()
                && player.getItemBySlot(EquipmentSlot.CHEST).getItem() instanceof GliderItem glider && glider.powered();
        if (player != null && client.getConnection() != null
                && (player != previousPlayer || client.level != previousLevel || power != sentPower)) {
            GliderFlightHandler.controls(player, power);
            client.getConnection().send(new GliderControls(power));
        }
        previousPlayer = player;
        previousLevel = client.level;
        sentPower = power;
    }

    @SubscribeEvent
    public static void tooltip(ItemTooltipEvent event) {
        if (!(event.getItemStack().getItem() instanceof GliderItem glider)) return;
        if (glider.powered()) {
            event.getToolTip().add(Component.translatable("tooltip.erebus.powered_glider"));
            event.getToolTip().add(Component.translatable("tooltip.erebus.glider_powered_key").append(": ")
                    .append(ModKeyMappings.GLIDER_BOOST.getTranslatedKeyMessage()));
        }
        var jump = Minecraft.getInstance().options.keyJump.getTranslatedKeyMessage();
        event.getToolTip().add(Component.translatable("tooltip.erebus.glider_start", jump));
    }
}
