package erebus.item;

import erebus.events.AntiVenomHandler;
import erebus.registries.ModFluids;
import erebus.registries.data.ModDataComponents;
import erebus.registries.item.ModConsumables;
import erebus.registries.item.ModItems;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.cow.AbstractCow;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BucketPickup;
import net.minecraft.world.level.block.LiquidBlockContainer;
import net.minecraft.world.level.block.entity.FuelValues;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.fluids.FluidStackTemplate;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

public class BamBucketItem extends BucketItem {

    public BamBucketItem(Fluid fluid, Properties properties) {
        super(fluid, properties);
    }

    static ItemStack fill(FluidResource fluid, ItemStack bucket) {
        if (drink(fluid.getFluid()) != null) return filled(fluid);
        // Keep specialized bucket actions and any item data carried by the pickup result.
        if (fluid.getFluid() instanceof FlowingFluid && bucket.getItem() instanceof BucketItem
                && (bucket.getItem().getClass() == BucketItem.class || bucket.getItem() instanceof BamBucketItem)
                && fluid.getFluid().getBucket() == bucket.getItem() && bucket.getComponentsPatch().isEmpty()) {
            return filled(fluid);
        }
        return bucket;
    }

    private static ItemStack filled(FluidResource fluid) {
        return filledTemplate(new FluidStackTemplate(fluid.typeHolder(), FluidType.BUCKET_VOLUME, fluid.getComponentsPatch())).create();
    }

    public static ItemStackTemplate filledTemplate(FluidStackTemplate contents) {
        return new ItemStackTemplate(ModItems.FILLED_BAMBUCKET,
                DataComponentPatch.builder().set(ModDataComponents.BAMBUCKET_FLUID.get(), contents).build());
    }

    public static FluidStackTemplate antiVenomContents() {
        return new FluidStackTemplate(ModFluids.ANTI_VENOM_STILL.get(), FluidType.BUCKET_VOLUME);
    }

    public static ItemStack beetleJuice() {
        return filledTemplate(beetleJuiceContents()).create();
    }

    public static FluidStackTemplate beetleJuiceContents() {
        return new FluidStackTemplate(ModFluids.BEETLE_JUICE_STILL.get(), FluidType.BUCKET_VOLUME);
    }

    private Fluid getContent(ItemStack stack) {
        var contents = stack.get(ModDataComponents.BAMBUCKET_FLUID);
        return contents != null ? contents.fluid().value() : getContent();
    }

    @Override
    public int getBurnTime(ItemStack stack, @Nullable RecipeType<?> recipeType, @NonNull FuelValues fuelValues) {
        if (stack.is(ModItems.FILLED_BAMBUCKET) && getContent(stack) == Fluids.LAVA) {
            return fuelValues.burnDuration(Items.LAVA_BUCKET.getDefaultInstance());
        }
        return super.getBurnTime(stack, recipeType, fuelValues);
    }

    private static @Nullable Consumable drink(Fluid fluid) {
        if (fluid == ModFluids.ANTI_VENOM_STILL.get()) return ModConsumables.ANTI_VENOM;
        if (fluid == NeoForgeMod.MILK.get() || fluid == ModFluids.BEETLE_JUICE_STILL.get()) return Consumables.MILK_BUCKET;
        return null;
    }

    @Override
    public @NonNull InteractionResult interactLivingEntity(ItemStack stack, @NonNull Player player, @NonNull LivingEntity target, @NonNull InteractionHand hand) {
        if (!stack.is(ModItems.BAMBUCKET) || !(target instanceof AbstractCow cow) || cow.isBaby())
            return InteractionResult.PASS;
        if (!player.level().isClientSide()) {
            var milk = filled(FluidResource.of(NeoForgeMod.MILK.get()));
            // The entity interaction checks the original stack after this method returns.
            player.setItemInHand(hand, ItemUtils.createFilledResult(stack.copy(), player, milk));
        }
        player.playSound(SoundEvents.COW_MILK, 1.0F, 1.0F);
        return InteractionResult.SUCCESS;
    }

    @Override
    public int getUseDuration(@NonNull ItemStack stack, @NonNull LivingEntity user) {
        var drink = drink(getContent(stack));
        return drink != null ? drink.consumeTicks() : super.getUseDuration(stack, user);
    }

    @Override
    public @NonNull ItemUseAnimation getUseAnimation(@NonNull ItemStack stack) {
        var drink = drink(getContent(stack));
        return drink != null ? drink.animation() : super.getUseAnimation(stack);
    }

    @Override
    public void onUseTick(@NonNull Level level, @NonNull LivingEntity user, @NonNull ItemStack stack, int ticksRemaining) {
        var drink = drink(getContent(stack));
        if (drink != null && drink.shouldEmitParticlesAndSounds(ticksRemaining)) {
            drink.emitParticlesAndSounds(user.getRandom(), user, stack, 5);
        }
    }

