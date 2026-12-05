package com.github.ztymilk.lanesideshrine.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SimpleAnimatedParticle;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.RandomSource;

/**
 * 土地庙灵气微粒：小巧、暖黄色、平稳向外扩散并渐隐消失。
 */
public class SoilShrineAuraParticle extends SimpleAnimatedParticle {
    private static final int START_COLOR = 0xFFE382;
    private static final int FADE_COLOR = 0xFFF5CC;
    private static final float BASE_ALPHA = 0.95F;

    protected SoilShrineAuraParticle(
            ClientLevel level,
            double x,
            double y,
            double z,
            double xd,
            double yd,
            double zd,
            SpriteSet sprites) {
        super(level, x, y, z, sprites, 0.0F);
        this.xd = xd;
        this.yd = yd;
        this.zd = zd;
        this.hasPhysics = false;
        this.friction = 0.99F;
        this.quadSize = 0.085F;
        this.lifetime = 240;
        this.setColor(START_COLOR);
        this.setFadeColor(FADE_COLOR);
        this.setAlpha(BASE_ALPHA);
        this.setSpriteFromAge(sprites);
    }

    @Override
    public SingleQuadParticle.Layer getLayer() {
        return SingleQuadParticle.Layer.TRANSLUCENT;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.lifetime > 0) {
            float progress = (float) this.age / (float) this.lifetime;
            this.setAlpha(BASE_ALPHA * Math.max(0.0F, 1.0F - progress));
        }
    }

    public static class Provider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprites;

        public Provider(SpriteSet sprites) {
            this.sprites = sprites;
        }

        @Override
        public Particle createParticle(
                SimpleParticleType type,
                ClientLevel level,
                double x,
                double y,
                double z,
                double xd,
                double yd,
                double zd,
                RandomSource random) {
            return new SoilShrineAuraParticle(level, x, y, z, xd, yd, zd, this.sprites);
        }
    }
}
