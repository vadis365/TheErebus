package erebus.client.render.entity.model;

import erebus.client.render.entity.renderer.state.BlackWidowRenderState;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;

public class BlackWidowModel extends EntityModel<BlackWidowRenderState> {
    private final ModelPart Head;
    private final ModelPart Lant1;
    private final ModelPart Lant2;
    private final ModelPart Rant2;
    private final ModelPart Rant1;
    private final ModelPart MandibleR;
    private final ModelPart MandibleL;
    private final ModelPart FrontLegLeft;
    private final ModelPart FrontMidLegLeft;
    private final ModelPart BackMidLegLeft;
    private final ModelPart BackLegLeft;
    private final ModelPart FrontLegRight;
    private final ModelPart FrontMidLegRight;
    private final ModelPart BackMidLegRight;
    private final ModelPart BackLegRight;
    private final ModelPart LegFL1Child_3;
    private final ModelPart LegMFL1Child_3;
    private final ModelPart LegMBL1Child_3;
    private final ModelPart LegBL1Child_3;
    private final ModelPart LegFR1Child_3;
    private final ModelPart LegMFR1Child_3;
    private final ModelPart LegMBR1Child_3;
    private final ModelPart LegBR1Child_3;

    public BlackWidowModel(ModelPart root) {
        super(root);
        this.Head = root.getChild("Head");
        this.Lant1 = root.getChild("Lant1");
        this.Lant2 = root.getChild("Lant2");
        this.Rant2 = root.getChild("Rant2");
        this.Rant1 = root.getChild("Rant1");
        this.MandibleR = root.getChild("MandibleR");
        this.MandibleL = root.getChild("MandibleL");

        this.FrontLegLeft = root.getChild("FrontLegLeft");
        this.LegFL1Child_3 = FrontLegLeft.getChild("LegFL1").getChild("LegFL1Child_3");

        this.FrontMidLegLeft = root.getChild("FrontMidLegLeft");
        this.LegMFL1Child_3 = FrontMidLegLeft.getChild("LegMFL1").getChild("LegMFL1Child_3");

        this.BackMidLegLeft = root.getChild("BackMidLegLeft");
        this.LegMBL1Child_3 = BackMidLegLeft.getChild("LegMBL1").getChild("LegMBL1Child_3");

        this.BackLegLeft = root.getChild("BackLegLeft");
        this.LegBL1Child_3 = BackLegLeft.getChild("LegBL1").getChild("LegBL1Child_3");

        this.FrontLegRight = root.getChild("FrontLegRight");
        this.LegFR1Child_3 = FrontLegRight.getChild("LegFR1").getChild("LegFR1Child_3");

        this.FrontMidLegRight = root.getChild("FrontMidLegRight");
        this.LegMFR1Child_3 = FrontMidLegRight.getChild("LegMFR1").getChild("LegMFR1Child_3");

        this.BackMidLegRight = root.getChild("BackMidLegRight");
        this.LegMBR1Child_3 = BackMidLegRight.getChild("LegMBR1").getChild("LegMBR1Child_3");

        this.BackLegRight = root.getChild("BackLegRight");
        this.LegBR1Child_3 = BackLegRight.getChild("LegBR1").getChild("LegBR1Child_3");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();
        partdefinition.addOrReplaceChild("root", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));
        partdefinition.addOrReplaceChild("Ab2", CubeListBuilder.create().texOffs(41, 29).addBox(-4.0F, -4.0F, 0.0F, 8.0F, 8.0F, 12.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 13.0F, 2.0F));

        partdefinition.addOrReplaceChild("Ab1", CubeListBuilder.create().texOffs(82, 11).addBox(-3.0F, -5.0F, 1.0F, 8.0F, 1.0F, 10.0F, new CubeDeformation(0.0F)), PartPose.offset(-1.0F, 13.0F, 2.0F));

        partdefinition.addOrReplaceChild("Ab4", CubeListBuilder.create().texOffs(41, 14).addBox(-6.0F, -3.0F, 2.0F, 12.0F, 6.0F, 8.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 13.0F, 2.0F));

