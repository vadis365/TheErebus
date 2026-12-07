package erebus.world.feature.structure;

import com.mojang.serialization.MapCodec;
import erebus.registries.data.tags.ModBiomeTags;
import erebus.registries.world.structure.ModStructureTypes;
import erebus.world.feature.structure.pieces.DragonflyDungeonPiece;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureSpawnOverride;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.TerrainAdjustment;
import org.jetbrains.annotations.NotNull;

import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;

public class DragonflyDungeon extends TerrainCheckedStructure {

    public static final MapCodec<DragonflyDungeon> CODEC = simpleCodec(DragonflyDungeon::new);

    public DragonflyDungeon(StructureSettings settings) {
        super(settings);
    }

    public static boolean overlaps(WorldGenLevel level, BoundingBox bounds) {
        // A lily pad fits in its start chunk. Read starts before neighboring decoration runs.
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

    public static Optional<BlockPos> selectCandidate(ChunkPos chunk, int minY, Predicate<BlockPos> valid) {
        var center = new BlockPos(chunk.getMiddleBlockX(), minY + 24, chunk.getMiddleBlockZ());
        if (valid.test(center)) return Optional.of(center);
        for (int offset = 1; offset <= 12; offset++) {
            if (valid.test(center.above(offset))) return Optional.of(center.above(offset));
            if (valid.test(center.below(offset))) return Optional.of(center.below(offset));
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
        var center = selectCandidate(context.chunkPos(), context.heightAccessor().getMinY(), pos ->
                context.validBiome().test(context.biomeSource().getNoiseBiome(pos.getX() >> 2, pos.getY() >> 2, pos.getZ() >> 2, context.randomState().sampler()))
                        && DragonflyDungeonPiece.validSite(pos, terrain::getBlock, p -> !context.heightAccessor().isOutsideBuildHeight(p)));
        return center.map(pos -> new GenerationStub(pos, builder -> builder.addPiece(new DragonflyDungeonPiece(context.random(), pos))));
    }

    @Override
    public @NotNull StructureType<?> type() {
        return ModStructureTypes.DRAGONFLY_DUNGEON.get();
    }
}
