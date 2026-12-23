package com.shinoow.abyssalcraft.common.block;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;

/**
 * 本模组的方块标签。
 *
 * <p>原作 1.12.2 用 {@code setHarvestLevel("pickaxe", N)} 直接写采集等级，1.21 的 {@code Tier} 只剩四档
 * （木/石/铁/钻石/下界合金），表达不了原作的自定义等级 4/5/8。这里用自定义标签还原：方块挂标签，
 * 由 {@link com.shinoow.abyssalcraft.common.tool.TierHarvestEvents} 在 {@code HarvestCheck} 里按手持
 * 镐的实际档位放行，原版低档镐一律挖不出掉落。</p>
 *
 * <p>对应关系：{@code needs_abyssalnite_tool}=原作 4（渊素）、{@code needs_refined_coralium_tool}=原作 5
 * （精炼珊瑚）、{@code needs_ethaxium_tool}=原作 8（以太）。</p>
 */
public final class ACBlockTags {

    /** 原作 harvestLevel 4：需要渊素镐及以上。 */
    public static final TagKey<Block> NEEDS_ABYSSALNITE_TOOL = create("needs_abyssalnite_tool");
    /** 原作 harvestLevel 5：需要精炼珊瑚镐及以上。 */
    public static final TagKey<Block> NEEDS_REFINED_CORALIUM_TOOL = create("needs_refined_coralium_tool");
    /** 原作 harvestLevel 6：需要惧质镐及以上（奥穆索石、惧质块）。 */
    public static final TagKey<Block> NEEDS_DREADIUM_TOOL = create("needs_dreadium_tool");
    /** 原作 harvestLevel 8：需要以太镐（惧质镐 6 也不够）。 */
    public static final TagKey<Block> NEEDS_ETHAXIUM_TOOL = create("needs_ethaxium_tool");

    private ACBlockTags() {}

    private static TagKey<Block> create(String path) {
        return TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("abyssalcraft", path));
    }
}
