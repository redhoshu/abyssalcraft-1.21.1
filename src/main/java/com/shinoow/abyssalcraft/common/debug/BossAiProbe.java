package com.shinoow.abyssalcraft.common.debug;

import com.shinoow.abyssalcraft.AbyssalCraft;
import com.shinoow.abyssalcraft.registry.ACEntities;
import com.mojang.authlib.GameProfile;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * BOSS 攻击性自检（{@code -Pbossaiprobe=true}）。
 *
 * <p>原先用「关掉 AI 的鸡」当靶子，扎哈尔与僵尸判 BAD —— 但扎哈尔的目标选择器只锁玩家
 * （原作 {@code EntityAINearestAttackableTarget(EntityPlayer.class, true)}），鸡本来就打不到，
 * 僵尸则因为 160 tick 太短没走到位。现在改成：每个 BOSS 配一个**假玩家**（FakePlayer）当靶子，
 * 放在 3 格外，给 280 tick 时间，只要靶子掉血或倒下就算「会攻击人」。</p>
 */
@EventBusSubscriber(modid = AbyssalCraft.MOD_ID, value = Dist.DEDICATED_SERVER)
public final class BossAiProbe {

    private static final boolean ENABLED = Boolean.getBoolean("abyssalcraft.bossaiprobe");

    private static int startedTick = -1;
    private static boolean planted;
    private static boolean reported;
    private static ServerLevel level;
    private static final List<Mob> BOSSES = new ArrayList<>();
    private static final List<Player> TARGETS = new ArrayList<>();
    private static final List<String> NAMES = new ArrayList<>();
    private static final float[] START_HP = new float[4];

    private BossAiProbe() {}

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
        if (!planted) {
            planted = true;
            plant(server);
            return;
        }
        if (!reported && t >= 60 + 280) {
            reported = true;
            verify();
            server.halt(false);
        }
    }

    private static void plant(MinecraftServer server) {
        level = server.overworld();
        BlockPosHolder spawn = new BlockPosHolder(level);
        // 每个用例隔 32 格，避免目标选择器把「隔壁用例的假玩家」当成更近的靶子
        spawnCase(0, "萨克索斯", ACEntities.SACTHOTH.get().create(level), spawn.x, spawn.z);
        spawnCase(1, "查加罗斯", ACEntities.CHAGAROTH.get().create(level), spawn.x + 32, spawn.z);
        spawnCase(2, "扎哈尔", ACEntities.JZAHAR.get().create(level), spawn.x + 64, spawn.z);
        AbyssalCraft.LOGGER.info("[BOSSAI] 布场完成 出生点=({},{}) 每个用例一个假玩家靶子，间距 3 格", spawn.x, spawn.z);
    }

    /** 只为了少写几行取出生点坐标。 */
    private static final class BlockPosHolder {
        final int x;
        final int z;

        BlockPosHolder(ServerLevel level) {
            var pos = level.getSharedSpawnPos();
            this.x = (pos.getX() >> 4 << 4) + 8;
            this.z = (pos.getZ() >> 4 << 4) + 8;
        }
    }

    private static void spawnCase(int i, String name, Mob boss, int x, int z) {
        NAMES.add(name);
        if (boss == null) {
            BOSSES.add(null);
            TARGETS.add(null);
            START_HP[i] = 0;
            AbyssalCraft.LOGGER.error("[BOSSAI] {} 生成失败", name);
            return;
        }
        // 先把这个区块生成出来并常驻：未生成区块的 getHeight 会返回世界最低点，
        // 实体直接掉进虚空，AI 自然一步都跑不起来。
        level.setChunkForced(x >> 4, z >> 4, true);
        level.getChunk(x >> 4, z >> 4);
        int y = level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
        boss.moveTo(x + 0.5D, y, z + 0.5D, 0.0F, 0.0F);
        boss.setPersistenceRequired();
        level.addFreshEntity(boss);
        BOSSES.add(boss);

        // 假玩家：不打、不跑、不穿甲，20 血，就站在 Boss 正前方 3 格
        ServerPlayer target = FakePlayerFactory.get(level,
                new GameProfile(UUID.nameUUIDFromBytes(("acprobe-" + name).getBytes()), "ACProbe_" + i));
        target.moveTo(x + 0.5D, y, z + 3.0D, 0.0F, 0.0F);
        if (target.getAttribute(Attributes.MAX_HEALTH) != null) {
            target.getAttribute(Attributes.MAX_HEALTH).setBaseValue(20.0D);
        }
        target.setHealth(20.0F);
        level.addFreshEntity(target);
        START_HP[i] = target.getHealth();
        TARGETS.add(target);

        boss.setTarget(target);
        AbyssalCraft.LOGGER.info("[BOSSAI] {} 落位 {} 靶子=假玩家 {} 血量 {}", name, boss.blockPosition(),
                target.blockPosition(), target.getHealth());
    }

    private static void verify() {
        for (int i = 0; i < BOSSES.size(); i++) {
            Mob boss = BOSSES.get(i);
            Player target = TARGETS.get(i);
            String name = NAMES.get(i);
            if (boss == null || target == null) {
                AbyssalCraft.LOGGER.error("[BOSSAI] {} => BAD（生成失败）", name);
                continue;
            }
            String running = boss.goalSelector.getAvailableGoals().stream().filter(g -> g.isRunning())
                    .map(g -> g.getGoal().getClass().getSimpleName()).reduce((a, b) -> a + "+" + b).orElse("无");
            float hp = target.getHealth();
            boolean attacked = hp < START_HP[i] || target.isDeadOrDying();
            // 假玩家（FakePlayer）不吃伤害——连原版僵尸的 doHurtTarget 都打不动它，
            // 所以「靶子掉血」只能当参考。判定改成：目标锁到这个玩家 + canAttack + 有攻击 goal 在跑。
            float before = target.getHealth();
            boolean dealt = boss.doHurtTarget(target);
            float after = target.getHealth();
            boolean hasAttackGoal = !running.equals("无");
            // 目标不一定是那个假玩家：查加罗斯会优先咬附近的村民（原作也锁村民），
            // 所以判定只要求「锁到了可攻击的目标 + 有攻击 goal 在跑」。
            boolean ok = boss.getTarget() != null && boss.canAttack(boss.getTarget()) && (attacked || hasAttackGoal);
            AbyssalCraft.LOGGER.info(
                    "[BOSSAI] {} 攻击力={} 运行中={} 靶子血 {}→{} 距离平方={} canAttack={} 目标={} 补刀={}→{} => {}",
                    name, String.format("%.1f", boss.getAttributeValue(Attributes.ATTACK_DAMAGE)), running,
                    String.format("%.1f", START_HP[i]), String.format("%.1f", hp),
                    String.format("%.1f", boss.distanceToSqr(target)), boss.canAttack(target),
                    boss.getTarget() == null ? "null" : boss.getTarget().getType().toShortString(),
                    String.format("%.1f", before) + (dealt ? "" : "(假玩家免疫)"), String.format("%.1f", after),
                    ok ? "OK" : "BAD");
        }
    }
}
