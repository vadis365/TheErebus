package erebus.world.layer;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import erebus.registries.world.ModBiomeLayerTypes;
import erebus.world.layer.area.LazyArea;
import erebus.world.layer.biome.BiomeLayerFactory;
import erebus.world.layer.biome.BiomeLayerType;
import erebus.world.layer.context.LazyAreaContext;
import erebus.world.layer.trait.AreaTransformer0;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.random.Weighted;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.level.biome.Biome;

import java.util.function.LongFunction;

public record WeightedBiomeLayer(long salt, WeightedList<ResourceKey<Biome>> biomes) implements BiomeLayerFactory {
    public static final MapCodec<WeightedBiomeLayer> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codec.LONG.fieldOf("salt").forGetter(WeightedBiomeLayer::salt),
            WeightedList.nonEmptyCodec(ResourceKey.codec(Registries.BIOME)).fieldOf("biomes").forGetter(WeightedBiomeLayer::biomes)
    ).apply(instance, WeightedBiomeLayer::new));

    @Override
    public LazyArea build(LongFunction<LazyAreaContext> contexts) {
        var entries = biomes.unwrap();
        int totalWeight = entries.stream().mapToInt(Weighted::weight).sum();
        AreaTransformer0 transformer = (random, x, z) -> {
            int roll = random.nextRandom(totalWeight);
            for (var entry : entries) {
                roll -= entry.weight();
                if (roll < 0) return entry.value();
            }
            throw new IllegalStateException("Biome roll exceeded total weight");
        };
        return transformer.run(contexts.apply(salt));
    }

    @Override
    public BiomeLayerType getType() {
        return ModBiomeLayerTypes.WEIGHTED_BIOMES.get();
    }
}
