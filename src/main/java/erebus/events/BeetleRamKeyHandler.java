package erebus.events;

import erebus.Erebus;
import erebus.entity.RhinoBeetle;
import erebus.network.server.BeetleRamAttack;
import erebus.registries.client.ModKeyMappings;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

@EventBusSubscriber(modid = Erebus.MODID, value = Dist.CLIENT)
public final class BeetleRamKeyHandler {
    private static boolean sentActive;
    private static RhinoBeetle previousMount;

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        var client = Minecraft.getInstance();
        var mount = client.player != null && client.player.getVehicle() instanceof RhinoBeetle beetle ? beetle : null;
        boolean active = mount != null && client.screen == null && ModKeyMappings.BEETLE_RAM.isDown();
        if (client.player != null && (active != sentActive || mount != previousMount))
            client.getConnection().send(new BeetleRamAttack(active));
        sentActive = active;
        previousMount = mount;
    }
}
