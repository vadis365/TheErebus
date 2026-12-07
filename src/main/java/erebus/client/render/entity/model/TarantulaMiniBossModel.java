package erebus.client.render.entity.model;

import erebus.client.render.entity.renderer.state.TarantulaMiniBossRenderState;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;
import org.jspecify.annotations.NonNull;

public class TarantulaMiniBossModel extends EntityModel<TarantulaMiniBossRenderState> {
    private final ModelPart Head;
    private final ModelPart Leg1, LegE1, Leg2, LegE2, Leg3, LegE3, Leg4, LegE4;
    private final ModelPart Leg1F, LegEF1, Leg2F, LegEF2, Leg3F, LegEF3, Leg4F, LegEF4;

    public TarantulaMiniBossModel(ModelPart root) {
        super(root);
        this.Head = root.getChild("Head");

        this.Leg1 = root.getChild("Leg1");
        this.LegE1 = Leg1.getChild("LegE1");
        this.Leg2 = root.getChild("Leg2");
        this.LegE2 = Leg2.getChild("LegE2");
        this.Leg3 = root.getChild("Leg3");
        this.LegE3 = Leg3.getChild("LegE3");
        this.Leg4 = root.getChild("Leg4");
        this.LegE4 = Leg4.getChild("LegE4");

        this.Leg1F = root.getChild("Leg1F");
        this.LegEF1 = Leg1F.getChild("LegEF1");
        this.Leg2F = root.getChild("Leg2F");
        this.LegEF2 = Leg2F.getChild("LegEF2");
        this.Leg3F = root.getChild("Leg3F");
        this.LegEF3 = Leg3F.getChild("LegEF3");
        this.Leg4F = root.getChild("Leg4F");
        this.LegEF4 = Leg4F.getChild("LegEF4");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        root.addOrReplaceChild("Body", CubeListBuilder.create().texOffs(63, 6).addBox(-7.0F, -6.0F, -7.0F, 14, 8, 13), PartPose.offset(0.0F, 21.0F, 0.0F));
        root.addOrReplaceChild("RearEnd", CubeListBuilder.create().texOffs(38, 31).addBox(-10.0F, -6.0F, -2.0F, 20, 10, 23), PartPose.offset(0.0F, 19.0F, 8.0F));

        PartDefinition Head = root.addOrReplaceChild("Head", CubeListBuilder.create().texOffs(0, 48).addBox(-5.5F, -3.0F, -2.0F, 11, 6, 3), PartPose.offset(0.0F, 20.0F, -8.0F));
        Head.addOrReplaceChild("Right_Fang", CubeListBuilder.create().texOffs(0, 58).addBox(-1.0F, 0.0F, -2.0F, 2, 4, 2), PartPose.offset(1.0F, -1.0F, -2.0F));
        Head.addOrReplaceChild("Left_Fang", CubeListBuilder.create().texOffs(0, 58).addBox(-1.0F, 0.0F, -2.0F, 2, 4, 2), PartPose.offset(-1.0F, -1.0F, -2.0F));
        Head.addOrReplaceChild("Right_Pincerthing", CubeListBuilder.create().texOffs(10, 57).addBox(-1.0F, -1.0F, -5.0F, 2, 2, 5), PartPose.offset(3.0F, 0.0F, -2.0F));
        Head.addOrReplaceChild("Left_Pincerthing", CubeListBuilder.create().texOffs(10, 57).addBox(-1.0F, -1.0F, -5.0F, 2, 2, 5), PartPose.offset(-3.0F, 0.0F, -2.0F));

        root.addOrReplaceChild("Left_Spinneret", CubeListBuilder.create().texOffs(24, 57).addBox(-1.0F, -1.0F, 0.0F, 2, 2, 5), PartPose.offset(-2.0F, 18.0F, 29.0F));
        root.addOrReplaceChild("Right_Spinneret", CubeListBuilder.create().texOffs(24, 57).addBox(-1.0F, -1.0F, 0.0F, 2, 2, 5), PartPose.offset(2.0F, 18.0F, 29.0F));

        PartDefinition Leg1 = root.addOrReplaceChild("Leg1", CubeListBuilder.create().texOffs(30, 0).addBox(0.0F, -1.0F, -1.0F, 7, 2, 2), PartPose.offset(5.0F, 21.0F, -7.0F));
        Leg1.addOrReplaceChild("LegE1", CubeListBuilder.create().texOffs(0, 0).addBox(0.0F, -1.0F, -1.0F, 13, 2, 2), PartPose.offset(7.0F, 0.0F, 0.0F));

        PartDefinition Leg2 = root.addOrReplaceChild("Leg2", CubeListBuilder.create().texOffs(30, 0).addBox(0.0F, -1.0F, -1.0F, 7, 2, 2), PartPose.offset(7.0F, 21.0F, -3.0F));
        Leg2.addOrReplaceChild("LegE2", CubeListBuilder.create().texOffs(0, 0).addBox(0.0F, -1.0F, -1.0F, 13, 2, 2), PartPose.offset(7.0F, 0.0F, 0.0F));

        PartDefinition Leg3 = root.addOrReplaceChild("Leg3", CubeListBuilder.create().texOffs(30, 0).addBox(0.0F, -1.0F, -1.0F, 7, 2, 2), PartPose.offset(7.0F, 21.0F, 1.0F));
        Leg3.addOrReplaceChild("LegE3", CubeListBuilder.create().texOffs(0, 0).addBox(0.0F, -1.0F, -1.0F, 13, 2, 2), PartPose.offset(7.0F, 0.0F, 0.0F));

        PartDefinition Leg4 = root.addOrReplaceChild("Leg4", CubeListBuilder.create().texOffs(30, 0).addBox(0.0F, -1.0F, -1.0F, 7, 2, 2), PartPose.offset(7.0F, 21.0F, 5.0F));
        Leg4.addOrReplaceChild("LegE4", CubeListBuilder.create().texOffs(0, 0).addBox(0.0F, -1.0F, -1.0F, 13, 2, 2), PartPose.offset(7.0F, 0.0F, 0.0F));

        PartDefinition Leg1F = root.addOrReplaceChild("Leg1F", CubeListBuilder.create().texOffs(30, 4).addBox(-7.0F, -1.0F, -1.0F, 7, 2, 2), PartPose.offset(-5.0F, 21.0F, -7.0F));
        Leg1F.addOrReplaceChild("LegEF1", CubeListBuilder.create().texOffs(0, 4).addBox(-12.0F, -1.0F, -1.0F, 13, 2, 2), PartPose.offset(-8.0F, 0.0F, 0.0F));

        PartDefinition Leg2F = root.addOrReplaceChild("Leg2F", CubeListBuilder.create().texOffs(30, 4).addBox(-7.0F, -1.0F, -1.0F, 7, 2, 2), PartPose.offset(-7.0F, 21.0F, -3.0F));
        Leg2F.addOrReplaceChild("LegEF2", CubeListBuilder.create().texOffs(0, 4).addBox(-13.0F, -1.0F, -1.0F, 13, 2, 2), PartPose.offset(-7.0F, 0.0F, 0.0F));

        PartDefinition Leg3F = root.addOrReplaceChild("Leg3F", CubeListBuilder.create().texOffs(30, 4).addBox(-7.0F, -1.0F, -1.0F, 7, 2, 2), PartPose.offset(-7.0F, 21.0F, 1.0F));
        Leg3F.addOrReplaceChild("LegEF3", CubeListBuilder.create().texOffs(0, 4).addBox(-13.0F, -1.0F, -1.0F, 13, 2, 2), PartPose.offset(-7.0F, 0.0F, 0.0F));

        PartDefinition Leg4F = root.addOrReplaceChild("Leg4F", CubeListBuilder.create().texOffs(30, 4).addBox(-7.0F, -1.0F, -1.0F, 7, 2, 2), PartPose.offset(-7.0F, 21.0F, 5.0F));
        Leg4F.addOrReplaceChild("LegEF4", CubeListBuilder.create().texOffs(0, 4).addBox(-13.0F, -1.0F, -1.0F, 13, 2, 2), PartPose.offset(-7.0F, 0.0F, 0.0F));

        return LayerDefinition.create(mesh, 128, 64);
    }

