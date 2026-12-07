package erebus.block.portal;

import com.mojang.serialization.MapCodec;
import erebus.block.entity.ErebusPortalBlockEntity;
import erebus.registries.blocks.ModBlocks;
import erebus.registries.client.ModParticles;
import erebus.registries.data.ModAttachmentTypes;
import erebus.registries.world.ModDimensionRegistries;
import erebus.world.ErebusSpawn;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.Portal;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.level.redstone.Orientation;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;


public class ErebusPortalBlock extends Block implements Portal, EntityBlock {

    public static final EnumProperty<Direction.Axis> AXIS = BlockStateProperties.HORIZONTAL_AXIS;
    public static final MapCodec<ErebusPortalBlock> CODEC = simpleCodec(ErebusPortalBlock::new);

    public ErebusPortalBlock(Properties properties) {
        super(properties);
        registerDefaultState(getStateDefinition().any().setValue(AXIS, Direction.Axis.X));
    }

    @Override
    public ErebusPortalBlockEntity newBlockEntity(@NonNull BlockPos pos, @NonNull BlockState state) {
        return new ErebusPortalBlockEntity(pos, state);
    }

    public static boolean obeysPortalRule(Level level, BlockPos pos, boolean actualPortal) {
        int neighborPortals = 0;
        int axisFlag = 0;

        int x = pos.getX();
        int y = pos.getY();
        int z = pos.getZ();

        for (Direction direction : Direction.values()) {
            final int atX = x + direction.getStepX();
            final int atY = y + direction.getStepY();
            final int atZ = z + direction.getStepZ();
            BlockPos neighborPos = new BlockPos(atX, atY, atZ);
            if (!actualPortal && !level.hasChunkAt(neighborPos)) return false;
            BlockState state = level.getBlockState(neighborPos);
            if (!isSubstrate(state, actualPortal)) {
                continue;
            }

            final int opX = x - direction.getStepX();
            final int opY = y - direction.getStepY();
            final int opZ = z - direction.getStepZ();
            BlockPos opPos = new BlockPos(opX, opY, opZ);
            if (!actualPortal && !level.hasChunkAt(opPos)) return false;
            BlockState stateOpposite = level.getBlockState(opPos);

            if (!isSubstrate(stateOpposite, actualPortal) && !stateOpposite.isCollisionShapeFullBlock(level, opPos)) {
                return false;
            }

            neighborPortals++;
            axisFlag |= 1 << (direction.ordinal() >> 1);
        }

        if (neighborPortals < 1) {
            return false;
        }
        return axisFlag != 0x7;
    }

    @SuppressWarnings("BooleanMethodIsAlwaysInverted")
    private static boolean isSubstrate(BlockState state, boolean portalNotLeaf) {
        return portalNotLeaf ? state.is(ModBlocks.PORTAL) : state.is(BlockTags.LEAVES);
    }

