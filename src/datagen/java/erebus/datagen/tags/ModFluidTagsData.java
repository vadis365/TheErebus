package erebus.datagen.tags;

import erebus.Erebus;
import erebus.registries.ModFluids;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.FluidTagsProvider;
import net.neoforged.neoforge.common.Tags;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.CompletableFuture;

public class ModFluidTagsData extends FluidTagsProvider {
    public ModFluidTagsData(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(output, lookupProvider, Erebus.MODID);
    }

    @Override
    protected void addTags(HolderLookup.@NotNull Provider provider) {
        tag(Tags.Fluids.HONEY).add(ModFluids.HONEY_STILL.get(), ModFluids.HONEY_FLOW.get());
    }
}
