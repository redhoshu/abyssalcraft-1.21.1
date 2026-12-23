package com.shinoow.abyssalcraft.integration.jei;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.AbstractRecipeCategory;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.ItemLike;

/**
 * 铁砧锻造 JEI 分类（原作 {@code container.abyssalcraft.anvil.jei}）。
 * <p>
 * 两格输入（基底 + 材料）→ 箭头 → 产物，底部写等级花费。原作用的是 146×26 的铁砧底图，
 * 这里用同样「两输入一输出」的排布，宽度放宽到 100 以贴住本仓其它分类的视觉节奏。
 */
public class AnvilForgingRecipeCategory extends AbstractRecipeCategory<AnvilForgingRecipe> {

    private static final int WIDTH = 100;
    private static final int HEIGHT = 40;

    public AnvilForgingRecipeCategory(RecipeType<AnvilForgingRecipe> type, Component title, IDrawable icon) {
        super(type, title, icon, WIDTH, HEIGHT);
    }

    public static IDrawable iconOf(IGuiHelper helper, ItemLike item) {
        return helper.createDrawableItemLike(item);
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, AnvilForgingRecipe recipe, IFocusGroup focuses) {
        builder.addSlot(RecipeIngredientRole.INPUT, 1, 3)
                .addItemStack(recipe.base())
                .setStandardSlotBackground();
        builder.addSlot(RecipeIngredientRole.INPUT, 22, 3)
                .addItemStack(recipe.material())
                .setStandardSlotBackground();
        builder.addSlot(RecipeIngredientRole.OUTPUT, 79, 3)
                .addItemStack(recipe.output())
                .setOutputSlotBackground();
    }

    @Override
    public void createRecipeExtras(IRecipeExtrasBuilder builder, AnvilForgingRecipe recipe, IFocusGroup focuses) {
        builder.addRecipeArrow(45, 4);
        builder.addText(Component.translatable("jei.abyssalcraft.anvil.cost", recipe.cost())
                        .withStyle(ChatFormatting.GRAY), 0, 26)
                .setColor(0xFF808080)
                .setShadow(false);
    }

    @Override
    public ResourceLocation getRegistryName(AnvilForgingRecipe recipe) {
        return JeiUid.of(recipe.id());
    }
}
