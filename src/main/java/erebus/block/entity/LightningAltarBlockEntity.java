package erebus.block.entity;

import erebus.client.particle.ClientParticles;
import erebus.network.client.AltarAnimationTimerPacket;
import erebus.network.client.LightningAltarRenderPacket;
import erebus.registries.ModSounds;
import erebus.registries.blocks.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.network.PacketDistributor;
import org.joml.Vector3f;

import java.util.List;

public class LightningAltarBlockEntity extends AltarAbstractBlockEntity {
    public Vector3f targetVector;

    public LightningAltarBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ALTAR_LIGHTNING.get(), pos, state);
    }

    public static <T extends BlockEntity> void tick(Level level, BlockPos pos, T blockEntity) {
        if (blockEntity instanceof LightningAltarBlockEntity altar) {
            altar.prevAnimationTicks = altar.animationTicks;
            if (!level.isClientSide()) {
                if (altar.lowerOrRestoreBase()) return;
                if (altar.spawnTicks > 0) altar.spawnTicks--;
                if (altar.active) {
                    if (altar.animationTicks == 20)
                        altar.findEnemyToAttack();
                    if (altar.animationTicks < 20)
                        altar.animationTicks++;
                }

                if (altar.active && altar.spawnTicks == 0) {
                    altar.setActive(false);
                    level.playSound(null, pos, ModSounds.ALTAR_CHANGE_STATE.get(), SoundSource.BLOCKS, 1.0F, 1.3F);
                }
                if (altar.active || altar.spawnTicks > 0 || altar.prevAnimationTicks != altar.animationTicks) altar.setChanged();
                if (altar.prevAnimationTicks != altar.animationTicks)
                    PacketDistributor.sendToPlayersTrackingChunk((ServerLevel) level, net.minecraft.world.level.ChunkPos.containing(pos),
                            new AltarAnimationTimerPacket(altar.getBlockPos().getX(), altar.getBlockPos().getY(),
                                    altar.getBlockPos().getZ(), altar.animationTicks));
            }

            if (level.isClientSide()) {
                if (altar.animationTicks == 20 && level.getGameTime() % 2 == 0) {
                    float vx = (level.getRandom().nextFloat() * 0.5f - 0.25f);
                    float vy = (level.getRandom().nextFloat() * 0.5f - 0.25f);
                    float vz = (level.getRandom().nextFloat() * 0.5f - 0.25f);
                    level.addParticle(ParticleTypes.ELECTRIC_SPARK, pos.getX() + 0.5D, pos.getY() + 1.6D, pos.getZ() + 0.5D, vx, vy, vz);
                }

                if (altar.animationTicks == 6)
                    altar.flameOn(level, pos);
            }
        }
    }

    public void flameOn(Level level, BlockPos pos) {
        if (level.isClientSide()) {
            double x = pos.getX() + 0.53125F;
            double y = pos.getY() + 1.25F;
            double z = pos.getZ() + 0.53125F;
            ClientParticles.spawnParticles(ClientParticles.ParticleType.SMOKE, x, y, z, 0.0D, 0.0D, 0.0D);
            ClientParticles.spawnParticles(ClientParticles.ParticleType.FLAME, x, y, z, 0.0D, 0.0D, 0.0D);
            ClientParticles.spawnParticles(ClientParticles.ParticleType.SMOKE, x, y, z - 0.265625, 0.0D, 0.0D, 0.0D);
            ClientParticles.spawnParticles(ClientParticles.ParticleType.FLAME, x, y, z - 0.265625, 0.0D, 0.0D, 0.0D);
            ClientParticles.spawnParticles(ClientParticles.ParticleType.SMOKE, x, y, z + 0.265625, 0.0D, 0.0D, 0.0D);
            ClientParticles.spawnParticles(ClientParticles.ParticleType.FLAME, x, y, z + 0.265625, 0.0D, 0.0D, 0.0D);
            ClientParticles.spawnParticles(ClientParticles.ParticleType.SMOKE, x - 0.265625, y, z, 0.0D, 0.0D, 0.0D);
            ClientParticles.spawnParticles(ClientParticles.ParticleType.FLAME, x - 0.265625, y, z, 0.0D, 0.0D, 0.0D);
            ClientParticles.spawnParticles(ClientParticles.ParticleType.SMOKE, x + 0.265625, y, z, 0.0D, 0.0D, 0.0D);
            ClientParticles.spawnParticles(ClientParticles.ParticleType.FLAME, x + 0.265625, y, z, 0.0D, 0.0D, 0.0D);
            ClientParticles.spawnParticles(ClientParticles.ParticleType.SMOKE, x, y + 0.25, z, 0.0D, 0.0D, 0.0D);
            ClientParticles.spawnParticles(ClientParticles.ParticleType.FLAME, x, y + 0.25, z, 0.0D, 0.0D, 0.0D);
            ClientParticles.spawnParticles(ClientParticles.ParticleType.SMOKE, x, y + 0.5, z, 0.0D, 0.0D, 0.0D);
            ClientParticles.spawnParticles(ClientParticles.ParticleType.FLAME, x, y + 0.5, z, 0.0D, 0.0D, 0.0D);
        }
    }

    protected void findEnemyToAttack() {
        List<LivingEntity> list = level.getEntitiesOfClass(LivingEntity.class, new AABB(getBlockPos()).inflate(6D, 2D, 6D));
        if (active)
            for (Entity entity : list) {
                if (entity != null)
                    if (entity instanceof LivingEntity target)
                        if (target.is(EntityTypeTags.ARTHROPOD) && entity.invulnerableTime == 0) {
                            BlockPos origin = getBlockPos();
                            targetVector = new Vector3f((float) (entity.getX() - origin.getX() - 0.5D),
                                    (float) (entity.getY() + entity.getBbHeight() * 0.5D - origin.getY() - 1.6D),
                                    (float) (entity.getZ() - origin.getZ() - 0.5D));

                            PacketDistributor.sendToPlayersTrackingChunk((ServerLevel) level, net.minecraft.world.level.ChunkPos.containing(getBlockPos()),
                                    new LightningAltarRenderPacket(
                                            getBlockPos().getX(),
                                            getBlockPos().getY(),
                                            getBlockPos().getZ(),
                                            targetVector));

                            target.hurt(target.damageSources().lightningBolt(), 5.0F);
                        }
            }
    }

    @Override
    protected void writeTileToNBT(ValueOutput output) {
        output.putInt("animationTicks", animationTicks);
        output.putInt("spawnTicks", spawnTicks);
        output.putBoolean("active", active);
    }

    @Override
    protected void readTileFromNBT(ValueInput input) {
        animationTicks = input.getIntOr("animationTicks", 0);
        spawnTicks = input.getIntOr("spawnTicks", 0);
        active = input.getBooleanOr("active", false);
    }

}
