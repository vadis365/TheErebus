package erebus.client.gui;

import erebus.Erebus;
import erebus.item.QuakeHammerItem;
import erebus.registries.item.ModItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

@EventBusSubscriber(modid = Erebus.MODID, value = Dist.CLIENT)
public final class QuakeHammerOverlay {
    private static final Identifier TEXTURE = Erebus.prefix("textures/gui/overlay/rhino_charge_bar.png");
    private static final int SEGMENTS = 10;
    private static final int SEGMENT_WIDTH = 7;

    @SubscribeEvent
    public static void register(RegisterGuiLayersEvent event) {
        event.registerAbove(VanillaGuiLayers.HOTBAR, Erebus.prefix("quake_hammer"), (graphics, delta) -> {
            var client = Minecraft.getInstance();
            var player = client.player;
            if (player == null || player.isSpectator() || client.options.hideGui) return;
            var stack = player.getMainHandItem();
            if (!stack.is(ModItems.QUAKE_HAMMER)) stack = player.getOffhandItem();
            if (!stack.is(ModItems.QUAKE_HAMMER)) return;

            int filled = QuakeHammerItem.charge(stack) * SEGMENTS * SEGMENT_WIDTH / QuakeHammerItem.MAX_CHARGE;
            int x = graphics.guiWidth() / 2 + 84;
            int y = graphics.guiHeight() - 78;
            for (int segment = 0; segment < SEGMENTS; segment++) {
                int left = x - segment * (SEGMENT_WIDTH + 1);
                graphics.fill(left, y, left + SEGMENT_WIDTH, y + 3, 0xA0202020);
                int width = Mth.clamp(filled - segment * SEGMENT_WIDTH, 0, SEGMENT_WIDTH);
                if (width > 0) {
                    graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, left + SEGMENT_WIDTH - width, y + 1,
                            SEGMENT_WIDTH - width, 3, width, 1, 256, 256);
                }
            }
        });
    }
}
