package com.shinoow.abyssalcraft.common.spell;

import java.util.Set;

import com.shinoow.abyssalcraft.api.spell.ScrollType;
import com.shinoow.abyssalcraft.registry.ACBlocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

/**
 * 第 97 批探针（{@code -Pspell97probe=true}）：14 道法术的几何与目标判定。
 * <p>
 * 重点核对三处原作细节：①矿采的平面宽度 {@code 2q+3}、外圈 {@code 2q+5}；
 * ②内圈里「可置换」方块只被挖掉（不掉落、不变成 result），置换只发生在外圈；
 * ③塞壬之歌对野生可驯服生物同样生效（原作判据是 {@code !isOwner(player)}）。
 */
@EventBusSubscriber
public final class Spell97Probe {

    private static final int[] OK = {0};
    private static final int[] BAD = {0};
    private static final String TAG = "[T97] ";

    /** 实验场地：一块高空平台，墙在 z=-4，玩家站 (0.5,100,0.5) 朝北。 */
    private static final int Y = 100;
    private static final int WALL_Z = -4;

    private Spell97Probe() {}

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        if (!Boolean.getBoolean("abyssalcraft.spell97probe")) {
            return;
        }
        MinecraftServer server = event.getServer();
        ServerLevel level = server.overworld();
        level.setChunkForced(0, 0, true);
        level.setChunkForced(-1, -1, true);
        FakePlayer player = FakePlayerFactory.getMinecraft(level);

        geometry();
        mining(level, player);
        // 新生成的实体在同 tick 的实体检索里看不到，塞壬之歌那组放到几 tick 后再跑
        prepareWolf(level, player);

