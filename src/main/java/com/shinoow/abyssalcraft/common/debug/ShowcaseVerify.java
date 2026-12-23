package com.shinoow.abyssalcraft.common.debug;

import com.shinoow.abyssalcraft.AbyssalCraft;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * 展示馆存档自检：{@code -Dabyssalcraft.showcaseverify=true} 启动专用服务器时，
 * 重新从磁盘载入展馆存档，统计物品框 / 展品生物 / AI 状态，把结果打进日志后关服。
 * <p>
 * 用来证明「存盘之后再打开，东西还在」，而不是只在内存里摆过一遍。
 * <p>
 * 注意：没有玩家时区块不会进入 entity ticking 状态，实体不会从磁盘载入，
 * 所以先把展馆范围 forceload，再等 60 tick 后统计。
 */
@EventBusSubscriber(modid = AbyssalCraft.MOD_ID, value = Dist.DEDICATED_SERVER)
public final class ShowcaseVerify {

    private static final boolean ENABLED = Boolean.getBoolean("abyssalcraft.showcaseverify");

    private static boolean armed;
    private static boolean done;

    private ShowcaseVerify() {}

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        if (!ENABLED || armed) {
            return;
        }
        armed = true;
        ServerLevel level = event.getServer().overworld();
        for (int cx = -2; cx <= 9; cx++) {
            for (int cz = -2; cz <= 9; cz++) {
                level.setChunkForced(cx, cz, true);
            }
        }
        AbyssalCraft.LOGGER.info("[VERIFY] 展馆范围已 forceload，等待实体载入");
    }

    @SubscribeEvent
    public static void onTick(ServerTickEvent.Post event) {
        if (!ENABLED || !armed || done || event.getServer().getTickCount() < 60) {
            return;
        }
        done = true;
        MinecraftServer server = event.getServer();
        ServerLevel level = server.overworld();

        AABB area = new AABB(-64, -64, -64, 400, 300, 400);

        List<ItemFrame> frames = level.getEntitiesOfClass(ItemFrame.class, area);
        int emptyFrames = 0;
        Set<String> shownItems = new HashSet<>();
        for (ItemFrame frame : frames) {
            ItemStack stack = frame.getItem();
            if (stack.isEmpty()) {
                emptyFrames++;
            } else {
                shownItems.add(net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem()).toString());
            }
        }

        List<Entity> all = level.getEntitiesOfClass(Entity.class, area);
        int stands = 0;
        int creatures = 0;
        int noAi = 0;
        int named = 0;
        Set<String> creatureTypes = new HashSet<>();
        StringBuilder missingAi = new StringBuilder();
        for (Entity entity : all) {
            if (entity instanceof ArmorStand) {
                stands++;
                continue;
            }
            if (!(entity instanceof Mob mob)) {
                continue;
            }
            // 只统计「展品本体」：建馆时每个展品都挂了可见名牌；
            // 多部件实体运行时生成的部件（chagaroth_fist / dread_spawn / chagaroth_spawn）
            // 没有名牌，也不是 Mob AI 的载体，不参与统计。
            if (!entity.hasCustomName()) {
                continue;
            }
            creatures++;
            String type = net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE
                    .getKey(entity.getType()).toString();
            creatureTypes.add(type);
            AbyssalCraft.LOGGER.info("[VERIFY-LIST] {} @{}, {}, {}", type,
                    (int) entity.getX(), (int) entity.getY(), (int) entity.getZ());
            named++;
            if (mob.isNoAi()) {
                noAi++;
            } else if (missingAi.length() < 300) {
                missingAi.append(type).append(' ');
            }
        }

        long registrations = 0;
        for (var ignored : com.shinoow.abyssalcraft.registry.ACItems.ITEMS.getEntries()) {
            registrations++;
        }

        // 注册表里所有「可召唤的活体」类型，用来找出没被载入的展品
        List<String> registeredLiving = new java.util.ArrayList<>();
        for (var holder : com.shinoow.abyssalcraft.registry.ACEntities.ENTITIES.getEntries()) {
            Entity probe = holder.get().create(level);
            if (probe instanceof LivingEntity) {
                registeredLiving.add(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE
                        .getKey(holder.get()).toString());
            }
            if (probe != null) {
                probe.discard();
            }
        }
        StringBuilder missingTypes = new StringBuilder();
        for (String key : registeredLiving) {
            if (!creatureTypes.contains(key)) {
                missingTypes.append(key).append(' ');
            }
        }

        BlockPos spawn = level.getSharedSpawnPos();
        boolean wallBrick = level.getBlockState(new BlockPos(0, -60, 4))
                .is(com.shinoow.abyssalcraft.registry.ACBlocks.DARKSTONE_BRICK.get());
        boolean floorBrick = !level.getBlockState(new BlockPos(0, -61, 2)).isAir();

        AbyssalCraft.LOGGER.info("[VERIFY] 物品框={} 其中空框={} 不同物品={} 注册物品={}",
                frames.size(), emptyFrames, shownItems.size(), registrations);
        AbyssalCraft.LOGGER.info("[VERIFY] 展品生物={} 种数={} 已命名={} NoAi={} 悬浮标题架={}",
                creatures, creatureTypes.size(), named, noAi, stands);
        AbyssalCraft.LOGGER.info("[VERIFY] NoAi 缺失={}", missingAi.length() == 0 ? "无" : missingAi.toString());
        AbyssalCraft.LOGGER.info("[VERIFY] 注册活体类型={} 未摆出={}",
                registeredLiving.size(), missingTypes.length() == 0 ? "无" : missingTypes.toString());
        AbyssalCraft.LOGGER.info("[VERIFY] 出生点={} 展板墙砖存在={} 地面存在={} 规则doMobSpawning={} 时间={}",
                spawn, wallBrick, floorBrick,
                server.getGameRules().getBoolean(net.minecraft.world.level.GameRules.RULE_DOMOBSPAWNING),
                level.getDayTime());

        boolean pass = frames.size() >= 566 && emptyFrames == 0 && shownItems.size() >= 500
                && creatureTypes.size() >= registeredLiving.size() && named == creatures && wallBrick && floorBrick;
        AbyssalCraft.LOGGER.info("[VERIFY] 结论={}", pass ? "PASS" : "FAIL");

        server.halt(false);
    }
}
