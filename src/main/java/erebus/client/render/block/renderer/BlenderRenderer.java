package erebus.client.render.block.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import erebus.block.BlenderBlock;
import erebus.block.entity.BlenderBlockEntity;
import erebus.client.render.block.model.BlenderBladeModel;
import erebus.client.render.block.renderer.state.BlenderRenderState;
import erebus.registries.client.ModBlockEntityRendering;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider.Context;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.sprite.SpriteId;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class BlenderRenderer implements BlockEntityRenderer<BlenderBlockEntity, BlenderRenderState> {
    private static final SpriteId BLADE_TEXTURE = Sheets.BLOCKS_MAPPER.apply(Identifier.withDefaultNamespace("iron_block"));
    private static final float MODEL_PIXEL = 1 / 16F;
    private static final float JAR_HALF_WIDTH = 1.25F * MODEL_PIXEL;
    private static final float JAR_BOTTOM = 16.125F * MODEL_PIXEL;
    private static final float JAR_TOP = 19.75F * MODEL_PIXEL;
    private static final int TICKS_PER_REVOLUTION = 8;
    private static final int TICKS_PER_INGREDIENT_ORBIT = 26;
    private static final float PITCHER_MIN = 6.15F * MODEL_PIXEL;
    private static final float PITCHER_MAX = 9.85F * MODEL_PIXEL;
    private static final float MIX_SURFACE = 22.5F * MODEL_PIXEL;

    // Match the jar centers and local rotations in models/block/blender.json, in tank slot order.
    private static final Jar[] JARS = {
            new Jar(11.5F, 14, 40),
            new Jar(14.5F, 10, 70),
            new Jar(14.5F, 5, 105),
            new Jar(11.5F, 1.5F, 142.5F)
    };

    private final BlenderBladeModel blade;
    private final TextureAtlasSprite bladeSprite;
    private final ItemModelResolver itemModels;

    public BlenderRenderer(Context context) {
        blade = new BlenderBladeModel(context.bakeLayer(ModBlockEntityRendering.BLENDER_BLADE));
        bladeSprite = context.sprites().get(BLADE_TEXTURE);
        itemModels = context.itemModelResolver();
    }

    @Override
    public @NonNull BlenderRenderState createRenderState() {
        return new BlenderRenderState();
    }

    @Override
    public @NonNull AABB getRenderBoundingBox(BlenderBlockEntity blockEntity) {
        return new AABB(blockEntity.getBlockPos()).inflate(MODEL_PIXEL, 0, MODEL_PIXEL).expandTowards(0, 1, 0);
    }

    @Override
    public void extractRenderState(@NonNull BlenderBlockEntity blender, @NonNull BlenderRenderState state, float partialTicks,
                                   @NonNull Vec3 cameraPosition, ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(blender, state, partialTicks, cameraPosition, breakProgress);
        state.facingRotation = 180 - blender.getBlockState().getValue(BlenderBlock.FACING).toYRot();
        state.pitcherColor = blender.getPitcherColor();
        state.blending = blender.isBlending();
        state.bladeRotation = 0;
        state.blendPhase = 0;
        state.blendProgress = 0;
        state.ingredients = List.of();
        if (state.blending && blender.getLevel() != null) {
            long gameTime = blender.getLevel().getGameTime();
            state.bladeRotation = (gameTime % TICKS_PER_REVOLUTION + partialTicks) * (360F / TICKS_PER_REVOLUTION);
            state.blendPhase = (gameTime % TICKS_PER_INGREDIENT_ORBIT + partialTicks) * (Mth.TWO_PI / TICKS_PER_INGREDIENT_ORBIT);
            state.blendProgress = blender.getBlendFraction(partialTicks);
            var ingredients = new ArrayList<ItemStackRenderState>(blender.getPitcherIngredients().size());
            for (var ingredient : blender.getPitcherIngredients()) {
                var model = new ItemStackRenderState();
                itemModels.updateForTopItem(model, ingredient, ItemDisplayContext.FIXED, blender.getLevel(), null, ingredients.size());
                ingredients.add(model);
            }
            state.ingredients = ingredients;
        }
        for (int tank = 0; tank < state.fluids.length; tank++) {
            state.fluids[tank] = blender.tanks.getResource(tank).toStack(blender.tanks.getAmountAsInt(tank));
        }
    }

    @Override
    public void submit(BlenderRenderState state, PoseStack pose, @NonNull SubmitNodeCollector collector, @NonNull CameraRenderState camera) {
        pose.pushPose();
        pose.translate(0.5, 0, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(state.facingRotation));
        pose.translate(-0.5, 0, -0.5);
        for (int tank = 0; tank < JARS.length; tank++) {
            var fluid = state.fluids[tank];
            if (fluid.isEmpty()) continue;

            Jar jar = JARS[tank];
            float fill = Math.clamp(fluid.getAmount() / (float) BlenderBlockEntity.TANK_CAPACITY, 0, 1);
            float top = Mth.lerp(fill, JAR_BOTTOM, JAR_TOP);
            top = Math.max(JAR_BOTTOM + MODEL_PIXEL / 8, top);

            pose.pushPose();
            pose.translate(jar.x * MODEL_PIXEL, 0, jar.z * MODEL_PIXEL);
            pose.mulPose(Axis.YP.rotationDegrees(jar.rotation));
            FluidRenderHelper.renderFluid(fluid, pose, collector, -JAR_HALF_WIDTH, JAR_HALF_WIDTH,
                    JAR_BOTTOM, top, -JAR_HALF_WIDTH, JAR_HALF_WIDTH, state.lightCoords);
            pose.popPose();
        }

        if (state.pitcherColor != BlenderBlockEntity.EMPTY_PITCHER) {
            submitPitcher(state, pose, collector);
        }

        pose.translate(0.5, 19 * MODEL_PIXEL, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(state.bladeRotation));
        collector.submitModel(blade, state, pose, BLADE_TEXTURE.renderType(RenderTypes::entityCutout),
                state.lightCoords, OverlayTexture.NO_OVERLAY, -1, bladeSprite, 0, state.breakProgress);
        pose.popPose();
    }

    private void submitPitcher(BlenderRenderState state, PoseStack pose, SubmitNodeCollector collector) {
        float surface = state.blending ? MIX_SURFACE + Mth.sin(state.blendPhase) * 0.009F : MIX_SURFACE;
        FluidRenderHelper.renderTintedWater(state.pitcherColor, pose, collector,
                PITCHER_MIN, PITCHER_MAX, 19.1F * MODEL_PIXEL, surface, PITCHER_MIN, PITCHER_MAX, state.lightCoords);

        int count = state.ingredients.size();
        float breakingDown = Math.clamp((state.blendProgress - 0.6F) / 0.4F, 0, 1);
        float scale = Mth.lerp(breakingDown, 0.16F, 0.06F);
        for (int index = 0; index < count; index++) {
            float angle = state.blendPhase + index * (Mth.TWO_PI / count);
            float y = surface + 0.065F + Mth.sin(angle * 2) * 0.035F - breakingDown * 0.052F;
            pose.pushPose();
            pose.translate(0.5 + Mth.cos(angle) * 0.066F, y, 0.5 + Mth.sin(angle) * 0.066F);
            pose.mulPose(Axis.YP.rotation(angle));
            pose.mulPose(Axis.ZP.rotation(Mth.cos(angle * 2) * 0.4F));
            pose.scale(scale, scale, scale);
            state.ingredients.get(index).submit(pose, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
            pose.popPose();
        }
    }

    private record Jar(float x, float z, float rotation) {
    }
}
