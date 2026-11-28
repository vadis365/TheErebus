package erebus.inventory.client;

import erebus.Erebus;
import erebus.inventory.server.PetrifiedCraftingMenu;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenPosition;
import net.minecraft.client.gui.screens.inventory.AbstractRecipeBookScreen;
import net.minecraft.client.gui.screens.recipebook.CraftingRecipeBookComponent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import org.jspecify.annotations.NonNull;

public class PetrifiedCraftingTableScreen extends AbstractRecipeBookScreen<PetrifiedCraftingMenu> {
    private static final Identifier GUI = Identifier.fromNamespaceAndPath(Erebus.MODID, "textures/gui/container/petrified_crafting.png");

    public PetrifiedCraftingTableScreen(PetrifiedCraftingMenu menu, Inventory inventory, Component title) {
        super(menu, new CraftingRecipeBookComponent(menu), inventory, title);
    }

    @Override
    protected void init() {
        super.init();
        titleLabelX = 29;
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        graphics.text(font, title, titleLabelX, titleLabelY, ErebusScreen.LIGHT_LABEL);
        graphics.text(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, ErebusScreen.LIGHT_LABEL);
    }

    @Override
    public void extractBackground(@NonNull GuiGraphicsExtractor graphics, int xm, int ym, float a) {
        super.extractBackground(graphics, xm, ym, a);
        graphics.blit(RenderPipelines.GUI_TEXTURED, GUI, leftPos, topPos, 0, 0, imageWidth, imageHeight, 256, 256);
    }

    @Override
    protected @NonNull ScreenPosition getRecipeBookButtonPosition() {
        return new ScreenPosition(leftPos + 5, height / 2 - 49);
    }
}
