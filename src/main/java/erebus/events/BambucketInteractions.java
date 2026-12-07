package erebus.events;

import erebus.Erebus;
import erebus.registries.data.ModDataComponents;
import erebus.registries.item.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.cauldron.CauldronInteraction;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DefaultDispenseItemBehavior;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DispensibleContainerItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.event.RegisterCauldronInteractionEvent;
import org.jspecify.annotations.NonNull;

@EventBusSubscriber(modid = Erebus.MODID)
public final class BambucketInteractions {
    private BambucketInteractions() {
    }

    @SubscribeEvent
    public static void registerCauldronInteractions(RegisterCauldronInteractionEvent.Interaction event) {
        for (String cauldron : new String[]{"empty", "water", "lava", "powder_snow"}) {
            event.register(Identifier.withDefaultNamespace(cauldron), ModItems.FILLED_BAMBUCKET.get(),
                    BambucketInteractions::fillCauldron);
        }
    }

    private static InteractionResult fillCauldron(BlockState state, Level level, BlockPos pos, Player player,
                                                  InteractionHand hand, ItemStack stack) {
        var contents = stack.get(ModDataComponents.BAMBUCKET_FLUID);
        if (contents == null) return CauldronInteraction.DEFAULT.interact(state, level, pos, player, hand, stack);

        var fluid = contents.fluid().value();
        if (fluid == Fluids.WATER) {
            return fillCauldron(level, pos, player, hand, stack,
                    Blocks.WATER_CAULDRON.defaultBlockState().setValue(LayeredCauldronBlock.LEVEL, 3), SoundEvents.BUCKET_EMPTY);
        }
        if (fluid == Fluids.LAVA) {
            if (level.getFluidState(pos.above()).is(FluidTags.WATER)) return InteractionResult.CONSUME;
            return fillCauldron(level, pos, player, hand, stack, Blocks.LAVA_CAULDRON.defaultBlockState(), SoundEvents.BUCKET_EMPTY_LAVA);
        }
        return CauldronInteraction.DEFAULT.interact(state, level, pos, player, hand, stack);
    }

    private static InteractionResult fillCauldron(Level level, BlockPos pos, Player player, InteractionHand hand,
                                                  ItemStack stack, BlockState filledState, SoundEvent sound) {
        if (!level.isClientSide()) {
            player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, ModItems.BAMBUCKET.toStack()));
            player.awardStat(Stats.FILL_CAULDRON);
            player.awardStat(Stats.ITEM_USED.get(ModItems.FILLED_BAMBUCKET.get()));
            level.setBlockAndUpdate(pos, filledState);
            level.playSound(null, pos, sound, SoundSource.BLOCKS, 1.0F, 1.0F);
            level.gameEvent(null, GameEvent.FLUID_PLACE, pos);
        }
        return InteractionResult.SUCCESS;
    }

    @SubscribeEvent
    public static void registerDispenserBehavior(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> DispenserBlock.registerBehavior(ModItems.FILLED_BAMBUCKET.get(), new DefaultDispenseItemBehavior() {
            @Override
            protected @NonNull ItemStack execute(@NonNull BlockSource source, @NonNull ItemStack stack) {
                var bucket = (DispensibleContainerItem) stack.getItem();
                var target = source.pos().relative(source.state().getValue(DispenserBlock.FACING));
                if (!bucket.emptyContents(null, source.level(), target, null, stack)) return super.execute(source, stack);

                bucket.checkExtraContent(null, source.level(), stack, target);
                return consumeWithRemainder(source, stack, ModItems.BAMBUCKET.toStack());
            }
        }));
    }
}