        partdefinition.addOrReplaceChild("Ab3", CubeListBuilder.create().texOffs(82, 23).addBox(-3.0F, -3.0F, -1.0F, 6.0F, 6.0F, 14.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 13.0F, 2.0F));

        partdefinition.addOrReplaceChild("Ab6", CubeListBuilder.create().texOffs(0, 15).addBox(-3.0F, -6.0F, 2.0F, 6.0F, 1.0F, 8.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 13.0F, 2.0F));

        partdefinition.addOrReplaceChild("Ab5", CubeListBuilder.create().texOffs(0, 25).addBox(-5.0F, -4.999F, 1.0F, 10.0F, 8.0F, 10.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 14.0F, 2.0F));

        partdefinition.addOrReplaceChild("Head", CubeListBuilder.create().texOffs(12, 8).addBox(-2.0F, -1.0F, -2.0F, 4.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 15.0F, -8.0F));

        partdefinition.addOrReplaceChild("Lant1", CubeListBuilder.create().texOffs(29, 15).addBox(-2.5F, 0.5F, -4.5F, 1.0F, 1.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 15.0F, -8.0F, 0.0F, 0.349F, 0.0F));

        partdefinition.addOrReplaceChild("Lant2", CubeListBuilder.create().texOffs(29, 15).addBox(-5.0F, 0.5F, -6.5F, 1.0F, 1.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 15.0F, -8.0F, 0.0F, -0.349F, 0.0F));

        partdefinition.addOrReplaceChild("Rant2", CubeListBuilder.create().texOffs(29, 15).addBox(4.0F, 0.5F, -6.5F, 1.0F, 1.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 15.0F, -8.0F, 0.0F, 0.349F, 0.0F));

        partdefinition.addOrReplaceChild("Rant1", CubeListBuilder.create().texOffs(29, 15).addBox(1.5F, 0.5F, -4.5F, 1.0F, 1.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 15.0F, -8.0F, 0.0F, -0.349F, 0.0F));

        partdefinition.addOrReplaceChild("Thorax2", CubeListBuilder.create().texOffs(70, 0).addBox(-2.5F, -3.0F, -8.0F, 5.0F, 2.0F, 8.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 15.0F, 1.0F, 0.1047F, 0.0F, 0.0F));

        partdefinition.addOrReplaceChild("Thorax1", CubeListBuilder.create().texOffs(32, 0).addBox(-4.5F, -2.0F, -9.0F, 9.0F, 4.0F, 9.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 15.0F, 1.0F));

        partdefinition.addOrReplaceChild("MandibleR", CubeListBuilder.create().texOffs(23, 0).addBox(0.5F, -0.5F, -5.0F, 1.0F, 1.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 15.0F, -8.0F, 0.698F, 0.0F, 0.0F));

        partdefinition.addOrReplaceChild("MandibleL", CubeListBuilder.create().texOffs(23, 0).addBox(-1.5F, -0.5F, -5.0F, 1.0F, 1.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 15.0F, -8.0F, 0.698F, 0.0F, 0.0F));

        PartDefinition FrontLegLeft = partdefinition.addOrReplaceChild("FrontLegLeft", CubeListBuilder.create(), PartPose.offsetAndRotation(-4.0F, 15.0F, -7.0F, 0.0F, -0.7418F, 0.0F));

        PartDefinition LegFL1 = FrontLegLeft.addOrReplaceChild("LegFL1", CubeListBuilder.create().texOffs(0, 0).addBox(-6.5F, -1.0F, -1.0F, 8.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.7854F));

        PartDefinition LegFL1Child_3 = LegFL1.addOrReplaceChild("LegFL1Child_3", CubeListBuilder.create().texOffs(0, 0).addBox(-9.0F, -1.0F, -1.0F, 9.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-10.0F, 6.0F, 0.0F, 0.0F, 0.0F, -1.5708F));

