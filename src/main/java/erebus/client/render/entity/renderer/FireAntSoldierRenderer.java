package erebus.client.render.entity.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import erebus.Erebus;
import erebus.client.render.entity.model.FireAntSoldierModel;
import erebus.client.render.entity.renderer.state.FireAntSoldierRenderState;
import erebus.entity.FireAntSoldier;
import erebus.registries.entity.ModEntityRendering;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.NonNull;

public class FireAntSoldierRenderer extends ClimbingMobRenderer<FireAntSoldier, FireAntSoldierRenderState, FireAntSoldierModel> {
    private static final Identifier TEXTURE = Erebus.prefix("textures/entity/fire_ant_soldier.png");

    public FireAntSoldierRenderer(EntityRendererProvider.Context context) {
        super(context, new FireAntSoldierModel(context.bakeLayer(ModEntityRendering.FIRE_ANT_SOLDIER)), 0.5F);
    }

    @Override
    public @NonNull FireAntSoldierRenderState createRenderState() {
        return new FireAntSoldierRenderState();
    }

    @Override
    protected void scale(@NonNull FireAntSoldierRenderState state, PoseStack pose) {
        pose.scale(0.75F, 0.75F, 0.75F);
    }

    @Override
    public @NonNull Identifier getTextureLocation(@NonNull FireAntSoldierRenderState state) {
        return TEXTURE;
    }
}
