package erebus.inventory.client;

import erebus.inventory.server.LargePetrifiedChestMenu;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import org.jspecify.annotations.NonNull;

public final class LargePetrifiedChestScreen extends AbstractContainerScreen<LargePetrifiedChestMenu> {
    private static final Identifier TEXTURE = Identifier.withDefaultNamespace("textures/gui/container/generic_54.png");
    private static final int STORAGE_HEIGHT = 17 + LargePetrifiedChestMenu.ROWS * 18;
    private static final int EXTRA_WIDTH = (LargePetrifiedChestMenu.COLUMNS - 9) * 18;

    public LargePetrifiedChestScreen(LargePetrifiedChestMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 176 + EXTRA_WIDTH, STORAGE_HEIGHT + 96);
        inventoryLabelX += EXTRA_WIDTH / 2;
        inventoryLabelY = imageHeight - 94;
    }

    @Override
    public void extractBackground(@NonNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        // Repeat the vanilla slot grid and widen the blank space around the player inventory.
        blit(graphics, 0, 0, 0, 0, 169, STORAGE_HEIGHT, 169);
        blit(graphics, 169, 0, 7, 0, EXTRA_WIDTH, STORAGE_HEIGHT, EXTRA_WIDTH);
        blit(graphics, 169 + EXTRA_WIDTH, 0, 169, 0, 7, STORAGE_HEIGHT, 7);
        blit(graphics, 0, STORAGE_HEIGHT, 0, 126, 4, 96, 4);
        blit(graphics, 4, STORAGE_HEIGHT, 4, 126, 3 + EXTRA_WIDTH / 2, 96, 3);
        blit(graphics, 7 + EXTRA_WIDTH / 2, STORAGE_HEIGHT, 7, 126, 162, 96, 162);
        blit(graphics, 169 + EXTRA_WIDTH / 2, STORAGE_HEIGHT, 169, 126, 3 + EXTRA_WIDTH / 2, 96, 3);
        blit(graphics, 172 + EXTRA_WIDTH, STORAGE_HEIGHT, 172, 126, 4, 96, 4);
    }

    private void blit(GuiGraphicsExtractor graphics, int x, int y, int u, int v, int width, int height, int sourceWidth) {
        graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, leftPos + x, topPos + y, u, v, width, height, sourceWidth, height, 256, 256);
    }
}
