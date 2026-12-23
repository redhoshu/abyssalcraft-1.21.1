package com.shinoow.abyssalcraft.common.debug;

import java.util.List;

import com.shinoow.abyssalcraft.AbyssalCraft;
import com.shinoow.abyssalcraft.common.item.ItemDevBlade;
import com.shinoow.abyssalcraft.common.item.ItemStorageContainer;
import com.shinoow.abyssalcraft.registry.ACCreativeTabs;
import com.shinoow.abyssalcraft.registry.ACItems;

import net.minecraft.core.component.DataComponents;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

/**
 * 第 75 批核对：五种水晶袋的真实容量 / 新增 The Dev Blade / 三条原作 tooltip（{@code -Pitem75probe=true}）。
 *
 * <p>原作侧依据：{@code ItemCrystalBag#setInventorySize}（18/36/54/72）、
 * {@code AbyssalCraftTool}（Dev Blade）、{@code ItemACBasic#addInformation}（tooltip.eoa）、
 * {@code ItemCrystalBag#addInformation}（tooltip.crystalbag）。</p>
 */
@EventBusSubscriber(modid = AbyssalCraft.MOD_ID, value = net.neoforged.api.distmarker.Dist.DEDICATED_SERVER)
public final class Item75Probe {

    private static final boolean ENABLED = Boolean.getBoolean("abyssalcraft.item75probe");
    private static boolean done;
    private static int checked;
    private static int diff;

    private Item75Probe() {}

    private static void check(boolean ok, String what) {
        checked++;
        if (!ok) {
            diff++;
            AbyssalCraft.LOGGER.warn("[I75] FAIL {}", what);
        }
    }

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        if (!ENABLED || done) {
            return;
        }
        done = true;
        Language lang = Language.getInstance();

        // ---- 1. 四种尺寸的水晶袋容量（原作 setInventorySize: 18/36/54/72）
        bag("small", ACItems.CRYSTAL_BAG_SMALL.get(), 18);
        bag("medium", ACItems.CRYSTAL_BAG_MEDIUM.get(), 36);
        bag("large", ACItems.CRYSTAL_BAG_LARGE.get(), 54);
        bag("huge", ACItems.CRYSTAL_BAG_HUGE.get(), 72);
        // 本移植额外保留的基础袋（原作无此 id），容量沿用 9×4
        bag("base", ACItems.CRYSTAL_BAG.get(), 36);

        // ---- 2. 三条原作 tooltip 的语言键
        for (String key : List.of("tooltip.eoa", "tooltip.crystalbag",
                "tooltip.devblade.1", "tooltip.devblade.2", "item.abyssalcraft.devsword")) {
            check(lang.has(key), "lang " + key);
        }

        // ---- 3. The Dev Blade（原作 AbyssalCraftTool）
        Item devsword = ACItems.DEVSWORD.get();
        ItemStack dev = new ItemStack(devsword);
        check(devsword instanceof ItemDevBlade, "devsword 类型");
        check(devsword.getMaxStackSize(dev) == 1, "devsword 不可堆叠");
        check(devsword.getName(dev).getString().equals("The Dev Blade"),
                "devsword 名字 = " + devsword.getName(dev).getString());

        ItemAttributeModifiers attrs = dev.get(DataComponents.ATTRIBUTE_MODIFIERS);
        double damage = -1.0D;
        double speed = 0.0D;
        if (attrs != null) {
            for (ItemAttributeModifiers.Entry entry : attrs.modifiers()) {
                if (entry.slot() != EquipmentSlotGroup.MAINHAND) {
                    continue;
                }
                AttributeModifier mod = entry.modifier();
                if (entry.attribute().is(Attributes.ATTACK_DAMAGE)) {
                    damage = mod.amount();
                } else if (entry.attribute().is(Attributes.ATTACK_SPEED)) {
                    speed = mod.amount();
                }
            }
        }
        check(Math.abs(damage - 500000.0D) < 1.0E-6, "devsword 攻击力 = " + damage);
        check(Math.abs(speed + 2.4000000953674316D) < 1.0E-6, "devsword 攻速修正 = " + speed);
        check(devsword.getUseDuration(dev, null) == 0x11940,
                "devsword 使用时长 = " + devsword.getUseDuration(dev, null));

        // tooltip 两行英文原文（原作没走语言文件，这里走 lang 但内容一致）
        try {
            List<Component> lines = dev.getTooltipLines(
                    Item.TooltipContext.of(event.getServer().overworld()), null, TooltipFlag.NORMAL);
            String joined = String.join(" ", lines.stream().map(Component::getString).toList());
            check(joined.contains("This blade is so unholy that your"), "devsword tooltip 第一行");
            check(joined.contains("hand starts to decay while holding it."), "devsword tooltip 第二行");
        } catch (Throwable t) {
            check(false, "devsword tooltip 取用失败: " + t);
        }

        // 深渊之眼：原作只有它带 tooltip.eoa
        try {
            List<Component> eoaLines = new ItemStack(ACItems.EYE_OF_THE_ABYSS.get()).getTooltipLines(
                    Item.TooltipContext.of(event.getServer().overworld()), null, TooltipFlag.NORMAL);
            boolean found = eoaLines.stream().anyMatch(c -> c.getString().contains("Asorah"));
            check(found, "eye_of_the_abyss tooltip");
        } catch (Throwable t) {
            check(false, "eye_of_the_abyss tooltip 取用失败: " + t);
        }

        // ---- 4. 创造栏不含开发者彩蛋武器
        boolean inCreative = ACCreativeTabs.MAIN.get().getDisplayItems().stream()
                .anyMatch(s -> s.getItem() == devsword);
        check(!inCreative, "devsword 不在创造栏");

        AbyssalCraft.LOGGER.info("[I75] ===== checked={} diff={} =====", checked, diff);
    }

    private static void bag(String label, Item item, int expectSlots) {
        if (!(item instanceof ItemStorageContainer container)) {
            check(false, label + " 不是 ItemStorageContainer");
            return;
        }
        check(container.slotCount() == expectSlots,
                label + " 容量 " + container.slotCount() + " != " + expectSlots);
        check(container.columns() == 9, label + " 列数 " + container.columns());
        check("tooltip.crystalbag".equals(container.tooltipKey()), label + " tooltipKey");
        // 玩家背包与快捷栏必须落在 GUI 高度之内，否则会画出窗口
        check(container.hotbarY() + 18 <= container.guiHeight(),
                label + " 快捷栏越界 " + (container.hotbarY() + 18) + " > " + container.guiHeight());
        check(container.playerInvY() >= container.firstY() + container.rows() * 18,
                label + " 背包与容器槽重叠");
    }
}
