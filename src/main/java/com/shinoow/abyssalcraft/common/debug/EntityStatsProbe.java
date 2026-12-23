package com.shinoow.abyssalcraft.common.debug;

import com.shinoow.abyssalcraft.AbyssalCraft;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.DefaultAttributes;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

/**
 * 实体属性逐表核对（{@code -Pentstatprobe=true}）。
 *
 * <p>把本仓每个实体的运行时属性（最大生命 / 攻击力 / 移动速度 / 跟随距离 / 护甲）与
 * 原作 1.12.2 {@code applyEntityAttributes()} 里的 {@code setBaseValue} 数值逐条对照，
 * 顺带打印 {@code EntityType#sized} 的碰撞箱尺寸，方便一眼看出体型是否搬错。
 * 期望值 0 表示原作没显式设置（继承父类），不做判定。</p>
 */
@EventBusSubscriber(modid = AbyssalCraft.MOD_ID, value = net.neoforged.api.distmarker.Dist.DEDICATED_SERVER)
public final class EntityStatsProbe {

    private static final boolean ENABLED = Boolean.getBoolean("abyssalcraft.entstatprobe");
    private static boolean done;

    /** id -> {hp, atk, spd, range, armor}；0 = 原作未设置，不判定。 */
    private static final Map<String, double[]> EXPECT = new LinkedHashMap<>();

    static {
        // 食尸鬼系（EntityGhoulBase 0.9x1.7 + 子类数值）
        put("ghoul", 30, 5, 0.23, 42, 0);
        put("depths_ghoul", 35, 6, 0, 0, 0);
        put("dreaded_ghoul", 35, 6, 0, 0, 0);
        put("omothol_ghoul", 60, 15, 0, 64, 0);
        put("shadow_ghoul", 35, 6, 0, 0, 0);
        put("abyssal_zombie", 25, 6, 0.23000000417232513, 42, 0);
        // 反物质
        put("anti_ghoul", 45, 5, 0, 0, 0);
        put("anti_zombie", 0, 3, 0.23000000417232513, 30, 0);
        put("anti_abyssal_zombie", 50, 6, 0.23000000417232513, 42, 0);
        put("anti_skeleton", 30, 0, 0.25, 0, 0);
        put("anti_cow", 20, 0, 0.20000000298023224, 0, 0);
        put("anti_pig", 20, 0, 0.25, 0, 0);
        put("anti_chicken", 8, 0, 0.25, 0, 0);
        put("anti_bat", 12, 0, 0, 0, 0);
        put("anti_spider", 24, 0, 0.30000001192092896, 0, 0);
        put("anti_creeper", 30, 0, 0.25, 0, 0);
        put("anti_player", 30, 4, 0, 0, 0);
        // 恶魔家畜
        put("demon_cow", 15, 4, 0, 0, 0);
        put("demon_pig", 15, 4, 0, 0, 0);
        put("demon_chicken", 10, 4, 0, 0, 0);
        put("demon_sheep", 12, 4, 0, 0, 0);
        put("evil_cow", 15, 4, 0, 0, 0);
        put("evil_pig", 15, 4, 0, 0, 0);
        put("evil_chicken", 10, 4, 0, 0, 0);
        put("evil_sheep", 12, 4, 0, 0, 0);
        // 暗影
        put("shadow_creature", 0, 6, 0, 0, 0);
        put("shadow_monster", 40, 8, 0, 42, 0);
        put("shadow_beast", 60, 10, 0, 42, 0);
        put("shub_offspring", 40, 4, 0, 0, 0);
        put("skeleton_goliath", 60, 10, 0.23000000417232513, 42, 0);
        // 恐惧之地
        put("dreadling", 30, 6, 0, 0, 0);
        put("dread_spawn", 0, 6, 0.3, 0, 0);
        put("greater_dread_spawn", 50, 12, 0.4, 42, 0);
        put("lesser_dreadbeast", 100, 18, 0.35, 42, 0);
        put("dreadguard", 60, 10, 0.23000000417232513, 42, 20);
        // 修格斯
        put("shoggoth", 50, 8, 0, 0, 0);
        put("lesser_shoggoth", 25, 6, 0, 0, 0);
        put("greater_shoggoth", 100, 10, 0, 0, 0);
        put("coralium_squid", 10, 0, 0, 0, 0);
        // 奥穆索 / Boss
        put("gatekeeper_minion", 100, 18, 0, 64, 0);
        put("dragon_minion", 30, 0, 0, 0, 0);
        put("remnant", 50, 10, 0, 64, 0);
        put("chagaroth", 1000, 15, 0, 0, 0);
        put("chagaroth_fist", 40, 7.5, 0.23000000417232513, 0, 0);
        put("chagaroth_spawn", 30, 8, 0.45, 0, 0);
        put("jzahar", 500, 30, 0, 80, 10);
        put("sacthoth", 300, 15, 0.799, 160, 0);
        put("dragon_boss", 400, 0, 0, 0, 0);
    }

