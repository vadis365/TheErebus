package erebus.client.render.entity.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import erebus.Erebus;
import erebus.client.render.entity.model.BloodSnailModel;
import erebus.client.render.entity.renderer.state.BloodSnailRenderState;
import erebus.entity.BloodSnail;
import erebus.registries.entity.ModEntityRendering;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;

public class BloodSnailRenderer extends MobRenderer<BloodSnail, BloodSnailRenderState, BloodSnailModel> {
    private static final Identifier TEXTURE = Erebus.prefix("textures/entity/blood_snail.png");

    public BloodSnailRenderer(EntityRendererProvider.Context context) {
        super(context, new BloodSnailModel(context.bakeLayer(ModEntityRendering.BLOOD_SNAIL)), 0.25F);
    }

    @Override
    public BloodSnailRenderState createRenderState() {
        return new BloodSnailRenderState();
    }

    @Override
    protected void scale(BloodSnailRenderState state, PoseStack pose) {
        pose.scale(0.5F, 0.5F, 0.5F);
    }

    @Override
    public Identifier getTextureLocation(BloodSnailRenderState state) {
        return TEXTURE;
    }
}
