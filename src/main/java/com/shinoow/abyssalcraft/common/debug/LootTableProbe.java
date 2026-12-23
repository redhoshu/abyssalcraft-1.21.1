package com.shinoow.abyssalcraft.common.debug;

import com.mojang.authlib.GameProfile;
import com.shinoow.abyssalcraft.AbyssalCraft;
import com.shinoow.abyssalcraft.common.entity.remnant.EntityRemnant;
import com.shinoow.abyssalcraft.common.entity.shoggoth.EntityGreaterShoggoth;
import com.shinoow.abyssalcraft.common.entity.shoggoth.EntityLesserShoggoth;
import com.shinoow.abyssalcraft.common.entity.shoggoth.EntityShoggoth;
import com.shinoow.abyssalcraft.registry.ACEntities;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * 掉落表自检（{@code -Plootprobe=true}）。
 *
 * <p>掉落表同样纯数据：物品名写错、函数名写成 1.12 的、条件写错，游戏都不会崩，只会"打死了不掉东西"。
 * 这条探针把 78 张表全部实际摇一遍，并核对修格斯按皮选表、残骸商人按职业选表。
 */
@EventBusSubscriber(modid = AbyssalCraft.MOD_ID, value = Dist.DEDICATED_SERVER)
public final class LootTableProbe {

    private static final boolean ENABLED = Boolean.getBoolean("abyssalcraft.lootprobe");

    /** 原作里本来就是空表（打死了不掉东西 / 破坏了不掉东西）。 */
    private static final Set<String> LEGIT_EMPTY = Set.of(
            "entities/anti_bat", "entities/anti_player", "entities/asorah", "entities/chagaroth",
            "entities/chagaroth_fist", "entities/jzahar", "entities/sacthoth", "entities/shub_offspring",
            // 原作 BlockShoggothOoze#getItemDropped 返回 null、quantityDropped 返回 0：破坏软泥不掉东西
            "blocks/shoggoth_ooze");

    private static int startedTick = -1;
    private static int pass;
    private static int fail;
    private static net.minecraft.server.MinecraftServer server;

    private LootTableProbe() {}

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        if (!ENABLED) {
            return;
        }
        server = event.getServer();
        startedTick = event.getServer().getTickCount();
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        if (!ENABLED || startedTick < 0) {
            return;
        }
        if (event.getServer().getTickCount() - startedTick < 40) {
            return;
        }
        startedTick = -1;
        server = event.getServer();

        ServerLevel level = server.overworld();
        List<ResourceLocation> keys = new ArrayList<>();
        int blockTables = 0;
        for (ResourceLocation id : server.reloadableRegistries().getKeys(Registries.LOOT_TABLE)) {
            if (id.getNamespace().equals(AbyssalCraft.MOD_ID)) {
                if (id.getPath().startsWith("blocks/")) {
                    ++blockTables; // 方块掉落走 datagen（ACBlockLoot），本批只核实体/宝箱
                } else {
                    keys.add(id);
                }
            }
        }
        keys.sort(Comparator.comparing(ResourceLocation::getPath));
        check("loot_table_count", keys.size() == 78, "实体+宝箱表=" + keys.size() + " 方块表=" + blockTables);

        // 拿一只僵尸当"被打死的那个"，一个假玩家当凶手
        LivingEntity victim = EntityType.ZOMBIE.create(level);
        Player killer = FakePlayerFactory.get(level,
                new GameProfile(UUID.nameUUIDFromBytes("ac-loot-probe".getBytes()), "LootProbe"));
        DamageSource src = level.damageSources().playerAttack(killer);
        LootParams params = new LootParams.Builder(level)
                .withParameter(LootContextParams.THIS_ENTITY, victim)
                .withParameter(LootContextParams.LAST_DAMAGE_PLAYER, killer)
                .withParameter(LootContextParams.DAMAGE_SOURCE, src)
                .withParameter(LootContextParams.ATTACKING_ENTITY, killer)
                .withParameter(LootContextParams.DIRECT_ATTACKING_ENTITY, killer)
                .withParameter(LootContextParams.ORIGIN, victim.position())
                .withParameter(LootContextParams.TOOL, new ItemStack(Items.IRON_SWORD))
                .withParameter(LootContextParams.BLOCK_STATE, net.minecraft.world.level.block.Blocks.STONE.defaultBlockState())
                .withParameter(LootContextParams.BLOCK_ENTITY,
                        new net.minecraft.world.level.block.entity.ChestBlockEntity(
                                net.minecraft.core.BlockPos.ZERO,
                                net.minecraft.world.level.block.Blocks.CHEST.defaultBlockState()))
                .withParameter(LootContextParams.EXPLOSION_RADIUS, 1.0F)
                .create(LootContextParamSets.ALL_PARAMS);

