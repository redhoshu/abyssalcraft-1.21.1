package com.shinoow.abyssalcraft.common.potion;

import com.shinoow.abyssalcraft.AbyssalCraft;
import com.shinoow.abyssalcraft.registry.ACItems;
import com.shinoow.abyssalcraft.registry.ACPotions;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionBrewing;
import net.minecraft.world.item.alchemy.Potions;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.brewing.RegisterBrewingRecipesEvent;

/**
 * 原作的 6 条酿造配方（{@code MiscHandler} 第 163–168 行）。
 *
 * <ol>
 *   <li>粗制的药水 + 珊瑚瘟疫腐肉 → 珊瑚瘟疫药水</li>
 *   <li>粗制的药水 + 深渊食尸鬼腐肉 → 珊瑚瘟疫药水</li>
 *   <li>珊瑚瘟疫药水 + 红石 → 珊瑚瘟疫药水（延长）</li>
 *   <li>粗制的药水 + 恐惧碎片 → 恐惧瘟疫药水</li>
 *   <li>恐惧瘟疫药水 + 红石 → 恐惧瘟疫药水（延长）</li>
 *   <li>恐惧瘟疫药水 + 萤石粉 → 恐惧瘟疫药水 II</li>
 * </ol>
 *
 * <p>反物质药水在原作里没有酿造途径（只能靠反物质催化器/仪式获得），因此这里也不加。</p>
 */
@EventBusSubscriber(modid = AbyssalCraft.MOD_ID)
public final class ACBrewingRecipes {

    private ACBrewingRecipes() {}

    @SubscribeEvent
    public static void onRegisterBrewingRecipes(RegisterBrewingRecipesEvent event) {
        PotionBrewing.Builder builder = event.getBuilder();
        builder.addMix(Potions.AWKWARD, ACItems.CORALIUM_PLAGUED_FLESH.get(), ACPotions.CPLAGUE);
        builder.addMix(Potions.AWKWARD, ACItems.ABYSSAL_GHOUL_FLESH.get(), ACPotions.CPLAGUE);
        builder.addMix(ACPotions.CPLAGUE, Items.REDSTONE, ACPotions.CPLAGUE_LONG);
        builder.addMix(Potions.AWKWARD, ACItems.DREAD_FRAGMENT.get(), ACPotions.DPLAGUE);
        builder.addMix(ACPotions.DPLAGUE, Items.REDSTONE, ACPotions.DPLAGUE_LONG);
        builder.addMix(ACPotions.DPLAGUE, Items.GLOWSTONE_DUST, ACPotions.DPLAGUE_STRONG);
    }
}
