package erebus.registries.client;

import com.mojang.serialization.MapCodec;
import erebus.Erebus;
import erebus.client.particle.*;
import net.minecraft.client.particle.WhiteAshParticle;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.jspecify.annotations.NonNull;

public class ModParticles {

    public static final DeferredRegister<ParticleType<?>> PARTICLES = DeferredRegister.create(Registries.PARTICLE_TYPE, Erebus.MODID);

    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> SWAMP_VENT = register("swamp_vent");
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> GNEISS_VENT = register("gneiss_vent");
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> WISP = register("wisp");
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> REPELLENT = register("repellent");
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> PORTAL = register("portal");
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> PETRIFIED_DUST = register("petrified_dust");
    public static final DeferredHolder<ParticleType<?>, ParticleType<ColorParticleOption>> SONIC = PARTICLES.register("sonic", () -> new ParticleType<>(false) {
        @Override
        public @NonNull MapCodec<ColorParticleOption> codec() {
            return ColorParticleOption.codec(SONIC.get());
        }

        @Override
        public @NonNull StreamCodec<? super RegistryFriendlyByteBuf, ColorParticleOption> streamCodec() {
            return ColorParticleOption.streamCodec(SONIC.get());
        }
    });

    public static final DeferredHolder<ParticleType<?>, ParticleType<ColorParticleOption>> FLAME = PARTICLES.register("flame", () -> new ParticleType<>(false) {
        @Override
        public @NonNull MapCodec<ColorParticleOption> codec() {
            return ColorParticleOption.codec(FLAME.get());
        }

        @Override
        public @NonNull StreamCodec<? super RegistryFriendlyByteBuf, ColorParticleOption> streamCodec() {
            return ColorParticleOption.streamCodec(FLAME.get());
        }
    });

    public static void registerParticleFactories(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(SWAMP_VENT.get(), SwampVentParticle.Provider::new);
        event.registerSpriteSet(GNEISS_VENT.get(), GneissVentParticle.Provider::new);
        event.registerSpriteSet(WISP.get(), WispParticle.Provider::new);
        event.registerSpriteSet(REPELLENT.get(), RepellentParticle.Provider::new);
        event.registerSpriteSet(PORTAL.get(), ErebusPortalParticle::provider);
        event.registerSpriteSet(PETRIFIED_DUST.get(), sprites -> {
            var ashProvider = new WhiteAshParticle.Provider(sprites);
            return (options, level, x, y, z, xAux, yAux, zAux, random) -> {
                var particle = (WhiteAshParticle) ashProvider.createParticle(options, level, x, y, z, xAux, yAux, zAux, random);
                // Average grayscale value of the ground dust texture (block/dust.png).
                float shade = 67.0F / 255.0F;
                particle.setColor(shade, shade, shade);
                return particle;
            };
        });
        event.registerSpriteSet(SONIC.get(), SonicParticle.Provider::new);
        event.registerSpriteSet(FLAME.get(), FlameParticle.Provider::new);
    }

    private static DeferredHolder<ParticleType<?>, SimpleParticleType> register(String name) {
        return PARTICLES.register(name, () -> new SimpleParticleType(false));
    }
}
