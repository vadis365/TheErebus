package erebus.world.biome.util;

import net.minecraft.core.HolderGetter;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.carver.ConfiguredWorldCarver;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

public class ErebusBiome {

    protected int COLOR;
    protected int FOG_COLOR;

    public ErebusBiome(int color, int fogColor) {
        COLOR = color;
        FOG_COLOR = fogColor;
    }

    protected Biome.BiomeBuilder biomeBuilder() {
        return builderWithFogColor(FOG_COLOR);
    }

    public static Biome.BiomeBuilder builderWithFogColor(int fogColor) {
        int color = 0xFF000000 | fogColor;
        // The atmospheric renderer blends with the sky color even without a skybox.
        return new Biome.BiomeBuilder()
                .setAttribute(EnvironmentAttributes.FOG_COLOR, color)
                .setAttribute(EnvironmentAttributes.SKY_COLOR, color);
    }

    public Biome getBiome(HolderGetter<PlacedFeature> featureGetter, HolderGetter<ConfiguredWorldCarver<?>> carverGetter) {
        return null;
    }

    public ResourceKey<Biome> getResourceKey() {
        return null;
    }
}
