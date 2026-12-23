package com.shinoow.abyssalcraft.integration.jei;

import java.util.List;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.AbstractRecipeCategory;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.ItemLike;

/**
 * 法术 JEI 分类：标题行写名字（青），第二行写「PE 消耗 · 目标形态」，正文折行显示说明。
 * <p>
 * 法术没有物品输入输出，所以格子留空，纯文字展示。
 */
public class SpellRecipeCategory extends AbstractRecipeCategory<SpellRecipe> {

    private static final int WIDTH = 116;
    private static final int HEIGHT = 48;

    public SpellRecipeCategory(RecipeType<SpellRecipe> type, Component title, IDrawable icon) {
        super(type, title, icon, WIDTH, HEIGHT);
    }

    public static IDrawable iconOf(IGuiHelper helper, ItemLike item) {
        return helper.createDrawableItemLike(item);
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, SpellRecipe recipe, IFocusGroup focuses) {
        // 纯文字分类：不摆槽位。
    }

    @Override
    public void createRecipeExtras(IRecipeExtrasBuilder builder, SpellRecipe recipe, IFocusGroup focuses) {
        builder.addText(Component.literal(""), 0, 0);
    }

    @Override
    public void draw(SpellRecipe recipe, IRecipeSlotsView slots, GuiGraphics graphics,
                     double mouseX, double mouseY) {
        var font = Minecraft.getInstance().font;
        graphics.drawString(font, recipe.name(), 0, 0, 0x55FFFF, false);
        graphics.drawString(font,
                Component.literal(recipe.peCost() + " PE  ·  " + recipe.targetName().getString()),
                0, 12, 0x808080, false);
        graphics.drawWordWrap(font, recipe.description(), 0, 26, WIDTH - 2, 0xA0A0A0);
    }

    @Override
    public List<Component> getTooltipStrings(SpellRecipe recipe, IRecipeSlotsView slots,
                                             double mouseX, double mouseY) {
        return List.of(recipe.description().copy().withStyle(ChatFormatting.GRAY));
    }

    @Override
    public ResourceLocation getRegistryName(SpellRecipe recipe) {
        return JeiUid.of("spell/" + recipe.id());
    }
}
