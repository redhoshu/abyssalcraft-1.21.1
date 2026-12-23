package com.shinoow.abyssalcraft.common.debug;

import java.util.List;

import com.shinoow.abyssalcraft.api.knowledge.KnowledgeType;
import com.shinoow.abyssalcraft.api.knowledge.ResearchRegistry;
import com.shinoow.abyssalcraft.api.knowledge.UnlockCondition;
import com.shinoow.abyssalcraft.api.knowledge.UnlockType;
import com.shinoow.abyssalcraft.common.knowledge.PlayerKnowledge;
import com.shinoow.abyssalcraft.registry.ACDataAttachments;
import com.shinoow.abyssalcraft.registry.ACItems;
import com.shinoow.abyssalcraft.registry.ACResearch;

import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

/**
 * 第 96 批探针（{@code -Pknowledge96probe=true}）：知识点 / 供奉物（Offering）子系统。
 * <p>
 * 原作 {@code ResearchRegistry#addOffering} 在 {@code ItemHandler} 里注册 11 条，
 * 分五组（BASE 2 / ABYSSAL 3 / DREAD 3 / OMOTHOL 2 / SHADOW 1），比较时忽略 NBT。
 * 同时校验 {@code NecroDataCapability} 的三处语义：全解锁不放行强制多实体条件、
 * 实体触发必须带命名空间、完成记录幂等。
 */
@EventBusSubscriber
public final class Knowledge96Probe {

    private static final int[] OK = {0};
    private static final int[] BAD = {0};
    private static final String TAG = "[T96] ";

    private Knowledge96Probe() {}

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        if (!Boolean.getBoolean("abyssalcraft.knowledge96probe")) {
            return;
        }
        MinecraftServer server = event.getServer();
        FakePlayer player = FakePlayerFactory.getMinecraft(server.overworld());

        offerings();
        unlockedAll(player);
        triggers(player);
        points(player);
        completion(player);

