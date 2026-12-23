package com.shinoow.abyssalcraft.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.particles.SimpleParticleType;

/**
 * 能量流粒子（原作 {@code client/particles/PEStreamParticleFX}）。
 * <ul>
 *   <li>寿命 20 tick，尺寸 0.75 倍，初速压到 1/10，每 tick 再乘 0.65；</li>
 *   <li>1/4 概率“跳帧”（原作 {@code particleAge--}）；</li>
 *   <li>贴图按年龄从第 8 帧往第 1 帧走（{@code 7 - age*8/maxAge}）；</li>
 *   <li>颜色在 {@code 65,63,170 / 41,89,48 / 39,80,135 / 3,122,120} 里随机，并随寿命淡出、增亮。</li>
 * </ul>
 */
public class PEStreamParticle extends TextureSheetParticle {

    /** 原作 {@code ClientProxy#particleCount}：只统计能量流粒子的存活数，上限 10000。 */
    private static final java.util.concurrent.atomic.AtomicInteger LIVE =
            new java.util.concurrent.atomic.AtomicInteger();

    /** 上限（原作 {@code getParticleCount() < 10000}）。 */
    public static final int MAX_LIVE = 10000;

    /** 玩家进入世界时清零（原作 {@code onEntityJoin} 里对本地玩家 resetParticleCount）。 */
    public static void resetLiveCount() {
        LIVE.set(0);
    }

    public static int liveCount() {
        return LIVE.get();
    }

    private static final int[][] COLORS = {
            {65, 63, 170}, {41, 89, 48}, {39, 80, 135}, {3, 122, 120}
    };

    private final SpriteSet sprites;
    private final float baseRed;
    private final float baseGreen;
    private final float baseBlue;
    private final float baseSize;

    protected PEStreamParticle(ClientLevel level, double x, double y, double z,
                               double xSpeed, double ySpeed, double zSpeed, SpriteSet sprites, int[] rgb) {
        super(level, x, y, z, 0.0D, 0.0D, 0.0D);
        this.sprites = sprites;
        this.baseRed = rgb[0] / 255.0F;
        this.baseGreen = rgb[1] / 255.0F;
        this.baseBlue = rgb[2] / 255.0F;
        this.lifetime = 20;
        this.quadSize *= 0.75F;
        this.baseSize = this.quadSize;
        this.xd = xSpeed * 0.1D;
        this.yd = ySpeed * 0.1D;
        this.zd = zSpeed * 0.1D;
        this.setColor(this.baseRed, this.baseGreen, this.baseBlue);
        this.pickSpriteFrame(0);
        LIVE.incrementAndGet();
    }

    @Override
    public void remove() {
        if (!this.removed) {
            LIVE.decrementAndGet();
        }
        super.remove();
    }

    private void pickSpriteFrame(int index) {
        this.setSprite(this.sprites.get(Math.max(0, Math.min(7, index)), 8));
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
        this.xd *= 0.65D;
        this.yd *= 0.65D;
        this.zd *= 0.65D;
        this.move(this.xd, this.yd, this.zd);
        if (this.random.nextInt(4) == 0 && this.age > 1) {
            this.age--;
        }
        this.pickSpriteFrame(7 - this.age * 8 / this.lifetime);

        float lifeCoeff = (float) (this.lifetime - this.age) / (float) this.lifetime;
        this.setColor(Math.min(1.0F, this.baseRed * (1.5F - lifeCoeff)),
                Math.min(1.0F, this.baseGreen * (1.5F - lifeCoeff)),
                Math.min(1.0F, this.baseBlue * (1.5F - lifeCoeff)));
        this.alpha = lifeCoeff;
        this.quadSize = this.baseSize * Math.max(0.0F, Math.min(1.0F, (float) this.age / (float) this.lifetime));
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }

    public static class Provider implements ParticleProvider<SimpleParticleType> {

        private final SpriteSet sprites;

        public Provider(SpriteSet sprites) {
            this.sprites = sprites;
        }

        @Override
        public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z,
                                       double xSpeed, double ySpeed, double zSpeed) {
            // 原作 spawnParticle 前先判 getParticleCount() < 10000，超了就这一个点不发
            if (LIVE.get() >= MAX_LIVE) {
                return null;
            }
            int[] rgb = COLORS[level.random.nextInt(COLORS.length)];
            return new PEStreamParticle(level, x, y, z, xSpeed, ySpeed, zSpeed, this.sprites, rgb);
        }
    }
}
