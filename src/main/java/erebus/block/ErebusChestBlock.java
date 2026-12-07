package erebus.block;

import erebus.block.entity.ErebusChestBlockEntity;
import erebus.inventory.server.LargePetrifiedChestMenu;
import erebus.registries.blocks.ModBlockEntities;
import erebus.registries.blocks.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.CompoundContainer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.DoubleBlockCombiner;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jspecify.annotations.NonNull;

public class ErebusChestBlock extends ChestBlock {

    private final String unlocalizedName;

    public ErebusChestBlock(Properties properties, String unlocalizedName) {
        super(ModBlockEntities.EREBUS_CHEST::get, SoundEvents.CHEST_OPEN, SoundEvents.CHEST_CLOSE, properties);
        this.unlocalizedName = unlocalizedName;
    }

    public String getUnlocalizedName() {
        return unlocalizedName;
    }

    @Override
    public @NotNull BlockEntity newBlockEntity(@NotNull BlockPos pos, @NotNull BlockState state) {
        return new ErebusChestBlockEntity(pos, state);
    }

    @Override
    protected @Nullable MenuProvider getMenuProvider(@NonNull BlockState state, @NonNull Level level, @NonNull BlockPos pos) {
        return combine(state, level, pos, false).apply(new DoubleBlockCombiner.Combiner<ChestBlockEntity, MenuProvider>() {
            @Override
            public @NonNull MenuProvider acceptDouble(@NonNull ChestBlockEntity first, @NonNull ChestBlockEntity second) {
                var container = new CompoundContainer(first, second);
                return new MenuProvider() {
                    @Override
                    public @NonNull Component getDisplayName() {
                        if (first.hasCustomName()) return first.getDisplayName();
                        if (second.hasCustomName()) return second.getDisplayName();
                        return Component.translatable("erebus.container.large." + unlocalizedName);
                    }

                    @Override
                    public @Nullable AbstractContainerMenu createMenu(int id, @NonNull Inventory inventory, @NonNull Player player) {
                        if (!first.canOpen(player) || !second.canOpen(player)) {
                            var center = first.getBlockPos().getCenter().lerp(second.getBlockPos().getCenter(), 0.5);
                            BaseContainerBlockEntity.sendChestLockedNotifications(center, player, getDisplayName());
                            return null;
                        }
                        first.unpackLootTable(player);
                        second.unpackLootTable(player);
                        return state.is(ModBlocks.CHEST_PETRIFIED.get())
                                ? new LargePetrifiedChestMenu(id, inventory, container)
                                : ChestMenu.sixRows(id, inventory, container);
                    }
                };
            }

            @Override
            public @NonNull MenuProvider acceptSingle(@NonNull ChestBlockEntity chest) {
                return chest;
            }

            @Override
            public @Nullable MenuProvider acceptNone() {
                return null;
            }
        });
    }
}
