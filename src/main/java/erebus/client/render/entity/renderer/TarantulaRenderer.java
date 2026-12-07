package erebus.client.render.entity.renderer;

import erebus.Erebus;
import erebus.client.render.entity.model.TarantulaModel;
import erebus.client.render.entity.renderer.state.TarantulaRenderState;
import erebus.entity.Tarantula;
import erebus.registries.entity.ModEntityRendering;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.NonNull;

public class TarantulaRenderer extends ClimbingMobRenderer<Tarantula, TarantulaRenderState, TarantulaModel<TarantulaRenderState>> {
    private static final Identifier DEFAULT = Erebus.prefix("textures/entity/tarantula.png");
    private final Identifier TURQUOISE = Erebus.prefix("textures/entity/tarantula_turquoise.png");
    private final Identifier YELLOW = Erebus.prefix("textures/entity/tarantula_yellow.png");

    public TarantulaRenderer(EntityRendererProvider.Context context) {
        super(context, new TarantulaModel<>(context.bakeLayer(ModEntityRendering.TARANTULA)), 0.6F);
    }

    @Override
    public void extractRenderState(@NonNull Tarantula entity, @NonNull TarantulaRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.skin = entity.getSkin();
    }

    @Override
    public @NonNull TarantulaRenderState createRenderState() {
        return new TarantulaRenderState();
    }

    @Override
    public @NonNull Identifier getTextureLocation(TarantulaRenderState state) {
        return switch (state.skin) {
            case 1 -> TURQUOISE;
            case 2 -> YELLOW;
            default -> DEFAULT;
        };
    }
}
