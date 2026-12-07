package erebus.events;

import erebus.Erebus;
import erebus.registries.blocks.ModBlockEntities;
import erebus.registries.entity.ModEntities;
import erebus.registries.item.ModItems;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.DoubleBlockCombiner;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.transfer.CombinedResourceHandler;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.fluid.BucketResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.VanillaContainerWrapper;
import net.neoforged.neoforge.transfer.item.WorldlyContainerWrapper;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

@EventBusSubscriber(modid = Erebus.MODID)
public class RegisterCapabilitiesEventHandler {
    private static final DoubleBlockCombiner.Combiner<ChestBlockEntity, ResourceHandler<ItemResource>> CHEST_ITEM_HANDLER =
            new DoubleBlockCombiner.Combiner<>() {
                @Override
                public @NonNull ResourceHandler<ItemResource> acceptDouble(@NonNull ChestBlockEntity first, @NonNull ChestBlockEntity second) {
                    return new CombinedResourceHandler<>(VanillaContainerWrapper.of(first), VanillaContainerWrapper.of(second));
                }

                @Override
                public @NonNull ResourceHandler<ItemResource> acceptSingle(@NonNull ChestBlockEntity chest) {
                    return VanillaContainerWrapper.of(chest);
                }

                @Override
                public @Nullable ResourceHandler<ItemResource> acceptNone() {
                    return null;
                }
            };

    @SubscribeEvent
    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerEntity(Capabilities.Item.ENTITY_AUTOMATION, ModEntities.BLACK_ANT.get(), (ant, side) -> ant.getCargoHandler());
        event.registerBlockEntity(
                Capabilities.Fluid.BLOCK,
                ModBlockEntities.FLUID_JAR.get(),
                (tile, _) -> tile.getTank()
        );

        event.registerBlockEntity(
                Capabilities.Fluid.BLOCK,
                ModBlockEntities.BAMBOO_PIPE.get(),
                (tile, side) -> tile.getTank(side)
        );

        event.registerBlockEntity(
                Capabilities.Fluid.BLOCK,
                ModBlockEntities.BAMBOO_PIPE_EXTRACT.get(),
                (tile, side) -> tile.getTank(side)
        );

        event.registerBlockEntity(
                Capabilities.Fluid.BLOCK,
                ModBlockEntities.LIQUIFIER.get(),
                (tile, _) -> tile.getTank()
        );

        event.registerBlockEntity(
                Capabilities.Fluid.BLOCK,
                ModBlockEntities.BLENDER.get(),
                (tile, _) -> tile.tanks
        );

        event.registerBlockEntity(
                Capabilities.Fluid.BLOCK,
                ModBlockEntities.UMBERFURNACE.get(),
                (tile, _) -> tile.getTank()
        );

        event.registerBlockEntity(
                Capabilities.Item.BLOCK,
                ModBlockEntities.EREBUS_CHEST.get(),
                (chest, _) -> {
                    var level = chest.getLevel();
                    var state = chest.getBlockState();
                    if (level == null || !(state.getBlock() instanceof ChestBlock block)) return null;
                    return block.combine(state, level, chest.getBlockPos(), true).apply(CHEST_ITEM_HANDLER);
                }
        );

        event.registerBlockEntity(
                Capabilities.Item.BLOCK,
                ModBlockEntities.UMBERFURNACE.get(),
                WorldlyContainerWrapper::new
        );

        event.registerBlockEntity(
                Capabilities.Item.BLOCK,
                ModBlockEntities.BLENDER.get(),
                WorldlyContainerWrapper::new
        );

        event.registerBlockEntity(
                Capabilities.Item.BLOCK,
                ModBlockEntities.OFFERING_ALTAR.get(),
                (altar, side) -> altar.itemHandler(side)
        );

        event.registerBlockEntity(
                Capabilities.Item.BLOCK,
                ModBlockEntities.LIQUIFIER.get(),
                WorldlyContainerWrapper::new
        );

        event.registerBlockEntity(
                Capabilities.Item.BLOCK,
                ModBlockEntities.HONEY_COMB.get(),
                WorldlyContainerWrapper::new
        );

        event.registerBlockEntity(
                Capabilities.Item.BLOCK,
                ModBlockEntities.BAMBOO_EXTENDER.get(),
                WorldlyContainerWrapper::new
        );

        event.registerBlockEntity(
                Capabilities.Item.BLOCK,
                ModBlockEntities.BAMBOO_CRATE.get(),
                (crate, _) -> crate.getItemHandler()
        );

        event.registerBlockEntity(
                Capabilities.Item.BLOCK,
                ModBlockEntities.COMPOSTER.get(),
                WorldlyContainerWrapper::new
        );

        event.registerBlockEntity(
                Capabilities.Item.BLOCK,
                ModBlockEntities.SILO_TANK.get(),
                (tile, side) -> new WorldlyContainerWrapper(tile, side == null ? Direction.UP : side)
        );

        event.registerItem(Capabilities.Fluid.ITEM,
                (_, access) -> new erebus.item.BambucketResourceHandler(access),
                ModItems.BAMBUCKET.get(), ModItems.FILLED_BAMBUCKET.get());
        event.registerItem(
                Capabilities.Fluid.ITEM,
                (_, access) -> new BucketResourceHandler(access),
                ModItems.FORMIC_ACID_BUCKET.asItem(),
                ModItems.HONEY_BUCKET.asItem(),
                ModItems.ANTI_VENOM_BUCKET.asItem(),
                ModItems.BEETLE_JUICE_BUCKET.asItem()
        );
    }
}
