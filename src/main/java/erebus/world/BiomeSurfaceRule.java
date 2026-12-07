package erebus.world;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import erebus.Erebus;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.KeyDispatchDataCodec;
import net.minecraft.util.Mth;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.Noises;
import net.minecraft.world.level.levelgen.SurfaceRules;
import net.minecraft.world.level.levelgen.carver.CarvingContext;
import net.minecraft.world.level.levelgen.synth.NormalNoise;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.jspecify.annotations.NonNull;

public record BiomeSurfaceRule(List<Palette> palettes) implements SurfaceRules.RuleSource {
    public static final MapCodec<BiomeSurfaceRule> CODEC = Palette.CODEC.codec().listOf().fieldOf("palettes")
            .xmap(BiomeSurfaceRule::new, BiomeSurfaceRule::palettes);
    private static final KeyDispatchDataCodec<BiomeSurfaceRule> KEY_CODEC = KeyDispatchDataCodec.of(CODEC);
    private static final int BLEND_RADIUS = 8;

    @Override
    public @NonNull KeyDispatchDataCodec<BiomeSurfaceRule> codec() {
        return KEY_CODEC;
    }

    @Override
    public SurfaceRules.SurfaceRule apply(SurfaceRules.Context context) {
        Map<ResourceKey<Biome>, SurfaceRules.SurfaceRule> byBiome = new HashMap<>();
        for (var palette : palettes) {
            var rule = palette.material().apply(context);
            for (var biome : palette.biomes()) byBiome.putIfAbsent(biome, rule);
        }

        var noise = context.randomState.getOrCreateNoise(Noises.SURFACE_SECONDARY);
        var samplePos = new BlockPos.MutableBlockPos();
        // Carvers use the local palette to restore an exposed floor.
        boolean blend = !(context.context instanceof CarvingContext);
        return (x, y, z) -> {
            Holder<Biome> biome = context.biome.get();
            if (blend && isErebusBiome(biome)) {
                // Use the same horizontal displacement for the top and subsurface materials.
                setBlendedPosition(noise, samplePos, x, y, z);
                if (samplePos.getX() != x || samplePos.getZ() != z) {
                    var neighbor = context.biomeGetter.apply(samplePos);
                    if (isErebusBiome(neighbor)) biome = neighbor;
                }
            }
            var key = biome.unwrapKey();
            var rule = key.isPresent() ? byBiome.get(key.get()) : null;
            return rule != null ? rule.tryApply(x, y, z) : null;
        };
    }

    public static void setBlendedPosition(NormalNoise noise, BlockPos.MutableBlockPos pos, int x, int y, int z) {
        int offsetX = offset(noise.getValue(x * 2, 0, z * 2));
        int offsetZ = offset(noise.getValue(x * 2 + 32768, 0, z * 2));
        pos.set(x + offsetX, y, z + offsetZ);
    }

    private static int offset(double noise) {
        return Mth.clamp((int) Math.round(noise * 14), -BLEND_RADIUS, BLEND_RADIUS);
    }

    private static boolean isErebusBiome(Holder<Biome> biome) {
        return biome.unwrapKey().filter(key -> key.identifier().getNamespace().equals(Erebus.MODID)).isPresent();
    }

    public record Palette(List<ResourceKey<Biome>> biomes, SurfaceRules.RuleSource material) {
        private static final MapCodec<Palette> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                ResourceKey.codec(Registries.BIOME).listOf().fieldOf("biomes").forGetter(Palette::biomes),
                SurfaceRules.RuleSource.CODEC.fieldOf("material").forGetter(Palette::material)
        ).apply(instance, Palette::new));
    }
}
