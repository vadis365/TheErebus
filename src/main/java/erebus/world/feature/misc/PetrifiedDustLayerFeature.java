package erebus.world.feature.misc;

import erebus.world.ChunkBiomeAnchorPlacement;
import erebus.world.feature.ErebusFeature;
import net.minecraft.world.level.levelgen.placement.BiomeFilter;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;

import java.util.List;

public class PetrifiedDustLayerFeature extends ErebusFeature {
    public PetrifiedDustLayerFeature() {
        super("petrified_dust_layer");
    }

    @Override
    public List<PlacementModifier> getPlacementModifiers() {
        return List.of(ChunkBiomeAnchorPlacement.INSTANCE, BiomeFilter.biome());
    }
}
