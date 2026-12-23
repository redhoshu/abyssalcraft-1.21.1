package com.shinoow.abyssalcraft.common.loot;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.shinoow.abyssalcraft.AbyssalCraft;
import com.shinoow.abyssalcraft.config.ACConfig;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.providers.number.NumberProvider;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.LootTableLoadEvent;

/**
 * 第 29 批：原版战利品箱注入（对标原作 {@code MiscHandler#lootLoad}，受 {@code loot_table_content} 开关控制）。
 *
 * <p>原作在 1.12.2 里直接往 {@code main} 池塞 {@code LootEntryItem}；1.21.1 的 {@link LootTable} 不提供 addPool，
 * 而"整表 JSON 往返"会在要塞/地牢这类带附魔标签的表上炸掉（战利品表加载早于标签绑定，
 * {@code #minecraft:on_random_loot} 解析不了）。所以这里改为按原表结构重建：
 * 读出原 main 池的 entries/conditions/functions/rolls/bonusRolls，追加我们那几条后重新组装，其余池原样搬过去。</p>
 */
@EventBusSubscriber(modid = AbyssalCraft.MOD_ID)
public final class ACLootInject {

    /** 一条注入项：物品 + 权重（原作 LootEntryItem 的 weight）+ 数量区间。 */
    private record Entry(String item, int weight, int min, int max) {}

    private static final Map<String, List<Entry>> TABLE_ENTRIES = new LinkedHashMap<>();

    /** 原作 {@code darklands_oak_wood} / {@code darklands_oak_wood_2} 两条，本仓只有一种原木，合并为一条。 */
    private static final List<Entry> SPAWN_BONUS = List.of(
            new Entry("abyssalcraft:darklands_oak_log", 10, 1, 3));

    /** 铁匠铺：原作 CHESTS_VILLAGE_BLACKSMITH，1.14 起拆成三张，三张都按原权重注入。 */
    private static final List<Entry> BLACKSMITH = List.of(
            new Entry("abyssalcraft:abyssalnite_ingot", 3, 1, 3),
            new Entry("abyssalcraft:zinc_crystal", 8, 1, 5));

    /** 地牢 / 矿井 / 沙漠神殿 / 要塞走廊：原作四条完全同一组五件（另加珊瑚ium 宝石）。 */
    private static final List<Entry> DUNGEON_LIKE = List.of(
            new Entry("abyssalcraft:abyssalnite_ingot", 3, 1, 3),
            new Entry("abyssalcraft:zinc_crystal", 8, 1, 5),
            new Entry("abyssalcraft:coralium_gem", 8, 1, 5),
            new Entry("abyssalcraft:shadow_fragment", 8, 1, 10),
            new Entry("abyssalcraft:shadow_gem_shard", 5, 1, 6),
            new Entry("abyssalcraft:shadow_gem", 3, 1, 3));

    static {
        TABLE_ENTRIES.put("minecraft:chests/spawn_bonus_chest", SPAWN_BONUS);
        // 原版 1.12.2 的 chests/village_blacksmith 在 1.14 被拆成这三张
        TABLE_ENTRIES.put("minecraft:chests/village/village_weaponsmith", BLACKSMITH);
        TABLE_ENTRIES.put("minecraft:chests/village/village_toolsmith", BLACKSMITH);
        TABLE_ENTRIES.put("minecraft:chests/village/village_armorer", BLACKSMITH);
        TABLE_ENTRIES.put("minecraft:chests/simple_dungeon", DUNGEON_LIKE);
        TABLE_ENTRIES.put("minecraft:chests/abandoned_mineshaft", DUNGEON_LIKE);
        TABLE_ENTRIES.put("minecraft:chests/desert_pyramid", DUNGEON_LIKE);
        TABLE_ENTRIES.put("minecraft:chests/stronghold_corridor", DUNGEON_LIKE);
    }

    @SubscribeEvent
    public static void onLootTableLoad(LootTableLoadEvent event) {
        List<Entry> entries = TABLE_ENTRIES.get(event.getName().toString());
        if (entries == null || !ACConfig.lootTableContent()) {
            return;
        }
        try {
            LootTable rebuilt = inject(event.getTable(), entries);
            if (rebuilt != null) {
                event.setTable(rebuilt);
                AbyssalCraft.LOGGER.debug("[LOOT] 已注入 {} 条到 {}", entries.size(), event.getName());
            }
        } catch (Exception e) {
            AbyssalCraft.LOGGER.error("[LOOT] 注入失败 {}：{}", event.getName(), e.toString());
        }
    }

