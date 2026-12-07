package erebus.client.render.entity.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import erebus.Erebus;
import erebus.client.render.entity.model.LavaWebSpiderModel;
import erebus.client.render.entity.renderer.layer.LavaWebSpiderLayer;
import erebus.client.render.entity.renderer.state.LavaWebSpiderRenderState;
import erebus.entity.LavaWebSpider;
import erebus.registries.entity.ModEntityRendering;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.NonNull;

public class LavaWebSpiderRenderer extends ClimbingMobRenderer<LavaWebSpider, LavaWebSpiderRenderState, LavaWebSpiderModel> {
    public static final Identifier TEXTURE = Erebus.prefix("textures/entity/lava_web_spider.png");

    public LavaWebSpiderRenderer(EntityRendererProvider.Context context) {
        super(context, new LavaWebSpiderModel(context.bakeLayer(ModEntityRendering.LAVA_WEB_SPIDER)), 1.8F);
        addLayer(new LavaWebSpiderLayer(this, context.getModelSet()));
    }

    @Override
    public @NonNull LavaWebSpiderRenderState createRenderState() {
        return new LavaWebSpiderRenderState();
    }

    @Override
    public void extractRenderState(@NonNull LavaWebSpider entity, @NonNull LavaWebSpiderRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
    }

    @Override
    protected void scale(@NonNull LavaWebSpiderRenderState state, PoseStack pose) {
        pose.scale(1.8F, 1.8F, 1.8F);
    }

    @Override
    public @NonNull Identifier getTextureLocation(@NonNull LavaWebSpiderRenderState state) {
        return TEXTURE;
    }
}
