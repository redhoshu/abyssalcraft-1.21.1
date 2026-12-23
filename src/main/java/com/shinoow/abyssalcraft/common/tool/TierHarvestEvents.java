package com.shinoow.abyssalcraft.common.tool;

import com.shinoow.abyssalcraft.AbyssalCraft;
import com.shinoow.abyssalcraft.common.block.ACBlockTags;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

/**
 * 还原原作的 4/5/6/8 四档采集等级。
 *
 * <p>原作工具材质档位（{@code AbyssalCraftAPI}）：渊素 4、精炼珊瑚 5、惧质 6、以太 8；方块侧用
 * {@code setHarvestLevel("pickaxe", N)} 写 0/2/3/4/5/6/8。1.21 的 {@code Tier} 只有四档，高等级方块改成
 * 挂 {@link ACBlockTags} 里的自定义标签，再用 {@link PlayerEvent.HarvestCheck} 按手持镐的实际档位裁决：
 * 原版钻石镐（档位 3）及以下挖不出掉落，渊素镐挖得动 4 档、精炼珊瑚 5 档、惧质 6 档，只有以太镐能挖
 * 8 档（惧质 6 也不够，与原作一致）。</p>
 */
@EventBusSubscriber(modid = AbyssalCraft.MOD_ID)
public final class TierHarvestEvents {

    /** 渊素档。 */
    private static final int TIER_ABYSSALNITE = 4;
    /** 精炼珊瑚档。 */
    private static final int TIER_REFINED_CORALIUM = 5;
    /** 惧质档。 */
    private static final int TIER_DREADIUM = 6;
    /** 以太档。 */
    private static final int TIER_ETHAXIUM = 8;

    private TierHarvestEvents() {}

    @SubscribeEvent
    public static void onHarvestCheck(PlayerEvent.HarvestCheck event) {
        BlockState state = event.getTargetBlock();
        if (requiredTier(state) <= 0) {
            return;
        }
        Player player = event.getEntity();
        event.setCanHarvest(resolve(state, player.getMainHandItem(), player.isCreative()));
    }

    /**
     * 最终裁决：方块是否对这把工具出掉落。自定义等级标签之外返回 {@code null}（交回原版逻辑）。
     * 供事件与自检探针共用。
     */
    public static Boolean resolve(BlockState state, ItemStack stack, boolean creative) {
        int required = requiredTier(state);
        if (required <= 0) {
            return null;
        }
        if (creative) {
            return Boolean.TRUE;
        }
        return heldTier(stack) >= required;
    }

    /** 方块要求的原作等级，0 表示不受本机制约束。 */
    private static int requiredTier(BlockState state) {
        if (state.is(ACBlockTags.NEEDS_ETHAXIUM_TOOL)) {
            return TIER_ETHAXIUM;
        }
        if (state.is(ACBlockTags.NEEDS_DREADIUM_TOOL)) {
            return TIER_DREADIUM;
        }
        if (state.is(ACBlockTags.NEEDS_REFINED_CORALIUM_TOOL)) {
            return TIER_REFINED_CORALIUM;
        }
        if (state.is(ACBlockTags.NEEDS_ABYSSALNITE_TOOL)) {
            return TIER_ABYSSALNITE;
        }
        return 0;
    }

    /** 手持物品的原作镐档位；非本模组镐（含原版钻石/下界合金镐）一律 0。 */
    private static int heldTier(ItemStack stack) {
        if (stack.isEmpty() || !stack.is(ItemTags.PICKAXES)) {
            return 0;
        }
        String path = BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath();
        if (path.startsWith("ethaxium_")) {
            return TIER_ETHAXIUM;
        }
        if (path.startsWith("dreadium_")) {
            return TIER_DREADIUM;
        }
        if (path.startsWith("refined_coralium_")) {
            return TIER_REFINED_CORALIUM;
        }
        if (path.startsWith("abyssalnite_")) {
            return TIER_ABYSSALNITE;
        }
        return 0;
    }
}
