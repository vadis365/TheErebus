package erebus.world.carver;

import erebus.world.ModNoiseGenerator;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.Aquifer;
import net.minecraft.world.level.levelgen.DensityFunction;

final class CarverWaterBoundary {
    private CarverWaterBoundary() {
    }

    static boolean isShore(Aquifer aquifer, int x, int z) {
        int surfaceY = ModNoiseGenerator.SWAMP_WATER_SURFACE;
        boolean flooded = suppliesWater(aquifer, x, surfaceY, z);
        for (var side : Direction.Plane.HORIZONTAL) {
            if (suppliesWater(aquifer, x + side.getStepX(), surfaceY, z + side.getStepZ()) != flooded) return true;
        }
        return false;
    }

    static boolean suppliesWater(Aquifer aquifer, int x, int y, int z) {
        if (y > ModNoiseGenerator.SWAMP_WATER_SURFACE) return false;
        var fill = aquifer.computeSubstance(new DensityFunction.SinglePointContext(x, y, z), 0.0);
        return fill != null && fill.is(Blocks.WATER);
    }

    static boolean intersectsWater(ChunkAccess chunk, int minGenY, int maxGenY, int minX, int maxX, int minY, int maxY, int minZ, int maxZ) {
        var chunkPos = chunk.getPos();
        var pos = new BlockPos.MutableBlockPos();
        for (int x = minX; x < maxX; x++)
            for (int z = minZ; z < maxZ; z++) {
                for (int y = maxY + 1; y >= minY - 1; y--) {
                    if (y >= minGenY && y < maxGenY) {
                        pos.set(chunkPos.getBlockX(x), y, chunkPos.getBlockZ(z));
                        if (chunk.getBlockState(pos).is(Blocks.WATER)) return true;
                    }
                    if (y != minY - 1 && x != minX && x != maxX - 1 && z != minZ && z != maxZ - 1) y = minY;
                }
            }
        return false;
    }
}
