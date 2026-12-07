package erebus.mixin;

import com.google.common.base.Suppliers;
import erebus.world.ModNoiseGenerator;
import erebus.world.biome.util.ErebusBiomeProvider;
import net.minecraft.core.Holder;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.levelgen.Aquifer;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.Supplier;

@Mixin(NoiseBasedChunkGenerator.class)
public abstract class SwampWaterMixin implements ModNoiseGenerator.FluidPickerAccess {
    @Shadow
    @Final
    @Mutable
    private Supplier<Aquifer.FluidPicker> globalFluidPicker;

    @Inject(method = "<init>", at = @At("TAIL"))
    private void erebus$addSwampWater(BiomeSource biomeSource, Holder<NoiseGeneratorSettings> settings,
                                      CallbackInfo callback) {
        if (!(biomeSource instanceof ErebusBiomeProvider provider) || !settings.is(ModNoiseGenerator.NOISE_GENERATOR)) return;

        var originalPicker = globalFluidPicker;
        globalFluidPicker = Suppliers.memoize(() -> ModNoiseGenerator.withSwampWater(provider, originalPicker.get()));
    }

    @Override
    public Aquifer.FluidPicker erebus$fluidPicker() {
        return globalFluidPicker.get();
    }
}
