package com.shinoow.abyssalcraft.common.entity;

import com.shinoow.abyssalcraft.config.ACConfig;
import com.shinoow.abyssalcraft.registry.ACEntities;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;

/**
 * 硬核模式属性双值（原作 1.12.2 {@code applyEntityAttributes()} 里 {@code ACConfig.hardcoreMode ? 高 : 低}）。
 * <p>
 * 为什么不在 {@code createAttributes()} 里直接写三目运算：1.21.1 的属性供应商是在
 * <b>mod 构造阶段</b>注册的，那时 NeoForge 配置文件还没加载，{@code ACConfig.hardcore()} 永远读到默认 false，
 * 结果就是「开了硬核血量也不变」（实测：小龙 30 而非 60、扎哈尔 500 而非 1000）。
 * 所以这里改成<b>每个实体实例创建时</b>再按当时的配置写一次 baseValue，
 * 值表与原作 1.12.2 的双值一一对应。
 */
public final class ACHardcoreStats {

    private static final float UNCHANGED = -1.0F;

    private ACHardcoreStats() {}

    /** 在实体构造器末尾调用；非硬核模式直接跳过。 */
    public static void apply(Mob mob) {
        if (!ACConfig.hardcore()) {
            return;
        }
        var type = mob.getType();
        float hp = UNCHANGED;
        float atk = UNCHANGED;
        float range = UNCHANGED;

        // ---- 深渊僵尸系
        if (type == ACEntities.ABYSSAL_ZOMBIE.get()) {
            hp = 50.0F; atk = 12.0F;
        } else if (type == ACEntities.ANTI_ABYSSAL_ZOMBIE.get()) {
            hp = 80.0F; atk = 12.0F;
        // ---- 反物质（Anti）怪
        } else if (type == ACEntities.ANTI_CREEPER.get()) {
            hp = 60.0F;
        } else if (type == ACEntities.ANTI_GHOUL.get()) {
            hp = 90.0F; atk = 10.0F;
        } else if (type == ACEntities.ANTI_PLAYER.get()) {
            hp = 60.0F; atk = 4.0F;
        } else if (type == ACEntities.ANTI_SKELETON.get()) {
            hp = 60.0F;
        } else if (type == ACEntities.ANTI_SPIDER.get()) {
            hp = 48.0F;
        } else if (type == ACEntities.ANTI_ZOMBIE.get()) {
            atk = 6.0F;
            // 原作 EntityAntiZombie 的 FOLLOW_RANGE 是硬核三目（30 → 60），不是固定值
            range = 60.0F;
        // ---- 修格斯
        } else if (type == ACEntities.SHOGGOTH.get()) {
            hp = 100.0F; atk = 16.0F;
        } else if (type == ACEntities.GREATER_SHOGGOTH.get()) {
            hp = 200.0F; atk = 20.0F;
        } else if (type == ACEntities.LESSER_SHOGGOTH.get()) {
            hp = 50.0F; atk = 12.0F;
        } else if (type == ACEntities.SHUB_OFFSPRING.get()) {
            hp = 80.0F; atk = 8.0F;
        // ---- 恐惧之地
        } else if (type == ACEntities.DREADGUARD.get()) {
            hp = 120.0F; atk = 20.0F;
        } else if (type == ACEntities.DREADLING.get()) {
            hp = 60.0F; atk = 12.0F;
        } else if (type == ACEntities.DREAD_SPAWN.get()) {
            hp = 40.0F; atk = 12.0F;
        } else if (type == ACEntities.GREATER_DREAD_SPAWN.get()) {
            hp = 100.0F; atk = 24.0F;
        } else if (type == ACEntities.LESSER_DREADBEAST.get()) {
            hp = 200.0F; atk = 36.0F;
        // ---- 食尸鬼
        } else if (type == ACEntities.GHOUL.get()) {
            hp = 60.0F; atk = 10.0F;
        } else if (type == ACEntities.DEPTHS_GHOUL.get()) {
            hp = 70.0F; atk = 12.0F;
        } else if (type == ACEntities.DREADED_GHOUL.get()) {
            hp = 70.0F; atk = 12.0F;
        } else if (type == ACEntities.OMOTHOL_GHOUL.get()) {
            hp = 120.0F; atk = 30.0F;
        } else if (type == ACEntities.SHADOW_GHOUL.get()) {
            hp = 70.0F; atk = 12.0F;
        // ---- 暗影
        } else if (type == ACEntities.SHADOW_BEAST.get()) {
            hp = 120.0F; atk = 20.0F;
        } else if (type == ACEntities.SHADOW_CREATURE.get()) {
            hp = 40.0F; atk = 12.0F;
        } else if (type == ACEntities.SHADOW_MONSTER.get()) {
            hp = 80.0F; atk = 16.0F;
        // ---- 其他
        } else if (type == ACEntities.REMNANT.get()) {
            hp = 100.0F; atk = 20.0F;
        } else if (type == ACEntities.SKELETON_GOLIATH.get()) {
            hp = 120.0F; atk = 20.0F;
        } else if (type == ACEntities.GATEKEEPER_MINION.get()) {
            hp = 200.0F; atk = 36.0F;
        // ---- Boss
        } else if (type == ACEntities.CHAGAROTH.get()) {
            hp = 2000.0F; atk = 30.0F;
        } else if (type == ACEntities.CHAGAROTH_FIST.get()) {
            hp = 80.0F; atk = 15.0F;
        } else if (type == ACEntities.CHAGAROTH_SPAWN.get()) {
            hp = 60.0F; atk = 16.0F;
        } else if (type == ACEntities.DRAGON_BOSS.get()) {
            hp = 800.0F;
        } else if (type == ACEntities.JZAHAR.get()) {
            hp = 1000.0F; atk = 60.0F;
        } else if (type == ACEntities.SACTHOTH.get()) {
            hp = 600.0F; atk = 30.0F;
        } else if (type == ACEntities.DRAGON_MINION.get()) {
            hp = 60.0F;
        // ---- 恶魔 / 邪恶动物（原作硬核才把攻击抬到 4 点）
        } else if (type == ACEntities.DEMON_CHICKEN.get() || type == ACEntities.EVIL_CHICKEN.get()) {
            hp = 20.0F; atk = 4.0F;
        } else if (type == ACEntities.DEMON_COW.get() || type == ACEntities.EVIL_COW.get()) {
            hp = 30.0F; atk = 4.0F;
        } else if (type == ACEntities.DEMON_PIG.get() || type == ACEntities.EVIL_PIG.get()) {
            hp = 30.0F; atk = 4.0F;
        } else if (type == ACEntities.DEMON_SHEEP.get() || type == ACEntities.EVIL_SHEEP.get()) {
            hp = 24.0F; atk = 4.0F;
        }

        if (hp != UNCHANGED) {
            AttributeInstance maxHealth = mob.getAttribute(Attributes.MAX_HEALTH);
            if (maxHealth != null) {
                maxHealth.setBaseValue(hp);
                // LivingEntity 的构造器在建图时已经按旧上限填过血量，这里要同步补满
                mob.setHealth(mob.getMaxHealth());
            }
        }
        if (atk != UNCHANGED) {
            AttributeInstance attack = mob.getAttribute(Attributes.ATTACK_DAMAGE);
            if (attack != null) {
                attack.setBaseValue(atk);
            }
        }
        if (range != UNCHANGED) {
            AttributeInstance follow = mob.getAttribute(Attributes.FOLLOW_RANGE);
            if (follow != null) {
                follow.setBaseValue(range);
            }
        }
    }
}
