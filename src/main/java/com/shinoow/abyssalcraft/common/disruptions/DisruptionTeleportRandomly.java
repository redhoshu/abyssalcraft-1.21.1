package com.shinoow.abyssalcraft.common.disruptions;

import java.util.List;

import com.shinoow.abyssalcraft.api.energy.disruption.DisruptionEntry;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * 随机传送（原作 {@code DisruptionTeleportRandomly}）：把每个附近玩家甩到 ±32 水平、±32 垂直的随机点。
 * <p>
 * 落点校验照抄原版末影人传送：先往下找到能站的地面，再要求“碰撞箱无阻挡且不泡在液体里”，
 * 否则退回原位。原作会发 {@code EnderTeleportEvent}，NeoForge 无等价事件，略过。
 */
public class DisruptionTeleportRandomly extends DisruptionEntry {

    public DisruptionTeleportRandomly() {
        super("randomTeleport", null);
    }

    @Override
    public void disrupt(ServerLevel level, BlockPos pos, List<ServerPlayer> players) {
        for (ServerPlayer player : players) {
            teleportRandomly(player, level);
        }
    }

    protected boolean teleportRandomly(ServerPlayer player, ServerLevel level) {
        double x = player.getX() + (level.getRandom().nextDouble() - 0.5D) * 64.0D;
        double y = player.getY() + (level.getRandom().nextInt(64) - 32);
        double z = player.getZ() + (level.getRandom().nextDouble() - 0.5D) * 64.0D;
        return teleportTo(x, y, z, player, level);
    }

    protected boolean teleportTo(double targetX, double targetY, double targetZ, ServerPlayer player, ServerLevel level) {
        double oldX = player.getX();
        double oldY = player.getY();
        double oldZ = player.getZ();

        player.setPos(targetX, targetY, targetZ);

        boolean ok = false;
        BlockPos probe = BlockPos.containing(player.getX(), player.getY(), player.getZ());
        if (level.isLoaded(probe)) {
            boolean ground = false;
            while (!ground && probe.getY() > level.getMinBuildHeight()) {
                BlockPos below = probe.below();
                BlockState state = level.getBlockState(below);
                if (!state.getCollisionShape(level, below).isEmpty()) {
                    ground = true;
                } else {
                    player.setPos(player.getX(), player.getY() - 1.0D, player.getZ());
                    probe = below;
                }
            }
            if (ground) {
                player.setPos(player.getX(), player.getY(), player.getZ());
                if (level.noCollision(player) && !level.containsAnyLiquid(player.getBoundingBox())) {
                    ok = true;
                }
            }
        }

        if (!ok) {
            player.setPos(oldX, oldY, oldZ);
            player.connection.teleport(oldX, oldY, oldZ, player.getYRot(), player.getXRot());
            return false;
        }

        // 轨迹粒子：从旧位置到新位置插 128 个点
        Vec3 from = new Vec3(oldX, oldY, oldZ);
        Vec3 to = new Vec3(player.getX(), player.getY(), player.getZ());
        for (int i = 0; i < 128; ++i) {
            double t = i / 127.0D;
            double px = from.x + (to.x - from.x) * t + (level.getRandom().nextDouble() - 0.5D) * player.getBbWidth() * 2.0D;
            double py = from.y + (to.y - from.y) * t + level.getRandom().nextDouble() * player.getBbHeight();
            double pz = from.z + (to.z - from.z) * t + (level.getRandom().nextDouble() - 0.5D) * player.getBbWidth() * 2.0D;
            float vx = (level.getRandom().nextFloat() - 0.5F) * 0.2F;
            float vy = (level.getRandom().nextFloat() - 0.5F) * 0.2F;
            float vz = (level.getRandom().nextFloat() - 0.5F) * 0.2F;
            level.sendParticles(ParticleTypes.PORTAL, px, py, pz, 1, vx, vy, vz, 0.0D);
        }

        level.playSound(null, oldX, oldY, oldZ, SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1.0F, 1.0F);
        player.playNotifySound(SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1.0F, 1.0F);
        player.connection.teleport(player.getX(), player.getY(), player.getZ(), player.getYRot(), player.getXRot());
        return true;
    }
}
