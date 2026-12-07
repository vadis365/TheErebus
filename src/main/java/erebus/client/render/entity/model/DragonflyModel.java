package erebus.client.render.entity.model;

import erebus.client.render.entity.renderer.state.DragonflyRenderState;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import org.jspecify.annotations.NonNull;

public class DragonflyModel extends EntityModel<DragonflyRenderState> {
    private final boolean wingsOnly;
    private final ModelPart RFWing;
    private final ModelPart RBWing;
    private final ModelPart LFWing;
    private final ModelPart LBWing;

    public DragonflyModel(ModelPart root) {
        this(root, false);
    }

    public DragonflyModel(ModelPart root, boolean wingsOnly) {
        super(root);
        this.wingsOnly = wingsOnly;
        this.RFWing = root.getChild("RFWing");
        this.RBWing = root.getChild("RBWing");
        this.LFWing = root.getChild("LFWing");
        this.LBWing = root.getChild("LBWing");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();
        partdefinition.addOrReplaceChild("root", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));
        partdefinition.addOrReplaceChild("REye", CubeListBuilder.create().texOffs(71, 5).addBox(-1.5F, -2.5F, -3.5F, 3.0F, 1.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 16.0F, -13.0F, 0.0F, 0.0F, -0.7854F));

        partdefinition.addOrReplaceChild("LEye", CubeListBuilder.create().texOffs(45, 5).addBox(-1.5F, -2.5F, -3.5F, 3.0F, 1.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 16.0F, -13.0F, 0.0F, 0.0F, 0.7854F));

        partdefinition.addOrReplaceChild("HeadFront", CubeListBuilder.create().texOffs(62, 0).addBox(-0.5F, -1.5F, -4.5F, 1.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 16.0F, -13.0F));

        partdefinition.addOrReplaceChild("HeadTop", CubeListBuilder.create().texOffs(61, 12).addBox(-0.5F, -2.5F, -3.0F, 1.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 16.0F, -13.0F));

        partdefinition.addOrReplaceChild("HeadMain", CubeListBuilder.create().texOffs(58, 5).addBox(-1.5F, -1.5F, -4.0F, 3.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 16.0F, -13.0F, 0.0F, 0.0F, 0.7854F));

