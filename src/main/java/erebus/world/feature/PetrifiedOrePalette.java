package erebus.world.feature;

import com.mojang.serialization.Codec;
import erebus.Config;
import erebus.Erebus;
import erebus.registries.ModRegistries;
import erebus.registries.blocks.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;

import java.util.function.Supplier;

public record PetrifiedOrePalette(WeightedList<BlockState> ores) {
    public static final Codec<PetrifiedOrePalette> CODEC = WeightedList.nonEmptyCodec(BlockState.CODEC)
            .fieldOf("ores").xmap(PetrifiedOrePalette::new, PetrifiedOrePalette::ores).codec();
    public static final ResourceKey<PetrifiedOrePalette> DEFAULT =
            ResourceKey.create(ModRegistries.PETRIFIED_ORE_PALETTES, Erebus.prefix("default"));

    public static void bootstrap(BootstrapContext<PetrifiedOrePalette> context) {
        context.register(DEFAULT, new PetrifiedOrePalette(WeightedList.of(ModBlocks.ORE_PETRIFIED_QUARTZ.get().defaultBlockState())));
    }

    public static Supplier<BlockState> sampler(WorldGenLevel level, BlockPos origin) {
        var palette = level.registryAccess().lookupOrThrow(ModRegistries.PETRIFIED_ORE_PALETTES).getOrThrow(DEFAULT).value();
        // Choose the ore independently of the random draws that determine the shape and ore slots.
        var random = RandomSource.create(level.getSeed() ^ Mth.getSeed(origin));
        return () -> palette.sample(random);
    }

    private BlockState sample(RandomSource random) {
        var state = ores.getRandomOrThrow(random);
        return !Config.petrifiedQuartzGen && state.is(ModBlocks.ORE_PETRIFIED_QUARTZ)
                ? ModBlocks.PETRIFIED_WOOD_ROCK.get().defaultBlockState() : state;
    }
}
