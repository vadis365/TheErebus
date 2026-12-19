package erebus.client.render.block.renderer.stack;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import erebus.Erebus;
import erebus.client.render.block.model.altar.healing.HealingAltarBaseModel;
import erebus.client.render.block.model.altar.healing.HealingAltarMidModel;
import erebus.client.render.block.model.altar.healing.HealingAltarRoseModel;
import erebus.client.render.block.renderer.state.HealingAltarBlockEntityRenderState;
import erebus.registries.client.ModBlockEntityRendering;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.SpriteMapper;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.special.NoDataSpecialModelRenderer;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.sprite.SpriteGetter;
import net.minecraft.client.resources.model.sprite.SpriteId;
import net.minecraft.resources.Identifier;
import org.joml.Vector3fc;
import org.jspecify.annotations.NonNull;

import java.util.function.Consumer;

public final class HealingAltarSpecialRenderer implements NoDataSpecialModelRenderer {
    private final SpriteMapper MAPPER = new SpriteMapper(TextureAtlas.LOCATION_BLOCKS, "altar_healing");
    private final SpriteId material = MAPPER.apply(Erebus.prefix("5"));
    private final HealingAltarBaseModel base;
    private final HealingAltarMidModel mid;
    private final HealingAltarRoseModel rose;
    private final SpriteGetter sprites;

    public HealingAltarSpecialRenderer(BakingContext context) {
        sprites = context.sprites();
        base = new HealingAltarBaseModel(context.entityModelSet().bakeLayer(ModBlockEntityRendering.ALTAR_HEALING_BASE));
        mid = new HealingAltarMidModel(context.entityModelSet().bakeLayer(ModBlockEntityRendering.ALTAR_HEALING_MID));
        rose = new HealingAltarRoseModel(context.entityModelSet().bakeLayer(ModBlockEntityRendering.ALTAR_HEALING_ROSE));
    }

    @Override
    public void submit(@NonNull PoseStack pose, @NonNull SubmitNodeCollector submit, int light, int overlay, boolean hasFoil, int outlineColor) {
        HealingAltarBlockEntityRenderState state = new HealingAltarBlockEntityRenderState();
        state.lightCoords = light;

        pose.pushPose();
        applyItemPose(pose);
        submit(base, state, pose, submit);
        submit(mid, state, pose, submit);
        submit(rose, state, pose, submit);
        pose.popPose();
    }

    private void submit(Model<HealingAltarBlockEntityRenderState> model, HealingAltarBlockEntityRenderState state, PoseStack pose, SubmitNodeCollector submit) {
        submit.submitModel(model, state, pose, material.renderType(RenderTypes::entityCutout), state.lightCoords, OverlayTexture.NO_OVERLAY, -1, sprites.get(material), 0, null);
    }

    private static void applyItemPose(PoseStack pose) {
        pose.translate(0.5F, 0.436F, 0.5F);
        float scale = 0.364F;
        pose.scale(-scale, -scale, scale);
    }

    @Override
    public void getExtents(@NonNull Consumer<Vector3fc> consumer) {
        PoseStack pose = new PoseStack();
        applyItemPose(pose);
        base.setupAnim(new HealingAltarBlockEntityRenderState());
        base.root().getExtentsForGui(pose, consumer);
        mid.setupAnim(new HealingAltarBlockEntityRenderState());
        mid.root().getExtentsForGui(pose, consumer);
        rose.setupAnim(new HealingAltarBlockEntityRenderState());
        rose.root().getExtentsForGui(pose, consumer);
    }

    public record Unbaked(Identifier texture) implements NoDataSpecialModelRenderer.Unbaked {

        public static final MapCodec<Unbaked> MAP_CODEC = RecordCodecBuilder.mapCodec(
                i -> i.group(
                        Identifier.CODEC.fieldOf("texture").forGetter(HealingAltarSpecialRenderer.Unbaked::texture)
                ).apply(i, HealingAltarSpecialRenderer.Unbaked::new)
        );

        @Override
        public @NonNull SpecialModelRenderer<Void> bake(@NonNull BakingContext bakingContext) {
            return new HealingAltarSpecialRenderer(bakingContext);
        }

        @Override
        public @NonNull MapCodec<Unbaked> type() {
            return MAP_CODEC;
        }
    }
}
