package erebus.mixin;

import erebus.registries.item.ModItems;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractFurnaceBlockEntity.class)
abstract class FurnaceBambucketMixin {
    @Inject(method = "canTakeItemThroughFace", at = @At("HEAD"), cancellable = true)
    private void allowEmptyBambucketExtraction(int slot, ItemStack stack, Direction side, CallbackInfoReturnable<Boolean> result) {
        if (slot == 1 && side == Direction.DOWN && stack.is(ModItems.BAMBUCKET)) result.setReturnValue(true);
    }
}
