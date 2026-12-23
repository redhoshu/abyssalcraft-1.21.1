package com.shinoow.abyssalcraft.common.debug;

import com.shinoow.abyssalcraft.AbyssalCraft;
import java.lang.reflect.Field;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.WrappedGoal;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

/**
 * 近战/漫游 AI 速度参数核对（{@code -P aiprobe=true}）。
 *
 * <p>原作 {@code EntityAIAttackMelee(this, x, mem)} 与 {@code EntityAIWander(this, x)} 里的 x 是「AI 速度修饰」，
 * 会和 MOVEMENT_SPEED 属性相乘。这里把每个实体 goal 列表里的 {@code MeleeAttackGoal.speedModifier} /
 * {@code RandomStrollGoal.speedModifier} / {@code followingTargetEvenIfNotSeen} 反射读出来做断言。</p>
 */
@EventBusSubscriber(modid = AbyssalCraft.MOD_ID, value = net.neoforged.api.distmarker.Dist.DEDICATED_SERVER)
public final class AiProbe {

    private static final boolean ENABLED = Boolean.getBoolean("abyssalcraft.meleeaiprobe");
    private static final double NA = -1.0D;

    /** id → {近战速度, 漫游速度, 是否长期记忆(1/0)}，NA 表示该实体没有这个 goal。 */
    private static final Map<String, double[]> EXPECT = new LinkedHashMap<>();

    private static void put(String id, double melee, double stroll, double memory) {
        EXPECT.put(id, new double[] {melee, stroll, memory});
    }

    static {
        put("chagaroth_fist", 1.0, 1.0, 1);
        put("chagaroth_spawn", 0.35, 0.35, 1);
        put("dread_spawn", 0.35, 0.35, 1);
        put("dreadguard", 1.0, 1.0, 1);
        put("skeleton_goliath", 1.0, 1.0, 1);
        put("greater_dread_spawn", 0.35, 0.4, 1);
        put("gatekeeper_minion", 0.35, 0.35, 0);
        put("jzahar", 0.35, NA, 1);
        put("dragon_minion", NA, 0.4, NA);
        put("dreadling", 0.35, 0.35, 1);
        put("lesser_dreadbeast", 0.35, 0.35, 1);
        put("shub_offspring", 0.35, 0.35, 1);
        put("shoggoth", 0.35, 0.35, 1);
        put("shadow_creature", 0.35, 0.35, 1);
        put("shadow_monster", 0.35, 0.35, 1);
        put("shadow_beast", 0.35, 0.35, 1);
        put("anti_player", 0.35, 0.35, 1);
        put("anti_creeper", 1.0, 0.8, 0);
        put("anti_spider", 1.0, 0.8, 1);
        put("remnant", 0.35, 0.35, 0);
        put("demon_cow", 0.35, 0.35, 1);
        put("evil_pig", 0.35, 0.35, 1);
    }

    private AiProbe() {}

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        if (!ENABLED) {
            return;
        }
        MinecraftServer server = event.getServer();
        ServerLevel level = server.overworld();
        int checked = 0;
        int diff = 0;
        for (EntityType<?> type : BuiltInRegistries.ENTITY_TYPE) {
            ResourceLocation key = BuiltInRegistries.ENTITY_TYPE.getKey(type);
            if (!AbyssalCraft.MOD_ID.equals(key.getNamespace())) {
                continue;
            }
            double[] want = EXPECT.get(key.getPath());
            if (want == null) {
                continue;
            }
            Entity created = type.create(level);
            if (!(created instanceof Mob mob)) {
                continue;
            }
            checked++;
            double melee = NA;
            double stroll = NA;
            double memory = NA;
            for (WrappedGoal wrapped : mob.goalSelector.getAvailableGoals()) {
                var goal = wrapped.getGoal();
                if (goal instanceof MeleeAttackGoal) {
                    melee = readDouble(goal, "speedModifier");
                    double m = readDouble(goal, "followingTargetEvenIfNotSeen");
                    memory = m == 1.0D ? 1 : 0;
                } else if (goal instanceof RandomStrollGoal) {
                    stroll = readDouble(goal, "speedModifier");
                }
            }
            boolean ok = eq(melee, want[0]) && eq(stroll, want[1]) && eq(memory, want[2]);
            if (!ok) {
                diff++;
            }
            AbyssalCraft.LOGGER.info("[AI] {} melee={} stroll={} memory={} => {}",
                    key.getPath(), melee, stroll, memory, ok ? "OK" : "DIFF");
            if (!ok) {
                AbyssalCraft.LOGGER.warn("[AI] {} 期望 melee={} stroll={} memory={}",
                        key.getPath(), want[0], want[1], want[2]);
            }
            created.discard();
        }
        AbyssalCraft.LOGGER.info("[AI] ===== AI 参数 checked={} diff={} =====", checked, diff);
    }

    private static double readDouble(Object goal, String name) {
        Class<?> c = goal.getClass();
        while (c != null) {
            try {
                Field f = c.getDeclaredField(name);
                f.setAccessible(true);
                Object v = f.get(goal);
                if (v instanceof Boolean b) {
                    return b ? 1.0D : 0.0D;
                }
                if (v instanceof Double d) {
                    return d;
                }
                if (v instanceof Float fv) {
                    return fv;
                }
                return -999.0D;
            } catch (NoSuchFieldException e) {
                c = c.getSuperclass();
            } catch (IllegalAccessException e) {
                return -998.0D;
            }
        }
        return -997.0D;
    }

    private static boolean eq(double actual, double want) {
        if (want == NA) {
            return actual == NA;
        }
        return Math.abs(actual - want) < 1.0E-4D;
    }
}
