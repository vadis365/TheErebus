package erebus.client.render.entity.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import erebus.Erebus;
import erebus.client.render.entity.model.UmberGolemModel;
import erebus.client.render.entity.renderer.state.UmberGolemRenderState;
import erebus.entity.UmberGolem;
import erebus.registries.entity.ModEntityRendering;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.NonNull;

public class UmberGolemRenderer extends ClimbingMobRenderer<UmberGolem, UmberGolemRenderState, UmberGolemModel> {
    private static final Identifier TEXTURE = Erebus.prefix("textures/entity/umber_golem.png");

    public UmberGolemRenderer(EntityRendererProvider.Context context) {
        super(context, new UmberGolemModel(context.bakeLayer(ModEntityRendering.UMBER_GOLEM)), 0.5F);
    }

    @Override
    public void extractRenderState(@NonNull UmberGolem entity, @NonNull UmberGolemRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
    }

    @Override
    public @NonNull UmberGolemRenderState createRenderState() {
        return new UmberGolemRenderState();
    }

    @Override
    protected void scale(@NonNull UmberGolemRenderState state, PoseStack pose) {
        pose.scale(0.75F, 0.75F, 0.75F);
    }

    @Override
    public @NonNull Identifier getTextureLocation(@NonNull UmberGolemRenderState state) {
        return TEXTURE;
    }
}
