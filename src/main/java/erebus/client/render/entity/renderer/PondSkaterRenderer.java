package erebus.client.render.entity.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import erebus.Erebus;
import erebus.client.render.entity.model.PondSkaterModel;
import erebus.client.render.entity.renderer.state.PondSkaterRenderState;
import erebus.entity.PondSkater;
import erebus.registries.entity.ModEntityRendering;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.NonNull;

public class PondSkaterRenderer extends MobRenderer<PondSkater, PondSkaterRenderState, PondSkaterModel> {
    private static final Identifier TEXTURE = Erebus.prefix("textures/entity/pond_skater.png");

    public PondSkaterRenderer(EntityRendererProvider.Context context) {
        super(context, new PondSkaterModel(context.bakeLayer(ModEntityRendering.POND_SKATER)), 0.5F);
    }

    @Override
    public void extractRenderState(@NonNull PondSkater entity, @NonNull PondSkaterRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
    }

    @Override
    public @NonNull PondSkaterRenderState createRenderState() {
        return new PondSkaterRenderState();
    }

    @Override
    public @NonNull Identifier getTextureLocation(@NonNull PondSkaterRenderState state) {
        return TEXTURE;
    }

    @Override
    protected void scale(@NonNull PondSkaterRenderState state, PoseStack pose) {
        pose.scale(0.5F, 0.5F, 0.5F);
        pose.translate(0, -0.5F, 0);
    }
}
