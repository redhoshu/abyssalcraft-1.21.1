package com.shinoow.abyssalcraft.common.util;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;

/**
 * 双端安全的粒子发射器。
 *
 * <p>1.21 里 {@link Level#addParticle} 在服务端是空实现 —— 服务端调它什么都不会发出去。
 * 移植时照抄原作的 {@code world.spawnParticle(...)} 会全部变成「只有逻辑、没有画面」，
 * 死亡演出、呕吐喷溅、影子烟雾这些特效就凭空消失了。</p>
 *
 * <p>这里统一走 {@link ServerLevel#sendParticles}：服务端发包给附近玩家，客户端直画。</p>
 */
public final class ACParticles {

    private ACParticles() {}

    /** 单颗粒子，{@code vx/vy/vz} 按原版 addParticle 的语义当速度用。 */
    public static void spawn(Level level, ParticleOptions particle, double x, double y, double z,
                             double vx, double vy, double vz) {
        if (level instanceof ServerLevel server) {
            server.sendParticles(particle, x, y, z, 0, vx, vy, vz, 1.0D);
        } else if (level.isClientSide) {
            level.addParticle(particle, x, y, z, vx, vy, vz);
        }
    }

    /** 批量粒子：在 {@code ±dist} 的盒子里随机撒 {@code count} 颗。 */
    public static void burst(Level level, ParticleOptions particle, double x, double y, double z,
                             int count, double dist, double speed) {
        if (level instanceof ServerLevel server) {
            server.sendParticles(particle, x, y, z, count, dist, dist, dist, speed);
        } else if (level.isClientSide) {
            for (int i = 0; i < count; i++) {
                double ox = (level.random.nextDouble() - 0.5D) * 2.0D * dist;
                double oy = (level.random.nextDouble() - 0.5D) * 2.0D * dist;
                double oz = (level.random.nextDouble() - 0.5D) * 2.0D * dist;
                level.addParticle(particle, x + ox, y + oy, z + oz, 0.0D, 0.0D, 0.0D);
            }
        }
    }
}
