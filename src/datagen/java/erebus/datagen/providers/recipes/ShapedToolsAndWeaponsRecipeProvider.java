package erebus.datagen.providers.recipes;

import erebus.registries.blocks.ModBlocks;
import erebus.registries.data.tags.ModItemTags;
import erebus.registries.item.ModItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.TransmuteRecipeBuilder;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.common.Tags;

import static net.minecraft.data.recipes.RecipeCategory.*;

/**
 * Provider for shaped crafting recipes related to tools and weapons.
 */
public class ShapedToolsAndWeaponsRecipeProvider extends ErebusRecipeProvider {
    public ShapedToolsAndWeaponsRecipeProvider(HolderLookup.Provider registries, RecipeOutput output) {
        super(registries, output);
    }

    @Override
    public void buildRecipes() {
        addJadeToolRecipes();
        addSpecialToolRecipes();
        addArrowRecipes();
    }

    private void addArrowRecipes() {
        shaped(COMBAT, Items.ARROW, 4)
                .pattern("T").pattern("S").pattern("F")
                .define('T', ModItems.SHARD_BONE)
                .define('S', Tags.Items.RODS_WOODEN)
                .define('F', Items.FEATHER)
                .unlockedBy("has_bone_shard", has(ModItems.SHARD_BONE))
                .save(output, "erebus:arrows_from_bone_shard");

        shaped(COMBAT, Items.ARROW, 4)
                .pattern("T").pattern("S").pattern("F")
                .define('T', ModItems.SHARD_BONE)
                .define('S', Tags.Items.RODS_WOODEN)
                .define('F', ModItems.FLY_WING)
                .unlockedBy("has_bone_shard", has(ModItems.SHARD_BONE))
                .unlockedBy("has_fly_wing", has(ModItems.FLY_WING))
                .save(output, "erebus:arrows_from_bone_shard_and_fly_wing");

        shaped(COMBAT, Items.ARROW, 4)
                .pattern("T").pattern("S").pattern("F")
                .define('T', Items.FLINT)
                .define('S', Tags.Items.RODS_WOODEN)
                .define('F', ModItems.FLY_WING)
                .unlockedBy("has_fly_wing", has(ModItems.FLY_WING))
                .save(output, "erebus:arrows_from_fly_wing");
    }

    private void addJadeToolRecipes() {
        shaped(TOOLS, ModItems.JADE_PICKAXE)
                .pattern("JJJ")
                .pattern(" S ")
                .pattern(" S ")
                .define('J', ModItemTags.GEMS_JADE)
                .define('S', Tags.Items.RODS_WOODEN)
                .unlockedBy("has_jade", has(ModItemTags.GEMS_JADE))
                .save(output);

        shaped(TOOLS, ModItems.JADE_SHOVEL)
                .pattern(" J ")
                .pattern(" S ")
                .pattern(" S ")
                .define('J', ModItemTags.GEMS_JADE)
                .define('S', Tags.Items.RODS_WOODEN)
                .unlockedBy("has_jade", has(ModItemTags.GEMS_JADE))
                .save(output);

        shaped(TOOLS, ModItems.JADE_AXE)
                .pattern("JJ ")
                .pattern("JS ")
                .pattern(" S ")
                .define('J', ModItemTags.GEMS_JADE)
                .define('S', Tags.Items.RODS_WOODEN)
                .unlockedBy("has_jade", has(ModItemTags.GEMS_JADE))
                .save(output);

        shaped(TOOLS, ModItems.JADE_HOE)
                .pattern("JJ ")
                .pattern(" S ")
                .pattern(" S ")
                .define('J', ModItemTags.GEMS_JADE)
                .define('S', Tags.Items.RODS_WOODEN)
                .unlockedBy("has_jade", has(ModItemTags.GEMS_JADE))
                .save(output);

        shaped(TOOLS, ModItems.JADE_SWORD)
                .pattern(" J ")
                .pattern(" J ")
                .pattern(" S ")
                .define('J', ModItemTags.GEMS_JADE)
                .define('S', Tags.Items.RODS_WOODEN)
                .unlockedBy("has_jade", has(ModItemTags.GEMS_JADE))
                .save(output);

        shaped(TOOLS, ModItems.JADE_PAXEL)
                .pattern("AHP")
                .pattern(" S ")
                .pattern(" S ")
                .define('A', ModItems.JADE_AXE)
                .define('H', ModItems.JADE_SHOVEL)
                .define('P', ModItems.JADE_PICKAXE)
                .define('S', Tags.Items.RODS_WOODEN)
                .unlockedBy("has_jade", has(ModItems.JADE))
                .save(output);
    }

