package erebus.client.render.block.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import erebus.block.entity.FluidJarBlockEntity;
import erebus.client.render.block.renderer.state.FluidJarBlockEntityRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider.Context;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.NonNull;

public class FluidJarRenderer implements BlockEntityRenderer<FluidJarBlockEntity, FluidJarBlockEntityRenderState> {

    public FluidJarRenderer(Context context) {
    }

    @Override
    public @NonNull FluidJarBlockEntityRenderState createRenderState() {
        return new FluidJarBlockEntityRenderState();
    }

    @Override
    public void submit(FluidJarBlockEntityRenderState state, @NonNull PoseStack pose, @NonNull SubmitNodeCollector collector, @NonNull CameraRenderState camera) {
        if (state.tankResource.isEmpty() || state.tankAmount <= 0)
            return;

        float height = (0.7421875F / state.tankCapacity) * state.tankAmount;

        float xMax = 0.9296875F;
        float zMax = 0.9296875F;
        float xMin = 0.0703125F;
        float zMin = 0.0703125F;
        float yMin = 0.015625F;

        FluidRenderHelper.renderFluid(state.tankResource.toStack(state.tankAmount), pose, collector,
                xMin, xMax, yMin, yMin + height, zMin, zMax, state.lightCoords);
    }

    @Override
    public void extractRenderState(@NonNull FluidJarBlockEntity tile, @NonNull FluidJarBlockEntityRenderState state, float partialTicks, @NonNull Vec3 cameraPos, ModelFeatureRenderer.CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(tile, state, partialTicks, cameraPos, breakProgress);
        state.tankResource = tile.tank.getResource(0);
        state.tankAmount = tile.tank.getAmountAsInt(0);
        state.tankCapacity = FluidJarBlockEntity.MAX_CAPACITY;
    }
}
