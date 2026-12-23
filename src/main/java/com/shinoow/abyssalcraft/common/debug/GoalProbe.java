package com.shinoow.abyssalcraft.common.debug;

import com.shinoow.abyssalcraft.AbyssalCraft;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.GoalSelector;
import net.minecraft.world.entity.ai.goal.WrappedGoal;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

/**
 * 行为 goal 全量核对（{@code -Pgoalprobe=true}）。
 *
 * <p>按原作 1.12.2 各实体 {@code initEntityAI()} 的 {@code tasks.addTask} 表，逐个断言「这些 goal 必须存在」。
 * 只判存在性（同一个 goal 在 1.21 换了名字也没关系，按类名白名单匹配），不去比 index——1.21 的
 * {@code GoalSelector} 按 priority 排，index 已不是原作的 addTask 序号。</p>
 */
@EventBusSubscriber(modid = AbyssalCraft.MOD_ID, value = net.neoforged.api.distmarker.Dist.DEDICATED_SERVER)
public final class GoalProbe {

    private static final boolean ENABLED = Boolean.getBoolean("abyssalcraft.goalprobe");
    private static boolean done;

    private static final Field AVAILABLE = availableGoalsField();

    /** 实体 id → 必须出现的 goal 简单类名 */
    private static final Map<String, Set<String>> EXPECT = new LinkedHashMap<>();

    private static void need(String id, String... goals) {
        EXPECT.put(id, new LinkedHashSet<>(List.of(goals)));
    }

    static {
        // 尸鬼系（EntityGhoulBase）
        need("ghoul", "FloatGoal", "MeleeAttackGoal", "MoveTowardsRestrictionGoal",
                "WaterAvoidingRandomStrollGoal", "LookAtPlayerGoal", "RandomLookAroundGoal");
        need("depths_ghoul", "MoveTowardsRestrictionGoal");
        need("dreaded_ghoul", "FleeSunGoal", "MoveTowardsRestrictionGoal");
        need("shadow_ghoul", "FleeSunGoal", "MoveTowardsRestrictionGoal");
        need("omothol_ghoul", "MoveTowardsRestrictionGoal");
        need("anti_ghoul", "MoveTowardsRestrictionGoal");
        // 深渊僵尸
        need("abyssal_zombie", "FleeSunGoal", "MoveTowardsRestrictionGoal", "MeleeAttackGoal");
        need("anti_abyssal_zombie", "FleeSunGoal", "MoveTowardsRestrictionGoal");
        // 反物质
        need("anti_zombie", "MeleeAttackGoal", "MoveTowardsRestrictionGoal", "MoveThroughVillageGoal");
        need("anti_skeleton", "RestrictSunGoal", "WaterAvoidingRandomStrollGoal");
        need("anti_creeper", "SwellGoal", "AvoidEntityGoal", "MeleeAttackGoal");
        need("anti_spider", "LeapAtTargetGoal", "MeleeAttackGoal");
        need("anti_player", "MeleeAttackGoal", "MoveTowardsRestrictionGoal");
        need("anti_cow", "PanicGoal", "BreedGoal", "TemptGoal", "FollowParentGoal");
        need("anti_pig", "PanicGoal", "BreedGoal", "TemptGoal", "FollowParentGoal");
        need("anti_chicken", "PanicGoal", "BreedGoal", "TemptGoal", "FollowParentGoal");
        // 恶魔 / 邪恶动物
        need("demon_cow", "MeleeAttackGoal", "WaterAvoidingRandomStrollGoal");
        need("evil_cow", "MeleeAttackGoal", "WaterAvoidingRandomStrollGoal");
        need("evil_sheep", "MeleeAttackGoal", "WaterAvoidingRandomStrollGoal", "EatBlockGoal");
        // 暗影 / 修格斯
        need("shadow_creature", "MeleeAttackGoal", "MoveTowardsRestrictionGoal", "FleeSunGoal");
        need("shadow_monster", "MeleeAttackGoal", "MoveTowardsRestrictionGoal", "FleeSunGoal");
        need("shadow_beast", "MeleeAttackGoal", "MoveTowardsRestrictionGoal", "FleeSunGoal");
        need("shoggoth", "MeleeAttackGoal", "FleeSunGoal", "MoveTowardsRestrictionGoal", "WorshipGoal");
        need("lesser_shoggoth", "MeleeAttackGoal", "FleeSunGoal", "MoveTowardsRestrictionGoal", "WorshipGoal");
        need("greater_shoggoth", "MeleeAttackGoal", "FleeSunGoal", "MoveTowardsRestrictionGoal", "WorshipGoal");
        need("shub_offspring", "MeleeAttackGoal", "MoveTowardsRestrictionGoal", "WaterAvoidingRandomStrollGoal");
        // 其他
        need("skeleton_goliath", "MeleeAttackGoal", "MoveTowardsRestrictionGoal", "FleeSunGoal");
        need("dreadling", "MeleeAttackGoal", "MoveTowardsRestrictionGoal");
        need("dread_spawn", "MeleeAttackGoal", "MoveTowardsRestrictionGoal");
        need("greater_dread_spawn", "MeleeAttackGoal", "MoveTowardsRestrictionGoal");
        need("lesser_dreadbeast", "MeleeAttackGoal", "MoveTowardsRestrictionGoal");
        need("dreadguard", "MeleeAttackGoal", "MoveTowardsRestrictionGoal");
        need("gatekeeper_minion", "MeleeAttackGoal", "MoveTowardsRestrictionGoal");
        need("remnant", "MeleeAttackGoal", "OpenDoorGoal", "MoveTowardsRestrictionGoal", "WorshipGoal");
        // Boss
        need("sacthoth", "MeleeAttackGoal", "MoveTowardsRestrictionGoal", "WaterAvoidingRandomStrollGoal");
        need("chagaroth", "LookAtPlayerGoal", "RandomLookAroundGoal");
        need("jzahar", "MeleeAttackGoal", "RangedAttackGoal");
    }

