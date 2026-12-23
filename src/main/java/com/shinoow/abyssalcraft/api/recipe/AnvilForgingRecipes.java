package com.shinoow.abyssalcraft.api.recipe;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.world.item.ItemStack;

/**
 * 铁砧锻造登记表（原作 {@code api/recipe/AnvilForgingRecipes}）。按「先注册先匹配」查表。
 */
public final class AnvilForgingRecipes {

    private static final AnvilForgingRecipes INSTANCE = new AnvilForgingRecipes();

    private final List<AnvilForging> recipes = new ArrayList<>();

    private AnvilForgingRecipes() {}

    public static AnvilForgingRecipes instance() {
        return INSTANCE;
    }

    public void forge(AnvilForging recipe) {
        this.recipes.add(recipe);
    }

    public List<AnvilForging> getRecipes() {
        return Collections.unmodifiableList(this.recipes);
    }

    @Nullable
    public AnvilForging find(ItemStack left, ItemStack right) {
        for (AnvilForging recipe : this.recipes) {
            if (recipe.matches(left, right)) {
                return recipe;
            }
        }
        return null;
    }
}
