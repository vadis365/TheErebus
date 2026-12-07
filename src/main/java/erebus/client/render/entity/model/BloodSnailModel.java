package erebus.client.render.entity.model;

import erebus.client.render.entity.renderer.state.BloodSnailRenderState;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.util.Mth;
import org.jspecify.annotations.NonNull;

public class BloodSnailModel extends EntityModel<BloodSnailRenderState> {
    private final ModelPart leftFeeler;
    private final ModelPart rightFeeler;

    public BloodSnailModel(ModelPart root) {
        super(root);
        leftFeeler = root.getChild("left_feeler");
        rightFeeler = root.getChild("right_feeler");
    }

    public static LayerDefinition createBodyLayer() {
        var mesh = new MeshDefinition();
        var root = mesh.getRoot();
        var shellPose = PartPose.offsetAndRotation(0, 14, 0, 1.710216F, 0, 0);
        var bodyPose = PartPose.offsetAndRotation(0, 18, 0, Mth.HALF_PI, 0, 0);

        root.addOrReplaceChild("main_shell", CubeListBuilder.create().texOffs(0, 40)
                .addBox(-6, -3, -7, 13, 10, 13), shellPose);
        root.addOrReplaceChild("middle_shell", CubeListBuilder.create().texOffs(0, 0)
                .addBox(-4, 7, -5, 10, 6, 10), shellPose);
        root.addOrReplaceChild("shell_tip", CubeListBuilder.create().texOffs(36, 28)
                .addBox(-2, 13, -3, 7, 3, 7), shellPose);
        root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 17)
                .addBox(-3.5F, -8, -4, 7, 17, 6), bodyPose);
        root.addOrReplaceChild("foot", CubeListBuilder.create().texOffs(40, 0)
                .addBox(-5, -11, -6, 10, 25, 2), bodyPose);
        root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 63)
                .addBox(-3, -5, -5, 6, 7, 8), PartPose.offset(0, 18, -5));
        root.addOrReplaceChild("left_feeler", CubeListBuilder.create().texOffs(46, 58)
                .addBox(1, -3, -11, 1, 1, 8), PartPose.offsetAndRotation(0, 18, -5, -0.14F, -0.21F, 0));
        root.addOrReplaceChild("right_feeler", CubeListBuilder.create().texOffs(46, 58)
                .addBox(-2, -3, -11, 1, 1, 8), PartPose.offsetAndRotation(0, 18, -5, -0.14F, 0.21F, 0));
        return LayerDefinition.create(mesh, 64, 128);
    }

    @Override
    public void setupAnim(@NonNull BloodSnailRenderState state) {
        super.setupAnim(state);
        float swing = Mth.cos(state.walkAnimationPos) * state.walkAnimationSpeed * 0.5F;
        leftFeeler.xRot -= swing;
        rightFeeler.xRot += swing;
        leftFeeler.yRot -= swing;
        rightFeeler.yRot += swing;
    }
}
