package erebus.world;

import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.placement.*;

import java.util.List;

public class ModOrePlacement {

    public static List<PlacementModifier> legacyOrePlacement(float chance, int min, int max, int extraMin, int extraMax, int low, int high) {
        return legacyOrePlacement(chance, min, max, extraMin, extraMax, low, high, 3);
    }

    public static List<PlacementModifier> legacyOrePlacement(float chance, int min, int max, int extraMin, int extraMax, int low, int high, int exposureRadius) {
        return List.of(new OreCountPlacement(chance, min, max, extraMin, extraMax),
                new OreExposurePlacement(low, high, exposureRadius), BiomeFilter.biome());
    }

    public static List<PlacementModifier> orePlacement(int count, int low, int high) {
        return orePlacement(CountPlacement.of(count), HeightRangePlacement.uniform(VerticalAnchor.absolute(low), VerticalAnchor.absolute(high)));
    }

    public static List<PlacementModifier> orePlacement(int count) {
        return orePlacement(count, 5, 112);
    }

    private static List<PlacementModifier> orePlacement(PlacementModifier countPlacement, PlacementModifier heightRange) {
        return List.of(countPlacement, InSquarePlacement.spread(), heightRange, BiomeFilter.biome());
    }

    public static List<PlacementModifier> rareOrePlacement(int chance) {
        return rareOrePlacement(chance, 5, 112);
    }

    public static List<PlacementModifier> rareOrePlacement(int chance, int low, int high) {
        return orePlacement(RarityFilter.onAverageOnceEvery(chance), HeightRangePlacement.uniform(VerticalAnchor.absolute(low), VerticalAnchor.absolute(high)));
    }
}