    @Override
    public void setupAnim(@NonNull TarantulaMiniBossRenderState state) {
        super.setupAnim(state);

        Head.yRot = state.yRot / (180F / (float) Math.PI);
        Head.xRot = state.xRot / (180F / (float) Math.PI);

        // Normal legs
        final float pair1Z = 1.4F;
        final float pair2Z = 1F;
        final float pair3Z = 1.2F;
        final float pair4Z = 1F;
        final float pair1Y = 0.8F;
        final float pair2Y = 0.5F;
        final float pair3Y = 0.3F;
        final float pair4Y = 0.6F;

        // Leg extensions
        final float pairE1Z = 0.3F;
        final float pairE2Z = 1.3F;
        final float pairE3Z = 1.8F;
        final float pairE4Z = 1.2F;
        final float pairE1Y = 1.4F;
        final float pairE2Y = 0.5F;
        final float pairE3Y = 0.3F;
        final float pairE4Y = 0.6F;

        final float legSpeed = 1.1F;

        float varY = Mth.sin(state.walkAnimationPos * legSpeed) * 1.4F * state.walkAnimationSpeed;
        float varZ = Mth.abs(Mth.cos(state.walkAnimationPos * legSpeed)) * 0.8F * state.walkAnimationSpeed;

        float varEY = 0;
        float varEZ = 0;

        Leg1.zRot = -pair1Z + varZ;
        Leg2.zRot = -pair2Z + varZ;
        Leg3.zRot = -pair3Z + varZ;
        Leg4.zRot = -pair4Z + varZ;

        Leg1F.zRot = pair1Z - varZ;
        Leg2F.zRot = pair2Z - varZ;
        Leg3F.zRot = pair3Z - varZ;
        Leg4F.zRot = pair4Z - varZ;

        Leg1.yRot = pair1Y + varY;
        Leg2.yRot = pair2Y - varY;
        Leg3.yRot = -pair3Y + varY;
        Leg4.yRot = -pair4Y - varY;

        Leg1F.yRot = -pair1Y + varY;
        Leg2F.yRot = -pair2Y - varY;
        Leg3F.yRot = pair3Y + varY;
        Leg4F.yRot = pair4Y - varY;

        LegE1.zRot = pairE1Z + varEZ;
        LegE2.zRot = pairE2Z + varEZ;
        LegE3.zRot = pairE3Z + varEZ;
        LegE4.zRot = pairE4Z + varEZ;

        LegEF1.zRot = -pairE1Z + varEZ;
        LegEF2.zRot = -pairE2Z + varEZ;
        LegEF3.zRot = -pairE3Z + varEZ;
        LegEF4.zRot = -pairE4Z + varEZ;

        LegE1.yRot = pairE1Y + varEY;
        LegE2.yRot = pairE2Y + varEY;
        LegE3.yRot = -pairE3Y + varEY;
        LegE4.yRot = -pairE4Y + varEY;

        LegEF1.yRot = -pairE1Y + varEY;
        LegEF2.yRot = -pairE2Y + varEY;
        LegEF3.yRot = pairE3Y + varEY;
        LegEF4.yRot = pairE4Y + varEY;
    }
}
