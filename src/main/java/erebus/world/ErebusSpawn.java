package erebus.world;

import erebus.Erebus;
import erebus.block.entity.AdventurersArmchairBlockEntity;
import erebus.block.portal.ErebusPortalForcer;
import erebus.registries.data.ModAttachmentTypes;
import erebus.registries.world.ModDimensionRegistries;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.PlayerSpawnFinder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.level.storage.LevelData;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import org.jspecify.annotations.Nullable;

@EventBusSubscriber(modid = Erebus.MODID)
public final class ErebusSpawn {
    private static final BlockPos START_SUGGESTION = new BlockPos(8, 32, 8);
    // The Overworld's spawn event runs before the Erebus level exists.
    private static final BlockPos PENDING_START = START_SUGGESTION.atY(-1);

    private ErebusSpawn() {
    }

    @SubscribeEvent
    public static void selectStartingDimension(LevelEvent.CreateSpawnPosition event) {
        if (!(event.getLevel() instanceof ServerLevel level) || level.dimension() != Level.OVERWORLD
                || !isErebusStart(level.getServer()) || event.isCanceled()) return;
        event.getSettings().setSpawn(LevelData.RespawnData.of(ModDimensionRegistries.DIMENSION_KEY, PENDING_START, 0, 0));
        event.setCanceled(true);
    }

    @SubscribeEvent
    public static void findStartingPosition(ServerStartingEvent event) {
        var server = event.getServer();
        if (!isErebusStart(server)) return;
        var pending = server.getWorldData().overworldData().getRespawnData();
        if (pending.dimension() != ModDimensionRegistries.DIMENSION_KEY || !pending.pos().equals(PENDING_START)) return;
        var level = server.getLevel(ModDimensionRegistries.DIMENSION_KEY);
        if (level == null) return;

        var spawn = findWorldSpawn(level);
        server.setRespawnData(LevelData.RespawnData.of(level.dimension(), spawn, 0, 0));
        if (server.getWorldGenSettings().options().generateBonusChest()) placeBonusChest(level, spawn);
    }

