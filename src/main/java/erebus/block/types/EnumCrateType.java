package erebus.block.types;

import erebus.registries.blocks.ModBlocks;
import erebus.utils.IErebusEnum;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.Locale;

public enum EnumCrateType implements IErebusEnum {
    DEFAULT(0, 0, 0),
    BTL(0, 0, 0),
    BTR(1, 0, 0),
    BBL(0, 0, 1),
    BBR(1, 0, 1),
    TTL(0, 1, 0),
    TTR(1, 1, 0),
    TBL(0, 1, 1),
    TBR(1, 1, 1);

    private final int x;
    private final int y;
    private final int z;

    EnumCrateType(int x, int y, int z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public int x() {
        return x;
    }

    public int y() {
        return y;
    }

    public int z() {
        return z;
    }

    public EnumCrateType withCorner(int x, int z) {
        return values()[1 + x + 2 * z + 4 * y];
    }

    @Override
    public ItemStack createStack(int count) {
        return new ItemStack(ModBlocks.BAMBOO_CRATE.get(), count);
    }

    @Override
    public @NotNull String getSerializedName() {
        return name().toLowerCase(Locale.ENGLISH);
    }
}
