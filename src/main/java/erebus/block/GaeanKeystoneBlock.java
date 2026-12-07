package erebus.block;

import com.mojang.serialization.MapCodec;
import erebus.block.entity.ErebusPortalBlockEntity;
import erebus.block.entity.GaeanKeystoneBlockEntity;
import erebus.registries.blocks.ModBlocks;
import erebus.registries.item.ModItems;
import erebus.utils.AdvancedBlockPos;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jspecify.annotations.NonNull;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;

public class GaeanKeystoneBlock extends BaseEntityBlock {

    public static final MapCodec<GaeanKeystoneBlock> CODEC = simpleCodec(GaeanKeystoneBlock::new);
    public static final BooleanProperty ACTIVE = BooleanProperty.create("active");
    private static final int LEAF_SEARCH = 8;
    private static final int MAX_PORTAL_SIZE = 81;

    public GaeanKeystoneBlock(Properties properties) {
        super(properties);

        registerDefaultState(getStateDefinition().any()
                .setValue(ACTIVE, false)
        );
    }

    @Override
    protected @NotNull RenderShape getRenderShape(@NotNull BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(ACTIVE);
    }

    @Override
    protected @NotNull MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(@NotNull BlockPos pos, @NotNull BlockState state) {
        return new GaeanKeystoneBlockEntity(pos, state);
    }

    @Override
    protected @NotNull InteractionResult useItemOn(@NotNull ItemStack stack, @NonNull BlockState state, @NotNull Level level, @NotNull BlockPos pos, @NotNull Player player, @NotNull InteractionHand hand, @NotNull BlockHitResult hitResult) {
        if (level.isClientSide()) {
            return (state.getValue(ACTIVE) ? stack.isEmpty() : stack.is(ModItems.PORTAL_ACTIVATOR))
                    ? InteractionResult.SUCCESS : InteractionResult.PASS;
        }
        if (!(level.getBlockEntity(pos) instanceof GaeanKeystoneBlockEntity keystone)) return InteractionResult.PASS;
        if (state.getValue(ACTIVE)) {
            if (!stack.isEmpty()) return InteractionResult.PASS;
            if (!level.setBlockAndUpdate(pos, state.setValue(ACTIVE, false))) return InteractionResult.FAIL;
            keystone.removePortal();
            player.setItemInHand(hand, keystone.takeStaff());
            return InteractionResult.SUCCESS;
        }

        if (stack.isEmpty() || stack.getItem() != ModItems.PORTAL_ACTIVATOR.asItem()) {
            return InteractionResult.PASS;
        }

        if (!makePortal(level, keystone)) return InteractionResult.FAIL;
        keystone.storeStaff(stack.split(1));
        return InteractionResult.SUCCESS;
    }

    private boolean makePortal(Level level, GaeanKeystoneBlockEntity blockEntity) {
        var pos = blockEntity.getBlockPos();
        AdvancedBlockPos keystone = new AdvancedBlockPos(level, pos);
        AdvancedBlockPos min = keystone.add(-LEAF_SEARCH, -LEAF_SEARCH, -LEAF_SEARCH);
        AdvancedBlockPos max = keystone.add(LEAF_SEARCH, LEAF_SEARCH, LEAF_SEARCH);
        HashSet<AdvancedBlockPos> badLeaves = new HashSet<>();
        HashSet<AdvancedBlockPos> contig = new HashSet<>();

        keystone.iterateCube(min, max, at -> {
            if (!at.isLoaded() || !at.isLeaf()) {
                return false;
            }
            if (badLeaves.contains(at)) {
                return false;
            }

            if (visitLeaves(at, contig, badLeaves) && contig.size() < MAX_PORTAL_SIZE) {
                return true;
            }

            badLeaves.addAll(contig);
            contig.clear();
            return false;
        });

        if (contig.isEmpty()) {
            return false;
        }

        // Install the complete plane before notifying neighbors, as in the original leaf conversion.
        var replacedLeaves = new LinkedHashMap<BlockPos, BlockState>();
        for (AdvancedBlockPos at : contig) {
            var portalPos = new BlockPos(at.getX(), at.getY(), at.getZ());
            var leaves = level.getBlockState(portalPos);
            if (level.setBlock(portalPos, ModBlocks.PORTAL.get().defaultBlockState(), Block.UPDATE_CLIENTS)) {
                replacedLeaves.put(portalPos, leaves);
                if (level.getBlockEntity(portalPos) instanceof ErebusPortalBlockEntity portal) {
                    portal.setKeystone(pos);
                    continue;
                }
            }
            replacedLeaves.forEach((placed, original) -> level.setBlock(placed, original, Block.UPDATE_CLIENTS));
            return false;
        }
        if (!level.setBlockAndUpdate(pos, blockEntity.getBlockState().setValue(ACTIVE, true))) {
            replacedLeaves.forEach((placed, original) -> level.setBlock(placed, original, Block.UPDATE_CLIENTS));
            return false;
        }
        blockEntity.setPortalBlocks(replacedLeaves.keySet());
        for (var at : replacedLeaves.keySet()) {
            level.updateNeighborsAt(at, ModBlocks.PORTAL.get());
        }
        return true;
    }

    private boolean visitLeaves(AdvancedBlockPos start, HashSet<AdvancedBlockPos> contig, HashSet<AdvancedBlockPos> invalidLeaves) {
        ArrayList<AdvancedBlockPos> frontier = new ArrayList<>();
        frontier.add(start);

        while (!frontier.isEmpty()) {
            AdvancedBlockPos at = frontier.removeLast();

            for (AdvancedBlockPos pos : at.neighbors()) {
                if (!pos.isLoaded() || !pos.isLeaf()) {
                    continue;
                }
                if (invalidLeaves.contains(pos)) {
                    return false;
                }
                if (contig.add(pos)) {
                    if (contig.size() >= MAX_PORTAL_SIZE || !pos.isValidLeafPortal()) {
                        invalidLeaves.addAll(frontier);
                        return false;
                    }
                    frontier.add(pos);
                }
            }
        }

        return true;
    }
}
