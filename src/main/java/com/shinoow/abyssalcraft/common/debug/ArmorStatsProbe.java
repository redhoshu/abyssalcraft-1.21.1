package com.shinoow.abyssalcraft.common.debug;

import com.shinoow.abyssalcraft.AbyssalCraft;
import com.shinoow.abyssalcraft.registry.ACItems;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

/**
 * 护甲四项数值核对（{@code -Parmorstatprobe=true}）。
 *
 * <p>原作 {@code AbyssalCraftAPI} 七套护甲材质：渊素 35 [3,6,8,3] 附魔 13 韧性 1、精炼珊瑚 37 同 [3,6,8,3]
 * 14 1、珊瑚板 55 [4,7,9,4] 14 3、深海 33 [3,6,8,3] 25 1.5、惧质 40 [3,6,8,3] 15 1、惧质武士 45
 * [3,6,8,3] 20 1.5、魂素 50 [3,6,8,3] 25 2。耐久 = 材质系数 ×（头 11 / 胸 16 / 腿 15 / 靴 13）。
 * 这里逐件读 1.21 的 ARMOR、ARMOR_TOUGHNESS 修正、MAX_DAMAGE 与材质附魔值比对。</p>
 */
@EventBusSubscriber(modid = AbyssalCraft.MOD_ID, value = net.neoforged.api.distmarker.Dist.DEDICATED_SERVER)
public final class ArmorStatsProbe {

    private static final boolean ENABLED = Boolean.getBoolean("abyssalcraft.armorstatprobe");
    private static boolean done;

    /** 物品 -> {护甲点, 韧性, 耐久, 附魔}. */
    private static final Map<Item, double[]> EXPECT = new LinkedHashMap<>();
    private static final Map<Item, String> NAMES = new LinkedHashMap<>();

    private ArmorStatsProbe() {}

    private static void set(String family, int base, int helm, int chest, int legs, int boots,
                            int ench, double toughness,
                            Item h, Item c, Item l, Item b) {
        add(h, helm, ench, toughness, base * 11);
        add(c, chest, ench, toughness, base * 16);
        add(l, legs, ench, toughness, base * 15);
        add(b, boots, ench, toughness, base * 13);
    }

    private static void add(Item item, int armor, int ench, double toughness, int dura) {
        EXPECT.put(item, new double[] {armor, toughness, dura, ench});
        NAMES.put(item, BuiltInRegistries.ITEM.getKey(item).getPath());
    }

    private static void buildTable() {
        set("渊素", 35, 3, 8, 6, 3, 13, 1.0,
                ACItems.ABYSSALNITE_HELMET.get(), ACItems.ABYSSALNITE_CHESTPLATE.get(),
                ACItems.ABYSSALNITE_LEGGINGS.get(), ACItems.ABYSSALNITE_BOOTS.get());
        set("精炼珊瑚", 37, 3, 8, 6, 3, 14, 1.0,
                ACItems.REFINED_CORALIUM_HELMET.get(), ACItems.REFINED_CORALIUM_CHESTPLATE.get(),
                ACItems.REFINED_CORALIUM_LEGGINGS.get(), ACItems.REFINED_CORALIUM_BOOTS.get());
        set("珊瑚板", 55, 4, 9, 7, 4, 14, 3.0,
                ACItems.PLATED_CORALIUM_HELMET.get(), ACItems.PLATED_CORALIUM_CHESTPLATE.get(),
                ACItems.PLATED_CORALIUM_LEGGINGS.get(), ACItems.PLATED_CORALIUM_BOOTS.get());
        set("深海", 33, 3, 8, 6, 3, 25, 1.5,
                ACItems.DEPTHS_HELMET.get(), ACItems.DEPTHS_CHESTPLATE.get(),
                ACItems.DEPTHS_LEGGINGS.get(), ACItems.DEPTHS_BOOTS.get());
        set("惧质", 40, 3, 8, 6, 3, 15, 1.0,
                ACItems.DREADIUM_HELMET.get(), ACItems.DREADIUM_CHESTPLATE.get(),
                ACItems.DREADIUM_LEGGINGS.get(), ACItems.DREADIUM_BOOTS.get());
        set("惧质武士", 45, 3, 8, 6, 3, 20, 1.5,
                ACItems.DREADIUM_SAMURAI_HELMET.get(), ACItems.DREADIUM_SAMURAI_CHESTPLATE.get(),
                ACItems.DREADIUM_SAMURAI_LEGGINGS.get(), ACItems.DREADIUM_SAMURAI_BOOTS.get());
        set("魂素", 50, 3, 8, 6, 3, 25, 2.0,
                ACItems.ETHAXIUM_HELMET.get(), ACItems.ETHAXIUM_CHESTPLATE.get(),
                ACItems.ETHAXIUM_LEGGINGS.get(), ACItems.ETHAXIUM_BOOTS.get());
    }

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        if (!ENABLED || done) {
            return;
        }
        done = true;
        buildTable();
        run();
    }

    private static void run() {
        int checked = 0;
        int diffs = 0;
        for (Map.Entry<Item, double[]> e : EXPECT.entrySet()) {
            Item item = e.getKey();
            String name = NAMES.get(item);
            double[] want = e.getValue();
            ItemStack stack = new ItemStack(item);
            double armor = attr(stack, Attributes.ARMOR);
            double tough = attr(stack, Attributes.ARMOR_TOUGHNESS);
            double dura = stack.getMaxDamage();
            int ench = item.getEnchantmentValue();
            boolean ok = Math.abs(armor - want[0]) < 0.001
                    && Math.abs(tough - want[1]) < 0.001
                    && Math.abs(dura - want[2]) < 0.001
                    && Math.abs(ench - want[3]) < 0.001;
            if (!ok) {
                diffs++;
            }
            checked++;
            AbyssalCraft.LOGGER.info(
                    "[ARMORSTAT] {} armor={}/{} tough={}/{} dura={}/{} ench={}/{} => {}",
                    name, (long) armor, (long) want[0], tough, want[1],
                    (long) dura, (long) want[2], ench, (long) want[3], ok ? "OK" : "DIFF");
        }
        AbyssalCraft.LOGGER.info("[ARMORSTAT] ===== checked={} diff={} =====", checked, diffs);
    }

    private static double attr(ItemStack stack, net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute> attribute) {
        double total = 0;
        ItemAttributeModifiers mods = stack.getAttributeModifiers();
        for (ItemAttributeModifiers.Entry entry : mods.modifiers()) {
            if (entry.attribute().is(attribute)) {
                total += entry.modifier().amount();
            }
        }
        return total;
    }
}