    @Override
    protected boolean skipRendering(@NonNull BlockState state, BlockState neighborState, @NonNull Direction direction) {
        return neighborState.is(this) || super.skipRendering(state, neighborState, direction);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AXIS);
    }

    @Override
    protected void neighborChanged(@NonNull BlockState state, @NonNull Level level, @NonNull BlockPos pos, @NonNull Block block, @Nullable Orientation orientation, boolean movedByPiston) {
        super.neighborChanged(state, level, pos, block, orientation, movedByPiston);
        if (!level.isClientSide() && !obeysPortalRule(level, pos, true)) {
            level.removeBlock(pos, false);
        }
    }

    @Override
    protected void entityInside(@NonNull BlockState state, @NonNull Level level, @NonNull BlockPos pos, Entity entity, @NonNull InsideBlockEffectApplier effectApplier, boolean isPrecise) {
        if (entity.canUsePortal(false)) {
            entity.setAsInsidePortal(this, entity.blockPosition());
        }
    }

    @Override
    public TeleportTransition getPortalDestination(ServerLevel level, @NonNull Entity entity, @NonNull BlockPos pos) {
        boolean returning = level.dimension() == ModDimensionRegistries.DIMENSION_KEY;
        GlobalPos origin = returning ? entity.getExistingDataOrNull(ModAttachmentTypes.EREBUS_PORTAL_ORIGIN) : null;
        ResourceKey<Level> dimension = returning ? (origin == null ? Level.OVERWORLD : origin.dimension()) : ModDimensionRegistries.DIMENSION_KEY;
        ServerLevel server = level.getServer().getLevel(dimension);
        if (server == null && returning) {
            origin = null;
            server = level.getServer().overworld();
        }

        if (server == null) {
            return null;
        }

        WorldBorder border = server.getWorldBorder();
        double scale = DimensionType.getTeleportationScale(level.dimensionType(), server.dimensionType());
        BlockPos exitPos = origin == null ? border.clampToBounds(pos.getX() * scale, pos.getY(), pos.getZ() * scale)
                : border.clampToBounds(origin.pos().getX(), origin.pos().getY(), origin.pos().getZ());
        var transition = ErebusPortalForcer.getDestination(server, entity, exitPos);
        if (transition == null) return null;

        GlobalPos departure = GlobalPos.of(level.dimension(), pos.immutable());
        TeleportTransition.PostTeleportTransition rememberOrigin = arrived -> {
            if (returning) arrived.removeData(ModAttachmentTypes.EREBUS_PORTAL_ORIGIN);
            else {
                arrived.setData(ModAttachmentTypes.EREBUS_PORTAL_ORIGIN, departure);
                if (arrived instanceof ServerPlayer player) {
                    ErebusSpawn.rememberFirstEntry(player, BlockPos.containing(transition.position()), transition.yRot(), transition.xRot());
                }
            }
        };
        return new TeleportTransition(transition.newLevel(), transition.position(), transition.deltaMovement(),
                transition.yRot(), transition.xRot(), transition.missingRespawnBlock(), transition.asPassenger(),
                transition.relatives(), transition.postTeleportTransition().then(rememberOrigin));
    }

    @Override
    public int getPortalTransitionTime(@NonNull ServerLevel level, @NonNull Entity entity) {
        return entity instanceof Player player ? player.getAbilities().invulnerable ? 1 : 80 : 0;
    }

    @Override
    public @NonNull Transition getLocalTransition() {
        return Transition.CONFUSION;
    }

    @Override
    public void animateTick(@NonNull BlockState state, @NonNull Level level, @NonNull BlockPos pos, @NonNull RandomSource random) {
        for (int i = 0; i < 4; i++) {
            double particleX = pos.getX() + random.nextFloat();
            double particleY = pos.getY() + random.nextFloat();
            double particleZ = pos.getZ() + random.nextFloat();
            double motionX;
            double motionY;
            double motionZ;
            float multi = (random.nextFloat() * 2.0F - 1.0F) / 4.0F;

            motionX = (random.nextFloat() - 0.5D) * 0.25D;
            motionY = (random.nextFloat() - 0.5D) * 0.25D;
            motionZ = (random.nextFloat() - 0.5D) * 0.25D;

            if (!level.getBlockState(pos.offset(-1, 0, 0)).is(this) && !level.getBlockState(pos.offset(1, 0, 0)).is(this)) {
                particleX = pos.getX() + 0.5D + 0.25D * multi;
                motionX = random.nextFloat() * 2.0F * multi;
            } else {
                particleZ = pos.getZ() + 0.5D + 0.25D * multi;
                motionZ = random.nextFloat() * 2.0F * multi;
            }

            level.addParticle(ModParticles.PORTAL.get(), particleX, particleY, particleZ, motionX, motionY, motionZ);
        }

        if (random.nextInt(20) == 0) {
            level.playLocalSound(pos.getX(), pos.getY(), pos.getZ(), SoundEvents.PORTAL_AMBIENT, SoundSource.BLOCKS, 0.3F, random.nextFloat() * 0.4F + 0.8F, true);
        }
    }
}
