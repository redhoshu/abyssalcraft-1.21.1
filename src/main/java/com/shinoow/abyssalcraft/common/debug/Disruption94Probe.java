package com.shinoow.abyssalcraft.common.debug;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.shinoow.abyssalcraft.api.energy.DeityType;
import com.shinoow.abyssalcraft.api.energy.disruption.DisruptionEntry;
import com.shinoow.abyssalcraft.api.energy.disruption.DisruptionHandler;
import com.shinoow.abyssalcraft.api.energy.disruption.DisruptionPotion;
import com.shinoow.abyssalcraft.api.energy.disruption.DisruptionSpawn;
import com.shinoow.abyssalcraft.api.energy.disruption.DisruptionSwarm;
import com.shinoow.abyssalcraft.api.energy.disruption.Disruptions;
import com.shinoow.abyssalcraft.common.disruptions.DisruptionAnimalCorruption;
import com.shinoow.abyssalcraft.common.disruptions.DisruptionDisplaceEntities;
import com.shinoow.abyssalcraft.common.disruptions.DisruptionDrainNearbyPE;
import com.shinoow.abyssalcraft.common.disruptions.DisruptionFamine;
import com.shinoow.abyssalcraft.common.disruptions.DisruptionFire;
import com.shinoow.abyssalcraft.common.disruptions.DisruptionFireRain;
import com.shinoow.abyssalcraft.common.disruptions.DisruptionFreeze;
import com.shinoow.abyssalcraft.common.disruptions.DisruptionInvisibleSwarm;
import com.shinoow.abyssalcraft.common.disruptions.DisruptionLightning;
import com.shinoow.abyssalcraft.common.disruptions.DisruptionOoze;
import com.shinoow.abyssalcraft.common.disruptions.DisruptionPotentialEnergy;
import com.shinoow.abyssalcraft.common.disruptions.DisruptionSacrificeCorruption;
import com.shinoow.abyssalcraft.common.energy.ItemPE;
import com.shinoow.abyssalcraft.registry.ACBlocks;
import com.shinoow.abyssalcraft.registry.ACEntities;
import com.shinoow.abyssalcraft.registry.ACItems;

import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.projectile.LargeFireball;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * 第 94 批探针（{@code -Pdisruption94probe=true}）：能量扰乱子系统。
 * <p>
 * 阶段 1（服务器启动时）：27 条注册表 + 抽签分布 + 不生成实体的条目效果。<br>
 * 阶段 2（第 60 tick）：生成类条目的实体结果——新实体要几 tick 后才进 AABB 索引。
 */
@EventBusSubscriber
public final class Disruption94Probe {

    private static final int[] OK = {0};
    private static final int[] BAD = {0};
    private static final BlockPos BASE = new BlockPos(-280, 100, -280);

    private static ServerLevel level;
    private static int tick;
    private static boolean running;
    private static net.minecraft.world.entity.animal.Pig pig1;
    private static net.minecraft.world.entity.animal.Pig pig2;
    private static net.minecraft.world.entity.monster.Zombie potionTarget;
    private static FakePlayer fp;
    private static long baseShoggoth;
    private static long baseShadow;
    private static long baseInvisible;
    private static long baseFireball;
    private static long baseBolt;

    private Disruption94Probe() {}

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        if (!Boolean.getBoolean("abyssalcraft.disruption94probe")) {
            return;
        }
        MinecraftServer server = event.getServer();
        level = server.overworld();
        running = true;

        // 暗影/末影人这类怪在白天会被晒死、末影人还会乱传送，先压成夜晚且不下雨
        level.setDayTime(18000L);
        level.setWeatherParameters(6000, 0, false, false);

