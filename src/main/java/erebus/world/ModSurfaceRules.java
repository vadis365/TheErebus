package erebus.world;

import com.mojang.serialization.MapCodec;
import erebus.Erebus;
import erebus.registries.blocks.ModBlocks;
import erebus.registries.world.ModBiomes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Noises;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.placement.CaveSurface;

import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.List;
import java.util.function.Supplier;

import static net.minecraft.world.level.levelgen.SurfaceRules.*;

public class ModSurfaceRules {
    public static final DeferredRegister<MapCodec<? extends RuleSource>> TYPES =
            DeferredRegister.create(Registries.MATERIAL_RULE, Erebus.MODID);

    static {
        TYPES.register("biome_palette", () -> BiomeSurfaceRule.CODEC);
    }

    private static final ConditionSource FLOOR = stoneDepthCheck(0, false, 0, CaveSurface.FLOOR);
    private static final ConditionSource TOPSOIL = stoneDepthCheck(0, true, 0, CaveSurface.FLOOR);
    private static final ConditionSource SUPPORTED = not(stoneDepthCheck(0, false, 0, CaveSurface.CEILING));
    private static final ConditionSource DRY = waterBlockCheck(0, 0);

    public static RuleSource erebus() {
        var dirt = makeStateRule(Blocks.DIRT);
        var grass = makeStateRule(Blocks.GRASS_BLOCK);
        var coarseDirt = makeStateRule(Blocks.COARSE_DIRT);
        var mud = makeStateRule(ModBlocks.MUD);
        var volcanicRock = makeStateRule(ModBlocks.VOLCANIC_ROCK);
        var gneiss = makeStateRule(ModBlocks.GNEISS);
        var gravel = ifTrue(SUPPORTED, makeStateRule(ModBlocks.UMBERGRAVEL));
        var sandstone = makeStateRule(Blocks.SANDSTONE);
        var redSandstone = makeStateRule(Blocks.RED_SANDSTONE);
        var sand = supportedSand(makeStateRule(Blocks.SAND), sandstone);
        var redSand = supportedSand(makeStateRule(Blocks.RED_SAND), redSandstone);
        var bedrock = makeStateRule(Blocks.BEDROCK);

        var floor = new BiomeSurfaceRule(List.of(
                palette(sequence(ifTrue(DRY, grass), mud), ModBiomes.SUBMERGED_SWAMP_KEY, ModBiomes.ROOTWATER_MARSH_KEY),
                grassyPalette(sequence(ifTrue(DRY, grass), dirt)),
                palette(sequence(ifTrue(DRY, sequence(ifTrue(surfacePatch(0.2), grass), ifTrue(surfacePatch(0.05), coarseDirt))),
                        redSand), ModBiomes.ULTERIOR_OUTBACK_KEY),
                palette(sand, ModBiomes.VOLCANIC_DESERT_KEY),
                palette(sequence(ifTrue(surfacePatch(0.1), gneiss), ifTrue(surfacePatch(-0.12), coarseDirt),
                        ifTrue(surfacePatch(-0.35), redSand), sand), ModBiomes.CINDER_SCRUB_KEY),
                palette(sequence(ifTrue(surfacePatch(0.13), gravel), volcanicRock), ModBiomes.PETRIFIED_FOREST_KEY),
                palette(sequence(ifTrue(surfacePatch(0.12), volcanicRock), ifTrue(surfacePatch(-0.18), gravel),
                        sand), ModBiomes.FOSSIL_BARRENS_KEY)
        ));

        var subsurface = new BiomeSurfaceRule(List.of(
                grassyPalette(dirt),
                palette(dirt, ModBiomes.SUBMERGED_SWAMP_KEY, ModBiomes.ROOTWATER_MARSH_KEY),
                palette(sequence(ifTrue(DRY, ifTrue(surfacePatch(0.2), dirt)), redSandstone), ModBiomes.ULTERIOR_OUTBACK_KEY),
                palette(sandstone, ModBiomes.VOLCANIC_DESERT_KEY),
                palette(sequence(ifTrue(surfacePatch(0.1), gneiss), ifTrue(surfacePatch(-0.35), redSandstone),
                        sandstone), ModBiomes.CINDER_SCRUB_KEY),
                palette(volcanicRock, ModBiomes.PETRIFIED_FOREST_KEY),
                palette(sequence(ifTrue(surfacePatch(-0.18), volcanicRock), sandstone), ModBiomes.FOSSIL_BARRENS_KEY)
        ));

        return sequence(
                ifTrue(not(verticalGradient("bedrock_roof", VerticalAnchor.belowTop(5), VerticalAnchor.top())), bedrock),
                ifTrue(verticalGradient("bedrock_floor", VerticalAnchor.bottom(), VerticalAnchor.aboveBottom(5)), bedrock),
                ifTrue(yBlockCheck(VerticalAnchor.belowTop(5), 0), makeStateRule(ModBlocks.UMBERSTONE)),
                ifTrue(FLOOR, floor),
                ifTrue(TOPSOIL, subsurface)
        );
    }

    @SafeVarargs
    private static BiomeSurfaceRule.Palette palette(RuleSource material, ResourceKey<Biome>... biomes) {
        return new BiomeSurfaceRule.Palette(List.of(biomes), material);
    }

    private static BiomeSurfaceRule.Palette grassyPalette(RuleSource material) {
        return palette(material, ModBiomes.ELYSIAN_FIELDS_KEY, ModBiomes.ELYSIAN_FOREST_KEY, ModBiomes.FUNGAL_FOREST_KEY,
                ModBiomes.SUBTERRANEAN_SAVANNAH_KEY, ModBiomes.UNDERGROUND_JUNGLE_KEY,
                ModBiomes.GLOWROT_GROVES_KEY, ModBiomes.AMBER_THICKETS_KEY);
    }

    private static RuleSource supportedSand(RuleSource sand, RuleSource sandstone) {
        return sequence(ifTrue(SUPPORTED, sand), sandstone);
    }

    private static ConditionSource surfacePatch(double min) {
        return noiseCondition(Noises.SURFACE, min, Double.MAX_VALUE);
    }

    private static RuleSource makeStateRule(Block block) {
        return state(block.defaultBlockState());
    }

    private static RuleSource makeStateRule(Supplier<? extends Block> block) {
        return makeStateRule(block.get());
    }
}
