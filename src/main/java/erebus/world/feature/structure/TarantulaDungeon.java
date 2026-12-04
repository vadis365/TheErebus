package erebus.world.feature.structure;

import com.mojang.serialization.MapCodec;
import erebus.registries.data.tags.ModBiomeTags;
import erebus.registries.world.structure.ModStructureTypes;
import erebus.world.feature.structure.pieces.AdaptedStructureTerrain;
import erebus.world.feature.structure.pieces.TarantulaDungeonPiece;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.TerrainAdjustment;
import org.jspecify.annotations.NonNull;

import java.util.HashMap;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Predicate;

public class TarantulaDungeon extends TerrainCheckedStructure {

    public static final MapCodec<TarantulaDungeon> CODEC = simpleCodec(TarantulaDungeon::new);
    private static final int PLACEMENT_RADIUS = 3;
    private static final int LEGACY_EXCLUSION_CHUNKS = 6; // 100 blocks at chunk-center granularity.

    public TarantulaDungeon(StructureSettings settings) {
        super(settings);
    }

    public static boolean isPlacementChunk(long seed, ChunkPos chunk) {
        long own = priority(seed, chunk.x(), chunk.z());
        for (int dx = -PLACEMENT_RADIUS; dx <= PLACEMENT_RADIUS; dx++)
            for (int dz = -PLACEMENT_RADIUS; dz <= PLACEMENT_RADIUS; dz++) {
                if (dx == 0 && dz == 0) continue;
                int otherX = chunk.x() + dx, otherZ = chunk.z() + dz;
                int comparison = Long.compareUnsigned(priority(seed, otherX, otherZ), own);
                if (comparison < 0 || comparison == 0 && (otherX < chunk.x() || otherX == chunk.x() && otherZ < chunk.z()))
                    return false;
            }
        return true;
    }

    private static long priority(long seed, int x, int z) {
        long value = seed ^ (((long) x << 32) ^ (z & 0xffffffffL)) ^ 0xD1B54A32D192ED03L;
        value = (value ^ (value >>> 30)) * 0xBF58476D1CE4E5B9L;
        value = (value ^ (value >>> 27)) * 0x94D049BB133111EBL;
        return value ^ (value >>> 31);
    }

    public static Optional<BlockPos> selectCandidate(ChunkPos chunk, int minY, Function<BlockPos, BlockState> terrain, Predicate<BlockPos> inBounds) {
        return selectCandidate(chunk, minY, terrain, inBounds, pos -> true);
    }

    private static Optional<BlockPos> selectCandidate(ChunkPos chunk, int minY, Function<BlockPos, BlockState> terrain,
                                                      Predicate<BlockPos> inBounds, Predicate<BlockPos> biome) {
        for (int y = 16; y <= 80; y++) {
            // Keep the guardian's full hitbox in the start chunk so its spawn
            // does not depend on which neighboring chunks decorate first.
            var base = new BlockPos(chunk.getMiddleBlockX(), minY + y, chunk.getMiddleBlockZ());
            if (!AdaptedStructureTerrain.ground(terrain.apply(base)) || !terrain.apply(base.above()).isAir()) continue;
            if (biome.test(base) && TarantulaDungeonPiece.canAdaptSite(base, terrain, inBounds)) return Optional.of(base);
        }
        return Optional.empty();
    }

    public static TarantulaDungeon buildConfig(BootstrapContext<Structure> context) {
        return new TarantulaDungeon(new StructureSettings.Builder(context.lookup(Registries.BIOME).getOrThrow(ModBiomeTags.HAS_TARANTULA_DUNGEON))
                .terrainAdapation(TerrainAdjustment.BEARD_THIN)
                .generationStep(GenerationStep.Decoration.SURFACE_STRUCTURES)
                .build());
    }

    @Override
    protected @NonNull Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        if (!isPlacementChunk(context.seed(), context.chunkPos())) return Optional.empty();
        var columns = new HashMap<Long, NoiseColumn>();
        Function<BlockPos, BlockState> raw = p ->
                columns.computeIfAbsent(((long) p.getX() << 32) ^ (p.getZ() & 0xffffffffL), _ -> context.chunkGenerator()
                        .getBaseColumn(p.getX(), p.getZ(), context.heightAccessor(), context.randomState())).getBlock(p.getY());
        Predicate<BlockPos> inBounds = p -> !context.heightAccessor().isOutsideBuildHeight(p);
        Predicate<BlockPos> biome = p -> context.validBiome().test(context.biomeSource().getNoiseBiome(
                p.getX() >> 2, p.getY() >> 2, p.getZ() >> 2, context.randomState().sampler()));
        var chunk = context.chunkPos();
        int minY = context.heightAccessor().getMinY();
        var candidate = selectCandidate(chunk, minY, raw, inBounds, biome);
        if (candidate.isEmpty()) return Optional.empty();
        long seed = context.seed();
        long own = priority(seed, chunk.x(), chunk.z());
        for (int x = chunk.x() - LEGACY_EXCLUSION_CHUNKS; x <= chunk.x() + LEGACY_EXCLUSION_CHUNKS; x++) {
            for (int z = chunk.z() - LEGACY_EXCLUSION_CHUNKS; z <= chunk.z() + LEGACY_EXCLUSION_CHUNKS; z++) {
                if (Long.compareUnsigned(priority(seed, x, z), own) >= 0) continue;
                var other = new ChunkPos(x, z);
                if (isPlacementChunk(seed, other) && selectCandidate(other, minY, raw, inBounds, biome).isPresent()) return Optional.empty();
            }
        }
        var base = candidate.get();
        return Optional.of(new GenerationStub(base, builder -> builder.addPiece(new TarantulaDungeonPiece(context.random(), base))));
    }

    @Override
    public @NonNull StructureType<?> type() {
        return ModStructureTypes.TARANTULA_DUNGEON.get();
    }
}
