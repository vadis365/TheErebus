package erebus.mixin;

import erebus.client.gui.ErebusPortalOverlay;
import erebus.registries.blocks.ModBlocks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(Gui.class)
abstract class PortalOverlayMixin {
    @Shadow @Final private Minecraft minecraft;

    @ModifyArg(method = "extractPortalOverlay", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/block/BlockStateModelSet;getParticleMaterial(Lnet/minecraft/world/level/block/state/BlockState;)Lnet/minecraft/client/resources/model/sprite/Material$Baked;"))
    private BlockState erebus$selectPortalTexture(BlockState vanillaPortal) {
        var player = minecraft.player;
        if (player != null && ErebusPortalOverlay.isErebusTransition(player)) {
            return ModBlocks.PORTAL.get().defaultBlockState();
        }
        return vanillaPortal;
    }
}
