package erebus.block.entity;

import erebus.block.GaeanKeystoneBlock;
import erebus.registries.blocks.ModBlockEntities;
import erebus.registries.item.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import java.util.Collection;
import java.util.List;
import org.jspecify.annotations.NonNull;

public class GaeanKeystoneBlockEntity extends BlockEntity {

    private List<BlockPos> portalBlocks = List.of();
    private ItemStack staff = ItemStack.EMPTY;

    public GaeanKeystoneBlockEntity(BlockPos pos, BlockState blockState) {
        super(ModBlockEntities.GAEAN_KEYSTONE.get(), pos, blockState);
    }

    public void setPortalBlocks(Collection<BlockPos> positions) {
        portalBlocks = List.copyOf(positions);
        setChanged();
    }

    public void storeStaff(ItemStack staff) {
        this.staff = staff;
        setChanged();
    }

    public ItemStack takeStaff() {
        // Active Keystones created before staff storage held an unmodified staff.
        var result = staff.isEmpty() ? ModItems.PORTAL_ACTIVATOR.toStack() : staff;
        storeStaff(ItemStack.EMPTY);
        return result;
    }

    public void removePortal() {
        if (!(level instanceof ServerLevel server) || portalBlocks.isEmpty()) return;
        var positions = portalBlocks;
        setPortalBlocks(List.of());
        for (var pos : positions) {
            if (server.getBlockEntity(pos) instanceof ErebusPortalBlockEntity portal && portal.belongsTo(worldPosition)) {
                server.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
            }
        }
    }

    @Override
    public void preRemoveSideEffects(@NonNull BlockPos pos, @NonNull BlockState state) {
        super.preRemoveSideEffects(pos, state);
        if (level instanceof ServerLevel server && state.getValue(GaeanKeystoneBlock.ACTIVE)) {
            Block.popResource(server, pos, takeStaff());
        }
        removePortal();
    }

    @Override
    protected void loadAdditional(@NonNull ValueInput input) {
        super.loadAdditional(input);
        portalBlocks = input.read("portalBlocks", BlockPos.CODEC.listOf()).orElse(List.of());
        staff = input.read("staff", ItemStack.CODEC).orElse(ItemStack.EMPTY);
    }

    @Override
    protected void saveAdditional(@NonNull ValueOutput output) {
        super.saveAdditional(output);
        if (!portalBlocks.isEmpty()) output.store("portalBlocks", BlockPos.CODEC.listOf(), portalBlocks);
        if (!staff.isEmpty()) output.store("staff", ItemStack.CODEC, staff);
    }
}