    private static Field availableGoalsField() {
        try {
            Field f = GoalSelector.class.getDeclaredField("availableGoals");
            f.setAccessible(true);
            return f;
        } catch (ReflectiveOperationException e) {
            AbyssalCraft.LOGGER.error("[GOAL] 找不到 GoalSelector.availableGoals", e);
            return null;
        }
    }

    private GoalProbe() {}

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        if (!ENABLED || done || AVAILABLE == null) {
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
            Set<String> want = EXPECT.get(key.getPath());
            if (want == null) {
                continue;
            }
            Entity created = type.create(level);
            if (!(created instanceof Mob mob)) {
                continue;
            }
            checked++;
            Set<String> have = namesOf(mob.goalSelector);
            // 1.21 用 ZombieAttackGoal / 自定义 GoalDirectMelee 顶替 1.12 的 EntityAIAttackMelee
            if (have.contains("ZombieAttackGoal") || have.contains("GoalDirectMelee")) {
                have.add("MeleeAttackGoal");
            }
            have.addAll(namesOf(mob.targetSelector));
            List<String> missing = new ArrayList<>();
            for (String g : want) {
                if (!have.contains(g)) {
                    missing.add(g);
                }
            }
            if (!missing.isEmpty()) {
                diff++;
            }
            AbyssalCraft.LOGGER.info("[GOAL] {} 现有={} => {}", key.getPath(), have, missing.isEmpty() ? "OK" : "DIFF 缺" + missing);
            created.discard();
        }
        AbyssalCraft.LOGGER.info("[GOAL] ===== 行为 goal checked={} diff={} =====", checked, diff);
    }

    private static Set<String> namesOf(GoalSelector selector) {
        Set<String> out = new LinkedHashSet<>();
        try {
            Object raw = AVAILABLE.get(selector);
            if (raw instanceof Set<?> set) {
                for (Object o : set) {
                    if (o instanceof WrappedGoal wrapped) {
                        Goal goal = wrapped.getGoal();
                        out.add(goal.getClass().getSimpleName());
                    }
                }
            }
        } catch (IllegalAccessException ignored) {
            // 反射失败就返回空集，下面会全部报缺
        }
        return out;
    }
}
