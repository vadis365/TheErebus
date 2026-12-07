package erebus.block.entity;

import erebus.inventory.server.BlenderMenu;
import erebus.recipes.smoothie.SmoothieRecipe;
import erebus.recipes.smoothie.SmoothieRecipeInput;
import erebus.registries.ModCustomRecipes;
import erebus.registries.ModFluids;
import erebus.registries.blocks.ModBlockEntities;
import erebus.registries.data.ModDataComponents;
import erebus.registries.item.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.ARGB;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeMap;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.fluid.FluidStacksResourceHandler;
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jspecify.annotations.NonNull;

import javax.annotation.Nonnull;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class BlenderBlockEntity extends BlockEntityInventoryHelper implements MenuProvider {

    public static final int TANK_COUNT = 4;
    public static final int TANK_CAPACITY = FluidType.BUCKET_VOLUME * 8;
    public static final int BLEND_TICKS = 432;
    public static final int EMPTY_PITCHER = -1;
    public static final int DATA_PROGRESS = 0;
    public static final int DATA_FINISHED = 1;
    public static final int DATA_COUNT = 2;
    public static final int VESSEL_SLOT = 4;
    private static final int DEFAULT_BLEND_COLOR = 0x91BDD8;
    public final FluidStacksResourceHandler tanks = new FluidStacksResourceHandler(TANK_COUNT, TANK_CAPACITY) {
        @Override
        protected void onContentsChanged(int index, @NonNull FluidStack previous) {
            setChanged();
            needsClientUpdate = true;
        }
    };
    public final RecipeManager.CachedCheck<SmoothieRecipeInput, SmoothieRecipe> quickCheck = RecipeManager.createCheck(ModCustomRecipes.SMOOTHIE_RECIPE.get());
    private final ContainerData data = new ContainerData() {
        public int get(int index) {
            return index == DATA_FINISHED ? (hasFinishedOutput() ? 1 : 0) : progress;
        }

        public void set(int index, int value) {
            if (index == DATA_FINISHED) finished = value != 0;
            else progress = value;
        }

        public int getCount() {
            return DATA_COUNT;
        }
    };
    private int progress = 0;
    private final SnapshotJournal<OutputState> outputJournal = new SnapshotJournal<>() {
        @Override
        protected OutputState createSnapshot() {
            return new OutputState(finished, remainders.clone());
        }

        @Override
        protected void revertToSnapshot(OutputState snapshot) {
            finished = snapshot.finished();
            System.arraycopy(snapshot.remainders(), 0, remainders, 0, remainders.length);
        }
    };

    private record OutputState(boolean finished, ItemStack[] remainders) {}

    private boolean finished;
    private final ItemStack[] remainders = new ItemStack[VESSEL_SLOT];
    private int prevProgress = 0;
    private boolean needsClientUpdate;
    private int clientBlendTicks;
    private int pitcherColor = EMPTY_PITCHER;
    private List<ItemStack> pitcherIngredients = List.of();
    private @Nullable ResourceKey<Recipe<?>> activeRecipe;

    public BlenderBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.BLENDER.get(), 5, pos, state);
    }

    public static <T extends BlockEntity> void tick(Level level, BlockPos pos, BlockState blockState, T entity) {
        if (!(entity instanceof BlenderBlockEntity blender)) return;
        if (level.isClientSide()) {
            blender.prevProgress = blender.progress;
            blender.tickBlendEffects(level, pos);
            return;
        }
        for (int slot = 0; slot < VESSEL_SLOT; slot++) {
            if (blender.getItem(slot).isEmpty()) blender.remainders[slot] = null;
        }
        var input = blender.recipeInput();
        var match = blender.hasFinishedOutput() ? null : blender.quickCheck.getRecipeFor(input, (ServerLevel) level).orElse(null);
        var recipe = match != null ? match.id() : null;
        int previousProgress = blender.progress;
        boolean recipeChanged = !Objects.equals(blender.activeRecipe, recipe);
        if (recipeChanged || match == null) {
            blender.activeRecipe = recipe;
            blender.progress = 0;
        }
        if (match != null && ++blender.progress >= BLEND_TICKS) {
            blender.craft(match.value(), input);
            blender.progress = 0;
        }
        blender.updatePitcher(match != null && blender.isBlending() ? match.value() : null, input);
        if (recipeChanged || previousProgress != blender.progress) blender.setChanged();
        if (blender.needsClientUpdate || recipeChanged || (previousProgress > 0) != blender.isBlending()) {
            blender.needsClientUpdate = false;
            level.sendBlockUpdated(pos, blockState, blockState, Block.UPDATE_CLIENTS);
        }
    }

    private void updatePitcher(@Nullable SmoothieRecipe recipe, SmoothieRecipeInput input) {
        int color = finishedPitcherColor();
        List<ItemStack> ingredients = List.of();
        if (recipe != null) {
            color = blendColor(recipe.getResult());
            int[] consumed = recipe.itemConsumption(input);
            if (consumed != null) {
                ingredients = new ArrayList<>();
                for (int slot = 0; slot < consumed.length - 1; slot++) {
                    for (int count = 0; count < consumed[slot]; count++) {
                        ingredients.add(input.getItem(slot).copyWithCount(1));
                    }
                }
            }
        }
        if (pitcherColor != color || !ItemStack.listMatches(pitcherIngredients, ingredients)) {
            pitcherColor = color;
            pitcherIngredients = ingredients;
            needsClientUpdate = true;
        }
    }

    private int finishedPitcherColor() {
        return hasFinishedOutput() ? blendColor(getItem(VESSEL_SLOT)) : EMPTY_PITCHER;
    }

    private static int blendColor(ItemInstance result) {
        Integer color = result.get(ModDataComponents.BLEND_COLOR.get());
        if (color != null) return color;
        if (FluidResource.of(result.get(ModDataComponents.BAMBUCKET_FLUID.get())).is(ModFluids.ANTI_VENOM_STILL.get())) {
            return ModItems.ANTI_VENOM_BOTTLE.get().components().getOrDefault(ModDataComponents.BLEND_COLOR.get(), DEFAULT_BLEND_COLOR);
        }
        return DEFAULT_BLEND_COLOR;
    }

    private void tickBlendEffects(Level level, BlockPos pos) {
        if (!isBlending()) return;
        clientBlendTicks = Math.min(clientBlendTicks + 1, BLEND_TICKS);
        if (pitcherColor == EMPTY_PITCHER) return;

        float progress = getBlendFraction(0);
        int interval = progress < 0.4F ? 5 : progress < 0.75F ? 3 : 2;
        if (level.getGameTime() % interval != 0) return;

        var random = level.getRandom();
        double x = pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.12;
        double y = pos.getY() + 1.43 + random.nextDouble() * 0.08;
        double z = pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.12;
        int foamColor = ARGB.srgbLerp(0.65F, ARGB.opaque(pitcherColor), -1) & 0xFFFFFF;
        level.addParticle(new DustParticleOptions(foamColor, 0.13F), x, y, z, 0, 0.04, 0);
    }

    private SmoothieRecipeInput recipeInput() {
        var fluids = new ArrayList<FluidStack>();
        for (int tank = 0; tank < TANK_COUNT; tank++) fluids.add(tanks.getResource(tank).toStack(tanks.getAmountAsInt(tank)));
        var ingredients = new ArrayList<>(getItems());
        for (int slot = 0; slot < VESSEL_SLOT; slot++) {
            if (isRemainder(slot, ingredients.get(slot))) ingredients.set(slot, ItemStack.EMPTY);
        }
        return new SmoothieRecipeInput(fluids, ingredients);
    }

    private void craft(SmoothieRecipe recipe, SmoothieRecipeInput input) {
        int[] items = recipe.itemConsumption(input);
        int[] fluids = recipe.fluidConsumption(input);
        if (items == null || fluids == null) return;
        ItemStack result = recipe.assemble(input);
        if (result.isEmpty()) return;
        try (Transaction transaction = Transaction.openRoot()) {
            for (int tank = 0; tank < fluids.length; tank++) {
                int amount = fluids[tank];
                if (amount > 0 && tanks.extract(tank, tanks.getResource(tank), amount, transaction) != amount) return;
            }
            transaction.commit();
        }
        for (int slot = 0; slot < VESSEL_SLOT; slot++) {
            if (items[slot] == 0) continue;
            var ingredient = getItem(slot);
            var remainder = ingredient.getCraftingRemainder();
            ingredient.shrink(items[slot]);
            if (remainder != null) {
                for (int count = 0; count < items[slot]; count++) returnRemainder(slot, remainder.create());
            }
        }
        setItem(VESSEL_SLOT, result);
        finished = true;
        setChanged();
    }

    private void returnRemainder(int slot, ItemStack remainder) {
        var stack = getItem(slot);
        if (stack.isEmpty()) {
            setItem(slot, remainder);
            remainders[slot] = remainder.copyWithCount(1);
            return;
        }
        if (isRemainder(slot, stack) && ItemStack.isSameItemSameComponents(stack, remainder)) {
            int moved = Math.min(remainder.getCount(), super.getMaxStackSize(stack) - stack.getCount());
            if (moved > 0) {
                stack.grow(moved);
                remainder.shrink(moved);
            }
        }
        if (!remainder.isEmpty()) Block.popResource(getLevel(), worldPosition, remainder);
    }

    @Override
    public void setItem(int index, ItemStack stack) {
        clearOutputState(index, stack);
        super.setItem(index, stack);
    }

    @Override
    public void setItem(int index, @NonNull ItemStack stack, boolean insideTransaction) {
        if (insideTransaction) getItems().set(index, stack);
        else setItem(index, stack);
    }

    @Override
    public void onTransfer(int index, int amount, @NonNull TransactionContext transaction) {
        var stack = getItem(index);
        if (index == VESSEL_SLOT && amount < 0 && !stack.isEmpty()) return;
        outputJournal.updateSnapshots(transaction);
        clearOutputState(index, stack);
    }

    private void clearOutputState(int index, ItemStack stack) {
        if (index == VESSEL_SLOT) finished = false;
        else if (!isRemainder(index, stack)) remainders[index] = null;
    }

    private boolean isRemainder(int slot, ItemStack stack) {
        return remainders[slot] != null && ItemStack.isSameItemSameComponents(remainders[slot], stack);
    }

    private boolean hasFinishedOutput() {
        return finished && !getItem(VESSEL_SLOT).isEmpty();
    }

    @Override
    public boolean stillValid(@NonNull Player player) {
        return Container.stillValidBlockEntity(this, player);
    }

    @Override
    public int getMaxStackSize(@NonNull ItemStack stack) {
        return acceptsContainer(stack) ? 1 : super.getMaxStackSize(stack);
    }

    private RecipeMap recipes() {
        return level instanceof ServerLevel server ? server.recipeAccess().recipeMap() : RecipeMap.EMPTY;
    }

    public boolean acceptsContainer(ItemStack stack) {
        return SmoothieRecipe.isContainer(recipes(), stack);
    }

    public boolean acceptsIngredient(ItemStack stack) {
        return SmoothieRecipe.isIngredient(recipes(), stack);
    }

    @Override
    public boolean canPlaceItem(int slot, @NonNull ItemStack stack) {
        boolean vessel = acceptsContainer(stack);
        if (slot == VESSEL_SLOT) return vessel && getItem(VESSEL_SLOT).isEmpty();
        return !vessel || acceptsIngredient(stack);
    }

    @Override
    public boolean canPlaceItemThroughFace(int i, @NotNull ItemStack itemStack, @Nullable Direction direction) {
        return (i == VESSEL_SLOT || !isRemainder(i, getItem(i))) && canPlaceItem(i, itemStack);
    }

    @Override
    public boolean canTakeItemThroughFace(int i, @NotNull ItemStack itemStack, @NotNull Direction direction) {
        return i == VESSEL_SLOT ? hasFinishedOutput() : isRemainder(i, itemStack);
    }

    @Override
    public @NotNull ItemStack removeItemNoUpdate(int slot) {
        return ContainerHelper.takeItem(getItems(), slot);
    }

    @Override
    public @NotNull Component getDisplayName() {
        return Component.translatable("erebus.container.blender");
    }

    @Override
    public @Nullable AbstractContainerMenu createMenu(int containerId, @NotNull Inventory inventory, @NotNull Player player) {
        return new BlenderMenu(containerId, inventory, this, data, tanks);
    }

    public float getBlendProgress() {
        return progress / 12F;
    }

    public float getPrevBlendProgress() {
        return prevProgress / 12F;
    }

    public boolean isBlending() {
        return level != null && level.isClientSide() ? clientBlendTicks > 0 : progress > 0;
    }

    public float getBlendFraction(float partialTick) {
        return Math.clamp((clientBlendTicks + partialTick) / BLEND_TICKS, 0, 1);
    }

    public int getPitcherColor() {
        return pitcherColor;
    }

    public List<ItemStack> getPitcherIngredients() {
        return pitcherIngredients;
    }

    @Override
    public void saveAdditional(@NotNull ValueOutput output) {
        super.saveAdditional(output);
        tanks.serialize(output);
        output.putInt("progress", progress);
        output.putBoolean("finished", hasFinishedOutput());
        int remainderSlots = 0;
        for (int slot = 0; slot < VESSEL_SLOT; slot++) {
            if (isRemainder(slot, getItem(slot))) remainderSlots |= 1 << slot;
        }
        output.putInt("remainderSlots", remainderSlots);
        output.storeNullable("activeRecipe", ResourceKey.codec(Registries.RECIPE), activeRecipe);
    }

    @Override
    public void loadAdditional(@NotNull ValueInput input) {
        super.loadAdditional(input);
        tanks.deserialize(input);
        progress = input.getIntOr("progress", 0);
        int remainderSlots = input.getIntOr("remainderSlots", 0);
        for (int slot = 0; slot < VESSEL_SLOT; slot++) {
            var stack = getItem(slot);
            remainders[slot] = (remainderSlots & (1 << slot)) != 0 && !stack.isEmpty() ? stack.copyWithCount(1) : null;
        }
        var vessel = getItem(VESSEL_SLOT);
        finished = input.getBooleanOr("finished", !vessel.isEmpty() && !vessel.is(ModItems.SMOOTHIE_GLASS)
                && !vessel.is(ModItems.BAMBUCKET) && !vessel.is(Items.BUCKET) && !vessel.is(Items.GLASS_BOTTLE));
        activeRecipe = input.read("activeRecipe", ResourceKey.codec(Registries.RECIPE)).orElse(null);
        pitcherColor = finishedPitcherColor();
        pitcherIngredients = List.of();
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public @NonNull CompoundTag getUpdateTag(HolderLookup.@NonNull Provider registries) {
        var output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, registries);
        tanks.serialize(output);
        output.putInt("blend_progress", progress);
        output.putInt("pitcher_color", pitcherColor);
        if (!pitcherIngredients.isEmpty()) {
            var ingredients = output.list("pitcher_ingredients", ItemStack.CODEC);
            pitcherIngredients.forEach(ingredients::add);
        }
        return output.buildResult();
    }

    @Override
    public void handleUpdateTag(@NonNull ValueInput input) {
        tanks.deserialize(input);
        clientBlendTicks = input.getIntOr("blend_progress", 0);
        pitcherColor = input.getIntOr("pitcher_color", EMPTY_PITCHER);
        pitcherIngredients = input.listOrEmpty("pitcher_ingredients", ItemStack.CODEC).stream().toList();
    }

    @Override
    public void onDataPacket(@NotNull Connection net, @NotNull ValueInput input) {
        handleUpdateTag(input);
    }

    @Override
    protected void applyImplicitComponents(@Nonnull DataComponentGetter getter) {
        super.applyImplicitComponents(getter);
        FluidResource resource = getter.getOrDefault(ModDataComponents.FLUID, FluidResource.EMPTY);
        if (!resource.isEmpty()) {
            try (Transaction transaction = Transaction.openRoot()) {
                if (tanks.insert(resource, FluidType.BUCKET_VOLUME, transaction) == FluidType.BUCKET_VOLUME) {
                    transaction.commit();
                }
            }
        }
    }

    @Override
    protected void collectImplicitComponents(@Nonnull DataComponentMap.Builder builder) {
        super.collectImplicitComponents(builder);
        builder.set(ModDataComponents.FLUID, tanks.getResource(0));
    }
}