        partdefinition.addOrReplaceChild("Neck", CubeListBuilder.create().texOffs(59, 16).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 2.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 16.0F, -13.0F, 0.0F, 0.0F, 0.7854F));

        partdefinition.addOrReplaceChild("ThoraxFront", CubeListBuilder.create().texOffs(52, 22).addBox(-3.0F, -2.0F, -3.0F, 6.0F, 4.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 15.0F, -10.0F, 0.2618F, 0.0F, 0.0F));

        partdefinition.addOrReplaceChild("ThoraxBottom", CubeListBuilder.create().texOffs(52, 33).addBox(-2.0F, 1.5F, -2.0F, 4.0F, 1.0F, 8.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 15.0F, -10.0F));

        partdefinition.addOrReplaceChild("ThoraxBack", CubeListBuilder.create().texOffs(55, 43).addBox(-2.5F, -2.5F, 2.0F, 5.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 15.0F, -10.0F));

        partdefinition.addOrReplaceChild("RFWing", CubeListBuilder.create().texOffs(80, 29).addBox(-18.0F, 0.0F, -3.0F, 18.0F, 0.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-2.0F, 13.0F, -10.0F, 0.0F, -0.2618F, 0.0F));

        partdefinition.addOrReplaceChild("RBWing", CubeListBuilder.create().texOffs(80, 36).addBox(-18.0F, 0.0F, -3.0F, 18.0F, 0.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-2.0F, 13.0F, -6.0F, 0.0F, 0.2618F, 0.0F));

        partdefinition.addOrReplaceChild("LFWing", CubeListBuilder.create().texOffs(0, 29).addBox(0.0F, 0.0F, -3.0F, 18.0F, 0.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(2.0F, 13.0F, -10.0F, 0.0F, 0.2618F, 0.0F));

        partdefinition.addOrReplaceChild("LBWing", CubeListBuilder.create().texOffs(0, 36).addBox(0.0F, 0.0F, -3.0F, 18.0F, 0.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(2.0F, 13.0F, -6.0F, 0.0F, -0.2618F, 0.0F));

        partdefinition.addOrReplaceChild("Tail1", CubeListBuilder.create().texOffs(57, 52).addBox(-1.5F, -1.5F, 6.0F, 3.0F, 3.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 15.0F, -10.0F));

        partdefinition.addOrReplaceChild("Tail2", CubeListBuilder.create().texOffs(61, 60).addBox(-1.0F, -1.0F, 10.0F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 15.0F, -10.0F));

        partdefinition.addOrReplaceChild("Tail3", CubeListBuilder.create().texOffs(57, 64).addBox(-1.5F, -1.5F, 11.0F, 3.0F, 3.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 15.0F, -10.0F));

        partdefinition.addOrReplaceChild("Tail4", CubeListBuilder.create().texOffs(62, 72).addBox(-0.5F, -0.5F, 15.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 15.0F, -10.0F));

        partdefinition.addOrReplaceChild("Tail5", CubeListBuilder.create().texOffs(58, 75).addBox(-1.0F, -1.0F, 15.5F, 2.0F, 2.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 15.0F, -10.0F));

        partdefinition.addOrReplaceChild("Tail6", CubeListBuilder.create().texOffs(62, 82).addBox(-0.5F, -0.5F, 19.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 15.0F, -10.0F));

        partdefinition.addOrReplaceChild("Tail7", CubeListBuilder.create().texOffs(58, 85).addBox(-1.0F, -1.0F, 20.0F, 2.0F, 2.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 15.0F, -10.0F));

        partdefinition.addOrReplaceChild("Tail8", CubeListBuilder.create().texOffs(61, 92).addBox(-0.5F, -0.5F, 24.0F, 1.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 15.0F, -10.0F));

        partdefinition.addOrReplaceChild("Tail9R", CubeListBuilder.create().texOffs(68, 92).addBox(-1.5F, -0.5F, 25.5F, 1.0F, 1.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 15.0F, -10.0F));

        partdefinition.addOrReplaceChild("Tail9L", CubeListBuilder.create().texOffs(52, 92).addBox(0.5F, -0.5F, 25.5F, 1.0F, 1.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 15.0F, -10.0F));

        partdefinition.addOrReplaceChild("RFLeg1", CubeListBuilder.create().texOffs(80, 18).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-2.0F, 17.0F, -13.0F, 0.2618F, 0.0F, 0.0F));

        partdefinition.addOrReplaceChild("RFLeg2", CubeListBuilder.create().texOffs(80, 23).addBox(-0.5F, 2.4F, 1.0F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-2.0F, 17.0F, -13.0F, -0.2618F, 0.0F, 0.0F));

        partdefinition.addOrReplaceChild("RMLeg1", CubeListBuilder.create().texOffs(80, 43).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-3.0F, 17.0F, -11.0F, 1.0472F, 0.0F, 0.0F));

        partdefinition.addOrReplaceChild("RMLeg2", CubeListBuilder.create().texOffs(80, 49).addBox(-0.5F, 0.5F, 3.0F, 1.0F, 5.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-3.0F, 17.0F, -11.0F, -0.5236F, 0.0F, 0.0F));

        partdefinition.addOrReplaceChild("RBLeg1", CubeListBuilder.create().texOffs(80, 58).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 5.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-3.0F, 16.0F, -9.0F, 1.0472F, 0.0F, 0.0F));

        partdefinition.addOrReplaceChild("RBLeg2", CubeListBuilder.create().texOffs(80, 65).addBox(-0.5F, 0.5F, 4.0F, 1.0F, 6.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-3.0F, 16.0F, -9.0F, -0.5236F, 0.0F, 0.0F));

        partdefinition.addOrReplaceChild("LFLeg1", CubeListBuilder.create().texOffs(44, 18).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(2.0F, 17.0F, -13.0F, 0.2618F, 0.0F, 0.0F));

        partdefinition.addOrReplaceChild("LFLeg2", CubeListBuilder.create().texOffs(44, 23).addBox(-0.5F, 2.4F, 1.0F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(2.0F, 17.0F, -13.0F, -0.2618F, 0.0F, 0.0F));

        partdefinition.addOrReplaceChild("LMLeg1", CubeListBuilder.create().texOffs(44, 43).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(3.0F, 17.0F, -11.0F, 1.0472F, 0.0F, 0.0F));

        partdefinition.addOrReplaceChild("LMLeg2", CubeListBuilder.create().texOffs(44, 49).addBox(-0.5F, 0.5F, 3.0F, 1.0F, 5.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(3.0F, 17.0F, -11.0F, -0.5236F, 0.0F, 0.0F));

        partdefinition.addOrReplaceChild("LBLeg1", CubeListBuilder.create().texOffs(44, 58).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 5.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(3.0F, 16.0F, -9.0F, 1.0472F, 0.0F, 0.0F));

        partdefinition.addOrReplaceChild("LBLeg2", CubeListBuilder.create().texOffs(44, 65).addBox(-0.5F, 0.5F, 4.0F, 1.0F, 6.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(3.0F, 16.0F, -9.0F, -0.5236F, 0.0F, 0.0F));

        return LayerDefinition.create(meshdefinition, 128, 128);
    }

    @Override
    public void setupAnim(@NonNull DragonflyRenderState state) {
        super.setupAnim(state);
        root.getAllParts().forEach(part -> {
            boolean wing = part == RFWing || part == LFWing || part == RBWing || part == LBWing;
            part.visible = part == root || (wingsOnly == wing);
        });
        RFWing.zRot = state.flapFront;
        LFWing.zRot = -state.flapFront;
        RBWing.zRot = state.flapBack;
        LBWing.zRot = -state.flapBack;
    }
}
