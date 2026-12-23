package com.shinoow.abyssalcraft.integration.jei;

import com.shinoow.abyssalcraft.api.ritual.NecronomiconRitual;
import com.shinoow.abyssalcraft.api.ritual.Offering;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/**
 * 仪式配方视图：八基座供品 + 祭坛祭品 + 书本等级 + PE + 生效维度。
 *
 * @param id        仪式标识（同时用于 JEI 去重）
 * @param name      仪式显示名
 * @param offerings 八基座上的供品（每项可能有多个候选，如「任意雕像」）
 * @param sacrifice 祭坛上需要摆的东西（可能多个候选，空表示不需要）
 * @param bookType  需要的死灵之书等级
 * @param pe        仪式消耗
 * @param dimension 限定维度，null 表示任意维度
 */
public record RitualRecipe(ResourceLocation id, Component name, List<Offering> offerings,
                           List<ItemStack> sacrifice, int bookType, float pe,
                           @Nullable ResourceLocation dimension) {

    public static RitualRecipe of(NecronomiconRitual ritual) {
        List<ItemStack> sacrifices = new ArrayList<>();
        for (String id : ritual.getSacrifices()) {
            ResourceLocation location = ResourceLocation.tryParse(id);
            if (location != null) {
                BuiltInRegistries.ITEM.getOptional(location).ifPresent(item -> sacrifices.add(new ItemStack(item)));
            }
        }
        return new RitualRecipe(ritual.getId(),
                Component.translatable(ritual.getUnlocalizedName()),
                ritual.getOfferings(), sacrifices, ritual.getBookType(), ritual.getRequiredEnergy(),
                ritual.getDimension());
    }
}
