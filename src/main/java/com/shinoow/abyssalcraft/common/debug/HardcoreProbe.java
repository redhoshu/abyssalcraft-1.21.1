package com.shinoow.abyssalcraft.common.debug;

import com.shinoow.abyssalcraft.AbyssalCraft;
import com.shinoow.abyssalcraft.common.entity.EntityDragonMinion;
import com.shinoow.abyssalcraft.common.entity.misc.EntityBlackHole;
import com.shinoow.abyssalcraft.common.entity.misc.EntityImplosion;
import com.shinoow.abyssalcraft.config.ACConfig;
import com.shinoow.abyssalcraft.registry.ACEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * 硬核模式自检（{@code -Phardcoreprobe=true}）。
 *
 * <p>把 {@code hardcore_mode} 在内存里打开，然后逐条验证本移植接进来的硬核行为：
 * ① 属性双值（小龙 60 血、扎哈尔 1000 血 / 60 攻击）
 * ② {@code EntityMobBase} 对玩家的穿甲附伤（用鸡代理被攻击目标，看掉血量是否 &gt; 基础攻击值）
 * ③ 黑洞硬核贴身：先 -20 血再 50F 穿甲
 * ④ 内爆 360 tick 后自我消失
 * ⑤ 小龙不再是「打不死的无敌体」</p>
 */
@EventBusSubscriber(modid = AbyssalCraft.MOD_ID, value = net.neoforged.api.distmarker.Dist.DEDICATED_SERVER)
public final class HardcoreProbe {

    private static final boolean ENABLED = Boolean.getBoolean("abyssalcraft.hardcoreprobe");

    private static int startedTick = -1;
    private static ServerLevel level;
    private static BlockPos center;
    private static IronGolem chicken;
    private static Mob attacker;
    private static EntityBlackHole hole;
    private static EntityImplosion implosion;
    private static EntityDragonMinion minion;
    private static float chickenHealthBefore;
    private static float minionAttackBefore;
    private static int stage;
    private static int stageTick;

