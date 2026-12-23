package com.shinoow.abyssalcraft.client;

import com.shinoow.abyssalcraft.api.ritual.RitualParticle;
import com.shinoow.abyssalcraft.common.blockentity.RitualAltarBlockEntity;
import com.shinoow.abyssalcraft.common.blockentity.RitualPedestalBlockEntity;
import com.shinoow.abyssalcraft.registry.ACParticles;
import net.minecraft.client.Minecraft;
import net.minecraft.client.ParticleStatus;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * 仪式基座粒子（1:1 复刻原作 {@code TileEntityRitualPedestal#update/spawnParticles}）。
 * <p>
 * 八种模式全部照抄：GLYPHS / ITEM / ITEM_SMOKE_COMBO / SMOKE / SMOKE_PILLARS /
 * SPRINKLER / PE_STREAM / NONE。任何模式最后都会再补一个蓝火 + 一个普通烟（原作无条件补的）。
 * </p>
 */
public final class RitualPedestalClientFx {

    private RitualPedestalClientFx() {
    }

    public static void tick(Level level, BlockPos pos, RitualPedestalBlockEntity pedestal) {
        BlockPos altarPos = pedestal.getAltarPos();
        boolean performing = altarPos != null
                && level.getBlockEntity(altarPos) instanceof RitualAltarBlockEntity altar
                && altar.isPerformingRitual();
        pedestal.advanceRitualCooldown(performing);
        if (!performing || !(level.getBlockEntity(altarPos) instanceof RitualAltarBlockEntity altar)) {
            return;
        }
        ItemStack display = pedestal.getParticleStack();
        if (display.isEmpty()) {
            return;
        }

        double dx = pos.getX() - altarPos.getX();
        double dz = pos.getZ() - altarPos.getZ();
        double velX = dx == 0 ? 0D : dx < 0 ? 0.5D : -0.5D;
        double velZ = dz == 0 ? 0D : dz < 0 ? 0.5D : -0.5D;

        // 原作 spawnParticles(0.5D, 0.5D, ...)：粒子从基座方块中心偏 0.5 处发出
        double ox = pos.getX() + 0.5D;
        double oy = pos.getY();
        double oz = pos.getZ() + 0.5D;

        RitualParticle mode = altar.getRitualParticle();
        ItemParticleOption itemParticle = new ItemParticleOption(ParticleTypes.ITEM, display);
        int cooldown = pedestal.getRitualCooldown();

        switch (mode) {
            case GLYPHS -> {
                int cx = velX != 0 && velZ != 0 ? 4 : 6;
                int cz = velZ != 0 && velX != 0 ? 4 : 6;
                level.addParticle(ParticleTypes.ENCHANT,
                        altarPos.getX() + 0.5D, altarPos.getY() + 2.05D, altarPos.getZ() + 0.5D,
                        velX * cx, 0.15D, velZ * cz);
                level.addParticle(ParticleTypes.ENCHANT, ox, oy + 2.05D, oz, 0.0D, 0.15D, 0.0D);
            }
            case ITEM -> level.addParticle(itemParticle, ox, oy + 0.95D, oz, velX * 0.2D, 0.15D, velZ * 0.2D);
            case ITEM_SMOKE_COMBO -> {
                if (level.random.nextBoolean()) {
                    level.addParticle(itemParticle, ox, oy + 0.95D, oz, velX * 0.2D, 0.15D, velZ * 0.2D);
                } else {
                    level.addParticle(ParticleTypes.LARGE_SMOKE, ox, oy + 1.05D, oz, velX / 2.0D, 0.0D, velZ / 2.0D);
                }
            }
            case NONE -> {
            }
            case SMOKE -> level.addParticle(ParticleTypes.LARGE_SMOKE, ox, oy + 1.05D, oz, velX / 2.0D, 0.0D, velZ / 2.0D);
            case SMOKE_PILLARS -> level.addParticle(ParticleTypes.LARGE_SMOKE, ox, oy + 1.0D, oz, 0.0D, 0.15D, 0.0D);
            case SPRINKLER -> {
                int t = cooldown;
                while (t > 17) {
                    t -= 17;
                }
                double v1 = 0.0D;
                double v2 = 0.0D;
                if (t % 2 == 0) {
                    v1 = 0.0D;
                    v2 = 0.5D;
                }
                if (t % 4 == 0) {
                    v1 = 0.5D;
                    v2 = 0.5D;
                }
                if (t % 6 == 0) {
                    v1 = 0.5D;
                    v2 = 0.0D;
                }
                if (t % 8 == 0) {
                    v1 = 0.5D;
                    v2 = -0.5D;
                }
                if (t % 10 == 0) {
                    v1 = 0.0D;
                    v2 = -0.5D;
                }
                if (t % 12 == 0) {
                    v1 = -0.5D;
                    v2 = -0.5D;
                }
                if (t % 14 == 0) {
                    v1 = -0.5D;
                    v2 = 0.0D;
                }
                if (t % 16 == 0) {
                    v1 = -0.5D;
                    v2 = 0.5D;
                }
                double v12 = v1 > 0 ? -0.1D : v1 < 0 ? 0.1D : 0.0D;
                double v22 = v2 > 0 ? -0.1D : v2 < 0 ? 0.1D : 0.0D;
                level.addParticle(itemParticle, ox, oy + 1.05D, oz, v1, 0.15D, v2);
                level.addParticle(itemParticle, ox, oy + 1.05D, oz, v1 + v12, 0.15D, v2 + v22);
                level.addParticle(itemParticle, ox, oy + 1.05D, oz, v1 + v12 * 2, 0.15D, v2 + v22 * 2);
            }
            case PE_STREAM -> {
                if (cooldown % 20 == 0) {
                    int increments = 1 + particleSetting();
                    spawnParticleLine(pos, altarPos, 15, increments, level);
                }
            }
            default -> {
            }
        }

        // 原作无条件追加：蓝火 + 普通烟
        level.addParticle(ACParticles.BLUE_FLAME.get(), ox, oy + 1.05D, oz, 0.0D, 0.0D, 0.0D);
        level.addParticle(ParticleTypes.SMOKE, ox, oy + 1.05D, oz, 0.0D, 0.0D, 0.0D);
    }

    /** 对应原作 {@code ParticleUtil.spawnParticleLine(from, to, density, increments, func)}。 */
    private static void spawnParticleLine(BlockPos from, BlockPos to, int density, int increments, Level level) {
        double vx = to.getX() - from.getX();
        double vy = to.getY() - from.getY();
        double vz = to.getZ() - from.getZ();
        double len = Math.sqrt(vx * vx + vy * vy + vz * vz);
        if (len <= 0.0D) {
            return;
        }
        double nx = vx / len;
        double ny = vy / len;
        double nz = vz / len;
        for (double i = 0; i < len * density; i += increments) {
            double step = i / (double) density;
            level.addParticle(ACParticles.PE_STREAM.get(),
                    from.getX() + nx * step + 0.5D,
                    from.getY() + ny * step + 0.5D,
                    from.getZ() + nz * step + 0.5D,
                    nx * 0.1D, 0.15D, nz * 0.1D);
        }
    }

    /** 原作 {@code 1 + gameSettings.particleSetting}（0=全部, 1=减少, 2=最少）。 */
    private static int particleSetting() {
        ParticleStatus status = Minecraft.getInstance().options.particles().get();
        return status.ordinal();
    }
}
