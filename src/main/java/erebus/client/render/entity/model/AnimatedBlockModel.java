package erebus.client.render.entity.model;

import erebus.client.render.entity.renderer.state.AnimatedBlockRenderState;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import org.jspecify.annotations.NonNull;

public class AnimatedBlockModel extends EntityModel<AnimatedBlockRenderState> {
    public ModelPart LBL1;
    public ModelPart LBL2;
    public ModelPart LBL3;
    public ModelPart LBL4;
    public ModelPart LML1;
    public ModelPart LML2;
    public ModelPart LML3;
    public ModelPart LML4;
    public ModelPart LFL1;
    public ModelPart LFL2;
    public ModelPart LFL3;
    public ModelPart LFL4;
    public ModelPart RBL1;
    public ModelPart RBL2;
    public ModelPart RBL3;
    public ModelPart RBL4;
    public ModelPart RML1;
    public ModelPart RML2;
    public ModelPart RML3;
    public ModelPart RML4;
    public ModelPart RFL1;
    public ModelPart RFL2;
    public ModelPart RFL3;
    public ModelPart RFL4;

    public AnimatedBlockModel(ModelPart root) {
        super(root);
        LBL1 = root.getChild("root").getChild("LBL1");
        LBL2 = root.getChild("root").getChild("LBL2");
        LBL3 = root.getChild("root").getChild("LBL3");
        LBL4 = root.getChild("root").getChild("LBL4");
        LML1 = root.getChild("root").getChild("LML1");
        LML2 = root.getChild("root").getChild("LML2");
        LML3 = root.getChild("root").getChild("LML3");
        LML4 = root.getChild("root").getChild("LML4");
        LFL1 = root.getChild("root").getChild("LFL1");
        LFL2 = root.getChild("root").getChild("LFL2");
        LFL3 = root.getChild("root").getChild("LFL3");
        LFL4 = root.getChild("root").getChild("LFL4");
        RBL1 = root.getChild("root").getChild("RBL1");
        RBL2 = root.getChild("root").getChild("RBL2");
        RBL3 = root.getChild("root").getChild("RBL3");
        RBL4 = root.getChild("root").getChild("RBL4");
        RML1 = root.getChild("root").getChild("RML1");
        RML2 = root.getChild("root").getChild("RML2");
        RML3 = root.getChild("root").getChild("RML3");
        RML4 = root.getChild("root").getChild("RML4");
        RFL1 = root.getChild("root").getChild("RFL1");
        RFL2 = root.getChild("root").getChild("RFL2");
        RFL3 = root.getChild("root").getChild("RFL3");
        RFL4 = root.getChild("root").getChild("RFL4");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();
        PartDefinition root = partdefinition.addOrReplaceChild("root", CubeListBuilder.create(),
                PartPose.offset(0.0F, 0.0F, 0.0F));

        root.addOrReplaceChild("LBL1",
                CubeListBuilder.create().texOffs(0, 0).addBox(1F, -1F, -1.5F, 5.0F, 3.0F, 3.0F,
                        new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(6F, 18F, 6F, 0F, -0.3490659F, -0.3490659F));

        root.addOrReplaceChild("LBL2",
                CubeListBuilder.create().texOffs(0, 0).addBox(5F, 0F, -1F, 2.0F, 4.0F, 2.0F,
                        new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(6F, 18F, 6F, 0F, -0.3490659F, -0.3490659F));

        root.addOrReplaceChild("LBL3",
                CubeListBuilder.create().texOffs(0, 0).addBox(3.5F, 5.5F, -0.5F, 2.0F, 4.0F, 1F,
                        new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(6F, 18F, 6F, 0F, -0.3490659F, -0.6981317F));

        root.addOrReplaceChild("LBL4",
                CubeListBuilder.create().texOffs(0, 0).addBox(2.5F, 9F, -0.5F, 1.0F, 4.0F, 1.0F,
                        new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(6F, 18F, 6F, 0F, -0.3490659F, -0.8726646F));

        root
                .addOrReplaceChild("LML1",
                        CubeListBuilder.create().texOffs(0, 0).addBox(-1F, -1F, -1.5F, 5.0F, 3.0F, 3.0F,
                                new CubeDeformation(0.0F)),
                        PartPose.offsetAndRotation(8F, 17F, 0F, 0F, 0F, -0.3490659F));

        root.addOrReplaceChild("LML2",
                CubeListBuilder.create().texOffs(0, 0).addBox(3F, 0F, -1F, 2F, 4F, 2F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(8F, 17F, 0F, 0F, 0F, -0.3490659F));

        root
                .addOrReplaceChild("LML3",
                        CubeListBuilder.create().texOffs(0, 0).addBox(1.5F, 4.5F, -0.5F, 2F, 4F, 1F,
                                new CubeDeformation(0.0F)),
                        PartPose.offsetAndRotation(8F, 17F, 0F, 0F, 0F, -0.6981317F));

        root.addOrReplaceChild("LML4",
                CubeListBuilder.create().texOffs(0, 0).addBox(0.5F, 8F, -0.5F, 1F, 4F, 1F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(8F, 17F, 0F, 0F, 0F, -0.8726646F));

        root.addOrReplaceChild("LFL1",
                CubeListBuilder.create().texOffs(0, 0).addBox(-1F, -1F, -1.5F, 5F, 3F, 3F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(8F, 17F, -6F, 0F, 0.3490659F, -0.3490659F));

        root.addOrReplaceChild("LFL2",
                CubeListBuilder.create().texOffs(0, 0).addBox(3F, 0F, -1F, 2F, 4F, 2F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(8F, 17F, -6F, 0F, 0.3490659F, -0.3490659F));

        root.addOrReplaceChild("LFL3",
                CubeListBuilder.create().texOffs(0, 0).addBox(1.5F, 4.5F, -0.5F, 2F, 4F, 1F,
                        new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(8F, 17F, -6F, 0F, 0.3490659F, -0.6981317F));

        root.addOrReplaceChild("LFL4",
                CubeListBuilder.create().texOffs(0, 0).addBox(0.5F, 8F, -0.5F, 1F, 4F, 1F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(8F, 17F, -6F, 0F, 0.3490659F, -0.8726646F));

        root.addOrReplaceChild("RBL1",
                CubeListBuilder.create().texOffs(0, 0).addBox(-6F, -1F, -1.5F, 5F, 3F, 3F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(-6F, 18F, 6F, 0F, 0.3490659F, 0.3490659F));

        root.addOrReplaceChild("RBL2",
                CubeListBuilder.create().texOffs(0, 0).addBox(-7F, 0F, -1F, 2F, 4F, 2F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(-6F, 18F, 6F, 0F, 0.3490659F, 0.3490659F));

        root.addOrReplaceChild("RBL3",
                CubeListBuilder.create().texOffs(0, 0).addBox(-5.5F, 5.5F, -0.5F, 2F, 4F, 1F,
                        new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(-6F, 18F, 6F, 0F, 0.3490659F, 0.6981317F));

        root.addOrReplaceChild("RBL4",
                CubeListBuilder.create().texOffs(0, 0).addBox(-3.5F, 9F, -0.5F, 1F, 4F, 1F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(-6F, 18F, 6F, 0F, 0.3490659F, 0.8726646F));

        root.addOrReplaceChild("RML1",
                CubeListBuilder.create().texOffs(0, 0).addBox(-4F, -1F, -1.5F, 5F, 3F, 3F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(-8F, 17F, 0F, 0F, 0F, 0.3490659F));

        root.addOrReplaceChild("RML2",
                CubeListBuilder.create().texOffs(0, 0).addBox(-5F, 0F, -1F, 2F, 4F, 2F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(-8F, 17F, 0F, 0F, 0F, 0.3490659F));

        root
                .addOrReplaceChild("RML3",
                        CubeListBuilder.create().texOffs(0, 0).addBox(-3.5F, 4.5F, -0.5F, 2F, 4F, 1F,
                                new CubeDeformation(0.0F)),
                        PartPose.offsetAndRotation(-8F, 17F, 0F, 0F, 0F, 0.6981317F));

        root.addOrReplaceChild("RML4",
                CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, 8F, -0.5F, 1F, 4F, 1F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(-8F, 17F, 0F, 0F, 0F, 0.8726646F));

        root.addOrReplaceChild("RFL1",
                CubeListBuilder.create().texOffs(0, 0).addBox(-4F, -1F, -1.5F, 5F, 3F, 3F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(-8F, 17F, -6F, 0F, -0.3490659F, 0.3490659F));

        root.addOrReplaceChild("RFL2",
                CubeListBuilder.create().texOffs(0, 0).addBox(-5F, 0F, -1F, 2F, 4F, 2F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(-8F, 17F, -6F, 0F, -0.3490659F, 0.3490659F));

        root.addOrReplaceChild("RFL3",
                CubeListBuilder.create().texOffs(0, 0).addBox(-3.5F, 4.5F, -0.5F, 2F, 4F, 1F,
                        new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(-8F, 17F, -6F, 0F, -0.3490659F, 0.6981317F));

        root.addOrReplaceChild("RFL4",
                CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, 8F, -0.5F, 1F, 4F, 1F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(-8F, 17F, -6F, 0F, -0.3490659F, 0.8726646F));

        return LayerDefinition.create(meshdefinition, 16, 16);
    }

    @Override
    public void setupAnim(@NonNull AnimatedBlockRenderState state) {
        super.setupAnim(state);
        LBL1.xRot = (float) (Math.cos(state.walkAnimationPos * 2.0F + (float) Math.PI) * 0.7F * state.walkAnimationSpeed + 0.25F);
        LBL2.xRot = (float) (Math.cos(state.walkAnimationPos * 2.0F + (float) Math.PI) * 0.7F * state.walkAnimationSpeed + 0.25F);
        LBL3.xRot = (float) (Math.cos(state.walkAnimationPos * 2.0F + (float) Math.PI) * 0.7F * state.walkAnimationSpeed + 0.3F);
        LBL4.xRot = (float) (Math.cos(state.walkAnimationPos * 2.0F + (float) Math.PI) * 0.7F * state.walkAnimationSpeed + 0.334F);
        LML1.xRot = (float) (Math.cos(state.walkAnimationPos * 2.0F) * 0.7F * state.walkAnimationSpeed);
        LML2.xRot = (float) (Math.cos(state.walkAnimationPos * 2.0F) * 0.7F * state.walkAnimationSpeed);
        LML3.xRot = (float) (Math.cos(state.walkAnimationPos * 2.0F) * 0.7F * state.walkAnimationSpeed);
        LML4.xRot = (float) (Math.cos(state.walkAnimationPos * 2.0F) * 0.7F * state.walkAnimationSpeed);
        LFL1.xRot = (float) (Math.cos(state.walkAnimationPos * 2.0F + (float) Math.PI) * 0.7F * state.walkAnimationSpeed - 0.25F);
        LFL2.xRot = (float) (Math.cos(state.walkAnimationPos * 2.0F + (float) Math.PI) * 0.7F * state.walkAnimationSpeed - 0.25F);
        LFL3.xRot = (float) (Math.cos(state.walkAnimationPos * 2.0F + (float) Math.PI) * 0.7F * state.walkAnimationSpeed - 0.3F);
        LFL4.xRot = (float) (Math.cos(state.walkAnimationPos * 2.0F + (float) Math.PI) * 0.7F * state.walkAnimationSpeed - 0.334F);
        RBL1.xRot = (float) (Math.cos(state.walkAnimationPos * 2.0F) * 0.7F * state.walkAnimationSpeed + 0.25F);
        RBL2.xRot = (float) (Math.cos(state.walkAnimationPos * 2.0F) * 0.7F * state.walkAnimationSpeed + 0.25F);
        RBL3.xRot = (float) (Math.cos(state.walkAnimationPos * 2.0F) * 0.7F * state.walkAnimationSpeed + 0.3F);
        RBL4.xRot = (float) (Math.cos(state.walkAnimationPos * 2.0F) * 0.7F * state.walkAnimationSpeed + 0.334F);
        RML1.xRot = (float) (Math.cos(state.walkAnimationPos * 2.0F + (float) Math.PI) * 0.7F * state.walkAnimationSpeed);
        RML2.xRot = (float) (Math.cos(state.walkAnimationPos * 2.0F + (float) Math.PI) * 0.7F * state.walkAnimationSpeed);
        RML3.xRot = (float) (Math.cos(state.walkAnimationPos * 2.0F + (float) Math.PI) * 0.7F * state.walkAnimationSpeed);
        RML4.xRot = (float) (Math.cos(state.walkAnimationPos * 2.0F + (float) Math.PI) * 0.7F * state.walkAnimationSpeed);
        RFL1.xRot = (float) (Math.cos(state.walkAnimationPos * 2.0F) * 0.7F * state.walkAnimationSpeed - 0.25F);
        RFL2.xRot = (float) (Math.cos(state.walkAnimationPos * 2.0F) * 0.7F * state.walkAnimationSpeed - 0.25F);
        RFL3.xRot = (float) (Math.cos(state.walkAnimationPos * 2.0F) * 0.7F * state.walkAnimationSpeed - 0.3F);
        RFL4.xRot = (float) (Math.cos(state.walkAnimationPos * 2.0F) * 0.7F * state.walkAnimationSpeed - 0.334F);
    }
}