        LegFL1Child_3.addOrReplaceChild("LegFL1Child_4", CubeListBuilder.create().texOffs(0, 5).addBox(-6.9F, -0.3F, -0.5F, 7.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-8.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.2618F));

        LegFL1.addOrReplaceChild("LegFL1Child", CubeListBuilder.create().texOffs(0, 8).addBox(-5.95F, -5.5F, -1.5F, 2.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.7854F));

        LegFL1.addOrReplaceChild("LegFL1Child_2", CubeListBuilder.create().texOffs(0, 8).addBox(-11.0F, -7.0F, -1.5F, 2.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.0472F));

        LegFL1.addOrReplaceChild("LegFL1Child_1", CubeListBuilder.create().texOffs(0, 0).addBox(-9.5F, -6.5F, -1.0F, 5.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.0472F));

        PartDefinition FrontMidLegLeft = partdefinition.addOrReplaceChild("FrontMidLegLeft", CubeListBuilder.create(), PartPose.offsetAndRotation(-4.0F, 15.0F, -5.0F, 0.0F, -0.2618F, 0.0F));

        PartDefinition LegMFL1 = FrontMidLegLeft.addOrReplaceChild("LegMFL1", CubeListBuilder.create().texOffs(0, 0).addBox(-6.5F, -1.0F, -1.0F, 8.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.7854F));

        PartDefinition LegMFL1Child_3 = LegMFL1.addOrReplaceChild("LegMFL1Child_3", CubeListBuilder.create().texOffs(0, 0).addBox(-9.0F, -1.0F, -1.0F, 9.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-10.0F, 6.0F, 0.0F, 0.0F, 0.0F, -1.5708F));

        LegMFL1Child_3.addOrReplaceChild("LegMFL1Child_4", CubeListBuilder.create().texOffs(0, 5).addBox(-6.9F, -0.3F, -0.5F, 7.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-8.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.2618F));

        LegMFL1.addOrReplaceChild("LegMFL1Child_1", CubeListBuilder.create().texOffs(0, 0).addBox(-9.5F, -6.5F, -1.0F, 5.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.0472F));

        LegMFL1.addOrReplaceChild("LegMFL1Child_2", CubeListBuilder.create().texOffs(0, 8).addBox(-11.0F, -7.0F, -1.5F, 2.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.0472F));

        LegMFL1.addOrReplaceChild("LegMFL1Child", CubeListBuilder.create().texOffs(0, 8).addBox(-5.95F, -5.5F, -1.5F, 2.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.7854F));

        PartDefinition BackMidLegLeft = partdefinition.addOrReplaceChild("BackMidLegLeft", CubeListBuilder.create(), PartPose.offsetAndRotation(-4.0F, 15.0F, -2.0F, 0.0F, 0.2618F, 0.0F));

        PartDefinition LegMBL1 = BackMidLegLeft.addOrReplaceChild("LegMBL1", CubeListBuilder.create().texOffs(0, 0).addBox(-6.5F, -1.0F, -1.0F, 8.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.7854F));

        LegMBL1.addOrReplaceChild("LegMBL1Child_2", CubeListBuilder.create().texOffs(0, 8).addBox(-11.0F, -7.0F, -1.5F, 2.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.0472F));

        PartDefinition LegMBL1Child_3 = LegMBL1.addOrReplaceChild("LegMBL1Child_3", CubeListBuilder.create().texOffs(0, 0).addBox(-9.0F, -1.0F, -1.0F, 9.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-10.0F, 6.0F, 0.0F, 0.0F, 0.0F, -1.5708F));

        LegMBL1Child_3.addOrReplaceChild("LegMBL1Child_4", CubeListBuilder.create().texOffs(0, 5).addBox(-6.9604F, -0.1368F, -0.5F, 7.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-8.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.2618F));

        LegMBL1.addOrReplaceChild("LegMBL1Child", CubeListBuilder.create().texOffs(0, 8).addBox(-5.95F, -5.5F, -1.5F, 2.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.7854F));

