package com.shinoow.abyssalcraft.common.debug;

import com.mojang.authlib.GameProfile;
import com.shinoow.abyssalcraft.AbyssalCraft;
import com.shinoow.abyssalcraft.common.machine.MachineKind;
import com.shinoow.abyssalcraft.common.machine.MachineMenu;
import com.shinoow.abyssalcraft.common.machine.SlotRule;
import com.shinoow.abyssalcraft.common.menu.ItemContainerMenu;
import com.shinoow.abyssalcraft.registry.ACItems;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * 全机器 / 全容器槽位校验自检（{@code -Pslotauditprobe=true}）。
 *
 * <p>1.12.2 原作每台机器的每个槽位都是一个独立的 {@code Slot} 子类，校验写在子类的
 * {@code isItemValid} 里。本仓的机器界面是通用实现，规则下沉到 {@link SlotRule}，
 * 但 {@code SlotItemHandler#mayPlace} 默认 {@code true}——只要翻译时漏掉一层，槽位就会退化成
 * "什么都能放"。水晶袋袋子装袋子就是这么暴露出来的。这条探针把九台机器 + 两个物品容器
 * 的每一个有规则的槽位都过一遍。
 */
@EventBusSubscriber(modid = AbyssalCraft.MOD_ID, value = Dist.DEDICATED_SERVER)
public final class SlotAuditProbe {

    private static final boolean ENABLED = Boolean.getBoolean("abyssalcraft.slotauditprobe");

    private static int startedTick = -1;
    private static int pass;
    private static int fail;

    private SlotAuditProbe() {}

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        if (!ENABLED) {
            return;
        }
        startedTick = event.getServer().getTickCount();
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        if (!ENABLED || startedTick < 0) {
            return;
        }
        if (event.getServer().getTickCount() - startedTick < 40) {
            return;
        }
        startedTick = -1;
        ServerLevel level = event.getServer().overworld();
        FakePlayer player = new FakePlayer(level, new GameProfile(
                UUID.nameUUIDFromBytes("ac-slot-audit-probe".getBytes()), "SlotAuditProbe"));

        ItemStack dirt = new ItemStack(Items.DIRT);
        ItemStack crystal = new ItemStack(ACItems.CRYSTAL_ITEMS.get(0).get());
        ItemStack bag = new ItemStack(ACItems.CRYSTAL_BAG.get());
        ItemStack necronomicon = new ItemStack(ACItems.NECRONOMICON.get());
        ItemStack tablet = new ItemStack(ACItems.STONE_TABLET.get());
        ItemStack cursedTablet = new ItemStack(ACItems.STONE_TABLET.get());
        SlotRule.curseTablet(cursedTablet);
        ItemStack spiritTablet = new ItemStack(ACItems.SPIRIT_TABLET.get());
        ItemStack staff = new ItemStack(ACItems.STAFF_OF_RENDING.get());
        ItemStack potion = new ItemStack(Items.POTION);
        ItemStack shulker = new ItemStack(Items.SHULKER_BOX);

        // ---- 结晶器：原作输入槽是裸 Slot（ANY），输出槽 SlotCrystallizer 恒 false ----
        MachineMenu crystallizer = menu(player, MachineKind.CRYSTALLIZER);
        check("crystallizer_input_any", crystallizer.slots.get(0).mayPlace(dirt), "裸 Slot 输入");
        check("crystallizer_output_none", !crystallizer.slots.get(2).mayPlace(dirt), "SlotCrystallizer=false");
        check("crystallizer_output_none2", !crystallizer.slots.get(3).mayPlace(crystal), "副产物槽也不收");

        // ---- 转化器 ----
        MachineMenu transmutator = menu(player, MachineKind.TRANSMUTATOR);
        check("transmutator_input_any", transmutator.slots.get(0).mayPlace(dirt), "裸 Slot 输入");
        check("transmutator_output_none", !transmutator.slots.get(2).mayPlace(dirt), "SlotTransmutator=false");

        // ---- 物质化器：槽 18 = SlotCrystalBag，槽 19 = SlotNecronomicon，展示格恒 false ----
        MachineMenu materializer = menu(player, MachineKind.MATERIALIZER);
        int matBag = MachineKind.MATERIALIZER.firstExtra();
        int matBook = matBag + 1;
        check("materializer_bag_accepts", materializer.slots.get(matBag).mayPlace(bag), "SlotCrystalBag 收水晶袋");
        check("materializer_bag_rejects", !materializer.slots.get(matBag).mayPlace(dirt), "SlotCrystalBag 拒绝泥土");
        check("materializer_book_accepts", materializer.slots.get(matBook).mayPlace(necronomicon), "SlotNecronomicon");
        check("materializer_book_rejects", !materializer.slots.get(matBook).mayPlace(bag), "书槽拒绝袋子");
        check("materializer_grid_none", !materializer.slots.get(0).mayPlace(dirt), "SlotMaterializer=false");

        // ---- 能量容器：两格都是 SlotEnergyContainer（只收能存 PE 的物品） ----
        MachineMenu energyContainer = menu(player, MachineKind.ENERGY_CONTAINER);
        check("energy_container_accepts", energyContainer.slots.get(0).mayPlace(necronomicon), "SlotEnergyContainer 收死灵之书");
        check("energy_container_rejects", !energyContainer.slots.get(0).mayPlace(dirt), "PE 槽拒绝泥土");
        check("energy_container_rejects2", !energyContainer.slots.get(1).mayPlace(bag), "放电槽也拒绝袋子");

        // ---- 能量沉积器：槽 0 = SlotStoneTablet（只收未诅咒石板），槽 1 输出恒 false ----
        MachineMenu depositioner = menu(player, MachineKind.ENERGY_DEPOSITIONER);
        check("depositioner_accepts_tablet", depositioner.slots.get(0).mayPlace(tablet), "SlotStoneTablet 收石板");
        check("depositioner_rejects_cursed", !depositioner.slots.get(0).mayPlace(cursedTablet), "拒绝已诅咒石板");
        check("depositioner_rejects_dirt", !depositioner.slots.get(0).mayPlace(dirt), "拒绝泥土");
        check("depositioner_output_none", !depositioner.slots.get(1).mayPlace(tablet), "SlotDepositionerOutput=false");

        // ---- 连续酿造台：0/1/2 药水（上限 1），3/4/5 成品位原作也是 Potion，6 材料，7 燃料 ----
        MachineMenu brewing = menu(player, MachineKind.BREWING_STAND);
        check("brewing_potion_accepts", brewing.slots.get(0).mayPlace(potion), "Potion 槽收药水");
        check("brewing_potion_rejects", !brewing.slots.get(0).mayPlace(dirt), "药水位拒绝泥土");
        check("brewing_potion_limit", brewing.slots.get(0).getMaxStackSize() == 1, "药水位上限=1");
        check("brewing_ingredient_accepts", brewing.slots.get(6).mayPlace(new ItemStack(Items.NETHER_WART)), "Ingredient 收地狱疣");
        check("brewing_ingredient_rejects", !brewing.slots.get(6).mayPlace(dirt), "材料位拒绝泥土");
        check("brewing_fuel_accepts", brewing.slots.get(7).mayPlace(new ItemStack(Items.BLAZE_POWDER)), "Fuel 收烈焰粉");
        check("brewing_fuel_rejects", !brewing.slots.get(7).mayPlace(new ItemStack(Items.COAL)), "燃料位拒绝煤炭");
        check("brewing_out_potion", brewing.slots.get(3).mayPlace(potion), "成品位原作是 Potion（可放药水）");

        // ---- 状态转换器：槽 0 石板，1..49 是 SlotNoInventory（能放东西，但拒绝自带容器的东西） ----
        MachineMenu transformer = menu(player, MachineKind.STATE_TRANSFORMER);
        check("transformer_accepts_tablet", transformer.slots.get(0).mayPlace(tablet), "SlotStoneTablet");
        check("transformer_grid_accepts", transformer.slots.get(1).mayPlace(dirt), "SlotNoInventory 能放泥土（原来被锁死）");
        check("transformer_grid_rejects_bag", !transformer.slots.get(1).mayPlace(bag), "拒绝水晶袋");
        check("transformer_grid_rejects_tablet", !transformer.slots.get(1).mayPlace(tablet), "拒绝石板");
        check("transformer_grid_rejects_spirit", !transformer.slots.get(1).mayPlace(spiritTablet), "拒绝灵魂石板");
        check("transformer_grid_rejects_shulker", !transformer.slots.get(1).mayPlace(shulker), "拒绝潜影盒");

        // ---- 撕裂基座：槽 0 PE 物品，槽 1 撕裂之杖，2..5 输出恒 false ----
        MachineMenu rending = menu(player, MachineKind.RENDING_PEDESTAL);
        check("rending_pe_accepts", rending.slots.get(0).mayPlace(necronomicon), "SlotEnergyContainer");
        check("rending_pe_rejects", !rending.slots.get(0).mayPlace(dirt), "PE 槽拒绝泥土");
        check("rending_staff_accepts", rending.slots.get(1).mayPlace(staff), "SlotRendingStaff");
        check("rending_staff_rejects", !rending.slots.get(1).mayPlace(necronomicon), "法杖槽拒绝死灵之书");
        check("rending_output_none", !rending.slots.get(2).mayPlace(dirt), "SlotRendingOutput=false");

        // ---- 研究台：只有玩家背包 ----
        check("research_table_no_slots", MachineKind.RESEARCH_TABLE.slotCount() == 0, "研究台无机器槽");

        // ---- 灵魂石板：5 格全是 SlotNoInventory ----
        player.setItemInHand(InteractionHand.MAIN_HAND, spiritTablet);
        ItemContainerMenu spiritMenu = new ItemContainerMenu(0, player.getInventory(), InteractionHand.MAIN_HAND);
        check("spirit_accepts_dirt", spiritMenu.slots.get(0).mayPlace(dirt), "过滤表能放普通物品");
        check("spirit_rejects_bag", !spiritMenu.slots.get(0).mayPlace(bag), "过滤表拒绝水晶袋");
        check("spirit_rejects_self", !spiritMenu.slots.get(0).mayPlace(spiritTablet), "过滤表拒绝灵魂石板自己");
        check("spirit_rejects_tablet", !spiritMenu.slots.get(0).mayPlace(tablet), "过滤表拒绝石板");
        check("spirit_rejects_shulker", !spiritMenu.slots.get(0).mayPlace(shulker), "过滤表拒绝潜影盒");

        // ---- 水晶袋：只收晶体（回归） ----
        player.setItemInHand(InteractionHand.MAIN_HAND, bag);
        ItemContainerMenu bagMenu = new ItemContainerMenu(0, player.getInventory(), InteractionHand.MAIN_HAND);
        check("bag_accepts_crystal", bagMenu.slots.get(0).mayPlace(crystal), "SlotCrystal");
        check("bag_rejects_bag", !bagMenu.slots.get(0).mayPlace(bag), "拒绝袋子");

        // ---- 判定函数本身 ----
        check("rule_no_inventory_spirit", SlotRule.NO_INVENTORY.mayPlace(new ItemStack(Items.SHULKER_BOX)) == false,
                "hasAnInventory 认潜影盒");
        check("rule_no_inventory_plain", SlotRule.NO_INVENTORY.mayPlace(dirt), "普通物品可以放");

        AbyssalCraft.LOGGER.info("[SLOTAUDIT] ===== 汇总 PASS={} FAIL={} =====", pass, fail);
        event.getServer().halt(false);
    }

    private static MachineMenu menu(FakePlayer player, MachineKind kind) {
        return new MachineMenu(0, player.getInventory(), kind, new ItemStackHandler(kind.slotCount()), null,
                BlockPos.ZERO);
    }

    private static void check(String name, boolean ok, String detail) {
        if (ok) {
            ++pass;
        } else {
            ++fail;
        }
        AbyssalCraft.LOGGER.info("[SLOTAUDIT] {} {} {}", name, ok ? "PASS" : "FAIL", detail);
    }
}
