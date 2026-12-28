package erebus.world.feature.structure;

import com.mojang.serialization.MapCodec;
import erebus.registries.data.tags.ModBiomeTags;
import erebus.registries.world.structure.ModStructureTypes;
import erebus.world.feature.structure.pieces.DragonflyDungeonPiece;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.util.RandomSource;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.structure.*;
import org.jetbrains.annotations.NotNull;

import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;

public class DragonflyDungeon extends TerrainCheckedStructure {
    private static final int MIN_SEPARATION = 64;

    public static final MapCodec<DragonflyDungeon> CODEC = simpleCodec(DragonflyDungeon::new);

    public DragonflyDungeon(StructureSettings settings) {
        super(settings);
    }

    public static boolean overlaps(WorldGenLevel level, BoundingBox bounds) {
        for (int x = bounds.minX() >> 4; x <= bounds.maxX() >> 4; x++) {
            for (int z = bounds.minZ() >> 4; z <= bounds.maxZ() >> 4; z++) {
                var chunk = level.getChunk(x, z, ChunkStatus.STRUCTURE_STARTS);
                for (var start : chunk.getAllStarts().values()) {
                    if (start.getStructure() instanceof DragonflyDungeon && start.isValid()
                            && start.getBoundingBox().intersects(bounds)) return true;
                }
            }
        }
        return false;
    }

    public static Optional<BlockPos> selectCandidate(RandomSource random, ChunkPos chunk, int minY, Predicate<BlockPos> valid) {
        if (random.nextInt(34) != 0) return Optional.empty();
        boolean[][] checked = new boolean[2][2];
        for (int attempt = 0; attempt < 15; attempt++) {
            int x = random.nextInt(2), z = random.nextInt(2);
            if (checked[x][z]) continue;
            checked[x][z] = true;
            var center = new BlockPos(chunk.getMinBlockX() + 7 + x, minY + 24, chunk.getMinBlockZ() + 7 + z);
            if (valid.test(center)) return Optional.of(center);
            for (int offset = 1; offset <= 12; offset++) {
                if (valid.test(center.above(offset))) return Optional.of(center.above(offset));
                if (valid.test(center.below(offset))) return Optional.of(center.below(offset));
            }
        }
        return Optional.empty();
    }

    public static DragonflyDungeon buildConfig(BootstrapContext<Structure> context) {
        return new DragonflyDungeon(
                new StructureSettings.Builder(context.lookup(Registries.BIOME).getOrThrow(ModBiomeTags.HAS_DRAGONFLY_DUNGEON))
                        .spawnOverrides(
                                Map.of(
                                        MobCategory.MONSTER,
                                        new StructureSpawnOverride(
                                                StructureSpawnOverride.BoundingBoxType.STRUCTURE,
                                                WeightedList.<MobSpawnSettings.SpawnerData>builder().build()
                                        )
                                )
                        )
                        .terrainAdapation(TerrainAdjustment.NONE)
                        .generationStep(GenerationStep.Decoration.SURFACE_STRUCTURES)
                        .build()
        );
    }

    @Override
    protected @NotNull Optional<GenerationStub> findGenerationPoint(@NotNull GenerationContext context) {
        var terrain = new StructureTerrainSampler(context.chunkGenerator(), context.heightAccessor(), context.randomState());
        Predicate<BlockPos> valid = pos -> context.validBiome().test(context.biomeSource().getNoiseBiome(pos.getX() >> 2, pos.getY() >> 2, pos.getZ() >> 2, context.randomState().sampler()))
                        && DragonflyDungeonPiece.validSite(pos, terrain::getBlock, p -> !context.heightAccessor().isOutsideBuildHeight(p));
        var center = selectCandidate(context.random(), context.chunkPos(), context.heightAccessor().getMinY(), valid).filter(pos -> hasClearance(context, pos, valid));
        return center.map(pos -> new GenerationStub(pos, builder -> builder.addPiece(new DragonflyDungeonPiece(context.random(), pos))));
    }

    private static boolean hasClearance(GenerationContext context, BlockPos center, Predicate<BlockPos> valid) {
        int radius = MIN_SEPARATION / 16;
        var chunk = context.chunkPos();
        var random = new WorldgenRandom(new LegacyRandomSource(0L));
        for (int dx = -radius; dx <= 0; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                if (dx == 0 && dz >= 0) break;
                var neighbor = new ChunkPos(chunk.x() + dx, chunk.z() + dz);
                random.setLargeFeatureSeed(context.seed(), neighbor.x(), neighbor.z());
                var other = selectCandidate(random, neighbor, context.heightAccessor().getMinY(), valid);
                if (other.isEmpty()) continue;
                int x = center.getX() - other.get().getX();
                int z = center.getZ() - other.get().getZ();
                if (x * x + z * z < MIN_SEPARATION * MIN_SEPARATION) return false;
            }
        }
        return true;
    }

    @Override
    public @NotNull StructureType<?> type() {
        return ModStructureTypes.DRAGONFLY_DUNGEON.get();
    }
}
