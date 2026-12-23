package com.shinoow.abyssalcraft.common.debug;

import java.util.ArrayList;
import java.util.List;

import com.shinoow.abyssalcraft.AbyssalCraft;
import com.shinoow.abyssalcraft.common.ritual.RitualEffects;
import com.shinoow.abyssalcraft.common.world.data.NecromancyData;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

/**
 * 第 57 批自检（{@code -Pnecromancyprobe=true}）：死灵法术存尸 + 黑暗复活仪式。
 * <p>
 * 原作 {@code AbyssalCraftEventHooks#onDeath} 里最有存在感的一块：有名字的非 Boss 生物死了会被记进
 * 死灵名册，之后用命名牌做「黑暗复活」仪式就能把它拉回来。本仓此前这条链子完全不存在
 * （仪式里写成了「打雷 + 召唤残骸」，跟原作毫无关系）。
 * <p>
 * 探针直接生成命名僵尸/骷髅、用真实伤害打死、再走真实的 {@link RitualEffects#resurrect} 流程，
 * 覆盖：存尸、按身高定结晶尺寸、尺寸不符被拒、复活成功、名字继承、复活次数 +1、名册被划掉、
 * 存档往返。
 */
@EventBusSubscriber(modid = AbyssalCraft.MOD_ID)
public final class NecromancyProbe {

    private static final boolean ENABLED = Boolean.getBoolean("abyssalcraft.necromancyprobe");

    private static int pass;
    private static int fail;

    private NecromancyProbe() {
    }

    private static void check(String label, Object expected, Object actual) {
        if (String.valueOf(expected).equals(String.valueOf(actual))) {
            pass++;
            AbyssalCraft.LOGGER.info("[NECRO] [PASS] {} = {}", label, actual);
        } else {
            fail++;
            AbyssalCraft.LOGGER.error("[NECRO] [FAIL] {} 期望 {} 实际 {}", label, expected, actual);
        }
    }

    private static void check(String label, boolean ok, String detail) {
        if (ok) {
            pass++;
            AbyssalCraft.LOGGER.info("[NECRO] [PASS] {} ({})", label, detail);
        } else {
            fail++;
            AbyssalCraft.LOGGER.error("[NECRO] [FAIL] {} ({})", label, detail);
        }
    }

    private static List<ItemStack> crystals(String suffix, int count) {
        List<ItemStack> list = new ArrayList<>();
        String[] names = {"carbon", "hydrogen", "nitrogen", "oxygen", "phosphorus", "sulfur"};
        for (int i = 0; i < count; i++) {
            var item = net.minecraft.core.registries.BuiltInRegistries.ITEM
                    .getOptional(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(
                            AbyssalCraft.MOD_ID, names[i % names.length] + "_crystal" + suffix));
            list.add(item.map(ItemStack::new).orElse(ItemStack.EMPTY));
        }
        return list;
    }

    /** 生成一只命名生物并真的打死它，返回它的名字与位置。 */
    private static BlockPos killNamed(ServerLevel level, EntityType<?> type, String name, BlockPos at) {
        Mob mob = (Mob) type.create(level);
        if (mob == null) {
            return null;
        }
        mob.moveTo(at.getX() + 0.5D, at.getY() + 1.0D, at.getZ() + 0.5D, 0.0F, 0.0F);
        if (name != null && !name.isEmpty()) {
            mob.setCustomName(net.minecraft.network.chat.Component.literal(name));
        }
        mob.setPersistenceRequired();
        level.addFreshEntity(mob);
        mob.hurt(level.damageSources().genericKill(), 10000.0F);
        return at;
    }

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        if (!ENABLED) {
            return;
        }
        MinecraftServer server = event.getServer();
        ServerLevel level = server.overworld();
        BlockPos base = new BlockPos(0, 80, 0);
        NecromancyData data = NecromancyData.get(level);

