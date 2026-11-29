package erebus.datagen.advancement;

import erebus.Erebus;
import erebus.item.BamBucketItem;
import erebus.registries.blocks.ModBlocks;
import erebus.registries.data.ModDataComponents;
import erebus.registries.entity.ModEntities;
import erebus.registries.item.ModItems;
import erebus.registries.world.ModBiomes;
import erebus.registries.world.ModDimensionRegistries;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementRequirements;
import net.minecraft.advancements.AdvancementType;
import net.minecraft.advancements.criterion.*;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentExactPredicate;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.function.Consumer;

import static net.minecraft.advancements.AdvancementType.*;

public class ExplorationAdvancements extends ModAdvancementsHelper {

    public AdvancementHolder root;
    public AdvancementHolder antivenom;
    public AdvancementHolder arborist;
    public AdvancementHolder beetledrink;
    public AdvancementHolder beetlejuice;
    public AdvancementHolder entomology;
    public AdvancementHolder exo_set;
    public AdvancementHolder find_beetles;
    public AdvancementHolder jade_ore;
    public AdvancementHolder jade_set;
    public AdvancementHolder kill_all;
    public AdvancementHolder newspaper;
    public AdvancementHolder petrified_chest;
    public AdvancementHolder petrified_wood;
    public AdvancementHolder planticide;
    public AdvancementHolder poison_sac;
    public AdvancementHolder quicksand;
    public AdvancementHolder reinexo_set;
    public AdvancementHolder repellent;
    public AdvancementHolder rhino_beetle;
    public AdvancementHolder rhino_exo_set;
    public AdvancementHolder smoothie_all;
    public AdvancementHolder smoothie_book;
    public AdvancementHolder smoothie_blender;
    public AdvancementHolder spray_can;
    public AdvancementHolder stung;
    public AdvancementHolder titan_beetle;
    public AdvancementHolder titan_stew;
    public AdvancementHolder traveller;
    public AdvancementHolder water_repellent;
    public AdvancementHolder water_striders;
    public AdvancementHolder whetstone;
    public AdvancementHolder woodlouse;
    public AdvancementHolder woodlouse_ball;

    public ExplorationAdvancements() {
        super("exploration");
    }

