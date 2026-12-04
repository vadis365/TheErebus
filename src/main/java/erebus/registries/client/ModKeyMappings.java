package erebus.registries.client;

import erebus.Erebus;
import net.minecraft.client.KeyMapping;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import org.lwjgl.glfw.GLFW;

@EventBusSubscriber(modid = Erebus.MODID, value = Dist.CLIENT)
public final class ModKeyMappings {
    private static final KeyMapping.Category EREBUS = new KeyMapping.Category(Erebus.prefix("controls"));

    public static final KeyMapping BEETLE_RAM = new KeyMapping("key.erebus.beetleram", GLFW.GLFW_KEY_R, EREBUS);
    public static final KeyMapping STAG_BEETLE_DIG = new KeyMapping("key.erebus.beetlemine", GLFW.GLFW_KEY_LEFT_ALT, EREBUS);
    public static final KeyMapping GLIDER_BOOST = new KeyMapping("key.erebus.poweredglide", GLFW.GLFW_KEY_H, EREBUS);

    private ModKeyMappings() {
    }

    @SubscribeEvent
    public static void register(RegisterKeyMappingsEvent event) {
        event.registerCategory(EREBUS);
        event.register(BEETLE_RAM);
        event.register(STAG_BEETLE_DIG);
        event.register(GLIDER_BOOST);
    }
}
