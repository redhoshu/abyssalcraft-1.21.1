package com.shinoow.abyssalcraft.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.particles.SimpleParticleType;

/**
 * 蓝火粒子（原作 {@code client/particles/BlueFlameParticle}，继承 {@code ParticleFlame} 只换贴图）。
 * <p>
 * 运动参数照抄原版火焰：初速压到 1/10、不落重力、随年龄收拢到 0；
 * 贴图用 {@code assets/abyssalcraft/textures/particle/blueflame.png}，由
 * {@code assets/abyssalcraft/particles/blue_flame.json} 绑定。
 * </p>
 */
public class BlueFlameParticle extends TextureSheetParticle {

    private final SpriteSet sprites;

    protected BlueFlameParticle(ClientLevel level, double x, double y, double z,
                                double xSpeed, double ySpeed, double zSpeed, SpriteSet sprites) {
        super(level, x, y, z, xSpeed, ySpeed, zSpeed);
        this.sprites = sprites;
        this.xd *= 0.1D;
        this.yd *= 0.1D;
        this.zd *= 0.1D;
        this.setSpriteFromAge(sprites);
        this.lifetime = 8 + this.random.nextInt(4);
        this.quadSize *= 0.75F;
    }

    @Override
    public void tick() {
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;
        if (this.age++ >= this.lifetime) {
            this.remove();
            return;
        }
        this.setSpriteFromAge(this.sprites);
        this.move(this.xd, this.yd, this.zd);
        this.xd *= 0.96D;
        this.yd *= 0.96D;
        this.zd *= 0.96D;
        if (this.onGround) {
            this.xd *= 0.7D;
            this.zd *= 0.7D;
        }
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_OPAQUE;
    }

    @Override
    public float getQuadSize(float partialTicks) {
        float f = ((float) this.age + partialTicks) / (float) this.lifetime;
        return this.quadSize * (1.0F - f * f * 0.5F);
    }

    @Override
    public int getLightColor(float partialTicks) {
        return 0xF000F0;
    }

    /** 粒子工厂（{@code RegisterParticleProvidersEvent#registerSpriteSet} 用）。 */
    public static class Provider implements ParticleProvider<SimpleParticleType> {

        private final SpriteSet sprites;

        public Provider(SpriteSet sprites) {
            this.sprites = sprites;
        }

        @Override
        public net.minecraft.client.particle.Particle createParticle(SimpleParticleType type, ClientLevel level,
                                                                    double x, double y, double z,
                                                                    double xSpeed, double ySpeed, double zSpeed) {
            return new BlueFlameParticle(level, x, y, z, xSpeed, ySpeed, zSpeed, this.sprites);
        }
    }
}
