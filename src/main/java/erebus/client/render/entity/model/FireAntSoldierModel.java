package erebus.client.render.entity.model;

import erebus.client.render.entity.renderer.state.FireAntSoldierRenderState;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;
import org.jspecify.annotations.NonNull;

public class FireAntSoldierModel extends EntityModel<FireAntSoldierRenderState> {
    private final ModelPart HeadA, RMandibleA, LMandibleA;
    private final ModelPart LBLA;
    private final ModelPart LMLA;
    private final ModelPart LFLA;
    private final ModelPart RFLA;
    private final ModelPart RMLA;
    private final ModelPart RBLA;
    public FireAntSoldierModel(ModelPart root) {
        super(root);
        this.HeadA = root.getChild("HeadA");
        this.RMandibleA = HeadA.getChild("RMandibleA");
        this.LMandibleA = HeadA.getChild("LMandibleA");
        this.LBLA = root.getChild("LBLA");
        this.LMLA = root.getChild("LMLA");
        this.LFLA = root.getChild("LFLA");
        this.RFLA = root.getChild("RFLA");
        this.RMLA = root.getChild("RMLA");
        this.RBLA = root.getChild("RBLA");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        root.addOrReplaceChild("Thx", CubeListBuilder.create().texOffs(14, 13).addBox(-3.5F, -3.5F, 0F, 7, 7, 9), PartPose.offset(0F, 17F, 0F));
        root.addOrReplaceChild("ThxTop", CubeListBuilder.create().texOffs(21, 30).addBox(-2.5F, -4.5F, 1F, 5, 1, 7), PartPose.offset(0F, 17F, 0F));
        root.addOrReplaceChild("ThxS", CubeListBuilder.create().texOffs(15, 39).addBox(-4.5F, -2.5F, 1F, 9, 5, 7), PartPose.offset(0F, 17F, 0F));
        root.addOrReplaceChild("ThxToAb", CubeListBuilder.create().texOffs(27, 52).addBox(-1.5F, -1.5F, 0F, 3, 3, 1), PartPose.offset(0F, 17F, 9F));
        root.addOrReplaceChild("Ab", CubeListBuilder.create().texOffs(9, 100).addBox(-5.5F, -4.5F, 0F, 11, 9, 12), PartPose.offset(0F, 17F, 11F));
        root.addOrReplaceChild("AbF", CubeListBuilder.create().texOffs(23, 57).addBox(-3.5F, -3.5F, -1F, 7, 7, 1), PartPose.offset(0F, 17F, 11F));
        root.addOrReplaceChild("AbSide", CubeListBuilder.create().texOffs(10, 66).addBox(-6.5F, -2.5F, 2F, 13, 5, 8), PartPose.offset(0F, 17F, 11F));
        root.addOrReplaceChild("AbTop", CubeListBuilder.create().texOffs(15, 80).addBox(-4F, -5.5F, 2F, 8, 11, 8), PartPose.offset(0F, 17F, 11F));
        root.addOrReplaceChild("AbBack", CubeListBuilder.create().texOffs(22, 122).addBox(-3.5F, -2.5F, 12F, 7, 5, 1), PartPose.offset(0F, 17F, 11F));
        root.addOrReplaceChild("Neck", CubeListBuilder.create().texOffs(0, 12).addBox(-1.5F, -1.5F, 0F, 3, 3, 3), PartPose.offset(0F, 17F, -3F));

        PartDefinition HeadA = root.addOrReplaceChild("HeadA", CubeListBuilder.create().texOffs(0, 0).addBox(-4F, -0.5F, -4F, 8, 6, 6), PartPose.offsetAndRotation(0F, 16F, -1F, -1.0F, 0F, 0F));
        HeadA.addOrReplaceChild("HeadB", CubeListBuilder.create().texOffs(35, 0).addBox(-5F, -1.5F, -3F, 10, 8, 4), PartPose.ZERO);
        HeadA.addOrReplaceChild("RMandibleA", CubeListBuilder.create().texOffs(0, 44).addBox(-4F, 6F, -2F, 1, 3, 1), PartPose.ZERO);
        HeadA.addOrReplaceChild("RMandibleB", CubeListBuilder.create().texOffs(0, 36).addBox(-3F, 5.5F, -2F, 2, 6, 1).mirror(), PartPose.ZERO);
        HeadA.addOrReplaceChild("LMandibleA", CubeListBuilder.create().texOffs(0, 44).addBox(3F, 6F, -2F, 1, 3, 1), PartPose.ZERO);
        HeadA.addOrReplaceChild("LMandibleB", CubeListBuilder.create().texOffs(0, 36).addBox(1F, 5.5F, -2F, 2, 6, 1), PartPose.ZERO);
        HeadA.addOrReplaceChild("Eyes", CubeListBuilder.create().texOffs(0, 31).addBox(-6F, 1.5F, -2.5F, 12, 2, 2), PartPose.ZERO);
        HeadA.addOrReplaceChild("AntLS", CubeListBuilder.create().texOffs(0, 27).addBox(4.5F, 4.5F, -3F, 3, 1, 1), PartPose.rotation(0F, 0F, 0.1745329F));
        HeadA.addOrReplaceChild("AntLE", CubeListBuilder.create().texOffs(0, 21).addBox(7.5F, 5.5F, -3F, 1, 4, 1), PartPose.rotation(0F, 0F, 0.1745329F));
        HeadA.addOrReplaceChild("AntRS", CubeListBuilder.create().texOffs(0, 27).addBox(-7.5F, 4.5F, -3F, 3, 1, 1), PartPose.rotation(0F, 0F, -0.1745329F));
        HeadA.addOrReplaceChild("AntRE", CubeListBuilder.create().texOffs(0, 21).addBox(-8.5F, 5.5F, -3F, 1, 4, 1), PartPose.rotation(0F, 0F, -0.1745329F));

        PartDefinition LBLA = root.addOrReplaceChild("LBLA", CubeListBuilder.create().texOffs(0, 95).addBox(0F, -1F, -1F, 4, 2, 2), PartPose.offsetAndRotation(4F, 17F, 8F, 0.25F, -0.7F, -0.5F));
        LBLA.addOrReplaceChild("LBLB", CubeListBuilder.create().texOffs(0, 88).addBox(3F, 0F, -1F, 2, 4, 2), PartPose.ZERO);
        LBLA.addOrReplaceChild("LBLC", CubeListBuilder.create().texOffs(0, 82).addBox(1.5F, 4.5F, -0.5F, 2, 4, 1), PartPose.rotation(0.25F, 0.1F, -0.45F));
        LBLA.addOrReplaceChild("LBLD", CubeListBuilder.create().texOffs(0, 76).addBox(0.5F, 8F, -0.5F, 1, 4, 1), PartPose.rotation(0.39F, 0F, -0.77F));

        PartDefinition LMLA = root.addOrReplaceChild("LMLA", CubeListBuilder.create().texOffs(0, 95).addBox(0F, -1F, -1F, 4, 2, 2), PartPose.offsetAndRotation(4F, 17F, 5F, 0F, 0F, -0.3490659F));
        LMLA.addOrReplaceChild("LMLB", CubeListBuilder.create().texOffs(0, 88).addBox(3F, 0F, -1F, 2, 4, 2), PartPose.ZERO);
        LMLA.addOrReplaceChild("LMLC", CubeListBuilder.create().texOffs(0, 82).addBox(1.5F, 4.5F, -0.5F, 2, 4, 1), PartPose.rotation(0F, 0F, -0.3490658F));
        LMLA.addOrReplaceChild("LMLD", CubeListBuilder.create().texOffs(0, 76).addBox(0.5F, 8F, -0.5F, 1, 4, 1), PartPose.rotation(0F, 0F, -0.5235987F));

        PartDefinition LFLA = root.addOrReplaceChild("LFLA", CubeListBuilder.create().texOffs(0, 95).addBox(0F, -1F, -1F, 4, 2, 2), PartPose.offsetAndRotation(4F, 17F, 2F, -0.25F, 0.7F, -0.5F));
        LFLA.addOrReplaceChild("LFLB", CubeListBuilder.create().texOffs(0, 88).addBox(3F, 0F, -1F, 2, 4, 2), PartPose.ZERO);
        LFLA.addOrReplaceChild("LFLC", CubeListBuilder.create().texOffs(0, 82).addBox(1.5F, 4.5F, -0.5F, 2, 4, 1), PartPose.rotation(-0.25F, -0.1F, -0.45F));
        LFLA.addOrReplaceChild("LFLD", CubeListBuilder.create().texOffs(0, 76).addBox(0.5F, 8F, -0.5F, 1, 4, 1), PartPose.rotation(-0.39F, 0F, -0.77F));

        PartDefinition RFLA = root.addOrReplaceChild("RFLA", CubeListBuilder.create().texOffs(0, 95).addBox(-4F, -1F, -1F, 4, 2, 2), PartPose.offsetAndRotation(-4F, 17F, 2F, -0.25F, -0.7F, 0.5F));
        RFLA.addOrReplaceChild("RFLB", CubeListBuilder.create().texOffs(0, 88).addBox(-5F, 0F, -1F, 2, 4, 2), PartPose.ZERO);
        RFLA.addOrReplaceChild("RFLC", CubeListBuilder.create().texOffs(0, 82).addBox(-3.5F, 4.5F, -0.5F, 2, 4, 1), PartPose.rotation(-0.25F, 0.1F, 0.45F));
        RFLA.addOrReplaceChild("RFLD", CubeListBuilder.create().texOffs(0, 76).addBox(-1.5F, 8F, -0.5F, 1, 4, 1), PartPose.rotation(-0.39F, 0F, 0.77F));

        PartDefinition RMLA = root.addOrReplaceChild("RMLA", CubeListBuilder.create().texOffs(0, 95).addBox(-4F, -1F, -1F, 4, 2, 2), PartPose.offsetAndRotation(-4F, 17F, 5F, 0F, 0F, 0.3490659F));
        RMLA.addOrReplaceChild("RMLB", CubeListBuilder.create().texOffs(0, 88).addBox(-5F, 0F, -1F, 2, 4, 2), PartPose.ZERO);
        RMLA.addOrReplaceChild("RMLC", CubeListBuilder.create().texOffs(0, 82).addBox(-3.5F, 4.5F, -0.5F, 2, 4, 1), PartPose.rotation(0F, 0F, 0.3490658F));
        RMLA.addOrReplaceChild("RMLD", CubeListBuilder.create().texOffs(0, 76).addBox(-1.5F, 8F, -0.5F, 1, 4, 1), PartPose.rotation(0F, 0F, 0.5235987F));

        PartDefinition RBLA = root.addOrReplaceChild("RBLA", CubeListBuilder.create().texOffs(0, 95).addBox(-4F, -1F, -1F, 4, 2, 2), PartPose.offsetAndRotation(-4F, 17F, 8F, 0.25F, 0.7F, 0.5F));
        RBLA.addOrReplaceChild("RBLB", CubeListBuilder.create().texOffs(0, 88).addBox(-5F, 0F, -1F, 2, 4, 2), PartPose.ZERO);
        RBLA.addOrReplaceChild("RBLC", CubeListBuilder.create().texOffs(0, 82).addBox(-3.5F, 4.5F, -0.5F, 2, 4, 1), PartPose.rotation(0.25F, -0.1F, 0.45F));
        RBLA.addOrReplaceChild("RBLD", CubeListBuilder.create().texOffs(0, 76).addBox(-1.5F, 8F, -0.5F, 1, 4, 1), PartPose.rotation(0.39F, 0F, 0.77F));

        return LayerDefinition.create(mesh, 64, 128);
    }

    @Override
    public void setupAnim(@NonNull FireAntSoldierRenderState state) {
        super.setupAnim(state);
        HeadA.yRot += state.yRot * ((float) Math.PI / 180);
        HeadA.xRot += state.xRot * ((float) Math.PI / 180);
        float first = Mth.cos(state.walkAnimationPos * 2 + (float) Math.PI) * 0.7F * state.walkAnimationSpeed;
        float second = Mth.cos(state.walkAnimationPos * 2) * 0.7F * state.walkAnimationSpeed;
        LBLA.xRot += first;
        LMLA.xRot += second;
        LFLA.xRot += first;
        RBLA.xRot += second;
        RMLA.xRot += first;
        RFLA.xRot += second;
        RMandibleA.yRot -= Mth.cos(state.walkAnimationPos * 0.5F) * 0.2F * state.walkAnimationSpeed;
        LMandibleA.yRot -= Mth.cos(state.walkAnimationPos * 0.5F + (float) Math.PI) * 0.2F * state.walkAnimationSpeed;
    }
}