    @SuppressWarnings("unchecked")
    private static LootTable inject(LootTable table, List<Entry> entries) throws Exception {
        List<LootPool> pools = new ArrayList<>(readPools(table));

        int index = -1;
        for (int i = 0; i < pools.size(); i++) {
            if ("main".equals(pools.get(i).getName())) {
                index = i;
                break;
            }
        }
        LootPool newMain;
        if (index >= 0) {
            LootPool old = pools.get(index);
            List<LootPoolEntryContainer> merged = new ArrayList<>(readEntries(old));
            merged.addAll(buildEntries(entries));
            newMain = newPool(merged, readList(old, "conditions"), readList(old, "functions"),
                    old.getRolls(), old.getBonusRolls(), "main");
            pools.set(index, newMain);
        } else {
            // 原表没有 main 池（极少见），按原作语义新建一个权重池追加进去
            newMain = newPool(buildEntries(entries), List.of(), List.of(),
                    net.minecraft.world.level.storage.loot.providers.number.ConstantValue.exactly(1),
                    net.minecraft.world.level.storage.loot.providers.number.ConstantValue.exactly(0), "main");
            pools.add(newMain);
        }

        LootTable rebuilt = newTable(table, pools);
        rebuilt.freeze();
        return rebuilt;
    }

    private static List<LootPoolEntryContainer> buildEntries(List<Entry> entries) {
        List<LootPoolEntryContainer> built = new ArrayList<>();
        for (Entry entry : entries) {
            Item item = BuiltInRegistries.ITEM.get(ResourceLocation.parse(entry.item()));
            if (item == null || item == net.minecraft.world.item.Items.AIR) {
                AbyssalCraft.LOGGER.error("[LOOT] 物品不存在，跳过：{}", entry.item());
                continue;
            }
            built.add(LootItem.lootTableItem(item)
                    .setWeight(entry.weight())
                    .apply(SetItemCountFunction.setCount(UniformGenerator.between(entry.min(), entry.max())))
                    .build());
        }
        return built;
    }

    // ------------------------------------------------------------------ 反射胶水
    // 1.21.1 没有公开的"读已有池"API，这里只读结构、不改语义。

    @SuppressWarnings("unchecked")
    private static List<LootPool> readPools(LootTable table) throws Exception {
        Field field = LootTable.class.getDeclaredField("pools");
        field.setAccessible(true);
        return (List<LootPool>) field.get(table);
    }

    @SuppressWarnings("unchecked")
    private static List<LootPoolEntryContainer> readEntries(LootPool pool) throws Exception {
        Field field = LootPool.class.getDeclaredField("entries");
        field.setAccessible(true);
        return (List<LootPoolEntryContainer>) field.get(pool);
    }

    @SuppressWarnings("unchecked")
    private static <T> List<T> readList(LootPool pool, String name) throws Exception {
        Field field = LootPool.class.getDeclaredField(name);
        field.setAccessible(true);
        return (List<T>) field.get(pool);
    }

    private static LootPool newPool(List<LootPoolEntryContainer> entries,
                                    List<LootItemCondition> conditions,
                                    List<LootItemFunction> functions,
                                    NumberProvider rolls,
                                    NumberProvider bonusRolls,
                                    String name) throws Exception {
        Constructor<LootPool> ctor = LootPool.class.getDeclaredConstructor(
                List.class, List.class, List.class, NumberProvider.class, NumberProvider.class, Optional.class);
        ctor.setAccessible(true);
        return ctor.newInstance(entries, conditions, functions, rolls, bonusRolls, Optional.of(name));
    }

    @SuppressWarnings("unchecked")
    private static LootTable newTable(LootTable original, List<LootPool> pools) throws Exception {
        Field randomSequence = LootTable.class.getDeclaredField("randomSequence");
        randomSequence.setAccessible(true);
        Field functions = LootTable.class.getDeclaredField("functions");
        functions.setAccessible(true);

        Constructor<LootTable> ctor = LootTable.class.getDeclaredConstructor(
                net.minecraft.world.level.storage.loot.parameters.LootContextParamSet.class,
                Optional.class, List.class, List.class);
        ctor.setAccessible(true);
        return ctor.newInstance(original.getParamSet(), randomSequence.get(original),
                pools, (List<LootItemFunction>) functions.get(original));
    }

    /** 供自检探针读取"应该注入哪些表、各几条"。 */
    public static Map<String, List<String>> expected() {
        Map<String, List<String>> map = new LinkedHashMap<>();
        TABLE_ENTRIES.forEach((table, entries) -> {
            List<String> items = new ArrayList<>();
            for (Entry entry : entries) {
                items.add(entry.item());
            }
            map.put(table, items);
        });
        return map;
    }

    private ACLootInject() {}
}
