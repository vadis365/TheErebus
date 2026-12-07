package erebus.recipes;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import erebus.registries.item.ModItems;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.NormalCraftingRecipe;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.ShapedRecipePattern;
import net.minecraft.world.item.crafting.TransmuteRecipe;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.level.Level;

import java.util.List;
import org.jspecify.annotations.NonNull;

public final class PoweredGliderUpgradeRecipe extends NormalCraftingRecipe {
    private static final MapCodec<PoweredGliderUpgradeRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            CommonInfo.MAP_CODEC.forGetter(recipe -> recipe.commonInfo),
            CraftingBookInfo.MAP_CODEC.forGetter(recipe -> recipe.bookInfo),
            ShapedRecipePattern.MAP_CODEC.forGetter(recipe -> recipe.shaped.pattern),
            ItemStackTemplate.CODEC.fieldOf("result").forGetter(recipe -> recipe.result)
    ).apply(instance, PoweredGliderUpgradeRecipe::new));
    private static final StreamCodec<RegistryFriendlyByteBuf, PoweredGliderUpgradeRecipe> STREAM_CODEC = StreamCodec.composite(
            CommonInfo.STREAM_CODEC, recipe -> recipe.commonInfo,
            CraftingBookInfo.STREAM_CODEC, recipe -> recipe.bookInfo,
            ShapedRecipePattern.STREAM_CODEC, recipe -> recipe.shaped.pattern,
            ItemStackTemplate.STREAM_CODEC, recipe -> recipe.result,
            PoweredGliderUpgradeRecipe::new);
    public static final RecipeSerializer<PoweredGliderUpgradeRecipe> SERIALIZER = new RecipeSerializer<>(CODEC, STREAM_CODEC);

    private final ShapedRecipe shaped;
    private final ItemStackTemplate result;

    public PoweredGliderUpgradeRecipe(CommonInfo common, CraftingBookInfo book, ShapedRecipePattern pattern, ItemStackTemplate result) {
        super(common, book);
        this.shaped = new ShapedRecipe(common, book, pattern, result);
        this.result = result;
    }

    @Override
    public boolean matches(@NonNull CraftingInput input, @NonNull Level level) {
        return shaped.matches(input, level) && input.items().stream().anyMatch(stack -> stack.is(ModItems.GLIDER_CHESTPLATE));
    }

    @Override
    public @NonNull ItemStack assemble(CraftingInput input) {
        for (var stack : input.items()) {
            if (stack.is(ModItems.GLIDER_CHESTPLATE)) return TransmuteRecipe.createWithOriginalComponents(result, stack);
        }
        return ItemStack.EMPTY;
    }

    @Override
    protected @NonNull PlacementInfo createPlacementInfo() {
        return shaped.placementInfo();
    }

    @Override
    public @NonNull List<RecipeDisplay> display() {
        return shaped.display();
    }

    @Override
    public @NonNull RecipeSerializer<PoweredGliderUpgradeRecipe> getSerializer() {
        return SERIALIZER;
    }
}