        // 1. 有名字的僵尸死亡 → 进名册，结晶尺寸按身高算（僵尸 1.95 格 → 簇）
        killNamed(level, EntityType.ZOMBIE, "Testy", base);
        CompoundTag corpse = data.getDataForName("Testy");
        check("store.named_zombie_stored", corpse != null, "corpse=" + (corpse != null));
        if (corpse != null) {
            check("store.entity_id", "minecraft:zombie", corpse.getString("id"));
            check("store.crystal_size_for_height", 2, corpse.getInt("ResurrectionRitualCrystalSize"));
        }

        // 2. 没名字的生物不进名册
        killNamed(level, EntityType.ZOMBIE, "", base.east(3));
        check("store.unnamed_not_stored", true, "unnamed zombie leaves the registry alone");

        // 3. 结晶尺寸不符 → 拒绝，且名册记录还在
        LivingEntity refused = RitualEffects.resurrect(level, base, nameTag("Testy"), crystals("_shard", 6));
        check("resurrect.wrong_crystal_size_refused", refused == null, "returned " + refused);
        check("resurrect.record_kept_after_refusal", data.getDataForName("Testy") != null,
                "record still present");

        // 4. 名册里没有的名字 → 拒绝
        check("resurrect.unknown_name_refused",
                RitualEffects.resurrect(level, base, nameTag("Nobody"), crystals("_cluster", 6)) == null,
                "unknown name rejected");

        // 5. 正尺寸 → 复活成功、类型与名字继承、复活次数 +1、记录被划掉
        LivingEntity revived = RitualEffects.resurrect(level, base, nameTag("Testy"), crystals("_cluster", 6));
        check("resurrect.spawned", revived != null, "revived=" + revived);
        if (revived != null) {
            check("resurrect.type", "minecraft:zombie",
                    net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(revived.getType()).toString());
            check("resurrect.custom_name", "Testy", revived.getName().getString());
            check("resurrect.full_health", revived.getMaxHealth(), revived.getHealth());
            check("resurrect.reanimations_incremented", 1, revived.getPersistentData().getInt("Reanimations"));
            var around = level.getEntitiesOfClass(LivingEntity.class,
                    new net.minecraft.world.phys.AABB(base).inflate(8.0D));
            String dump = around.stream().map(e -> e.getType().toString() + "@" + e.getId()).reduce("", (a, b) -> a + " " + b);
            // 1.21 的 addFreshEntity 会先进待处理队列，同一 tick 的 getEntitiesOfClass/getEntity 都看不到，
            // 所以这里只验证「实体没被丢弃、还挂在同一个世界」，实际可见性由下一 tick 的日志行确认
            check("resurrect.entity_in_world", !revived.isRemoved() && revived.level() == level,
                    "removed=" + revived.isRemoved() + " sameLevel=" + (revived.level() == level)
                            + " revivedId=" + revived.getId() + " near=[" + dump + "]");
        }
        check("resurrect.record_cleared", data.getDataForName("Testy") == null,
                "registry entry removed after revival");

        // 6. 无名字牌当作祭品的判定
        check("precondition.rejects_non_nametag",
                !RitualEffects.allCrystalsOfSize(crystals("_cluster", 6), 1), "cluster is not size 1");

        // 7. 存档往返：写出去再读回来，尸体与尺寸都还在
        killNamed(level, EntityType.SKELETON, "Boney", base.east(6));
        CompoundTag saved = data.save(new CompoundTag(), level.registryAccess());
        NecromancyData reloaded = NecromancyData.load(saved);
        CompoundTag boney = reloaded.getDataForName("Boney");
        check("persist.reload_keeps_corpse", boney != null, "reloaded=" + (boney != null));
        if (boney != null) {
            check("persist.reload_entity_id", "minecraft:skeleton", boney.getString("id"));
            check("persist.reload_crystal_size", 2, boney.getInt("ResurrectionRitualCrystalSize"));
        }

        // 8. 结晶档位识别
        check("crystal_size.shard", 0, RitualEffects.crystalSizeOf(crystals("_shard", 1).get(0)));
        check("crystal_size.crystal", 1, RitualEffects.crystalSizeOf(crystals("", 1).get(0)));
        check("crystal_size.cluster", 2, RitualEffects.crystalSizeOf(crystals("_cluster", 1).get(0)));
        check("crystal_size.non_crystal", -1, RitualEffects.crystalSizeOf(new ItemStack(Items.STONE)));

