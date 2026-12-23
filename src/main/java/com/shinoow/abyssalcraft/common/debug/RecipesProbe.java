package com.shinoow.abyssalcraft.common.debug;

import com.shinoow.abyssalcraft.AbyssalCraft;
import com.shinoow.abyssalcraft.api.recipe.MachineRecipes;
import com.shinoow.abyssalcraft.api.recipe.MachineRecipeTable;
import com.shinoow.abyssalcraft.registry.ACDataComponents;
import com.shinoow.abyssalcraft.registry.ACItems;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * 机器配方表自检（{@code -Precipesprobe=true}）。
 *
 * <p>1.12 靠 metadata 区分的方块在 1.13+ 拆成独立注册名，搬运时如果把 metadata 丢掉，
 * 多条配方会塌成同一个 id；运行期按输入建索引（`putIfAbsent`）只留第一条，其余永远查不到。
 * 这条探针就是给「石头 7 变体 / 海晶石 3 变体 / 煤炭与木炭」以及「物质化材料数量」做回归。
 */
@EventBusSubscriber(modid = AbyssalCraft.MOD_ID, value = Dist.DEDICATED_SERVER)
public final class RecipesProbe {

    private static final boolean ENABLED = Boolean.getBoolean("abyssalcraft.recipesprobe");

    private static int startedTick = -1;
    private static int pass;
    private static int fail;

    private RecipesProbe() {}

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        if (!ENABLED) {
            return;
        }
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

        // ---- 表规模（原作调用 46/48+61/68 条，扣掉依赖其它模组矿物词典的条件配方后的落地条数） ----
        check("transmute_count", MachineRecipes.TRANSMUTES.size() == 34,
                "嬗变=" + MachineRecipes.TRANSMUTES.size());
        check("crystal_count", MachineRecipes.CRYSTALS.size() == 78,
                "结晶=" + MachineRecipes.CRYSTALS.size());
        check("materialize_count", MachineRecipes.MATERIALS.size() == 68,
                "物质化=" + MachineRecipes.MATERIALS.size());

        // ---- 矿物词典写成 String 的那几条：数量形式与标签产物 ----
        check("crystallize_nitre",
                MachineRecipeTable.crystalResults(MachineRecipeTable.stack("abyssalcraft:nitre", 1)).size() == 2,
                "硝石 → 钾晶体 + 硝酸盐晶体（原作 String 重载 1+1）");
        boolean wildcardCoal = false;
        for (MachineRecipes.Crystal recipe : MachineRecipes.CRYSTALS) {
            if ("minecraft:charcoal".equals(recipe.input())) {
                wildcardCoal = true;
            }
        }
        check("wildcard_coal_expanded", wildcardCoal,
                "煤炭通配 meta 展开后木炭也能结出碳晶体");

        int tagRecipes = 0;
        for (MachineRecipes.Materialize recipe : MachineRecipes.MATERIALS) {
            if (recipe.output().startsWith("#")) {
                ++tagRecipes;
            }
        }
        check("tag_recipes_kept", tagRecipes == 5,
                "标签产物配方（原木/木板/树苗/树叶/生肉）=" + tagRecipes);
        int expanded = 0;
        for (MachineRecipes.Materialize recipe : MachineRecipeTable.materials()) {
            if (recipe.output().startsWith("minecraft:") && recipe.inputs().size() == 3
                    && recipe.inputs().get(0).id().endsWith("carbon_crystal")) {
                ++expanded;
            }
        }
        check("tag_expanded", expanded >= 30,
                "原木/木板/树苗/树叶展开成 " + expanded + " 条（每件木头一条）");

        // ---- 结晶输入不再塌陷 ----
        Set<String> crystalInputs = new HashSet<>();
        for (MachineRecipes.Crystal recipe : MachineRecipes.CRYSTALS) {
            crystalInputs.add(recipe.input());
        }
        check("crystal_prismarine", crystalInputs.contains("minecraft:prismarine"), "普通海晶石");
        check("crystal_prismarine_bricks", crystalInputs.contains("minecraft:prismarine_bricks"),
                "海晶石砖（原来塌成 prismarine）");
        check("crystal_dark_prismarine", crystalInputs.contains("minecraft:dark_prismarine"),
                "暗海晶石（原来塌成 prismarine）");

        // ---- 物质化产物不再塌陷 ----
        Set<String> outputs = new HashSet<>();
        for (MachineRecipes.Materialize recipe : MachineRecipes.MATERIALS) {
            outputs.add(recipe.output());
        }
        for (String id : List.of("minecraft:stone", "minecraft:granite", "minecraft:polished_granite",
                "minecraft:diorite", "minecraft:polished_diorite", "minecraft:andesite",
                "minecraft:polished_andesite")) {
            check("materialize_" + id.substring(10), outputs.contains(id), id);
        }
        check("materialize_charcoal", outputs.contains("minecraft:charcoal"), "木炭（原来塌成 coal）");
        check("materialize_prismarine_bricks", outputs.contains("minecraft:prismarine_bricks"), "海晶石砖");
        check("materialize_dark_prismarine", outputs.contains("minecraft:dark_prismarine"), "暗海晶石");

