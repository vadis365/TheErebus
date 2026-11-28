package erebus.inventory.client;

import erebus.Erebus;
import erebus.inventory.server.BambooExtenderMenu;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class BambooExtenderScreen extends ErebusScreen<BambooExtenderMenu> {

    public BambooExtenderScreen(BambooExtenderMenu container, Inventory playerInventory, Component name) {
        super(container, playerInventory, name, Erebus.prefix("textures/gui/container/bamboo_extender_gui.png"), 176, 136);
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int xm, int ym) {
        graphics.text(font, Component.translatable("erebus.container.bamboo_extender"), titleLabelX, titleLabelY, DARK_LABEL, false);
        graphics.text(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, DARK_LABEL, false);
    }

}