        LegMBL1.addOrReplaceChild("LegMBL1Child_1", CubeListBuilder.create().texOffs(0, 0).addBox(-9.5F, -6.5F, -1.0F, 5.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.0472F));

        PartDefinition BackLegLeft = partdefinition.addOrReplaceChild("BackLegLeft", CubeListBuilder.create(), PartPose.offsetAndRotation(-4.0F, 15.0F, 0.0F, 0.0F, 0.7854F, 0.0F));

        PartDefinition LegBL1 = BackLegLeft.addOrReplaceChild("LegBL1", CubeListBuilder.create().texOffs(0, 0).addBox(-6.5F, -1.0F, -1.0F, 8.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.7854F));

        LegBL1.addOrReplaceChild("LegBL1Child", CubeListBuilder.create().texOffs(0, 8).addBox(-5.95F, -5.5F, -1.5F, 2.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.7854F));

        LegBL1.addOrReplaceChild("LegBL1Child_2", CubeListBuilder.create().texOffs(0, 8).addBox(-11.0F, -7.0F, -1.5F, 2.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.0472F));

        LegBL1.addOrReplaceChild("LegBL1Child_1", CubeListBuilder.create().texOffs(0, 0).addBox(-9.5F, -6.5F, -1.0F, 5.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.0472F));

        PartDefinition LegBL1Child_3 = LegBL1.addOrReplaceChild("LegBL1Child_3", CubeListBuilder.create().texOffs(0, 0).addBox(-9.0F, -1.0F, -1.0F, 9.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-10.0F, 6.0F, 0.0F, 0.0F, 0.0F, -1.5708F));

        LegBL1Child_3.addOrReplaceChild("LegBL1Child_4", CubeListBuilder.create().texOffs(0, 5).addBox(-6.9F, -0.3F, -0.5F, 7.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-8.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.2618F));

        PartDefinition FrontLegRight = partdefinition.addOrReplaceChild("FrontLegRight", CubeListBuilder.create(), PartPose.offsetAndRotation(4.0F, 15.0F, -7.0F, 0.0F, 0.7854F, 0.0F));

        PartDefinition LegFR1 = FrontLegRight.addOrReplaceChild("LegFR1", CubeListBuilder.create().texOffs(0, 0).addBox(-6.5F, -1.0F, -1.0F, 8.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 2.3562F));

        LegFR1.addOrReplaceChild("LegFR1Child_2", CubeListBuilder.create().texOffs(0, 8).addBox(-11.0F, -7.0F, -1.5F, 2.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 3.1416F, -2.0944F));

        LegFR1.addOrReplaceChild("LegFR1Child", CubeListBuilder.create().texOffs(0, 8).addBox(-5.95F, -5.5F, -1.5F, 2.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 3.1416F, -2.3562F));

        PartDefinition LegFR1Child_3 = LegFR1.addOrReplaceChild("LegFR1Child_3", CubeListBuilder.create().texOffs(0, 0).addBox(-9.0F, -1.0F, -1.0F, 9.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-10.0F, -6.0F, 0.0F, 0.0F, 3.1416F, -1.5708F));

        LegFR1Child_3.addOrReplaceChild("LegFR1Child_4", CubeListBuilder.create().texOffs(0, 5).addBox(-6.0F, 0.0F, -0.5F, 7.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-9.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.2618F));

        LegFR1.addOrReplaceChild("LegFR1Child_1", CubeListBuilder.create().texOffs(0, 0).addBox(-9.5F, -6.5F, -1.0F, 5.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 3.1416F, -2.0944F));

        PartDefinition FrontMidLegRight = partdefinition.addOrReplaceChild("FrontMidLegRight", CubeListBuilder.create(), PartPose.offsetAndRotation(4.0F, 15.0F, -5.0F, 0.0F, 0.2618F, 0.0F));

        PartDefinition LegMFR1 = FrontMidLegRight.addOrReplaceChild("LegMFR1", CubeListBuilder.create().texOffs(0, 0).addBox(-6.5F, -1.0F, -1.0F, 8.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 2.3562F));

