package erebus.world;

import com.mojang.serialization.MapCodec;
import erebus.registries.world.ModPlacements;
import net.minecraft.core.BlockPos;
import net.minecraft.core.QuartPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.placement.PlacementContext;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import net.minecraft.world.level.levelgen.placement.PlacementModifierType;
import org.jspecify.annotations.NonNull;

import java.util.stream.Stream;

/** Supplies a biome-filter anchor for a feature that decorates the generation chunk. */
public final class ChunkBiomeAnchorPlacement extends PlacementModifier {
    public static final ChunkBiomeAnchorPlacement INSTANCE = new ChunkBiomeAnchorPlacement();
    public static final MapCodec<ChunkBiomeAnchorPlacement> CODEC = MapCodec.unit(INSTANCE);

    private ChunkBiomeAnchorPlacement() {
    }

    @Override
    public @NonNull Stream<BlockPos> getPositions(PlacementContext context, @NonNull RandomSource random, @NonNull BlockPos origin) {
        var feature = context.topFeature().orElseThrow();
        var level = context.getLevel();
        if (context.generator().getBiomeGenerationSettings(level.getBiome(origin)).hasFeature(feature)) {
            return Stream.of(origin);
        }

        // Decoration already considers biomes from this chunk and its immediate neighbors.
        var chunk = ChunkPos.containing(origin);
        int minX = chunk.getMinBlockX() - 16;
        int minZ = chunk.getMinBlockZ() - 16;
        int maxX = chunk.getMaxBlockX() + 16;
        int maxZ = chunk.getMaxBlockZ() + 16;
        int quartCenter = QuartPos.SIZE / 2;
        var sample = new BlockPos.MutableBlockPos();
        for (int y = level.getMinY() + quartCenter; y < level.getMaxY(); y += QuartPos.SIZE) {
            for (int x = minX + quartCenter; x <= maxX; x += QuartPos.SIZE) {
                for (int z = minZ + quartCenter; z <= maxZ; z += QuartPos.SIZE) {
                    // Biome zoom can pick the next quart. Inset the last probe so both quarts stay in range.
                    var biome = level.getBiome(sample.set(Math.min(x, maxX - quartCenter), y, Math.min(z, maxZ - quartCenter)));
                    if (context.generator().getBiomeGenerationSettings(biome).hasFeature(feature)) {
                        return Stream.of(sample.immutable());
                    }
                }
            }
        }
        return Stream.empty();
    }

    @Override
    public @NonNull PlacementModifierType<?> type() {
        return ModPlacements.CHUNK_BIOME_ANCHOR.get();
    }
}
