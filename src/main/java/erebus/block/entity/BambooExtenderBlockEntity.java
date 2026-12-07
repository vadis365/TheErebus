package erebus.block.entity;

import erebus.block.bamboo.BambooBridge;
import erebus.block.bamboo.BambooExtender;
import erebus.inventory.server.BambooExtenderMenu;
import erebus.registries.blocks.ModBlockEntities;
import erebus.registries.blocks.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import java.util.UUID;
import org.jspecify.annotations.NonNull;

public class BambooExtenderBlockEntity extends BlockEntityInventoryHelper implements MenuProvider {
    private boolean extending;
    private Direction deployedDirection = Direction.NORTH;
    private int deployedLength;
    private UUID deployment = UUID.randomUUID();
    private boolean checkSavedDirection;

    public BambooExtenderBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.BAMBOO_EXTENDER.get(), 6, pos, state);
    }

    public static <T extends BlockEntity> void serverTick(Level level, BlockPos pos, BlockState state, T entity) {
        if (!(entity instanceof BambooExtenderBlockEntity tile)) return;
        Direction facing = state.getValue(BambooExtender.FACING);
        tile.setExtending(state.getValue(BambooExtender.POWERED));
        if (tile.checkSavedDirection) {
            tile.resolveSavedDirection(level, pos);
            tile.checkSavedDirection = false;
        }
        if (tile.deployedLength > 0 && (!tile.extending || tile.deployedDirection != facing)) {
            tile.retract(level, pos);
        } else if (tile.extending) {
            tile.extend(level, pos, facing);
        }
    }

    private void extend(Level level, BlockPos pos, Direction direction) {
        BlockState extension = extensionState(direction);
        int distance = 1;
        while (distance <= deployedLength) {
            BlockPos segment = pos.relative(direction, distance);
            if (!available(level, segment)) return;
            if (!isOwnedSegment(level, segment, extension, distance)) break;
            distance++;
        }
        BlockPos target = pos.relative(direction, distance);
        if (!available(level, target) || !level.getBlockState(target).canBeReplaced() || level.getBlockEntity(target) != null) return;
        for (ItemStack stack : getItems()) {
            if (!stack.is(extension.getBlock().asItem())) continue;
            if (level.setBlock(target, extension, 3) && level.getBlockEntity(target) instanceof BambooExtensionBlockEntity segment) {
                if (deployedLength == 0) deployment = UUID.randomUUID();
                segment.setExtender(deployment, distance);
                stack.shrink(1);
                deployedDirection = direction;
                deployedLength = Math.max(distance, deployedLength);
                setChanged();
                var sound = extension.getSoundType();
                level.playSound(null, target, sound.getBreakSound(), SoundSource.BLOCKS, (sound.getVolume() + 1F) / 2F, sound.getPitch() * 0.8F);
            }
            return;
        }
    }

    private void resolveSavedDirection(Level level, BlockPos pos) {
        if (hasOwnedSegment(level, pos, deployedDirection)) return;
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            if (direction != deployedDirection && hasOwnedSegment(level, pos, direction)) {
                deployedDirection = direction;
                setChanged();
                return;
            }
        }
    }

    private boolean hasOwnedSegment(Level level, BlockPos pos, Direction direction) {
        var state = extensionState(direction);
        for (int distance = 1; distance <= deployedLength; distance++) {
            var segment = pos.relative(direction, distance);
            if (!available(level, segment)) break;
            if (isOwnedSegment(level, segment, state, distance)) return true;
        }
        return false;
    }

    private void retract(Level level, BlockPos pos) {
        BlockPos tip = pos.relative(deployedDirection, deployedLength);
        if (!available(level, tip)) return;
        BlockState extension = extensionState(deployedDirection);
        if (!isOwnedSegment(level, tip, extension, deployedLength)) {
            deployedLength--;
            setChanged();
            return;
        }

        ItemStack recovered = new ItemStack(extension.getBlock());
        for (int slot = 0; slot < getContainerSize(); slot++) {
            ItemStack stack = getItem(slot);
            if (!stack.isEmpty() && (!ItemStack.isSameItemSameComponents(stack, recovered) || stack.getCount() >= stack.getMaxStackSize())) continue;
            if (level.setBlock(tip, Blocks.AIR.defaultBlockState(), 3)) {
                deployedLength--;
                if (stack.isEmpty()) setItem(slot, recovered);
                else {
                    stack.grow(1);
                    setChanged();
                }
                level.levelEvent(null, 2001, tip, Block.getId(extension));
            }
            return;
        }
    }

    private boolean isOwnedSegment(Level level, BlockPos segment, BlockState state, int distance) {
        return level.getBlockState(segment) == state
                && level.getBlockEntity(segment) instanceof BambooExtensionBlockEntity blockEntity
                && blockEntity.belongsTo(deployment, distance);
    }

    private static BlockState extensionState(Direction direction) {
        BlockState state = direction.getAxis().isVertical() ? ModBlocks.BAMBOO_NERD_POLE.get().defaultBlockState()
                : ModBlocks.BAMBOO_BRIDGE.get().defaultBlockState().setValue(BambooBridge.FACING, direction);
        return state.setValue(BambooExtender.DEPLOYED, true);
    }

    private static boolean available(Level level, BlockPos pos) {
        return !level.isOutsideBuildHeight(pos) && level.getWorldBorder().isWithinBounds(pos) && level.hasChunkAt(pos);
    }

    public void setExtending(boolean value) {
        if (extending != value) {
            extending = value;
            setChanged();
        }
    }

    @Override
    public void saveAdditional(@NonNull ValueOutput output) {
        super.saveAdditional(output);
        output.putBoolean("extending", extending);
        if (deployedLength > 0) {
            output.putInt("deployed_length", deployedLength);
            output.store("deployment", UUIDUtil.CODEC, deployment);
            output.store("facing_at_save", Direction.CODEC, getBlockState().getValue(BambooExtender.FACING));
            output.store("deployed_direction", Direction.CODEC, deployedDirection);
        }
    }

    @Override
    public void loadAdditional(@NonNull ValueInput input) {
        super.loadAdditional(input);
        extending = input.getBooleanOr("extending", false);
        deployedLength = Math.max(0, input.getIntOr("deployed_length", 0));
        var facing = getBlockState().getValue(BambooExtender.FACING);
        var savedFacing = input.read("facing_at_save", Direction.CODEC).orElse(facing);
        deployedDirection = input.read("deployed_direction", Direction.CODEC).orElse(savedFacing);
        checkSavedDirection = deployedLength > 0 && deployedDirection != savedFacing && deployedDirection.getAxis().isHorizontal();
        if (deployedDirection == savedFacing) deployedDirection = facing;
        deployment = input.read("deployment", UUIDUtil.CODEC).orElseGet(UUID::randomUUID);
    }

    @Override
    public boolean stillValid(@NonNull Player player) {
        return Container.stillValidBlockEntity(this, player);
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return stack.is(ModBlocks.BAMBOO_NERD_POLE.asItem()) || stack.is(ModBlocks.BAMBOO_BRIDGE.asItem());
    }

    @Override
    public boolean canPlaceItemThroughFace(int slot, @NonNull ItemStack stack, Direction side) {
        return canPlaceItem(slot, stack);
    }

    @Override
    public boolean canTakeItemThroughFace(int slot, @NonNull ItemStack stack, @NonNull Direction side) {
        return true;
    }

    @Override
    public @NonNull ItemStack removeItemNoUpdate(int slot) {
        return ContainerHelper.takeItem(getItems(), slot);
    }

    @Override
    public @NonNull Component getDisplayName() {
        return Component.translatable("erebus.container.bamboo_extender");
    }

    @Override
    public AbstractContainerMenu createMenu(int id, @NonNull Inventory inventory, @NonNull Player player) {
        return new BambooExtenderMenu(id, inventory, this);
    }
}
