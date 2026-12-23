package com.shinoow.abyssalcraft.common.debug;

import com.shinoow.abyssalcraft.AbyssalCraft;
import com.shinoow.abyssalcraft.config.ACConfig;
import com.shinoow.abyssalcraft.registry.ACEntities;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * 第 19 批自检：爆炸配置接线 + 邪恶动物死亡变恶魔动物（{@code -Pconfigprobe=true}）。
 *
 * <p>原作两条规则：
 * 1. 反物质生物撞上正物质同类 → 固定 5 的小爆，若开 {@code nuclearAntimatterExplosions} 再按
 *    {@code antimatterExplosionSize}（默认 80）补一发核爆。
 * 2. 邪恶动物被打死 → 除非凶手是修格斯，否则当场变成对应恶魔动物（{@code demonAnimalsSpawnOnDeath}）。
 */
@EventBusSubscriber(modid = AbyssalCraft.MOD_ID, value = Dist.DEDICATED_SERVER)
public final class ConfigWiringProbe {

    private static final boolean ENABLED = Boolean.getBoolean("abyssalcraft.configprobe");

    private static int pass;
    private static int fail;
    private static int startedTick = -1;

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        if (!ENABLED) {
            return;
        }
        startedTick = event.getServer().getTickCount();
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        if (!ENABLED || startedTick < 0) {
            return;
        }
        if (event.getServer().getTickCount() - startedTick < 40) {
            return;
        }
        startedTick = -1;
        ServerLevel level = event.getServer().overworld();
        try {
            checkConfigDefaults();
            checkDeathSpawn(level);
        } catch (Throwable t) {
            AbyssalCraft.LOGGER.error("[CONFIG] 探针异常", t);
            ++fail;
        }
        AbyssalCraft.LOGGER.info("[CONFIG] ===== 汇总 PASS={} FAIL={} =====", pass, fail);
        event.getServer().halt(false);
    }

    private static void checkConfigDefaults() {
        check("antimatter_size_default", ACConfig.antimatterExplosionSize() == 80,
                "反物质核爆规模默认 80（原作 antimatterExplosionSize）");
        check("nuclear_default_off", !ACConfig.nuclearAntimatterExplosions(),
                "核爆默认关闭（原作默认 false）");
        check("death_spawn_default_on", ACConfig.demonAnimalsSpawnOnDeath(),
                "死亡变恶魔动物默认开启（原作默认 true）");
    }

    private static void checkDeathSpawn(ServerLevel level) {
        FakePlayer killer = FakePlayerFactory.getMinecraft(level);
        BlockPos base = level.getSharedSpawnPos().offset(8, 2, 8);

        int before = countDemons(level, base);
        var evil = ACEntities.EVIL_PIG.get().create(level);
        if (evil == null) {
            check("evil_pig_created", false, "邪恶猪没生成");
            return;
        }
        level.getChunk(base.getX() >> 4, base.getZ() >> 4);
        evil.moveTo(base.getX() + 0.5D, base.getY(), base.getZ() + 0.5D, 0.0F, 0.0F);
        level.addFreshEntity(evil);
        evil.hurt(level.damageSources().playerAttack(killer), 1000.0F);
        int after = countDemons(level, base);
        check("death_spawn", after > before && evil.isRemoved(),
                "邪恶猪被打死后变成恶魔猪（前后 " + before + " → " + after + "）");

        ACConfig.DEMON_ANIMALS_SPAWN_ON_DEATH.set(false);
        BlockPos base2 = level.getSharedSpawnPos().offset(24, 2, 8);
        int before2 = countDemons(level, base2);
        var evil2 = ACEntities.EVIL_COW.get().create(level);
        if (evil2 != null) {
            level.getChunk(base2.getX() >> 4, base2.getZ() >> 4);
            evil2.moveTo(base2.getX() + 0.5D, base2.getY(), base2.getZ() + 0.5D, 0.0F, 0.0F);
            level.addFreshEntity(evil2);
            evil2.hurt(level.damageSources().playerAttack(killer), 1000.0F);
        }
        int after2 = countDemons(level, base2);
        check("death_spawn_off", after2 == before2,
                "关掉配置后不再变恶魔动物（前后 " + before2 + " → " + after2 + "）");
        ACConfig.DEMON_ANIMALS_SPAWN_ON_DEATH.set(true);
    }

    private static int countDemons(ServerLevel level, BlockPos base) {
        return level.getEntitiesOfClass(com.shinoow.abyssalcraft.common.entity.demon.EntityDemonAnimal.class,
                new net.minecraft.world.phys.AABB(base).inflate(16.0D)).size();
    }

    private static void check(String name, boolean condition, String note) {
        if (condition) {
            ++pass;
            AbyssalCraft.LOGGER.info("[CONFIG][PASS] {} - {}", name, note);
        } else {
            ++fail;
            AbyssalCraft.LOGGER.error("[CONFIG][FAIL] {} - {}", name, note);
        }
    }
}
