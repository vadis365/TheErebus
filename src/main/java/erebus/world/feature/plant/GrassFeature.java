package erebus.world.feature.plant;

import erebus.world.ChunkBiomeAnchorPlacement;
import erebus.world.feature.ErebusFeature;
import net.minecraft.world.level.levelgen.placement.BiomeFilter;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;

import java.util.List;

public class GrassFeature extends ErebusFeature {
    private final boolean biomeFiltered;

    public GrassFeature(String name, boolean biomeFiltered) {
        super(name);
        this.biomeFiltered = biomeFiltered;
    }

    @Override
    public List<PlacementModifier> getPlacementModifiers() {
        return biomeFiltered ? List.of(ChunkBiomeAnchorPlacement.INSTANCE, BiomeFilter.biome()) : List.of();
    }
}