    @SubscribeEvent
    public static void rememberStartingPosition(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !isErebusStart(player.level().getServer())) return;
        var spawn = player.level().getServer().getRespawnData();
        if (spawn.dimension() == ModDimensionRegistries.DIMENSION_KEY) {
            rememberFirstEntry(player, spawn.pos(), spawn.yaw(), spawn.pitch());
        }
    }

    public static void rememberFirstEntry(ServerPlayer player, BlockPos pos, float yaw, float pitch) {
        if (player.level().dimension() == ModDimensionRegistries.DIMENSION_KEY && !player.hasData(ModAttachmentTypes.EREBUS_RESPAWN)) {
            player.setData(ModAttachmentTypes.EREBUS_RESPAWN, LevelData.RespawnData.of(player.level().dimension(), pos, yaw, pitch));
        }
    }

    public static void rememberArmchair(ServerPlayer player, AdventurersArmchairBlockEntity.Checkpoint checkpoint) {
        if (player.level().dimension() != ModDimensionRegistries.DIMENSION_KEY) return;
        var nativeSpawn = player.getRespawnConfig();
        if (nativeSpawn != null && nativeSpawn.respawnData().dimension() == ModDimensionRegistries.DIMENSION_KEY) {
            player.setRespawnPosition(null, false);
        }
        if (!checkpoint.equals(player.getExistingDataOrNull(ModAttachmentTypes.EREBUS_ARMCHAIR))) {
            player.setData(ModAttachmentTypes.EREBUS_ARMCHAIR, checkpoint);
            player.sendSystemMessage(Component.translatable("message.erebus.armchair.spawn_set"));
        }
    }

    public static TeleportTransition resolveRespawn(ServerPlayer player, TeleportTransition.PostTeleportTransition afterRespawn) {
        var level = player.level();
        var armchair = player.getExistingDataOrNull(ModAttachmentTypes.EREBUS_ARMCHAIR);
        if (armchair != null) {
            if (level.getBlockEntity(armchair.pos()) instanceof AdventurersArmchairBlockEntity chair
                    && chair.chairId().equals(armchair.chairId())) {
                var facing = chair.getBlockState().getValue(BlockStateProperties.HORIZONTAL_FACING);
                var exit = findArmchairExit(level, armchair.pos(), facing);
                if (exit != null) {
                    return new TeleportTransition(level, exit.getBottomCenter(), Vec3.ZERO, facing.toYRot(), 0, afterRespawn);
                }
            } else {
                player.removeData(ModAttachmentTypes.EREBUS_ARMCHAIR);
            }
        }
        var checkpoint = player.getExistingDataOrNull(ModAttachmentTypes.EREBUS_RESPAWN);
        if (checkpoint != null) {
            var pos = findNearbyFloor(level, checkpoint.pos(), 8, 8);
            if (pos != null) {
                return new TeleportTransition(level, pos.getBottomCenter(), Vec3.ZERO, checkpoint.yaw(), checkpoint.pitch(), afterRespawn);
            }
        }
        return new TeleportTransition(level, findWorldSpawn(level).getBottomCenter(), Vec3.ZERO, 0, 0, afterRespawn);
    }

    public static @Nullable BlockPos findArmchairExit(ServerLevel level, BlockPos pos, Direction facing) {
        Direction[] sides = {facing, facing.getClockWise(), facing.getCounterClockWise(), facing.getOpposite()};
        for (int y : new int[]{0, 1, -1}) {
            for (Direction side : sides) {
                var candidate = pos.relative(side).offset(0, y, 0);
                if (isSafe(level, candidate)) return candidate;
            }
        }
        var top = pos.above();
        return isSafe(level, top) ? top : null;
    }

    private static boolean isErebusStart(MinecraftServer server) {
        return server.overworld().dimensionTypeRegistration().is(ModDimensionRegistries.EREBUS_START_OVERWORLD_TYPE);
    }

    private static BlockPos findWorldSpawn(ServerLevel level) {
        var spawn = level.getServer().getRespawnData();
        var suggested = spawn.dimension() == level.dimension() && !spawn.pos().equals(PENDING_START)
                ? spawn.pos() : START_SUGGESTION;
        var origin = level.getWorldBorder().clampToBounds(suggested);
        var floor = findNearbyFloor(level, origin, 24, level.getHeight());
        if (floor != null) return floor;
        // Keep the fallback in the Erebus if custom terrain has no accessible floor near its spawn.
        return BlockPos.containing(PlayerSpawnFinder.findSpawn(level, origin).join());
    }

    private static @Nullable BlockPos findNearbyFloor(ServerLevel level, BlockPos origin, int radius, int verticalRange) {
        for (var column : BlockPos.spiralAround(origin, radius, Direction.EAST, Direction.SOUTH)) {
            if (!level.getWorldBorder().isWithinBounds(column)) continue;
            int startY = Math.clamp(origin.getY(), level.getMinY() + 1, level.getMaxY() - 2);
            var feet = new BlockPos.MutableBlockPos(column.getX(), startY, column.getZ());
            if (isSafe(level, feet)) return feet.immutable();
            for (int offset = 1; offset <= verticalRange; offset++) {
                int above = startY + offset;
                int below = startY - offset;
                if (above >= level.getMaxY() - 1 && below <= level.getMinY()) break;
                if (above < level.getMaxY() - 1 && isSafe(level, feet.setY(above))) return feet.immutable();
                if (below > level.getMinY() && isSafe(level, feet.setY(below))) return feet.immutable();
            }
        }
        return null;
    }

    private static boolean isSafe(ServerLevel level, BlockPos pos) {
        var support = pos.below();
        if (level.isOutsideBuildHeight(support) || level.isOutsideBuildHeight(pos.above())
                || !level.getBlockState(support).isFaceSturdy(level, support, Direction.UP)) return false;
        var bounds = EntityType.PLAYER.getDimensions().makeBoundingBox(pos.getBottomCenter());
        return level.getWorldBorder().isWithinBounds(bounds) && level.noCollision(null, bounds)
                && ErebusPortalForcer.isSafeLanding(level, bounds);
    }

    private static void placeBonusChest(ServerLevel level, BlockPos spawn) {
        for (var pos : BlockPos.spiralAround(spawn, 3, Direction.EAST, Direction.SOUTH)) {
            if (pos.equals(spawn) || !level.isEmptyBlock(pos) || !isSafe(level, pos)) continue;
            if (level.setBlockAndUpdate(pos, Blocks.CHEST.defaultBlockState())) {
                RandomizableContainer.setBlockEntityLootTable(level, level.getRandom(), pos, BuiltInLootTables.SPAWN_BONUS_CHEST);
                return;
            }
        }
    }
}
