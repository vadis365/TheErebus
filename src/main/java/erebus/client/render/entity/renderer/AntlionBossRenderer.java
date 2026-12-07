package erebus.client.render.entity.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import erebus.Erebus;
import erebus.client.render.entity.model.AntlionBossModel;
import erebus.client.render.entity.renderer.state.AntlionBossRenderState;
import erebus.entity.AntlionBoss;
import erebus.registries.entity.ModEntityRendering;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.NonNull;

public class AntlionBossRenderer extends MobRenderer<AntlionBoss, AntlionBossRenderState, AntlionBossModel> {
    private static final Identifier TEXTURE = Erebus.prefix("textures/entity/antlion_overlord.png");

    public AntlionBossRenderer(EntityRendererProvider.Context context) {
        super(context, new AntlionBossModel(context.bakeLayer(ModEntityRendering.ANTLION_BOSS)), 3.0F);
    }

    @Override
    public void extractRenderState(@NonNull AntlionBoss entity, @NonNull AntlionBossRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.blam = entity.getBlam();
        state.overlordDeathTicks = entity.getDeathTicks();
    }

    @Override
    protected void scale(AntlionBossRenderState state, PoseStack pose) {
        pose.scale(2, 2, 2);
        if (state.overlordDeathTicks > 0) pose.translate(0, state.overlordDeathTicks * 0.006F, 0);
    }

    @Override
    public @NonNull AntlionBossRenderState createRenderState() {
        return new AntlionBossRenderState();
    }

    @Override
    public @NonNull Identifier getTextureLocation(@NonNull AntlionBossRenderState state) {
        return TEXTURE;
    }
}
