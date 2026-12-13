package erebus.client.render.entity.model;

import erebus.client.render.entity.renderer.state.VelvetWormRenderState;
import erebus.client.render.entity.renderer.state.VelvetWormRenderState.PartState;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.util.Mth;
import org.jspecify.annotations.NonNull;

public class VelvetWormModel extends EntityModel<VelvetWormRenderState> {
    public final Model<PartState> segments;
    private final ModelPart Head1;
    private final ModelPart Body1;
    private final ModelPart Body1RightLeg;
    private final ModelPart Body1LeftLeg;
    private final ModelPart Body2;
    private final ModelPart Body2RightLeg;
    private final ModelPart Body2LeftLeg;
    private final ModelPart Tail;
    private final ModelPart TailFin;
    private final ModelPart LAnt;
    private final ModelPart RAnt;

    public VelvetWormModel(ModelPart root) {
        super(root);
        this.Head1 = root.getChild("Head1");
        this.Body1 = root.getChild("Body1");
        this.Body1RightLeg = root.getChild("Body1RightLeg");
        this.Body1LeftLeg = root.getChild("Body1LeftLeg");
        this.Body2 = root.getChild("Body2");
        this.Body2RightLeg = root.getChild("Body2RightLeg");
        this.Body2LeftLeg = root.getChild("Body2LeftLeg");
        this.Tail = root.getChild("Tail");
        this.TailFin = root.getChild("TailFin");
        LAnt = Head1.getChild("LAnt");
        RAnt = Head1.getChild("RAnt");
        segments = new Model<>(root, renderType()) {
            @Override
            public void setupAnim(@NonNull PartState part) {
                super.setupAnim(part);
                selectParts(false, part.tail, part.isPartA);
                float wave = bodyWave(part.ageInTicks + part.frame) * part.wibbleStrength;
                if (part.tail) {
                    stretch(Tail, wave, 1.625F, -2F * wave, 2F * wave);
                    stretch(TailFin, wave, 1.625F, -2F * wave, 2F * wave);
                } else {
                    stretch(Body1, wave, 1.5F, -wave * (2F + wave), -2F * wave);
                    animateLegs(part, wave);
                }
            }
        };
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();
        partdefinition.addOrReplaceChild("root", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition Head1 = partdefinition.addOrReplaceChild("Head1", CubeListBuilder.create().texOffs(12, 0).addBox(-2.5F, -2.0F, -5.0F, 5.0F, 4.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 21.0F, 1.0F));

        Head1.addOrReplaceChild("Head2", CubeListBuilder.create().texOffs(26, 18).addBox(-0.5F, 0.0F, -2.0F, 1.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(-2.0F, 1.0F, -5.0F));

        Head1.addOrReplaceChild("Head3", CubeListBuilder.create().texOffs(26, 18).addBox(-0.5F, 0.0F, -2.0F, 1.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(2.0F, 1.0F, -5.0F));

        Head1.addOrReplaceChild("LAnt", CubeListBuilder.create().texOffs(16, 21).addBox(-0.6014F, -0.5F, -6.7287F, 1.0F, 1.0F, 7.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(2.0F, -0.5F, -5.0F, 0.0F, -0.1745F, 0.0F));

        Head1.addOrReplaceChild("RAnt", CubeListBuilder.create().texOffs(16, 21).addBox(-0.3986F, -0.5F, -6.7287F, 1.0F, 1.0F, 7.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-2.0F, -0.5F, -5.0F, 0.0F, 0.1745F, 0.0F));

        partdefinition.addOrReplaceChild("Body1", CubeListBuilder.create().texOffs(0, 10).addBox(-3.0F, -2.5F, -3.0F, 6.0F, 5.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 21.0F, 0.0F));

        partdefinition.addOrReplaceChild("Body1RightLeg", CubeListBuilder.create().texOffs(0, 5).addBox(-3.5F, -0.9F, -1.0F, 4.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-3.0F, 21.5F, 0.0F, 0.0F, 0.0F, -0.4363F));

        partdefinition.addOrReplaceChild("Body1LeftLeg", CubeListBuilder.create().texOffs(0, 0).addBox(-0.5F, -0.9F, -1.0F, 4.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(3.0F, 21.5F, 0.0F, 0.0F, 0.0F, 0.4363F));

        partdefinition.addOrReplaceChild("Body2", CubeListBuilder.create().texOffs(0, 10).addBox(-3.0F, -2.5F, -3.0F, 6.0F, 5.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 21.0F, 0.0F));

        partdefinition.addOrReplaceChild("Body2RightLeg", CubeListBuilder.create().texOffs(0, 5).addBox(-3.5F, -0.9F, -1.0F, 4.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-3.0F, 21.5F, 0.0F, 0.0F, 0.0F, -0.4363F));

        partdefinition.addOrReplaceChild("Body2LeftLeg", CubeListBuilder.create().texOffs(0, 0).addBox(-0.5F, -0.9F, -1.0F, 4.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(3.0F, 21.5F, 0.0F, 0.0F, 0.0F, 0.4363F));

        partdefinition.addOrReplaceChild("Tail", CubeListBuilder.create().texOffs(1, 24).addBox(-2.0F, -1.0F, -0.5F, 4.0F, 3.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 21.0F, 0F));

        partdefinition.addOrReplaceChild("TailFin", CubeListBuilder.create().texOffs(13, 9).addBox(-3.0F, 0.5F, -0.5F, 6.0F, 0.0F, 7.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 21.0F, 0F));

        return LayerDefinition.create(meshdefinition, 32, 32);
    }

    @Override
    public void setupAnim(@NonNull VelvetWormRenderState state) {
        super.setupAnim(state);
        selectParts(true, false, false);
        float phase = 1F + (state.ageInTicks + 1F) * 0.25F;
        float antennaSin = (float) Math.sin(phase) * 0.25F;
        float antennaCos = (float) Math.cos(phase) * 0.25F;
        float wave = bodyWave(state.ageInTicks + 1F) * state.avgWibbleStrength;
        stretch(Head1, wave, 1.5F, -2F * wave, 2F * wave);
        Head1.xRot = state.xRot * Mth.DEG_TO_RAD;
        LAnt.xRot = antennaSin;
        RAnt.xRot = antennaCos;
        LAnt.yRot -= antennaCos;
        RAnt.yRot += antennaSin;
    }

    private void selectParts(boolean head, boolean tail, boolean alternate) {
        Head1.visible = head;
        Tail.visible = TailFin.visible = tail;
        Body1.visible = !head && !tail;
        Body2.visible = false;
        Body1RightLeg.visible = Body1LeftLeg.visible = !head && !tail && alternate;
        Body2RightLeg.visible = Body2LeftLeg.visible = !head && !tail && !alternate;
    }

    private static float bodyWave(float ticks) {
        return (float) Math.sin(1F + ticks * 0.25F) * 0.125F;
    }

    private static void stretch(ModelPart part, float wave, float length, float yOffset, float zOffset) {
        part.xScale = 1F + 2F * wave;
        part.yScale = 1F + wave;
        part.zScale = length - 1.25F * wave;
        part.y = part.y * part.yScale + 16F * yOffset;
        part.z = part.z * part.zScale + 16F * zOffset;
    }

    private void animateLegs(PartState part, float wave) {
        float phase = part.walkPosition + part.frame * 0.3F;
        float stride = (float) Math.sin(phase) * 0.75F * part.walkSpeed * part.wibbleStrength;
        float lift = (float) Math.cos(phase) * 0.5F * part.walkSpeed;

        Body1RightLeg.yRot = -stride;
        Body1LeftLeg.yRot = stride;
        Body1RightLeg.zRot -= lift;
        Body1LeftLeg.zRot += lift;
        Body2RightLeg.yRot = stride;
        Body2LeftLeg.yRot = -stride;
        Body2RightLeg.zRot += lift;
        Body2LeftLeg.zRot -= lift;

        Body1RightLeg.x -= 8F * wave;
        Body2RightLeg.x -= 8F * wave;
        Body1LeftLeg.x += 8F * wave;
        Body2LeftLeg.x += 8F * wave;
        Body1RightLeg.y -= 8F * wave;
        Body2RightLeg.y -= 8F * wave;
        Body1LeftLeg.y -= 8F * wave;
        Body2LeftLeg.y -= 8F * wave;
        Body1RightLeg.z -= 32F * wave;
        Body2RightLeg.z -= 32F * wave;
        Body1LeftLeg.z -= 32F * wave;
        Body2LeftLeg.z -= 32F * wave;
    }
}
