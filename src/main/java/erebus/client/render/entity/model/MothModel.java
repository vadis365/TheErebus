package erebus.client.render.entity.model;

import erebus.client.render.entity.renderer.state.MothRenderState;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;

public class MothModel extends EntityModel<MothRenderState> {
    public ModelPart rightwing;
    public ModelPart leftwing;

    public MothModel(ModelPart root) {
        super(root);
        this.rightwing = root.getChild("rightwing");
        this.leftwing = root.getChild("leftwing");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();
        partdefinition.addOrReplaceChild("root", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));

        partdefinition.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -4.0F, 0.0F, 8.0F, 7.0F, 10.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 7.0F, 0.0F));

        partdefinition.addOrReplaceChild("head", CubeListBuilder.create().texOffs(70, 0).addBox(-3.0F, -3.0F, -5.0F, 6.0F, 5.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 7.0F, 0.0F));

        partdefinition.addOrReplaceChild("rearend", CubeListBuilder.create().texOffs(37, 0).addBox(-3.0F, -3.0F, 0.0F, 6.0F, 6.0F, 10.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 7.0F, 10.0F, 0.0F, 0.0F, 0.7854F));

        partdefinition.addOrReplaceChild("head2", CubeListBuilder.create().texOffs(-4, 18).mirror().addBox(-7.0F, -2.0F, -15.0F, 14.0F, 0.0F, 11.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(0.0F, 7.0F, 0.0F, -0.2603F, 0.0F, 0.0F));

        partdefinition.addOrReplaceChild("rightwing", CubeListBuilder.create().texOffs(-28, 30).addBox(-32.0F, 0.0F, -15.0F, 33.0F, 0.0F, 37.0F, new CubeDeformation(0.0F)), PartPose.offset(-4.0F, 4.0F, 3.0F));

        partdefinition.addOrReplaceChild("leftwing", CubeListBuilder.create().texOffs(-28, 70).addBox(0.0F, 0.0F, -15.0F, 33.0F, 0.0F, 37.0F, new CubeDeformation(0.0F)), PartPose.offset(4.0F, 4.0F, 3.0F));

        return LayerDefinition.create(meshdefinition, 128, 128);
    }

    @Override
    public void setupAnim(MothRenderState state) {
        rightwing.zRot = state.flap;
        leftwing.zRot = -state.flap;
    }
}