    @Override
    public void generate(HolderLookup.@NotNull Provider provider, @NotNull Consumer<AdvancementHolder> consumer) {
        HolderLookup<Item> items = provider.lookupOrThrow(Registries.ITEM);
        HolderLookup<EntityType<?>> entities = provider.lookupOrThrow(Registries.ENTITY_TYPE);
        setConsumer(consumer);

        root = save(
                getRootBuilder(TASK, ModBlocks.PORTAL, "root", Erebus.prefix("block/umberstone"))
                        .addCriterion("enter_dimension", PlayerTrigger.TriggerInstance.located(LocationPredicate.Builder.location().setDimension(ModDimensionRegistries.DIMENSION_KEY)))
                        .requirements(AdvancementRequirements.allOf(List.of("enter_dimension"))),
                "root");

        smoothie_blender = createSimpleAdvancementWithParent(root, TASK, ModBlocks.BLENDER, "smoothie_blender", "has_blender", hasItems(ModBlocks.BLENDER));
        entomology = save(addEntities(entities, getAdvancedBuilderWithParent(root, CHALLENGE, ModItems.PLATE_EXO, "entomology"), false), "entomology");
        petrified_wood = createSimpleAdvancementWithParent(root, TASK, ModBlocks.ORE_PETRIFIED_WOOD, "petrified_wood", "has_petrified_wood", hasItems(ModItems.PETRIFIED_WOOD));
        quicksand = createSimpleAdvancementWithParent(root, TASK, ModBlocks.QUICK_SAND, "quicksand", "has_quicksand", EnterBlockTrigger.TriggerInstance.entersBlock(ModBlocks.QUICK_SAND.get()));
        kill_all = save(addEntities(entities, getAdvancedBuilderWithParent(entomology, CHALLENGE, ModItems.JADE_SWORD, "kill_all"), true), "kill_all");

        arborist = save(
                getAdvancedBuilderWithParent(root, AdvancementType.CHALLENGE, ModBlocks.SAPLING_MAHOGANY.get(), "arborist")
                        .addCriterion("collect_mossbark_sapling", InventoryChangeTrigger.TriggerInstance.hasItems(ModBlocks.SAPLING_MOSSBARK.get()))
                        .addCriterion("collect_asper_sapling", InventoryChangeTrigger.TriggerInstance.hasItems(ModBlocks.SAPLING_ASPER.get()))
                        .addCriterion("collect_eucalyptus_sapling", InventoryChangeTrigger.TriggerInstance.hasItems(ModBlocks.SAPLING_EUCALYPTUS.get()))
                        .addCriterion("collect_mahogany_sapling", InventoryChangeTrigger.TriggerInstance.hasItems(ModBlocks.SAPLING_MAHOGANY.get()))
                        .addCriterion("collect_balsam_sapling", InventoryChangeTrigger.TriggerInstance.hasItems(ModBlocks.SAPLING_BALSAM.get()))
                        .addCriterion("collect_baobab_sapling", InventoryChangeTrigger.TriggerInstance.hasItems(ModBlocks.SAPLING_BAOBAB.get()))
                        .addCriterion("collect_marshwood_sapling", InventoryChangeTrigger.TriggerInstance.hasItems(ModBlocks.SAPLING_MARSHWOOD.get()))
                        .addCriterion("collect_cypress_sapling", InventoryChangeTrigger.TriggerInstance.hasItems(ModBlocks.SAPLING_CYPRESS.get()))
                        .requirements(AdvancementRequirements.allOf(List.of(
                                "collect_mossbark_sapling",
                                "collect_asper_sapling",
                                "collect_eucalyptus_sapling",
                                "collect_mahogany_sapling",
                                "collect_balsam_sapling",
                                "collect_baobab_sapling",
                                "collect_marshwood_sapling",
                                "collect_cypress_sapling"
                        ))),
                "arborist"
        );
        jade_ore = createSimpleAdvancementWithParent(root, TASK, ModBlocks.ORE_JADE, "jade_ore", "has_jade_ore", hasItems(ModBlocks.ORE_JADE));

        antivenom = save(
                getAdvancedBuilderWithParent(smoothie_blender, TASK, ModItems.ANTI_VENOM_BOTTLE, "antivenom")
                        .addCriterion("has_antivenom_bottle", hasItems(ModItems.ANTI_VENOM_BOTTLE))
                        .addCriterion("has_antivenom_bambucket", InventoryChangeTrigger.TriggerInstance.hasItems(
                                ItemPredicate.Builder.item().of(items, ModItems.FILLED_BAMBUCKET)
                                        .withComponents(DataComponentMatchers.Builder.components()
                                                .exact(DataComponentExactPredicate.expect(ModDataComponents.BAMBUCKET_FLUID.get(),
                                                        BamBucketItem.antiVenomContents())).build())))
                        .addCriterion("has_antivenom_bucket", hasItems(ModItems.ANTI_VENOM_BUCKET))
                        .requirements(AdvancementRequirements.anyOf(List.of("has_antivenom_bottle", "has_antivenom_bambucket", "has_antivenom_bucket"))),
                "antivenom"
        );

        find_beetles = save(
                getAdvancedBuilderWithParent(entomology, TASK, ModItems.BEETLE_LARVA_RAW, "find_beetles")
                        .addCriterion("find_rhino", seen(entities, ModEntities.RHINO_BEETLE))
                        .addCriterion("find_titan", seen(entities, ModEntities.TITAN_BEETLE))
                        .addCriterion("find_stag", seen(entities, ModEntities.STAG_BEETLE))
                        .addCriterion("find_bombardier", seen(entities, ModEntities.BOMBARDIER_BEETLE))
                        .addCriterion("find_bombardier_larva", seen(entities, ModEntities.BOMBARDIER_BEETLE_LARVA))
                        .addCriterion("find_beetle", seen(entities, ModEntities.BEETLE))
                        .addCriterion("find_larva", seen(entities, ModEntities.BEETLE_LARVA))
                        .requirements(AdvancementRequirements.allOf(List.of("find_rhino", "find_titan", "find_stag", "find_bombardier", "find_bombardier_larva", "find_beetle", "find_larva"))),
                "find_beetles"
        );

        var juiceBambucket = ItemPredicate.Builder.item().of(items, ModItems.FILLED_BAMBUCKET)
                .withComponents(DataComponentMatchers.Builder.components()
                        .exact(DataComponentExactPredicate.expect(ModDataComponents.BAMBUCKET_FLUID.get(),
                                BamBucketItem.beetleJuiceContents())).build());
        beetlejuice = save(
                getAdvancedBuilderWithParent(find_beetles, TASK, ModItems.BEETLE_JUICE_BUCKET, "beetlejuice")
                        .addCriterion("bambucket", InventoryChangeTrigger.TriggerInstance.hasItems(juiceBambucket.build()))
                        .addCriterion("bucket", hasItems(ModItems.BEETLE_JUICE_BUCKET))
                        .requirements(AdvancementRequirements.anyOf(List.of("bambucket", "bucket"))),
                "beetlejuice"
        );
        beetledrink = save(getAdvancedBuilderWithParent(beetlejuice, TASK, ModItems.BEETLE_JUICE_BUCKET, "beetledrink")
                .addCriterion("drink_juice", ConsumeItemTrigger.TriggerInstance.usedItem(items, ModItems.BEETLE_JUICE_BUCKET))
                .addCriterion("drink_bambucket", ConsumeItemTrigger.TriggerInstance.usedItem(juiceBambucket))
                .requirements(AdvancementRequirements.anyOf(List.of("drink_juice", "drink_bambucket"))), "beetledrink");

        exo_set = save(
                getAdvancedBuilderWithParent(entomology, GOAL, ModItems.EXOSKELETON_CHESTPLATE, "exo_set")
                        .addCriterion("has_helm", hasItems(ModItems.EXOSKELETON_HELMET))
                        .addCriterion("has_chest", hasItems(ModItems.EXOSKELETON_CHESTPLATE))
                        .addCriterion("has_legs", hasItems(ModItems.EXOSKELETON_LEGGINGS))
                        .addCriterion("has_boots", hasItems(ModItems.EXOSKELETON_BOOTS))
                        .addCriterion("has_shield", hasItems(ModItems.EXOSKELETON_SHIELD))
                        .requirements(AdvancementRequirements.allOf(List.of("has_helm", "has_chest", "has_legs", "has_boots", "has_shield"))),
                "exo_set"
        );

        jade_set = save(
                getAdvancedBuilderWithParent(jade_ore, GOAL, ModItems.JADE_PAXEL, "jade_set")
                        .addCriterion("has_helm", hasItems(ModItems.JADE_HELMET))
                        .addCriterion("has_chest", hasItems(ModItems.JADE_CHESTPLATE))
                        .addCriterion("has_legs", hasItems(ModItems.JADE_LEGGINGS))
                        .addCriterion("has_boots", hasItems(ModItems.JADE_BOOTS))
                        .addCriterion("has_paxel", hasItems(ModItems.JADE_PAXEL))
                        .requirements(AdvancementRequirements.allOf(List.of("has_helm", "has_chest", "has_legs", "has_boots", "has_paxel"))),
                "jade_set"
        );
        woodlouse = createSimpleAdvancementWithParent(entomology, TASK, ModBlocks.LOG_HOLLOW, "woodlouse", "killed_woodlouse", killed(entities, ModEntities.WOODLOUSE));
        woodlouse_ball = createSimpleAdvancementWithParent(woodlouse, TASK, ModItems.WOODLOUSE_BALL, "woodlouse_ball", "ball", hasItems(ModItems.WOODLOUSE_BALL));
        whetstone = save(
                getAdvancedBuilderWithParent(woodlouse, TASK, ModItems.WHETSTONE, "whetstone")
                        .addCriterion("has_powder", hasItems(ModItems.WHETSTONE_POWDER))
                        .addCriterion("has_whetstone", InventoryChangeTrigger.TriggerInstance.hasItems(ItemPredicate.Builder.item().of(items, ModItems.WHETSTONE)
                                .withComponents(DataComponentMatchers.Builder.components().exact(DataComponentExactPredicate.expect(ModDataComponents.WHETSTONE_LEVEL.get(), 1)).build())))
                        .requirements(AdvancementRequirements.allOf(List.of("has_powder", "has_whetstone"))),
                "whetstone"
        );
        newspaper = createSimpleAdvancementWithParent(whetstone, TASK, ModItems.ROLLED_NEWSPAPER, "newspaper", "has_newspaper", hasItems(ModItems.ROLLED_NEWSPAPER));
        petrified_chest = createSimpleAdvancementWithParent(petrified_wood, TASK, ModBlocks.CHEST_PETRIFIED, "petrified_chest", "has_petrified_chest", hasItems(ModBlocks.CHEST_PETRIFIED));
        poison_sac = createSimpleAdvancementWithParent(entomology, TASK, ModItems.POISON_GLAND, "poison_sac", "has_poison_sac", hasItems(ModItems.POISON_GLAND));
        planticide = createSimpleAdvancementWithParent(poison_sac, TASK, ModItems.PLANTICIDE, "planticide", "has_planticide", hasItems(ModItems.PLANTICIDE));
        reinexo_set = save(
                getAdvancedBuilderWithParent(exo_set, GOAL, ModItems.REIN_EXOSKELETON_CHESTPLATE, "reinexo_set")
                        .addCriterion("has_helm", hasItems(ModItems.REIN_EXOSKELETON_HELMET))
                        .addCriterion("has_chest", hasItems(ModItems.REIN_EXOSKELETON_CHESTPLATE))
                        .addCriterion("has_legs", hasItems(ModItems.REIN_EXOSKELETON_LEGGINGS))
                        .addCriterion("has_boots", hasItems(ModItems.REIN_EXOSKELETON_BOOTS))
                        .addCriterion("has_shield", hasItems(ModItems.REIN_EXOSKELETON_SHIELD))
                        .requirements(AdvancementRequirements.allOf(List.of("has_helm", "has_chest", "has_legs", "has_boots", "has_shield"))),
                "reinexo_set"
        );
        repellent = createSimpleAdvancementWithParent(entomology, TASK, ModItems.REPELLENT, "repellent", "has_repellent", hasItems(ModItems.REPELLENT));
        rhino_beetle = save(
                getAdvancedBuilderWithParent(find_beetles, TASK, ModItems.PLATE_EXO_RHINO, "rhino_beetle")
                        .addCriterion("kill_rhino", killed(entities, ModEntities.RHINO_BEETLE))
                        .addCriterion("has_plate", hasItems(ModItems.PLATE_EXO_RHINO))
                        .addCriterion("has_horn", hasItems(ModItems.RHINO_BEETLE_HORN))
                        .requirements(AdvancementRequirements.allOf(List.of("kill_rhino", "has_plate", "has_horn"))),
                "rhino_beetle"
        );
        rhino_exo_set = save(
                getAdvancedBuilderWithParent(exo_set, GOAL, ModItems.RHINO_EXOSKELETON_CHESTPLATE, "rhino_exo_set")
                        .addCriterion("has_helm", hasItems(ModItems.RHINO_EXOSKELETON_HELMET))
                        .addCriterion("has_chest", hasItems(ModItems.RHINO_EXOSKELETON_CHESTPLATE))
                        .addCriterion("has_legs", hasItems(ModItems.RHINO_EXOSKELETON_LEGGINGS))
                        .addCriterion("has_boots", hasItems(ModItems.RHINO_EXOSKELETON_BOOTS))
                        .addCriterion("has_shield", hasItems(ModItems.RHINO_EXOSKELETON_SHIELD))
                        .requirements(AdvancementRequirements.allOf(List.of("has_helm", "has_chest", "has_legs", "has_boots", "has_shield"))),
                "rhino_exo_set"
        );
        smoothie_book = createSimpleAdvancementWithParent(smoothie_blender, TASK, ModItems.SMOOTHIE_BOOK, "smoothie_book", "has_smoothie_book", hasItems(ModItems.SMOOTHIE_BOOK));
        smoothie_all = save(
                getAdvancedBuilderWithParent(smoothie_book, CHALLENGE, ModItems.SMOOTHIE_GLASS, "smoothie_all")
                        .addCriterion("has_green_tea_grasshopper", hasItems(ModItems.GREEN_TEA_GRASSHOPPER))
                        .addCriterion("has_money_honey", hasItems(ModItems.MONEY_HONEY))
                        .addCriterion("has_nothing_in_the_middle", hasItems(ModItems.NOTHING_IN_THE_MIDDLE))
                        .addCriterion("has_green_giant", hasItems(ModItems.GREEN_GIANT))
                        .addCriterion("has_seedy_goodness", hasItems(ModItems.SEEDY_GOODNESS))
                        .addCriterion("has_givin_me_the_blues", hasItems(ModItems.GIVIN_ME_THE_BLUES))
                        .addCriterion("has_hot_hot_baby", hasItems(ModItems.HOT_HOT_BABY))
                        .addCriterion("has_dont_meddle_with_the_nettle", hasItems(ModItems.DONT_MEDDLE_WITH_THE_NETTLE))
                        .addCriterion("has_liquid_gold", hasItems(ModItems.LIQUID_GOLD))
                        .addCriterion("has_bryufs_brew", hasItems(ModItems.BRYUFS_BREW))
                        .addCriterion("has_melonade", hasItems(ModItems.MELONADE))
                        .addCriterion("has_melonade_sparkly", hasItems(ModItems.MELONADE_SPARKLY))
                        .requirements(AdvancementRequirements.allOf(List.of(
                                "has_green_tea_grasshopper",
                                "has_money_honey",
                                "has_nothing_in_the_middle",
                                "has_green_giant",
                                "has_seedy_goodness",
                                "has_givin_me_the_blues",
                                "has_hot_hot_baby",
                                "has_dont_meddle_with_the_nettle",
                                "has_liquid_gold",
                                "has_bryufs_brew",
                                "has_melonade",
                                "has_melonade_sparkly"
                        ))),
                "smoothie_all"
        );
        spray_can = createSimpleAdvancementWithParent(repellent, TASK, ModItems.SPRAY_CAN, "spray_can", "has_spray_can", hasItems(ModItems.SPRAY_CAN));
        water_repellent = save(getAdvancedBuilderWithParent(repellent, TASK, ModItems.WATER_REPELLENT, "water_repellent")
                .addCriterion("hydrofuge", hasItems(ModItems.HYDROFUGE))
                .addCriterion("water_repellent", hasItems(ModItems.WATER_REPELLENT)), "water_repellent");
        water_striders = createSimpleAdvancementWithParent(water_repellent, TASK, ModItems.WATER_STRIDERS,
                "water_striders", "repellent", hasItems(ModItems.WATER_STRIDERS));
        stung = save(Advancement.Builder.advancement().parent(entomology)
                .display(ModItems.WASP_STING, getTitle("stung"), getDescription("stung"), null, TASK, true, true, true)
                .addCriterion("wasp", EntityHurtPlayerTrigger.TriggerInstance.entityHurtPlayer(DamagePredicate.Builder.damageInstance()
                        .sourceEntity(EntityPredicate.Builder.entity().of(entities, ModEntities.WASP.get()).build())))
                .addCriterion("scorpion", EntityHurtPlayerTrigger.TriggerInstance.entityHurtPlayer(DamagePredicate.Builder.damageInstance()
                        .sourceEntity(EntityPredicate.Builder.entity().of(entities, ModEntities.SCORPION.get()).build())))
                .requirements(AdvancementRequirements.anyOf(List.of("wasp", "scorpion"))), "stung");
        titan_beetle = save(Advancement.Builder.advancement().parent(find_beetles)
                .display(ModItems.TITAN_CHOP_RAW, getTitle("titan_beetle"), getDescription("titan_beetle"), null, TASK, true, true, true)
                .addCriterion("kill_titan", killed(entities, ModEntities.TITAN_BEETLE))
                .addCriterion("get_chop", hasItems(ModItems.TITAN_CHOP_RAW)), "titan_beetle");
        titan_stew = createSimpleAdvancementWithParent(titan_beetle, TASK, ModItems.TITAN_STEW_COOKED,
                "titan_stew", "get_titan_stew", hasItems(ModItems.TITAN_STEW_COOKED));
        var biomes = provider.lookupOrThrow(Registries.BIOME);
        var travel = getAdvancedBuilderWithParent(root, CHALLENGE, Items.FILLED_MAP, "traveller");
        for (var biome : List.of(ModBiomes.UNDERGROUND_JUNGLE_KEY, ModBiomes.VOLCANIC_DESERT_KEY,
                ModBiomes.SUBTERRANEAN_SAVANNAH_KEY, ModBiomes.ELYSIAN_FIELDS_KEY, ModBiomes.ELYSIAN_FOREST_KEY,
                ModBiomes.ULTERIOR_OUTBACK_KEY, ModBiomes.FUNGAL_FOREST_KEY, ModBiomes.SUBMERGED_SWAMP_KEY,
                ModBiomes.PETRIFIED_FOREST_KEY, ModBiomes.ROOTWATER_MARSH_KEY, ModBiomes.CINDER_SCRUB_KEY,
                ModBiomes.GLOWROT_GROVES_KEY, ModBiomes.AMBER_THICKETS_KEY, ModBiomes.FOSSIL_BARRENS_KEY)) {
            travel.addCriterion(biome.identifier().getPath(), PlayerTrigger.TriggerInstance.located(
                    LocationPredicate.Builder.inBiome(biomes.getOrThrow(biome))));
        }
        traveller = save(travel, "traveller");
    }

