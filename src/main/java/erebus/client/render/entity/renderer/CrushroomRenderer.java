package erebus.client.render.entity.renderer;

import erebus.Erebus;
import erebus.client.render.entity.model.CrushroomModel;
import erebus.client.render.entity.renderer.state.CrushroomRenderState;
import erebus.entity.Crushroom;
import erebus.registries.entity.ModEntityRendering;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.NonNull;

public class CrushroomRenderer extends MobRenderer<Crushroom, CrushroomRenderState, CrushroomModel> {
    private static final Identifier TEXTURE = Erebus.prefix("textures/entity/crushroom.png");

    public CrushroomRenderer(EntityRendererProvider.Context context) {
        super(context, new CrushroomModel(context.bakeLayer(ModEntityRendering.CRUSHROOM)), 1.5F);
    }

    @Override
    public void extractRenderState(@NonNull Crushroom entity, @NonNull CrushroomRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.standing = entity.isStanding();
        state.smashCount = entity.getSmashCount(partialTicks);
        state.scale *= 2;
    }

    @Override
    public @NonNull CrushroomRenderState createRenderState() {
        return new CrushroomRenderState();
    }

    @Override
    public @NonNull Identifier getTextureLocation(@NonNull CrushroomRenderState state) {
        return TEXTURE;
    }
}
