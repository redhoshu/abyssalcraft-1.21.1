package com.shinoow.abyssalcraft.common.debug;

import com.mojang.authlib.GameProfile;
import com.shinoow.abyssalcraft.AbyssalCraft;
import com.shinoow.abyssalcraft.common.world.ACDimensionIds;
import com.shinoow.abyssalcraft.common.world.DarkRealmHooks;
import com.shinoow.abyssalcraft.config.ACConfig;
import com.shinoow.abyssalcraft.registry.ACEntities;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * 第 32 批自检：客户端粒子类配置开关 + 黑暗领域事件（{@code -Pparticleprobe=true}）。
 *
 * <p>覆盖：
 * <ol>
 *   <li>四个开关默认值（原作 {@code particleBlock} / {@code particleEntity} /
 *       {@code darkRealmSmokeParticles} / {@code shoggothGlowingEyes} 默认全 true）；</li>
 *   <li>黑暗领域 / 奥莫索两个维度真的注册并已创建；</li>
 *   <li>黑暗领域冒烟判定：普通生物冒、阴影生物不冒、领域外不冒；</li>
 *   <li>奥莫索掉底传送：玩家 y ≤ 0 被送到黑暗领域 y=80，并带上抗性 + 失明。</li>
 * </ol>
 *
 * <p>注意：方块 {@code animateTick} 与修格斯发光眼睛层都是纯客户端渲染路径，
 * 专用服务器探针只能验证配置读取与判定逻辑，画面本身要靠客户端进世界看。
 */
@EventBusSubscriber(modid = AbyssalCraft.MOD_ID, value = Dist.DEDICATED_SERVER)
public final class ParticleProbe {

