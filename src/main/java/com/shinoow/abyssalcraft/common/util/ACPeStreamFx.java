package com.shinoow.abyssalcraft.common.util;

import com.shinoow.abyssalcraft.registry.ACParticles;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;

/**
 * PE 能量流的服务端广播（原作 {@code IInternalMethodHandler#spawnPEStream} +
 * {@code ParticleUtil.spawnParticleLine(posFrom, posTo, 15, 1+particleSetting, ...)}）。
 * <p>
 * 逐点发 {@code abyssalcraft:pe_stream}，速度 {@code dir*0.1, 0.15, dir*0.1}；
 * {@code ServerLevel#sendParticles} 自带 32 格裁剪，对应原作 30 格广播半径。
 * </p>
 */
public final class ACPeStreamFx {

    private ACPeStreamFx() {
    }

    public static void spawn(ServerLevel level, BlockPos from, BlockPos to) {
        Vec3 a = Vec3.atCenterOf(from);
        Vec3 b = Vec3.atCenterOf(to);
        Vec3 dir = b.subtract(a);
        double len = dir.length();
        if (len <= 0.0D) {
            return;
        }
        Vec3 unit = dir.normalize();
        for (double i = 0; i < len * 15.0D; i += 1.0D) {
            double s = i / 15.0D;
            level.sendParticles(ACParticles.PE_STREAM.get(),
                    a.x + unit.x * s, a.y + unit.y * s, a.z + unit.z * s,
                    0, unit.x * 0.1D, 0.15D, unit.z * 0.1D, 1.0D);
        }
    }

    public static void spawn(ServerLevel level, BlockPos from, Vec3 to) {
        spawn(level, Vec3.atCenterOf(from), to);
    }

    public static void spawn(ServerLevel level, Vec3 from, BlockPos to) {
        spawn(level, from, Vec3.atCenterOf(to));
    }

    public static void spawn(ServerLevel level, Vec3 from, Vec3 to) {
        Vec3 dir = to.subtract(from);
        double len = dir.length();
        if (len <= 0.0D) {
            return;
        }
        Vec3 unit = dir.normalize();
        for (double i = 0; i < len * 15.0D; i += 1.0D) {
            double s = i / 15.0D;
            level.sendParticles(ACParticles.PE_STREAM.get(),
                    from.x + unit.x * s, from.y + unit.y * s, from.z + unit.z * s,
                    0, unit.x * 0.1D, 0.15D, unit.z * 0.1D, 1.0D);
        }
    }
}
