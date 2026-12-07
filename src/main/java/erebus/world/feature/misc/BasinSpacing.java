package erebus.world.feature.misc;

import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadType;

public enum BasinSpacing {
    ANY,
    PRIMARY,
    SECONDARY;

    // The closest selected chunks are two chunks apart. Basin footprints leave room between them.
    private static final RandomSpreadStructurePlacement SPREAD =
            new RandomSpreadStructurePlacement(3, 1, RandomSpreadType.LINEAR, 1435142);
    private static final long VARIANT_SALT = 1435143L;

    public boolean allows(WorldGenLevel level) {
        if (!(level instanceof WorldGenRegion region)) return true;

        var chunk = region.getCenter();
        long seed = level.getSeed();
        if (!chunk.equals(SPREAD.getPotentialStructureChunk(seed, chunk.x(), chunk.z()))) return false;
        if (this == ANY) return true;

        boolean secondary = RandomSource.create(seed ^ VARIANT_SALT).forkPositional()
                .at(chunk.x(), 0, chunk.z()).nextInt(4) == 0;
        return secondary == (this == SECONDARY);
    }
}
