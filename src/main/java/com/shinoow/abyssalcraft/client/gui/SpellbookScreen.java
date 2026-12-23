package com.shinoow.abyssalcraft.client.gui;

import com.shinoow.abyssalcraft.AbyssalCraft;
import com.shinoow.abyssalcraft.common.item.ItemScroll;
import com.shinoow.abyssalcraft.common.menu.SpellbookMenu;
import com.shinoow.abyssalcraft.common.spell.SpellKind;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

/**
 * 死灵之书的「创建法术」界面，版式照 1.12.2 的 {@code GuiSpellbook}：
 * 176×238、图集 {@code textures/gui/container/spellcraft_test.png}，
 * 左上角逐行写「法术名 / PE 需求 / 类型」，PE 存量在 (15,120)，玩家背包标签在 ySize-92。
 */
public class SpellbookScreen extends AbstractContainerScreen<SpellbookMenu> {

    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(AbyssalCraft.MOD_ID, "textures/gui/container/spellcraft_test.png");

    private static final int LABEL_COLOR = 0xFF404040;

    public SpellbookScreen(SpellbookMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = 176;
        this.imageHeight = 238;
        this.inventoryLabelY = this.imageHeight - 92;
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.blit(TEXTURE, this.leftPos, this.topPos, 0, 0, this.imageWidth, this.imageHeight, 256, 256);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        // 原作 GuiSpellbook 不画标题，左上角直接是法术名/PE/类型三行
        graphics.drawString(this.font, this.playerInventoryTitle, 6, this.inventoryLabelY, LABEL_COLOR, false);
        graphics.drawString(this.font,
                Component.literal((int) this.menu.pe() + "/" + (int) this.menu.maxPe() + " PE"),
                15, 120, LABEL_COLOR, false);

        SpellKind spell = this.menu.matchedSpell();
        Component name = spell == null ? Component.literal("") : Component.translatable("spell.abyssalcraft." + spell.id());
        Component peCost = spell == null ? Component.literal("") : Component.literal(Integer.toString(spell.peCost()));
        Component type = spell == null ? Component.literal("")
                : Component.translatable("gui.abyssalcraft.spellbook.instant")
                        .withStyle(ChatFormatting.GOLD);

        graphics.drawString(this.font,
                Component.translatable("gui.abyssalcraft.spellbook.name").append(name.copy().withStyle(ChatFormatting.AQUA)),
                15, 15, LABEL_COLOR, false);
        graphics.drawString(this.font,
                Component.translatable("gui.abyssalcraft.spellbook.pe").append(peCost),
                15, 25, LABEL_COLOR, false);
        graphics.drawString(this.font,
                Component.translatable("gui.abyssalcraft.spellbook.type").append(type),
                15, 35, LABEL_COLOR, false);
    }
}
