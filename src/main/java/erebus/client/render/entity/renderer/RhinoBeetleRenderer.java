package erebus.client.render.entity.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import erebus.Erebus;
import erebus.client.render.entity.model.RhinoBeetleModel;
import erebus.client.render.entity.renderer.state.RhinoBeetleRenderState;
import erebus.entity.RhinoBeetle;
import erebus.registries.entity.ModEntityRendering;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.NonNull;

public class RhinoBeetleRenderer extends ClimbingMobRenderer<RhinoBeetle, RhinoBeetleRenderState, RhinoBeetleModel> {
    private static final Identifier TEXTURE = Erebus.prefix("textures/entity/rhino_beetle.png");

    public RhinoBeetleRenderer(EntityRendererProvider.Context context) {
        super(context, new RhinoBeetleModel(context.bakeLayer(ModEntityRendering.RHINO_BEETLE)), 0.5F);
    }

    @Override
    public void extractRenderState(@NonNull RhinoBeetle entity, @NonNull RhinoBeetleRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.ramCharge = entity.getRammingCharge();
        state.saddled = entity.hasSaddle();
    }

    @Override
    public @NonNull RhinoBeetleRenderState createRenderState() {
        return new RhinoBeetleRenderState();
    }

    @Override
    protected void scale(@NonNull RhinoBeetleRenderState state, PoseStack pose) {
        pose.scale(1.5F, 1.5F, 1.5F);
    }

    @Override
    public @NonNull Identifier getTextureLocation(RhinoBeetleRenderState state) {
        return state.saddled ? Erebus.prefix("textures/entity/rhino_beetle_kit.png") : TEXTURE;
    }
}
