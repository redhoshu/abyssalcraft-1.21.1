package com.shinoow.abyssalcraft.common.debug;

import com.shinoow.abyssalcraft.AbyssalCraft;
import com.shinoow.abyssalcraft.common.entity.misc.EntityGatekeeperEssence;
import com.shinoow.abyssalcraft.registry.ACEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * 扎哈尔死亡演出自检（{@code -Pjzahardeathprobe=true}）。
 *
 * <p>原作 {@code onDeathUpdate} 共 800 tick：400~800 引力坍缩、790 抹掉 19×19×19 内的地形、
 * 790~800 每 tick 一次巨爆粒子 + 爆炸声、800 消失。这里把 800 tick 全跑完，检查
 * ① Boss 已消失 ② 周围石头被抹掉 ③ 留下守门人精粹。</p>
 */
@EventBusSubscriber(modid = AbyssalCraft.MOD_ID, value = net.neoforged.api.distmarker.Dist.DEDICATED_SERVER)
public final class JzaharDeathProbe {

    private static final boolean ENABLED = Boolean.getBoolean("abyssalcraft.jzahardeathprobe");

    private static int startedTick = -1;
    private static boolean planted;
    private static boolean reported;
    private static ServerLevel level;
    private static Mob boss;
    private static BlockPos center;
    private static int stonesBefore;

    private JzaharDeathProbe() {}

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        if (ENABLED) {
            startedTick = event.getServer().getTickCount();
        }
    }

    @SubscribeEvent
    public static void onTick(ServerTickEvent.Post event) {
        if (!ENABLED || startedTick < 0) {
            return;
        }
        MinecraftServer server = event.getServer();
        int t = server.getTickCount() - startedTick;
        if (t < 60) {
            return;
        }
        if (!planted) {
            planted = true;
            plant(server);
            return;
        }
        // 800 tick 演出 + 余量
        if (!reported && t >= 60 + 820) {
            reported = true;
            verify(server);
            server.halt(false);
        }
    }

    private static void plant(MinecraftServer server) {
        level = server.overworld();
        level.getGameRules().getRule(net.minecraft.world.level.GameRules.RULE_MOBGRIEFING).set(true, server);
        BlockPos spawn = level.getSharedSpawnPos();
        int x = (spawn.getX() >> 4 << 4) + 8;
        int z = (spawn.getZ() >> 4 << 4) + 8;
        int y = level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
        center = new BlockPos(x, y, z);
        // 无玩家在线时出生点区块不保证常驻，区块一卸载实体就不再 tick（800 tick 演出会被切成碎片）。
        // 自检里把这一块强制加载，让演出连贯跑完。
        level.setChunkForced(center.getX() >> 4, center.getZ() >> 4, true);

        boss = ACEntities.JZAHAR.get().create(level);
        if (boss == null) {
            AbyssalCraft.LOGGER.error("[JZDEATH] 扎哈尔生成失败");
            return;
        }
        boss.moveTo(x + 0.5D, y, z + 0.5D, 0.0F, 0.0F);
        boss.setPersistenceRequired();
        level.addFreshEntity(boss);

        // 摆一圈石头当「地形」，用来验证 790 tick 的地形抹除（半径 9 → 对角 12 格内都会被清）
        int placed = 0;
        for (int dx = -6; dx <= 6; dx++) {
            for (int dz = -6; dz <= 6; dz++) {
                for (int dy = 0; dy <= 2; dy++) {
                    BlockPos pos = center.offset(dx, dy, dz);
                    if (Math.abs(dx) < 3 && Math.abs(dz) < 3) {
                        continue; // 中间留给 Boss 本体
                    }
                    if (level.getBlockState(pos).isAir()) {
                        level.setBlock(pos, Blocks.STONE.defaultBlockState(), 2);
                        placed++;
                    }
                }
            }
        }
        stonesBefore = countStones();
        boss.setHealth(0.0F);
        boss.die(level.damageSources().genericKill());
        AbyssalCraft.LOGGER.info("[JZDEATH] 布场 中心={} 石头={} Boss 血量={}（已触发死亡）",
                center, placed, boss.getHealth());
    }

    private static int countStones() {
        int n = 0;
        for (int dx = -6; dx <= 6; dx++) {
            for (int dz = -6; dz <= 6; dz++) {
                for (int dy = 0; dy <= 2; dy++) {
                    if (level.getBlockState(center.offset(dx, dy, dz)).is(Blocks.STONE)) {
                        n++;
                    }
                }
            }
        }
        return n;
    }

    private static void verify(MinecraftServer server) {
        boolean gone = boss == null || boss.isRemoved() || !boss.isAlive();
        int stonesAfter = countStones();
        int essence = level.getEntitiesOfClass(EntityGatekeeperEssence.class,
                new net.minecraft.world.phys.AABB(center).inflate(16.0D)).size();
        int dticks = boss instanceof com.shinoow.abyssalcraft.common.entity.boss.EntityJzahar jz ? jz.deathTicks : -1;
        AbyssalCraft.LOGGER.info("[JZDEATH] Boss 消失={} 石头 {}→{} 守门人精粹={} 演出计数={} removed={} => {}",
                gone, stonesBefore, stonesAfter, essence, dticks, boss != null && boss.isRemoved(),
                gone && stonesAfter < stonesBefore ? "OK" : "BAD");
    }
}
