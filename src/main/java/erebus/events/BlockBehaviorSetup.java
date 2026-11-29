package erebus.events;

import erebus.Erebus;
import erebus.mixin.FireBlockAccessor;
import erebus.registries.blocks.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderSet;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.Tool;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.event.ModifyDefaultComponentsEvent;

import java.util.ArrayList;

@EventBusSubscriber(modid = Erebus.MODID)
public final class BlockBehaviorSetup {
    private BlockBehaviorSetup() {}

    @SubscribeEvent
    public static void registerFireBehavior(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            var fire = (FireBlockAccessor) Blocks.FIRE;
            for (var entry : ModBlocks.BLOCKS.getEntries()) {
                var block = entry.get();
                if (!block.defaultBlockState().ignitedByLava(EmptyBlockGetter.INSTANCE, BlockPos.ZERO, Direction.UP)) continue;

                String name = entry.getId().getPath();
                if (block instanceof LeavesBlock) {
                    fire.erebus$setFlammable(block, 30, 60);
                } else if (block == ModBlocks.COLOSSAL_BAMBOO.get()) {
                    fire.erebus$setFlammable(block, 60, 60);
                } else if (name.startsWith("log_") || name.startsWith("wood_") || name.startsWith("stripped_")) {
                    fire.erebus$setFlammable(block, 5, 5);
                } else if (name.startsWith("planks_") || name.startsWith("stairs_") || name.startsWith("slab_")
                        || name.startsWith("fence_")) {
                    fire.erebus$setFlammable(block, 5, 20);
                }
            }
        });
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void extendCobwebTools(ModifyDefaultComponentsEvent event) {
        var cobweb = Blocks.COBWEB.defaultBlockState();
        var webs = HolderSet.direct(ModBlocks.LAVA_WEB.get().builtInRegistryHolder(),
                ModBlocks.WITHER_WEB.get().builtInRegistryHolder());
        event.modifyMatching((item, components) -> {
            var tool = components.get(DataComponents.TOOL);
            return tool != null && tool.isCorrectForDrops(cobweb);
        }, (components, registries, item) -> {
            var tool = components.get(DataComponents.TOOL);
            if (tool == null) return;
            var rules = new ArrayList<>(tool.rules());
            for (int i = 0; i < rules.size(); i++) {
                var rule = rules.get(i);
                if (cobweb.is(rule.blocks()) && rule.correctForDrops().orElse(false)) {
                    rules.add(i, Tool.Rule.minesAndDrops(webs, tool.getMiningSpeed(cobweb)));
                    break;
                }
            }
            components.set(DataComponents.TOOL, new Tool(rules, tool.defaultMiningSpeed(),
                    tool.damagePerBlock(), tool.canDestroyBlocksInCreative()));
        });
    }
}
