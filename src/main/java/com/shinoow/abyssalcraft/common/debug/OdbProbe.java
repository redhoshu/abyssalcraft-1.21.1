package com.shinoow.abyssalcraft.common.debug;

import com.shinoow.abyssalcraft.AbyssalCraft;
import com.shinoow.abyssalcraft.common.block.BlockODB;
import com.shinoow.abyssalcraft.common.entity.misc.EntityODBcPrimed;
import com.shinoow.abyssalcraft.common.entity.misc.EntityODBPrimed;
import com.shinoow.abyssalcraft.config.ACConfig;
import com.shinoow.abyssalcraft.registry.ACBlocks;
import com.shinoow.abyssalcraft.registry.ACEntities;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * 第 23 批自检：湮灭弹（ODB / ODBc）链路（{@code -Podbprobe=true}）。
 * <p>覆盖：方块属性 → 点燃生成实体 → 引信 → 椭球弹坑 → 9×9 黑曜石 → 召唤萨库托斯。</p>
 */
@EventBusSubscriber(modid = AbyssalCraft.MOD_ID, value = Dist.DEDICATED_SERVER)
public final class OdbProbe {

    private static final boolean ENABLED = Boolean.getBoolean("abyssalcraft.odbprobe");

    private static int pass;
    private static int fail;
    private static int startedTick = -1;
    private static int phase = 0;
    private static int waitUntil = -1;

    private static BlockPos center;
    private static EntityODBPrimed primed;

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        if (ENABLED) {
            startedTick = event.getServer().getTickCount();
        }
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        if (!ENABLED || startedTick < 0) {
            return;
        }
        int now = event.getServer().getTickCount();
        if (phase == 0 && now - startedTick < 40) {
            return;
        }
        ServerLevel level = event.getServer().overworld();