        System.out.println(TAG + "===== checked=" + OK[0] + " diff=" + BAD[0] + " =====");
    }

    // ------------------------------------------------------------ 1. 供奉物

    private static void offerings() {
        ResearchRegistry registry = ResearchRegistry.instance();
        int base = registry.getOfferingsForType(KnowledgeType.BASE).size();
        int abyssal = registry.getOfferingsForType(KnowledgeType.ABYSSAL).size();
        int dread = registry.getOfferingsForType(KnowledgeType.DREAD).size();
        int omothol = registry.getOfferingsForType(KnowledgeType.OMOTHOL).size();
        int shadow = registry.getOfferingsForType(KnowledgeType.SHADOW).size();
        check("base 2", base == 2, "" + base);
        check("abyssal 3", abyssal == 3, "" + abyssal);
        check("dread 3", dread == 3, "" + dread);
        check("omothol 2", omothol == 2, "" + omothol);
        check("shadow 1", shadow == 1, "" + shadow);
        check("total 11", base + abyssal + dread + omothol + shadow == 11, "" + (base + abyssal + dread + omothol + shadow));

        check("ghoul flesh is offering",
                registry.isOffering(new ItemStack(ACItems.GHOUL_FLESH.get())), "ghoul_flesh missed");
        check("rotten flesh is offering",
                registry.isOffering(new ItemStack(Items.ROTTEN_FLESH)), "rotten flesh missed");
        check("ghoul flesh is BASE",
                registry.isOfferingOfType(KnowledgeType.BASE, new ItemStack(ACItems.GHOUL_FLESH.get())), "type wrong");
        check("ghoul flesh not DREAD",
                !registry.isOfferingOfType(KnowledgeType.DREAD, new ItemStack(ACItems.GHOUL_FLESH.get())), "type leaked");
        check("dread fragment is DREAD",
                registry.isOfferingOfType(KnowledgeType.DREAD, new ItemStack(ACItems.DREAD_FRAGMENT.get())), "missed");
        check("shadow flesh is SHADOW",
                registry.isOfferingOfType(KnowledgeType.SHADOW, new ItemStack(ACItems.SHADOW_GHOUL_FLESH.get())), "missed");
        check("coralium pearl not offering",
                !registry.isOffering(new ItemStack(ACItems.CORALIUM_PEARL.get())), "unrelated item counted");

        // 忽略组件：带自定义名的同物品仍算供奉物
        ItemStack named = new ItemStack(ACItems.GHOUL_FLESH.get());
        named.set(net.minecraft.core.component.DataComponents.CUSTOM_NAME,
                net.minecraft.network.chat.Component.literal("x"));
        check("ignores components", registry.isOffering(named), "custom name broke match");

        // 重复注册不增加
        registry.addOffering(KnowledgeType.BASE, new ItemStack(ACItems.GHOUL_FLESH.get()));
        check("duplicate ignored", registry.getOfferingsForType(KnowledgeType.BASE).size() == 2,
                "" + registry.getOfferingsForType(KnowledgeType.BASE).size());
    }

    // ------------------------------------------------------------ 2. 全解锁的例外

    private static void unlockedAll(FakePlayer player) {
        PlayerKnowledge k = fresh(player);
        k.unlockAll(true);

        check("all-knowledge opens single", k.isUnlocked(ACResearch.ABYSSAL_ZOMBIE.getUnlockConditions().get(0), player),
                "single entity condition blocked");
        check("all-knowledge opens biome", k.isUnlocked(ACResearch.DARKLANDS.getUnlockConditions().get(0), player),
                "biome condition blocked");

        UnlockCondition mandatory = ACResearch.KILLED_ALL_BOSSES.getUnlockConditions().get(0);
        check("all-knowledge keeps mandatory locked", !k.isUnlocked(mandatory, player),
                "mandatory multi-entity bypassed by hasAllKnowledge");

        k.unlockAll(false);
        check("without all-knowledge still locked", !k.isUnlocked(mandatory, player), "unlocked without triggers");
    }

    // ------------------------------------------------------------ 3. 触发器规则

    private static void triggers(FakePlayer player) {
        PlayerKnowledge k = fresh(player);

        check("entity needs namespace", !k.trigger(UnlockType.ENTITY, "zombie"), "bare name recorded");
        check("bare name not stored", !k.hasTrigger(UnlockType.ENTITY, "zombie"), "bare name in set");
        check("entity with namespace ok", k.trigger(UnlockType.ENTITY, "minecraft:zombie"), "namespaced rejected");

        check("biome no namespace needed", k.trigger(UnlockType.BIOME, "plains"), "biome without namespace rejected");
        check("duplicate trigger false", !k.trigger(UnlockType.ENTITY, "minecraft:zombie"), "duplicate returned true");

        check("empty key rejected", !k.trigger(UnlockType.MISC, ""), "empty key recorded");
    }

    // ------------------------------------------------------------ 4. 知识点

    private static void points(FakePlayer player) {
        PlayerKnowledge k = fresh(player);
        for (KnowledgeType type : KnowledgeType.values()) {
            check("points zero " + type.getSerializedName(), k.getPoints(type) == 0, "" + k.getPoints(type));
        }

        k.addPoints(KnowledgeType.DREAD, 7);
        check("dread 7", k.getPoints(KnowledgeType.DREAD) == 7, "" + k.getPoints(KnowledgeType.DREAD));
        check("base untouched", k.getPoints(KnowledgeType.BASE) == 0, "" + k.getPoints(KnowledgeType.BASE));
        check("abyssal untouched", k.getPoints(KnowledgeType.ABYSSAL) == 0, "" + k.getPoints(KnowledgeType.ABYSSAL));

        k.setLevel(3);
        check("level 3", k.getLevel() == 3, "" + k.getLevel());

        check("spend ok", k.trySpendPoints(KnowledgeType.DREAD, 5), "spend rejected");
        check("dread 2", k.getPoints(KnowledgeType.DREAD) == 2, "" + k.getPoints(KnowledgeType.DREAD));
        check("spend too much", !k.trySpendPoints(KnowledgeType.DREAD, 3), "overspend allowed");
        check("negative clamped", k.getPoints(KnowledgeType.BASE) == 0, "" + k.getPoints(KnowledgeType.BASE));
    }

    // ------------------------------------------------------------ 5. 完成记录幂等

    private static void completion(FakePlayer player) {
        PlayerKnowledge k = fresh(player);
        k.trigger(UnlockType.ENTITY, "abyssalcraft:abyssal_zombie");

        check("canUnlock before", k.canUnlock(ACResearch.ABYSSAL_ZOMBIE, player), "canUnlock false");
        check("canUnlock does not record", !k.hasCompleted(ACResearch.ABYSSAL_ZOMBIE.getID()), "canUnlock wrote record");

        check("isUnlocked writes record", k.isUnlocked(ACResearch.ABYSSAL_ZOMBIE, player), "isUnlocked false");
        check("recorded", k.hasCompleted(ACResearch.ABYSSAL_ZOMBIE.getID()), "record missing");

        // 清掉触发器后，完成记录仍生效（原作 completed_researches 一旦写入即恒真）
        k.getTriggers(UnlockType.ENTITY);
        PlayerKnowledge wiped = fresh(player);
        wiped.complete(ACResearch.ABYSSAL_ZOMBIE.getID());
        check("completed survives trigger loss", wiped.canUnlock(ACResearch.ABYSSAL_ZOMBIE, player),
                "completed record ignored");

        // 全部条件为 AND：只满足一半不解锁
        PlayerKnowledge half = fresh(player);
        half.trigger(UnlockType.ENTITY, "abyssalcraft:dragon_boss");
        half.trigger(UnlockType.ENTITY, "abyssalcraft:chagaroth");
        half.trigger(UnlockType.ENTITY, "abyssalcraft:jzahar");
        check("and semantics partial", !half.canUnlock(ACResearch.KILLED_ALL_BOSSES, player), "3/4 unlcoked");
        half.trigger(UnlockType.ENTITY, "abyssalcraft:sacthoth");
        check("and semantics full", half.canUnlock(ACResearch.KILLED_ALL_BOSSES, player), "4/4 locked");
    }

    // ------------------------------------------------------------ 工具

    private static PlayerKnowledge fresh(FakePlayer player) {
        player.setData(ACDataAttachments.KNOWLEDGE, new PlayerKnowledge());
        return PlayerKnowledge.of(player);
    }

    private static void check(String name, boolean ok, String actual) {
        if (ok) {
            OK[0]++;
        } else {
            BAD[0]++;
            System.out.println(TAG + "[DIFF] " + name + " actual=" + actual);
        }
    }

    private static void log(String message) {
        System.out.println(TAG + message);
    }
}
