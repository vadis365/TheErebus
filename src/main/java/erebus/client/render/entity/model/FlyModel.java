package erebus.client.render.entity.model;

import erebus.client.render.entity.renderer.state.FlyRenderState;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import org.jspecify.annotations.NonNull;

public class FlyModel extends EntityModel<FlyRenderState> {
    private final boolean wingsOnly;
    private final ModelPart wing_right;
    private final ModelPart wing_left;

    public FlyModel(ModelPart root) {
        this(root, false);
    }

    public FlyModel(ModelPart root, boolean wingsOnly) {
        super(root);
        this.wingsOnly = wingsOnly;
        this.wing_right = root.getChild("wing_right");
        this.wing_left = root.getChild("wing_left");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();
        partdefinition.addOrReplaceChild("root", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));
        partdefinition.addOrReplaceChild("thorax", CubeListBuilder.create().texOffs(24, 7).addBox(-2.5F, -2.5F, -2.0F, 5.0F, 5.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 19.0F, 0.0F));

        partdefinition.addOrReplaceChild("abdomen", CubeListBuilder.create().texOffs(0, 0).addBox(-3.0F, -3.0F, 2.0F, 6.0F, 6.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 19.0F, 0.0F));

        partdefinition.addOrReplaceChild("right_eye", CubeListBuilder.create().texOffs(24, 0).mirror().addBox(-2.5F, -2.5F, -3.5F, 2.0F, 4.0F, 3.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(0.0F, 19.0F, -2.0F));

        partdefinition.addOrReplaceChild("left_eye", CubeListBuilder.create().texOffs(24, 0).addBox(0.5F, -2.5F, -3.5F, 2.0F, 4.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 19.0F, -2.0F));

        partdefinition.addOrReplaceChild("leg_left_back", CubeListBuilder.create().texOffs(0, 12).addBox(0.0F, 0.0F, 0.0F, 6.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(3.0F, 19.0F, 0.0F, -0.3876F, -0.3613F, 0.8571F));

        partdefinition.addOrReplaceChild("head", CubeListBuilder.create().texOffs(34, 0).addBox(-2.0F, -2.0F, -3.0F, 4.0F, 4.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 19.0F, -2.0F));

        partdefinition.addOrReplaceChild("leg_left_front", CubeListBuilder.create().texOffs(0, 12).addBox(0.0F, 0.0F, -1.0F, 6.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(3.0F, 19.0F, -1.0F, 0.3876F, 0.3613F, 0.8571F));

        partdefinition.addOrReplaceChild("leg_left_mid", CubeListBuilder.create().texOffs(0, 12).addBox(0.0F, 0.0F, -0.5F, 6.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(3.0F, 19.0F, -0.5F, 0.0F, 0.0F, 0.7854F));

        partdefinition.addOrReplaceChild("leg_right_back", CubeListBuilder.create().texOffs(0, 12).addBox(-6.0F, 0.0F, 0.0F, 6.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-3.0F, 19.0F, 0.0F, -0.3876F, 0.3613F, -0.8571F));

        partdefinition.addOrReplaceChild("leg_right_front", CubeListBuilder.create().texOffs(0, 12).addBox(-6.0F, 0.0F, -1.0F, 6.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-3.0F, 19.0F, -1.0F, 0.3876F, -0.3613F, -0.8571F));

        partdefinition.addOrReplaceChild("leg_right_mid", CubeListBuilder.create().texOffs(0, 12).addBox(-6.0F, 0.0F, -0.5F, 6.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-3.0F, 19.0F, -0.5F, 0.0F, 0.0F, -0.7854F));

        partdefinition.addOrReplaceChild("wing_right", CubeListBuilder.create().texOffs(0, 25).addBox(-6.0F, 0.0F, 0.0F, 6.0F, 1.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-1.0F, 16.0F, 0.0F, 0.5236F, -0.1745F, 0.0F));

        partdefinition.addOrReplaceChild("wing_left", CubeListBuilder.create().texOffs(0, 25).mirror().addBox(0.0F, 0.0F, 0.0F, 6.0F, 1.0F, 6.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(1.0F, 16.0F, 0.0F, 0.5236F, 0.1745F, 0.0F));

        return LayerDefinition.create(meshdefinition, 64, 32);
    }

    @Override
    public void setupAnim(@NonNull FlyRenderState state) {
        super.setupAnim(state);
        root.getAllParts().forEach(part -> part.visible = part == root || (wingsOnly == (part == wing_left || part == wing_right)));
        float smoothedTicks = state.prevAnimationTicks + (state.animationTicks - state.prevAnimationTicks) * state.partialTick;
        float flap = (float) (Math.sin(smoothedTicks) * 0.95F);

        if (!state.isHanging) {
            wing_left.xRot = 0.5235988F + flap * 0.2F;
            wing_right.xRot = 0.5235988F - flap * 0.2F;
            wing_left.zRot = 0F + flap * 0.5F;
            wing_right.zRot = 0F - flap * 0.5F;
            wing_left.yRot = 0.5235988F;
            wing_right.yRot = -0.5235988F;
        } else {
            wing_left.xRot = 0.25235988F;
            wing_right.xRot = 0.25235988F;
            wing_left.zRot = 0F;
            wing_right.zRot = 0F;
            wing_left.yRot = -0.1745329F;
            wing_right.yRot = 0.1745329F;
        }
    }
}
