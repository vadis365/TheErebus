package erebus.client.render.entity.renderer;

import erebus.Erebus;
import erebus.client.render.entity.model.AntlionMiniBossModel;
import erebus.client.render.entity.renderer.state.AntlionMiniBossRenderState;
import erebus.entity.AntlionMiniBoss;
import erebus.registries.entity.ModEntityRendering;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.NonNull;

public class AntlionMiniBossRenderer extends MobRenderer<AntlionMiniBoss, AntlionMiniBossRenderState, AntlionMiniBossModel> {
    private static final Identifier TEXTURE = Erebus.prefix("textures/entity/antlion_sandstone.png");

    public AntlionMiniBossRenderer(EntityRendererProvider.Context context) {
        super(context, new AntlionMiniBossModel(context.bakeLayer(ModEntityRendering.ANTLION_MINI_BOSS)), 1.0F);
    }

    @Override
    public void extractRenderState(@NonNull AntlionMiniBoss entity, @NonNull AntlionMiniBossRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
    }

    @Override
    public @NonNull AntlionMiniBossRenderState createRenderState() {
        return new AntlionMiniBossRenderState();
    }

    @Override
    public @NonNull Identifier getTextureLocation(@NonNull AntlionMiniBossRenderState state) {
        return TEXTURE;
    }
}
