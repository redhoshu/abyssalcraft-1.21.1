package com.shinoow.abyssalcraft.client.model;

import com.shinoow.abyssalcraft.AbyssalCraft;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.resources.ResourceLocation;

/** 模型层定义（1.21 需要显式 bake，替代 1.12 的 new ModelGhoul()）。 */
public final class GhoulModelLayers {

    public static final ModelLayerLocation GHOUL = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath(AbyssalCraft.MOD_ID, "ghoul"), "main");

    private GhoulModelLayers() {}
}
