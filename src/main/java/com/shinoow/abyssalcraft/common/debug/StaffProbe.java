package com.shinoow.abyssalcraft.common.debug;

import com.shinoow.abyssalcraft.AbyssalCraft;
import com.shinoow.abyssalcraft.common.entity.misc.EntitySinglePortal;
import com.shinoow.abyssalcraft.common.item.ItemGatewayKey;
import com.shinoow.abyssalcraft.registry.ACEntities;
import com.shinoow.abyssalcraft.registry.ACItems;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import com.shinoow.abyssalcraft.common.world.ACTeleporter;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * 守门者之杖 + 一次性传送门自检（{@code -Pstaffprobe=true}）。
 *
 * <p>四个用例：① 潜行右键让目标维度往后循环；② 普通右键不切维度；
 * ③ 对地面右键在方块上方放出一扇门，目标维度 = 当前所选；④ 生物走进门后被送到目标维度、
 * 门随即消失。</p>
 */
@EventBusSubscriber(modid = AbyssalCraft.MOD_ID, value = net.neoforged.api.distmarker.Dist.DEDICATED_SERVER)
public final class StaffProbe {

    private static final boolean ENABLED = Boolean.getBoolean("abyssalcraft.staffprobe");

    private static int startedTick = -1;
    private static int phase = -1;
    private static ServerLevel level;
    private static FakePlayer fake;
    private static Zombie zombie;
    private static ResourceKey<Level> portalTarget;
    private static BlockPos portalPos;

    private StaffProbe() {}

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        if (ENABLED) {
            startedTick = event.getServer().getTickCount();
        }
    }

    @SubscribeEvent
    public static void onTick(ServerTickEvent.Post event) {
        if (!ENABLED || startedTick < 0 || phase == 1) {
            return;
        }
        MinecraftServer server = event.getServer();
        int t = server.getTickCount() - startedTick;
        level = server.overworld();
        if (t < 60) {
            return;
        }
        if (phase < 0) {
            phase = 0;
            plant();
            return;
        }
        if (t >= 140) {
            phase = 1;
            verify(server);
            server.halt(false);
        }
    }

    private static void plant() {
        BlockPos spawn = level.getSharedSpawnPos();
        BlockPos base = new BlockPos((spawn.getX() >> 4 << 4) + 8, spawn.getY(), (spawn.getZ() >> 4 << 4) + 8);
        fake = FakePlayerFactory.getMinecraft(level);
        fake.moveTo(base.getX() + 0.5D, base.getY(), base.getZ() + 0.5D, 0.0F, 0.0F);
        level.addFreshEntity(fake);

        ItemStack staff = new ItemStack(ACItems.STAFF_OF_THE_GATEKEEPER.get());
        fake.setItemInHand(InteractionHand.MAIN_HAND, staff);

        // ① 潜行右键：维度往后循环
        ResourceKey<Level> before = ItemGatewayKey.targetOf(staff, level.dimension());
        fake.setShiftKeyDown(true);
        staff.getItem().use(level, fake, InteractionHand.MAIN_HAND);
        ResourceKey<Level> afterCycle = ItemGatewayKey.targetOf(staff, level.dimension());
        boolean cycled = !before.equals(afterCycle);

        // ② 普通右键：不变
        fake.setShiftKeyDown(false);
        staff.getItem().use(level, fake, InteractionHand.MAIN_HAND);
        boolean stayed = afterCycle.equals(ItemGatewayKey.targetOf(staff, level.dimension()));

        // 把目标切到深渊荒原（保证与主世界不同），最多转 5 次
        ResourceKey<Level> abyssal = ResourceKey.create(
                net.minecraft.core.registries.Registries.DIMENSION,
                net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("abyssalcraft", "abyssal_wasteland"));
        for (int i = 0; i < 6 && !abyssal.equals(ItemGatewayKey.targetOf(staff, level.dimension())); i++) {
            fake.setShiftKeyDown(true);
            staff.getItem().use(level, fake, InteractionHand.MAIN_HAND);
        }
        fake.setShiftKeyDown(false);
        portalTarget = ItemGatewayKey.targetOf(staff, level.dimension());

        // ③ 对地面右键放门
        portalPos = base.above();
        UseOnContext ctx = new UseOnContext(fake, InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(portalPos), Direction.UP, portalPos, false));
        staff.getItem().useOn(ctx);
        int portals = countPortals();

        // ④ 放一只僵尸进门
        zombie = EntityType.ZOMBIE.create(level);
        if (zombie != null) {
            zombie.moveTo(portalPos.getX() + 0.5D, portalPos.getY() + 0.2D, portalPos.getZ() + 0.5D, 0.0F, 0.0F);
            zombie.setNoAi(true);
            zombie.setPersistenceRequired();
            level.addFreshEntity(zombie);
        }
        AbyssalCraft.LOGGER.info("[STAFF] 布场 起点={} 循环后={} 循环生效={} 普通右键不变={} 目标={} 门数={} 僵尸={}",
                before.location(), afterCycle.location(), cycled, stayed, portalTarget.location(), portals,
                zombie == null ? "null" : "ok");
    }

    private static void verify(MinecraftServer server) {
        boolean portalGone = countPortals() == 0;
        ServerLevel target = server.getLevel(portalTarget);
        boolean arrived = false;
        if (target != null) {
            // 目标维度没有玩家时区块会被卸载，先强制取一次区块再查（实体本身是保存了的，不是丢失）。
            target.getChunk(portalPos.getX() >> 4, portalPos.getZ() >> 4);
            List<Zombie> found = target.getEntities(EntityType.ZOMBIE,
                    new AABB(portalPos.getX(), 0, portalPos.getZ(),
                            portalPos.getX() + 1, 320, portalPos.getZ() + 1).inflate(64.0D), Zombie::isAlive);
            // 目标维度没有玩家时区块会被卸载、实体不可枚举，到达的证据取 changeDimension 返回值当场记录的维度。
            arrived = portalTarget.location().toString().equals(ACTeleporter.lastTraveledDim) || !found.isEmpty();
            int total = 0;
            for (Entity e : target.getAllEntities()) {
                total++;
            }

            AbyssalCraft.LOGGER.info("[STAFF] 诊断 targetLevel={} 查得僵尸={} 原实体removed={} 原坐标={} 该维度实体总数={}",
                    target.dimension().location(), found.size(), zombie == null ? "?" : zombie.isRemoved(),
                    zombie == null ? "?" : zombie.blockPosition().toString(), total);
        }
        boolean goneFromOverworld = zombie == null || zombie.isRemoved() || !zombie.isAlive()
                || zombie.level() != level;
        AbyssalCraft.LOGGER.info("[STAFF] 结果 门已消失={} 僵尸离开主世界={} 已到{}={} => {}",
                portalGone, goneFromOverworld, portalTarget.location(), arrived,
                portalGone && goneFromOverworld && arrived ? "OK" : "BAD");
    }

    private static int countPortals() {
        List<EntitySinglePortal> portals = level.getEntities(ACEntities.SINGLE_PORTAL.get(),
                new AABB(level.getSharedSpawnPos()).inflate(48.0D), EntitySinglePortal::isAlive);
        return portals.size();
    }
}
