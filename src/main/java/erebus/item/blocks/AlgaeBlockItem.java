package erebus.item.blocks;

import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.PlaceOnWaterBlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Block;
import org.jspecify.annotations.NonNull;

public class AlgaeBlockItem extends PlaceOnWaterBlockItem {
    public AlgaeBlockItem(Block algae, Properties properties) {
        super(algae, properties);
    }

    @Override
    public @NonNull InteractionResult useOn(@NonNull UseOnContext context) {
        var result = place(new BlockPlaceContext(context));
        return result.consumesAction() ? result : InteractionResult.PASS;
    }
}
