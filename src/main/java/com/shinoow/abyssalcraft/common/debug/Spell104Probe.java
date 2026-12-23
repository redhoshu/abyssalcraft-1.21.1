package com.shinoow.abyssalcraft.common.debug;

import com.shinoow.abyssalcraft.common.spell.SpellKind;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

/**
 * 第 104 批探针（{@code -Pspell104probe=true}）：放逐法术的传送语义。
 * <p>
 * 原作 {@code TeleportHostilesSpell#teleportTo}：
 * <ol>
 *   <li>post {@code EnderTeleportEvent}，被取消就放弃；</li>
 *   <li>从落点向下找地面（{@code pos.down()} 的材质 {@code blocksMovement}），找不到就还原；</li>
 *   <li>落点碰撞箱必须为空、且不沾液体，否则还原；</li>
 *   <li>成功后沿「旧坐标 → 新坐标」撒 <b>128</b> 颗传送门粒子并播两端音效。</li>
 * </ol>
 */
@EventBusSubscriber
public final class Spell104Probe {

    private static final int[] OK = {0};
    private static final int[] BAD = {0};

    private Spell104Probe() {}

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        if (!Boolean.getBoolean("abyssalcraft.spell104probe")) {
            return;
        }
        MinecraftServer server = event.getServer();
        var level = server.overworld();

        Method teleportTo;
        try {
            teleportTo = SpellKind.class.getDeclaredMethod("teleportTo", Mob.class,
                    net.minecraft.server.level.ServerLevel.class,
                    double.class, double.class, double.class,
                    double.class, double.class, double.class);
            teleportTo.setAccessible(true);
        } catch (Exception e) {
            check("teleportTo reachable", false, "" + e);
            log("===== checked=" + OK[0] + " diff=" + BAD[0] + " =====");
            return;
        }

        // 造一块 5×5 的石台（y=99），落点选台面正上方（ty=100）
        BlockPos center = new BlockPos(40, 99, 40);
        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -4; dz <= 4; dz++) {
                level.setBlockAndUpdate(center.offset(dx, 0, dz), Blocks.STONE.defaultBlockState());
            }
        }

        Mob mob = EntityType.ZOMBIE.create(level);
        if (mob == null) {
            check("zombie created", false, "null");
            log("===== checked=" + OK[0] + " diff=" + BAD[0] + " =====");
            return;
        }
        mob.moveTo(40.5D, 100.0D, 40.5D, 0.0F, 0.0F);
        mob.setPos(40.5D, 100.0D, 40.5D);
        level.addFreshEntity(mob);

        // --- 正常落点：台面上方，应当成功且贴到目标 ---
        boolean ok = invoke(teleportTo, mob, level, 42.5D, 100.0D, 42.5D, 40.5D, 100.0D, 40.5D);
        check("normal teleport returns true", ok, "" + ok);
        check("normal teleport moved", Math.abs(mob.getX() - 42.5D) < 0.6D && Math.abs(mob.getZ() - 42.5D) < 0.6D,
                mob.getX() + "," + mob.getZ());
        check("normal teleport stays above platform", mob.getY() >= 99.9D && mob.getY() < 100.6D,
                "" + mob.getY());

        // --- 未加载区块：应当失败并还原 ---
        double beforeX = mob.getX();
        double beforeY = mob.getY();
        double beforeZ = mob.getZ();
        boolean far = invoke(teleportTo, mob, level, 4_000_000.0D, 100.0D, 4_000_000.0D,
                beforeX, beforeY, beforeZ);
        check("unloaded target returns false", !far, "" + far);
        check("unloaded target restored", Math.abs(mob.getX() - beforeX) < 0.01D
                && Math.abs(mob.getY() - beforeY) < 0.01D
                && Math.abs(mob.getZ() - beforeZ) < 0.01D,
                mob.getX() + "," + mob.getY() + "," + mob.getZ());

        // --- 落点埋在方块里：noCollision 为假，应当失败并还原 ---
        double bx = mob.getX();
        double by = mob.getY();
        double bz = mob.getZ();
        boolean buried = invoke(teleportTo, mob, level, 40.5D, 99.0D, 40.5D, bx, by, bz);
        check("buried target returns false", !buried, "" + buried);
        check("buried target restored", Math.abs(mob.getX() - bx) < 0.01D
                && Math.abs(mob.getY() - by) < 0.01D, mob.getY() + "");

        mob.discard();

        // --- 源码锚点：128 颗粒子、64/96 两段范围、20 次重试 ---
        Path src = Path.of("src", "main", "java", "com", "shinoow", "abyssalcraft", "common", "spell",
                "SpellKind.java");
        if (!Files.exists(src)) {
            src = Path.of("..", "src", "main", "java", "com", "shinoow", "abyssalcraft", "common", "spell",
                    "SpellKind.java");
        }
        if (Files.exists(src)) {
            try {
                String text = Files.readString(src);
                check("128 portal particles", text.contains("l < 128"), "missing");
                check("first radius 64", text.contains("* 64.0D"), "missing");
                check("retry radius 96", text.contains("* 96.0D"), "missing");
                check("20 retries", text.contains("tries == 20"), "missing");
                check("no randomTeleport shortcut", !text.contains("randomTeleport(x, y, z, true)"), "still there");
            } catch (Exception e) {
                check("source readable", false, "" + e);
            }
        } else {
            log("[SKIP] 找不到 SpellKind.java，跳过源码锚点");
        }

        log("===== checked=" + OK[0] + " diff=" + BAD[0] + " =====");
    }

    private static boolean invoke(Method method, Mob mob, Object level,
                                  double tx, double ty, double tz,
                                  double ox, double oy, double oz) {
        try {
            return (Boolean) method.invoke(null, mob, level, tx, ty, tz, ox, oy, oz);
        } catch (Exception e) {
            log("[WARN] invoke failed: " + e);
            return false;
        }
    }

    private static void check(String name, boolean ok, String actual) {
        if (ok) {
            OK[0]++;
        } else {
            BAD[0]++;
            log("[DIFF] " + name + " actual=" + actual);
        }
    }

    private static void log(String message) {
        System.out.println("[T104] " + message);
    }
}
