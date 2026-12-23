package com.shinoow.abyssalcraft.common.disruptions;

import java.util.List;

import com.shinoow.abyssalcraft.api.energy.disruption.DisruptionEntry;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.projectile.LargeFireball;

/**
 * 火雨（原作 {@code DisruptionFireRain}）：
 * 在操纵器上方 10 格、绕中心 8 个方位各挂一颗大火球，每颗有 1/2 概率真的落下。
 * <p>
 * 原作把方向 {@code (0,-0.5,0)} 归一化后再乘 0.1，等价于 {@code (0,-0.1,0)} 的初速；
 * 爆炸威力取 1（原版大火球默认）。
 */
public class DisruptionFireRain extends DisruptionEntry {

    public DisruptionFireRain() {
        super("fireRain", null);
    }

    @Override
    public void disrupt(ServerLevel level, BlockPos pos, List<ServerPlayer> players) {
        int x = pos.getX();
        int y = pos.getY();
        int z = pos.getZ();

        LargeFireball[] fireballs = {
                fireball(level, x + 2.5, y + 10, z + 2.5),
                fireball(level, x - 2.5, y + 10, z + 2.5),
                fireball(level, x + 2.5, y + 10, z - 2.5),
                fireball(level, x - 2.5, y + 10, z - 2.5),
                fireball(level, x + 2.5, y + 10, z),
                fireball(level, x - 2.5, y + 10, z),
                fireball(level, x, y + 10, z + 2.5),
                fireball(level, x, y + 10, z - 2.5)
        };

        for (LargeFireball fireball : fireballs) {
            if (level.getRandom().nextBoolean()) {
                level.addFreshEntity(fireball);
            }
        }
    }

    /**
     * 造一颗从 (x,y,z) 出发、初速 (0,-0.1,0) 的大火球。
     * <p>
     * 1.21.1 的 {@code LargeFireball} 只有「带 shooter」的构造，而 {@code AbstractHurtingProjectile}
     * 会拿 shooter 的坐标当出生点、并不允许 null——所以这里造一只不加入世界的临时僵尸当锚点，
     * 语义上完全等价于原作「先 setLocationAndAngles 再手动设加速度」。
     */
    private static LargeFireball fireball(ServerLevel level, double x, double y, double z) {
        net.minecraft.world.entity.monster.Zombie anchor =
                new net.minecraft.world.entity.monster.Zombie(net.minecraft.world.entity.EntityType.ZOMBIE, level);
        anchor.setPos(x, y, z);
        LargeFireball fireball = new LargeFireball(level, anchor, new net.minecraft.world.phys.Vec3(0.0D, -0.1D, 0.0D), 1);
        fireball.setPos(x, y, z);
        return fireball;
    }
}
