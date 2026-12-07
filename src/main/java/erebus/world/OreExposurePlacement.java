package erebus.world;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import erebus.registries.world.ModPlacements;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.placement.PlacementContext;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import net.minecraft.world.level.levelgen.placement.PlacementModifierType;

import java.util.stream.Stream;
import org.jspecify.annotations.NonNull;

/** Finds the first legacy cave-adjacent candidate for one ore vein attempt. */
public final class OreExposurePlacement extends PlacementModifier {
    public static final MapCodec<OreExposurePlacement> CODEC = RecordCodecBuilder.<OreExposurePlacement>mapCodec(instance -> instance.group(
            Codec.intRange(0, 4096).fieldOf("min_height").forGetter(p -> p.minHeight),
            Codec.intRange(0, 4096).fieldOf("max_height").forGetter(p -> p.maxHeight),
            Codec.intRange(1, 15).fieldOf("radius").forGetter(p -> p.radius)
    ).apply(instance, OreExposurePlacement::new)).validate(p -> p.minHeight <= p.maxHeight
            ? DataResult.success(p) : DataResult.error(() -> "Ore exposure minimum height exceeds maximum"));

    private final int minHeight;
    private final int maxHeight;
    private final int radius;

    public OreExposurePlacement(int minHeight, int maxHeight, int radius) {
        this.minHeight = minHeight;
        this.maxHeight = maxHeight;
        this.radius = radius;
    }

    @Override
    public @NonNull Stream<BlockPos> getPositions(PlacementContext context, @NonNull RandomSource random, @NonNull BlockPos origin) {
        var chunk = ChunkPos.containing(origin);
        int height = maxHeight - minHeight + 1;
        int bottom = context.getMinY() + minHeight;
        for (int attempt = 0; attempt < 12; attempt++) {
            int x = chunk.getMinBlockX() + random.nextInt(16);
            int z = chunk.getMinBlockZ() + random.nextInt(16);
            var pos = new BlockPos(x, bottom + random.nextInt(height), z);
            if (context.getLevel().isOutsideBuildHeight(pos)) continue;
            if (nearAir(context, chunk, pos)) return Stream.of(pos);
        }
        return Stream.empty();
    }

    private boolean nearAir(PlacementContext context, ChunkPos chunk, BlockPos pos) {
        for (int dx : new int[]{-radius, radius}) {
            int x = pos.getX() + dx;
            if ((x >> 4) != chunk.x()) x = chunk.getMinBlockX();
            for (int dz : new int[]{-radius, radius}) {
                int z = pos.getZ() + dz;
                if ((z >> 4) != chunk.z()) z = chunk.getMinBlockZ();
                if (context.getBlockState(new BlockPos(x, pos.getY(), z)).isAir()) return true;
            }
        }
        return context.getBlockState(pos.below(radius)).isAir() || context.getBlockState(pos.above(radius)).isAir();
    }

    @Override
    public @NonNull PlacementModifierType<?> type() {
        return ModPlacements.ORE_EXPOSURE.get();
    }
}
