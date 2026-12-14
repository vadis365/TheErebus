package erebus.registries;

import erebus.Erebus;
import erebus.item.BamBucketItem;
import erebus.network.data.SprintLeggingsData;
import erebus.registries.blocks.ModBlocks;
import erebus.registries.data.ModDataComponents;
import erebus.registries.item.ModItems;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, Erebus.MODID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> BLOCKS = CREATIVE_MODE_TABS.register(
            "blocks",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable(String.format("%s.blocks", Erebus.MODID)))
                    .icon(() -> new ItemStack(ModBlocks.UMBERSTONE.get()))
                    .displayItems((_, output) -> {
                        addBuildingFamilies(output);

                        output.accept(ModBlocks.GAEAN_KEYSTONE.get());
                        output.accept(ModBlocks.UMBERGRAVEL.get());
                        output.accept(ModBlocks.DUST_LAYER.get());
                        output.accept(ModBlocks.DUST.get());
                        output.accept(ModBlocks.DUNG.get());
                        output.accept(ModBlocks.ORE_IRON.get());
                        output.accept(ModBlocks.ORE_GOLD.get());
                        output.accept(ModBlocks.ORE_COAL.get());
                        output.accept(ModBlocks.ORE_DIAMOND.get());
                        output.accept(ModBlocks.ORE_EMERALD.get());
                        output.accept(ModBlocks.ORE_LAPIS.get());
                        output.accept(ModBlocks.ORE_QUARTZ.get());
                        output.accept(ModBlocks.ORE_PETRIFIED_QUARTZ.get());
                        output.accept(ModBlocks.ORE_SILVER.get());
                        output.accept(ModBlocks.ORE_TIN.get());
                        output.accept(ModBlocks.ORE_LEAD.get());
                        output.accept(ModBlocks.ORE_ALUMINUM.get());
                        output.accept(ModBlocks.ORE_JADE.get());
                        output.accept(ModBlocks.ORE_ENCRUSTED_DIAMOND.get());
                        output.accept(ModBlocks.ORE_FOSSIL.get());
                        output.accept(ModBlocks.ORE_GNEISS.get());
                        output.accept(ModBlocks.ORE_PETRIFIED_WOOD.get());
                        output.accept(ModBlocks.ORE_TEMPLE.get());
                        output.accept(ModBlocks.JADE_BLOCK.get());
                        output.accept(ModBlocks.QUICK_SAND.get());
                        output.accept(ModBlocks.RED_GEM_BLOCK.get());
                        output.accept(ModBlocks.RED_GEM_LAMP.get());
                        output.accept(ModBlocks.SWAMP_VENT.get());
                        output.accept(ModBlocks.GHOST_SAND.get());
                        output.accept(ModBlocks.HANGING_WEB.get());
                        output.accept(ModBlocks.HONEY_TREAT.get());
                        output.accept(ModBlocks.DARK_CAPPED_MUSHROOM_BLOCK.get());
                        output.accept(ModBlocks.SARCASTIC_CZECH_MUSHROOM_BLOCK.get());
                        output.accept(ModBlocks.GRANDMAS_SHOES_MUSHROOM_BLOCK.get());
                        output.accept(ModBlocks.DUTCH_CAP_MUSHROOM_BLOCK.get());
                        output.accept(ModBlocks.KAIZERS_FINGERS_MUSHROOM_BLOCK.get());
                        output.accept(ModBlocks.WITHER_WEB.get());
                        output.accept(ModBlocks.SILK.get());
                        output.accept(ModBlocks.REIN_EXO.get());
                        output.accept(ModBlocks.TEMPLE_BRICK.get());
                        output.accept(ModBlocks.TEMPLE_PILLAR.get());
                        output.accept(ModBlocks.TEMPLE_TILE.get());
                        output.accept(ModBlocks.VOLCANIC_ROCK.get());
                        output.accept(ModBlocks.GNEISS.get());
                        output.accept(ModBlocks.GNEISS_CARVED.get());
                        output.accept(ModBlocks.GNEISS_RELIEF.get());
                        output.accept(ModBlocks.GNEISS_BRICKS.get());
                        output.accept(ModBlocks.GNEISS_SMOOTH.get());
                        output.accept(ModBlocks.GNEISS_TILES.get());
                        output.accept(ModBlocks.GNEISS_TILES_CRACKED.get());
                        output.accept(ModBlocks.GNEISS_VENT.get());
                        output.accept(ModBlocks.LOG_HOLLOW.get());
                        output.accept(ModBlocks.UMBER_FURNACE.get());
                        output.accept(ModBlocks.PETRIFIED_CRAFTING_TABLE.get());
                        output.accept(ModBlocks.ADVENTURERS_ARMCHAIR.get());
                        output.accept(ModBlocks.BAMBOO_CRATE.get());
                        output.accept(ModBlocks.BAMBOO_BRIDGE.get());
                        output.accept(ModBlocks.BAMBOO_LADDER.get());
                        output.accept(ModBlocks.BAMBOO_NERD_POLE.get());
                        output.accept(ModBlocks.BAMBOO_EXTENDER.get());
                        output.accept(ModBlocks.BAMBOO_TORCH.get());
                        output.accept(ModBlocks.SILO_ROOF.get());
                        output.accept(ModBlocks.SILO_TANK.get());
                        output.accept(ModBlocks.SILO_SUPPORTS.get());
                        output.accept(ModBlocks.HONEY_COMB.get());
                        output.accept(ModBlocks.GLOWING_JAR.get());
                        output.accept(ModBlocks.FLUID_JAR.get());
                        output.accept(ModBlocks.COMPOSTER.get());
                        output.accept(ModBlocks.BLENDER.get());
                        output.accept(ModBlocks.BAMBOO_PIPE.get());
                        output.accept(ModBlocks.BAMBOO_PIPE_EXTRACT.get());
                        output.accept(ModBlocks.LIQUIFIER.get());
                        output.accept(ModBlocks.GLOW_GEM_INACTIVE.get());
                        output.accept(ModBlocks.MUCUS_BOMB.get());
                        output.accept(ModBlocks.VELOCITY_BLOCK.get());
                        output.accept(ModBlocks.VELOCITY_BLOCK_LIGHTNING_SPEED.get());
                        output.accept(ModBlocks.ALTAR_BASE.get());
                        output.accept(ModBlocks.ALTAR_LIGHTNING.get());
                        output.accept(ModBlocks.ALTAR_HEALING.get());
                        output.accept(ModBlocks.ALTAR_EXPERIENCE.get());
                        output.accept(ModBlocks.ALTAR_REPAIR.get());
                        output.accept(ModBlocks.OFFERING_ALTAR.get());
                        output.accept(ModBlocks.ANTLION_EGG.get());
                        output.accept(ModBlocks.TARANTULA_EGG.get());
                        output.accept(ModBlocks.CAPSTONE.get());
                        output.accept(ModBlocks.CAPSTONE_MUD.get());
                        output.accept(ModBlocks.CAPSTONE_IRON.get());
                        output.accept(ModBlocks.CAPSTONE_GOLD.get());
                        output.accept(ModBlocks.CAPSTONE_JADE.get());
                        output.accept(ModBlocks.ANT_HILL_BLOCK.get());
                        output.accept(ModBlocks.FORCE_FIELD.get());
                        output.accept(ModBlocks.BLOCK_OF_BONES.get());
                    })
                    .build()
    );

    private static void addBuildingFamilies(CreativeModeTab.Output output) {
        addBlocks(output, ModBlocks.LOG_BAOBAB);
        addWoodFamily(output, ModBlocks.PLANKS_BAOBAB, ModBlocks.STAIRS_BAOBAB, ModBlocks.SLAB_PLANKS_BAOBAB,
                ModBlocks.FENCE_BAOBAB, ModBlocks.FENCE_GATE_BAOBAB, ModBlocks.DOOR_BAOBAB);
        addBlocks(output, ModBlocks.LEAVES_BAOBAB, ModBlocks.CHEST_BAOBAB);

        addBlocks(output, ModBlocks.LOG_EUCALYPTUS);
        addWoodFamily(output, ModBlocks.PLANKS_EUCALYPTUS, ModBlocks.STAIRS_EUCALYPTUS, ModBlocks.SLAB_PLANKS_EUCALYPTUS,
                ModBlocks.FENCE_EUCALYPTUS, ModBlocks.FENCE_GATE_EUCALYPTUS, ModBlocks.DOOR_EUCALYPTUS);
        addBlocks(output, ModBlocks.LEAVES_EUCALYPTUS, ModBlocks.CHEST_EUCALYPTUS);

        addBlocks(output, ModBlocks.LOG_MAHOGANY);
        addWoodFamily(output, ModBlocks.PLANKS_MAHOGANY, ModBlocks.STAIRS_MAHOGANY, ModBlocks.SLAB_PLANKS_MAHOGANY,
                ModBlocks.FENCE_MAHOGANY, ModBlocks.FENCE_GATE_MAHOGANY, ModBlocks.DOOR_MAHOGANY);
        addBlocks(output, ModBlocks.LEAVES_MAHOGANY, ModBlocks.CHEST_MAHOGANY);

        addBlocks(output, ModBlocks.LOG_MOSSBARK);
        addWoodFamily(output, ModBlocks.PLANKS_MOSSBARK, ModBlocks.STAIRS_MOSSBARK, ModBlocks.SLAB_PLANKS_MOSSBARK,
                ModBlocks.FENCE_MOSSBARK, ModBlocks.FENCE_GATE_MOSSBARK, ModBlocks.DOOR_MOSSBARK);
        addBlocks(output, ModBlocks.LEAVES_MOSSBARK, ModBlocks.CHEST_MOSSBARK);

        addBlocks(output, ModBlocks.LOG_ASPER);
        addWoodFamily(output, ModBlocks.PLANKS_ASPER, ModBlocks.STAIRS_ASPER, ModBlocks.SLAB_PLANKS_ASPER,
                ModBlocks.FENCE_ASPER, ModBlocks.FENCE_GATE_ASPER, ModBlocks.DOOR_ASPER);
        addBlocks(output, ModBlocks.LEAVES_ASPER, ModBlocks.CHEST_ASPER);

        addBlocks(output, ModBlocks.LOG_CYPRESS);
        addWoodFamily(output, ModBlocks.PLANKS_CYPRESS, ModBlocks.STAIRS_CYPRESS, ModBlocks.SLAB_PLANKS_CYPRESS,
                ModBlocks.FENCE_CYPRESS, ModBlocks.FENCE_GATE_CYPRESS, ModBlocks.DOOR_CYPRESS);
        addBlocks(output, ModBlocks.LEAVES_CYPRESS, ModBlocks.CHEST_CYPRESS);

        addBlocks(output, ModBlocks.LOG_BALSAM, ModBlocks.LOG_BALSAM_RESINLESS);
        addWoodFamily(output, ModBlocks.PLANKS_BALSAM, ModBlocks.STAIRS_BALSAM, ModBlocks.SLAB_PLANKS_BALSAM,
                ModBlocks.FENCE_BALSAM, ModBlocks.FENCE_GATE_BALSAM, ModBlocks.DOOR_BALSAM);
        addBlocks(output, ModBlocks.LEAVES_BALSAM, ModBlocks.CHEST_BALSAM);

        addWoodFamily(output, ModBlocks.PLANKS_WHITE, ModBlocks.STAIRS_WHITE, ModBlocks.SLAB_PLANKS_WHITE,
                ModBlocks.FENCE_WHITE, ModBlocks.FENCE_GATE_WHITE, ModBlocks.DOOR_WHITE);
        addBlocks(output, ModBlocks.CHEST_WHITE);

        addWoodFamily(output, ModBlocks.PLANKS_BAMBOO, ModBlocks.STAIRS_BAMBOO, ModBlocks.SLAB_PLANKS_BAMBOO,
                ModBlocks.FENCE_BAMBOO, ModBlocks.FENCE_GATE_BAMBOO, ModBlocks.DOOR_BAMBOO);
        addBlocks(output, ModBlocks.CHEST_BAMBOO);

        addBlocks(output, ModBlocks.LOG_ROTTEN);
        addWoodFamily(output, ModBlocks.PLANKS_ROTTEN, ModBlocks.STAIRS_ROTTEN, ModBlocks.SLAB_PLANKS_ROTTEN,
                ModBlocks.FENCE_ROTTEN, ModBlocks.FENCE_GATE_ROTTEN, ModBlocks.DOOR_ROTTEN);
        addBlocks(output, ModBlocks.CHEST_ROTTEN);

        addBlocks(output, ModBlocks.LOG_MARSHWOOD);
        addWoodFamily(output, ModBlocks.PLANKS_MARSHWOOD, ModBlocks.STAIRS_MARSHWOOD, ModBlocks.SLAB_PLANKS_MARSHWOOD,
                ModBlocks.FENCE_MARSHWOOD, ModBlocks.FENCE_GATE_MARSHWOOD, ModBlocks.DOOR_MARSHWOOD);
        addBlocks(output, ModBlocks.LEAVES_MARSHWOOD, ModBlocks.CHEST_MARSHWOOD);

        addBlocks(output, ModBlocks.LOG_SCORCHED);
        addWoodFamily(output, ModBlocks.PLANKS_SCORCHED, ModBlocks.STAIRS_SCORCHED, ModBlocks.SLAB_PLANKS_SCORCHED,
                ModBlocks.FENCE_SCORCHED, ModBlocks.FENCE_GATE_SCORCHED, ModBlocks.DOOR_SCORCHED);
        addBlocks(output, ModBlocks.CHEST_SCORCHED);

        addWoodFamily(output, ModBlocks.PLANKS_VARNISHED, ModBlocks.STAIRS_VARNISHED, ModBlocks.SLAB_PLANKS_VARNISHED,
                ModBlocks.FENCE_VARNISHED, ModBlocks.FENCE_GATE_VARNISHED, ModBlocks.DOOR_VARNISHED);
        addBlocks(output, ModBlocks.CHEST_VARNISHED);

        addBlocks(output, ModBlocks.PETRIFIED_WOOD_ROCK, ModBlocks.PETRIFIED_WOOD_ROCK_2,
                ModBlocks.PETRIFIED_WOOD_ROCK_3, ModBlocks.PETRIFIED_WOOD_ROCK_4, ModBlocks.PETRIFIED_WOOD_ROCK_5,
                ModBlocks.PETRIFIED_WOOD_ROCK_6, ModBlocks.PETRIFIED_BARK_RED, ModBlocks.PETRIFIED_BARK_BROWN);

        addBlocks(output, ModBlocks.PLANKS_PETRIFIED, ModBlocks.STAIRS_PETRIFIED, ModBlocks.SLAB_PLANKS_PETRIFIED,
                ModBlocks.WALL_PETRIFIED, ModBlocks.DOOR_PETRIFIED, ModBlocks.CHEST_PETRIFIED);

        addBlocks(output, ModBlocks.UMBERSTONE, ModBlocks.STAIRS_UMBERSTONE, ModBlocks.SLAB_UMBERSTONE,
                ModBlocks.WALL_UMBERSTONE, ModBlocks.UMBERSTONE_PRESSURE_PLATE, ModBlocks.UMBERSTONE_BUTTON,
                ModBlocks.UMBERSTONE_PILLAR);
        addBlocks(output, ModBlocks.UMBERCOBBLE, ModBlocks.STAIRS_UMBERCOBBLE, ModBlocks.SLAB_UMBERCOBBLE,
                ModBlocks.WALL_UMBERCOBBLE);
        addBlocks(output, ModBlocks.UMBERCOBBLE_MOSSY, ModBlocks.STAIRS_UMBERCOBBLE_MOSSY,
                ModBlocks.SLAB_UMBERCOBBLE_MOSSY, ModBlocks.WALL_UMBERCOBBLE_MOSSY);
        addBlocks(output, ModBlocks.UMBERCOBBLE_WEBBED, ModBlocks.STAIRS_UMBERCOBBLE_WEBBED,
                ModBlocks.SLAB_UMBERCOBBLE_WEBBED, ModBlocks.WALL_UMBERCOBBLE_WEBBED);
        addBlocks(output, ModBlocks.UMBERSTONE_BRICKS, ModBlocks.STAIRS_UMBERSTONE_BRICKS,
                ModBlocks.SLAB_UMBERSTONE_BRICKS, ModBlocks.WALL_UMBERSTONE_BRICKS);
        addBlocks(output, ModBlocks.UMBERTILE_SMOOTH, ModBlocks.STAIRS_UMBERTILE_SMOOTH,
                ModBlocks.SLAB_UMBERTILE_SMOOTH, ModBlocks.WALL_UMBERTILE_SMOOTH);
        addBlocks(output, ModBlocks.UMBERTILE_SMOOTH_SMALL, ModBlocks.STAIRS_UMBERTILE_SMOOTH_SMALL,
                ModBlocks.SLAB_UMBERTILE_SMOOTH_SMALL, ModBlocks.WALL_UMBERTILE_SMOOTH_SMALL);
        addBlocks(output, ModBlocks.UMBERPAVER, ModBlocks.STAIRS_UMBERPAVER, ModBlocks.SLAB_UMBERPAVER,
                ModBlocks.WALL_UMBERPAVER);
        addBlocks(output, ModBlocks.UMBERPAVER_MOSSY, ModBlocks.STAIRS_UMBERPAVER_MOSSY,
                ModBlocks.SLAB_UMBERPAVER_MOSSY, ModBlocks.WALL_UMBERPAVER_MOSSY);
        addBlocks(output, ModBlocks.UMBERPAVER_WEBBED, ModBlocks.STAIRS_UMBERPAVER_WEBBED,
                ModBlocks.SLAB_UMBERPAVER_WEBBED, ModBlocks.WALL_UMBERPAVER_WEBBED);

        addBlocks(output, ModBlocks.AMBER, ModBlocks.STAIRS_AMBER, ModBlocks.SLAB_AMBER, ModBlocks.WALL_AMBER,
                ModBlocks.AMBER_DOOR, ModBlocks.AMBER_GLASS);
        addBlocks(output, ModBlocks.AMBER_BRICKS, ModBlocks.STAIRS_AMBER_BRICKS, ModBlocks.SLAB_AMBER_BRICKS,
                ModBlocks.WALL_AMBER_BRICKS);

        addBlocks(output, ModBlocks.MUD, ModBlocks.MUD_BRICKS, ModBlocks.STAIRS_MUD_BRICKS, ModBlocks.SLAB_MUD_BRICKS,
                ModBlocks.WALL_MUD_BRICKS);
        addBlocks(output, ModBlocks.MIR_BRICKS, ModBlocks.STAIRS_MIR_BRICKS, ModBlocks.SLAB_MIR_BRICKS,
                ModBlocks.WALL_MIR_BRICKS);
        addBlocks(output, ModBlocks.WASP_NEST, ModBlocks.STAIRS_WASP_NEST);
    }

    private static void addWoodFamily(CreativeModeTab.Output output, DeferredBlock<Block> planks, ItemLike stairs,
                                      ItemLike slab, ItemLike fence, ItemLike fenceGate, ItemLike door) {
        var wood = ModBlocks.WOOD_VARIANTS.stream().filter(variants -> variants.planks() == planks)
                .findFirst().orElseThrow();
        addBlocks(output, planks, stairs, slab, fence, fenceGate, door,
                wood.trapdoor(), wood.pressurePlate(), wood.button());
        // Restore signs after their textures are ready.
        // output.accept(wood.sign());
    }

    private static void addBlocks(CreativeModeTab.Output output, ItemLike... blocks) {
        for (var block : blocks) output.accept(block);
    }

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> ITEMS = CREATIVE_MODE_TABS.register(
            "items",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable(String.format("%s.items", Erebus.MODID)))
                    .icon(() -> ModItems.BEETLE_LARVA_RAW.get().getDefaultInstance())
                    .displayItems((_, output) -> {
                        output.accept(ModItems.PLATE_EXO);
                        output.accept(ModItems.JADE);
                        output.accept(ModItems.SHARD_BONE);
                        output.accept(ModItems.BAMBOO);
                        output.accept(ModItems.COMPOUND_EYES);
                        output.accept(ModItems.COMPOUND_LENS);
                        output.accept(ModItems.FLY_WING);
                        output.accept(ModItems.PETRIFIED_WOOD);
                        output.accept(ModItems.BIO_VELOCITY);
                        output.accept(ModItems.ELASTIC_FIBER);
                        output.accept(ModItems.WASP_STING);
                        output.accept(ModItems.RED_GEM);
                        output.accept(ModItems.BIO_LUMINESCENCE);
                        output.accept(ModItems.SUPERNATURAL_VELOCITY);
                        output.accept(ModItems.ALTAR_FRAGMENT);
                        output.accept(ModItems.REINFORCED_PLATE_EXO);
                        output.accept(ModItems.GLIDER_WING);
                        output.accept(ModItems.SCORPION_PINCER);
                        output.accept(ModItems.CAMO_POWDER);
                        output.accept(ModItems.NECTAR);
                        output.accept(ModItems.HONEY_DRIP);
                        output.accept(ModItems.POISON_GLAND);
                        output.accept(ModItems.MUD_BRICK);
                        output.accept(ModItems.WHETSTONE_POWDER);
                        output.accept(ModItems.DRAGONFLY_WING);
                        output.accept(ModItems.BLUEBELL_PETAL);
                        output.accept(ModItems.PAPYRUS);
                        output.accept(ModItems.ENHANCED_GLIDER_WING);
                        output.accept(ModItems.REPELLENT);
                        output.accept(ModItems.MUCUS_CHARGE);
                        output.accept(ModItems.NETTLE_LEAVES);
                        output.accept(ModItems.NETTLE_FLOWERS);
                        output.accept(ModItems.DARK_FRUIT_SEEDS);
                        output.accept(ModItems.MOSS_BALL);
                        output.accept(ModItems.GLOWSHROOM);
                        output.accept(ModItems.PLATE_EXO_RHINO);
                        output.accept(ModItems.RHINO_BEETLE_HORN);
                        output.accept(ModItems.ANT_PHEROMONES);
                        output.accept(ModItems.GAEAN_GEM);
                        output.accept(ModItems.CRIMSON_HEART);
                        output.accept(ModItems.RESIN);
                        output.accept(ModItems.AMBER_STAR);
                        output.accept(ModItems.MUSIC_DISC_AMBIENT_BUG_IN_THE_SYSTEM);
                        output.accept(ModItems.INGOT_ALUMINUM);
                        output.accept(ModItems.INGOT_LEAD);
                        output.accept(ModItems.INGOT_SILVER);
                        output.accept(ModItems.INGOT_TIN);
                        output.accept(ModItems.GNEISS_ROCK);
                        output.accept(ModItems.HIDE_SHROOM);
                        output.accept(ModItems.BEETLE_RIDING_KIT);
                        output.accept(ModItems.BEETLE_TAMING_AMULET);
                        output.accept(ModItems.UMBERGOLEM_CORE);
                        output.accept(ModItems.UMBERGOLEM_HEAD);
                        output.accept(ModItems.UMBERGOLEM_CLAW);
                        output.accept(ModItems.UMBERGOLEM_LEGS);
                        output.accept(ModItems.JADE_BERRIES);
                        output.accept(ModItems.BOGMAW_ROOT);
                        output.accept(ModItems.HYDROFUGE);
                        output.accept(ModItems.WATER_REPELLENT);
                        output.accept(ModItems.SMOOTHIE_GLASS);
                        output.accept(ModItems.MAGMA_CRAWLER_EYE);
                        output.accept(ModItems.STEW_POT);
                        output.accept(ModItems.TITAN_STEW);
                        output.accept(ModItems.FORCE_KEY);
                        output.accept(ModItems.SOUL_CRYSTAL);
                        output.accept(ModItems.PLATE_ZOMBIE_ANT);
                        output.accept(ModItems.STAG_BEETLE_MANDIBLES);
                        output.accept(ModItems.TERPSISHROOM);
                        output.accept(ModItems.BAMBOO_PIPE_WRENCH);
                        output.accept(ModItems.TEMPLE_ROCK);
                        output.accept(ModItems.BEETLE_LARVA_RAW);
                        output.accept(ModItems.BEETLE_LARVA_COOKED);
                        output.accept(ModItems.GRASSHOPPER_LEG_RAW);
                        output.accept(ModItems.GRASSHOPPER_LEG_COOKED);
                        output.accept(ModItems.TARANTULA_LEG_RAW);
                        output.accept(ModItems.TARANTULA_LEG_COOKED);
                        output.accept(ModItems.BAMBOO_SOUP);
                        output.accept(ModItems.MELONADE);
                        output.accept(ModItems.MELONADE_SPARKLY);
                        output.accept(ModItems.LARVAE_ON_STICK);
                        output.accept(ModItems.HONEY_SANDWICH);
                        output.accept(ModItems.DARK_FRUIT);
                        output.accept(ModItems.TITAN_CHOP_RAW);
                        output.accept(ModItems.TITAN_CHOP_COOKED);
                        output.accept(ModItems.SWAMP_BERRIES);
                        output.accept(ModItems.CABBAGE);
                        output.accept(ModItems.TITAN_STEW_COOKED);
                        output.accept(ModItems.PRICKLY_PEAR_RAW);
                        output.accept(ModItems.PRICKLY_PEAR_COOKED);
                        output.accept(ModItems.DARK_FRUIT_PIE);
                        output.accept(ModItems.HEART_BERRIES);
                        output.accept(ModItems.LIFE_BLOOD);
                        output.accept(ModItems.STAG_HEART_RAW);
                        output.accept(ModItems.STAG_HEART_COOKED);
                        output.accept(ModItems.GREEN_TEA_GRASSHOPPER);
                        output.accept(ModItems.MONEY_HONEY);
                        output.accept(ModItems.NOTHING_IN_THE_MIDDLE);
                        output.accept(ModItems.GREEN_GIANT);
                        output.accept(ModItems.SEEDY_GOODNESS);
                        output.accept(ModItems.GIVIN_ME_THE_BLUES);
                        output.accept(ModItems.HOT_HOT_BABY);
                        output.accept(ModItems.DONT_MEDDLE_WITH_THE_NETTLE);
                        output.accept(ModItems.LIQUID_GOLD);
                        output.accept(ModItems.BRYUFS_BREW);
                        output.accept(ModItems.MUD_SCARAB);
                        output.accept(ModItems.IRON_SCARAB);
                        output.accept(ModItems.GOLD_SCARAB);
                        output.accept(ModItems.JADE_SCARAB);
                        output.accept(ModItems.MUD_UMBERGOLEM);
                        output.accept(ModItems.IRON_UMBERGOLEM);
                        output.accept(ModItems.GOLD_UMBERGOLEM);
                        output.accept(ModItems.JADE_UMBERGOLEM);
                        output.accept(ModItems.BAMBUCKET);
                        output.accept(ModItems.ANTI_VENOM_BOTTLE);
                        output.accept(BamBucketItem.filledTemplate(BamBucketItem.antiVenomContents()).create());
                        output.accept(ModItems.WHETSTONE);
                        for (int level = 1; level <= 5; level++) {
                            var whetstone = new ItemStack(ModItems.WHETSTONE.get());
                            whetstone.set(ModDataComponents.WHETSTONE_LEVEL, level);
                            output.accept(whetstone);
                        }
                        output.accept(ModItems.PORTAL_ACTIVATOR);
                        output.accept(ModItems.COMPOST);
                        output.accept(ModItems.PLANTICIDE);
                        output.accept(ModItems.SMOOTHIE_BOOK);
                        output.accept(ModItems.HORN_OF_SUMMONING);
                    })
                    .build()
    );

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> GEAR = CREATIVE_MODE_TABS.register(
            "gear",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable(String.format("%s.gear", Erebus.MODID)))
                    .icon(() -> ModItems.JADE_PICKAXE.get().getDefaultInstance())
                    .displayItems((_, output) -> {
                        output.accept(ModItems.JADE_HELMET);
                        output.accept(ModItems.JADE_CHESTPLATE);
                        output.accept(ModItems.JADE_LEGGINGS);
                        output.accept(ModItems.JADE_BOOTS);
                        output.accept(ModItems.JADE_SWORD);
                        output.accept(ModItems.JADE_PICKAXE);
                        output.accept(ModItems.JADE_AXE);
                        output.accept(ModItems.JADE_SHOVEL);
                        output.accept(ModItems.JADE_PAXEL);
                        output.accept(ModItems.JADE_HOE);
                        output.accept(ModItems.EXOSKELETON_HELMET);
                        output.accept(ModItems.EXOSKELETON_CHESTPLATE);
                        output.accept(ModItems.EXOSKELETON_LEGGINGS);
                        output.accept(ModItems.EXOSKELETON_BOOTS);
                        output.accept(ModItems.REIN_EXOSKELETON_HELMET);
                        output.accept(ModItems.REIN_EXOSKELETON_CHESTPLATE);
                        output.accept(ModItems.REIN_EXOSKELETON_LEGGINGS);
                        output.accept(ModItems.REIN_EXOSKELETON_BOOTS);
                        output.accept(ModItems.RHINO_EXOSKELETON_HELMET);
                        output.accept(ModItems.RHINO_EXOSKELETON_CHESTPLATE);
                        output.accept(ModItems.RHINO_EXOSKELETON_LEGGINGS);
                        output.accept(ModItems.RHINO_EXOSKELETON_BOOTS);
                        output.accept(ModItems.BAMBOO_HELMET);
                        output.accept(ModItems.BAMBOO_CHESTPLATE);
                        output.accept(ModItems.BAMBOO_LEGGINGS);
                        output.accept(ModItems.BAMBOO_BOOTS);
                        output.accept(ModItems.BAMBUCKET);
                        output.accept(ModItems.REIN_COMPOUND_GOGGLES);
                        output.accept(ModItems.COMPOUND_GOGGLES);
                        output.accept(ModItems.SPRINT_LEGGINGS);
                        var maxSprintLeggings = new ItemStack(ModItems.SPRINT_LEGGINGS.get());
                        maxSprintLeggings.set(ModDataComponents.SPRINT_LEGGINGS, new SprintLeggingsData(9));
                        output.accept(maxSprintLeggings);
                        output.accept(ModItems.JUMP_BOOTS);
                        output.accept(ModItems.GLIDER_CHESTPLATE);
                        output.accept(ModItems.GLIDER_CHESTPLATE_POWERED);
                        output.accept(ModItems.MUSHROOM_HELMET);
                        output.accept(ModItems.SPIDER_T_SHIRT);
                        output.accept(ModItems.WATER_STRIDERS);
                        output.accept(ModItems.BAMBOO_SHIELD);
                        output.accept(ModItems.EXOSKELETON_SHIELD);
                        output.accept(ModItems.JADE_SHIELD);
                        output.accept(ModItems.REIN_EXOSKELETON_SHIELD);
                        output.accept(ModItems.RHINO_EXOSKELETON_SHIELD);
                        output.accept(ModItems.ROLLED_NEWSPAPER);
                        output.accept(ModItems.WASP_SWORD);
                        output.accept(ModItems.ENHANCED_SCORPION_PINCER);
                        output.accept(ModItems.QUAKE_HAMMER);
                        output.accept(ModItems.WEB_SLINGER);
                        output.accept(ModItems.WEB_SLINGER_WITHER);
                        output.accept(ModItems.MAX_SPEED_BOW);
                        output.accept(ModItems.NECTAR_COLLECTOR);
                        output.accept(ModItems.ANT_TAMING_AMULET);
                        output.accept(ModItems.BEE_TAMING_AMULET);
                        output.accept(ModItems.WOODLOUSE_BALL);
                        output.accept(ModItems.WAND_OF_ANIMATION);
                        output.accept(ModItems.REPELLENT);
                        output.accept(ModItems.HOMING_BEECON);
                        output.accept(ModItems.HOMING_BEECON_ADVANCED);
                        output.accept(ModItems.WAND_OF_PRESERVATION);
                        output.accept(ModItems.DEATH_COMPASS);
                        output.accept(ModItems.SPRAY_CAN);
                    })
                    .build()
    );

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> PLANTS = CREATIVE_MODE_TABS.register(
            "plants",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable(String.format("%s.plants", Erebus.MODID)))
                    .icon(() -> ModBlocks.DUTCH_CAP_MUSHROOM.get().asItem().getDefaultInstance())
                    .displayItems((_, output) -> {
                        output.accept(ModItems.CABBAGE);
                        output.accept(ModBlocks.DARK_FRUIT_VINE);
                        output.accept(ModBlocks.PRICKLY_PEAR);
                        output.accept(ModBlocks.COLOSSAL_BAMBOO);
                        output.accept(ModBlocks.PETAL_BLACK);
                        output.accept(ModBlocks.PETAL_RED);
                        output.accept(ModBlocks.PETAL_BROWN);
                        output.accept(ModBlocks.PETAL_BLUE);
                        output.accept(ModBlocks.PETAL_PURPLE);
                        output.accept(ModBlocks.PETAL_CYAN);
                        output.accept(ModBlocks.PETAL_LIGHT_GRAY);
                        output.accept(ModBlocks.PETAL_GRAY);
                        output.accept(ModBlocks.PETAL_PINK);
                        output.accept(ModBlocks.PETAL_YELLOW);
                        output.accept(ModBlocks.PETAL_LIGHT_BLUE);
                        output.accept(ModBlocks.PETAL_MAGENTA);
                        output.accept(ModBlocks.PETAL_ORANGE);
                        output.accept(ModBlocks.PETAL_WHITE);
                        output.accept(ModBlocks.EXPLODING_STIGMA);
                        output.accept(ModBlocks.STEM);
                        output.accept(ModBlocks.STIGMA_BLACK);
                        output.accept(ModBlocks.STIGMA_RED);
                        output.accept(ModBlocks.STIGMA_BROWN);
                        output.accept(ModBlocks.STIGMA_BLUE);
                        output.accept(ModBlocks.STIGMA_PURPLE);
                        output.accept(ModBlocks.STIGMA_CYAN);
                        output.accept(ModBlocks.STIGMA_LIGHT_GRAY);
                        output.accept(ModBlocks.STIGMA_GRAY);
                        output.accept(ModBlocks.STIGMA_PINK);
                        output.accept(ModBlocks.STIGMA_YELLOW);
                        output.accept(ModBlocks.STIGMA_LIGHT_BLUE);
                        output.accept(ModBlocks.STIGMA_MAGENTA);
                        output.accept(ModBlocks.STIGMA_ORANGE);
                        output.accept(ModBlocks.STIGMA_WHITE);
                        output.accept(ModBlocks.STIGMA_RAINBOW);
                        output.accept(ModBlocks.FLOWER_BLACK);
                        output.accept(ModBlocks.FLOWER_RED);
                        output.accept(ModBlocks.FLOWER_BROWN);
                        output.accept(ModBlocks.FLOWER_BLUE);
                        output.accept(ModBlocks.FLOWER_PURPLE);
                        output.accept(ModBlocks.FLOWER_CYAN);
                        output.accept(ModBlocks.FLOWER_LIGHT_GRAY);
                        output.accept(ModBlocks.FLOWER_GRAY);
                        output.accept(ModBlocks.FLOWER_PINK);
                        output.accept(ModBlocks.FLOWER_YELLOW);
                        output.accept(ModBlocks.FLOWER_LIGHT_BLUE);
                        output.accept(ModBlocks.FLOWER_MAGENTA);
                        output.accept(ModBlocks.FLOWER_ORANGE);
                        output.accept(ModBlocks.FLOWER_WHITE);
                        output.accept(ModBlocks.FLOWER_RAINBOW);
                        output.accept(ModBlocks.NETTLE);
                        output.accept(ModBlocks.NETTLE_FLOWERED);
                        output.accept(ModBlocks.SWAMP_PLANT);
                        output.accept(ModBlocks.MIRE_CORAL);
                        output.accept(ModBlocks.DESERT_SHRUB);
                        output.accept(ModBlocks.FIRE_BLOOM);
                        output.accept(ModBlocks.FIDDLE_HEAD);
                        output.accept(ModBlocks.FERN);
                        output.accept(ModBlocks.THORNS);
                        output.accept(ModBlocks.BULLRUSH);
                        output.accept(ModBlocks.WEEPING_BLUEBELL);
                        output.accept(ModBlocks.SUNDEW);
                        output.accept(ModBlocks.DROUGHTED_SHRUB);
                        output.accept(ModBlocks.TALL_BLOOM);
                        output.accept(ModBlocks.TANGLED_STALK);
                        output.accept(ModBlocks.HIGH_CAPPED_MUSHROOM);
                        output.accept(ModBlocks.TALL_FERN);
                        output.accept(ModBlocks.MOSS);
                        output.accept(ModBlocks.MOULD);
                        output.accept(ModBlocks.MOSS_CULTIVATED);
                        output.accept(ModBlocks.MOULD_CULTIVATED);
                        output.accept(ModBlocks.ALGAE);
                        output.accept(ModBlocks.DARK_CAPPED_MUSHROOM);
                        output.accept(ModBlocks.SARCASTIC_CZECH_MUSHROOM);
                        output.accept(ModBlocks.GRANDMAS_SHOES_MUSHROOM);
                        output.accept(ModBlocks.DUTCH_CAP_MUSHROOM);
                        output.accept(ModBlocks.KAIZERS_FINGERS_MUSHROOM);
                        output.accept(ModBlocks.GIANT_LILY_PAD);
                        output.accept(ModBlocks.GLOWSHROOM_BLOCK);
                        output.accept(ModBlocks.GLOWSHROOM_STALK);
                        output.accept(ModBlocks.SAPLING_BAOBAB);
                        output.accept(ModBlocks.SAPLING_EUCALYPTUS);
                        output.accept(ModBlocks.SAPLING_MAHOGANY);
                        output.accept(ModBlocks.SAPLING_MOSSBARK);
                        output.accept(ModBlocks.SAPLING_ASPER);
                        output.accept(ModBlocks.SAPLING_CYPRESS);
                        output.accept(ModBlocks.SAPLING_BALSAM);
                        output.accept(ModBlocks.SAPLING_BAMBOO);
                        output.accept(ModBlocks.SAPLING_MARSHWOOD);
                        output.accept(ModItems.TURNIP);
                        output.accept(ModItems.CABBAGE_SEEDS);
                        output.accept(ModItems.MANDRAKE_ROOT);
                        output.accept(ModItems.SEED_BLACK);
                        output.accept(ModItems.SEED_RED);
                        output.accept(ModItems.SEED_BROWN);
                        output.accept(ModItems.SEED_BLUE);
                        output.accept(ModItems.SEED_PURPLE);
                        output.accept(ModItems.SEED_CYAN);
                        output.accept(ModItems.SEED_LIGHT_GRAY);
                        output.accept(ModItems.SEED_GRAY);
                        output.accept(ModItems.SEED_PINK);
                        output.accept(ModItems.SEED_YELLOW);
                        output.accept(ModItems.SEED_LIGHT_BLUE);
                        output.accept(ModItems.SEED_MAGENTA);
                        output.accept(ModItems.SEED_ORANGE);
                        output.accept(ModItems.SEED_WHITE);
                        output.accept(ModItems.SEED_RAINBOW);
                    })
                    .build()
    );

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> SPAWN_EGGS = CREATIVE_MODE_TABS.register(
            "spawn_eggs",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable(String.format("%s.spawn_eggs", Erebus.MODID)))
                    .icon(() -> ModItems.WASP_SPAWN_EGG.get().getDefaultInstance())
                    .displayItems((_, output) -> {
                        output.accept(ModItems.BEETLE_LARVA_SPAWN_EGG);
                        output.accept(ModItems.WASP_SPAWN_EGG);
                        output.accept(ModItems.CENTIPEDE_SPAWN_EGG);
                        output.accept(ModItems.BEETLE_SPAWN_EGG);
                        output.accept(ModItems.FLY_SPAWN_EGG);
                        output.accept(ModItems.BOT_FLY_SPAWN_EGG);
                        output.accept(ModItems.GRASSHOPPER_SPAWN_EGG);
                        output.accept(ModItems.LOCUST_SPAWN_EGG);
                        output.accept(ModItems.MOTH_SPAWN_EGG);
                        output.accept(ModItems.BLACK_WIDOW_SPAWN_EGG);
                        output.accept(ModItems.BOMBARDIER_BEETLE_SPAWN_EGG);
                        output.accept(ModItems.SCYTODES_SPAWN_EGG);
                        output.accept(ModItems.MONEY_SPIDER_SPAWN_EGG);
                        output.accept(ModItems.WORKER_BEE_SPAWN_EGG);
                        output.accept(ModItems.VELVET_WORM_SPAWN_EGG);
                        output.accept(ModItems.DRAGON_FLY_SPAWN_EGG);
                        output.accept(ModItems.BOT_FLY_LARVA_SPAWN_EGG);
                        output.accept(ModItems.FUNGAL_WEEVIL_SPAWN_EGG);
                        output.accept(ModItems.CROP_WEEVIL_SPAWN_EGG);
                        output.accept(ModItems.LAVA_WEB_SPIDER_SPAWN_EGG);
                        output.accept(ModItems.PUNCHROOM_SPAWN_EGG);
                        output.accept(ModItems.BLACK_ANT_SPAWN_EGG);
                        output.accept(ModItems.ZOMBIE_ANT_SPAWN_EGG);
                        output.accept(ModItems.HONEY_POT_ANT_SPAWN_EGG);
                        output.accept(ModItems.BOMBARDIER_BEETLE_LARVA_SPAWN_EGG);
                        output.accept(ModItems.ZOMBIE_ANT_SOLDIER_SPAWN_EGG);
                        output.accept(ModItems.BED_BUG_SPAWN_EGG);
                        output.accept(ModItems.MOSQUITO_SPAWN_EGG);
                        output.accept(ModItems.TARANTULA_SPAWN_EGG);
                        output.accept(ModItems.SCORPION_SPAWN_EGG);
                        output.accept(ModItems.SOLIFUGE_SPAWN_EGG);
                        output.accept(ModItems.RHINO_BEETLE_SPAWN_EGG);
                        output.accept(ModItems.GLOW_WORM_SPAWN_EGG);
                        output.accept(ModItems.PRAYING_MANTIS_SPAWN_EGG);
                        output.accept(ModItems.JUMPING_SPIDER_SPAWN_EGG);
                        output.accept(ModItems.FIRE_ANT_SPAWN_EGG);
                        output.accept(ModItems.TITAN_BEETLE_SPAWN_EGG);
                        output.accept(ModItems.WOODLOUSE_SPAWN_EGG);
                        output.accept(ModItems.CICADA_SPAWN_EGG);
                        output.accept(ModItems.FIRE_ANT_SOLDIER_SPAWN_EGG);
                        output.accept(ModItems.ANTLION_SPAWN_EGG);
                        output.accept(ModItems.ANTLION_MINI_BOSS_SPAWN_EGG);
                        output.accept(ModItems.CHAMELEON_TICK_SPAWN_EGG);
                        output.accept(ModItems.MIDGE_SWARM_SPAWN_EGG);
                        output.accept(ModItems.CRUSHROOM_SPAWN_EGG);
                        output.accept(ModItems.TARANTULA_MINI_BOSS_SPAWN_EGG);
                        output.accept(ModItems.TARANTULA_BABY_SPAWN_EGG);
                        output.accept(ModItems.POND_SKATER_SPAWN_EGG);
                        output.accept(ModItems.LEECH_SPAWN_EGG);
                        output.accept(ModItems.BLOOD_SNAIL_SPAWN_EGG);
                        output.accept(ModItems.BOG_MAW_SPAWN_EGG);
                        output.accept(ModItems.MAGMA_CRAWLER_SPAWN_EGG);
                        output.accept(ModItems.UMBER_GOLEM_SPAWN_EGG);
                        output.accept(ModItems.ANTLION_BOSS_SPAWN_EGG);
                        output.accept(ModItems.STAG_BEETLE_SPAWN_EGG);
                    })
                    .build()
    );
}
