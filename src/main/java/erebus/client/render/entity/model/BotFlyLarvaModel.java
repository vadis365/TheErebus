package erebus.client.render.entity.model;

import erebus.client.render.entity.renderer.state.BotFlyLarvaRenderState;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

import java.util.Arrays;
import org.jspecify.annotations.NonNull;

public class BotFlyLarvaModel extends EntityModel<BotFlyLarvaRenderState> {

    private final ModelPart[] larvaBodyParts = new ModelPart[7];

    public BotFlyLarvaModel(ModelPart root) {
        super(root);
        Arrays.setAll(this.larvaBodyParts, parts -> root.getChild(getSegmentName(parts)));
    }

    private static String getSegmentName(int index) {
        return "segment" + index;
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();
        int[][] boxLengths = {{3, 2, 2}, {4, 3, 2}, {6, 4, 3}, {3, 3, 3}, {2, 2, 3}, {2, 1, 2}, {1, 1, 2}};
        int[][] texturePositions = {{0, 0}, {0, 4}, {0, 9}, {0, 16}, {0, 22}, {11, 0}, {13, 4}};
        float f = -3.5F;

        for (int i = 0; i < 7; ++i) {
            partdefinition.addOrReplaceChild(
                    getSegmentName(i),
                    CubeListBuilder.create()
                            .texOffs(texturePositions[i][0], texturePositions[i][1])
                            .addBox(boxLengths[i][0] * -0.5F, 0.0F, boxLengths[i][2] * -0.5F,
                                    boxLengths[i][0], boxLengths[i][1], boxLengths[i][2]),
                    PartPose.offset(0.0F, 24 - boxLengths[i][1], f));

            if (i < 6)
                f += (boxLengths[i][2] + boxLengths[i + 1][2]) * 0.5F;
        }

        return LayerDefinition.create(meshdefinition, 64, 32);
    }

    @Override
    public void setupAnim(@NonNull BotFlyLarvaRenderState state) {
        for (int i = 0; i < larvaBodyParts.length; ++i) {
            larvaBodyParts[i].yRot = Mth.cos(state.ageInTicks * 0.9F + (float) i * 0.15F * (float) Math.PI) * (float) Math.PI * 0.05F * (1 + Math.abs((float) i - 2));
            larvaBodyParts[i].x = Mth.sin(state.ageInTicks * 0.9F + (float) i * 0.15F * (float) Math.PI) * (float) Math.PI * 0.2F * Math.abs((float) i - 2);
        }
    }
}
