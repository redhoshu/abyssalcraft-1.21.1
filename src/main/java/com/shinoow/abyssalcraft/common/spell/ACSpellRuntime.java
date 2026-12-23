package com.shinoow.abyssalcraft.common.spell;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * 新增法术需要的「跨 tick」运行时：矿工卷轴的逐层挖掘、自由卷轴的限时创造飞行。
 * <p>
 * 原作的 14 道法术全部是瞬时生效，因此没有这套东西；这两道是用户额外要求的内容，
 * 效果天然需要延续数个 tick，所以单独抽一个每 tick 调度的容器，不去污染 {@link SpellKind} 的瞬时语义。
 * <p>
 * 由 {@code AbyssalCraft} 在 NeoForge 事件总线上注册 {@link #onServerTick} / {@link #onPlayerLogin}。
 */
public final class ACSpellRuntime {

    /** 矿工卷轴立方体边长。 */
    public static final int MINER_SIZE = 16;
    /** 每层之间的间隔（tick）。16 层 × 2 = 32 tick = 1.6 秒，留出余量仍在 2 秒内。 */
    private static final int LAYER_INTERVAL = 2;

    private static final List<MiningJob> MINING = new ArrayList<>();
    private static final Map<UUID, FlightGrant> FLIGHT = new HashMap<>();

    private ACSpellRuntime() {}

    // ------------------------------------------------------------------ 矿工卷轴

    /** 一次进行中的挖掘。逐层推进，不占用主线程一次算完，避免 4096 个方块瞬间结算卡服。 */
    private static final class MiningJob {
        final ServerLevel level;
        final BlockPos origin;
        final Direction facing;
        final @org.jetbrains.annotations.Nullable UUID owner;
        int layer;
        int waitTicks;

        MiningJob(ServerLevel level, BlockPos origin, Direction facing, @org.jetbrains.annotations.Nullable UUID owner) {
            this.level = level;
            this.origin = origin;
            this.facing = facing;
            this.owner = owner;
        }
    }

    /** 登记一次 16×16×16 挖掘，从下一 tick 开始逐层推进。 */
    public static void scheduleMining(ServerLevel level, BlockPos origin, Direction facing,
                                       @org.jetbrains.annotations.Nullable ServerPlayer owner) {
        MINING.add(new MiningJob(level, origin.immutable(), facing, owner == null ? null : owner.getUUID()));
        level.playSound(null, origin, SoundEvents.ENDER_DRAGON_GROWL, SoundSource.PLAYERS, 0.6F, 1.6F);
    }

    /** 还有多少层没挖完（探针用）。 */
    public static int pendingLayers() {
        int left = 0;
        for (MiningJob job : MINING) {
            left += MINER_SIZE - job.layer;
        }
        return left;
    }

    /** 清空所有进行中的作业（探针在两次用例之间调用，避免上一轮的方块影响下一轮）。 */
    public static void clearAll() {
        MINING.clear();
        FLIGHT.clear();
    }

    private static void mineLayer(MiningJob job) {
        ServerLevel level = job.level;
        ServerPlayer owner = job.owner == null ? null : level.getServer().getPlayerList().getPlayer(job.owner);
        BlockPos center = job.origin.relative(job.facing, job.layer);
        Direction.Axis axis = job.facing.getAxis();
        int half = MINER_SIZE / 2;
        int broken = 0;
        for (int a = -half; a < half; a++) {
            for (int b = -half; b < half; b++) {
                BlockPos pos = switch (axis) {
                    case X -> center.offset(0, a, b);
                    case Y -> center.offset(a, 0, b);
                    case Z -> center.offset(a, b, 0);
                };
                if (!level.isLoaded(pos)) {
                    continue;
                }
                BlockState state = level.getBlockState(pos);
                if (state.isAir() || state.is(Blocks.BEDROCK)) {
                    continue;
                }
                // 硬度 < 0 = 不可破坏（基岩、屏障、命令方块一类），一并跳过。
                if (state.getDestroySpeed(level, pos) < 0.0F) {
                    continue;
                }
                if (owner != null && !owner.isCreative() && !level.mayInteract(owner, pos)) {
                    continue;
                }
                level.destroyBlock(pos, true, owner);
                ++broken;
            }
        }
        if (broken > 0) {
            level.playSound(null, center, SoundEvents.STONE_BREAK, SoundSource.PLAYERS, 0.8F, 0.6F);
            level.sendParticles(ParticleTypes.EXPLOSION, center.getX() + 0.5D, center.getY() + 0.5D,
                    center.getZ() + 0.5D, Math.min(6, broken / 16 + 1), 4.0D, 4.0D, 4.0D, 0.0D);
        }
    }

    // ------------------------------------------------------------------ 自由卷轴

    /**
     * 一次限时飞行授权，到期把 mayfly / flyingSpeed 还原成施法前的值。
     * <p>
     * 这里直接持有玩家对象：授权最长 5 分钟，持有引用不会泄漏；换成「每 tick 从 PlayerList 查」
     * 则会在玩家下线的那一瞬间查不到人，导致这次授权被丢弃、abilities 停在 0.2 上无法回收。
     */
    private static final class FlightGrant {
        final ServerPlayer player;
        final float oldSpeed;
        final boolean oldMayfly;
        int remaining;

        FlightGrant(ServerPlayer player, float oldSpeed, boolean oldMayfly, int remaining) {
            this.player = player;
            this.oldSpeed = oldSpeed;
            this.oldMayfly = oldMayfly;
            this.remaining = remaining;
        }
    }

    /** 授予创造飞行：mayfly 打开、飞行速度换成给定值，到期自动还原。 */
    public static void grantFlight(ServerPlayer player, int ticks, float flyingSpeed) {
        var abilities = player.getAbilities();
        FlightGrant grant = FLIGHT.get(player.getUUID());
        if (grant == null) {
            grant = new FlightGrant(player, abilities.getFlyingSpeed(), abilities.mayfly, ticks);
            FLIGHT.put(player.getUUID(), grant);
        }
        // 重复施放只刷新时长，保留最初那份"施法前"快照，避免把 0.2 当成原值还原。
        grant.remaining = ticks;
        abilities.mayfly = true;
        abilities.setFlyingSpeed(flyingSpeed);
        player.onUpdateAbilities();
    }

    /** 剩余飞行 tick；-1 表示没有授权（探针用）。 */
    public static int flightRemaining(ServerPlayer player) {
        FlightGrant grant = FLIGHT.get(player.getUUID());
        return grant == null ? -1 : grant.remaining;
    }

    // ------------------------------------------------------------------ 每 tick 调度

    public static void onServerTick(ServerTickEvent.Post event) {
        if (MINING.isEmpty() && FLIGHT.isEmpty()) {
            return;
        }
        MinecraftServer server = event.getServer();

        Iterator<MiningJob> it = MINING.iterator();
        while (it.hasNext()) {
            MiningJob job = it.next();
            if (job.waitTicks-- > 0) {
                continue;
            }
            job.waitTicks = LAYER_INTERVAL - 1;
            if (job.level.getServer() == null) {
                it.remove();
                continue;
            }
            mineLayer(job);
            if (++job.layer >= MINER_SIZE) {
                BlockPos end = job.origin.relative(job.facing, MINER_SIZE - 1);
                job.level.playSound(null, end, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.PLAYERS, 1.0F, 1.2F);
                it.remove();
            }
        }

        Iterator<Map.Entry<UUID, FlightGrant>> fit = FLIGHT.entrySet().iterator();
        while (fit.hasNext()) {
            Map.Entry<UUID, FlightGrant> entry = fit.next();
            FlightGrant grant = entry.getValue();
            ServerPlayer player = grant.player;
            if (player == null) {
                fit.remove();
                continue;
            }
            if (--grant.remaining > 0) {
                continue;
            }
            var abilities = player.getAbilities();
            abilities.mayfly = grant.oldMayfly;
            abilities.setFlyingSpeed(grant.oldSpeed);
            if (!abilities.mayfly) {
                abilities.flying = false;
            }
            player.onUpdateAbilities();
            player.displayClientMessage(
                    net.minecraft.network.chat.Component.translatable("spell.abyssalcraft.freedom.expired"), true);
            fit.remove();
        }
    }

    /**
     * 登录兜底：非创造/旁观却带着 mayfly 的玩家，说明上一次的飞行授权没来得及回收
     * （服务器在飞行途中关服），这里直接关掉，避免出现永久飞行漏洞。
     */
    public static void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        if (FLIGHT.containsKey(player.getUUID())) {
            return;
        }
        var abilities = player.getAbilities();
        if (abilities.mayfly && !player.isCreative() && !player.isSpectator()) {
            abilities.mayfly = false;
            abilities.flying = false;
            abilities.setFlyingSpeed(0.05F);
            player.onUpdateAbilities();
        }
    }
}



