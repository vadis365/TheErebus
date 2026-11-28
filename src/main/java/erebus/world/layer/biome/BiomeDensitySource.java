package erebus.world.layer.biome;

import com.google.common.base.Suppliers;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import erebus.Erebus;
import erebus.registries.world.ModBiomes;
import erebus.world.chunk.terrain.TerrainColumn;
import erebus.world.layer.area.LazyArea;
import erebus.world.layer.context.LazyAreaContext;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.Mth;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.DensityFunction;
import org.jetbrains.annotations.NotNull;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class BiomeDensitySource {

    public static final Codec<BiomeDensitySource> CODEC = RecordCodecBuilder.create((instance) -> instance.group(
            ExtraCodecs.nonEmptyList(TerrainColumn.CODEC.listOf()).fieldOf("biome_landscape")
                    .forGetter(o -> o.biomeList.values().stream().sorted(Comparator.comparing(TerrainColumn::getResourceKey)).toList()),
            BiomeLayerStack.HOLDER_CODEC.fieldOf("biome_layer_config").forGetter(BiomeDensitySource::getBiomeConfig)
    ).apply(instance, instance.stable(BiomeDensitySource::new)));
    private static final double BLEND_RADIUS = 8.75;
    private static final int BLEND_RADIUS_INT = Mth.floor(BLEND_RADIUS + 1.0);
    private static final int BLOCK_XYZ_OFFSET = QuartPos.SIZE / 2;
    private final Map<ResourceKey<Biome>, TerrainColumn> biomeList;
    private final TerrainColumn fallbackColumn;
    private final Set<ResourceKey<Biome>> reportedMissingColumns = ConcurrentHashMap.newKeySet();
    private final Holder<BiomeLayerFactory> genBiomeConfig;
    private final Supplier<LazyArea> genBiomes;

    public BiomeDensitySource(List<TerrainColumn> list, Holder<BiomeLayerFactory> biomeLayerFactory) {
        this(list.stream().collect(Collectors.toMap(TerrainColumn::getResourceKey, Function.identity())), biomeLayerFactory);
    }

    public BiomeDensitySource(Map<ResourceKey<Biome>, TerrainColumn> list, Holder<BiomeLayerFactory> biomeLayerFactory) {
        this.biomeList = Map.copyOf(list);
        TerrainColumn fields = this.biomeList.get(ModBiomes.ELYSIAN_FIELDS_KEY);
        this.fallbackColumn = fields != null ? fields : this.biomeList.values().stream()
                .min(Comparator.comparing(TerrainColumn::getResourceKey))
                .orElseThrow(() -> new IllegalArgumentException("The biome landscape requires at least one terrain column"));
        this.genBiomeConfig = biomeLayerFactory;
        this.genBiomes = Suppliers.memoize(() -> this.genBiomeConfig.value().build(salt -> new LazyAreaContext(25, salt)));
    }

    private Holder<BiomeLayerFactory> getBiomeConfig() {
        return this.genBiomeConfig;
    }

    @NotNull
    public Holder<Biome> getBiomeColumnKey(int biomeX, int biomeZ) {
        return sampleColumn(biomeX, biomeZ).getMainBiome();
    }

    public Holder<Biome> getNoiseBiome(int biomeX, int biomeY, int biomeZ) {
        return sampleColumn(biomeX, biomeZ).getBiome(biomeY);
    }

    private TerrainColumn sampleColumn(int biomeX, int biomeZ) {
        var biome = this.genBiomes.get().getBiome(biomeX, biomeZ);
        var column = this.biomeList.get(biome);
        if (column != null) return column;
        if (reportedMissingColumns.add(biome)) {
            Erebus.LOGGER.warn("No terrain column for biome {}. Using {}.", biome.identifier(), fallbackColumn.getResourceKey().identifier());
        }
        return fallbackColumn;
    }

    public Optional<TerrainColumn> getTerrainColumn(ResourceKey<Biome> biome) {
        return Optional.ofNullable(this.biomeList.get(biome));
    }

    public Stream<Holder<Biome>> collectPossibleBiomes() {
        return this.biomeList.values().stream().sorted(Comparator.comparing(TerrainColumn::getResourceKey)).flatMap(TerrainColumn::getBiomes);
    }

    public DensityData sampleTerrain(int blockX, int blockZ, DensityFunction.FunctionContext context) {
        double totalMappedDepth = 0.0;
        double totalContribution = 0.0;
        double totalScale = 0.0;
        double totalScaleContribution = 0.0;

        int blockXWithOffset = blockX - BLOCK_XYZ_OFFSET;
        int blockZWithOffset = blockZ - BLOCK_XYZ_OFFSET;

        int xQuartStart = (blockXWithOffset - BLEND_RADIUS_INT) >> QuartPos.BITS;
        int zQuartStart = (blockZWithOffset - BLEND_RADIUS_INT) >> QuartPos.BITS;
        int xQuartEnd = (blockXWithOffset + BLEND_RADIUS_INT) >> QuartPos.BITS;
        int zQuartEnd = (blockZWithOffset + BLEND_RADIUS_INT) >> QuartPos.BITS;
        int xCount = xQuartEnd - xQuartStart + 1;
        int zCount = zQuartEnd - zQuartStart + 1;

        double xQuartDelta = (blockXWithOffset - (xQuartStart << QuartPos.BITS)) * (1.0 / QuartPos.SIZE);
        double zQuartDelta = (blockZWithOffset - (zQuartStart << QuartPos.BITS)) * (1.0 / QuartPos.SIZE);

        for (int cz = 0, cx = 0; ; ) {
            double dX = xQuartDelta - cx;
            double dZ = zQuartDelta - cz;

            double distSq = dX * dX + dZ * dZ;

            if (distSq < BLEND_RADIUS * BLEND_RADIUS) {
                TerrainColumn column = sampleColumn(cx + xQuartStart, cz + zQuartStart);
                double weight = BLEND_RADIUS * BLEND_RADIUS * column.weight(context);
                double neighborDepth = column.depth(context);
                double neighborScale = column.scale(context);

                double falloff = weight * Math.exp((distSq * 2f + neighborDepth) * -0.4f);
                totalMappedDepth += neighborDepth * falloff;
                totalContribution += falloff;

                double scaleFalloff = weight * Math.exp((distSq * 2f + neighborScale) * -0.4f);
                totalScale += neighborScale * scaleFalloff;
                totalScaleContribution += scaleFalloff;
            }

            cz++;
            if (cz < zCount) continue;
            cz = 0;
            cx++;
            if (cx >= xCount) break;
        }

        return new DensityData(totalMappedDepth / totalContribution, totalScale / totalScaleContribution);
    }

    public record DensityData(double depth, double scale) {
    }
}
