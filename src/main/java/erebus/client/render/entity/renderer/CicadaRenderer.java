package erebus.client.render.entity.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import erebus.Erebus;
import erebus.client.render.entity.model.CicadaModel;
import erebus.client.render.entity.renderer.state.CicadaRenderState;
import erebus.entity.Cicada;
import erebus.registries.entity.ModEntityRendering;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import org.jspecify.annotations.NonNull;

public class CicadaRenderer extends ClimbingMobRenderer<Cicada, CicadaRenderState, CicadaModel> {
    private static final Identifier TEXTURE = Erebus.prefix("textures/entity/cicada.png");

    public CicadaRenderer(EntityRendererProvider.Context context) {
        super(context, new CicadaModel(context.bakeLayer(ModEntityRendering.CICADA)), 0.3F);
    }

    @Override
    public void extractRenderState(@NonNull Cicada entity, @NonNull CicadaRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.flying = entity.isFlying();
        state.wingFloat = Mth.lerp(partialTicks, entity.wingFloatO, entity.wingFloat);
    }

    @Override
    protected void scale(@NonNull CicadaRenderState state, PoseStack pose) {
        pose.scale(0.7F, 0.7F, 0.7F);
    }

    @Override
    public @NonNull CicadaRenderState createRenderState() {
        return new CicadaRenderState();
    }

    @Override
    public @NonNull Identifier getTextureLocation(@NonNull CicadaRenderState state) {
        return TEXTURE;
    }
}