        LegMFR1.addOrReplaceChild("LegMFR1Child_1", CubeListBuilder.create().texOffs(0, 0).addBox(-9.5F, -6.5F, -1.0F, 5.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 3.1416F, -2.0944F));

        LegMFR1.addOrReplaceChild("LegMFR1Child", CubeListBuilder.create().texOffs(0, 8).addBox(-5.95F, -5.5F, -1.5F, 2.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 3.1416F, -2.3562F));

        PartDefinition LegMFR1Child_3 = LegMFR1.addOrReplaceChild("LegMFR1Child_3", CubeListBuilder.create().texOffs(0, 0).addBox(-9.0F, -1.0F, -1.0F, 9.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-10.0F, -6.0F, 0.0F, 0.0F, 3.1416F, -1.5708F));

        LegMFR1Child_3.addOrReplaceChild("LegMFR1Child_4", CubeListBuilder.create().texOffs(0, 5).addBox(-6.9F, -0.3F, -0.5F, 7.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-8.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.2618F));

        LegMFR1.addOrReplaceChild("LegMFR1Child_2", CubeListBuilder.create().texOffs(0, 8).addBox(-11.0F, -7.0F, -1.5F, 2.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 3.1416F, -2.0944F));

        PartDefinition BackMidLegRight = partdefinition.addOrReplaceChild("BackMidLegRight", CubeListBuilder.create(), PartPose.offsetAndRotation(4.0F, 15.0F, -2.0F, 0.0F, -0.2618F, 0.0F));

        PartDefinition LegMBR1 = BackMidLegRight.addOrReplaceChild("LegMBR1", CubeListBuilder.create().texOffs(0, 0).addBox(-6.5F, -1.0F, -1.0F, 8.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 2.3562F));

        PartDefinition LegMBR1Child_3 = LegMBR1.addOrReplaceChild("LegMBR1Child_3", CubeListBuilder.create().texOffs(0, 0).addBox(-10.0F, -1.0F, -1.0F, 9.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-10.0F, -5.0F, 0.0F, 0.0F, 3.1416F, -1.5708F));

        LegMBR1Child_3.addOrReplaceChild("LegMBR1Child_4", CubeListBuilder.create().texOffs(0, 5).addBox(-7.2F, 0.7F, -0.5F, 7.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-9.0F, -1.0F, 0.0F, 0.0F, 0.0F, -0.2618F));

        LegMBR1.addOrReplaceChild("LegMBR1Child", CubeListBuilder.create().texOffs(0, 8).addBox(-5.95F, -5.5F, -1.5F, 2.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 3.1416F, -2.3562F));

        LegMBR1.addOrReplaceChild("LegMBR1Child_1", CubeListBuilder.create().texOffs(0, 0).addBox(-9.5F, -6.5F, -1.0F, 5.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 3.1416F, -2.0944F));

        LegMBR1.addOrReplaceChild("LegMBR1Child_2", CubeListBuilder.create().texOffs(0, 8).addBox(-11.0F, -7.0F, -1.5F, 2.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 3.1416F, -2.0944F));

        PartDefinition BackLegRight = partdefinition.addOrReplaceChild("BackLegRight", CubeListBuilder.create(), PartPose.offsetAndRotation(4.0F, 15.0F, 0.0F, 0.0F, -0.7418F, 0.0F));

        PartDefinition LegBR1 = BackLegRight.addOrReplaceChild("LegBR1", CubeListBuilder.create().texOffs(0, 0).addBox(-6.5F, -1.0F, -1.0F, 8.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 2.3562F));

        LegBR1.addOrReplaceChild("LegBR1Child_1", CubeListBuilder.create().texOffs(0, 0).addBox(-9.5F, -6.5F, -1.0F, 5.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 3.1416F, -2.0944F));

        LegBR1.addOrReplaceChild("LegBR1Child", CubeListBuilder.create().texOffs(0, 8).addBox(-5.95F, -5.5F, -1.5F, 2.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 3.1416F, -2.3562F));

