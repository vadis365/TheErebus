package erebus.client.render.entity.renderer;

import erebus.Erebus;
import erebus.client.render.entity.model.ScorpionModel;
import erebus.client.render.entity.renderer.state.ScorpionRenderState;
import erebus.entity.Scorpion;
import erebus.registries.entity.ModEntityRendering;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.NonNull;

public class ScorpionRenderer extends ClimbingMobRenderer<Scorpion, ScorpionRenderState, ScorpionModel> {
    private static final Identifier TEXTURE = Erebus.prefix("textures/entity/scorpion.png");

    public ScorpionRenderer(EntityRendererProvider.Context context) {
        super(context, new ScorpionModel(context.bakeLayer(ModEntityRendering.SCORPION)), 0.7F);
    }

    @Override
    public void extractRenderState(@NonNull Scorpion entity, @NonNull ScorpionRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.captured = entity.isVehicle();
        state.stingAngle = entity.getStingAngle(partialTicks);
    }

    @Override
    public @NonNull ScorpionRenderState createRenderState() {
        return new ScorpionRenderState();
    }

    @Override
    public @NonNull Identifier getTextureLocation(@NonNull ScorpionRenderState state) {
        return TEXTURE;
    }
}
