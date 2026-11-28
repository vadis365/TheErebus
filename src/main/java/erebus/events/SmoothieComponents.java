package erebus.events;

import erebus.Erebus;
import erebus.registries.data.ModDataComponents;
import erebus.registries.item.ModItems;
import net.minecraft.world.level.ItemLike;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.ModifyDefaultComponentsEvent;

@EventBusSubscriber(modid = Erebus.MODID)
public final class SmoothieComponents {
    @SubscribeEvent
    public static void modify(ModifyDefaultComponentsEvent event) {
        // Sample the liquid colors from the corresponding drink sprites.
        color(event, ModItems.MELONADE, 0xBF3123);
        color(event, ModItems.MELONADE_SPARKLY, 0xE03D2C);
        color(event, ModItems.GREEN_TEA_GRASSHOPPER, 0x89D414);
        color(event, ModItems.MONEY_HONEY, 0xDCA606);
        color(event, ModItems.NOTHING_IN_THE_MIDDLE, 0x8A0DB3);
        color(event, ModItems.GREEN_GIANT, 0x1D8525);
        color(event, ModItems.SEEDY_GOODNESS, 0xC0E301);
        color(event, ModItems.GIVIN_ME_THE_BLUES, 0x4B31BD);
        color(event, ModItems.HOT_HOT_BABY, 0xFFA200);
        color(event, ModItems.DONT_MEDDLE_WITH_THE_NETTLE, 0x0B3D0B);
        color(event, ModItems.LIQUID_GOLD, 0xFFFF0B);
        color(event, ModItems.BRYUFS_BREW, 0xEFA9A3);
        color(event, ModItems.ANTI_VENOM_BOTTLE, 0x4A794A);
        color(event, ModItems.ANTI_VENOM_BUCKET, 0x4A794A);
    }

    private static void color(ModifyDefaultComponentsEvent event, ItemLike item, int color) {
        event.modify(item, (components, context, key) -> components.set(ModDataComponents.BLEND_COLOR.get(), color));
    }
}
