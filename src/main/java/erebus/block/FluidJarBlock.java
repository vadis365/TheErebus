package erebus.block;

import com.mojang.serialization.MapCodec;
import erebus.block.entity.FluidJarBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.fluid.FluidUtil;
import net.neoforged.neoforge.transfer.access.ItemAccess;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import org.jspecify.annotations.NonNull;

public class FluidJarBlock extends BaseEntityBlock {

    public static final MapCodec<FluidJarBlock> CODEC = simpleCodec(FluidJarBlock::new);

    public FluidJarBlock(Properties properties) {
        super(properties);
    }

    @Nonnull
    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    public BlockEntity newBlockEntity(@Nonnull BlockPos pos, @Nonnull BlockState state) {
        return new FluidJarBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level pLevel, @Nonnull BlockState pState, @Nonnull BlockEntityType<T> pBlockEntityType) {
        return pLevel.isClientSide() ? null : FluidJarBlockEntity::serverTick;
    }

    @Nonnull
    @Override
    public RenderShape getRenderShape(@Nonnull BlockState state) {
        return RenderShape.MODEL;
    }

    @Nonnull
    @Override
    public InteractionResult useItemOn(@NonNull ItemStack stack, @NonNull BlockState state, @NonNull Level world, @NonNull BlockPos pos, @NonNull Player player, @NonNull InteractionHand hand, @NonNull BlockHitResult hit) {
        if (hand == InteractionHand.MAIN_HAND && !isFluidContainer(stack) && isFluidContainer(player.getOffhandItem()))
            return InteractionResult.PASS;
        if (world.isClientSide())
            return InteractionResult.SUCCESS;
        BlockEntity tileentity = world.getBlockEntity(pos);
        if (tileentity instanceof FluidJarBlockEntity) {
            ResourceHandler<FluidResource> handler = world.getCapability(Capabilities.Fluid.BLOCK, pos, hit.getDirection());
            if (handler != null) {
                if (player.getItemInHand(hand).isEmpty() || !FluidUtil.interactWithFluidHandler(player, hand, world, pos, hit.getDirection(), null)) {
                    FluidResource resource = handler.getResource(0);
                    player.sendOverlayMessage(resource.isEmpty()
                            ? Component.translatable("message.erebus.fluid_jar.empty", FluidJarBlockEntity.MAX_CAPACITY)
                            : Component.translatable("message.erebus.fluid_jar.filled", resource.getHoverName(),
                                    handler.getAmountAsInt(0), FluidJarBlockEntity.MAX_CAPACITY));
                }
            }
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }

    static boolean isFluidContainer(ItemStack stack) {
        return !stack.isEmpty() && ItemAccess.forStack(stack).oneByOne().getCapability(Capabilities.Fluid.ITEM) != null;
    }
}