        // BASE 附近没有玩家，也会被踢出加载列表 → 实体 addFreshEntity 静默失败
        forceChunks(true);
        registry();
        immediate();
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        if (!running) {
            return;
        }
        tick++;
        if (tick == 60) {
            // 世界 tick 起来之后再触发：新加实体要下一 tick 才进实体索引
            triggered();
        } else if (tick == 61) {
            // 火球 / 落雷活不过 3 tick，单独早一档数；腐化出来的邪恶牛同理
            long thrown = countAll(LargeFireball.class) - baseFireball;
            check("fire rain spawned", thrown >= 1, "" + thrown);
            long bolts = countAll(LightningBolt.class) - baseBolt;
            check("lightning spawned", bolts >= 1, "" + bolts);

            AABB box = new AABB(BASE).inflate(24, 16, 24);
            List<net.minecraft.world.entity.Entity> inBox = entitiesIn(box);
            long evilCow = inBox.stream()
                    .filter(e -> e instanceof com.shinoow.abyssalcraft.common.entity.demon.EntityEvilCow)
                    .count();
            check("animal corruption cow", evilCow >= 1, "" + evilCow);
            long cows = inBox.stream().filter(e -> e instanceof Cow).count();
            check("plain cow consumed", cows == 0, "" + cows);
        } else if (tick == 62) {
            // 献祭腐化：邪恶牛这类动物 → 深渊食尸鬼（放在邪恶牛验完之后，否则查不到邪恶牛）
            new DisruptionSacrificeCorruption("sacrificeCorruptionJzahar", DeityType.JZAHAR)
                    .disrupt(level, BASE, List.of());
        } else if (tick == 63) {
            running = false;
            verify();
            log("===== checked=" + OK[0] + " diff=" + BAD[0] + " =====");
            forceChunks(false);
        }
    }

    private static void forceChunks(boolean forced) {
        int chunkX = BASE.getX() >> 4;
        int chunkZ = BASE.getZ() >> 4;
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                level.setChunkForced(chunkX + dx, chunkZ + dz, forced);
            }
        }
    }

    // ------------------------------------------------------------ 1. 注册表

    private static void registry() {
        DisruptionHandler handler = DisruptionHandler.instance();
        List<DisruptionEntry> all = handler.getDisruptions();

        check("registered 27", all.size() == 27, "" + all.size());

        Set<String> names = new java.util.HashSet<>();
        boolean unique = true;
        for (DisruptionEntry entry : all) {
            unique &= names.add(entry.getUnlocalizedName());
        }
        check("names unique", unique, "" + names.size());

        check("fromName plain", handler.disruptionFromName("lightning") == Disruptions.LIGHTNING, "null/mismatch");
        check("fromName prefixed",
                handler.disruptionFromName("ac.disruption.lightning") == Disruptions.LIGHTNING, "null/mismatch");
        check("fromName missing", handler.disruptionFromName("nope") == null, "expected null");
        check("prefix", Disruptions.LIGHTNING.getUnlocalizedName().equals("ac.disruption.lightning"),
                Disruptions.LIGHTNING.getUnlocalizedName());
        check("localized non-empty", !Disruptions.LIGHTNING.getLocalizedName().isEmpty(),
                Disruptions.LIGHTNING.getLocalizedName());

        // 抽签分布
        Map<DisruptionEntry, Integer> nullPool = new HashMap<>();
        boolean nullOnly = true;
        for (int i = 0; i < 3000; i++) {
            DisruptionEntry picked = handler.getRandomDisruption(null, level.getRandom());
            nullOnly &= picked != null && picked.getDeity() == null;
            nullPool.merge(picked, 1, Integer::sum);
        }
        check("null deity filter", nullOnly, "picked a deity-bound entry");
        check("null pool covers 18", nullPool.size() == 18, "" + nullPool.size());

        Map<DisruptionEntry, Integer> shubPool = new HashMap<>();
        for (int i = 0; i < 3000; i++) {
            shubPool.merge(handler.getRandomDisruption(DeityType.SHUBNIGGURATH, level.getRandom()), 1, Integer::sum);
        }
        check("shub pool covers 22", shubPool.size() == 22, "" + shubPool.size());
        check("shub sees 4 own", shubPool.containsKey(Disruptions.SHEEP_SWARM)
                && shubPool.containsKey(Disruptions.ANIMAL_CORRUPTION)
                && shubPool.containsKey(Disruptions.SHUB_OFFSPRING)
                && shubPool.containsKey(Disruptions.FAMINE_SHUB_NIGGURATH), "" + shubPool.keySet().size());
        check("shub never sees hastur", !shubPool.containsKey(Disruptions.INVISIBLE_SWARM_HASTUR),
                "hastur entry leaked");
        check("shub never sees jzahar", !shubPool.containsKey(Disruptions.SACRIFICE_CORRUPTION_JZAHAR),
                "jzahar entry leaked");

        // 27 条去重后每一条都能按名取回
        boolean roundTrip = true;
        for (DisruptionEntry entry : all) {
            roundTrip &= handler.disruptionFromName(entry.getUnlocalizedName()) == entry;
        }
        check("round trip 27", roundTrip, "some entry unreachable");
    }

    // ------------------------------------------------------------ 2. 不生成实体的条目

    private static void immediate() {
        FakePlayer player = FakePlayerFactory.getMinecraft(level);
        fp = player;
        player.setPos(BASE.getX() + 0.5, BASE.getY(), BASE.getZ() + 0.5);
        level.setBlockAndUpdate(BASE.below(), Blocks.STONE.defaultBlockState());
        List<ServerPlayer> players = List.of(player);

        new DisruptionFire().disrupt(level, BASE, players);
        check("fire 20 ticks", player.getRemainingFireTicks() == 20, "" + player.getRemainingFireTicks());

        player.removeAllEffects();
        new DisruptionFreeze().disrupt(level, BASE, players);
        var slow = player.getEffect(MobEffects.MOVEMENT_SLOWDOWN);
        check("freeze amp 14", slow != null && slow.getAmplifier() == 14,
                slow == null ? "null" : "" + slow.getAmplifier());
        check("freeze 100 ticks", slow != null && slow.getDuration() == 100,
                slow == null ? "null" : "" + slow.getDuration());

        // 药水扰乱走 AABB 查询（不是玩家列表），所以要用真实世界里的生物，放到阶段 2 验

        player.getFoodData().setFoodLevel(20);
        new DisruptionFamine("famineAzathoth", DeityType.AZATHOTH).disrupt(level, BASE, players);
        check("famine 0", player.getFoodData().getFoodLevel() == 0, "" + player.getFoodData().getFoodLevel());

        // 潜在能量反噬：1000 → 900
        ItemStack book = new ItemStack(ACItems.NECRONOMICON.get());
        ItemPE.set(book, 1000.0F);
        player.getInventory().setItem(0, book);
        new DisruptionPotentialEnergy().disrupt(level, BASE, players);
        float after = ItemPE.get(player.getInventory().getItem(0));
        check("potential energy -10%", Math.abs(after - 900.0F) < 0.01F, "" + after);
        player.getInventory().setItem(0, ItemStack.EMPTY);

        // 位置互换 / 药水扰乱：实体要到末尾才造（否则会被上面的“献祭腐化”改成别的生物）

        // 抽干附近 PE（非操纵器分支）：1,0,1 处的基座被抽
        clear(BASE, 6);
        level.setBlockAndUpdate(BASE, Blocks.STONE.defaultBlockState());
        BlockPos pedestalPos = BASE.offset(1, 0, 1);
        level.setBlockAndUpdate(pedestalPos, ACBlocks.ENERGY_PEDESTAL.get().defaultBlockState());
        if (level.getBlockEntity(pedestalPos) instanceof com.shinoow.abyssalcraft.common.blockentity.PeDeviceBlockEntity pedestal) {
            pedestal.setEnergy(1000.0F);
            new DisruptionDrainNearbyPE().disrupt(level, BASE, List.of());
            check("drain pedestal", pedestal.getContainedEnergy() < 1000.0F, "" + pedestal.getContainedEnergy());
        } else {
            fail("pedestal missing");
        }

        // 修格斯黏液
        clear(BASE, 8);
        for (int dx = -6; dx <= 6; dx++) {
            for (int dz = -6; dz <= 6; dz++) {
                level.setBlockAndUpdate(BASE.offset(dx, -1, dz), Blocks.STONE.defaultBlockState());
            }
        }
        new DisruptionOoze().disrupt(level, BASE, List.of());
        int ooze = 0;
        for (int dx = -6; dx <= 6; dx++) {
            for (int dy = -1; dy <= 6; dy++) {
                for (int dz = -6; dz <= 6; dz++) {
                    if (level.getBlockState(BASE.offset(dx, dy, dz)).is(ACBlocks.SHOGGOTH_OOZE.get())) {
                        ooze++;
                    }
                }
            }
        }
        check("ooze placed", ooze > 0, "" + ooze);

        // 生成类：平台铺好后先不触发（新实体要下一 tick 才进索引），到第 60 tick 再打
        clear(BASE, 20);
        for (int dx = -16; dx <= 16; dx++) {
            for (int dz = -16; dz <= 16; dz++) {
                level.setBlockAndUpdate(BASE.offset(dx, -1, dz), Blocks.STONE.defaultBlockState());
                level.setBlockAndUpdate(BASE.offset(dx, 0, dz), Blocks.AIR.defaultBlockState());
                level.setBlockAndUpdate(BASE.offset(dx, 1, dz), Blocks.AIR.defaultBlockState());
                level.setBlockAndUpdate(BASE.offset(dx, 2, dz), Blocks.AIR.defaultBlockState());
            }
        }

        // 动物腐化：一头牛 → 邪恶牛（腐化类走 AABB 查询，牛要先进索引，故放到阶段 2 触发）
        var cow = EntityType.COW.create(level);
        if (cow != null) {
            cow.moveTo(BASE.getX() + 3.5, BASE.getY(), BASE.getZ() + 3.5);
            level.addFreshEntity(cow);
        } else {
            fail("cow create failed");
        }

        // 位置互换 / 药水扰乱的对象：必须最后造，避开上面的腐化类
        var pigA = EntityType.PIG.create(level);
        var pigB = EntityType.PIG.create(level);
        if (pigA != null && pigB != null) {
            pigA.moveTo(BASE.getX() + 12.5, BASE.getY(), BASE.getZ() + 12.5);
            pigB.moveTo(BASE.getX() - 12.5, BASE.getY(), BASE.getZ() - 12.5);
            pigA.setPersistenceRequired();
            pigB.setPersistenceRequired();
            level.addFreshEntity(pigA);
            level.addFreshEntity(pigB);
            pig1 = pigA;
            pig2 = pigB;
        } else {
            fail("pig create failed");
        }

        var zombie = EntityType.ZOMBIE.create(level);
        if (zombie != null) {
            zombie.moveTo(BASE.getX() + 2.5, BASE.getY(), BASE.getZ() + 2.5);
            zombie.setPersistenceRequired();
            zombie.setNoAi(true);
            level.addFreshEntity(zombie);
            potionTarget = zombie;
        } else {
            fail("zombie create failed");
        }
    }

    // ------------------------------------------------------------ 3. 第 60 tick：触发 + 记基线

    private static void triggered() {
        AABB box = new AABB(BASE).inflate(24, 16, 24);

        baseShoggoth = countAll(com.shinoow.abyssalcraft.common.entity.shoggoth.EntityLesserShoggoth.class);
        baseShadow = countShadow();
        baseInvisible = countInvisibleEndermen();
        baseFireball = countAll(LargeFireball.class);
        baseBolt = countAll(LightningBolt.class);

        for (int i = 0; i < 6; i++) {
            new DisruptionSpawn("spawnShoggoth", null, ACEntities.LESSER_SHOGGOTH.get()).disrupt(level, BASE, List.of());
        }
        new DisruptionSwarm("swarmShadow", null, ACEntities.SHADOW_CREATURE.get(), ACEntities.SHADOW_MONSTER.get(),
                ACEntities.SHADOW_BEAST.get()).disrupt(level, BASE, List.of());
        new DisruptionInvisibleSwarm("invisibleSwarmHastur", DeityType.HASTUR).disrupt(level, BASE, List.of());
        for (int i = 0; i < 8; i++) {
            new DisruptionFireRain().disrupt(level, BASE, List.of());
        }
        for (int i = 0; i < 60; i++) {
            new DisruptionLightning().disrupt(level, BASE, List.of(fp));
        }

        // 药水扰乱：宿主不能用僵尸（原版对亡灵屏蔽 POISON/REGENERATION，原作同样），用那头牛
        Cow potionCow = null;
        for (var entity : entitiesIn(box)) {
            if (entity instanceof Cow cow && cow.isAlive()) {
                potionCow = cow;
                break;
            }
        }
        if (potionCow != null) {
            new DisruptionPotion("poisonPotion", null, MobEffects.POISON).disrupt(level, BASE, List.of());
            var poison = potionCow.getEffect(MobEffects.POISON);
            check("poison 600 ticks", poison != null && poison.getDuration() == 600,
                    poison == null ? "null" : "" + poison.getDuration());
        } else {
            fail("potion cow gone");
        }

        // 位置互换
        if (pig1 != null && pig2 != null && pig1.isAlive() && pig2.isAlive()) {
            double a0 = pig1.getX();
            double b0 = pig2.getX();
            new DisruptionDisplaceEntities().disrupt(level, BASE, List.of());
            boolean moved = pig1.getX() != a0 || pig2.getX() != b0;
            check("displace moved", moved, "a=" + pig1.getX() + " b=" + pig2.getX());
        } else {
            fail("displace pigs gone");
        }

        // 动物腐化：牛 → 邪恶牛（第 61 tick 验，之后才轮到献祭腐化）
        log("cow before corruption=" + countAll(Cow.class));
        new DisruptionAnimalCorruption().disrupt(level, BASE, List.of());
    }

    // ------------------------------------------------------------ 4. 第 63 tick：收结果

    private static void verify() {
        AABB box = new AABB(BASE).inflate(24, 16, 24);
        List<net.minecraft.world.entity.Entity> inBox = entitiesIn(box);
        log("entities in box=" + inBox.size());

        long shoggoth = countAll(
                com.shinoow.abyssalcraft.common.entity.shoggoth.EntityLesserShoggoth.class) - baseShoggoth;
        check("spawn lesser shoggoth", shoggoth >= 1, "" + shoggoth);

        long shadow = countShadow() - baseShadow;
        check("swarm shadow 12", shadow == 12, "" + shadow);

        long invisible = countInvisibleEndermen() - baseInvisible;
        check("invisible swarm 2..5", invisible >= 2 && invisible <= 5, "" + invisible);

        long ghoul = inBox.stream()
                .filter(e -> e instanceof com.shinoow.abyssalcraft.common.entity.ghoul.EntityDepthsGhoul)
                .count();
        check("sacrifice corruption ghoul", ghoul >= 1, "" + ghoul);

        // 释迦：清场，避免污染其它探针
        inBox.forEach(net.minecraft.world.entity.Entity::discard);
    }

    private static List<net.minecraft.world.entity.Entity> entitiesIn(AABB box) {
        List<net.minecraft.world.entity.Entity> out = new java.util.ArrayList<>();
        for (net.minecraft.world.entity.Entity entity : level.getAllEntities()) {
            if (box.contains(entity.position())) {
                out.add(entity);
            }
        }
        return out;
    }

    private static long countAll(Class<?> type) {
        long count = 0;
        for (net.minecraft.world.entity.Entity entity : level.getAllEntities()) {
            if (type.isInstance(entity)) {
                count++;
            }
        }
        return count;
    }

    private static long countShadow() {
        long count = 0;
        for (net.minecraft.world.entity.Entity entity : level.getAllEntities()) {
            if (entity instanceof com.shinoow.abyssalcraft.api.entity.IShadowEntity) {
                count++;
            }
        }
        return count;
    }

    private static long countInvisibleEndermen() {
        long count = 0;
        for (net.minecraft.world.entity.Entity entity : level.getAllEntities()) {
            if (entity instanceof EnderMan enderman
                    && enderman.hasEffect(MobEffects.INVISIBILITY)
                    && enderman.isPersistenceRequired()) {
                count++;
            }
        }
        return count;
    }

    // ------------------------------------------------------------ 工具

    private static void clear(BlockPos base, int r) {
        for (int dx = -r; dx <= r; dx++) {
            for (int dy = -1; dy <= r; dy++) {
                for (int dz = -r; dz <= r; dz++) {
                    level.setBlockAndUpdate(base.offset(dx, dy, dz), Blocks.AIR.defaultBlockState());
                }
            }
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

    private static void fail(String what) {
        BAD[0]++;
        log("[DIFF] " + what);
    }

    private static void log(String message) {
        System.out.println("[T94] " + message);
    }
}
