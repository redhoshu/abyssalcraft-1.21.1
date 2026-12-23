package com.shinoow.abyssalcraft.common.debug;

import com.shinoow.abyssalcraft.AbyssalCraft;
import com.shinoow.abyssalcraft.common.effect.DreadPlagueLogic;
import com.shinoow.abyssalcraft.common.entity.dread.EntityDreadling;
import com.shinoow.abyssalcraft.registry.ACEffects;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

/**
 * 第 30 批自检（{@code -Pplagueprobe=true}）：恐惧瘟疫全行为
 * —— 活体传播 / 群系扩散 / 跳伤节奏 / 死亡变身 四项。
 */
@EventBusSubscriber(modid = AbyssalCraft.MOD_ID, value = Dist.DEDICATED_SERVER)
public final class PlagueProbe {

    private static final boolean ENABLED = Boolean.getBoolean("abyssalcraft.plagueprobe");

    private static int pass;
    private static int fail;

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        if (!ENABLED) {
            return;
        }
        ServerLevel level = event.getServer().overworld();
        BlockPos base = new BlockPos(0, 120, 0);

        // 0. 前提：默认配置下扩散是开的
        check("config_no_dreadlands_spread=false", !com.shinoow.abyssalcraft.config.ACConfig.noDreadlandsSpread());

        // 1. 活体传播
        Zombie source = spawnZombie(level, base);
        Zombie neighbor = spawnZombie(level, base.offset(1, 0, 0));
        source.addEffect(new MobEffectInstance(ACEffects.DREAD_PLAGUE, 1200, 1));
        for (int i = 0; i < 200 && !neighbor.hasEffect(ACEffects.DREAD_PLAGUE); i++) {
            // 每次重挂效果/回满血：传播本身每 tick 还会造成 1 点伤害，别让载体先被打死干扰判定
            if (!source.hasEffect(ACEffects.DREAD_PLAGUE)) {
                source.addEffect(new MobEffectInstance(ACEffects.DREAD_PLAGUE, 1200, 1));
            }
            source.setHealth(source.getMaxHealth());
            source.tickCount = 100;
            DreadPlagueLogic.tick(source, 1);
        }
        check("spread_to_neighbor", neighbor.hasEffect(ACEffects.DREAD_PLAGUE));
        check("spread_no_self_duplicate", source.hasEffect(ACEffects.DREAD_PLAGUE));

        // 2. 群系扩散：等级 1 + 100 tick 倍数 → 3×3 变成 dreadlands
        BlockPos probe = base.offset(8, 0, 8);
        Zombie spreader = spawnZombie(level, probe);
        spreader.addEffect(new MobEffectInstance(ACEffects.DREAD_PLAGUE, 1200, 1));
        boolean beforeIsDreadlands = isDreadlands(level, probe);
        int before = countDreadlands(level, probe);
        spreader.tickCount = 100;
        DreadPlagueLogic.tick(spreader, 1);
        int after = countDreadlands(level, probe);
        check("biome_spread_before_not_dreadlands(" + beforeIsDreadlands + ")", !beforeIsDreadlands);
        check("biome_spread_9_columns(" + before + "->" + after + ")", after >= 9 && after > before);
        check("biome_spread_center", isDreadlands(level, probe));

        // 3. 跳伤节奏：(tickCount % 25) >> amp == 0
        Zombie hurtZombie = spawnZombie(level, base.offset(-8, 0, 0));
        hurtZombie.addEffect(new MobEffectInstance(ACEffects.DREAD_PLAGUE, 1200, 0));
        float hp0 = hurtZombie.getHealth();
        hurtZombie.tickCount = 25; // 25 % 25 = 0 → 命中
        DreadPlagueLogic.tick(hurtZombie, 0);
        check("damage_on_hit_tick(" + hp0 + "->" + hurtZombie.getHealth() + ")",
                hurtZombie.getHealth() < hp0);
        float hp1 = hurtZombie.getHealth();
        hurtZombie.tickCount = 12; // 12 >> 0 != 0 → 不命中
        DreadPlagueLogic.tick(hurtZombie, 0);
        check("no_damage_off_tick", Math.abs(hurtZombie.getHealth() - hp1) < 0.001F);

        // 4. 死亡变身：带瘟疫的僵尸死掉 → 恐惧仆从
        boolean converted = false;
        for (int i = 0; i < 20 && !converted; i++) {
            BlockPos deathPos = base.offset(20 + i, 0, 20);
            Zombie victim = spawnZombie(level, deathPos);
            victim.addEffect(new MobEffectInstance(ACEffects.DREAD_PLAGUE, 1200, 0));
            victim.hurt(level.damageSources().genericKill(), 1000.0F);
            victim.tickCount = 1;
            victim.deathTime = 0;
            DreadPlagueLogic.tick(victim, 0);
            converted = !level.getEntitiesOfClass(EntityDreadling.class,
                    new AABB(deathPos).inflate(4.0D)).isEmpty();
        }
        check("death_converts_to_dreadling", converted);

        log("===== 汇总 PASS=" + pass + " FAIL=" + fail + " =====");
        event.getServer().halt(false);
    }

    private static Zombie spawnZombie(ServerLevel level, BlockPos pos) {
        Zombie zombie = EntityType.ZOMBIE.create(level);
        zombie.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, 0.0F, 0.0F);
        level.addFreshEntity(zombie);
        return zombie;
    }

    private static boolean isDreadlands(Level level, BlockPos pos) {
        return level.getBiome(pos).unwrapKey()
                .map(key -> key.location().equals(ResourceLocation.fromNamespaceAndPath("abyssalcraft", "dreadlands")))
                .orElse(false);
    }

    private static int countDreadlands(Level level, BlockPos center) {
        int n = 0;
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (isDreadlands(level, center.offset(dx, 0, dz))) {
                    n++;
                }
            }
        }
        return n;
    }

    private static void check(String name, boolean ok) {
        if (ok) {
            pass++;
            log("[PASS] " + name);
        } else {
            fail++;
            log("[FAIL] " + name);
        }
    }

    private static void log(String msg) {
        AbyssalCraft.LOGGER.info("[PLAGUE] {}", msg);
    }

    private PlagueProbe() {}

    @SuppressWarnings("unused")
    private static void keepImport(LivingEntity entity) {
        // 保留 LivingEntity 导入，便于后续扩展探针
    }
}
