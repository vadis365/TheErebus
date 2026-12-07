package erebus.item.blocks;

import erebus.block.bamboo.BambooCrateBlock;
import erebus.block.types.EnumCrateType;
import erebus.registries.blocks.ModBlocks;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.entity.FuelValues;
import org.jspecify.annotations.Nullable;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.NonNull;

import java.util.function.Consumer;

public class BambooCrateItem extends BlockItem {

    public BambooCrateItem(Block blockIn, Properties builder) {
        super(blockIn, builder);
    }

    @Override
    public boolean canFitInsideContainerItems(@NonNull ItemStack stack) {
        return false;
    }

    @Override
    public int getBurnTime(ItemStack stack, @Nullable RecipeType<?> recipeType, @NonNull FuelValues fuels) {
        return stack.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).nonEmptyItems().iterator().hasNext()
                ? 0 : super.getBurnTime(stack, recipeType, fuels);
    }

    @Override
    public void appendHoverText(ItemStack stack, @NonNull TooltipContext context, @NonNull TooltipDisplay display, Consumer<Component> builder, @NonNull TooltipFlag tooltipFlag) {
        builder.accept(Component.translatable("tooltip.erebus.bamboo_crate.storage"));
        if (stack.has(DataComponents.CONTAINER)) {
            ItemContainerContents contents = stack.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY);
            for (int i = 0; i < contents.getSlots(); i++) {
                var item = contents.getStackInSlot(i);
                if (!item.isEmpty()) builder.accept(Component.translatable("tooltip.erebus.bamboo_crate.slot",
                        i + 1, item.getHoverName(), item.getCount()).withStyle(ChatFormatting.GREEN));
            }
        }
    }

    @Override
    protected boolean canPlace(BlockPlaceContext context, @NonNull BlockState state) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        for (Direction dir : Direction.values()) {
            BlockState state2 = level.getBlockState(pos.offset(dir.getStepX(), dir.getStepY(), dir.getStepZ()));
            if (state2.is(ModBlocks.BAMBOO_CRATE.get())) {
                EnumCrateType type = state2.getValue(BambooCrateBlock.CRATE_TYPE);
                if (type != EnumCrateType.DEFAULT)
                    return false;
                if (level.getBlockState(pos.offset(dir.getOpposite().getStepX(), dir.getOpposite().getStepY(), dir.getOpposite().getStepZ())).is(ModBlocks.BAMBOO_CRATE.get()))
                    return false;
            }
        }
        return super.canPlace(context, state);
    }
}
