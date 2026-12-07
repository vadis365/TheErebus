package erebus.block.entity;

import erebus.client.particle.ClientParticles;
import erebus.recipes.altar.MultiStackInput;
import erebus.recipes.altar.OfferingAltarRecipe;
import erebus.registries.ModCustomRecipes;
import erebus.registries.blocks.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.WorldlyContainerWrapper;
import net.neoforged.neoforge.transfer.transaction.RootCommitJournal;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.NonNull;

import javax.annotation.Nonnull;
import java.util.List;
import java.util.Objects;

public class OfferingAltarBlockEntity extends BlockEntityInventoryHelper {
    private static final int MAX_TIME = 450;
    public final RecipeManager.CachedCheck<MultiStackInput, OfferingAltarRecipe> quickCheck = RecipeManager.createCheck(ModCustomRecipes.OFFERING_ALTAR_RECIPE.get());
    public int time = 0;
    public int prevTime;
    public int rotation;
    public int prevRotation;
    public boolean isCrafting = false;
    protected ItemStack output;
    private final RootCommitJournal inventoryChanges = new RootCommitJournal(this::updateBlockWhenChanged);
    private Identifier activeRecipe;
    private OfferingAltarRecipe lastResultRecipe;
    private ItemStack lastRecipeResult = ItemStack.EMPTY;
    private List<ItemStack> batchInputs = List.of();