        List<String> emptyButShouldDrop = new ArrayList<>();
        int nonEmpty = 0;
        for (ResourceLocation id : keys) {
            ResourceKey<LootTable> key = ResourceKey.create(Registries.LOOT_TABLE, id);
            LootTable table = server.reloadableRegistries().getLootTable(key);
            int total = 0;
            for (int i = 0; i < 150; i++) {
                RandomSource rnd = RandomSource.create(1000L + i * 7919L);
                total += table.getRandomItems(params, rnd.nextLong()).size();
            }
            if (total > 0) {
                ++nonEmpty;
            } else if (!LEGIT_EMPTY.contains(id.getPath())) {
                emptyButShouldDrop.add(id.getPath());
            }
        }
        check("all_tables_roll", emptyButShouldDrop.isEmpty(),
                emptyButShouldDrop.isEmpty() ? "非空表都能摇出物品=" + nonEmpty
                        : "摇不出东西: " + String.join(",", emptyButShouldDrop));

        // 修格斯：15 张表按 体型×皮 选
        checkShoggoth(level, ACEntities.SHOGGOTH.get().create(level), 0, "shoggoth");
        checkShoggoth(level, ACEntities.SHOGGOTH.get().create(level), 1, "abyssal_shoggoth");
        checkShoggoth(level, ACEntities.SHOGGOTH.get().create(level), 2, "dreaded_shoggoth");
        checkShoggoth(level, ACEntities.SHOGGOTH.get().create(level), 3, "omothol_shoggoth");
        checkShoggoth(level, ACEntities.SHOGGOTH.get().create(level), 4, "shadow_shoggoth");
        checkShoggoth(level, ACEntities.LESSER_SHOGGOTH.get().create(level), 1, "lesser_abyssal_shoggoth");
        checkShoggoth(level, ACEntities.LESSER_SHOGGOTH.get().create(level), 4, "lesser_shadow_shoggoth");
        checkShoggoth(level, ACEntities.GREATER_SHOGGOTH.get().create(level), 2, "greater_dreaded_shoggoth");
        checkShoggoth(level, ACEntities.GREATER_SHOGGOTH.get().create(level), 3, "greater_omothol_shoggoth");

        // 残骸商人：按职业选表
        checkRemnant(level, 0, "remnant");
        checkRemnant(level, 1, "remnant_librarian");
        checkRemnant(level, 2, "remnant_priest");
        checkRemnant(level, 3, "remnant_blacksmith");
        checkRemnant(level, 4, "remnant_butcher");
        checkRemnant(level, 5, "remnant_banker");
        checkRemnant(level, 6, "remnant_master_blacksmith");

