package com.shinoow.abyssalcraft.api.spell;

import com.shinoow.abyssalcraft.common.spell.SpellKind;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;

/**
 * 法术的「刻录配方」，数据全部来自 1.12.2 各个法术类 {@code super(id, bookType, energy, reagents...)} 的实参。
 * <p>
 * 书等级：0 = 死灵之书、1 = 珊瑚ium、2 = 恐惧之地、3 = 奥莫托、4 = 深渊魔典（本移植按 {@code getBookType()} 同序）。
 * 五个环位材料与次序无关（原作 {@code APIUtils.areItemStackArraysEqual} 就是按多重集比较）。
 */
public final class SpellInscription {

    /** 一道法术的刻录条件。 */
    public record Entry(int bookType, List<Ingredient> reagents) {}

    private static final Map<SpellKind, Entry> ENTRIES = new EnumMap<>(SpellKind.class);

    static {
        // 原作 CompassSpell：书 0，1000 PE，指南针
        put(SpellKind.COMPASS, 0, Ingredient.of(Items.COMPASS));
        // DetachmentSpell：书 0，100 PE，铁锭
        put(SpellKind.DETACHMENT, 0, Ingredient.of(Items.IRON_INGOT));
        // EntropySpell：书 0，0 PE，煤炭 + 黑石圆石
        put(SpellKind.ENTROPY, 0, Ingredient.of(Items.COAL),
                Ingredient.of(com.shinoow.abyssalcraft.registry.ACBlocks.DARKSTONE_COBBLESTONE.get()));
        // FloatingSpell：书 3（奥莫托之书），15 PE，羽毛 ×2
        put(SpellKind.FLOATING, 3, Ingredient.of(Items.FEATHER), Ingredient.of(Items.FEATHER));
        // GraspofCthulhuSpell：书 0，20 PE，生鱼（1.21 的鳕鱼）
        put(SpellKind.GRASP_OF_CTHULHU, 0, Ingredient.of(Items.COD));
        // InvisibilitySpell：书 0，500 PE，玻璃瓶
        put(SpellKind.INVISIBILITY, 0, Ingredient.of(Items.GLASS_BOTTLE));
        // LifeDrainSpell：书 0，100 PE，苹果
        put(SpellKind.LIFE_DRAIN, 0, Ingredient.of(Items.APPLE));
        // MiningSpell：书 0，500 PE，五把镐
        put(SpellKind.MINING, 0,
                Ingredient.of(Items.WOODEN_PICKAXE), Ingredient.of(Items.STONE_PICKAXE),
                Ingredient.of(Items.IRON_PICKAXE), Ingredient.of(Items.GOLDEN_PICKAXE),
                Ingredient.of(Items.DIAMOND_PICKAXE));
        // OozeRemovalSpell：书 0，100 PE，海绵
        put(SpellKind.OOZE_REMOVAL, 0, Ingredient.of(Items.SPONGE));
        // SirensSongSpell：书 0，1000 PE，小麦
        put(SpellKind.SIRENS_SONG, 0, Ingredient.of(Items.WHEAT));
        // StealVigorSpell：书 0，500 PE，生牛肉
        put(SpellKind.STEAL_VIGOR, 0, Ingredient.of(Items.BEEF));
        // TeleportHomeSpell：书 0，1000 PE，任意床（原作按 OreDictionary.WILDCARD_VALUE 匹配）
        put(SpellKind.TELEPORT_HOME, 0, Ingredient.of(ItemTags.BEDS));
        // TeleportHostilesSpell：书 0，10000 PE，糖
        put(SpellKind.TELEPORT_HOSTILES, 0, Ingredient.of(Items.SUGAR));
        // UndeathtoDustSpell：书 0，1000 PE，骨头
        put(SpellKind.UNDEATH_TO_DUST, 0, Ingredient.of(Items.BONE));
    }

    private static void put(SpellKind spell, int bookType, Ingredient... reagents) {
        ENTRIES.put(spell, new Entry(bookType, List.of(reagents)));
    }

    public static Entry of(SpellKind spell) {
        return ENTRIES.get(spell);
    }

    /** 五个环位材料是否刚好凑齐这道法术的材料（顺序无关，数量必须一致）。 */
    public static boolean matches(Entry entry, List<ItemStack> ring) {
        if (entry == null) {
            return false;
        }
        List<Ingredient> pending = new ArrayList<>(entry.reagents());
        for (ItemStack stack : ring) {
            if (stack.isEmpty()) {
                continue;
            }
            Ingredient hit = null;
            for (Ingredient ingredient : pending) {
                if (ingredient.test(stack)) {
                    hit = ingredient;
                    break;
                }
            }
            if (hit == null) {
                return false;
            }
            pending.remove(hit);
        }
        return pending.isEmpty();
    }

    private SpellInscription() {}
}
