package erebus.mixin;

import erebus.registries.world.ModDimensionRegistries;
import erebus.world.ErebusSpawn;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.portal.TeleportTransition;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerPlayer.class)
abstract class ErebusRespawnMixin {
    @Inject(method = "findRespawnPositionAndUseSpawnBlock", at = @At("HEAD"), cancellable = true)
    private void erebus$useLocalCheckpoint(boolean consumeSpawnBlock, TeleportTransition.PostTeleportTransition afterRespawn,
                                            CallbackInfoReturnable<TeleportTransition> callback) {
        var player = (ServerPlayer) (Object) this;
        if (erebus$isErebusDeath(player, consumeSpawnBlock)
                && ServerPlayer.RespawnConfig.getDimensionOrDefault(player.getRespawnConfig()) != ModDimensionRegistries.DIMENSION_KEY) {
            // Resolve this before vanilla can consume an anchor charge in another dimension.
            callback.setReturnValue(ErebusSpawn.resolveRespawn(player, afterRespawn));
        }
    }

    @Inject(method = "findRespawnPositionAndUseSpawnBlock", at = @At("RETURN"), cancellable = true)
    private void erebus$handleMissingSpawnBlock(boolean consumeSpawnBlock, TeleportTransition.PostTeleportTransition afterRespawn,
                                                CallbackInfoReturnable<TeleportTransition> callback) {
        var player = (ServerPlayer) (Object) this;
        if (erebus$isErebusDeath(player, consumeSpawnBlock) && callback.getReturnValue().missingRespawnBlock()) {
            var fallback = ErebusSpawn.resolveRespawn(player, afterRespawn);
            callback.setReturnValue(new TeleportTransition(fallback.newLevel(), fallback.position(), fallback.deltaMovement(),
                    fallback.yRot(), fallback.xRot(), true, false, fallback.relatives(), fallback.postTeleportTransition()));
        }
    }

    @Unique
    private static boolean erebus$isErebusDeath(ServerPlayer player, boolean consumeSpawnBlock) {
        return consumeSpawnBlock && player.level().dimension() == ModDimensionRegistries.DIMENSION_KEY;
    }
}
