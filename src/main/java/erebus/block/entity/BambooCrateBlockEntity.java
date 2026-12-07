package erebus.block.entity;

import erebus.block.bamboo.BambooCrateBlock;
import erebus.block.types.EnumCrateType;
import erebus.inventory.server.BambooCrateMenu;
import erebus.inventory.server.ColossalCrateInventory;
import erebus.inventory.server.ColossalCrateMenu;
import erebus.registries.blocks.ModBlockEntities;
import erebus.registries.client.ModMenuTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.VanillaContainerWrapper;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

public class BambooCrateBlockEntity extends BlockEntityInventoryHelper implements MenuProvider {
    public static final int SLOT_COUNT = 27;

    public BambooCrateBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.BAMBOO_CRATE.get(), SLOT_COUNT, pos, state);
    }

    public @Nullable ColossalCrateInventory getColossalInventory() {
        var type = getBlockState().getValue(BambooCrateBlock.CRATE_TYPE);
        return level != null && type != EnumCrateType.DEFAULT
                ? ColossalCrateInventory.find(level, BambooCrateBlock.getAnchor(worldPosition, type))
                : null;
    }

    public ResourceHandler<ItemResource> getItemHandler() {
        var inventory = getColossalInventory();
        return inventory != null ? inventory.itemHandler() : VanillaContainerWrapper.of(this);
    }

    @Override
    public void setBlockState(@NonNull BlockState state) {
        var oldType = getBlockState().getValue(BambooCrateBlock.CRATE_TYPE);
        super.setBlockState(state);
        var newType = state.getValue(BambooCrateBlock.CRATE_TYPE);
        if (oldType != newType) {
            invalidateColossalCrate(oldType);
            invalidateColossalCrate(newType);
        }
    }

    @Override
    public void onLoad() {
        super.onLoad();
        invalidateColossalCrate(getBlockState().getValue(BambooCrateBlock.CRATE_TYPE));
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        invalidateColossalCrate(getBlockState().getValue(BambooCrateBlock.CRATE_TYPE));
    }

    private void invalidateColossalCrate(EnumCrateType type) {
        if (type == EnumCrateType.DEFAULT || !(level instanceof ServerLevel serverLevel)) return;
        var anchor = BambooCrateBlock.getAnchor(worldPosition, type);
        for (var pos : BlockPos.betweenClosed(anchor, anchor.offset(1, 1, 1))) {
            serverLevel.invalidateCapabilities(pos);
        }
    }

    @Override
    public boolean canPlaceItem(int slot, @NotNull ItemStack stack) {
        return stack.canFitInsideContainerItems();
    }

    @Override
    public boolean canPlaceItemThroughFace(int index, @NotNull ItemStack stack, Direction direction) {
        return canPlaceItem(index, stack);
    }

    @Override
    public boolean canTakeItemThroughFace(int index, @NotNull ItemStack stack, @NotNull Direction direction) {
        return true;
    }

    @Override
    public @NotNull ItemStack removeItemNoUpdate(int slot) {
        return ContainerHelper.takeItem(getItems(), slot);
    }

    @Override
    public AbstractContainerMenu createMenu(int containerId, @NotNull Inventory playerInventory, @NotNull Player player) {
        var type = getBlockState().getValue(BambooCrateBlock.CRATE_TYPE);
        if (getColossalInventory() != null) {
            return new ColossalCrateMenu(containerId, playerInventory, BambooCrateBlock.getAnchor(worldPosition, type));
        }
        return new BambooCrateMenu(ModMenuTypes.BAMBOO_CRATE.get(), containerId, playerInventory, this);
    }

    @Override
    public @NotNull Component getDisplayName() {
        return Component.translatable("erebus.container.bamboo_crate");
    }

    @Override
    public void preRemoveSideEffects(@NonNull BlockPos pos, @NonNull BlockState state) {
        // The loot table copies the inventory into the dropped crate.
    }

    @Override
    protected void applyImplicitComponents(@NonNull DataComponentGetter getter) {
        super.applyImplicitComponents(getter);
        getter.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).copyInto(this.getItems());
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.@NotNull Builder builder) {
        super.collectImplicitComponents(builder);
        builder.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(this.getItems()));
    }

}