    private void addSpecialToolRecipes() {
        shaped(COMBAT, ModItems.ENHANCED_SCORPION_PINCER)
                .pattern("I I")
                .pattern("EIE")
                .pattern("EPE")
                .define('I', Tags.Items.INGOTS_IRON)
                .define('E', ModItems.REINFORCED_PLATE_EXO)
                .define('P', ModItems.SCORPION_PINCER)
                .unlockedBy("has_scorpion_pincer", has(ModItems.SCORPION_PINCER))
                .save(output);

        shaped(COMBAT, ModItems.ROLLED_NEWSPAPER)
                .pattern("PWP")
                .pattern("PBP")
                .pattern("PWP")
                .define('P', ModItems.PAPYRUS)
                .define('B', Tags.Items.DYES_BLACK)
                .define('W', ModItems.WHETSTONE_POWDER)
                .unlockedBy("has_papyrus", has(ModItems.PAPYRUS))
                .unlockedBy("has_whetstone_powder", has(ModItems.WHETSTONE_POWDER))
                .save(output);

        shaped(TOOLS, ModItems.HOMING_BEECON)
                .pattern("GNG")
                .pattern("NCN")
                .pattern("GNG")
                .define('G', Tags.Items.INGOTS_GOLD)
                .define('N', ModItems.NECTAR)
                .define('C', Items.COMPASS)
                .unlockedBy("has_nectar", has(ModItems.NECTAR))
                .save(output);

        TransmuteRecipeBuilder.transmute(TOOLS, Ingredient.of(ModItems.HOMING_BEECON),
                        Ingredient.of(Items.ENDER_EYE), ModItems.HOMING_BEECON_ADVANCED.get())
                .unlockedBy("has_homing_beecon", has(ModItems.HOMING_BEECON))
                .save(output);

        shaped(TOOLS, ModItems.NECTAR_COLLECTOR)
                .pattern("  B")
                .pattern(" S ")
                .pattern("S  ")
                .define('B', Items.BOWL)
                .define('S', Items.STICK)
                .unlockedBy("has_stick", has(Items.STICK))
                .save(output);

        shaped(TOOLS, ModItems.PORTAL_ACTIVATOR)
                .pattern("VSG")
                .pattern("VSS")
                .pattern("IVV")
                .define('V', Blocks.VINE)
                .define('S', Tags.Items.RODS_WOODEN)
                .define('I', Tags.Items.INGOTS_GOLD)
                .define('G', ModItems.GAEAN_GEM)
                .unlockedBy("has_gaean_gem", has(ModItems.GAEAN_GEM))
                .save(output);

        shaped(TOOLS, ModItems.ANT_TAMING_AMULET)
                .pattern("PGP")
                .pattern("GOG")
                .pattern("PGP")
                .define('P', ModItems.ANT_PHEROMONES)
                .define('G', Tags.Items.INGOTS_GOLD)
                .define('O', Blocks.OBSIDIAN)
                .unlockedBy("has_ant_pheremones", has(ModItems.ANT_PHEROMONES))
                .save(output);

        shaped(TOOLS, ModItems.BEE_TAMING_AMULET)
                .pattern(" N ").pattern("NJN").pattern(" N ")
                .define('N', ModItems.NECTAR)
                .define('J', ModItemTags.GEMS_JADE)
                .unlockedBy("has_nectar", has(ModItems.NECTAR))
                .save(output);

        shaped(MISC, ModItems.WHETSTONE)
                .pattern("SSS")
                .pattern("PPP")
                .pattern("UUU")
                .define('S', ItemTags.SAND)
                .define('U', ModBlocks.UMBERSTONE)
                .define('P', ModItems.PETRIFIED_WOOD)
                .unlockedBy("has_petrified_wood", has(ModItems.PETRIFIED_WOOD))
                .save(output);

        shaped(TOOLS, ModItems.WAND_OF_ANIMATION)
                .pattern(" GC")
                .pattern(" SG")
                .pattern("G  ")
                .define('G', Tags.Items.INGOTS_GOLD)
                .define('C', ModItems.SOUL_CRYSTAL)
                .define('S', Tags.Items.RODS_WOODEN)
                .unlockedBy("has_soul_crystal", has(ModItems.SOUL_CRYSTAL))
                .save(output);
    }
}
