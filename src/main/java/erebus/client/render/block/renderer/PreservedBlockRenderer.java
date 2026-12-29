package erebus.client.render.block.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import erebus.block.entity.PreservedBlockEntity;
import erebus.client.render.block.renderer.state.PreservedBlockEntityRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

public class PreservedBlockRenderer implements BlockEntityRenderer<PreservedBlockEntity, PreservedBlockEntityRenderState> {

    private final EntityRenderDispatcher entityRenderer;

    public PreservedBlockRenderer(Context context) {
        entityRenderer = context.entityRenderer();
    }

    @Override
    public @NonNull PreservedBlockEntityRenderState createRenderState() {
        return new PreservedBlockEntityRenderState();
    }

    @Override
    public void extractRenderState(@NonNull PreservedBlockEntity blockEntity, @NonNull PreservedBlockEntityRenderState state, float partialTicks, @NonNull Vec3 cameraPosition, ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(blockEntity, state, partialTicks, cameraPosition, breakProgress);
        state.displayEntity = null;
        state.multipartBounds = null;
        state.rotation = blockEntity.rotation;
        var trappedEntity = blockEntity.getTrappedEntity();
        // Saved contents can outlive their client renderer (for example, an incomplete entity port).
        // Keep the contents intact, but omit the display until a renderer is available.
        if (trappedEntity != null && entityRenderer.getRenderer(trappedEntity) != null) {
            state.displayEntity = entityRenderer.extractEntity(trappedEntity, 1.0F);
            state.displayEntity.lightCoords = state.lightCoords;
            var parts = trappedEntity.isMultipartEntity() ? trappedEntity.getParts() : null;
            if (parts != null && parts.length > 0) {
                AABB bounds = trappedEntity.getBoundingBox();
                for (var part : parts) {
                    bounds = bounds.minmax(part.getBoundingBox());
                }
                state.multipartBounds = bounds.move(trappedEntity.position().scale(-1)).inflate(0.5);
            }
        }
    }

    @Override
    public void submit(PreservedBlockEntityRenderState state, @NonNull PoseStack pose, @NonNull SubmitNodeCollector submit, @NonNull CameraRenderState camera) {
        if (state.displayEntity != null) {
            pose.pushPose();
            var bounds = state.multipartBounds;
            float scale;
            if (bounds != null) {
                pose.translate(0.5F, 0.5F, 0.5F);
                double diagonal = Mth.length(bounds.getXsize(), bounds.getYsize(), bounds.getZsize());
                scale = (float) (0.9 / diagonal);
            } else {
                pose.translate(0.5F, 0.2F, 0.5F);
                float size = Math.max(state.displayEntity.boundingBoxWidth, state.displayEntity.boundingBoxHeight);
                scale = 0.53125F / Math.max(1.0F, size);
            }

            pose.mulPose(Axis.YP.rotationDegrees(-90.0F * state.rotation));
            pose.mulPose(Axis.XP.rotationDegrees(-30.0F));
            pose.scale(scale, scale, scale);
            if (bounds != null) {
                pose.translate(bounds.getCenter().scale(-1));
            }
            entityRenderer.submit(state.displayEntity, camera, 0, 0, 0, pose, submit);
            pose.popPose();
        }
    }
}