    @Override
    public @NonNull ItemStack finishUsingItem(@NonNull ItemStack stack, @NonNull Level level, @NonNull LivingEntity user) {
        var fluid = getContent(stack);
        var drink = drink(fluid);
        if (drink == null) return super.finishUsingItem(stack, level, user);
        if (drink == ModConsumables.ANTI_VENOM && user instanceof Player player)
            AntiVenomHandler.drink(player, AntiVenomHandler.MAX_SECONDS);
        if (fluid == ModFluids.BEETLE_JUICE_STILL.get()) BeetleJuiceBucketItem.clearInfestation(level, user);
        var remaining = drink.onConsume(level, user, stack);
        return remaining.isEmpty() ? ModItems.BAMBUCKET.toStack() : remaining;
    }

    @Override
    public @NonNull Component getName(ItemStack stack) {
        var fluid = FluidResource.of(stack.get(ModDataComponents.BAMBUCKET_FLUID));
        return fluid.isEmpty() ? super.getName(stack)
                : Component.translatable(getDescriptionId(), fluid.getHoverName());
    }

    @Override
    public boolean emptyContents(@Nullable LivingEntity user, @NonNull Level level, @NonNull BlockPos pos,
                                 @Nullable BlockHitResult hit, @Nullable ItemStack stack) {
        if (getContent() == Fluids.EMPTY && stack != null && stack.is(ModItems.FILLED_BAMBUCKET)) {
            var fluid = getContent(stack);
            return drink(fluid) == null && fluid.getBucket() instanceof BucketItem bucket && bucket != this
                    && bucket.emptyContents(user, level, pos, hit, stack);
        }
        return super.emptyContents(user, level, pos, hit, stack);
    }

    @Override
    public @NonNull InteractionResult use(@NonNull Level level, Player player, @NonNull InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        Fluid fluid = getContent(stack);
        var drink = drink(fluid);
        if (drink != null) return drink.startConsuming(player, stack, hand);
        BlockHitResult hitResult = getPlayerPOVHitResult(level, player, fluid == Fluids.EMPTY ? ClipContext.Fluid.SOURCE_ONLY : ClipContext.Fluid.NONE);
        if (hitResult.getType() == HitResult.Type.MISS) {
            return InteractionResult.PASS;
        } else if (hitResult.getType() != HitResult.Type.BLOCK) {
            return InteractionResult.PASS;
        } else {
            BlockPos pos = hitResult.getBlockPos();
            Direction direction = hitResult.getDirection();
            BlockPos directionOffsetPos = pos.relative(direction);
            if (level.mayInteract(player, pos) && player.mayUseItemAt(directionOffsetPos, direction, stack)) {
                if (fluid == Fluids.EMPTY) {
                    BlockState state = level.getBlockState(pos);
                    if (state.getBlock() instanceof BucketPickup bucketPickupBlock) {
                        ItemStack taken = bucketPickupBlock.pickupBlock(player, level, pos, state);
                        if (!taken.isEmpty()) {
                            player.awardStat(Stats.ITEM_USED.get(this));
                            bucketPickupBlock.getPickupSound(state).ifPresent((soundEvent) -> player.playSound(soundEvent, 1.0F, 1.0F));
                            level.gameEvent(player, GameEvent.FLUID_PICKUP, pos);
                            ItemStack filled = taken.getItem() instanceof BucketItem bucket
                                    ? fill(FluidResource.of(bucket.getContent()), taken) : taken;
                            ItemStack result = ItemUtils.createFilledResult(stack, player, filled);
                            if (!level.isClientSide()) {
                                CriteriaTriggers.FILLED_BUCKET.trigger((ServerPlayer) player, taken);
                            }

                            return InteractionResult.SUCCESS.heldItemTransformedTo(result);
                        }
                    }

                    return InteractionResult.FAIL;
                } else {
                    BlockState clicked = level.getBlockState(pos);
                    BlockPos placePos = fluid == Fluids.WATER && clicked.getBlock() instanceof LiquidBlockContainer container
                            && container.canPlaceLiquid(player, level, pos, clicked, fluid) ? pos : directionOffsetPos;
                    if (this.emptyContents(player, level, placePos, hitResult, stack)) {
                        this.checkExtraContent(player, level, stack, placePos);
                        if (player instanceof ServerPlayer) {
                            CriteriaTriggers.PLACED_BLOCK.trigger((ServerPlayer) player, placePos, stack);
                        }

                        player.awardStat(Stats.ITEM_USED.get(this));
                        ItemStack remainder = player.hasInfiniteMaterials() ? stack : ModItems.BAMBUCKET.toStack();
                        return InteractionResult.SUCCESS.heldItemTransformedTo(ItemUtils.createFilledResult(stack, player, remainder));
                    } else {
                        return InteractionResult.FAIL;
                    }
                }
            } else {
                return InteractionResult.FAIL;
            }
        }
    }
}