        SERVER = server;
        LEVEL = level;
        PLAYER = player;
        TICKS = 0;
    }

    private static MinecraftServer SERVER;
    private static ServerLevel LEVEL;
    private static FakePlayer PLAYER;
    private static Wolf WOLF;
    private static int TICKS;

    @SubscribeEvent
    public static void onServerTick(net.neoforged.neoforge.event.tick.ServerTickEvent.Post event) {
        if (!Boolean.getBoolean("abyssalcraft.spell97probe") || LEVEL == null) {
            return;
        }
        if (event.getServer() != SERVER) {
            return;
        }
        if (++TICKS < 5) {
            return;
        }
        sirensSong(LEVEL, PLAYER);
        System.out.println(TAG + "===== checked=" + OK[0] + " diff=" + BAD[0] + " =====");
        LEVEL = null;
    }

    // ------------------------------------------------------------ 1. 平面几何

    private static void geometry() {
        BlockPos origin = BlockPos.ZERO;
        check("basic inner 9", positions(origin, ScrollType.BASIC) == 9, "" + positions(origin, ScrollType.BASIC));
        check("lesser inner 25", positions(origin, ScrollType.LESSER) == 25, "" + positions(origin, ScrollType.LESSER));
        check("moderate inner 49", positions(origin, ScrollType.MODERATE) == 49,
                "" + positions(origin, ScrollType.MODERATE));
        check("greater inner 81", positions(origin, ScrollType.GREATER) == 81,
                "" + positions(origin, ScrollType.GREATER));

        check("basic outer 16", outer(origin, ScrollType.BASIC) == 16, "" + outer(origin, ScrollType.BASIC));
        check("greater outer 40", outer(origin, ScrollType.GREATER) == 40, "" + outer(origin, ScrollType.GREATER));
    }

    private static int positions(BlockPos pos, ScrollType q) {
        Set<BlockPos> set = SpellKind.positions(pos, Direction.NORTH, q);
        return set.size();
    }

    private static int outer(BlockPos pos, ScrollType q) {
        Set<BlockPos> set = SpellKind.outerPositions(pos, Direction.NORTH, q);
        return set.size();
    }

    // ------------------------------------------------------------ 2. 矿采的真实方块行为

    private static void mining(ServerLevel level, FakePlayer player) {
        clear(level, player);
        // 平台 + 墙：整面 darkstone（remains → 固体岩浆），内圈中心与左侧放黑石圆石
        for (int x = -4; x <= 4; x++) {
            for (int z = -6; z <= 2; z++) {
                level.setBlockAndUpdate(new BlockPos(x, Y - 1, z), Blocks.STONE.defaultBlockState());
                level.setBlockAndUpdate(new BlockPos(x, Y, z), Blocks.AIR.defaultBlockState());
            }
        }
        for (int x = -3; x <= 3; x++) {
            for (int y = Y - 3; y <= Y + 3; y++) {
                level.setBlockAndUpdate(new BlockPos(x, y, WALL_Z), ACBlocks.DARKSTONE.get().defaultBlockState());
            }
        }

        BlockPos center = new BlockPos(0, Y, WALL_Z);
        BlockPos innerNeighbour = new BlockPos(1, Y, WALL_Z);
        BlockPos outerRing = new BlockPos(2, Y, WALL_Z);
        // 内圈里的圆石（result 非空）：应被挖掉
        level.setBlockAndUpdate(center, ACBlocks.DARKSTONE_COBBLESTONE.get().defaultBlockState());
        // 内圈里的普通原石：应被炼成固体岩浆
        level.setBlockAndUpdate(innerNeighbour, ACBlocks.DARKSTONE.get().defaultBlockState());
        // 外圈里的圆石：应被置换回原石
        level.setBlockAndUpdate(outerRing, ACBlocks.DARKSTONE_COBBLESTONE.get().defaultBlockState());

        player.moveTo(0.5D, Y, 0.5D, 180.0F, 0.0F);
        player.setYRot(180.0F);
        player.setXRot(0.0F);
        boolean cast = SpellKind.MINING.cast(player, ScrollType.BASIC);
        check("mining cast", cast, "returned false");

        check("inner cobble destroyed",
                level.getBlockState(center).isAir(), "" + level.getBlockState(center));
        check("inner darkstone melts",
                level.getBlockState(innerNeighbour).is(ACBlocks.SOLID_LAVA.get()),
                "" + level.getBlockState(innerNeighbour));
        check("outer cobble becomes stone",
                level.getBlockState(outerRing).is(ACBlocks.DARKSTONE.get()),
                "" + level.getBlockState(outerRing));

        // 复原，别把实验方块留给后续探针
        for (int x = -4; x <= 4; x++) {
            for (int z = -6; z <= 2; z++) {
                level.setBlockAndUpdate(new BlockPos(x, Y - 1, z), Blocks.AIR.defaultBlockState());
            }
        }
        for (int x = -3; x <= 3; x++) {
            for (int y = Y - 3; y <= Y + 3; y++) {
                level.setBlockAndUpdate(new BlockPos(x, y, WALL_Z), Blocks.AIR.defaultBlockState());
            }
        }
    }

    // ------------------------------------------------------------ 3. 塞壬之歌对野生生物

    private static void prepareWolf(ServerLevel level, FakePlayer player) {
        clear(level, player);
        player.moveTo(0.5D, Y, 0.5D, 180.0F, 0.0F);
        player.setYRot(180.0F);
        player.setXRot(0.0F);

        Wolf wild = EntityType.WOLF.create(level);
        if (wild == null) {
            check("wolf spawned", false, "create returned null");
            return;
        }
        wild.moveTo(0.5D, Y, -3.5D, 0.0F, 0.0F);
        wild.setTame(false, false);
        wild.setOwnerUUID(null);
        level.addFreshEntity(wild);
        WOLF = wild;
    }

    private static void sirensSong(ServerLevel level, FakePlayer player) {
        Wolf wild = WOLF;
        if (wild == null) {
            return;
        }
        player.moveTo(0.5D, Y, 0.5D, 180.0F, 0.0F);
        player.setYRot(180.0F);
        // 狼只有 0.85 格高，平视射线（眼高 1.62）够不到，俯 10 度让射线落进狼的包围盒
        player.setXRot(10.0F);

        boolean cast = SpellKind.SIRENS_SONG.cast(player, ScrollType.LESSER);
        check("sirens cast on wild wolf", cast, "returned false");
        check("wild wolf tamed", wild.isTame(), "still untamed");
        check("wolf owner is player", player.getUUID().equals(wild.getOwnerUUID()),
                String.valueOf(wild.getOwnerUUID()));
        check("wolf healed", wild.getHealth() == wild.getMaxHealth(),
                wild.getHealth() + "/" + wild.getMaxHealth());

        wild.discard();
    }

    // ------------------------------------------------------------ 工具

    private static void clear(ServerLevel level, FakePlayer player) {
        for (int x = -6; x <= 6; x++) {
            for (int z = -8; z <= 4; z++) {
                level.setBlockAndUpdate(new BlockPos(x, Y - 1, z), Blocks.STONE.defaultBlockState());
                for (int y = Y; y <= Y + 4; y++) {
                    level.setBlockAndUpdate(new BlockPos(x, y, z), Blocks.AIR.defaultBlockState());
                }
            }
        }
        player.setDeltaMovement(0.0D, 0.0D, 0.0D);
        player.resetFallDistance();
    }

    private static void check(String name, boolean ok, String actual) {
        if (ok) {
            OK[0]++;
        } else {
            BAD[0]++;
            System.out.println(TAG + "[DIFF] " + name + " actual=" + actual);
        }
    }
}
