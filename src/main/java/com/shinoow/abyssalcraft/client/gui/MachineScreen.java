package com.shinoow.abyssalcraft.client.gui;

import com.shinoow.abyssalcraft.common.machine.MachineKind;
import com.shinoow.abyssalcraft.common.machine.MachineMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

/**
 * 通用机器界面：背景、槽位框、能量条与箭头全部用原作 1.12.2 的 256×256 图集，
 * 只把「随时间变化」的那几块从图集右侧（u=176 起的动态图元）按原坐标贴回去，
 * 因此界面布局与 1.12 完全一致，不会与贴图里已画好的装饰错位。
 */
public class MachineScreen extends AbstractContainerScreen<MachineMenu> {

    public MachineScreen(MachineMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.imageWidth = 176;
        this.imageHeight = menu.kind().guiHeight();
        this.titleLabelX = 8;
        this.titleLabelY = 6;
        this.inventoryLabelY = menu.kind().playerInvY() - 12;
    }

    private ResourceLocation texture() {
        return ResourceLocation.fromNamespaceAndPath("abyssalcraft",
                "textures/gui/container/" + this.menu.kind().guiTexture() + ".png");
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        this.renderTooltip(graphics, mouseX, mouseY);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        MachineKind kind = this.menu.kind();
        ResourceLocation tex = this.texture();
        graphics.blit(tex, this.leftPos, this.topPos, 0, 0, this.imageWidth, this.imageHeight, 256, 256);

        // 竖条：原作从底部往上长，源图元在 (176, 12-i1)，14 宽。
        // 结晶器 / 转化器这一条在原作里是「燃料火焰」（getShapeTimeRemainingScaled(12) / getBurnTimeRemainingScaled(12)），
        // 其余机器才是 PE 能量条。
        int[] bar = kind.energyBarPos();
        if (bar != null) {
            int i1;
            if (kind.usesFuel()) {
                int total = this.menu.data().get(7);
                int left = this.menu.data().get(6);
                if (total <= 0) {
                    total = 200; // 原作 getShapeTimeRemainingScaled：分母为 0 时按 200 算
                }
                i1 = Math.max(0, Math.min(12, left * 12 / total));
            } else {
                int capacity = Math.max(1, kind.peCapacity());
                int stored = Math.min(this.menu.data().get(0), capacity);
                i1 = stored * 12 / capacity;
            }
            graphics.blit(tex, this.leftPos + bar[0], this.topPos + bar[1] + 12 - i1,
                    176, 12 - i1, 14, i1 + 2, 256, 256);
        }

        // 进度箭头：源图元 (176, 14)，最宽 24
        int[] arrow = kind.progressArrowPos();
        if (arrow != null) {
            int max = this.menu.data().get(2);
            int progress = this.menu.data().get(1);
            int i1 = max > 0 ? Math.min(24, progress * 24 / max) : 0;
            graphics.blit(tex, this.leftPos + arrow[0], this.topPos + arrow[1],
                    176, 14, i1 + 1, 16, 256, 256);
        }

        // 物质化器滚动条（原作 GuiMaterializer.Scrollbar：轨道 151,15,12,54；滑块 (176|188,14,12,15)）
        if (kind == MachineKind.MATERIALIZER) {
            int rows = Math.max(1, (this.menu.materializeEntries() + 5) / 6);
            int max = Math.max(0, rows - 3);
            boolean enabled = max > 0;
            int offset = Math.min(max, this.menu.materializeScroll());
            int y = enabled && max > 0 ? offset * (54 - 15) / max : 0;
            graphics.blit(tex, this.leftPos + 151, this.topPos + 15 + y, enabled ? 176 : 188, 14, 12, 15, 256, 256);
        }
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (this.menu.kind() == MachineKind.MATERIALIZER && scrollY != 0 && this.minecraft != null
                && this.minecraft.gameMode != null) {
            int id = scrollY < 0 ? 1 : 2;
            this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, id);
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        MachineKind kind = this.menu.kind();
        int titleColor = kind.whiteTitle() ? 0xFFFFFF : 0x404040;
        graphics.drawString(this.font, this.title, this.imageWidth / 2 - this.font.width(this.title) / 2,
                this.titleLabelY, titleColor, false);

        if (kind.peText()) {
            String text = String.format("%d/%d PE", this.menu.data().get(0), kind.peCapacity());
            graphics.drawString(this.font, text, this.imageWidth / 2 - this.font.width(text) / 2, 20,
                    0x404040, false);
        }
        // 撕裂基座：原作 GuiRendingPedestal 在 (55,29)/(108,29)/(55,37)/(108,37) 打四行能量数字。
        if (kind == MachineKind.RENDING_PEDESTAL) {
            int[] energy = new int[4];
            for (int type = 0; type < 4; ++type) {
                energy[type] = this.menu.data().get(8 + type);
            }
            String[] labels = {"A: " + energy[1] + "/100", "D: " + energy[2] + "/100",
                    "O: " + energy[3] + "/100", "S: " + energy[0] + "/200"};
            graphics.drawString(this.font, labels[0], 55, 29, 0x404040, false);
            graphics.drawString(this.font, labels[1], 108, 29, 0x404040, false);
            graphics.drawString(this.font, labels[2], 55, 37, 0x404040, false);
            graphics.drawString(this.font, labels[3], 108, 37, 0x404040, false);
        }
        graphics.drawString(this.font, this.playerInventoryTitle, 8, this.inventoryLabelY, 0x404040, false);
    }
}