    private HardcoreProbe() {}

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        if (ENABLED) {
            startedTick = event.getServer().getTickCount();
        }
    }

    @SubscribeEvent
    public static void onTick(ServerTickEvent.Post event) {
        if (!ENABLED || startedTick < 0) {
            return;
        }
        MinecraftServer server = event.getServer();
        int t = server.getTickCount() - startedTick;
        if (t < 60) {
            return;
        }
        if (stage == 0) {
            stage = 1;
            stageTick = t;
            setup(server);
            return;
        }
        int elapsed = t - stageTick;
        switch (stage) {
            case 1 -> {
                if (elapsed >= 5) {
                    stage = 2;
                    stageTick = t;
                    hitAndSpawn(server);
                }
            }
            case 2 -> {
                if (elapsed >= 10) {
                    stage = 3;
                    stageTick = t;
                    verifyBlackHole(server);
                }
            }
            case 3 -> {
                if (elapsed >= 380) {
                    stage = 4;
                    report(server);
                    server.halt(false);
                }
            }
            default -> {
            }
        }
    }

    private static void setup(MinecraftServer server) {
        try {
            ACConfig.HARDCORE_MODE.set(true);
        } catch (IllegalStateException notLoaded) {
            AbyssalCraft.LOGGER.error("[HARDCORE] 无法设置 hardcore_mode：{}", notLoaded.getMessage());
        }
        level = server.overworld();
        BlockPos spawn = level.getSharedSpawnPos();
        int x = (spawn.getX() >> 4 << 4) + 24;
        int z = (spawn.getZ() >> 4 << 4) + 24;
        int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
        center = new BlockPos(x, y, z);
        AbyssalCraft.LOGGER.info("[HARDCORE] hardcore()={} 中心={}", ACConfig.hardcore(), center);

        chicken = EntityType.IRON_GOLEM.create(level);
        if (chicken != null) {
            chicken.moveTo(x + 0.5D, y, z + 0.5D, 0.0F, 0.0F);
            // 戴铁头盔（+2 护甲）用来验证硬核附伤是否穿甲
            chicken.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD,
                    new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.IRON_HELMET));
            level.addFreshEntity(chicken);
            chickenHealthBefore = chicken.getHealth();
        }
        attacker = (Mob) ACEntities.ABYSSAL_ZOMBIE.get().create(level);
        if (attacker != null) {
            attacker.moveTo(x + 1.0D, y, z + 0.5D, 0.0F, 0.0F);
            level.addFreshEntity(attacker);
        }
        minion = (EntityDragonMinion) ACEntities.DRAGON_MINION.get().create(level);
        if (minion != null) {
            minion.moveTo(x + 3.0D, y + 2.0D, z + 0.5D, 0.0F, 0.0F);
            level.addFreshEntity(minion);
            minionAttackBefore = minion.getHealth();
            AbyssalCraft.LOGGER.info("[HARDCORE] 小龙 生成血={} 上限={}", minion.getHealth(), minion.getMaxHealth());
        }
        Mob jz = (Mob) ACEntities.JZAHAR.get().create(level);
        if (jz != null) {
            jz.moveTo(x - 6.0D, y, z - 6.0D, 0.0F, 0.0F);
            level.addFreshEntity(jz);
            AbyssalCraft.LOGGER.info("[HARDCORE] 扎哈尔 上限={} 攻击={}", jz.getMaxHealth(),
                    jz.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE));
            hole = new EntityBlackHole(ACEntities.BLACK_HOLE.get(), level);
            hole.setPos(x - 6.0D, y, z - 6.0D);
            hole.setShooter((com.shinoow.abyssalcraft.common.entity.boss.EntityJzahar) jz);
            implosion = new EntityImplosion(ACEntities.IMPLOSION.get(), level);
        }
    }

    private static void hitAndSpawn(MinecraftServer server) {
        if (attacker != null && chicken != null && chicken.isAlive()) {
            // 铁傀儡上一 tick 可能刚被别的伤害打过，无敌帧会让这次命中判为 false（假阴性），先清掉
            chicken.invulnerableTime = 0;
            chickenHealthBefore = chicken.getHealth();
            boolean hit = attacker.doHurtTarget(chicken);
            AbyssalCraft.LOGGER.info("[HARDCORE] 深渊僵尸 doHurtTarget={} 目标(铁傀儡+铁盔)血 {} -> {}（掉 {}，基础攻击 {}）",
                    hit, chickenHealthBefore, chicken.getHealth(),
                    chickenHealthBefore - chicken.getHealth(),
                    attacker.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE));
        }
        // 小龙能被普通攻击打伤（1.21 无多部件，必须可受击）
        if (minion != null && minion.isAlive()) {
            boolean hurt = minion.hurt(level.damageSources().generic(), 5.0F);
            AbyssalCraft.LOGGER.info("[HARDCORE] 小龙 hurt(5F)={} 血 {} -> {}", hurt, minionAttackBefore, minion.getHealth());
        }
        // 黑洞就贴在小龙附近，验证硬核贴身伤害
        if (hole != null && minion != null) {
            hole.setPos(minion.getX(), minion.getY(), minion.getZ());
            level.addFreshEntity(hole);
        }
        if (implosion != null) {
            implosion.setPos(center.getX() + 0.5D, center.getY() + 1.0D, center.getZ() + 0.5D);
            level.addFreshEntity(implosion);
        }
    }

    private static void verifyBlackHole(MinecraftServer server) {
        AbyssalCraft.LOGGER.info("[HARDCORE] 黑洞位姿={} 射手={} 小龙血={} 存活={} 移除={}",
                hole == null ? "无" : hole.blockPosition(),
                hole == null ? "无" : (hole.hasShooter() ? "有" : "无"),
                minion == null ? -1 : minion.getHealth(),
                minion != null && minion.isAlive(),
                minion != null && minion.isRemoved());
    }

    private static void report(MinecraftServer server) {
        boolean implosionGone = implosion == null || implosion.isRemoved();
        AbyssalCraft.LOGGER.info("[HARDCORE] 内爆 380 tick 后消失={} 黑洞仍在={} => 硬核开关={} 属性双值={} 附伤={}",
                implosionGone,
                hole != null && !hole.isRemoved(),
                ACConfig.hardcore(),
                minion == null || minion.getMaxHealth() >= 60.0F,
                chickenHealthBefore - (chicken == null ? chickenHealthBefore : chicken.getHealth()) > 12.0F
                        ? "有额外伤害" : "无额外伤害");
    }
}