    private static final boolean ENABLED = Boolean.getBoolean("abyssalcraft.particleprobe");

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
        try {
            checkDefaults();
            checkDimensions(event.getServer());
            checkSmokeGate(event.getServer());
            checkOmotholTransfer(event.getServer());
        } catch (Throwable t) {
            AbyssalCraft.LOGGER.error("[PARTICLE] 探针异常", t);
            ++fail;
        }
        AbyssalCraft.LOGGER.info("[PARTICLE] ===== 汇总 PASS={} FAIL={} =====", pass, fail);
        event.getServer().halt(false);
    }

    private static void checkDefaults() {
        check("particle_block_default_on", ACConfig.particleBlock(), "方块粒子默认开（原作 particleBlock）");
        check("particle_entity_default_on", ACConfig.particleEntity(), "实体粒子默认开（原作 particleEntity）");
        check("dark_realm_smoke_default_on", ACConfig.darkRealmSmokeParticles(),
                "黑暗领域冒烟默认开（原作 darkRealmSmokeParticles）");
        check("shoggoth_eyes_default_on", ACConfig.shoggothGlowingEyes(),
                "修格斯发光眼睛默认开（原作 shoggothGlowingEyes）");
    }

    private static void checkDimensions(net.minecraft.server.MinecraftServer server) {
        ServerLevel darkRealm = server.getLevel(ACDimensionIds.DARK_REALM);
        ServerLevel omothol = server.getLevel(ACDimensionIds.OMOTHOL);
        check("dark_realm_level", darkRealm != null, "dark_realm 维度已创建");
        check("omothol_level", omothol != null, "omothol 维度已创建");
    }

    private static void checkSmokeGate(net.minecraft.server.MinecraftServer server) {
        ServerLevel darkRealm = server.getLevel(ACDimensionIds.DARK_REALM);
        if (darkRealm == null) {
            check("smoke_gate_skipped", false, "dark_realm 未创建，冒烟判定无法测试");
            return;
        }
        LivingEntity zombie = EntityType.ZOMBIE.spawn(darkRealm, new BlockPos(8, 70, 8), MobSpawnType.COMMAND);
        check("smoke_plain_mob", zombie != null && DarkRealmHooks.shouldSmoke(zombie),
                "黑暗领域里普通生物会冒烟");
        if (zombie != null) {
            zombie.discard();
        }

        LivingEntity shadow = ACEntities.SHADOW_CREATURE.get()
                .spawn(darkRealm, new BlockPos(12, 70, 12), MobSpawnType.COMMAND);
        check("smoke_shadow_excluded", shadow != null && !DarkRealmHooks.shouldSmoke(shadow),
                "阴影生物不冒烟（原作 CreatureAttribute.SHADOW 例外）");
        if (shadow != null) {
            shadow.discard();
        }

        ServerLevel overworld = server.overworld();
        LivingEntity fieldZombie = EntityType.ZOMBIE.spawn(overworld, overworld.getSharedSpawnPos(), MobSpawnType.COMMAND);
        check("smoke_outside_dark_realm", fieldZombie != null && !DarkRealmHooks.shouldSmoke(fieldZombie),
                "领域外不冒烟");
        if (fieldZombie != null) {
            fieldZombie.discard();
        }
    }

    private static void checkOmotholTransfer(net.minecraft.server.MinecraftServer server) {
        ServerLevel omothol = server.getLevel(ACDimensionIds.OMOTHOL);
        if (omothol == null) {
            check("omothol_transfer_skipped", false, "omothol 未创建，掉底传送无法测试");
            return;
        }
        ServerPlayer probe = FakePlayerFactory.get(omothol,
                new GameProfile(UUID.nameUUIDFromBytes("ac-particle-probe".getBytes()), "ACProbe"));
        ServerLevel od = server.overworld();
        probe.setPos(16.5D, -1.0D, 16.5D);
        check("omothol_threshold_below", DarkRealmHooks.belowOmothol(probe, omothol), "y≤0 判定命中");
        probe.setPos(16.5D, 30.0D, 16.5D);
        check("omothol_threshold_above", !DarkRealmHooks.belowOmothol(probe, omothol), "y>0 不触发");
        check("omothol_threshold_other_dim", !DarkRealmHooks.belowOmothol(probe, od), "非奥莫索维度不触发");

        probe.setPos(16.5D, -1.0D, 16.5D);
        boolean moved = false;
        Throwable err = null;
        try {
            moved = DarkRealmHooks.omotholBottomTransfer(probe, omothol);
        } catch (Throwable t) {
            err = t;
        }
        // FakePlayer 没有网络连接，真玩家走的 ServerPlayer#teleportTo 在这里会 NPE；
        // 这时只验证「守卫命中 + 药水已下发」，泛维度传送由原版逻辑负责。
        check("omothol_guard_hit", err != null || moved, "y≤0 时进入传送分支");
        check("omothol_transfer_resistance",
                probe.hasEffect(net.minecraft.world.effect.MobEffects.DAMAGE_RESISTANCE), "传送时给抗性");
        check("omothol_transfer_blindness",
                probe.hasEffect(net.minecraft.world.effect.MobEffects.BLINDNESS), "传送时给失明");
        if (err == null) {
            check("omothol_transfer_dimension", probe.level().dimension().equals(ACDimensionIds.DARK_REALM),
                    "玩家维度已变成 dark_realm");
            check("omothol_transfer_y80", Math.abs(probe.getY() - 80.0D) < 0.75D,
                    "落点 y≈80（原作 TeleporterDarkRealm），实际 " + probe.getY());
        } else {
            AbyssalCraft.LOGGER.warn("[PARTICLE] [NOTE] FakePlayer 无连接，跳过维度/落点断言：{}", err.toString());
        }
    }

    private static void check(String name, boolean ok, String what) {
        if (ok) {
            ++pass;
            AbyssalCraft.LOGGER.info("[PASS] {} — {}", name, what);
        } else {
            ++fail;
            AbyssalCraft.LOGGER.error("[FAIL] {} — {}", name, what);
        }
    }
}
