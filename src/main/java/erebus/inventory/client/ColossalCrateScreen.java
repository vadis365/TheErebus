package erebus.inventory.client;

import erebus.Erebus;
import erebus.inventory.client.elements.GuiInvisibleButton;
import erebus.inventory.server.ColossalCrateMenu;
import erebus.network.server.ColossalCratePage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

import javax.annotation.Nonnull;

public class ColossalCrateScreen extends ErebusScreen<ColossalCrateMenu> {

    private static final Identifier GUI_BAMBOO_CRATE = Erebus.prefix("textures/gui/container/bamboo_collosal_crate.png");

    public ColossalCrateScreen(ColossalCrateMenu handler, Inventory playerInventory, Component text) {
        super(handler, playerInventory, text, GUI_BAMBOO_CRATE, 230, 220);
    }

    @Override
    protected void init() {
        super.init();
        addRenderableWidget(new GuiInvisibleButton(leftPos + 7, topPos + 4, 17, 11, Component.translatable("erebus.container.colossal_crate.previous"), (button) -> {
            Minecraft.getInstance().getConnection().send(new ColossalCratePage(Math.floorMod(getPageNumber() - 2, 3) + 1));
        }));

        addRenderableWidget(new GuiInvisibleButton(leftPos + 205, topPos + 4, 17, 11, Component.translatable("erebus.container.colossal_crate.next"), (button) -> {
            Minecraft.getInstance().getConnection().send(new ColossalCratePage(getPageNumber() % 3 + 1));
        }));
    }

    public int getPageNumber() {
        return getMenu().page;
    }

    @Override
    protected void extractLabels(@Nonnull GuiGraphicsExtractor graphics, int x, int y) {
        graphics.text(font, Component.translatable("erebus.container.colossal_crate"), 28, titleLabelY, DARK_LABEL, false);
        String page = getPageNumber() + "/3";
        graphics.text(font, page, imageWidth - 28 - font.width(page), titleLabelY, DARK_LABEL, false);
        graphics.text(font, playerInventoryTitle, 32, imageHeight - 93, DARK_LABEL, false);
    }

}
