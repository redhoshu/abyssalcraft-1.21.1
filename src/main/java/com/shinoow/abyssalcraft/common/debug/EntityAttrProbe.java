package com.shinoow.abyssalcraft.common.debug;

import com.shinoow.abyssalcraft.AbyssalCraft;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

/**
 * 生物属性全量核对（{@code -Pattrprobe=true}）。
 *
 * <p>原作 1.12.2 各实体 {@code applyEntityAttributes()} 里的显式值，以及没写的地方继承的
 * {@code EntityLiving}（MOVEMENT_SPEED 0.7）/ {@code EntityMob}（FOLLOW_RANGE 16、ATTACK_DAMAGE 2.0）
 * 默认值，逐个断言。取名 {@code create(level)} 真实构造，所以 {@code ACHardcoreStats} 的实例级覆盖
 * 也会被算进去；表里填的是非硬核（默认配置）的值。</p>
 */
@EventBusSubscriber(modid = AbyssalCraft.MOD_ID, value = net.neoforged.api.distmarker.Dist.DEDICATED_SERVER)
public final class EntityAttrProbe {

    private static final boolean ENABLED = Boolean.getBoolean("abyssalcraft.attrprobe");
    private static final float NA = -1.0F;
    private static boolean done;

    /** id → {HP, 攻击, 移速, 跟随, 击退抗性, 护甲, 护甲韧性}；NA 表示该实体没有这个属性。 */
    private static final Map<String, float[]> EXPECT = new LinkedHashMap<>();

    private static void put(String id, float hp, float atk, float ms, float fr, float kb, float armor, float tough) {
        EXPECT.put(id, new float[] {hp, atk, ms, fr, kb, armor, tough});
    }

    static {
        // 尸鬼系：EntityGhoulBase 给 42 / 0.23
        put("ghoul", 30, 5, 0.23F, 42, 0, 0, 0);
        put("depths_ghoul", 35, 6, 0.23F, 42, 0, 0, 0);
        put("dreaded_ghoul", 35, 6, 0.23F, 42, 0, 0, 0);
        put("shadow_ghoul", 35, 6, 0.23F, 42, 0, 0, 0);
        put("omothol_ghoul", 60, 15, 0.23F, 64, 0.2F, 0, 0);
        put("anti_ghoul", 45, 5, 0.23F, 42, 0, 0, 0);
        // 深渊僵尸
        put("abyssal_zombie", 25, 6, 0.23F, 42, 0, 2, 0);
        put("anti_abyssal_zombie", 50, 6, 0.23F, 42, 0, 2, 0);
        // 反物质怪（原作多数不设值，落回 EntityMob 默认 16 / 2.0，移速落回 0.7）
        // anti_zombie 原作继承 vanilla 僵尸，护甲 2 点是僵尸自带的
        put("anti_zombie", 20, 3, 0.23F, 30, 0, 2, 0);
        put("anti_skeleton", 30, 2.0F, 0.25F, 16, 0, 0, 0);
        put("anti_spider", 24, 2.0F, 0.3F, 16, 0, 0, 0);
        put("anti_creeper", 30, 2.0F, 0.25F, 16, 0, 0, 0);
        put("anti_player", 30, 2.0F, 0.7F, 16, 0, 0, 0);
        put("anti_cow", 20, NA, 0.2F, 16, 0, 0, 0);
        put("anti_pig", 20, NA, 0.25F, 16, 0, 0, 0);
        put("anti_chicken", 8, NA, 0.25F, 16, 0, 0, 0);
        put("anti_bat", 12, NA, 0.7F, 16, 0, 0, 0);
        // 恶魔 / 邪恶动物（原作只写血量，攻击落回 2.0、移速 0.7、跟随 16）
        for (String animal : new String[] {"cow", "pig", "chicken", "sheep"}) {
            float hp = switch (animal) {
                case "chicken" -> 10;
                case "cow", "pig" -> 15;
                default -> 12;
            };
            put("demon_" + animal, hp, 2.0F, 0.7F, 16, 0, 0, 0);
            put("evil_" + animal, hp, 2.0F, 0.7F, 16, 0, 0, 0);
        }
        // 暗影
        put("shadow_creature", 20, 6, 0.7F, 16, 0.2F, 0, 0);
        put("shadow_monster", 40, 8, 0.7F, 42, 0.2F, 0, 0);
        put("shadow_beast", 60, 10, 0.7F, 42, 0.3F, 0, 0);
        // 其他
        put("shub_offspring", 40, 4, 0.7F, 16, 0, 0, 0);
        put("skeleton_goliath", 60, 10, 0.23F, 42, 0.3F, 0, 0);
        put("dreadling", 30, 6, 0.7F, 16, 0, 0, 0);
        put("dread_spawn", 20, 6, 0.3F, 16, 0, 0, 0);
        put("greater_dread_spawn", 50, 12, 0.4F, 42, 0.2F, 0, 0);
        put("lesser_dreadbeast", 100, 18, 0.35F, 42, 0.4F, 0, 0);
        put("dreadguard", 60, 10, 0.23F, 42, 0, 2, 4);
        put("shoggoth", 50, 8, 0.7F, 16, 0.2F, 0, 0);
        put("lesser_shoggoth", 25, 6, 0.7F, 16, 0.2F, 0, 0);
        put("greater_shoggoth", 100, 10, 0.7F, 16, 0.2F, 0, 0);
        put("gatekeeper_minion", 100, 18, 0.7F, 64, 0.2F, 0, 0);
        put("dragon_minion", 30, 2.0F, 0.7F, 16, 0, 0, 0);
        put("remnant", 50, 10, 0.7F, 64, 0.2F, 0, 0);
        // Boss
        put("chagaroth", 1000, 15, 0.0F, 16, 1.0F, 10, 0);
        put("chagaroth_fist", 40, 7.5F, 0.23F, 16, 0.3F, 0, 0);
        put("chagaroth_spawn", 30, 8, 0.45F, 16, 0.1F, 0, 0);
        put("jzahar", 500, 30, 0.7F, 80, 0, 0, 0);
        put("sacthoth", 300, 15, 0.799F, 160, 0.4F, 20, 0);
        put("dragon_boss", 400, 2.0F, 0.7F, 16, 1.0F, 0, 0);
    }