    public OfferingAltarBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.OFFERING_ALTAR.get(), 4, pos, state);
        output = ItemStack.EMPTY;
    }

    public static <T extends BlockEntity> void tick(Level level, BlockPos pos, BlockState blockState, T blockEntity) {
        if (blockEntity instanceof OfferingAltarBlockEntity altar) {
            if (level.isClientSide()) {
                altar.prevRotation = altar.rotation;
                altar.prevTime = altar.time;
                altar.rotation += 2;
                if (level.getGameTime() % 2 == 0) {
                    for (int slot = 0; slot < 3 && altar.getItem(3).isEmpty(); slot++) {
                        ItemStack ingredient = altar.getItem(slot);
                        if (ingredient.isEmpty()) continue;
                        var particle = ingredient.is(Items.DIAMOND) ? ClientParticles.ParticleType.SWAMPFLAME
                                : ingredient.is(Items.EMERALD) ? ClientParticles.ParticleType.SWAMPFLAME_GREEN
                                : ingredient.is(Blocks.OBSIDIAN.asItem()) ? ClientParticles.ParticleType.SWAMPFLAME_PURPLE
                                : ClientParticles.ParticleType.FLAME;
                        double angle = Math.toRadians(120 * (slot + 1) + altar.rotation);
                        double radius = Math.cos(Math.toRadians(altar.time));
                        ClientParticles.spawnParticles(particle, pos.getX() + 0.5 + Math.cos(angle) * radius,
                                pos.getY() + 1.5 + (level.getRandom().nextDouble() - 0.5) * 0.1,
                                pos.getZ() + 0.5 - Math.sin(angle) * radius, 0, 0, 0);
                    }
                }
                if (altar.rotation >= 360) {
                    altar.rotation -= 360;
                    altar.prevRotation -= 360;
                }
                if (altar.isCrafting)
                    altar.time = Math.min(MAX_TIME, altar.time + 1);
                else
                    altar.time = 0;
            } else {
                MultiStackInput input = new MultiStackInput(altar.getItems().subList(0, 3));
                RecipeHolder<OfferingAltarRecipe> recipe = altar.getItem(3).isEmpty()
                        ? altar.quickCheck.getRecipeFor(input, (ServerLevel) level).orElse(null) : null;
                OfferingAltarRecipe match = recipe == null ? null : recipe.value();
                if (match != altar.lastResultRecipe) {
                    altar.lastResultRecipe = match;
                    altar.lastRecipeResult = match == null ? ItemStack.EMPTY : match.assemble(input);
                }
                ItemStack result = altar.lastRecipeResult;
                if (result.isEmpty()) {
                    altar.output = ItemStack.EMPTY;
                    altar.activeRecipe = null;
                    altar.batchInputs = List.of();
                    if (altar.isCrafting || altar.time != 0) {
                        altar.time = 0;
                        altar.isCrafting = false;
                        altar.updateBlockWhenChanged();
                    }
                } else {
                    Identifier recipeId = recipe.id().identifier();
                    boolean starting = !Objects.equals(altar.activeRecipe, recipeId)
                            || !ItemStack.listMatches(altar.batchInputs, input.items())
                            || !altar.output.isEmpty() && !ItemStack.matches(altar.output, result);
                    if (starting) {
                        altar.time = 0;
                        altar.activeRecipe = recipeId;
                        altar.batchInputs = input.items().stream().map(ItemStack::copy).toList();
                    }
                    altar.output = result;
                    altar.isCrafting = true;
                    altar.time = Math.min(MAX_TIME, altar.time + 1);
                    level.blockEntityChanged(pos);
                    if (starting) altar.updateBlockWhenChanged();
                    if (altar.time == 90 || altar.time == 270 || altar.time == 450)
                        level.levelEvent(2011, pos.above(), 15);
                    if (altar.time >= MAX_TIME) {
                        level.levelEvent(2004, pos.above(), 0);
                        altar.getItems().set(3, altar.output.copy());
                        for (int i = 0; i < 3; i++) {
                            var stack = altar.getItem(i);
                            if (stack.isEmpty()) continue;
                            var template = stack.getCraftingRemainder();
                            var remainder = template == null ? ItemStack.EMPTY : template.create();
                            altar.getItems().set(i, remainder.copyWithCount(1));
                            if (remainder.getCount() > 1)
                                Block.popResource(level, pos.above(), remainder.copyWithCount(remainder.getCount() - 1));
                        }
                        altar.output = ItemStack.EMPTY;
                        altar.activeRecipe = null;
                        altar.batchInputs = List.of();
                        altar.isCrafting = false;
                        altar.time = 0;
                        altar.updateBlockWhenChanged();
                    }
                }
            }
        }
    }

    public ItemStack getItemForRendering(int slot) {
        if (getItems().get(slot).isEmpty())
            return ItemStack.EMPTY;
        else {
            return getItems().get(slot);
        }
    }

    public void popStack() {
        if (!getLevel().isClientSide())
            for (int i = getItems().size() - 1; i >= 0; i--)
                if (!getItems().get(i).isEmpty()) {
                    Block.popResource(getLevel(), getBlockPos().above(), getItems().get(i).copy());
                    getItems().set(i, ItemStack.EMPTY);
                    updateBlockWhenChanged();
                    return;
                }
    }

    public void addStack(ItemStack stack) {
        if (stack.isEmpty() || stack.getCount() <= 0)
            return;
        if (getItems().get(getItems().size() - 1).isEmpty())
            for (int i = 0; i < getItems().size() - 1; i++)
                if (getItems().get(i).isEmpty()) {
                    addStack(i, stack);
                    return;
                }
    }

    private void addStack(int slot, ItemStack stack) {
        if (!getLevel().isClientSide()) {
            getItems().set(slot, stack.copy());
            getItems().get(slot).setCount(1);
            stack.shrink(1);
            updateBlockWhenChanged();
        }
    }

    @Override
    public void loadAdditional(@NonNull ValueInput input) {
        super.loadAdditional(input);
        time = Math.clamp(input.getIntOr("time", 0), 0, MAX_TIME);
        prevTime = time;
        output = ItemStack.EMPTY;
        isCrafting = input.getBooleanOr("isCrafting", false);
        activeRecipe = input.read("active_recipe", Identifier.CODEC).orElse(null);
        batchInputs = activeRecipe == null ? List.of() : getItems().subList(0, 3).stream().map(ItemStack::copy).toList();
    }

    public void loadCustomOnly(CompoundTag nbt) {
        time = Math.clamp(nbt.getIntOr("time", 0), 0, MAX_TIME);
        prevTime = time;
        isCrafting = nbt.getBooleanOr("isCrafting", false);
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public @NonNull CompoundTag getUpdateTag(HolderLookup.@NonNull Provider provider) {
        return saveWithoutMetadata(provider);
    }

    @Override
    protected void saveAdditional(@NonNull ValueOutput output) {
        super.saveAdditional(output);
        boolean validBatch = activeRecipe != null && isCrafting && ItemStack.listMatches(batchInputs, getItems().subList(0, 3));
        output.putInt("time", validBatch ? time : 0);
        output.putBoolean("isCrafting", validBatch);
        if (validBatch) output.store("active_recipe", Identifier.CODEC, activeRecipe);
    }

    public void updateBlockWhenChanged() {
        if (level != null && !level.isClientSide()) {
            setChanged();
            level.sendBlockUpdated(getBlockPos(), getBlockState(), getBlockState(), 3);
        }
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        setItem(slot, stack, false);
    }

    @Override
    public void setItem(int slot, ItemStack stack, boolean insideTransaction) {
        getItems().set(slot, stack.getCount() > 1 && slot < 3 ? stack.copyWithCount(1) : stack);
        if (!insideTransaction) updateBlockWhenChanged();
    }

    @Override
    public void onTransfer(int slot, int amount, @NonNull TransactionContext transaction) {
        inventoryChanges.updateSnapshots(transaction);
    }

    public WorldlyContainerWrapper itemHandler(Direction side) {
        return new WorldlyContainerWrapper(this, side) {
            @Override
            public long getCapacityAsLong(int slot, @NonNull ItemResource resource) {
                return slot < 3 ? Math.min(1, super.getCapacityAsLong(slot, resource))
                        : super.getCapacityAsLong(slot, resource);
            }

            @Override
            public int insert(int slot, @NonNull ItemResource resource, int amount, @NonNull TransactionContext transaction) {
                if (slot < 3) {
                    if (!getItem(slot).isEmpty()) return 0;
                    amount = Math.min(1, amount);
                }
                return super.insert(slot, resource, amount, transaction);
            }

            @Override
            public int extract(int slot, @NonNull ItemResource resource, int amount, @NonNull TransactionContext transaction) {
                return slot == 3 ? super.extract(slot, resource, amount, transaction) : 0;
            }
        };
    }

    @Override
    public @NonNull ItemStack removeItem(int slot, int count) {
        var removed = super.removeItem(slot, count);
        if (!removed.isEmpty()) updateBlockWhenChanged();
        return removed;
    }

    @Override
    public void clearContent() {
        super.clearContent();
        updateBlockWhenChanged();
    }

    @Override
    public boolean canPlaceItem(int slot, @NonNull ItemStack stack) {
        return slot >= 0 && slot < 3;
    }

    @Override
    public int @NotNull [] getSlotsForFace(@NotNull Direction side) {
        return new int[]{0, 1, 2, 3};
    }

    @Override
    public boolean canPlaceItemThroughFace(int index, @Nonnull ItemStack itemStackIn, Direction direction) {
        return canPlaceItem(index, itemStackIn);
    }

    @Override
    public boolean canTakeItemThroughFace(int index, @Nonnull ItemStack stack, @Nonnull Direction direction) {
        return index == 3;
    }

    @Nonnull
    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        return ContainerHelper.takeItem(getItems(), slot);
    }
}