        PartDefinition LegBR1Child_3 = LegBR1.addOrReplaceChild("LegBR1Child_3", CubeListBuilder.create().texOffs(0, 0).addBox(-9.0F, -1.0F, -1.0F, 9.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-10.0F, -6.0F, 0.0F, 0.0F, 3.1416F, -1.5708F));

        LegBR1Child_3.addOrReplaceChild("LegBR1Child_4", CubeListBuilder.create().texOffs(0, 5).addBox(-6.9F, -0.3F, -0.5F, 7.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-8.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.2618F));

        LegBR1.addOrReplaceChild("LegBR1Child_2", CubeListBuilder.create().texOffs(0, 8).addBox(-11.0F, -7.0F, -1.5F, 2.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 3.1416F, -2.0944F));

        return LayerDefinition.create(meshdefinition, 128, 64);
    }

    @Override
    public void setupAnim(BlackWidowRenderState state) {
        float sizeModifier = 1F / state.size;
        float sin = (float) (Math.sin(state.walkAnimationPos * (0.4F + sizeModifier)) * 0.4F * state.walkAnimationSpeed);
        float cos = (float) (Math.cos(state.walkAnimationPos * (0.4F + sizeModifier)) * 0.4F * state.walkAnimationSpeed);

        Head.yRot = state.yRot / (180F / (float) Math.PI);
        MandibleR.yRot = state.yRot / (180F / (float) Math.PI);
        MandibleL.yRot = state.yRot / (180F / (float) Math.PI);
        Rant1.yRot = state.yRot / (180F / (float) Math.PI) - 0.349F;
        Rant2.yRot = state.yRot / (180F / (float) Math.PI) + 0.349F;
        Lant1.yRot = state.yRot / (180F / (float) Math.PI) + 0.349F;
        Lant2.yRot = state.yRot / (180F / (float) Math.PI) - 0.349F;

        Head.xRot = state.xRot / (180F / (float) Math.PI);
        MandibleR.xRot = state.xRot / (180F / (float) Math.PI) + 0.698F;
        MandibleL.xRot = state.xRot / (180F / (float) Math.PI) + 0.698F;
        Rant1.xRot = state.xRot / (180F / (float) Math.PI);
        Rant2.xRot = state.xRot / (180F / (float) Math.PI);
        Lant1.xRot = state.xRot / (180F / (float) Math.PI);
        Lant2.xRot = state.xRot / (180F / (float) Math.PI);

        BackLegLeft.zRot = 0F + cos;
        LegBL1Child_3.zRot = -1.5708F - cos * 1.25F;

        BackMidLegLeft.zRot = 0F + sin;
        LegMBL1Child_3.zRot = -1.5708F - sin * 1.25F;

        FrontMidLegLeft.zRot = 0F + cos;
        LegMFL1Child_3.zRot = -1.5708F - cos * 1.25F;

        FrontLegLeft.zRot = 0F + sin;
        LegFL1Child_3.zRot = -1.5708F - sin * 1.25F;

        BackLegRight.zRot = 0F + sin;
        LegBR1Child_3.zRot = -1.5708F - sin * 1.25F;

        BackMidLegRight.zRot = 0F + cos;
        LegMBR1Child_3.zRot = -1.5708F - cos * 1.25F;

        FrontMidLegRight.zRot = 0F + sin;
        LegMFR1Child_3.zRot = -1.5708F - sin * 1.25F;

        FrontLegRight.zRot = 0F + cos;
        LegFR1Child_3.zRot = -1.5708F - cos * 1.25F;

        BackLegLeft.yRot = 0.7854F - sin;
        BackMidLegLeft.yRot = 0.2618F + cos;
        FrontMidLegLeft.yRot = -0.2618F - sin;
        FrontLegLeft.yRot = -0.7418F + cos;

        BackLegRight.yRot = -0.7418F + cos;
        BackMidLegRight.yRot = -0.2618F - sin;
        FrontMidLegRight.yRot = 0.2618F + cos;
        FrontLegRight.yRot = 0.7854F - sin;
    }
}
