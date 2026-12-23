package com.shinoow.abyssalcraft.common.tool;

import com.shinoow.abyssalcraft.registry.ACBlocks;
import java.util.Set;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 魂素镐（原作 {@code common/items/ItemEthaxiumPickaxe}）。
 * <p>
 * 对魂素系建材（魂素砖/柱/台阶/楼梯/栅栏、暗魂素系全套、裂纹与雕纹变体、魂素块、魂素矿石、
 * 物质化器）挖掘速度 ×10 —— 原作 {@code getDestroySpeed} 里那张 17 个方块的表。
 */
public class ItemEthaxiumPickaxe extends PickaxeItem {

    private static final Set<Block> EFFECTIVE = Set.of(
            ACBlocks.ETHAXIUM.get(),
            ACBlocks.BLOCK_OF_ETHAXIUM.get(),
            ACBlocks.ETHAXIUM_BRICK.get(),
            ACBlocks.CHISELED_ETHAXIUM_BRICK.get(),
            ACBlocks.CRACKED_ETHAXIUM_BRICK.get(),
            ACBlocks.ETHAXIUM_BRICK_SLAB.get(),
            ACBlocks.ETHAXIUM_BRICK_STAIRS.get(),
            ACBlocks.ETHAXIUM_FENCE.get(),
            ACBlocks.ETHAXIUM_PILLAR.get(),
            ACBlocks.DARK_ETHAXIUM_BRICK.get(),
            ACBlocks.CHISELED_DARK_ETHAXIUM_BRICK.get(),
            ACBlocks.DARK_ETHAXIUM_BRICK_SLAB.get(),
            ACBlocks.DARK_ETHAXIUM_BRICK_STAIRS.get(),
            ACBlocks.DARK_ETHAXIUM_BRICK_FENCE.get(),
            ACBlocks.DARK_ETHAXIUM_PILLAR.get(),
            ACBlocks.MATERIALIZER.get());

    public ItemEthaxiumPickaxe(Tier tier, Properties properties) {
        super(tier, properties);
    }

    @Override
    public float getDestroySpeed(ItemStack stack, BlockState state) {
        if (EFFECTIVE.contains(state.getBlock())) {
            return this.getTier().getSpeed() * 10.0F;
        }
        return super.getDestroySpeed(stack, state);
    }
}
