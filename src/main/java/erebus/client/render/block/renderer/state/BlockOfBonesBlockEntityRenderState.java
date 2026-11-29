package erebus.client.render.block.renderer.state;

import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;

public class BlockOfBonesBlockEntityRenderState extends BlockEntityRenderState {
    public Direction facing;
    public Component nametag;
    public double distanceToCameraSq;
}
