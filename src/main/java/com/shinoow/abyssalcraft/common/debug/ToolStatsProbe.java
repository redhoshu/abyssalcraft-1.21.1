package com.shinoow.abyssalcraft.common.debug;

import com.shinoow.abyssalcraft.AbyssalCraft;
import com.shinoow.abyssalcraft.registry.ACItems;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

/**
 * 工具属性核对（{@code -Ptoolstatprobe=true}）。
 *
 * <p>原作 1.12.2 的最终攻击力公式是「玩家基础 1 + 物品 modifier」，modifier 由各工具类决定：
 * 剑 {@code 3 + 材质}、镐 {@code 1 + 材质}、斧 {@code 5 + 材质}、铲 {@code 1.5 + 材质}、锄 {@code 材质}；
 * 材质攻击加成渊素 4 / 精炼珊瑚 5 / 惧质 6 / 以太 8。特殊武器单独写死：惧质太刀 15、骨棒 20、
 * 灵魂收割者 30（原始 modifier 11/19/26 再各加剑类 3 与基础 1）。</p>
 *
 * <p>这里逐件读 {@code ItemAttributeModifiers} 的 ATTACK_DAMAGE 合计，换算成最终手持伤害后比对，
 * 同时核对耐久与挖掘速度。</p>
 */
@EventBusSubscriber(modid = AbyssalCraft.MOD_ID, value = net.neoforged.api.distmarker.Dist.DEDICATED_SERVER)
public final class ToolStatsProbe {

    private static final boolean ENABLED = Boolean.getBoolean("abyssalcraft.toolstatprobe");
    private static boolean done;

    /** id -> {最终攻击力, 耐久, 挖掘速度, 附魔}. */
    private static final Map<Item, double[]> EXPECT = new LinkedHashMap<>();
    /** 物品 id 用于打印。 */
    private static final Map<Item, String> NAMES = new LinkedHashMap<>();

    private static void add(Item item, double dmg, double dura, double speed, double ench) {
        EXPECT.put(item, new double[] {dmg, dura, speed, ench});
        NAMES.put(item, BuiltInRegistries.ITEM.getKey(item).getPath());
    }

    private ToolStatsProbe() {}

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        if (!ENABLED || done) {
            return;
        }
        done = true;
        buildTable();
        run();
    }

    private static void buildTable() {
        // 渊素：材质攻击 4、耐久 1261、速度 10、附魔 12
        add(ACItems.ABYSSALNITE_SWORD.get(), 8, 1261, 10, 12);
        add(ACItems.ABYSSALNITE_PICKAXE.get(), 6, 1261, 10, 12);
        add(ACItems.ABYSSALNITE_AXE.get(), 10, 1261, 10, 12);
        add(ACItems.ABYSSALNITE_SHOVEL.get(), 6.5, 1261, 10, 12);
        add(ACItems.ABYSSALNITE_HOE.get(), 5, 1261, 10, 12);
        // 精炼珊瑚：5 / 1800 / 12 / 13
        add(ACItems.REFINED_CORALIUM_SWORD.get(), 9, 1800, 12, 13);
        add(ACItems.REFINED_CORALIUM_PICKAXE.get(), 7, 1800, 12, 13);
        add(ACItems.REFINED_CORALIUM_AXE.get(), 11, 1800, 12, 13);
        add(ACItems.REFINED_CORALIUM_SHOVEL.get(), 7.5, 1800, 12, 13);
        add(ACItems.REFINED_CORALIUM_HOE.get(), 6, 1800, 12, 13);
        // 惧质：6 / 2300 / 14 / 14
        add(ACItems.DREADIUM_SWORD.get(), 10, 2300, 14, 14);
        add(ACItems.DREADIUM_PICKAXE.get(), 8, 2300, 14, 14);
        add(ACItems.DREADIUM_AXE.get(), 12, 2300, 14, 14);
        add(ACItems.DREADIUM_SHOVEL.get(), 8.5, 2300, 14, 14);
        add(ACItems.DREADIUM_HOE.get(), 7, 2300, 14, 14);
        // 以太：8 / 2800 / 16 / 20
        add(ACItems.ETHAXIUM_SWORD.get(), 12, 2800, 16, 20);
        add(ACItems.ETHAXIUM_PICKAXE.get(), 10, 2800, 16, 20);
        add(ACItems.ETHAXIUM_AXE.get(), 14, 2800, 16, 20);
        add(ACItems.ETHAXIUM_SHOVEL.get(), 10.5, 2800, 16, 20);
        add(ACItems.ETHAXIUM_HOE.get(), 9, 2800, 16, 20);
        // 特殊武器
        add(ACItems.DREADIUM_KATANA.get(), 15, 1000, 1, 14);
        add(ACItems.CUDGEL.get(), 20, 1500, 1, 0);
        add(ACItems.SOUL_REAPER_BLADE.get(), 30, 2000, 1, 0);
    }

    private static void run() {
        int checked = 0;
        int diffs = 0;
        for (Map.Entry<Item, double[]> e : EXPECT.entrySet()) {
            Item item = e.getKey();
            String name = NAMES.get(item);
            double[] want = e.getValue();
            ItemStack stack = new ItemStack(item);
            double dmg = 1.0 + attackModifier(stack);
            double dura = stack.getMaxDamage();
            double speed = speedOf(item, stack);
            double ench = item.getEnchantmentValue();
            boolean ok = Math.abs(dmg - want[0]) < 0.001
                    && Math.abs(dura - want[1]) < 0.001
                    && Math.abs(speed - want[2]) < 0.001
                    && Math.abs(ench - want[3]) < 0.001;
            if (!ok) {
                diffs++;
            }
            checked++;
            AbyssalCraft.LOGGER.info(
                    "[TOOLSTAT] {} dmg={} wish={} dura={}/{} speed={}/{} ench={}/{} => {}",
                    name, trim(dmg), trim(want[0]), trim(dura), trim(want[1]),
                    trim(speed), trim(want[2]), trim(ench), trim(want[3]), ok ? "OK" : "DIFF");
        }
        AbyssalCraft.LOGGER.info("[TOOLSTAT] ===== checked={} diff={} =====", checked, diffs);
    }

    /** 主手 ATTACK_DAMAGE 修正值合计。 */
    private static double attackModifier(ItemStack stack) {
        double total = 0;
        ItemAttributeModifiers mods = stack.getAttributeModifiers();
        for (ItemAttributeModifiers.Entry entry : mods.modifiers()) {
            if (entry.attribute().is(Attributes.ATTACK_DAMAGE)) {
                total += entry.modifier().amount();
            }
        }
        return total;
    }

    /** 挖掘速度取 Tier 的 speed；特殊物品回落到 Tool 组件的默认速度。 */
    private static double speedOf(Item item, ItemStack stack) {
        if (item instanceof net.minecraft.world.item.TieredItem tiered) {
            return tiered.getTier().getSpeed();
        }
        var tool = stack.get(net.minecraft.core.component.DataComponents.TOOL);
        return tool != null ? tool.defaultMiningSpeed() : 1.0;
    }

    private static String trim(double value) {
        if (Math.abs(value - Math.rint(value)) < 0.001) {
            return String.valueOf((long) Math.rint(value));
        }
        return String.valueOf(Math.round(value * 100.0) / 100.0);
    }

    /** 供其它探针取属性 holder 用。 */
    public static Holder<Attribute> attackDamage() {
        return Attributes.ATTACK_DAMAGE;
    }
}
