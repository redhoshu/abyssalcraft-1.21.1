package com.shinoow.abyssalcraft.common.tool;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.Entity;

/**
 * 骨棒（原作 {@code common/items/ItemCudgel}）。
 * <p>
 * 1500 耐久、19 点攻击、极慢攻速的钝器：不可附魔，并且会主动抹掉身上已有的附魔
 * （原作 {@code onUpdate} 直接删 {@code "ench"} 标签）。
 */
public class ItemCudgel extends Item {

    public ItemCudgel(Properties properties) {
        super(properties);
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        stack.hurtAndBreak(1, attacker, EquipmentSlot.MAINHAND);
        return true;
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        super.inventoryTick(stack, level, entity, slot, selected);
        if (stack.isEnchanted()) {
            stack.remove(DataComponents.ENCHANTMENTS);
            stack.remove(DataComponents.STORED_ENCHANTMENTS);
        }
    }

    @Override
    public boolean isEnchantable(ItemStack stack) {
        return false;
    }

    @Override
    public int getEnchantmentValue() {
        return 0;
    }
}