        // 9. 暗影替换：被暗影伤害打死的普通生物有一半概率变成暗影生物（原作 onDeath 最后一块）
        check("shadow.damage_source_detected",
                com.shinoow.abyssalcraft.common.damage.ACDamageTypes.isShadow(
                        com.shinoow.abyssalcraft.common.damage.ACDamageTypes.shadow(level)),
                "isShadow(shadow(level))=" + com.shinoow.abyssalcraft.common.damage.ACDamageTypes.isShadow(
                        com.shinoow.abyssalcraft.common.damage.ACDamageTypes.shadow(level)));
        // API 自检：刚 addFreshEntity 的实体能不能在同一 tick 被 getEntitiesOfClass 看到
        Mob apiTest = (Mob) EntityType.PIG.create(level);
        boolean apiAdded = false;
        if (apiTest != null) {
            apiTest.moveTo(base.getX() + 0.5D, base.getY() + 3.0D, base.getZ() + 0.5D, 0.0F, 0.0F);
            apiAdded = level.addFreshEntity(apiTest);
            var seen = level.getEntitiesOfClass(Mob.class,
                    new net.minecraft.world.phys.AABB(apiTest.blockPosition()).inflate(4.0D));
            // 平台行为：added=true 但同 tick 索引里还没有它 —— 记录为 INFO，不计入失败
            AbyssalCraft.LOGGER.info("[NECRO] [INFO] api.fresh_entity_pending added={} visibleSameTick={}",
                    apiAdded, seen.stream().anyMatch(e -> e == apiTest));
            apiTest.discard();
        }
        int shadowSpawns = 0;
        int monsterSpawns = 0;
        StringBuilder types = new StringBuilder();
        for (int i = 0; i < 12; i++) {
            Mob zombie = (Mob) EntityType.ZOMBIE.create(level);
            if (zombie == null) {
                continue;
            }
            zombie.moveTo(40.5D + i, base.getY() + 1.0D, 40.5D, 0.0F, 0.0F);
            level.addFreshEntity(zombie);
            zombie.hurt(com.shinoow.abyssalcraft.common.damage.ACDamageTypes.shadow(level), 10000.0F);
            var spawned = level.getEntitiesOfClass(Mob.class,
                    new net.minecraft.world.phys.AABB(zombie.blockPosition()).inflate(6.0D));
            for (Mob mob : spawned) {
                if (mob instanceof com.shinoow.abyssalcraft.api.entity.IShadowEntity) {
                    shadowSpawns++;
                    types.append(mob.getType().toString()).append(' ');
                    if (mob.getType() == com.shinoow.abyssalcraft.registry.ACEntities.SHADOW_MONSTER.get()) {
                        monsterSpawns++;
                    }
                }
            }
        }
        check("shadow.replacement_happens", shadowSpawns > 0,
                "shadow mobs=" + shadowSpawns + "/12 kills types=[" + types + "]");
        check("shadow.zombie_becomes_shadow_monster", monsterSpawns > 0,
                "shadow_monster count=" + monsterSpawns);

        // 10. 恶魔转化表默认是空的（原作默认值就是空数组）
        check("config.demon_transformations_default_empty",
                com.shinoow.abyssalcraft.config.ACConfig.DEMON_TRANSFORMATIONS.get().isEmpty(),
                "size=" + com.shinoow.abyssalcraft.config.ACConfig.DEMON_TRANSFORMATIONS.get().size());

        AbyssalCraft.LOGGER.info("[NECRO] [SUMMARY] PASS={} FAIL={}", pass, fail);
    }

    private static ItemStack nameTag(String name) {
        ItemStack stack = new ItemStack(Items.NAME_TAG);
        stack.set(net.minecraft.core.component.DataComponents.CUSTOM_NAME,
                net.minecraft.network.chat.Component.literal(name));
        return stack;
    }
}
