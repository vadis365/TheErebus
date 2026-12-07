package erebus.world;

import com.mojang.serialization.MapCodec;
import erebus.registries.ModRegistries;
import erebus.world.layer.biome.BiomeDensitySource;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.resources.RegistryFileCodec;
import net.minecraft.util.KeyDispatchDataCodec;
import net.minecraft.world.level.levelgen.DensityFunction;
import org.jspecify.annotations.NonNull;

record SwampShoreHeight(Holder<BiomeDensitySource> terrain) implements DensityFunction.SimpleFunction {
    static final MapCodec<SwampShoreHeight> CODEC = RegistryFileCodec.create(ModRegistries.BIOME_TERRAIN_DATA,
            BiomeDensitySource.CODEC, false).fieldOf("terrain").xmap(SwampShoreHeight::new, SwampShoreHeight::terrain);
    private static final KeyDispatchDataCodec<SwampShoreHeight> KEY_CODEC = KeyDispatchDataCodec.of(CODEC);
    private static final double BANK_TOP = ModNoiseGenerator.SWAMP_WATER_SURFACE + 3.5;
    private static final double BANK_BASE = -8.0;
    private static final int SHORE_RADIUS = 12;

    @Override
    public double compute(FunctionContext context) {
        var biomes = terrain.value();
        int x = context.blockX();
        int z = context.blockZ();
        int qx = QuartPos.fromBlock(x);
        int qz = QuartPos.fromBlock(z);
        boolean flooded = ModNoiseGenerator.isFloodedSwamp(biomes, qx, qz);
        int radiusInQuarts = QuartPos.fromBlock(SHORE_RADIUS);
        int nearest = SHORE_RADIUS * SHORE_RADIUS;

        // Measure from the edge of the biome cell so both sides share the same bank crest.
        for (int sampleX = qx - radiusInQuarts; sampleX <= qx + radiusInQuarts; sampleX++) {
            int dx = distanceToCell(x, sampleX);
            for (int sampleZ = qz - radiusInQuarts; sampleZ <= qz + radiusInQuarts; sampleZ++) {
                int dz = distanceToCell(z, sampleZ);
                int distance = dx * dx + dz * dz;
                if (distance < nearest && flooded != ModNoiseGenerator.isFloodedSwamp(biomes, sampleX, sampleZ)) {
                    nearest = distance;
                }
            }
        }
        return BANK_TOP - (BANK_TOP - BANK_BASE) * nearest / (SHORE_RADIUS * SHORE_RADIUS);
    }

    private static int distanceToCell(int block, int quart) {
        int min = QuartPos.toBlock(quart);
        int max = min + QuartPos.SIZE;
        return Math.max(0, Math.max(min - block, block - max));
    }

    @Override
    public double minValue() {
        return BANK_BASE;
    }

    @Override
    public double maxValue() {
        return BANK_TOP;
    }

    @Override
    public @NonNull KeyDispatchDataCodec<? extends DensityFunction> codec() {
        return KEY_CODEC;
    }
}