    private static void put(String id, double hp, double atk, double spd, double range, double armor) {
        EXPECT.put(id, new double[]{hp, atk, spd, range, armor});
    }

    private EntityStatsProbe() {}

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        if (!ENABLED || done) {
            return;
        }
        done = true;
        run();
    }

    private static void run() {
        int pass = 0;
        int diff = 0;
        int unknown = 0;
        for (EntityType<?> type : BuiltInRegistries.ENTITY_TYPE) {
            ResourceLocation id = BuiltInRegistries.ENTITY_TYPE.getKey(type);
            if (!AbyssalCraft.MOD_ID.equals(id.getNamespace())) {
                continue;
            }
            if (!DefaultAttributes.hasSupplier(type)) {
                continue;
            }
            AttributeSupplier supplier = DefaultAttributes.getSupplier((EntityType<? extends LivingEntity>) type);
            AttributeMap map = new AttributeMap(supplier);
            double hp = map.getValue(Attributes.MAX_HEALTH);
            double atk = map.hasAttribute(Attributes.ATTACK_DAMAGE) ? map.getValue(Attributes.ATTACK_DAMAGE) : 0.0D;
            double spd = map.hasAttribute(Attributes.MOVEMENT_SPEED) ? map.getValue(Attributes.MOVEMENT_SPEED) : 0.0D;
            double range = map.hasAttribute(Attributes.FOLLOW_RANGE) ? map.getValue(Attributes.FOLLOW_RANGE) : 0.0D;
            double armor = map.hasAttribute(Attributes.ARMOR) ? map.getValue(Attributes.ARMOR) : 0.0D;
            String size = type.getWidth() + "x" + type.getHeight();

            double[] exp = EXPECT.get(id.getPath());
            if (exp == null) {
                unknown++;
                AbyssalCraft.LOGGER.info("[ENTSTAT] {} 体型={} 血量={} 攻击={} 速度={} 跟随={} 护甲={} => 未登记期望",
                        id.getPath(), size, hp, atk, spd, range, armor);
                continue;
            }
            StringBuilder bad = new StringBuilder();
            if (exp[0] > 0 && Math.abs(hp - exp[0]) > 0.01D) {
                bad.append(" 血量 ").append(hp).append("≠").append(exp[0]);
            }
            if (exp[1] > 0 && Math.abs(atk - exp[1]) > 0.01D) {
                bad.append(" 攻击 ").append(atk).append("≠").append(exp[1]);
            }
            if (exp[2] > 0 && Math.abs(spd - exp[2]) > 0.001D) {
                bad.append(" 速度 ").append(spd).append("≠").append(exp[2]);
            }
            if (exp[3] > 0 && Math.abs(range - exp[3]) > 0.01D) {
                bad.append(" 跟随 ").append(range).append("≠").append(exp[3]);
            }
            if (exp[4] > 0 && Math.abs(armor - exp[4]) > 0.01D) {
                bad.append(" 护甲 ").append(armor).append("≠").append(exp[4]);
            }
            if (bad.length() == 0) {
                pass++;
                AbyssalCraft.LOGGER.info("[ENTSTAT] {} 体型={} 血量={} 攻击={} 速度={} 跟随={} 护甲={} => OK",
                        id.getPath(), size, hp, atk, spd, range, armor);
            } else {
                diff++;
                AbyssalCraft.LOGGER.info("[ENTSTAT] {} 体型={} 血量={} 攻击={} 速度={} 跟随={} 护甲={} => DIFF{}",
                        id.getPath(), size, hp, atk, spd, range, armor, bad);
            }
        }
        AbyssalCraft.LOGGER.info("[ENTSTAT] ===== 汇总 PASS={} DIFF={} 未登记={} / 期望表 {} 条 =====",
                pass, diff, unknown, EXPECT.size());
    }
}
