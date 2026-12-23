package com.shinoow.abyssalcraft.integration.jei;

import com.shinoow.abyssalcraft.common.spell.SpellKind;
import net.minecraft.network.chat.Component;

/**
 * 法术条目视图：名称、PE 消耗、目标形态与说明都取自 {@link SpellKind} 与语言文件。
 */
public record SpellRecipe(String id, int peCost, SpellKind.Target target) {

    public static SpellRecipe of(SpellKind spell) {
        return new SpellRecipe(spell.id(), spell.peCost(), spell.target());
    }

    public Component name() {
        return Component.translatable("spell.abyssalcraft." + this.id);
    }

    public Component description() {
        return Component.translatable("spell.abyssalcraft." + this.id + ".desc");
    }

    public Component targetName() {
        return Component.translatable("jei.abyssalcraft.spell.target." + this.target.name().toLowerCase());
    }
}
