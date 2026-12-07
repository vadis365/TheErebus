package erebus.client.render.entity.model;

import erebus.client.render.entity.renderer.state.CicadaRenderState;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import org.jspecify.annotations.NonNull;

public class CicadaModel extends EntityModel<CicadaRenderState> {

    private final ModelPart rightRearWing;
    private final ModelPart leftRearWing;
    private final ModelPart RWingFront;
    private final ModelPart LWingFront;
    public CicadaModel(ModelPart root) {
        super(root);
        rightRearWing = root.getChild("RightRearWing");
        leftRearWing = root.getChild("LeftRearWing");
        this.RWingFront = root.getChild("RWingFront");
        this.LWingFront = root.getChild("LWingFront");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition part = mesh.getRoot();

        part.addOrReplaceChild("LEye", CubeListBuilder.create()
                .texOffs(0, 0)
                .addBox(4.0F, -3.5F, -6.5F, 2, 3, 3, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 19.0F, -7.0F, 0.0F, 0.0F, -0.2617994F));

        part.addOrReplaceChild("REye", CubeListBuilder.create()
                .texOffs(54, 0)
                .addBox(-6.0F, -3.5F, -6.5F, 2, 3, 3, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 19.0F, -7.0F, 0.0F, 0.0F, 0.2617994F));

        part.addOrReplaceChild("HeadL", CubeListBuilder.create()
                .texOffs(11, 0)
                .addBox(2.0F, -3.5F, -7.0F, 2, 4, 4, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 19.0F, -7.0F, 0.0F, 0.0F, -0.2617994F));

        part.addOrReplaceChild("HeadR", CubeListBuilder.create()
                .texOffs(41, 0)
                .addBox(-4.0F, -3.5F, -7.0F, 2, 4, 4, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 19.0F, -7.0F, 0.0F, 0.0F, 0.2617994F));

        part.addOrReplaceChild("HeadFront", CubeListBuilder.create()
                .texOffs(24, 0)
                .addBox(-6.0F, -4.0F, -6.0F, 4, 3, 4, CubeDeformation.NONE), PartPose.offsetAndRotation(0.0F, 19.0F, -7.0F, 0.2617994F, -0.7853982F, -0.2150F));

        part.addOrReplaceChild("HeadMain", CubeListBuilder.create()
                .texOffs(23, 9)
                .addBox(-3.0F, -4.0F, -7.0F, 6, 5, 3, CubeDeformation.NONE), PartPose.offset(0.0F, 19.0F, -7.0F));

        part.addOrReplaceChild("HeadTop", CubeListBuilder.create()
                .texOffs(23, 18)
                .addBox(-3.5F, -5.0F, -3.0F, 7, 1, 3, CubeDeformation.NONE), PartPose.offset(0.0F, 19.0F, -7.0F));

        part.addOrReplaceChild("HeadBack", CubeListBuilder.create()
                .texOffs(20, 23)
                .addBox(-4.5F, -4.0F, -4.0F, 9, 5, 4, CubeDeformation.NONE), PartPose.offset(0.0F, 19.0F, -7.0F));

        part.addOrReplaceChild("ThoraxTop", CubeListBuilder.create()
                .texOffs(20, 33)
                .addBox(-4.0F, -6.0F, 0.0F, 8, 2, 5, CubeDeformation.NONE), PartPose.offset(0.0F, 19.0F, -7.0F));

        part.addOrReplaceChild("AbMain", CubeListBuilder.create()
                .texOffs(10, 41)
                .addBox(-5.0F, -4.0F, 0.0F, 10, 6, 13, CubeDeformation.NONE), PartPose.offset(0.0F, 19.0F, -7.0F));

        part.addOrReplaceChild("AbBack1", CubeListBuilder.create()
                .texOffs(23, 61)
                .addBox(-4.0F, -3.0F, 13.0F, 8, 5, 2, CubeDeformation.NONE), PartPose.offset(0.0F, 19.0F, -7.0F));

        part.addOrReplaceChild("AbBack2", CubeListBuilder.create()
                .texOffs(27, 69)
                .addBox(-2.0F, -2.0F, 15.0F, 4, 4, 2, CubeDeformation.NONE), PartPose.offset(0.0F, 19.0F, -7.0F));

        part.addOrReplaceChild("LBLeg1", CubeListBuilder.create()
                .texOffs(0, 72)
                .addBox(-1.5F, 0.0F, -1.5F, 3, 3, 3, CubeDeformation.NONE), PartPose.offsetAndRotation(5.0F, 19.0F, 0.0F, 0.0F, -0.7853982F, -0.3490659F));

        part.addOrReplaceChild("LBLeg2", CubeListBuilder.create()
                .texOffs(0, 81)
                .addBox(-1.0F, 3.0F, -1.0F, 2, 2, 2, CubeDeformation.NONE), PartPose.offsetAndRotation(5.0F, 19.0F, 0.0F, 0.0F, -0.7853982F, -0.3490659F));

        part.addOrReplaceChild("LBLeg3", CubeListBuilder.create()
                .texOffs(0, 89)
                .addBox(1.0F, 3.0F, -0.5F, 5, 2, 1, CubeDeformation.NONE), PartPose.offsetAndRotation(5.0F, 19.0F, 0.0F, 0.0F, -0.7853982F, -0.3490659F));

        part.addOrReplaceChild("LBLeg4", CubeListBuilder.create()
                .texOffs(0, 99)
                .addBox(5.95F, 3.0F, -0.5F, 1, 5, 1, CubeDeformation.NONE), PartPose.offsetAndRotation(5.0F, 19.0F, 0.0F, 0.0F, -0.7853982F, -0.3490659F));

        part.addOrReplaceChild("RBLeg1", CubeListBuilder.create()
                .texOffs(0, 72)
                .addBox(-1.5F, 0.0F, -1.5F, 3, 3, 3, CubeDeformation.NONE), PartPose.offsetAndRotation(-5.0F, 19.0F, 0.0F, 0.0F, -2.356194F, 0.3490659F));

        part.addOrReplaceChild("RBLeg2", CubeListBuilder.create()
                .texOffs(0, 81)
                .addBox(-1.0F, 3.0F, -1.0F, 2, 2, 2, CubeDeformation.NONE), PartPose.offsetAndRotation(-5.0F, 19.0F, 0.0F, 0.0F, -2.356194F, 0.3490659F));

        part.addOrReplaceChild("RBLeg3", CubeListBuilder.create()
                .texOffs(0, 89)
                .addBox(1.0F, 3.0F, -0.5F, 5, 2, 1, CubeDeformation.NONE), PartPose.offsetAndRotation(-5.0F, 19.0F, 0.0F, 0.0F, -2.356194F, 0.3490659F));

        part.addOrReplaceChild("RBLeg4", CubeListBuilder.create()
                .texOffs(0, 99)
                .addBox(5.95F, 3.0F, -0.5F, 1, 5, 1, CubeDeformation.NONE), PartPose.offsetAndRotation(-5.0F, 19.0F, 0.0F, 0.0F, -2.356194F, 0.3490659F));

        part.addOrReplaceChild("LFLeg1", CubeListBuilder.create()
                .texOffs(0, 72)
                .addBox(-1.5F, 0.0F, -1.5F, 3, 3, 3, CubeDeformation.NONE), PartPose.offsetAndRotation(5.0F, 19.0F, -8.0F, 0.0F, 1.22173F, -0.3490659F));

        part.addOrReplaceChild("LFLeg2", CubeListBuilder.create()
                .texOffs(0, 81)
                .addBox(-1.0F, 3.0F, -1.0F, 2, 2, 2, CubeDeformation.NONE), PartPose.offsetAndRotation(5.0F, 19.0F, -8.0F, 0.0F, 1.22173F, -0.3490659F));

        part.addOrReplaceChild("LFLeg3", CubeListBuilder.create()
                .texOffs(0, 89)
                .addBox(1.0F, 3.0F, -0.5F, 5, 2, 1, CubeDeformation.NONE), PartPose.offsetAndRotation(5.0F, 19.0F, -8.0F, 0.0F, 1.22173F, -0.3490659F));

        part.addOrReplaceChild("LFLeg4", CubeListBuilder.create()
                .texOffs(0, 99)
                .addBox(5.95F, 3.0F, -0.5F, 1, 5, 1, CubeDeformation.NONE), PartPose.offsetAndRotation(5.0F, 19.0F, -8.0F, 0.0F, 1.22173F, -0.3490659F));

        part.addOrReplaceChild("RFLeg1", CubeListBuilder.create()
                .texOffs(0, 72)
                .addBox(-1.5F, 0.0F, -1.5F, 3, 3, 3, CubeDeformation.NONE), PartPose.offsetAndRotation(-5.0F, 19.0F, -8.0F, 0.0F, 1.919862F, 0.3490659F));

        part.addOrReplaceChild("RFLeg2", CubeListBuilder.create()
                .texOffs(0, 81)
                .addBox(-1.0F, 3.0F, -1.0F, 2, 2, 2, CubeDeformation.NONE), PartPose.offsetAndRotation(-5.0F, 19.0F, -8.0F, 0.0F, 1.919862F, 0.3490659F));

        part.addOrReplaceChild("RFLeg3", CubeListBuilder.create()
                .texOffs(0, 89)
                .addBox(1.0F, 3.0F, -0.5F, 5, 2, 1, CubeDeformation.NONE), PartPose.offsetAndRotation(-5.0F, 19.0F, -8.0F, 0.0F, 1.919862F, 0.3490659F));

        part.addOrReplaceChild("RFLeg4", CubeListBuilder.create()
                .texOffs(0, 99)
                .addBox(5.95F, 3.0F, -0.5F, 1, 5, 1, CubeDeformation.NONE), PartPose.offsetAndRotation(-5.0F, 19.0F, -8.0F, 0.0F, 1.919862F, 0.3490659F));

        part.addOrReplaceChild("LMLeg1", CubeListBuilder.create()
                .texOffs(0, 72)
                .addBox(-1.5F, 0.0F, -1.5F, 3, 3, 3, CubeDeformation.NONE), PartPose.offsetAndRotation(5.0F, 19.0F, -4.0F, 0.0F, 0.0F, -0.3490659F));

        part.addOrReplaceChild("LMLeg2", CubeListBuilder.create()
                .texOffs(0, 81)
                .addBox(-1.0F, 3.0F, -1.0F, 2, 2, 2, CubeDeformation.NONE), PartPose.offsetAndRotation(5.0F, 19.0F, -4.0F, 0.0F, 0.0F, -0.3490659F));

        part.addOrReplaceChild("LMLeg3", CubeListBuilder.create()
                .texOffs(0, 89)
                .addBox(1.0F, 3.0F, -0.5F, 5, 2, 1, CubeDeformation.NONE), PartPose.offsetAndRotation(5.0F, 19.0F, -4.0F, 0.0F, 0.0F, -0.3490659F));

        part.addOrReplaceChild("LMLeg4", CubeListBuilder.create()
                .texOffs(0, 99)
                .addBox(5.95F, 3.0F, -0.5F, 1, 5, 1, CubeDeformation.NONE), PartPose.offsetAndRotation(5.0F, 19.0F, -4.0F, 0.0F, 0.0F, -0.3490659F));

        part.addOrReplaceChild("RMLeg1", CubeListBuilder.create()
                .texOffs(0, 72)
                .addBox(-1.5F, 0.0F, -1.5F, 3, 3, 3, CubeDeformation.NONE), PartPose.offsetAndRotation(-5.0F, 19.0F, -4.0F, 0.0F, 3.141593F, 0.3490659F));

        part.addOrReplaceChild("RMLeg2", CubeListBuilder.create()
                .texOffs(0, 81)
                .addBox(-1.0F, 3.0F, -1.0F, 2, 2, 2, CubeDeformation.NONE), PartPose.offsetAndRotation(-5.0F, 19.0F, -4.0F, 0.0F, 3.141593F, 0.3490659F));

        part.addOrReplaceChild("RMLeg3", CubeListBuilder.create()
                .texOffs(0, 89)
                .addBox(1.0F, 3.0F, -0.5F, 5, 2, 1, CubeDeformation.NONE), PartPose.offsetAndRotation(-5.0F, 19.0F, -4.0F, 0.0F, 3.141593F, 0.3490659F));

        part.addOrReplaceChild("RMLeg4", CubeListBuilder.create()
                .texOffs(0, 99)
                .addBox(5.95F, 3.0F, -0.5F, 1, 5, 1, CubeDeformation.NONE), PartPose.offsetAndRotation(-5.0F, 19.0F, -4.0F, 0.0F, 3.141593F, 0.3490659F));

        PartDefinition RWingFront = part.addOrReplaceChild("RWingFront", CubeListBuilder.create()
                .texOffs(13, 95)
                .addBox(-1.0F, -2.0F, -1.0F, 1, 4, 2, CubeDeformation.NONE), PartPose.offsetAndRotation(-4.0F, 14.0F, -6.0F, -0.1745329F, 0.0F, 0.4363323F));

        RWingFront.addOrReplaceChild("RWingTop", CubeListBuilder.create()
                .texOffs(20, 87)
                .addBox(-1.0F, -4.0F, 4.0F, 1, 1, 13, CubeDeformation.NONE), PartPose.ZERO);

        RWingFront.addOrReplaceChild("RWingMain", CubeListBuilder.create()
                .texOffs(16, 102)
                .addBox(-1.0F, -3.0F, 1.0F, 1, 6, 17, CubeDeformation.NONE), PartPose.ZERO);

        RWingFront.addOrReplaceChild("RWingBack", CubeListBuilder.create()
                .texOffs(49, 96)
                .addBox(-1.0F, -2.0F, 18.0F, 1, 4, 1, CubeDeformation.NONE), PartPose.ZERO);

        PartDefinition LWingFront = part.addOrReplaceChild("LWingFront", CubeListBuilder.create()
                .texOffs(13, 95)
                .addBox(0.0F, -2.0F, -1.0F, 1, 4, 2, CubeDeformation.NONE), PartPose.offsetAndRotation(4.0F, 14.0F, -6.0F, -0.1745329F, 0.0F, -0.4363323F));

        LWingFront.addOrReplaceChild("LWingTop", CubeListBuilder.create()
                .texOffs(20, 87)
                .addBox(0.0F, -4.0F, 4.0F, 1, 1, 13, CubeDeformation.NONE), PartPose.ZERO);

        LWingFront.addOrReplaceChild("LWingMain", CubeListBuilder.create()
                .texOffs(16, 102)
                .addBox(0.0F, -3.0F, 1.0F, 1, 6, 17, CubeDeformation.NONE), PartPose.ZERO);

        LWingFront.addOrReplaceChild("LWingBack", CubeListBuilder.create()
                .texOffs(16, 63)
                .addBox(0.0F, -2.0F, 18.0F, 1, 4, 1, CubeDeformation.NONE), PartPose.ZERO);

        part.addOrReplaceChild("RightRearWing", CubeListBuilder.create(),
                        PartPose.offsetAndRotation(0.8F, 6.4F, 1.6F, 0, 0.34906585F, 0).withScale(0.7F))
                .addOrReplaceChild("Wing", RWingFront);
        part.addOrReplaceChild("LeftRearWing", CubeListBuilder.create(),
                        PartPose.offsetAndRotation(-0.8F, 6.4F, 1.6F, 0, -0.34906585F, 0).withScale(0.7F))
                .addOrReplaceChild("Wing", LWingFront);
        return LayerDefinition.create(mesh, 64, 128);
    }

    @Override
    public void setupAnim(@NonNull CicadaRenderState state) {
        super.setupAnim(state);
        RWingFront.xRot = LWingFront.xRot = state.flying ? -1.8F : 0;
        RWingFront.yRot = LWingFront.yRot = 0;
        RWingFront.zRot = state.flying ? 1.8F - state.wingFloat : 0.3F;
        LWingFront.zRot = -RWingFront.zRot;
        rightRearWing.visible = leftRearWing.visible = state.flying;
        rightRearWing.getChild("Wing").loadPose(RWingFront.storePose());
        leftRearWing.getChild("Wing").loadPose(LWingFront.storePose());
    }
}
