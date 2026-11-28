package erebus.client.render.block.model;

import erebus.client.render.block.renderer.state.BlenderRenderState;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.renderer.rendertype.RenderTypes;

public class BlenderBladeModel extends Model<BlenderRenderState> {
    public BlenderBladeModel(ModelPart root) {
        super(root, RenderTypes::entityCutout);
    }

    public static LayerDefinition createBodyLayer() {
        var mesh = new MeshDefinition();
        var hub = mesh.getRoot().addOrReplaceChild("hub",
                CubeListBuilder.create().addBox(-0.375F, 0, -0.375F, 0.75F, 1.25F, 0.75F),
                PartPose.ZERO);
        hub.addOrReplaceChild("left_blade",
                CubeListBuilder.create().addBox(-1.4F, -0.18F, -0.45F, 1.4F, 0.36F, 0.9F),
                PartPose.offsetAndRotation(0, 1, 0, 0, 0, -0.4F));
        hub.addOrReplaceChild("right_blade",
                CubeListBuilder.create().addBox(0, -0.18F, -0.45F, 1.4F, 0.36F, 0.9F),
                PartPose.offsetAndRotation(0, 1, 0, 0, 0, 0.4F));
        return LayerDefinition.create(mesh, 5, 3);
    }
}
