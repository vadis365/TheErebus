package erebus.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.PortalParticle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.particles.SimpleParticleType;

public class ErebusPortalParticle extends PortalParticle {

    private ErebusPortalParticle(ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed, TextureAtlasSprite sprite) {
        super(level, x, y, z, xSpeed, ySpeed, zSpeed, sprite);
        // The blue channel stores the vanilla particle's randomized brightness.
        float brightness = bCol;
        setColor(brightness * 0.28F, brightness, brightness * 0.28F);
    }

    public static ParticleProvider<SimpleParticleType> provider(SpriteSet sprites) {
        return (type, level, x, y, z, xSpeed, ySpeed, zSpeed, random) ->
                new ErebusPortalParticle(level, x, y, z, xSpeed, ySpeed, zSpeed, sprites.get(random));
    }
}
