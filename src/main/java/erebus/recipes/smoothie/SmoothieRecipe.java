package erebus.recipes.smoothie;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import erebus.registries.ModCustomRecipes;
import erebus.block.entity.BlenderBlockEntity;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.NonNull;

import java.util.List;

public class SmoothieRecipe implements Recipe<SmoothieRecipeInput> {

    public static final MapCodec<SmoothieRecipe> MAP_CODEC = RecordCodecBuilder.<SmoothieRecipe>mapCodec(
            (instance) -> instance.group(
                            CommonInfo.MAP_CODEC.forGetter((recipe) -> recipe.info),
                            CraftingRecipe.CraftingBookInfo.MAP_CODEC.forGetter((recipe) -> recipe.bookInfo),
                            ItemStackTemplate.CODEC.fieldOf("result").forGetter((recipe) -> recipe.result),
                            Codec.lazyInitialized(() -> Ingredient.CODEC.listOf(1, 6))
                                    .fieldOf("ingredients")
                                    .forGetter((recipe) -> recipe.ingredients),
                            Codec.lazyInitialized(() -> SizedFluidIngredient.CODEC.listOf(1, 4))
                                    .fieldOf("fluidIngredients")
                                    .forGetter((recipe) -> recipe.fluidIngredients)
                    )
                    .apply(instance, SmoothieRecipe::new)
    ).validate(recipe -> recipe.fluidIngredients.stream().mapToLong(SizedFluidIngredient::amount).sum()
            <= (long) BlenderBlockEntity.TANK_COUNT * BlenderBlockEntity.TANK_CAPACITY
            ? DataResult.success(recipe) : DataResult.error(() -> "Smoothie recipe exceeds the Blender's total fluid capacity"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SmoothieRecipe> STREAM_CODEC = StreamCodec.composite(
            CommonInfo.STREAM_CODEC,
            (recipe) -> recipe.info,
            CraftingRecipe.CraftingBookInfo.STREAM_CODEC,
            (recipe) -> recipe.bookInfo,
            ItemStackTemplate.STREAM_CODEC,
            (recipe) -> recipe.result,
            Ingredient.CONTENTS_STREAM_CODEC.apply(ByteBufCodecs.list()),
            (recipe) -> recipe.ingredients,
            SizedFluidIngredient.STREAM_CODEC.apply(ByteBufCodecs.list()),
            (recipe) -> recipe.fluidIngredients,
            SmoothieRecipe::new
    );

    public static final RecipeSerializer<SmoothieRecipe> SERIALIZER = new RecipeSerializer<>(MAP_CODEC, STREAM_CODEC);
    protected final CommonInfo info;
    protected final CraftingRecipe.CraftingBookInfo bookInfo;
    private final ItemStackTemplate result;
    private ItemStack validatedResult;
    private final List<Ingredient> ingredients;
    private final List<SizedFluidIngredient> fluidIngredients;

    public SmoothieRecipe(CommonInfo info, CraftingRecipe.CraftingBookInfo bookInfo, ItemStackTemplate result, List<Ingredient> ingredients, List<SizedFluidIngredient> fluidIngredients) {
        this.info = info;
        this.bookInfo = bookInfo;
        this.result = result;
        this.ingredients = List.copyOf(ingredients);
        this.fluidIngredients = List.copyOf(fluidIngredients);
    }

    @Override
    public @NonNull RecipeType<? extends Recipe<SmoothieRecipeInput>> getType() {
        return ModCustomRecipes.SMOOTHIE_RECIPE.get();
    }

    @Override
    public @NonNull PlacementInfo placementInfo() {
        return PlacementInfo.create(ingredients);
    }

    @Override
    public @NonNull RecipeBookCategory recipeBookCategory() {
        return RecipeBookCategories.CRAFTING_MISC;
    }

    @Override
    public boolean matches(@NotNull SmoothieRecipeInput input, @NotNull Level level) {
        return itemConsumption(input) != null && fluidConsumption(input) != null && !validatedResult().isEmpty();
    }

    public int[] itemConsumption(SmoothieRecipeInput input) {
        if (input.size() != 5 || input.getItem(4).getCount() != 1 || !ingredients.getFirst().test(input.getItem(4))) return null;
        int[] used = new int[5];
        used[4] = 1;
        return matchItems(input, 1, used) ? used : null;
    }

    private boolean matchItems(SmoothieRecipeInput input, int ingredient, int[] used) {
        if (ingredient == ingredients.size()) return true;
        for (int slot = 0; slot < 4; slot++) {
            ItemStack stack = input.getItem(slot);
            if (used[slot] < stack.getCount() && ingredients.get(ingredient).test(stack)) {
                used[slot]++;
                if (matchItems(input, ingredient + 1, used)) return true;
                used[slot]--;
            }
        }
        return false;
    }

    public int[] fluidConsumption(SmoothieRecipeInput input) {
        int[] available = input.fluids().stream().mapToInt(FluidStack::getAmount).toArray();
        int[] remaining = matchFluids(input.fluids(), 0, available);
        if (remaining == null) return null;
        int[] used = new int[available.length];
        for (int tank = 0; tank < used.length; tank++) used[tank] = available[tank] - remaining[tank];
        return used;
    }

    private int[] matchFluids(List<FluidStack> tanks, int ingredient, int[] remaining) {
        if (ingredient == fluidIngredients.size()) return remaining;
        var required = fluidIngredients.get(ingredient);
        for (int candidate = 0; candidate < remaining.length; candidate++) {
            var fluid = tanks.get(candidate);
            if (remaining[candidate] == 0 || !required.ingredient().test(fluid)) continue;
            int needed = required.amount();
            int[] after = remaining.clone();
            // A tag can match several fluids, but one ingredient takes a single fluid and component combination.
            for (int tank = 0; tank < after.length && needed > 0; tank++) {
                if (FluidStack.isSameFluidSameComponents(fluid, tanks.get(tank))) {
                    int taken = Math.min(needed, after[tank]);
                    after[tank] -= taken;
                    needed -= taken;
                }
            }
            if (needed == 0) {
                int[] matched = matchFluids(tanks, ingredient + 1, after);
                if (matched != null) return matched;
            }
        }
        return null;
    }

    public static boolean isContainer(RecipeMap recipes, ItemStack stack) {
        return !stack.isEmpty() && recipes.byType(ModCustomRecipes.SMOOTHIE_RECIPE.get()).stream()
                .anyMatch(recipe -> recipe.value().getContainerIngredient().test(stack));
    }

    public static boolean isIngredient(RecipeMap recipes, ItemStack stack) {
        return recipes.byType(ModCustomRecipes.SMOOTHIE_RECIPE.get()).stream()
                .anyMatch(recipe -> recipe.value().getItemIngredients().stream().anyMatch(ingredient -> ingredient.test(stack)));
    }

    @Override
    public @NonNull ItemStack assemble(@NonNull SmoothieRecipeInput input) {
        return validatedResult().copy();
    }

    private ItemStack validatedResult() {
        // Recipe decoding can precede item component binding.
        if (validatedResult == null) validatedResult = result.create();
        return validatedResult;
    }

    @Override
    public boolean showNotification() {
        return info.showNotification();
    }

    @Override
    public @NonNull String group() {
        return bookInfo.group();
    }

    @Override
    public boolean isSpecial() {
        return true;
    }

    @Override
    public @NonNull RecipeSerializer<? extends Recipe<SmoothieRecipeInput>> getSerializer() {
        return SERIALIZER;
    }

    public List<SizedFluidIngredient> getFluidIngredients() {
        return fluidIngredients;
    }

    public Ingredient getContainerIngredient() {
        return ingredients.getFirst();
    }

    public List<Ingredient> getItemIngredients() {
        return ingredients.subList(1, ingredients.size());
    }

    public ItemStackTemplate getResult() {
        return result;
    }
}
