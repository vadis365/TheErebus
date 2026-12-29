package erebus.mixin;

import erebus.entity.Centipede;
import erebus.entity.VelvetWorm;
import erebus.entity.helper.CentipedeMultipart;
import erebus.entity.helper.VelvetWormMultipart;
import net.minecraft.client.renderer.debug.EntityHitboxDebugRenderer;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityHitboxDebugRenderer.class)
abstract class EntityHitboxDebugRendererMixin {

    @Inject(method = "showHitboxes", at = @At("TAIL"))
    private void erebus$showCentipedeHitboxes(Entity entity, float partialTicks, boolean isServerEntity, CallbackInfo ci) {
        if (entity instanceof Centipede centipede) {
            var style = GizmoStyle.stroke(0xFFFFFFFF);
            for (CentipedeMultipart part : centipede.parts) {
                double dx = Mth.lerp(partialTicks, part.xOld, part.getX()) - part.getX();
                double dy = Mth.lerp(partialTicks, part.yOld, part.getY()) - part.getY();
                double dz = Mth.lerp(partialTicks, part.zOld, part.getZ()) - part.getZ();
                Gizmos.cuboid(part.getBoundingBox().move(dx, dy, dz), style);
            }
        }
    }

    @Inject(method = "showHitboxes", at = @At("TAIL"))
    private void erebus$showVelvetWormHitboxes(Entity entity, float partialTicks, boolean isServerEntity, CallbackInfo ci) {
        if(entity instanceof VelvetWorm velvetWorm) {
            var style = GizmoStyle.stroke(0xFFFFFFFF);
            for (VelvetWormMultipart part : velvetWorm.parts) {
                double dx = Mth.lerp(partialTicks, part.xOld, part.getX()) - part.getX();
                double dy = Mth.lerp(partialTicks, part.yOld, part.getY()) - part.getY();
                double dz = Mth.lerp(partialTicks, part.zOld, part.getZ()) - part.getZ();
                Gizmos.cuboid(part.getBoundingBox().move(dx, dy, dz), style);
            }
        }
    }
}
