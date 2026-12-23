package com.shinoow.abyssalcraft.client.gui;

import com.shinoow.abyssalcraft.common.item.ItemSpiritTablet;
import com.shinoow.abyssalcraft.common.menu.ItemContainerMenu;
import com.shinoow.abyssalcraft.common.network.TabletActionPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * 物品自带容器界面：直接铺原作的 256×N 图集。
 * <p>
 * 灵魂石板在此额外绘制原作 {@code GuiSpiritTablet} 的两个 {@code true/false} 开关：
 * id 0 =「根据子类型过滤」、id 1 =「根据NBT过滤」，位置沿用原作 {@code (i+122, j+36)} / {@code (i+122, j+57)}。
 */
public class ItemContainerScreen extends AbstractContainerScreen<ItemContainerMenu> {

    private Button subtypeButton;
    private Button nbtButton;

    public ItemContainerScreen(ItemContainerMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = 256;
        this.imageHeight = menu.containerItem().guiHeight();
        this.inventoryLabelY = menu.containerItem().playerInvY() - 12;
    }

    private ItemStack heldStack() {
        var player = Minecraft.getInstance().player;
        return player == null ? ItemStack.EMPTY : player.getItemInHand(this.menu.hand());
    }

    @Override
    protected void init() {
        super.init();
        if (this.menu.containerItem() instanceof ItemSpiritTablet) {
            this.subtypeButton = this.addRenderableWidget(Button.builder(label(0), button -> {
                PacketDistributor.sendToServer(new TabletActionPayload(
                        TabletActionPayload.ACTION_TOGGLE_FILTER, 0));
                refreshButtons();
            }).bounds(this.leftPos + 122, this.topPos + 36, 40, 20).build());
            this.nbtButton = this.addRenderableWidget(Button.builder(label(1), button -> {
                PacketDistributor.sendToServer(new TabletActionPayload(
                        TabletActionPayload.ACTION_TOGGLE_FILTER, 1));
                refreshButtons();
            }).bounds(this.leftPos + 122, this.topPos + 57, 40, 20).build());
            refreshButtons();
        }
    }

    private Component label(int which) {
        ItemStack stack = heldStack();
        boolean enabled = which == 0 ? ItemSpiritTablet.filterSubtype(stack) : ItemSpiritTablet.filterNbt(stack);
        return Component.literal(enabled ? "true" : "false");
    }

    /** 服务端改完 NBT 后背包会同步回来，这里顺带把按钮文字拉到最新。 */
    private void refreshButtons() {
        if (this.subtypeButton != null) {
            this.subtypeButton.setMessage(label(0));
        }
        if (this.nbtButton != null) {
            this.nbtButton.setMessage(label(1));
        }
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        if (this.menu.containerItem() instanceof ItemSpiritTablet) {
            refreshButtons();
        }
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        var item = this.menu.containerItem();
        if (item.invSrcY() < 0) {
            graphics.blit(item.texture(), this.leftPos, this.topPos, 0, 0, this.imageWidth, this.imageHeight);
            return;
        }
        // 原作贴图是一张“8 行槽位 + 背包”的通版图，按实际行数切两段画：
        // 上段是容器槽位区，下段从玩家背包那几行开始，避免露出多余的半行槽位。
        int topHeight = item.firstY() + item.rows() * 18;
        graphics.blit(item.texture(), this.leftPos, this.topPos, 0, 0, this.imageWidth, topHeight);
        graphics.blit(item.texture(), this.leftPos, this.topPos + topHeight, 0, item.invSrcY(),
                this.imageWidth, this.imageHeight - topHeight);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        if (this.menu.containerItem() instanceof ItemSpiritTablet) {
            // 原作 GuiSpiritTablet：两行过滤说明写死在 (8, ySize-125+2) 与 (8, ySize-108+2)
            graphics.drawString(this.font, Component.translatable("tooltip.configurator.filter.0"),
                    8, this.imageHeight - 125 + 2, 0x404040, false);
            graphics.drawString(this.font, Component.translatable("tooltip.configurator.filter.1"),
                    8, this.imageHeight - 108 + 2, 0x404040, false);
        }
        this.renderTooltip(graphics, mouseX, mouseY);
    }
}
