package com.shinoow.abyssalcraft.common.debug;

import com.shinoow.abyssalcraft.AbyssalCraft;
import com.shinoow.abyssalcraft.common.entity.boss.EntityChagaroth;
import com.shinoow.abyssalcraft.common.entity.boss.EntityJzahar;
import com.shinoow.abyssalcraft.common.entity.boss.EntitySacthoth;
import com.shinoow.abyssalcraft.common.spell.SpellKind;
import com.shinoow.abyssalcraft.common.worldgen.ACLegacyStructure;
import com.shinoow.abyssalcraft.common.worldgen.ACWorldgenGate;
import com.shinoow.abyssalcraft.config.ACConfig;
import com.shinoow.abyssalcraft.registry.ACEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * 配置项自检（{@code -Pconfigprobe=true}）。
 *
 * <p>逐条验证第 6 批「143 条原作配置项」真的接到了代码上：
 * ① 配置项数量与几个关键默认值
 * ② 三个 Boss 的自愈（{@code *HealingPace/Amount}）
 * ③ 世界生成开关（{@code generateGraveyards}）真的能让 {@link ACWorldgenGate} 放行/拦截
 * ④ 法术开关（{@code mining_spell}）真的能让 {@link SpellKind#enabled()} 翻转</p>
 */
@EventBusSubscriber(modid = AbyssalCraft.MOD_ID, value = net.neoforged.api.distmarker.Dist.DEDICATED_SERVER)
public final class ConfigProbe {

    private static final boolean ENABLED = Boolean.getBoolean("abyssalcraft.configprobe");

    private static int startedTick = -1;
    private static ServerLevel level;
    private static BlockPos center;
    private static EntityJzahar jzahar;
    private static EntityChagaroth chagaroth;
    private static EntitySacthoth sacthoth;
    private static int stage;

    private ConfigProbe() {}

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        if (!ENABLED) {
            return;
        }
        startedTick = event.getServer().getTickCount();
        level = event.getServer().overworld();
        // 排除白天阳光燃烧对血量曲线的干扰
        level.setDayTime(18000L);
        event.getServer().getGameRules().getRule(net.minecraft.world.level.GameRules.RULE_DAYLIGHT)
                .set(false, event.getServer());
        center = level.getHeightmapPos(Heightmap.Types.WORLD_SURFACE,
                new BlockPos(level.getSharedSpawnPos().getX() + 6, 0, level.getSharedSpawnPos().getZ() + 6));
        AbyssalCraft.LOGGER.info("[CFG] 配置项总数={}", ACConfig.SPEC.getValues().size());
        AbyssalCraft.LOGGER.info("[CFG] 关键默认值 硬核={} 传送冷却={} PE单次传输={} 盾挡酸={} 附魔上限={} 腐蚀仪式范围={} 神龛概率={} 墓地概率={}",
                ACConfig.hardcore(), ACConfig.num(ACConfig.PORTAL_COOLDOWN), ACConfig.PE_TRANSFER_PER_OPERATION,
                ACConfig.shieldsBlockAcid(), ACConfig.num(ACConfig.ENCHANTMENT_MAX_LEVEL),
                ACConfig.num(ACConfig.CORRUPTION_RITUAL_RANGE),
                ACConfig.num(ACConfig.DARK_SHRINE_SPAWN_RATE), ACConfig.num(ACConfig.GRAVEYARD_GENERATION_CHANCE));
        AbyssalCraft.LOGGER.info("[CFG] 自愈参数 扎哈尔={}/{} 查加罗斯={}/{} 萨克索斯={}/{}",
                ACConfig.num(ACConfig.JZAHAR_HEALING_AMOUNT), ACConfig.num(ACConfig.JZAHAR_HEALING_PACE),
                ACConfig.num(ACConfig.CHAGAROTH_HEALING_AMOUNT), ACConfig.num(ACConfig.CHAGAROTH_HEALING_PACE),
                ACConfig.num(ACConfig.SACTHOTH_HEALING_AMOUNT), ACConfig.num(ACConfig.SACTHOTH_HEALING_PACE));

        // ③ 世界生成开关
        boolean graveyardOn = ACWorldgenGate.allowed(new ACLegacyStructure.Graveyard());
        ACConfig.GENERATE_GRAVEYARDS.set(Boolean.FALSE);
        boolean graveyardOff = ACWorldgenGate.allowed(new ACLegacyStructure.Graveyard());
        ACConfig.GENERATE_GRAVEYARDS.set(Boolean.TRUE);
        AbyssalCraft.LOGGER.info("[CFG] 墓地开关 默认={} 关掉后={}", graveyardOn, graveyardOff);

        // ④ 法术开关
        boolean miningOn = SpellKind.MINING.enabled();
        ACConfig.SPELL_MINING.set(Boolean.FALSE);
        boolean miningOff = !SpellKind.MINING.enabled();
        ACConfig.SPELL_MINING.set(Boolean.TRUE);
        AbyssalCraft.LOGGER.info("[CFG] 挖掘法术开关 默认={} 关掉后立即失效={}", miningOn, miningOff);
    }

    @SubscribeEvent
    public static void onTick(ServerTickEvent.Post event) {
        if (!ENABLED || startedTick < 0 || level == null) {
            return;
        }
        int t = event.getServer().getTickCount() - startedTick;
        if (stage == 0 && t == 30) {
            jzahar = spawn(EntityJzahar.class, ACEntities.JZAHAR, 0);
            chagaroth = spawn(EntityChagaroth.class, ACEntities.CHAGAROTH, 100);
            sacthoth = spawn(EntitySacthoth.class, ACEntities.SACTHOTH, 200);
            if (jzahar != null) {
                jzahar.setHealth(jzahar.getMaxHealth() * 0.5F);
            }
            if (chagaroth != null) {
                chagaroth.setHealth(chagaroth.getMaxHealth() * 0.5F);
            }
            if (sacthoth != null) {
                sacthoth.setHealth(sacthoth.getMaxHealth() * 0.5F);
            }
            AbyssalCraft.LOGGER.info("[CFG] 自愈前 扎哈尔={}/{} 查加罗斯={}/{} 萨克索斯={}/{}",
                    hp(jzahar), maxHp(jzahar), hp(chagaroth), maxHp(chagaroth), hp(sacthoth), maxHp(sacthoth));
            stage = 1;
        } else if (stage == 1 && t > 30 && t % 40 == 0) {
            AbyssalCraft.LOGGER.info("[CFG] t={} 扎哈尔={}({}){} 查加罗斯={}({})[{}] 萨克索斯={}({}){} 火={}/{}/{}",
                    t, hp(jzahar), ticks(jzahar), gone(jzahar),
                    hp(chagaroth), ticks(chagaroth), src(chagaroth), hp(sacthoth), ticks(sacthoth), src(sacthoth),
                    fire(jzahar), fire(chagaroth), fire(sacthoth));
        } else if (stage == 1 && t == 30 + 460) {
            AbyssalCraft.LOGGER.info("[CFG] 自愈后（460 tick）扎哈尔={}/{} 查加罗斯={}/{} 萨克索斯={}/{}",
                    hp(jzahar), maxHp(jzahar), hp(chagaroth), maxHp(chagaroth), hp(sacthoth), maxHp(sacthoth));
            boolean ok = jzahar != null && jzahar.getHealth() > jzahar.getMaxHealth() * 0.5F
                    && chagaroth != null && chagaroth.getHealth() > chagaroth.getMaxHealth() * 0.5F
                    && sacthoth != null && sacthoth.getHealth() > sacthoth.getMaxHealth() * 0.5F;
            AbyssalCraft.LOGGER.info("[CFG] 结论：三 Boss 自愈={}", ok ? "PASS" : "FAIL");
            for (int i = 0; i < 3; ++i) {
                BlockPos p = center.offset(i * 100, 40, 0);
                level.setChunkForced(p.getX() >> 4, p.getZ() >> 4, false);
            }
            stage = 2;
            event.getServer().halt(false);
        }
    }

    private static <T extends Mob> T spawn(Class<T> type,
                                           net.neoforged.neoforge.registries.DeferredHolder<net.minecraft.world.entity.EntityType<?>,
                                                   net.minecraft.world.entity.EntityType<T>> holder, int dx) {
        try {
            T mob = type.getConstructor(net.minecraft.world.entity.EntityType.class, Level.class)
                    .newInstance(holder.get(), level);
            BlockPos pos = center.offset(dx, 40, 0);
            // 相距 100 格时已超出出生点加载范围，强制加载对应区块，否则实体不 tick
            level.setChunkForced(pos.getX() >> 4, pos.getZ() >> 4, true);
            mob.moveTo(pos.getX() + 0.5D, pos.getY() + 1.0D, pos.getZ() + 0.5D, 0.0F, 0.0F);
            mob.setNoAi(true);
            mob.setNoGravity(true);
            mob.setPersistenceRequired();
            level.addFreshEntity(mob);
            return mob;
        } catch (ReflectiveOperationException e) {
            AbyssalCraft.LOGGER.error("[CFG] 生成 {} 失败", type.getSimpleName(), e);
            return null;
        }
    }

    private static String hp(Mob mob) {
        return mob == null ? "null" : String.format("%.1f", mob.getHealth());
    }

    private static String maxHp(Mob mob) {
        return mob == null ? "null" : String.format("%.1f", mob.getMaxHealth());
    }

    private static String ticks(Mob mob) {
        return mob == null ? "null" : String.valueOf(mob.tickCount);
    }

    private static String fire(Mob mob) {
        return mob == null ? "null" : String.valueOf(mob.getRemainingFireTicks());
    }

    private static String gone(Mob mob) {
        return mob == null ? "" : (mob.isRemoved() ? "已移除:" + String.valueOf(mob.getRemovalReason()) : "");
    }

    private static String src(net.minecraft.world.entity.LivingEntity mob) {
        if (mob == null) {
            return "";
        }
        net.minecraft.world.damagesource.DamageSource s = mob.getLastDamageSource();
        return s == null ? "" : s.type().msgId();
    }
}