        // 几条内容断言：这几张表原来在本仓是空壳
        check("shoggoth_drops_flesh", dropsContains(params, "entities/shoggoth",
                "abyssalcraft:shoggoth_flesh_overworld"), "普通修格斯掉主世界修格斯肉");
        check("abyssal_shoggoth_drops_flesh", dropsContains(params, "entities/abyssal_shoggoth",
                "abyssalcraft:shoggoth_flesh_abyssalwasteland"), "深渊修格斯掉荒原肉");
        check("shadow_shoggoth_drops_flesh", dropsContains(params, "entities/shadow_shoggoth",
                "abyssalcraft:shoggoth_flesh_darkrealm"), "暗影修格斯掉黑暗领域肉");
        check("remnant_banker_drops_scale", dropsContains(params, "entities/remnant_banker",
                "abyssalcraft:eldritch_scale"), "银行家掉邪术鳞");
        check("mineshaft_keeps_oc", dropsContains(params, "chests/mineshaft",
                "abyssalcraft:oblivion_catalyst"), "废弃矿井宝箱里有湮灭触媒（原作 oc）");
        check("treasure_keeps_tablet_shard", dropsContains(params, "chests/omothol/storage_treasure",
                "abyssalcraft:spirit_tablet_shard"), "奥莫索尔宝藏箱里有石板碎片");
        check("blacksmith_keeps_ethaxium", dropsContains(params, "chests/omothol/blacksmith",
                "abyssalcraft:ethaxium_ingot"), "奥莫索尔铁匠铺有埃萨修姆锭");

        checkBlockDrops(level);

