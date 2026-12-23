package com.shinoow.abyssalcraft.integration.jei;

import java.util.List;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.AbstractRecipeCategory;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.ItemLike;

/**
 * 撕裂之杖 JEI 分类（原作 {@code container.abyssalcraft.rending.nei}）：
 * 左格放杖、箭头、右格放攒满后的产物，底下一行写所需能量，鼠标悬停看目标条件。
 */
public class RendingRecipeCategory extends AbstractRecipeCategory<RendingRecipe> {

    private static final int WIDTH = 100;
    private static final int HEIGHT = 40;

    public RendingRecipeCategory(RecipeType<RendingRecipe> type, Component title, IDrawable icon) {
        super(type, title, icon, WIDTH, HEIGHT);
    }

    public static IDrawable iconOf(IGuiHelper helper, ItemLike item) {
        return helper.createDrawableItemLike(item);
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, RendingRecipe recipe, IFocusGroup focuses) {
        builder.addSlot(RecipeIngredientRole.INPUT, 1, 3)
                .addItemStack(recipe.staff())
                .setStandardSlotBackground();
        builder.addSlot(RecipeIngredientRole.OUTPUT, 79, 3)
                .addItemStack(recipe.output())
                .setOutputSlotBackground();
    }

    @Override
    public void createRecipeExtras(IRecipeExtrasBuilder builder, RendingRecipe recipe, IFocusGroup focuses) {
        builder.addRecipeArrow(43, 4);
        builder.addText(Component.translatable("jei.abyssalcraft.rending.energy", recipe.energy())
                        .withStyle(ChatFormatting.GRAY), 0, 26)
                .setColor(0xFF808080)
                .setShadow(false);
    }

    @Override
    public void draw(RendingRecipe recipe, IRecipeSlotsView slots, GuiGraphics graphics,
                     double mouseX, double mouseY) {
        var font = Minecraft.getInstance().font;
        String dimension = recipe.dimension() == null
                ? Component.translatable("jei.abyssalcraft.ritual.any_dimension").getString()
                : recipe.dimension().location().getPath();
        graphics.drawString(font, dimension, 48, 26, 0x606080, false);
    }

    @Override
    public List<Component> getTooltipStrings(RendingRecipe recipe, IRecipeSlotsView slots,
                                             double mouseX, double mouseY) {
        if (mouseY >= 24 && mouseY <= 36) {
            return List.of(Component.translatable(recipe.description()).withStyle(ChatFormatting.GRAY));
        }
        return List.of();
    }

    @Override
    public ResourceLocation getRegistryName(RendingRecipe recipe) {
        return JeiUid.of(recipe.id());
    }
}
