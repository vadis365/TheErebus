package erebus.block.entity;

import erebus.inventory.server.ComposterMenu;
import erebus.registries.blocks.ModBlockEntities;
import erebus.registries.blocks.ModBlocks;
import erebus.registries.data.tags.ModItemTags;
import erebus.registries.item.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.Container;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.NonNull;

public class ComposterBlockEntity extends BlockEntityInventoryHelper implements MenuProvider {
    public static final int DATA_MOULD_PROGRESS = 0;
    public static final int DATA_COMPOSTING_PROGRESS = 1;
    public static final int DATA_MOULD_MAX_TIME = 2;
    protected final ContainerData dataAccess;
    private final int SMELT_SLOT = 0;
    private final int FUEL_SLOT = 1;
    private final int RESULT_SLOT = 2;
    public int mouldDurationTicks;
    public int mouldMaxTime;
    public int compostingProgressTicks;
    private ItemStack compostingInput = ItemStack.EMPTY;

    public ComposterBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.COMPOSTER.get(), 3, pos, state);

        this.dataAccess = new ContainerData() {
            @Override
            public int get(int i) {
                switch (i) {
                    case DATA_MOULD_PROGRESS:
                        return mouldDurationTicks;
                    case DATA_COMPOSTING_PROGRESS:
                        return compostingProgressTicks;
                    case DATA_MOULD_MAX_TIME:
                        return mouldMaxTime;
                    default:
                        return 0;
                }
            }

            @Override
            public void set(int key, int value) {
                switch (key) {
                    case DATA_MOULD_PROGRESS -> mouldDurationTicks = value;
                    case DATA_COMPOSTING_PROGRESS -> compostingProgressTicks = value;
                    case DATA_MOULD_MAX_TIME -> mouldMaxTime = value;
                }
            }

            @Override
            public int getCount() {
                return 3;
            }
        };
    }

    public static <T extends BlockEntity> void serverTick(Level level, BlockPos pos, BlockState state, T t) {
        if (t instanceof ComposterBlockEntity tile) {
            int oldDuration = tile.mouldDurationTicks;
            int oldProgress = tile.compostingProgressTicks;
            boolean shouldUpdate = tile.mouldDurationTicks > 0;
            boolean isDirty = false;

            if (tile.mouldDurationTicks > 0)
                tile.mouldDurationTicks--;

            boolean canCompost = tile.canCompost();
            if (tile.mouldDurationTicks == 0 && canCompost) {
                var fuel = tile.getItem(tile.FUEL_SLOT);
                int duration = getMouldUseTime(fuel);
                if (duration > 0) {
                    tile.mouldMaxTime = tile.mouldDurationTicks = duration;
                    var remainder = fuel.getCraftingRemainder();
                    fuel.shrink(1);
                    if (fuel.isEmpty())
                        tile.getItems().set(tile.FUEL_SLOT, remainder == null ? ItemStack.EMPTY : remainder.create());
                    isDirty = true;
                }
            }

            if (tile.isComposting() && canCompost) {
                var input = tile.getItem(tile.SMELT_SLOT);
                if (!ItemStack.isSameItemSameComponents(tile.compostingInput, input)) {
                    isDirty |= tile.compostingProgressTicks > 0;
                    tile.compostingProgressTicks = 0;
                    tile.compostingInput = input.copyWithCount(1);
                }

                if (++tile.compostingProgressTicks >= 200) {
                    tile.resetCompostingProgress();
                    tile.compostItem();
                    isDirty = true;
                }
            } else {
                tile.resetCompostingProgress();
            }

            if (shouldUpdate != tile.mouldDurationTicks > 0) {
                isDirty = true;
            }

            if (oldDuration != tile.mouldDurationTicks || oldProgress != tile.compostingProgressTicks)
                tile.setChanged();
            if (isDirty || (oldProgress > 0) != (tile.compostingProgressTicks > 0))
                tile.updateBlock();
        }
    }

    public static int getMouldUseTime(ItemStack itemStack) {
        if (itemStack.isEmpty())
            return 0;
        else {
            if (itemStack.is(ModBlocks.MOULD.asItem()))
                return 800;
            if (itemStack.is(ModBlocks.MOULD_CULTIVATED.asItem()))
                return 400;
        }
        return 0;
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public @NonNull CompoundTag getUpdateTag(HolderLookup.@NonNull Provider provider) {
        return saveWithoutMetadata(provider);
    }

    @Override
    protected void loadAdditional(@NonNull ValueInput input) {
        super.loadAdditional(input);
        mouldDurationTicks = input.getIntOr("MouldDuration", 0);
        if (isComposting() && !getItem(SMELT_SLOT).isEmpty()) {
            compostingProgressTicks = Math.clamp(input.getIntOr("CompostProgress", 0), 0, 199);
            compostingInput = getItem(SMELT_SLOT).copyWithCount(compostingProgressTicks > 0 ? 1 : 0);
        } else {
            resetCompostingProgress();
        }
        // Older saves lack the consumed fuel's original duration; keep their remaining budget.
        int fallback = Math.max(200, Math.max(mouldDurationTicks, getMouldUseTime(getItems().get(1))));
        mouldMaxTime = Math.max(1, input.getIntOr("MouldMaxTime", fallback));
    }

    @Override
    protected void saveAdditional(@NonNull ValueOutput output) {
        super.saveAdditional(output);
        output.putInt("MouldDuration", mouldDurationTicks);
        int progress = ItemStack.isSameItemSameComponents(compostingInput, getItem(SMELT_SLOT)) ? compostingProgressTicks : 0;
        output.putInt("CompostProgress", progress);
        output.putInt("MouldMaxTime", mouldMaxTime);
    }

    public int getCompostingProgressScaled(int cookTime) {
        return compostingProgressTicks * cookTime / 200;
    }

    public int getMouldProgressScaled(int burnTime) {
        return Math.clamp((int) ((long) mouldDurationTicks * burnTime / Math.max(1, mouldMaxTime)), 0, burnTime);
    }

    public boolean isComposting() {
        return mouldDurationTicks > 0;
    }

    private void resetCompostingProgress() {
        compostingProgressTicks = 0;
        compostingInput = ItemStack.EMPTY;
    }

    public void updateBlock() {
        setChanged();
        if (level != null && !level.isClientSide())
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
    }

    @Override
    public boolean stillValid(@NonNull Player player) {
        return Container.stillValidBlockEntity(this, player);
    }

    private boolean canCompost() {
        if (getItems().get(0).isEmpty())
            return false;
        else {
            ItemStack itemstack = isCompostable(getItems().get(0));
            if (itemstack.isEmpty())
                return false;
            if (getItems().get(2).isEmpty())
                return true;
            if (!ItemStack.isSameItem(getItems().get(2), itemstack))
                return false;
            int result = getItems().get(2).getCount() + itemstack.getCount();
            return result <= getItems().get(2).getMaxStackSize();
        }
    }

    public void compostItem() {
        if (canCompost()) {
            ItemStack itemstack = isCompostable(getItems().get(0));
            if (getItems().get(2).isEmpty())
                getItems().set(2, itemstack.copy());
            else if (getItems().get(2).getItem() == itemstack.getItem())
                getItems().get(2).grow(itemstack.getCount());
            getItems().get(0).shrink(1);
            if (getItems().get(0).getCount() <= 0)
                getItems().set(0, ItemStack.EMPTY);
        }
    }

    public ItemStack isCompostable(ItemStack itemStack) {
        return canCompostStack(itemStack) ? new ItemStack(ModItems.COMPOST.get()) : ItemStack.EMPTY;
    }

    private static boolean canCompostStack(ItemStack stack) {
        return stack.is(ModItemTags.COMPOSTABLE)
                && !stack.getOrDefault(DataComponents.CONTAINER,
                        ItemContainerContents.EMPTY).nonEmptyItems().iterator().hasNext();
    }

    public boolean isItemMould(ItemStack is) {
        return getMouldUseTime(is) > 0;
    }

    public boolean isItemValidForSlot(int slot, ItemStack is) {
        return slot != RESULT_SLOT && (slot == FUEL_SLOT ? isItemMould(is) : slot == SMELT_SLOT && canCompostStack(is));
    }

    @Override
    public AbstractContainerMenu createMenu(int containerId, @NonNull Inventory playerInventory, @NonNull Player player) {
        return new ComposterMenu(containerId, playerInventory, this, this.dataAccess);
    }

    @Override
    public int @NotNull [] getSlotsForFace(@NotNull Direction side) {
        return side == Direction.DOWN ? new int[]{RESULT_SLOT} : new int[]{FUEL_SLOT, SMELT_SLOT};
    }

    @Override
    public boolean canPlaceItemThroughFace(int index, @NonNull ItemStack itemStack, Direction direction) {
        return isItemValidForSlot(index, itemStack);
    }

    @Override
    public boolean canTakeItemThroughFace(int index, @NonNull ItemStack stack, @NonNull Direction direction) {
        return direction == Direction.DOWN && index == RESULT_SLOT && stack.is(ModItems.COMPOST.get());
    }

    @Override
    public boolean canPlaceItem(int slot, @NonNull ItemStack stack) {
        return isItemValidForSlot(slot, stack);
    }

    @Override
    public boolean canTakeItem(@NonNull Container target, int slot, @NonNull ItemStack stack) {
        return slot == RESULT_SLOT && stack.is(ModItems.COMPOST.get());
    }

    @Override
    public @NonNull ItemStack removeItemNoUpdate(int slot) {
        return ItemStack.EMPTY;
    }

    @Override
    public @NonNull Component getDisplayName() {
        return Component.translatable("erebus.container.composter");
    }
}