    private EntityAttrProbe() {}

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        if (!ENABLED || done) {
            return;
        }
        done = true;
        MinecraftServer server = event.getServer();
        ServerLevel level = server.overworld();
        int checked = 0;
        int diff = 0;
        for (EntityType<?> type : BuiltInRegistries.ENTITY_TYPE) {
            ResourceLocation key = BuiltInRegistries.ENTITY_TYPE.getKey(type);
            if (!AbyssalCraft.MOD_ID.equals(key.getNamespace())) {
                continue;
            }
            float[] want = EXPECT.get(key.getPath());
            if (want == null) {
                continue;
            }
            Entity created = type.create(level);
            if (!(created instanceof Mob mob)) {
                AbyssalCraft.LOGGER.warn("[ATTR] {} 无法构造", key.getPath());
                diff++;
                continue;
            }
            checked++;
            float hp = mob.getMaxHealth();
            float atk = value(mob, Attributes.ATTACK_DAMAGE);
            float ms = value(mob, Attributes.MOVEMENT_SPEED);
            float fr = value(mob, Attributes.FOLLOW_RANGE);
            float kb = value(mob, Attributes.KNOCKBACK_RESISTANCE);
            float armor = value(mob, Attributes.ARMOR);
            float tough = value(mob, Attributes.ARMOR_TOUGHNESS);
            boolean ok = eq(hp, want[0]) && eq(atk, want[1]) && eq(ms, want[2])
                    && eq(fr, want[3]) && eq(kb, want[4]) && eq(armor, want[5]) && eq(tough, want[6]);
            if (!ok) {
                diff++;
            }
            AbyssalCraft.LOGGER.info("[ATTR] {} hp={} atk={} ms={} fr={} kb={} armor={} tough={} => {}",
                    key.getPath(), hp, atk, ms, fr, kb, armor, tough, ok ? "OK" : "DIFF");
            if (!ok) {
                AbyssalCraft.LOGGER.warn("[ATTR] {} 期望 hp={} atk={} ms={} fr={} kb={} armor={} tough={}",
                        key.getPath(), want[0], want[1], want[2], want[3], want[4], want[5], want[6]);
            }
            created.discard();
        }
        AbyssalCraft.LOGGER.info("[ATTR] ===== 实体属性 checked={} diff={} =====", checked, diff);
    }

    private static float value(Mob mob, net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute> attr) {
        var instance = mob.getAttribute(attr);
        return instance == null ? NA : (float) instance.getBaseValue();
    }

    private static boolean eq(float actual, float want) {
        if (want == NA) {
            return actual == NA;
        }
        return Math.abs(actual - want) < 1.0E-4F;
    }
}
