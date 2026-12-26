package erebus.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.*;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.RandomSource;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.jspecify.annotations.NonNull;

public class AshParticle extends BaseAshSmokeParticle {

    public AshParticle(ClientLevel level, double x, double y, double z, double xa, double ya, double za, float scale, SpriteSet sprites) {
        super(level, x, y, z, 0.1F, -0.1F, 0.1F, xa, ya, za, scale, sprites, 0.0F, 20, 0.0125F, false);
        float shade = 67.0F / 255.0F;
        this.rCol = shade;
        this.gCol = shade;
        this.bCol = shade;
    }

    @Override
    @NonNull
    public Layer getLayer() {
        return Layer.OPAQUE;
    }

    @Override
    public void tick() {
        xo = x;
        yo = y;
        zo = z;

        if (lifetime-- <= 0) remove();

        yd += 0.002;
        move(xd, yd, zd);
        xd *= 0.8500000238418579D;
        yd *= 0.8500000238418579D;
        zd *= 0.8500000238418579D;
    }

    @OnlyIn(Dist.CLIENT)
    public static class Provider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprites;

        public Provider(SpriteSet sprites) {
            this.sprites = sprites;
        }

        public Particle createParticle(@NonNull SimpleParticleType options, @NonNull ClientLevel level, double x, double y, double z, double xAux, double yAux, double zAux, RandomSource random) {
            double xa = (double)random.nextFloat() * -1.9 * (double)random.nextFloat() * 0.1;
            double ya = (double)random.nextFloat() * (double)-0.5F * (double)random.nextFloat() * 0.1 * (double)5.0F;
            double za = (double)random.nextFloat() * -1.9 * (double)random.nextFloat() * 0.1;
            return new WhiteAshParticle(level, x, y, z, xa, ya, za, 1.0F, this.sprites);
        }
    }
}
