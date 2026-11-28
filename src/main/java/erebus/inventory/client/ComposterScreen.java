package erebus.inventory.client;

import erebus.Erebus;
import erebus.inventory.server.ComposterMenu;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class ComposterScreen extends ErebusScreen<ComposterMenu> {

    protected final ComposterMenu container;

    public ComposterScreen(ComposterMenu container, Inventory playerInventory, Component name) {
        super(container, playerInventory, name, Erebus.prefix("textures/gui/container/composter.png"));
        this.container = container;
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int xm, int ym) {
        graphics.text(font, title, titleLabelX, titleLabelY, DARK_LABEL, false);
        graphics.text(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, DARK_LABEL, false);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
        super.extractBackground(graphics, mouseX, mouseY, a);
        if (container.isComposting()) {
            int operationProgress = container.getMouldProgress();
            graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, leftPos + 56, topPos + 36 + 12 - operationProgress, 176, 12 - operationProgress, 16, operationProgress + 2, 256, 256);
            operationProgress = container.getCompostingProgress();
            graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, leftPos + 76, topPos + 28, 176, 14, operationProgress + 1, 32, 256, 256);
        }
    }
}
