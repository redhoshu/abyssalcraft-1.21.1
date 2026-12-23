package com.shinoow.abyssalcraft.integration.jei;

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
 * 机器类配方的通用 JEI 分类：左边一排输入（1~3 格）→ 箭头 → 右边一排产物（1~2 格），下方一行小字写 PE 与耗时。
 * <p>
 * 结晶器（1 入 2 出）、嬗变器（1 入 1 出）、物质化器（多晶体入 1 出）、连续酿造台（2 入 1 出）共用本类，
 * 槽位数量在构造时决定，实际摆放按配方自身的输入/产物个数走，不会出现空格。
 */
public class MachineRecipeCategory extends AbstractRecipeCategory<MachineRecipe> {

    private static final int SLOT = 18;
    private static final int ARROW = 18;
    private static final int PAD = 1;
    private static final int GAP = 5;

    private final int inputSlots;
    private final int outputSlots;

    public MachineRecipeCategory(RecipeType<MachineRecipe> type, Component title, IDrawable icon,
                                 int inputSlots, int outputSlots) {
        super(type, title, icon, width(inputSlots, outputSlots), 40);
        this.inputSlots = Math.max(1, inputSlots);
        this.outputSlots = Math.max(1, outputSlots);
    }

    private static int width(int inputs, int outputs) {
        return PAD + Math.max(1, inputs) * SLOT + GAP + ARROW + GAP + Math.max(1, outputs) * SLOT + PAD;
    }

    public static IDrawable iconOf(IGuiHelper helper, ItemLike item) {
        return helper.createDrawableItemLike(item);
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, MachineRecipe recipe, IFocusGroup focuses) {
        List<ItemStack> inputs = recipe.inputs();
        for (int i = 0; i < Math.min(this.inputSlots, inputs.size()); i++) {
            ItemStack input = inputs.get(i);
            if (!input.isEmpty()) {
                builder.addSlot(RecipeIngredientRole.INPUT, PAD + i * SLOT, 3)
                        .addItemStack(input)
                        .setStandardSlotBackground();
            }
        }
        int outputX = PAD + this.inputSlots * SLOT + GAP + ARROW + GAP;
        List<ItemStack> outputs = recipe.outputs();
        for (int i = 0; i < Math.min(this.outputSlots, outputs.size()); i++) {
            ItemStack output = outputs.get(i);
            if (!output.isEmpty()) {
                builder.addSlot(RecipeIngredientRole.OUTPUT, outputX + i * SLOT, 3)
                        .addItemStack(output)
                        .setOutputSlotBackground();
            }
        }
    }

    @Override
    public void createRecipeExtras(IRecipeExtrasBuilder builder, MachineRecipe recipe, IFocusGroup focuses) {
        // 箭头紧贴输入排末尾，产物排再往右
        builder.addRecipeArrow(PAD + this.inputSlots * SLOT + GAP, 4);
        StringBuilder line = new StringBuilder();
        if (recipe.pe() > 0) {
            line.append(recipe.pe()).append(" PE");
        }
        if (recipe.ticks() > 0) {
            if (line.length() > 0) {
                line.append("  ·  ");
            }
            line.append(String.format("%.1f s", recipe.ticks() / 20.0F));
        }
        if (line.length() > 0) {
            builder.addText(Component.literal(line.toString()).withStyle(ChatFormatting.GRAY), 0, 26)
                    .setColor(0xFF808080)
                    .setShadow(false);
        }
    }

    @Override
    public ResourceLocation getRegistryName(MachineRecipe recipe) {
        return JeiUid.of(recipe.id());
    }
}
