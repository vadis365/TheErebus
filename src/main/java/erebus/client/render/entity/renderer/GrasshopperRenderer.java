package erebus.client.render.entity.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import erebus.Erebus;
import erebus.client.render.entity.model.GrasshopperModel;
import erebus.client.render.entity.renderer.state.GrasshopperRenderState;
import erebus.entity.Grasshopper;
import erebus.registries.entity.ModEntityRendering;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import org.jspecify.annotations.NonNull;

public class GrasshopperRenderer extends MobRenderer<Grasshopper, GrasshopperRenderState, GrasshopperModel> {
    private static final Identifier TEXTURE = Erebus.prefix("textures/entity/grasshopper.png");

    public GrasshopperRenderer(EntityRendererProvider.Context context) {
        super(context, new GrasshopperModel(context.bakeLayer(ModEntityRendering.GRASSHOPPER)), 0.5F);
    }

    @Override
    protected void scale(GrasshopperRenderState state, PoseStack pose) {
        float jumpAngle = Mth.sin(state.jump * (float) Math.PI);
        pose.mulPose(Axis.XP.rotation(-jumpAngle * 10.0F * (float) (Math.PI / 180.0)));
    }

    @Override
    public @NonNull GrasshopperRenderState createRenderState() {
        return new GrasshopperRenderState();
    }

    @Override
    public void extractRenderState(@NonNull Grasshopper entity, @NonNull GrasshopperRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.jump = entity.getJumpCompletion(partialTicks);

        float smoothedTicks = entity.prevAnimationTicks + (entity.animationTicks - entity.prevAnimationTicks) * partialTicks;
        state.antSin = Mth.sin(smoothedTicks * 0.25F) * 0.125F;
        state.antCos = Mth.cos(smoothedTicks * 0.25F) * 0.125F;
        state.jumpAngle = Mth.sin(entity.getJumpCompletion(partialTicks) * Mth.PI);
        state.isOnGround = entity.onGround();
    }

    @Override
    public @NonNull Identifier getTextureLocation(@NonNull GrasshopperRenderState state) {
        return TEXTURE;
    }
}
