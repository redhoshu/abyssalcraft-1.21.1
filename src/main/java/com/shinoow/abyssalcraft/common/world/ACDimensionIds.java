package com.shinoow.abyssalcraft.common.world;

import com.shinoow.abyssalcraft.AbyssalCraft;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;

/**
 * 四个深渊维度的钥匙。顺序即传送链路：主世界 → 深渊荒原 → 恐惧之地 → 奥莫索 → 黑暗领域 → 主世界。
 */
public final class ACDimensionIds {

    public static final ResourceKey<Level> ABYSSAL_WASTELAND =
            ResourceKey.create(Registries.DIMENSION, ResourceLocation.fromNamespaceAndPath(AbyssalCraft.MOD_ID, "abyssal_wasteland"));
    public static final ResourceKey<Level> DREADLANDS =
            ResourceKey.create(Registries.DIMENSION, ResourceLocation.fromNamespaceAndPath(AbyssalCraft.MOD_ID, "dreadlands"));
    public static final ResourceKey<Level> OMOTHOL =
            ResourceKey.create(Registries.DIMENSION, ResourceLocation.fromNamespaceAndPath(AbyssalCraft.MOD_ID, "omothol"));
    public static final ResourceKey<Level> DARK_REALM =
            ResourceKey.create(Registries.DIMENSION, ResourceLocation.fromNamespaceAndPath(AbyssalCraft.MOD_ID, "dark_realm"));

    private ACDimensionIds() {
    }

    /** 按原作链路给出下一个维度：主世界 → 荒原 → 恐惧之地 → 奥莫索 → 黑暗领域 → 主世界。 */
    public static ResourceKey<Level> next(ResourceKey<Level> current) {
        if (current == Level.OVERWORLD) {
            return ABYSSAL_WASTELAND;
        }
        if (current == ABYSSAL_WASTELAND) {
            return DREADLANDS;
        }
        if (current == DREADLANDS) {
            return OMOTHOL;
        }
        if (current == OMOTHOL) {
            return DARK_REALM;
        }
        return Level.OVERWORLD;
    }
}
