package com.shinoow.abyssalcraft.common.debug;

import com.shinoow.abyssalcraft.api.ritual.NecronomiconRitual;
import com.shinoow.abyssalcraft.api.ritual.Offering;
import com.shinoow.abyssalcraft.api.ritual.RitualRegistry;
import java.util.List;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

/**
 * 第 107 批探针（{@code -Poffering107probe=true}）：仪式供品的变体敏感度。
 * <p>
 * 结论是<b>不敏感</b>，这条探针就是把这个结论钉死：原作 ritual 供品走
 * {@code APIUtils.areStacksEqual(stack1, stack2)}（不带 NBT 的重载），只比 item + damage；
 * 1.12 的 {@code PotionUtils.addPotionToItemStack} 只写 NBT、damage 恒 0，
 * 所以「水瓶」那三格其实对任意普通药水都成立，只有喷溅/滞留/空瓶（不同 item）才被拒。
 */
@EventBusSubscriber
public final class Offering107Probe {

    private static final int[] OK = {0};
    private static final int[] BAD = {0};

    private Offering107Probe() {}

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        if (!Boolean.getBoolean("abyssalcraft.offering107probe")) {
            return;
        }
        try {
            Offering potion = Offering.potion();
            check("potion offering ids", potion.ids().size() == 1
                            && potion.ids().contains("minecraft:potion"), potion.ids().toString());
            check("potion offering count 1", potion.count() == 1, String.valueOf(potion.count()));

            List<ItemStack> shown = potion.stacks();
            check("potion offering shows one stack", shown.size() == 1, String.valueOf(shown.size()));
            check("potion offering shows potion item", !shown.isEmpty()
                            && shown.get(0).is(Items.POTION), shown.isEmpty() ? "empty" : shown.get(0).toString());

            // 普通药水一律接受（不管里面是什么药水）—— 这是本批核实出来的原作行为
            check("plain bottle accepted", potion.matches(new ItemStack(Items.POTION)), "rejected");
            check("explicit water accepted",
                    potion.matches(PotionContents.createItemStack(Items.POTION, Potions.WATER)), "rejected");
            check("healing accepted",
                    potion.matches(PotionContents.createItemStack(Items.POTION, Potions.HEALING)), "rejected");
            check("strong strength accepted",
                    potion.matches(PotionContents.createItemStack(Items.POTION, Potions.STRONG_STRENGTH)),
                    "rejected");
            check("long night vision accepted",
                    potion.matches(PotionContents.createItemStack(Items.POTION, Potions.LONG_NIGHT_VISION)),
                    "rejected");

            // 不同的 item 才被拒
            check("splash water rejected", !potion.matches(
                    PotionContents.createItemStack(Items.SPLASH_POTION, Potions.WATER)), "accepted");
            check("lingering water rejected", !potion.matches(
                    PotionContents.createItemStack(Items.LINGERING_POTION, Potions.WATER)), "accepted");
            check("glass bottle rejected", !potion.matches(new ItemStack(Items.GLASS_BOTTLE)), "accepted");
            check("empty stack rejected", !potion.matches(ItemStack.EMPTY), "accepted");

            // 三条药水 AoE 仪式逐格核对
            checkRitual("corpotionaoe", "abyssalcraft:corflesh");
            checkRitual("drepotionaoe", "abyssalcraft:dread_fragment");
            checkRitual("antipotionaoe", "abyssalcraft:antiflesh");

            log("===== checked=" + OK[0] + " diff=" + BAD[0] + " =====");
        } catch (Throwable t) {
            log("[ERROR] " + t);
            t.printStackTrace();
        }
    }

    private static void checkRitual(String id, String flesh) {
        NecronomiconRitual ritual = RitualRegistry.instance()
                .getById(ResourceLocation.parse("abyssalcraft:" + id));
        check(id + " registered", ritual != null, "missing");
        if (ritual == null) {
            return;
        }
        List<Offering> offerings = ritual.getOfferings();
        check(id + " has 8 offerings", offerings.size() == 8, String.valueOf(offerings.size()));
        if (offerings.size() != 8) {
            return;
        }
        ItemStack healing = PotionContents.createItemStack(Items.POTION, Potions.HEALING);
        for (int slot = 0; slot < 8; slot++) {
            Offering offering = offerings.get(slot);
            if (slot % 2 == 0 && slot < 7) {
                check(id + " slot" + slot + " is " + flesh,
                        offering.ids().contains(flesh), offering.ids().toString());
            } else if (slot % 2 == 1 && slot < 7) {
                check(id + " slot" + slot + " is potion",
                        offering.ids().contains("minecraft:potion"), offering.ids().toString());
                check(id + " slot" + slot + " accepts healing", offering.matches(healing), "rejected");
            }
        }
        check(id + " slot7 is gunpowder",
                offerings.get(7).ids().contains("minecraft:gunpowder"), offerings.get(7).ids().toString());
    }

    private static void check(String name, boolean ok, String actual) {
        if (ok) {
            OK[0]++;
        } else {
            BAD[0]++;
            log("[DIFF] " + name + " actual=" + actual);
        }
    }

    private static void log(String message) {
        System.out.println("[T107] " + message);
    }
}
