package erebus.block.entity;

import erebus.block.SiloTankBlock;
import erebus.inventory.server.SiloTankMenu;
import erebus.registries.blocks.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.NonNull;

public class SiloTankBlockEntity extends BlockEntityInventoryHelper implements MenuProvider {

    public SiloTankBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.SILO_TANK.get(), 104, pos, state);
    }

    @Override
    public @NotNull Component getDisplayName() {
        return Component.translatable("erebus.container.silo").append(Component.literal(" X:" + getBlockPos().getX() + " Y:" + getBlockPos().getY() + " Z:" + getBlockPos().getZ()));
    }

    public boolean isComplete() {
        return !isRemoved() && level != null && getBlockState().getBlock() instanceof SiloTankBlock block
                && block.isSiloComplete(level, worldPosition);
    }

    @Override
    public boolean canPlaceItem(int slot, @NotNull ItemStack stack) {
        return isComplete();
    }

    @Override
    public boolean canPlaceItemThroughFace(int index, @NotNull ItemStack stack, Direction direction) {
        return canPlaceItem(index, stack);
    }

    @Override
    public boolean canTakeItemThroughFace(int index, @NotNull ItemStack stack, @NotNull Direction direction) {
        return isComplete();
    }

    @Override
    public @NotNull ItemStack removeItemNoUpdate(int slot) {
        return ContainerHelper.takeItem(getItems(), slot);
    }


    @Override
    public AbstractContainerMenu createMenu(int containerId, @NotNull Inventory playerInventory, @NotNull Player player) {
        return new SiloTankMenu(containerId, playerInventory, this);
    }

    @Override
    public boolean stillValid(@NonNull Player player) {
        return isComplete() && level == player.level() && level.getBlockEntity(worldPosition) == this
                && player.distanceToSqr(worldPosition.getCenter()) <= 64;
    }

}