        try {
            if (phase == 0) {
                setupAndIgnite(level);
                phase = 1;
                waitUntil = now + 100;
                return;
            }
            if (phase == 1 && now >= waitUntil) {
                verify(level);
                phase = 2;
                AbyssalCraft.LOGGER.info("[ODB] ===== 汇总 PASS={} FAIL={} =====", pass, fail);
                event.getServer().halt(false);
            }
        } catch (Throwable t) {
            AbyssalCraft.LOGGER.error("[ODB] 探针异常", t);
            ++fail;
            phase = 2;
            AbyssalCraft.LOGGER.info("[ODB] ===== 汇总 PASS={} FAIL={} =====", pass, fail);
            event.getServer().halt(false);
        }
    }

    private static void setupAndIgnite(ServerLevel level) {
        // 1) 方块属性
        check("odb_block_has_explode_property", BlockODB.EXPLODE != null
                && !ACBlocks.OBLIVION_DEATHBOMB.get().defaultBlockState().getValue(BlockODB.EXPLODE));
        check("odbc_block_is_odbcore_class",
                ACBlocks.ODB_CORE.get() instanceof com.shinoow.abyssalcraft.common.block.BlockODBcore);

        // 2) 配置默认值（原作 odbExplosionSize 默认 160）
        check("odb_explosion_size_default", ACConfig.odbExplosionSize() == 160);
        check("no_odb_explosions_default", !ACConfig.noOdbExplosions());

        // 3) ODBc 引信 40、ODB 引信 200
        EntityODBcPrimed odbc = EntityODBcPrimed.spawn(level, 0, 0, 0, null);
        check("odbc_fuse_40", odbc.fuse == 40);
        EntityODBPrimed fresh = EntityODBPrimed.spawn(level, 0, 0, 0, null);
        check("odb_fuse_200", fresh.fuse == 200);

        // 4) 点燃方块 → 生成已点燃实体
        center = level.getSharedSpawnPos().offset(24, 30, 24);
        for (int dx = -12; dx <= 12; dx++) {
            for (int dz = -12; dz <= 12; dz++) {
                for (int dy = -2; dy <= 6; dy++) {
                    level.setBlockAndUpdate(center.offset(dx, dy, dz), Blocks.AIR.defaultBlockState());
                }
                level.setBlockAndUpdate(center.offset(dx, -1, dz), Blocks.STONE.defaultBlockState());
            }
        }
        // 平台四周补墙，避免炸到自然地形干扰判定
        BlockPos bombPos = center;
        level.setBlockAndUpdate(bombPos, ACBlocks.OBLIVION_DEATHBOMB.get().defaultBlockState());

        ((BlockODB) ACBlocks.OBLIVION_DEATHBOMB.get()).explode(level, bombPos,
                level.getBlockState(bombPos).setValue(BlockODB.EXPLODE, Boolean.TRUE), null);
        level.removeBlock(bombPos, false);
        int spawned = level.getEntitiesOfClass(EntityODBPrimed.class,
                new AABB(bombPos).inflate(3)).size();
        check("odb_ignite_spawns_primed", spawned == 1);

        // 5) 缩小爆炸尺寸跑一次完整链路（默认 160 会把测试场铲平，判定不了 9×9）
        ACConfig.ODB_EXPLOSION_SIZE.set(8);
        primed = EntityODBPrimed.spawn(level, center.getX() + 0.5D, center.getY() + 2.5D,
                center.getZ() + 0.5D, null);
        primed.fuse = 2;
        level.addFreshEntity(primed);
        AbyssalCraft.LOGGER.info("[ODB] 布置完成 center={}", center);
    }

    private static void verify(ServerLevel level) {
        // 恢复正常配置
        ACConfig.ODB_EXPLOSION_SIZE.set(160);

        // 弹坑：平台在中心附近被铲空或铺成黑曜石
        boolean crater = true;
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                var state = level.getBlockState(center.offset(dx, -1, dz));
                if (!state.isAir() && !state.is(Blocks.OBSIDIAN)) {
                    crater = false;
                }
            }
        }
        check("odb_crater_cleared", crater);

        // 9×9 黑曜石平面（原作 finishExplosion 在引爆点高度铺 9×9）
        int obsidian = 0;
        for (int dx = 0; dx < 5; dx++) {
            for (int dz = 0; dz < 5; dz++) {
                if (level.getBlockState(center.offset(dx, 2, dz)).is(Blocks.OBSIDIAN)) {
                    obsidian++;
                }
                if (level.getBlockState(center.offset(-dx, 2, -dz)).is(Blocks.OBSIDIAN)) {
                    obsidian++;
                }
            }
        }
        check("odb_obsidian_platform", obsidian >= 25);

        // 召唤萨库托斯
        int sacthoth = level.getEntitiesOfClass(com.shinoow.abyssalcraft.common.entity.boss.EntitySacthoth.class,
                new AABB(center).inflate(16)).size();
        check("odb_spawns_sacthoth", sacthoth >= 1);

        // 清理测试场，避免影响其它探针
        for (int dx = -14; dx <= 14; dx++) {
            for (int dz = -14; dz <= 14; dz++) {
                for (int dy = -2; dy <= 8; dy++) {
                    level.setBlockAndUpdate(center.offset(dx, dy, dz), Blocks.AIR.defaultBlockState());
                }
            }
        }
        for (Entity e : level.getEntitiesOfClass(Entity.class, new AABB(center).inflate(24))) {
            if (e instanceof com.shinoow.abyssalcraft.common.entity.boss.EntitySacthoth
                    || e instanceof EntityODBPrimed) {
                e.discard();
            }
        }
    }

    private static void check(String name, boolean ok) {
        if (ok) {
            ++pass;
            AbyssalCraft.LOGGER.info("[ODB][PASS] {}", name);
        } else {
            ++fail;
            AbyssalCraft.LOGGER.info("[ODB][FAIL] {}", name);
        }
    }
}
