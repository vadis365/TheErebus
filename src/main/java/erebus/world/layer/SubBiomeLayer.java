package erebus.world.layer;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import erebus.registries.world.ModBiomeLayerTypes;
import erebus.world.layer.area.LazyArea;
import erebus.world.layer.biome.BiomeLayerFactory;
import erebus.world.layer.biome.BiomeLayerStack;
import erebus.world.layer.biome.BiomeLayerType;
import erebus.world.layer.context.LazyAreaContext;
import erebus.world.layer.context.RandomContext;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.level.biome.Biome;

import java.util.function.LongFunction;

public record SubBiomeLayer(long salt, ResourceKey<Biome> base, ResourceKey<Biome> subBiome, int chance,
                            Holder<BiomeLayerFactory> parent) implements BiomeLayerFactory {
    private static final Codec<ResourceKey<Biome>> BIOME = ResourceKey.codec(Registries.BIOME);
    public static final MapCodec<SubBiomeLayer> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codec.LONG.fieldOf("salt").forGetter(SubBiomeLayer::salt),
            BIOME.fieldOf("base").forGetter(SubBiomeLayer::base),
            BIOME.fieldOf("sub_biome").forGetter(SubBiomeLayer::subBiome),
            ExtraCodecs.POSITIVE_INT.fieldOf("chance").forGetter(SubBiomeLayer::chance),
            BiomeLayerStack.HOLDER_CODEC.fieldOf("parent").forGetter(SubBiomeLayer::parent)
    ).apply(instance, SubBiomeLayer::new));

    @Override
    public LazyArea build(LongFunction<LazyAreaContext> contexts) {
        var context = contexts.apply(salt);
        var input = parent.value().build(contexts);
        return context.createResult((x, z) -> {
            var center = input.getBiome(x, z);
            if (!base.equals(center)) return center;
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    if (!base.equals(input.getBiome(x + dx, z + dz))) return center;
                }
            }
            var random = new RandomContext(context.getSeed());
            random.initRandom(x, z);
            return random.nextRandom(chance) == 0 ? subBiome : center;
        }, input);
    }

    @Override
    public BiomeLayerType getType() {
        return ModBiomeLayerTypes.SUB_BIOME.get();
    }
}
