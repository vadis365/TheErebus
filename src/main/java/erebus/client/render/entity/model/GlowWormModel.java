package erebus.client.render.entity.model;

import erebus.client.render.entity.renderer.state.GlowWormRenderState;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;
import org.jspecify.annotations.NonNull;

public class GlowWormModel extends EntityModel<GlowWormRenderState> {
    private final ModelPart Head1;
    private final ModelPart LBL1;
    private final ModelPart LML1;
    private final ModelPart LFL1;
    private final ModelPart RFL1;
    private final ModelPart RML1;
    private final ModelPart RBL1;

    public GlowWormModel(ModelPart root) {
        super(root);
        this.Head1 = root.getChild("Head1");


        this.LBL1 = root.getChild("LBL1");
        this.LML1 = root.getChild("LML1");
        this.LFL1 = root.getChild("LFL1");
        this.RFL1 = root.getChild("RFL1");
        this.RML1 = root.getChild("RML1");
        this.RBL1 = root.getChild("RBL1");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition Head1 = root.addOrReplaceChild("Head1", CubeListBuilder.create().texOffs(21, 0).addBox(-2.5F, -1.5F, -4.5F, 5, 4, 5), PartPose.offsetAndRotation(0F, 16F, -11F, 0.1745329F, 0F, 0F));
        Head1.addOrReplaceChild("Head2", CubeListBuilder.create().texOffs(41, 0).addBox(-2F, -1F, -5.5F, 4, 3, 1), PartPose.ZERO);
        Head1.addOrReplaceChild("LMandible", CubeListBuilder.create().texOffs(52, 0).addBox(0.5F, 1F, -8.5F, 1, 1, 3), PartPose.ZERO);
        Head1.addOrReplaceChild("RMandible", CubeListBuilder.create().texOffs(52, 0).addBox(-1.5F, 1F, -8.5F, 1, 1, 3), PartPose.ZERO);
        Head1.addOrReplaceChild("AntL", CubeListBuilder.create().texOffs(43, 80).addBox(4F, 0.5F, -2F, 9, 1, 1), PartPose.rotation(-0.1745329F, 0.8726646F, 0F)); // Adjusted for Head1 rotation
        Head1.addOrReplaceChild("AntR", CubeListBuilder.create().texOffs(43, 80).addBox(-13F, 0.5F, -2F, 9, 1, 1), PartPose.rotation(-0.1745329F, -0.8726646F, 0F)); // Adjusted for Head1 rotation
        Head1.addOrReplaceChild("Eyes", CubeListBuilder.create().texOffs(0, 0).addBox(-3.5F, -1F, -4F, 7, 2, 2), PartPose.ZERO);

        root.addOrReplaceChild("ThxL1", CubeListBuilder.create().texOffs(0, 5).addBox(-0.6F, -3.5F, -3F, 5, 1, 2), PartPose.offsetAndRotation(0F, 16F, -10F, 0.1745329F, -0.0261799F, 0.1745329F));
        root.addOrReplaceChild("ThxR1", CubeListBuilder.create().texOffs(45, 5).addBox(-4.4F, -3.5F, -3F, 5, 1, 2), PartPose.offsetAndRotation(0F, 16F, -10F, 0.1745329F, 0.0261799F, -0.1745329F));
        root.addOrReplaceChild("ThxL2", CubeListBuilder.create().texOffs(7, 10).addBox(-0.7F, -4F, -1F, 7, 6, 5), PartPose.offsetAndRotation(0F, 16F, -10F, 0.1745329F, -0.0261799F, 0.1745329F));
        root.addOrReplaceChild("ThxR2", CubeListBuilder.create().texOffs(32, 10).addBox(-6.3F, -4F, -1F, 7, 6, 5), PartPose.offsetAndRotation(0F, 16F, -10F, 0.1745329F, 0.0261799F, -0.1745329F));
        root.addOrReplaceChild("ThxL3", CubeListBuilder.create().texOffs(13, 22).addBox(-0.7F, -3.5F, 4F, 5, 7, 4), PartPose.offsetAndRotation(0F, 16F, -10F, 0.1745329F, -0.0261799F, 0.1745329F));
        root.addOrReplaceChild("ThxR3", CubeListBuilder.create().texOffs(32, 22).addBox(-4.3F, -3.5F, 4F, 5, 7, 4), PartPose.offsetAndRotation(0F, 16F, -10F, 0.1745329F, 0.0261799F, -0.1745329F));
        root.addOrReplaceChild("ThxL4", CubeListBuilder.create().texOffs(7, 34).addBox(-0.6F, -3F, 8F, 7, 8, 5), PartPose.offsetAndRotation(0F, 16F, -10F, 0.1745329F, -0.0261799F, 0.1745329F));
        root.addOrReplaceChild("ThxR4", CubeListBuilder.create().texOffs(32, 34).addBox(-6.4F, -3F, 8F, 7, 8, 5), PartPose.offsetAndRotation(0F, 16F, -10F, 0.1745329F, 0.0261799F, -0.1745329F));
        root.addOrReplaceChild("ThxL5", CubeListBuilder.create().texOffs(5, 48).addBox(-0.5F, -2.5F, 13F, 8, 9, 5), PartPose.offsetAndRotation(0F, 16F, -10F, 0.1745329F, -0.0261799F, 0.1745329F));
        root.addOrReplaceChild("ThxR5", CubeListBuilder.create().texOffs(32, 48).addBox(-7.5F, -2.5F, 13F, 8, 9, 5), PartPose.offsetAndRotation(0F, 16F, -10F, 0.1745329F, 0.0261799F, -0.1745329F));
        root.addOrReplaceChild("ThxL6", CubeListBuilder.create().texOffs(1, 63).addBox(-0.5F, -2F, 18F, 9, 10, 6), PartPose.offsetAndRotation(0F, 16F, -10F, 0.1745329F, -0.0261799F, 0.1745329F));
        root.addOrReplaceChild("ThxR6", CubeListBuilder.create().texOffs(32, 63).addBox(-8.5F, -2F, 18F, 9, 10, 6), PartPose.offsetAndRotation(0F, 16F, -10F, 0.1745329F, 0.0261799F, -0.1745329F));
        root.addOrReplaceChild("ThxL7", CubeListBuilder.create().texOffs(1, 63).addBox(-1F, -5.5F, 23.5F, 9, 10, 6), PartPose.offsetAndRotation(0F, 16F, -10F, 0F, 0F, 0.1745329F));
        root.addOrReplaceChild("ThxR7", CubeListBuilder.create().texOffs(32, 63).addBox(-8F, -5.5F, 23.5F, 9, 10, 6), PartPose.offsetAndRotation(0F, 16F, -10F, 0F, 0F, -0.1745329F));
        root.addOrReplaceChild("ThxL8", CubeListBuilder.create().texOffs(5, 48).addBox(-1.6F, -10F, 28F, 8, 9, 5), PartPose.offsetAndRotation(0F, 16F, -10F, -0.1745329F, 0.0261799F, 0.1745329F));
        root.addOrReplaceChild("ThxR8", CubeListBuilder.create().texOffs(32, 48).addBox(-6.4F, -10F, 28F, 8, 9, 5), PartPose.offsetAndRotation(0F, 16F, -10F, -0.1745329F, -0.0261799F, -0.1745329F));
        root.addOrReplaceChild("ThxL9", CubeListBuilder.create().texOffs(7, 100).addBox(-1.5F, -9.5F, 33F, 7, 8, 5), PartPose.offsetAndRotation(0F, 16F, -10F, -0.1745329F, 0.0261799F, 0.1745329F));
        root.addOrReplaceChild("ThxR9", CubeListBuilder.create().texOffs(32, 100).addBox(-5.5F, -9.5F, 33F, 7, 8, 5), PartPose.offsetAndRotation(0F, 16F, -10F, -0.1745329F, -0.0261799F, -0.1745329F));
        root.addOrReplaceChild("ThxL10", CubeListBuilder.create().texOffs(13, 83).addBox(-1.5F, -9F, 38F, 5, 7, 4), PartPose.offsetAndRotation(0F, 16F, -10F, -0.1745329F, 0.0261799F, 0.1745329F));
        root.addOrReplaceChild("ThxR10", CubeListBuilder.create().texOffs(32, 83).addBox(-3.5F, -9F, 38F, 5, 7, 4), PartPose.offsetAndRotation(0F, 16F, -10F, -0.1745329F, -0.0261799F, -0.1745329F));
        root.addOrReplaceChild("Thx11", CubeListBuilder.create().texOffs(19, 114).addBox(-3.5F, -7F, 42F, 7, 3, 3), PartPose.offsetAndRotation(0F, 16F, -10F, -0.1745329F, 0F, 0F));

        PartDefinition LBL1 = root.addOrReplaceChild("LBL1", CubeListBuilder.create().texOffs(42, 95).addBox(-1F, -1F, -1F, 7, 2, 2), PartPose.offsetAndRotation(6F, 18F, 6F, 0F, 0F, -0.3490659F));
        LBL1.addOrReplaceChild("LBL2", CubeListBuilder.create().texOffs(0, 88).addBox(5F, 0F, -1F, 2, 4, 2), PartPose.ZERO);
        LBL1.addOrReplaceChild("LBL3", CubeListBuilder.create().texOffs(0, 82).addBox(3.5F, 5.5F, -0.5F, 2, 4, 1), PartPose.rotation(0F, 0F, -0.3490658F));
        LBL1.addOrReplaceChild("LBL4", CubeListBuilder.create().texOffs(7, 82).addBox(2.5F, 9F, -0.5F, 1, 4, 1), PartPose.rotation(0F, 0F, -0.5235987F));

        PartDefinition LML1 = root.addOrReplaceChild("LML1", CubeListBuilder.create().texOffs(0, 95).addBox(-1F, -1F, -1F, 5, 2, 2), PartPose.offsetAndRotation(5F, 17F, -1F, 0F, 0F, -0.3490659F));
        LML1.addOrReplaceChild("LML2", CubeListBuilder.create().texOffs(0, 88).addBox(3F, 0F, -1F, 2, 4, 2), PartPose.ZERO);
        LML1.addOrReplaceChild("LML3", CubeListBuilder.create().texOffs(0, 82).addBox(1.5F, 4.5F, -0.5F, 2, 4, 1), PartPose.rotation(0F, 0F, -0.3490658F));
        LML1.addOrReplaceChild("LML4", CubeListBuilder.create().texOffs(7, 82).addBox(0.5F, 8F, -0.5F, 1, 4, 1), PartPose.rotation(0F, 0F, -0.5235987F));

        PartDefinition LFL1 = root.addOrReplaceChild("LFL1", CubeListBuilder.create().texOffs(0, 95).addBox(0F, -1F, -1F, 4, 2, 2), PartPose.offsetAndRotation(4F, 17F, -8F, 0F, 0F, -0.3490659F));
        LFL1.addOrReplaceChild("LFL2", CubeListBuilder.create().texOffs(0, 88).addBox(3F, 0F, -1F, 2, 4, 2), PartPose.ZERO);
        LFL1.addOrReplaceChild("LFL3", CubeListBuilder.create().texOffs(0, 82).addBox(1.5F, 4.5F, -0.5F, 2, 4, 1), PartPose.rotation(0F, 0F, -0.3490658F));
        LFL1.addOrReplaceChild("LFL4", CubeListBuilder.create().texOffs(7, 82).addBox(0.5F, 8F, -0.5F, 1, 4, 1), PartPose.rotation(0F, 0F, -0.5235987F));

        PartDefinition RFL1 = root.addOrReplaceChild("RFL1", CubeListBuilder.create().texOffs(0, 95).addBox(-4F, -1F, -1F, 4, 2, 2), PartPose.offsetAndRotation(-4F, 17F, -8F, 0F, 0F, 0.3490659F));
        RFL1.addOrReplaceChild("RFL2", CubeListBuilder.create().texOffs(0, 88).addBox(-5F, 0F, -1F, 2, 4, 2), PartPose.ZERO);
        RFL1.addOrReplaceChild("RFL3", CubeListBuilder.create().texOffs(0, 82).addBox(-3.5F, 4.5F, -0.5F, 2, 4, 1), PartPose.rotation(0F, 0F, 0.3490658F));
        RFL1.addOrReplaceChild("RFL4", CubeListBuilder.create().texOffs(7, 82).addBox(-1.5F, 8F, -0.5F, 1, 4, 1), PartPose.rotation(0F, 0F, 0.5235987F));

        PartDefinition RML1 = root.addOrReplaceChild("RML1", CubeListBuilder.create().texOffs(0, 95).addBox(-4F, -1F, -1F, 5, 2, 2), PartPose.offsetAndRotation(-5F, 17F, -1F, 0F, 0F, 0.3490659F));
        RML1.addOrReplaceChild("RML2", CubeListBuilder.create().texOffs(0, 88).addBox(-5F, 0F, -1F, 2, 4, 2), PartPose.ZERO);
        RML1.addOrReplaceChild("RML3", CubeListBuilder.create().texOffs(0, 82).addBox(-3.5F, 4.5F, -0.5F, 2, 4, 1), PartPose.rotation(0F, 0F, 0.3490658F));
        RML1.addOrReplaceChild("RML4", CubeListBuilder.create().texOffs(7, 82).addBox(-1.5F, 8F, -0.5F, 1, 4, 1), PartPose.rotation(0F, 0F, 0.5235987F));

        PartDefinition RBL1 = root.addOrReplaceChild("RBL1", CubeListBuilder.create().texOffs(42, 95).addBox(-6F, -1F, -1F, 7, 2, 2), PartPose.offsetAndRotation(-6F, 18F, 6F, 0F, 0F, 0.3490659F));
        RBL1.addOrReplaceChild("RBL2", CubeListBuilder.create().texOffs(0, 88).addBox(-7F, 0F, -1F, 2, 4, 2), PartPose.ZERO);
        RBL1.addOrReplaceChild("RBL3", CubeListBuilder.create().texOffs(0, 82).addBox(-5.5F, 5.5F, -0.5F, 2, 4, 1), PartPose.rotation(0F, 0F, 0.3490658F));
        RBL1.addOrReplaceChild("RBL4", CubeListBuilder.create().texOffs(7, 82).addBox(-3.5F, 9F, -0.5F, 1, 4, 1), PartPose.rotation(0F, 0F, 0.5235987F));

        return LayerDefinition.create(mesh, 64, 128);
    }

    @Override
    public void setupAnim(@NonNull GlowWormRenderState state) {
        super.setupAnim(state);
        Head1.yRot = state.yRot * Mth.DEG_TO_RAD;
        float left = Mth.cos(state.walkAnimationPos * 2) * 0.7F * state.walkAnimationSpeed;
        float right = Mth.cos(state.walkAnimationPos * 2 + Mth.PI) * 0.7F * state.walkAnimationSpeed;
        LBL1.xRot = LFL1.xRot = RML1.xRot = right;
        LML1.xRot = RBL1.xRot = RFL1.xRot = left;
    }
}
