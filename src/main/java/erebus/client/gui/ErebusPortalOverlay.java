package erebus.client.gui;

import erebus.Erebus;
import erebus.block.portal.ErebusPortalBlock;
import erebus.registries.blocks.ModBlocks;
import net.minecraft.client.player.LocalPlayer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import org.jspecify.annotations.Nullable;

@EventBusSubscriber(modid = Erebus.MODID, value = Dist.CLIENT)
public final class ErebusPortalOverlay {
    private static @Nullable LocalPlayer arrivingPlayer;

    public static boolean isErebusTransition(LocalPlayer player) {
        var portal = player.portalProcess;
        return portal == null ? player == arrivingPlayer : portal.isSamePortal((ErebusPortalBlock) ModBlocks.PORTAL.get());
    }

    @SubscribeEvent
    public static void onPlayerClone(ClientPlayerNetworkEvent.Clone event) {
        var oldPlayer = event.getOldPlayer();
        boolean fading = oldPlayer.portalEffectIntensity > 0 || oldPlayer.oPortalEffectIntensity > 0;
        arrivingPlayer = fading && isErebusTransition(oldPlayer) ? event.getNewPlayer() : null;
    }

    @SubscribeEvent
    public static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        arrivingPlayer = null;
    }
}