        // ---- 材料数量被保留 ----
        MachineRecipes.Materialize bricks = recipeFor("minecraft:prismarine_bricks");
        check("input_count_kept", bricks != null && bricks.inputs().size() == 2
                        && bricks.inputs().get(0).count() == 9 && bricks.inputs().get(1).count() == 9,
                bricks == null ? "配方缺失" : "海晶石砖要 9+9");

        // ---- 展示格不重复 ----
        ItemStack bag = new ItemStack(ACItems.CRYSTAL_BAG.get());
        List<ItemStack> contents = new ArrayList<>();
        for (String id : List.of("abyssalcraft:silica_crystal", "abyssalcraft:magnesia_crystal")) {
            for (int i = 0; i < 9; ++i) {
                contents.add(MachineRecipeTable.stack(id, 1));
            }
        }
        bag.set(ACDataComponents.ITEM_CONTAINER.get(), contents);
        List<ItemStack> listed = MachineRecipeTable.materializable(bag);
        Set<ResourceLocation> listedKeys = new HashSet<>();
        boolean duplicated = false;
        for (ItemStack shown : listed) {
            if (!listedKeys.add(BuiltInRegistries.ITEM.getKey(shown.getItem()))) {
                duplicated = true;
            }
        }
        check("materializable_no_dupe", !duplicated, "展示格条目=" + listed.size());
        check("materializable_has_granite", listedKeys.contains(id("minecraft:granite")),
                "袋里只有硅+镁，也能列出花岗岩等变体");

        // ---- 数量不足时不可做，够了才可做 ----
        ItemStack thin = new ItemStack(ACItems.CRYSTAL_BAG.get());
        List<ItemStack> few = new ArrayList<>();
        for (int i = 0; i < 3; ++i) {
            few.add(MachineRecipeTable.stack("abyssalcraft:silica_crystal", 1));
        }
        for (int i = 0; i < 3; ++i) {
            few.add(MachineRecipeTable.stack("abyssalcraft:beryl_crystal", 1));
        }
        thin.set(ACDataComponents.ITEM_CONTAINER.get(), few);
        check("not_enough_rejected",
                !MachineRecipeTable.canMaterialize(MachineRecipeTable.stack("minecraft:prismarine", 1), thin),
                "3+3 个晶体做不出海晶石（要 4+4）");

        ItemStack rich = new ItemStack(ACItems.CRYSTAL_BAG.get());
        List<ItemStack> many = new ArrayList<>();
        many.add(MachineRecipeTable.stack("abyssalcraft:silica_crystal", 6));
        many.add(MachineRecipeTable.stack("abyssalcraft:beryl_crystal", 6));
        rich.set(ACDataComponents.ITEM_CONTAINER.get(), many);
        check("enough_accepted",
                MachineRecipeTable.canMaterialize(MachineRecipeTable.stack("minecraft:prismarine", 1), rich),
                "6+6 个晶体可以");

        // ---- 扣料按数量扣，从同一格取 4 个 ----
        ItemStack prismarine = MachineRecipeTable.stack("minecraft:prismarine", 1);
        boolean taken = MachineRecipeTable.consumeFor(prismarine, rich);
        int silicaLeft = countOf(rich, "abyssalcraft:silica_crystal");
        int berylLeft = countOf(rich, "abyssalcraft:beryl_crystal");
        check("consume_by_count", taken && silicaLeft == 2 && berylLeft == 2,
                "6+6 做一次海晶石后剩 " + silicaLeft + "+" + berylLeft + "（应为 2+2，不是 5+5）");

        AbyssalCraft.LOGGER.info("[RECIPES] ===== 汇总 PASS={} FAIL={} =====", pass, fail);
        event.getServer().halt(false);
    }

    private static MachineRecipes.Materialize recipeFor(String output) {
        for (MachineRecipes.Materialize recipe : MachineRecipes.MATERIALS) {
            if (recipe.output().equals(output)) {
                return recipe;
            }
        }
        return null;
    }

    private static ResourceLocation id(String value) {
        return ResourceLocation.tryParse(value);
    }

    private static int countOf(ItemStack bag, String id) {
        int total = 0;
        for (ItemStack slot : MachineRecipeTable.bagContents(bag)) {
            if (!slot.isEmpty() && id.equals(String.valueOf(BuiltInRegistries.ITEM.getKey(slot.getItem())))) {
                total += slot.getCount();
            }
        }
        return total;
    }

    private static void check(String name, boolean ok, String detail) {
        if (ok) {
            ++pass;
        } else {
            ++fail;
        }
        AbyssalCraft.LOGGER.info("[RECIPES] {} {} {}", name, ok ? "PASS" : "FAIL", detail);
    }
}
