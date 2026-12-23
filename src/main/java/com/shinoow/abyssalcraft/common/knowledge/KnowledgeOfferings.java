package com.shinoow.abyssalcraft.common.knowledge;

import com.shinoow.abyssalcraft.api.knowledge.KnowledgeType;
import com.shinoow.abyssalcraft.api.knowledge.ResearchRegistry;
import com.shinoow.abyssalcraft.registry.ACItems;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * 原作 {@code ItemHandler} 第 633–643 行的 11 条供奉物注册。
 * <p>
 * 1.12.2 里这批数据只写不读（{@code isOffering} 无任何调用方），属于给后续 GUI 预留的表；
 * 这里按 1:1 补齐同样的注册与查询接口，不额外造玩法。
 */
public final class KnowledgeOfferings {

    private KnowledgeOfferings() {}

    public static void init() {
        ResearchRegistry registry = ResearchRegistry.instance();

        registry.addOffering(KnowledgeType.BASE, new ItemStack(ACItems.GHOUL_FLESH.get()));
        registry.addOffering(KnowledgeType.BASE, new ItemStack(Items.ROTTEN_FLESH));

        registry.addOffering(KnowledgeType.ABYSSAL, new ItemStack(ACItems.ABYSSAL_GHOUL_FLESH.get()));
        registry.addOffering(KnowledgeType.ABYSSAL, new ItemStack(ACItems.CORALIUM_PLAGUED_FLESH.get()));
        registry.addOffering(KnowledgeType.ABYSSAL, new ItemStack(ACItems.SKIN_ABYSSALWASTELAND.get()));

        registry.addOffering(KnowledgeType.DREAD, new ItemStack(ACItems.DREADED_GHOUL_FLESH.get()));
        registry.addOffering(KnowledgeType.DREAD, new ItemStack(ACItems.SKIN_DREADLANDS.get()));
        registry.addOffering(KnowledgeType.DREAD, new ItemStack(ACItems.DREAD_FRAGMENT.get()));

        registry.addOffering(KnowledgeType.OMOTHOL, new ItemStack(ACItems.OMOTHOL_GHOUL_FLESH.get()));
        registry.addOffering(KnowledgeType.OMOTHOL, new ItemStack(ACItems.SKIN_OMOTHOL.get()));

        registry.addOffering(KnowledgeType.SHADOW, new ItemStack(ACItems.SHADOW_GHOUL_FLESH.get()));
    }
}
