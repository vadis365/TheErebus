package erebus.world.feature.plant;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.state.BlockState;

public final class GroundCoverPlacement {
    private GroundCoverPlacement() {
    }

    public static boolean place(WorldGenLevel level, BlockPos pos, BlockState plant) {
        // Decorative plants use their normal soil requirements in cave darkness.
        if (level.isOutsideBuildHeight(pos) || level.isOutsideBuildHeight(pos.below()) || !level.isEmptyBlock(pos)
                || !plant.canSurvive(level, pos) || !level.ensureCanWrite(pos)) return false;

        if (plant.getBlock() instanceof DoublePlantBlock) {
            var upper = pos.above();
            if (level.isOutsideBuildHeight(upper) || !level.isEmptyBlock(upper) || !level.ensureCanWrite(upper)) return false;
            DoublePlantBlock.placeAt(level, plant, pos, Block.UPDATE_CLIENTS);
            return true;
        }
        return level.setBlock(pos, plant, Block.UPDATE_CLIENTS);
    }
}
