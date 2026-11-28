package erebus.events;

import erebus.Erebus;
import erebus.inventory.client.*;
import erebus.registries.client.ModMenuTypes;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

@EventBusSubscriber(modid = Erebus.MODID, value = Dist.CLIENT)
public class RegisterMenuScreensEventHandler {

    @SubscribeEvent
    public static void registerScreens(RegisterMenuScreensEvent event) {
        event.register(ModMenuTypes.PETRIFIED_CRAFTING_MENU.get(), PetrifiedCraftingTableScreen::new);
        event.register(ModMenuTypes.LARGE_PETRIFIED_CHEST.get(), LargePetrifiedChestScreen::new);
        event.register(ModMenuTypes.UMBER_FURNACE_MENU.get(), UmberFurnaceScreen::new);
        event.register(ModMenuTypes.LIQUIFIER.get(), LiquifierScreen::new);
        event.register(ModMenuTypes.HONEY_COMB.get(), HoneyCombScreen::new);
        event.register(ModMenuTypes.BAMBOO_EXTENDER.get(), BambooExtenderScreen::new);
        event.register(ModMenuTypes.BAMBOO_CRATE.get(), BambooCrateScreen::new);
        event.register(ModMenuTypes.ANIMATED_BAMBOO_CRATE.get(), BambooCrateScreen::new);
        event.register(ModMenuTypes.COLOSSAL_CRATE.get(), ColossalCrateScreen::new);
        event.register(ModMenuTypes.COMPOSTER.get(), ComposterScreen::new);
        event.register(ModMenuTypes.SILO_TANK.get(), SiloTankScreen::new);
        event.register(ModMenuTypes.BLENDER.get(), BlenderScreen::new);
        event.register(ModMenuTypes.BLACK_ANT.get(), BlackAntScreen::new);
    }
}
