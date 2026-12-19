package erebus.client.render.block.renderer.stack;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import erebus.Erebus;
import erebus.client.render.block.model.altar.repair.RepairAltarAnvilModel;
import erebus.client.render.block.model.altar.repair.RepairAltarBaseModel;
import erebus.client.render.block.model.altar.repair.RepairAltarMidModel;
import erebus.client.render.block.renderer.state.RepairAltarBlockEntityRenderState;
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

public final class RepairAltarSpecialRenderer implements NoDataSpecialModelRenderer {
    private final SpriteMapper MAPPER = new SpriteMapper(TextureAtlas.LOCATION_BLOCKS, "altar_repair");
    private final SpriteId material = MAPPER.apply(Erebus.prefix("5"));
    private final RepairAltarBaseModel base;
    private final RepairAltarMidModel mid;
    private final RepairAltarAnvilModel anvil;
    private final SpriteGetter sprites;

    public RepairAltarSpecialRenderer(BakingContext context) {
        sprites = context.sprites();
        this.base = new RepairAltarBaseModel(context.entityModelSet().bakeLayer(ModBlockEntityRendering.ALTAR_REPAIR_BASE));
        this.mid = new RepairAltarMidModel(context.entityModelSet().bakeLayer(ModBlockEntityRendering.ALTAR_REPAIR_MID));
        this.anvil = new RepairAltarAnvilModel(context.entityModelSet().bakeLayer(ModBlockEntityRendering.ALTAR_REPAIR_ANVIL));
    }

    @Override
    public void submit(@NonNull PoseStack pose, @NonNull SubmitNodeCollector submit, int light, int overlay, boolean hasFoil, int outlineColor) {
        RepairAltarBlockEntityRenderState state = new RepairAltarBlockEntityRenderState();
        state.lightCoords = light;

        pose.pushPose();
        applyItemPose(pose);
        submit(base, state, pose, submit);
        submit(mid, state, pose, submit);
        submit(anvil, state, pose, submit);
        pose.popPose();
    }

    private void submit(Model<RepairAltarBlockEntityRenderState> model, RepairAltarBlockEntityRenderState state, PoseStack pose, SubmitNodeCollector submit) {
        submit.submitModel(model, state, pose, material.renderType(RenderTypes::entityCutout), state.lightCoords, OverlayTexture.NO_OVERLAY, -1, sprites.get(material), 0, null);
    }

    private static void applyItemPose(PoseStack pose) {
        pose.translate(0.5F, 0.594F, 0.5F);
        float scale = 0.432F;
        pose.scale(-scale, -scale, scale);
    }

    @Override
    public void getExtents(@NonNull Consumer<Vector3fc> consumer) {
        PoseStack pose = new PoseStack();
        applyItemPose(pose);
        base.setupAnim(new RepairAltarBlockEntityRenderState());
        base.root().getExtentsForGui(pose, consumer);
        mid.setupAnim(new RepairAltarBlockEntityRenderState());
        mid.root().getExtentsForGui(pose, consumer);
        anvil.setupAnim(new RepairAltarBlockEntityRenderState());
        anvil.root().getExtentsForGui(pose, consumer);
    }

    public record Unbaked(Identifier texture) implements NoDataSpecialModelRenderer.Unbaked {

        public static final MapCodec<RepairAltarSpecialRenderer.Unbaked> MAP_CODEC = RecordCodecBuilder.mapCodec(
                i -> i.group(
                        Identifier.CODEC.fieldOf("texture").forGetter(RepairAltarSpecialRenderer.Unbaked::texture)
                ).apply(i, RepairAltarSpecialRenderer.Unbaked::new)
        );

        @Override
        public @NonNull SpecialModelRenderer<Void> bake(@NonNull BakingContext bakingContext) {
            return new RepairAltarSpecialRenderer(bakingContext);
        }

        @Override
        public @NonNull MapCodec<Unbaked> type() {
            return MAP_CODEC;
        }
    }
}
