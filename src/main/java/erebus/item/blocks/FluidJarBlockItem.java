package erebus.item.blocks;

import erebus.registries.data.ModDataComponents;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import org.jspecify.annotations.NonNull;

import java.util.function.Consumer;

public class FluidJarBlockItem extends BlockItem {
    private final int capacity;

    public FluidJarBlockItem(Block blockIn, int capacity, Properties builder) {
        super(blockIn, builder);
        this.capacity = capacity;
    }

    @Override
    public void appendHoverText(ItemStack stack, @NonNull TooltipContext context, @NonNull TooltipDisplay display, @NonNull Consumer<Component> builder, @NonNull TooltipFlag tooltipFlag) {
        FluidStack fluid = stack.getOrDefault(ModDataComponents.FLUID, FluidResource.EMPTY).toStack(stack.getOrDefault(ModDataComponents.FLUID_AMOUNT, FluidType.BUCKET_VOLUME));
        if (!fluid.isEmpty()) {
            builder.accept(Component.translatable("tooltip.erebus.fluid_jar.contents", fluid.getHoverName()).withStyle(ChatFormatting.GREEN));
            builder.accept(Component.translatable("tooltip.erebus.fluid_jar.volume", fluid.getAmount(), capacity).withStyle(ChatFormatting.BLUE));
        } else {
            builder.accept(Component.translatable("tooltip.erebus.fluid_jar.capacity", capacity, capacity / FluidType.BUCKET_VOLUME)
                    .withStyle(ChatFormatting.BLUE));
        }
    }

}
