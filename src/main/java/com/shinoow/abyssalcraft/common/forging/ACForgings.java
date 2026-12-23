package com.shinoow.abyssalcraft.common.forging;

import com.shinoow.abyssalcraft.api.recipe.AnvilForging;
import com.shinoow.abyssalcraft.api.recipe.AnvilForgingRecipes;
import com.shinoow.abyssalcraft.api.recipe.AnvilForgingType;
import com.shinoow.abyssalcraft.registry.ACBlocks;
import com.shinoow.abyssalcraft.registry.ACItems;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.event.AnvilUpdateEvent;

/**
 * 铁砧锻造（原作 {@code AbyssalCrafting#addForgings} 的符咒部分）。
 * <p>
 * 原作把三枚增幅符咒（范围 / 能量 / 持续）做成「基底符咒 + 原版材料」在铁砧上敲出来：
 * 箭 → 范围、火药 → 能量、红石 → 持续；对 7 尊神祇符咒同样成立。这里 1:1 复刻这 24 条，
 * 花费固定 1 级。原作的「PE 方块 + 维度戒指」那批锻造依赖本仓尚未移植的能量基座与戒指，
 * 暂不登记（缺输入物品，编不出配方）。
 */
public final class ACForgings {

    private ACForgings() {}

    public static void init() {
        AnvilForgingRecipes recipes = AnvilForgingRecipes.instance();

        // 无神祇的仪式符咒
        forge(recipes, ACItems.RITUAL_CHARM.get(), Items.ARROW, ACItems.RITUAL_CHARM_RANGE.get());
        forge(recipes, ACItems.RITUAL_CHARM.get(), Items.GUNPOWDER, ACItems.RITUAL_CHARM_POWER.get());
        forge(recipes, ACItems.RITUAL_CHARM.get(), Items.REDSTONE, ACItems.RITUAL_CHARM_DURATION.get());

        // 7 尊神祇符咒：地图里成对存在 <deity>_charm / _range / _power / _duration
        ACItems.deityCharmTable().forEach((name, holder) -> {
            if (!name.endsWith("_charm")) {
                return;
            }
            var range = ACItems.deityCharmTable().get(name + "_range");
            var power = ACItems.deityCharmTable().get(name + "_power");
            var duration = ACItems.deityCharmTable().get(name + "_duration");
            if (range == null || power == null || duration == null) {
                return;
            }
            forge(recipes, holder.get(), Items.ARROW, range.get());
            forge(recipes, holder.get(), Items.GUNPOWDER, power.get());
            forge(recipes, holder.get(), Items.REDSTONE, duration.get());
        });

        // 维度戒指 → 对应维度的能量设备（原作 AbyssalCrafting 的 base/dimension 十连锻造，5 台 × 10 = 50 条）。
        Item[] baseMachines = {
                ACBlocks.ENERGY_PEDESTAL.get().asItem(),
                ACBlocks.ENERGY_COLLECTOR.get().asItem(),
                ACBlocks.ENERGY_CONTAINER.get().asItem(),
                ACBlocks.PE_RELAY.get().asItem(),
                ACBlocks.SACRIFICIAL_ALTAR.get().asItem()
        };
        Item[][] dimensionMachines = {
                {ACBlocks.OVERWORLD_ENERGY_PEDESTAL.get().asItem(),
                        ACBlocks.OVERWORLD_ENERGY_COLLECTOR.get().asItem(),
                        ACBlocks.OVERWORLD_ENERGY_CONTAINER.get().asItem(),
                        ACBlocks.OVERWORLD_ENERGY_RELAY.get().asItem(),
                        ACBlocks.OVERWORLD_SACRIFICIAL_ALTAR.get().asItem()},
                {ACBlocks.ABYSSAL_WASTELAND_ENERGY_PEDESTAL.get().asItem(),
                        ACBlocks.ABYSSAL_WASTELAND_ENERGY_COLLECTOR.get().asItem(),
                        ACBlocks.ABYSSAL_WASTELAND_ENERGY_CONTAINER.get().asItem(),
                        ACBlocks.ABYSSAL_WASTELAND_ENERGY_RELAY.get().asItem(),
                        ACBlocks.ABYSSAL_WASTELAND_SACRIFICIAL_ALTAR.get().asItem()},
                {ACBlocks.DREADLANDS_ENERGY_PEDESTAL.get().asItem(),
                        ACBlocks.DREADLANDS_ENERGY_COLLECTOR.get().asItem(),
                        ACBlocks.DREADLANDS_ENERGY_CONTAINER.get().asItem(),
                        ACBlocks.DREADLANDS_ENERGY_RELAY.get().asItem(),
                        ACBlocks.DREADLANDS_SACRIFICIAL_ALTAR.get().asItem()},
                {ACBlocks.OMOTHOL_ENERGY_PEDESTAL.get().asItem(),
                        ACBlocks.OMOTHOL_ENERGY_COLLECTOR.get().asItem(),
                        ACBlocks.OMOTHOL_ENERGY_CONTAINER.get().asItem(),
                        ACBlocks.OMOTHOL_ENERGY_RELAY.get().asItem(),
                        ACBlocks.OMOTHOL_SACRIFICIAL_ALTAR.get().asItem()}
        };
        Item[] rings = {
                ACItems.RING_OVERWORLD.get(), ACItems.RING_ABYSSAL_WASTELAND.get(),
                ACItems.RING_DREADLANDS.get(), ACItems.RING_OMOTHOL.get()
        };
        for (int machine = 0; machine < baseMachines.length; machine++) {
            for (int dim = 0; dim < rings.length; dim++) {
                forgeDefault(recipes, baseMachines[machine], rings[dim], dimensionMachines[dim][machine]);
            }
            // 维度之间单向递进：主世界 → 深渊荒原 → 恐惧之地 → 奥莫托
            for (int from = 0; from < rings.length; from++) {
                for (int to = from + 1; to < rings.length; to++) {
                    forgeDefault(recipes, dimensionMachines[from][machine], rings[to],
                            dimensionMachines[to][machine]);
                }
            }
        }

        long defaults = recipes.getRecipes().stream().filter(r -> r.getType() == AnvilForgingType.DEFAULT).count();
        long charms = recipes.getRecipes().stream()
                .filter(r -> r.getType() == AnvilForgingType.RITUAL_CHARM).count();
        com.shinoow.abyssalcraft.AbyssalCraft.LOGGER.info("[AbyssalCraft] 铁砧锻造：铁砧页 {} 条 / 符咒页 {} 条；机器配方表 {}",
                defaults, charms, com.shinoow.abyssalcraft.api.recipe.MachineRecipeTable.summary());
        com.shinoow.abyssalcraft.AbyssalCraft.LOGGER.info("[AbyssalCraft] {}",
                com.shinoow.abyssalcraft.api.recipe.MachineRecipeTable.selfTest());
    }

    private static void forge(AnvilForgingRecipes recipes, Item base, Item material, Item result) {
        // 这 24 条都是符咒（原作 setType(RITUAL_CHARM)），书本「仪式符咒」页靠它筛出来
        recipes.forge(new AnvilForging(new ItemStack(base), new ItemStack(material), new ItemStack(result))
                .withType(AnvilForgingType.RITUAL_CHARM));
    }

    /** 维度戒指那 50 条走 {@link AnvilForgingType#DEFAULT}，书本「铁砧」页显示这批。 */
    private static void forgeDefault(AnvilForgingRecipes recipes, Item base, Item material, Item result) {
        recipes.forge(new AnvilForging(new ItemStack(base), new ItemStack(material), new ItemStack(result))
                .withType(AnvilForgingType.DEFAULT));
    }

    /** 铁砧更新：命中登记表就把产物和花费写回去，原版逻辑其余部分保持不变。 */
    public static void onAnvilUpdate(AnvilUpdateEvent event) {
        AnvilForging recipe = AnvilForgingRecipes.instance().find(event.getLeft(), event.getRight());
        if (recipe == null) {
            return;
        }
        event.setOutput(recipe.getOutput());
        event.setCost(recipe.getPrice());
        event.setMaterialCost(1);
    }
}
