package com.shinoow.abyssalcraft.common.debug;

import java.util.ArrayList;
import java.util.List;

import com.shinoow.abyssalcraft.AbyssalCraft;
import com.shinoow.abyssalcraft.common.recipe.ACRecipeGate;
import com.shinoow.abyssalcraft.config.ACConfig;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

/**
 * 第 28 批自检：熔炼配方全量补齐 + `smelting_recipes` 开关（{@code -Precipeprobe=true}）。
 */
@EventBusSubscriber(modid = AbyssalCraft.MOD_ID, value = Dist.DEDICATED_SERVER)
public final class RecipeGateProbe {

    private static final boolean ENABLED = Boolean.getBoolean("abyssalcraft.recipeprobe");

    private static int pass;
    private static int fail;

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        if (!ENABLED) {
            return;
        }
        var manager = event.getServer().getRecipeManager();

        // 基础熔炼配方（原 AbyssalCrafting 64~100 行那批，共 30 条）
        int base = 0;
        for (RecipeHolder<?> holder : manager.getRecipes()) {
            String id = holder.id().toString();
            if (id.startsWith("abyssalcraft:smelting/")) {
                base++;
            }
        }
        check("base_smelting_30(" + base + ")", base == 30);

        // 护甲熔炼（16 条，受配置控制）
        int armor = countArmor(manager.getRecipes());
        check("armor_smelting_20(" + armor + ")", armor == 20);

        // 具体配方抽查：珊瑚ium 碎片 → 2 个精炼珊瑚ium锭
        var chunk = manager.byKey(ResourceLocation.parse("abyssalcraft:smelting/coralium_chunk"));
        check("coralium_chunk_recipe", chunk.isPresent());
        if (chunk.isPresent()) {
            var result = chunk.get().value().getResultItem(event.getServer().registryAccess());
            check("coralium_chunk_yields_2_ingots(" + result.getCount() + ")",
                    result.getCount() == 2
                            && result.getItem() == com.shinoow.abyssalcraft.registry.ACItems.REFINED_CORALIUM_INGOT.get());
        }

        // 配置默认开：不过滤
        check("config_smelting_true", ACConfig.smeltingRecipes());
        check("filter_enabled_noop", ACRecipeGate.filter(manager, true) == 0);

        // 原版是否自带皮革盔甲回炉（决定要不要重复添加）
        var vanillaLeather = manager.getRecipesFor(RecipeType.SMELTING,
                new net.minecraft.world.item.crafting.SingleRecipeInput(
                        new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.LEATHER_HELMET)),
                event.getServer().overworld());
        log("[INFO] vanilla_leather_helmet_smelting_count=" + vanillaLeather.size());

        // 关闭时应当精确移除 16 条
        List<RecipeHolder<?>> backup = new ArrayList<>(manager.getRecipes());
        int removed = ACRecipeGate.filter(manager, false);
        check("filter_disabled_removed_20(" + removed + ")", removed == 20);
        check("filter_disabled_left_0(" + countArmor(manager.getRecipes()) + ")",
                countArmor(manager.getRecipes()) == 0);
        check("base_recipes_untouched", manager.getRecipesFor(RecipeType.SMELTING,
                new net.minecraft.world.item.crafting.SingleRecipeInput(
                        new net.minecraft.world.item.ItemStack(
                                com.shinoow.abyssalcraft.registry.ACBlocks.DARKSTONE_COBBLESTONE.get())),
                event.getServer().overworld()).size() > 0);

        // 复原，别影响后面的自检
        manager.replaceRecipes(backup);
        check("restored_20(" + countArmor(manager.getRecipes()) + ")", countArmor(manager.getRecipes()) == 20);

        log("===== 汇总 PASS=" + pass + " FAIL=" + fail + " =====");
        event.getServer().halt(false);
    }

    private static int countArmor(Iterable<RecipeHolder<?>> recipes) {
        int n = 0;
        for (RecipeHolder<?> holder : recipes) {
            if (holder.id().toString().startsWith(ACRecipeGate.GATED_PREFIX)) {
                n++;
            }
        }
        return n;
    }

    private static void check(String name, boolean ok) {
        if (ok) {
            pass++;
            log("[PASS] " + name);
        } else {
            fail++;
            log("[FAIL] " + name);
        }
    }

    private static void log(String msg) {
        AbyssalCraft.LOGGER.info("[RECIPE] {}", msg);
    }

    private RecipeGateProbe() {}
}
