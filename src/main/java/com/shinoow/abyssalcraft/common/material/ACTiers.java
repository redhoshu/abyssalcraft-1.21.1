package com.shinoow.abyssalcraft.common.material;

import com.shinoow.abyssalcraft.registry.ACItems;
import java.util.function.Supplier;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;

/**
 * 四档工具材质，数值 1:1 取自原作 {@code AbyssalCraftAPI}：
 * <ul>
 *   <li>渊素：耐久 1261、速度 10、伤害 4、附魔 12</li>
 *   <li>精炼珊瑚：1800 / 12 / 5 / 13</li>
 *   <li>惧质：2300 / 14 / 6 / 14</li>
 *   <li>魂素：2800 / 16 / 8 / 20</li>
 * </ul>
 * 1.21.1 的 {@link Tier} 去掉了采集等级，改由 {@code incorrectBlocksForDrops} 标签表达；
 * 原作这四档都不低于下界合金，统一挂 {@code INCORRECT_FOR_NETHERITE_TOOL}（即下界合金
 * 也挖不动的才减速），与原作「全部可挖」基本等价。
 */
public final class ACTiers {

    private static final TagKey<Block> MINES_EVERYTHING = BlockTags.INCORRECT_FOR_NETHERITE_TOOL;

    public static final Tier ABYSSALNITE = new SimpleTier(
            1261, 10.0F, 4.0F, 12, () -> Ingredient.of(ACItems.ABYSSALNITE_INGOT.get()));
    public static final Tier REFINED_CORALIUM = new SimpleTier(
            1800, 12.0F, 5.0F, 13, () -> Ingredient.of(ACItems.REFINED_CORALIUM_INGOT.get()));
    public static final Tier DREADIUM = new SimpleTier(
            2300, 14.0F, 6.0F, 14, () -> Ingredient.of(ACItems.DREADIUM_INGOT.get()));
    public static final Tier ETHAXIUM = new SimpleTier(
            2800, 16.0F, 8.0F, 20, () -> Ingredient.of(ACItems.ETHAXIUM_INGOT.get()));

    /** 惧质太刀：原作 1000 耐久、极慢挖掘、附魔 14（伤害由 createAttributes 补到 11）。 */
    /** 惧质太刀：原作 1000 耐久、极慢挖掘、攻击材质 11、附魔 14。 */
    public static final Tier DREADIUM_KATANA = new SimpleTier(
            1000, 1.0F, 11.0F, 14, () -> Ingredient.of(ACItems.DREADIUM_INGOT.get()));
    /** 骨棒：原作 1500 耐久、不可附魔、用骨头修（攻击力 19 由 createAttributes 给）。 */
    public static final Tier CUDGEL = new SimpleTier(
            1500, 1.0F, 0.0F, 0, () -> Ingredient.of(net.minecraft.world.item.Items.BONE));
    /** 灵魂收割者：原作 2000 耐久、伤害 26、附魔 0、用暗影宝石修。 */
    public static final Tier SOUL_REAPER = new SimpleTier(
            2000, 1.0F, 26.0F, 0, () -> Ingredient.of(ACItems.SHADOW_GEM.get()));

    private ACTiers() {}

    /** 空白「不可挖掘」标签：本模组的四档工具不吃任何方块惩罚。 */
    private record SimpleTier(int uses, float speed, float damage, int enchantment,
                              Supplier<Ingredient> repair) implements Tier {

        @Override
        public int getUses() {
            return uses;
        }

        @Override
        public float getSpeed() {
            return speed;
        }

        @Override
        public float getAttackDamageBonus() {
            return damage;
        }

        @Override
        public TagKey<Block> getIncorrectBlocksForDrops() {
            return MINES_EVERYTHING;
        }

        @Override
        public int getEnchantmentValue() {
            return enchantment;
        }

        @Override
        public Ingredient getRepairIngredient() {
            return repair.get();
        }
    }
}
