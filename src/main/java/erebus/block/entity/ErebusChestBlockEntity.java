package erebus.block.entity;

import erebus.block.ErebusChestBlock;
import erebus.registries.blocks.ModBlockEntities;
import erebus.registries.blocks.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.NonNull;

public class ErebusChestBlockEntity extends ChestBlockEntity {

    public ErebusChestBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.EREBUS_CHEST.get(), pos, state);
        setItems(NonNullList.withSize(getContainerSize(), ItemStack.EMPTY));
    }

    @Override
    public int getContainerSize() {
        return getBlockState().is(ModBlocks.CHEST_PETRIFIED.get()) ? 36 : super.getContainerSize();
    }

    @Override
    protected @NonNull AbstractContainerMenu createMenu(int id, @NonNull Inventory inventory) {
        if (getBlockState().is(ModBlocks.CHEST_PETRIFIED.get())) {
            return new ChestMenu(MenuType.GENERIC_9x4, id, inventory, this, 4);
        }
        return super.createMenu(id, inventory);
    }

    @Override
    protected @NotNull Component getDefaultName() {
        String unlocalizedName = "chest";
        if (this.getBlockState().getBlock() instanceof ErebusChestBlock chestBlock) {
            unlocalizedName = chestBlock.getUnlocalizedName();
        }
        return Component.translatable("erebus.container.%s".formatted(unlocalizedName));
    }
}
