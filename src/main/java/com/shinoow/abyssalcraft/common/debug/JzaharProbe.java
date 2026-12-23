package com.shinoow.abyssalcraft.common.debug;

import com.mojang.authlib.GameProfile;
import com.shinoow.abyssalcraft.AbyssalCraft;
import com.shinoow.abyssalcraft.common.entity.boss.EntityJzahar;
import com.shinoow.abyssalcraft.registry.ACEntities;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.GameType;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * 查扎哈尔「创造模式反应」自检探针（只在 {@code -Dabyssalcraft.jzaharprobe=true} 时生效）。
 * <p>
 * 用一个创造模式假玩家贴到 5 格内，验证两件事：
 * <ol>
 *   <li>贴脸吐槽的 1200 tick 冷却确实被点亮（{@code talkTimer}）</li>
 *   <li>被创造模式玩家攻击时「打破第四面墙」会真的把对方打死</li>
 * </ol>
 */
@EventBusSubscriber(modid = AbyssalCraft.MOD_ID, value = net.neoforged.api.distmarker.Dist.DEDICATED_SERVER)
public final class JzaharProbe {

    private static final boolean ENABLED = Boolean.getBoolean("abyssalcraft.jzaharprobe");

    private static EntityJzahar jzahar;
    private static FakePlayer player;
    private static int startedTick = -1;
    private static int nextHit = 40;
    private static int hits;
    private static boolean tauntLogged;
    private static boolean fourthWall;

    private JzaharProbe() {}

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        if (!ENABLED) {
            return;
        }
        MinecraftServer server = event.getServer();
        ServerLevel level = server.overworld();
        BlockPos spawn = level.getSharedSpawnPos();
        BlockPos at = spawn.offset(6, 0, 6);

        Entity entity = ACEntities.JZAHAR.get().create(level);
        if (!(entity instanceof EntityJzahar boss)) {
            AbyssalCraft.LOGGER.error("[JZPROBE] 查扎哈尔创建失败");
            return;
        }
        boss.moveTo(at.getX() + 0.5D, level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, at.getX(), at.getZ()), at.getZ() + 0.5D, 0.0F, 0.0F);
        level.addFreshEntity(boss);
        jzahar = boss;

        player = FakePlayerFactory.get(level, new GameProfile(UUID.nameUUIDFromBytes("jzaharprobe".getBytes()), "JzaharProbe"));
        player.getAbilities().instabuild = true;
        player.getAbilities().flying = false;
        player.moveTo(boss.getX() + 2.0D, boss.getY(), boss.getZ() + 2.0D, 0.0F, 0.0F);
        level.addFreshEntity(player);
        player.setGameMode(GameType.CREATIVE);

        startedTick = server.getTickCount();
        AbyssalCraft.LOGGER.info("[JZPROBE] 已布场：查扎哈尔 @{} 假玩家创造模式 @{}",
                boss.blockPosition(), player.blockPosition());
    }

    @SubscribeEvent
    public static void onTick(ServerTickEvent.Post event) {
        if (!ENABLED || jzahar == null || player == null || startedTick < 0) {
            return;
        }
        MinecraftServer server = event.getServer();
        int t = server.getTickCount() - startedTick;

        if (!tauntLogged && jzahar.debugTalkTimer() > 0) {
            tauntLogged = true;
            AbyssalCraft.LOGGER.info("[JZPROBE] 贴脸吐槽已触发 talkTimer={}", jzahar.debugTalkTimer());
        }

        // 每 20 tick（无敌帧解除后）打一下，最多 30 下
        if (t >= nextHit && hits < 30 && player.isAlive()) {
            nextHit = t + 20;
            hits++;
            boolean creative = player.isCreative();
            jzahar.hurt(jzahar.damageSources().playerAttack(player), 40.0F);
            float hp = jzahar.getHealth();
            AbyssalCraft.LOGGER.info("[JZPROBE] 第 {} 刀 creative={} 玩家血量={} 假玩家血量={}",
                    hits, creative, String.format("%.1f", hp), String.format("%.1f", player.getHealth()));
            if (creative && !player.isCreative()) {
                fourthWall = true;
                AbyssalCraft.LOGGER.info("[JZPROBE] 第四面墙触发：创造模式被切成 {}，命中次数={}",
                        player.gameMode.getGameModeForPlayer(), hits);
            }
        }

        if (t > 700) {
            boolean ok = tauntLogged && fourthWall;
            AbyssalCraft.LOGGER.info("[JZPROBE] 结论={} 吐槽={} 抢模式={}",
                    ok ? "PASS" : "FAIL", tauntLogged, fourthWall);
            jzahar = null;
            player = null;
            server.halt(false);
        }
    }
}