        AbyssalCraft.LOGGER.info("[LOOT] ===== 汇总 PASS={} FAIL={} =====", pass, fail);
        server.halt(false);
    }

    /** 方块掉落：原作那些覆写了 getItemDropped / getDrops 的方块，破坏后应当掉什么。 */
    private static void checkBlockDrops(ServerLevel level) {
        LootParams blockParams = new LootParams.Builder(level)
                .withParameter(LootContextParams.ORIGIN, net.minecraft.world.phys.Vec3.ZERO)
                .withParameter(LootContextParams.BLOCK_STATE,
                        net.minecraft.world.level.block.Blocks.STONE.defaultBlockState())
                .withParameter(LootContextParams.TOOL, new ItemStack(Items.IRON_PICKAXE))
                .withParameter(LootContextParams.EXPLOSION_RADIUS, 0.0F)
                .create(LootContextParamSets.BLOCK);

        String[][] expectDrop = {
                {"coralium_ore", "abyssalcraft:coralium_gem"},
                {"abyssal_coralium_ore", "abyssalcraft:coralium_gem"},
                {"nitre_ore", "abyssalcraft:nitre"},
                {"abyssal_nitre_ore", "abyssalcraft:nitre"},
                {"pearlescent_coralium_ore", "abyssalcraft:coralium_pearl"},
                {"coralium_infused_stone", "abyssalcraft:coralium_pearl"},
                {"abyssal_diamond_ore", "minecraft:diamond"},
                {"darkstone", "abyssalcraft:darkstone_cobblestone"},
                {"abyssal_stone", "abyssalcraft:abyssal_cobblestone"},
                {"dreadstone", "abyssalcraft:dreadstone_cobblestone"},
                {"elysian_stone", "abyssalcraft:elysian_cobblestone"},
                {"coralium_stone", "abyssalcraft:coralium_cobblestone"},
                {"darklands_oak_leaves", "abyssalcraft:darklands_oak_sapling"},
                {"dreadwood_leaves", "abyssalcraft:dreadwood_sapling"},
                {"calcified_stone", "abyssalcraft:calcium_crystal"},
                {"dreadlands_grass", "abyssalcraft:dreadlands_dirt"},
                {"fused_abyssal_sand", "abyssalcraft:abyssal_sand"},
                {"portal_anchor", "abyssalcraft:monolithstone"},
                {"unchained_portal_anchor", "abyssalcraft:omothol_stone"},
                {"sealing_lock", "abyssalcraft:chiseled_elysian_stone_brick"},
                {"unlocked_sealing_lock", "abyssalcraft:chiseled_dreadstone_brick"},
                {"ritual_altar", "minecraft:cobblestone"},
                {"ritual_altar_darkstone", "abyssalcraft:darkstone_cobblestone"},
                {"ritual_altar_ethaxium", "abyssalcraft:ethaxium_brick"},
                {"ritual_pedestal_dreadstone", "abyssalcraft:dreadstone_cobblestone"},
                {"multi_block", "abyssalcraft:monolithstone"},
        };
        for (String[] pair : expectDrop) {
            check("block_" + pair[0], blockDropsContain(blockParams, pair[0], pair[1], 300),
                    "掉 " + pair[1]);
        }

        String[] expectNothing = {"tombstone_stone", "tombstone_omothol_stone", "energy_collector",
                "overworld_energy_relay", "sacrificial_altar", "omothol_sacrificial_altar",
                "rending_pedestal", "idol_of_fading", "shoggoth_biomass", "chagaroth_spawner"};
        for (String name : expectNothing) {
            check("block_nodrop_" + name, !blockDropsAnything(blockParams, name, 200), "破坏后不掉东西");
        }
    }

    private static LootTable blockTable(String name) {
        return server.reloadableRegistries().getLootTable(ResourceKey.create(Registries.LOOT_TABLE,
                ResourceLocation.fromNamespaceAndPath(AbyssalCraft.MOD_ID, "blocks/" + name)));
    }

    private static boolean blockDropsContain(LootParams params, String blockName, String itemId, int rolls) {
        LootTable table = blockTable(blockName);
        for (int i = 0; i < rolls; i++) {
            RandomSource rnd = RandomSource.create(4000L + i * 6151L);
            for (ItemStack stack : table.getRandomItems(params, rnd.nextLong())) {
                if (!stack.isEmpty() && stack.getItemHolder().unwrapKey()
                        .map(k -> k.location().toString()).orElse("").equals(itemId)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean blockDropsAnything(LootParams params, String blockName, int rolls) {
        LootTable table = blockTable(blockName);
        for (int i = 0; i < rolls; i++) {
            RandomSource rnd = RandomSource.create(5000L + i * 7919L);
            if (!table.getRandomItems(params, rnd.nextLong()).isEmpty()) {
                return true;
            }
        }
        return false;
    }

    private static void checkShoggoth(ServerLevel level, Mob mob, int type, String expected) {
        if (!(mob instanceof EntityShoggoth shoggoth)) {
            check("shoggoth_" + expected, false, "拿不到修格斯实例");
            return;
        }
        shoggoth.setShoggothType(type);
        String actual = shoggoth.getLootTable().location().getPath();
        String size = shoggoth instanceof EntityGreaterShoggoth ? "greater"
                : shoggoth instanceof EntityLesserShoggoth ? "lesser" : "normal";
        check("shoggoth_" + expected, actual.equals("entities/" + expected),
                size + "+皮" + type + " -> " + actual);
        shoggoth.discard();
    }

    private static void checkRemnant(ServerLevel level, int profession, String expected) {
        Mob mob = ACEntities.REMNANT.get().create(level);
        if (!(mob instanceof EntityRemnant remnant)) {
            check("remnant_" + expected, false, "拿不到残骸商人实例");
            return;
        }
        remnant.setProfession(profession);
        String actual = remnant.getLootTable().location().getPath();
        check("remnant_" + expected, actual.equals("entities/" + expected),
                "职业" + profession + " -> " + actual);
        remnant.discard();
    }

    private static boolean dropsContains(LootParams params, String path, String itemId) {
        LootTable table = server.reloadableRegistries().getLootTable(
                ResourceKey.create(Registries.LOOT_TABLE,
                        ResourceLocation.fromNamespaceAndPath(AbyssalCraft.MOD_ID, path)));
        for (int i = 0; i < 400; i++) {
            RandomSource rnd = RandomSource.create(2000L + i * 104729L);
            for (ItemStack stack : table.getRandomItems(params, rnd.nextLong())) {
                if (!stack.isEmpty() && stack.getItemHolder().unwrapKey()
                        .map(k -> k.location().toString()).orElse("").equals(itemId)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static void check(String name, boolean ok, String detail) {
        if (ok) {
            ++pass;
        } else {
            ++fail;
        }
        AbyssalCraft.LOGGER.info("[LOOT] {} {} {}", name, ok ? "PASS" : "FAIL", detail);
    }
}
