package erebus.client.render.block.renderer.state;

import erebus.block.entity.BlenderBlockEntity;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.neoforged.neoforge.fluids.FluidStack;

import java.util.List;

public class BlenderRenderState extends BlockEntityRenderState {
    public final FluidStack[] fluids = new FluidStack[BlenderBlockEntity.TANK_COUNT];
    public List<ItemStackRenderState> ingredients = List.of();
    public float facingRotation;
    public float bladeRotation;
    public float blendPhase;
    public float blendProgress;
    public int pitcherColor = BlenderBlockEntity.EMPTY_PITCHER;
    public boolean blending;
}
