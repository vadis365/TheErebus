package erebus.inventory.server;

import erebus.block.bamboo.BambooCrateBlock;
import erebus.block.entity.BambooCrateBlockEntity;
import erebus.block.types.EnumCrateType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.transfer.CombinedResourceHandler;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.VanillaContainerWrapper;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;

public final class ColossalCrateInventory implements WorldlyContainer {
    private static final List<BlockPos> OFFSETS = List.of(
            new BlockPos(1, 0, 0), new BlockPos(1, 0, 1), new BlockPos(0, 0, 1),
            new BlockPos(1, 1, 0), new BlockPos(1, 1, 1), new BlockPos(0, 1, 1),
            new BlockPos(0, 1, 0), BlockPos.ZERO);
    private static final int[] SLOTS = IntStream.range(0, OFFSETS.size() * BambooCrateBlockEntity.SLOT_COUNT).toArray();
    private final Level level;
    private final BlockPos anchor;
    private final List<BambooCrateBlockEntity> crates;

    private ColossalCrateInventory(Level level, BlockPos anchor, List<BambooCrateBlockEntity> crates) {
        this.level = level;
        this.anchor = anchor.immutable();
        this.crates = crates;
    }

    public static @Nullable ColossalCrateInventory find(Level level, BlockPos anchor) {
        List<BambooCrateBlockEntity> crates = new ArrayList<>(OFFSETS.size());
        for (var offset : OFFSETS) {
            var pos = anchor.offset(offset);
            if (!level.isLoaded(pos) || !(level.getBlockEntity(pos) instanceof BambooCrateBlockEntity crate)
                    || crate.isRemoved() || !isPartOf(crate, anchor)) return null;
            crates.add(crate);
        }
        return new ColossalCrateInventory(level, anchor, crates);
    }

    private static boolean isPartOf(BambooCrateBlockEntity crate, BlockPos anchor) {
        var type = crate.getBlockState().getValue(BambooCrateBlock.CRATE_TYPE);
        return type != EnumCrateType.DEFAULT && BambooCrateBlock.getAnchor(crate.getBlockPos(), type).equals(anchor);
    }

    public ResourceHandler<ItemResource> itemHandler() {
        return new CombinedResourceHandler<>(crates.stream().map(VanillaContainerWrapper::of).toList());
    }

    @Override
    public int getContainerSize() {
        return SLOTS.length;
    }

    @Override
    public int getMaxStackSize() {
        return crates.getFirst().getMaxStackSize();
    }

    private BambooCrateBlockEntity crate(int slot) {
        return crates.get(slot / BambooCrateBlockEntity.SLOT_COUNT);
    }

    private int localSlot(int slot) {
        return slot % BambooCrateBlockEntity.SLOT_COUNT;
    }

    @Override
    public @NonNull ItemStack getItem(int slot) {
        return crate(slot).getItem(localSlot(slot));
    }

    @Override
    public @NonNull ItemStack removeItem(int slot, int count) {
        return crate(slot).removeItem(localSlot(slot), count);
    }

    @Override
    public @NonNull ItemStack removeItemNoUpdate(int slot) {
        return crate(slot).removeItemNoUpdate(localSlot(slot));
    }

    @Override
    public void setItem(int slot, @NonNull ItemStack stack) {
        crate(slot).setItem(localSlot(slot), stack);
    }

    @Override
    public void setChanged() {
        crates.forEach(BambooCrateBlockEntity::setChanged);
    }

    @Override
    public boolean stillValid(Player player) {
        if (player.level() != level || player.distanceToSqr(anchor.getCenter()) > 64) return false;
        for (var crate : crates) {
            var pos = crate.getBlockPos();
            if (crate.isRemoved() || !isPartOf(crate, anchor) || !level.isLoaded(pos)
                    || level.getBlockEntity(pos) != crate) return false;
        }
        return true;
    }

    @Override
    public boolean isEmpty() {
        return crates.stream().allMatch(BambooCrateBlockEntity::isEmpty);
    }

    @Override
    public void clearContent() {
        crates.forEach(BambooCrateBlockEntity::clearContent);
        setChanged();
    }

    @Override
    public int @NonNull [] getSlotsForFace(@NonNull Direction direction) {
        return SLOTS;
    }

    @Override
    public boolean canPlaceItemThroughFace(int slot, @NonNull ItemStack stack, @Nullable Direction direction) {
        return crate(slot).canPlaceItemThroughFace(localSlot(slot), stack, direction);
    }

    @Override
    public boolean canTakeItemThroughFace(int slot, @NonNull ItemStack stack, @NonNull Direction direction) {
        return crate(slot).canTakeItemThroughFace(localSlot(slot), stack, direction);
    }
}