    private Advancement.Builder addEntities(HolderGetter<EntityType<?>> holderGetter, Advancement.Builder builder, boolean isAll) {
        List<String> entities = List.of(
                "kill_beetle_larva",
                "kill_beetle",
                "kill_titan",
                "kill_rhino",
                "kill_stag",
                "kill_fly",
                "kill_bot_fly",
                "kill_mosquito",
                "kill_centipede",
                "kill_wasp",
                "kill_scorpion",
                "kill_tarantula",
                "kill_solifuge",
                "kill_solifuge_small",
                "kill_grasshopper",
                "kill_locust",
                "kill_moth",
                "kill_antlion",
                "kill_black_widow",
                "kill_glow_worm",
                "kill_bombardier_beetle",
                "kill_scytodes",
                "kill_money_spider",
                "kill_praying_mantis",
                "kill_jumping_spider",
                "kill_fire_ant",
                "kill_fire_ant_soldier",
                "kill_worker_bee",
                "kill_velvet_worm",
                "kill_dragonfly",
                "kill_fungal_weevil",
                "kill_crop_weevil",
                "kill_woodlouse",
                "kill_cicada",
                "kill_lava_web_spider",
                "kill_chameleon_tick",
                "kill_midge_swarm",
                "kill_punchroom",
                "kill_black_ant",
                "kill_zombie_ant",
                "kill_zombie_ant_soldier",
                "kill_pond_skater",
                "kill_leech",
                "kill_magma_crawler",
                "kill_blood_snail",
                "kill_bog_maw",
                "kill_honey_pot_ant",
                "kill_bed_bug",
                "kill_antlion_boss",
                "kill_tarantula_baby",
                "kill_tarantula_boss",
                "kill_bf_larva",
                "kill_bombardier_beetle_larva",
                "kill_crushroom"
        );
        builder
                .addCriterion("kill_beetle_larva", killed(holderGetter, ModEntities.BEETLE_LARVA))
                .addCriterion("kill_beetle", killed(holderGetter, ModEntities.BEETLE))
                .addCriterion("kill_titan", killed(holderGetter, ModEntities.TITAN_BEETLE))
                .addCriterion("kill_rhino", killed(holderGetter, ModEntities.RHINO_BEETLE))
                .addCriterion("kill_stag", killed(holderGetter, ModEntities.STAG_BEETLE))
                .addCriterion("kill_fly", killed(holderGetter, ModEntities.FLY))
                .addCriterion("kill_bot_fly", killed(holderGetter, ModEntities.BOT_FLY))
                .addCriterion("kill_mosquito", killed(holderGetter, ModEntities.MOSQUITO))
                .addCriterion("kill_centipede", killed(holderGetter, ModEntities.CENTIPEDE))
                .addCriterion("kill_wasp", killed(holderGetter, ModEntities.WASP))
                .addCriterion("kill_scorpion", killed(holderGetter, ModEntities.SCORPION))
                .addCriterion("kill_tarantula", killed(holderGetter, ModEntities.TARANTULA))
                .addCriterion("kill_solifuge", killed(holderGetter, ModEntities.SOLIFUGE))
                .addCriterion("kill_solifuge_small", killed(holderGetter, ModEntities.BABY_SOLIFUGE))
                .addCriterion("kill_grasshopper", killed(holderGetter, ModEntities.GRASSHOPPER))
                .addCriterion("kill_locust", killed(holderGetter, ModEntities.LOCUST))
                .addCriterion("kill_moth", killed(holderGetter, ModEntities.MOTH))
                .addCriterion("kill_antlion", killed(holderGetter, ModEntities.ANTLION))
                .addCriterion("kill_black_widow", killed(holderGetter, ModEntities.BLACK_WIDOW))
                .addCriterion("kill_glow_worm", killed(holderGetter, ModEntities.GLOW_WORM))
                .addCriterion("kill_bombardier_beetle", killed(holderGetter, ModEntities.BOMBARDIER_BEETLE))
                .addCriterion("kill_scytodes", killed(holderGetter, ModEntities.SCYTODES))
                .addCriterion("kill_money_spider", killed(holderGetter, ModEntities.MONEY_SPIDER))
                .addCriterion("kill_praying_mantis", killed(holderGetter, ModEntities.PRAYING_MANTIS))
                .addCriterion("kill_jumping_spider", killed(holderGetter, ModEntities.JUMPING_SPIDER))
                .addCriterion("kill_fire_ant", killed(holderGetter, ModEntities.FIRE_ANT))
                .addCriterion("kill_fire_ant_soldier", killed(holderGetter, ModEntities.FIRE_ANT_SOLDIER))
                .addCriterion("kill_worker_bee", killed(holderGetter, ModEntities.WORKER_BEE))
                .addCriterion("kill_velvet_worm", killed(holderGetter, ModEntities.VELVET_WORM))
                .addCriterion("kill_dragonfly", killed(holderGetter, ModEntities.DRAGON_FLY))
                .addCriterion("kill_fungal_weevil", killed(holderGetter, ModEntities.FUNGAL_WEEVIL))
                .addCriterion("kill_crop_weevil", killed(holderGetter, ModEntities.CROP_WEEVIL))
                .addCriterion("kill_woodlouse", killed(holderGetter, ModEntities.WOODLOUSE))
                .addCriterion("kill_cicada", killed(holderGetter, ModEntities.CICADA))
                .addCriterion("kill_lava_web_spider", killed(holderGetter, ModEntities.LAVA_WEB_SPIDER))
                .addCriterion("kill_chameleon_tick", killed(holderGetter, ModEntities.CHAMELEON_TICK))
                .addCriterion("kill_midge_swarm", killed(holderGetter, ModEntities.MIDGE_SWARM))
                .addCriterion("kill_punchroom", killed(holderGetter, ModEntities.PUNCHROOM))
                .addCriterion("kill_black_ant", killed(holderGetter, ModEntities.BLACK_ANT))
                .addCriterion("kill_zombie_ant", killed(holderGetter, ModEntities.ZOMBIE_ANT))
                .addCriterion("kill_zombie_ant_soldier", killed(holderGetter, ModEntities.ZOMBIE_ANT_SOLDIER))
                .addCriterion("kill_pond_skater", killed(holderGetter, ModEntities.POND_SKATER))
                .addCriterion("kill_leech", killed(holderGetter, ModEntities.LEECH))
                .addCriterion("kill_magma_crawler", killed(holderGetter, ModEntities.MAGMA_CRAWLER))
                .addCriterion("kill_blood_snail", killed(holderGetter, ModEntities.BLOOD_SNAIL))
                .addCriterion("kill_bog_maw", killed(holderGetter, ModEntities.BOG_MAW))
                .addCriterion("kill_honey_pot_ant", killed(holderGetter, ModEntities.HONEY_POT_ANT))
                .addCriterion("kill_bed_bug", killed(holderGetter, ModEntities.BED_BUG))
                .addCriterion("kill_antlion_boss", killed(holderGetter, ModEntities.ANTLION_BOSS))
                .addCriterion("kill_tarantula_baby", killed(holderGetter, ModEntities.BABY_TARANTULA))
                .addCriterion("kill_tarantula_boss", killed(holderGetter, ModEntities.TARANTULA_MINI_BOSS))
                .addCriterion("kill_bf_larva", killed(holderGetter, ModEntities.BOT_FLY_LARVA))
                .addCriterion("kill_bombardier_beetle_larva", killed(holderGetter, ModEntities.BOMBARDIER_BEETLE_LARVA))
                .addCriterion("kill_crushroom", killed(holderGetter, ModEntities.CRUSHROOM));

        if (isAll) return builder.requirements(AdvancementRequirements.allOf(entities));
        return builder.requirements(AdvancementRequirements.anyOf(entities));
    }
}
