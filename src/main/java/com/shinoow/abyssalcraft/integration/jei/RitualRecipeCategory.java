package com.shinoow.abyssalcraft.integration.jei;

import com.shinoow.abyssalcraft.api.ritual.Offering;
import java.util.List;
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
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

/**
 * 仪式 JEI 分类：
 * <ul>
 *   <li>左侧 4×2 摆八格基座供品，每格里可以翻页看多个候选（如任意雕像）；</li>
 *   <li>右侧单独一格是祭坛上的祭品；</li>
 *   <li>底部两行写 PE、书本等级与限定维度。</li>
 * </ul>
 */
public class RitualRecipeCategory extends AbstractRecipeCategory<RitualRecipe> {

    private static final int WIDTH = 132;
    private static final int HEIGHT = 62;

    public RitualRecipeCategory(RecipeType<RitualRecipe> type, Component title, IDrawable icon) {
        super(type, title, icon, WIDTH, HEIGHT);
    }

    public static IDrawable iconOf(IGuiHelper helper, ItemLike item) {
        return helper.createDrawableItemLike(item);
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, RitualRecipe recipe, IFocusGroup focuses) {
        List<Offering> offerings = recipe.offerings();
        int slot = 0;
        for (Offering offering : offerings) {
            if (offering.isEmpty() || slot >= 8) {
                continue;
            }
            List<ItemStack> stacks = offering.stacks();
            if (stacks.isEmpty()) {
                continue;
            }
            int x = 1 + (slot % 4) * 20;
            int y = 2 + (slot / 4) * 22;
            builder.addSlot(RecipeIngredientRole.INPUT, x, y)
                    .addItemStacks(stacks)
                    .setStandardSlotBackground();
            slot++;
        }
        if (!recipe.sacrifice().isEmpty()) {
            builder.addSlot(RecipeIngredientRole.CATALYST, 105, 2)
                    .addItemStacks(recipe.sacrifice())
                    .setStandardSlotBackground();
        }
    }

    @Override
    public void createRecipeExtras(IRecipeExtrasBuilder builder, RitualRecipe recipe, IFocusGroup focuses) {
        if (!recipe.sacrifice().isEmpty()) {
            builder.addText(Component.translatable("jei.abyssalcraft.ritual.sacrifice")
                            .withStyle(ChatFormatting.DARK_GRAY), 100, 22)
                    .setColor(0xFF6A6A6A)
                    .setShadow(false);
        }
        String pe = String.format("%.0f PE", recipe.pe());
        String book = bookName(recipe.bookType());
        builder.addText(Component.literal(pe + "  ·  " + book).withStyle(ChatFormatting.GRAY), 0, 44)
                .setColor(0xFF808080)
                .setShadow(false);
        String where = recipe.dimension() == null
                ? Component.translatable("jei.abyssalcraft.ritual.any_dimension").getString()
                : shortDimension(recipe.dimension());
        builder.addText(Component.literal(where).withStyle(ChatFormatting.DARK_GRAY), 0, 53)
                .setColor(0xFF606060)
                .setShadow(false);
    }

    private static String shortDimension(ResourceLocation dimension) {
        String path = dimension.getPath();
        return switch (path) {
            case "abyssal_wasteland" -> Component.translatable("dimension.abyssalcraft.abyssal_wasteland").getString();
            case "dreadlands" -> Component.translatable("dimension.abyssalcraft.dreadlands").getString();
            case "omothol" -> Component.translatable("dimension.abyssalcraft.omothol").getString();
            case "dark_realm" -> Component.translatable("dimension.abyssalcraft.dark_realm").getString();
            default -> path;
        };
    }

    /** 书等级：0 上界、1 荒原、2 恐惧、3 奥穆索、4 深渊法典。 */
    private static String bookName(int bookType) {
        String key = switch (bookType) {
            case 1 -> "jei.abyssalcraft.book.wasteland";
            case 2 -> "jei.abyssalcraft.book.dreadlands";
            case 3 -> "jei.abyssalcraft.book.omothol";
            case 4 -> "jei.abyssalcraft.book.abyssalnomicon";
            default -> "jei.abyssalcraft.book.necronomicon";
        };
        return Component.translatable(key).getString();
    }

    @Override
    public ResourceLocation getRegistryName(RitualRecipe recipe) {
        return recipe.id();
    }

    @Override
    public List<Component> getTooltipStrings(RitualRecipe recipe, mezz.jei.api.gui.ingredient.IRecipeSlotsView slots,
                                             double mouseX, double mouseY) {
        return List.of(recipe.name().copy().withStyle(ChatFormatting.AQUA));
    }
}
