package com.shinoow.abyssalcraft.common.debug;

import com.shinoow.abyssalcraft.registry.ACBlocks;
import com.shinoow.abyssalcraft.common.machine.MachineBlock;
import com.shinoow.abyssalcraft.common.machine.MachineBlockEntity;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

/**
 * 第 84 批探针（{@code -Ppedestal84probe=true}）：撕裂基座的外观状态与能量搬运。
 * <p>
 * 原作 {@code BlockRendingPedestal}：碰撞箱 (0.25,0,0.25)→(0.75,1,0.75)；blockstates 有 tilted 两变体；
 * 破坏时 {@code breakBlock} 手动 spawn 一件把 PotEnergy 与四类能量写进 NBT 的方块物品；
 * 放置时 {@code onBlockPlacedBy} 把能量装回；方块物品提示四行能量。
 */
@EventBusSubscriber
public final class Pedestal84Probe {

    private static final int[] OK = {0};
    private static final int[] BAD = {0};

    private Pedestal84Probe() {}

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        if (!Boolean.getBoolean("abyssalcraft.pedestal84probe")) {
            return;
        }
        MinecraftServer server = event.getServer();
        var level = server.overworld();
        BlockPos pos = new BlockPos(4, 100, 4);
        BlockState state = ACBlocks.RENDING_PEDESTAL.get().defaultBlockState();

        // --- 状态与碰撞箱 ---
        check("has tilted", state.hasProperty(MachineBlock.TILTED), "false");
        check("tilted defaults false", !state.getValue(MachineBlock.TILTED), "true");
        VoxelShape shape = state.getShape(level, pos);
        check("shape min x 0.25", Math.abs(shape.min(Direction.Axis.X) - 0.25D) < 1.0E-4D,
                "" + shape.min(Direction.Axis.X));
        check("shape max x 0.75", Math.abs(shape.max(Direction.Axis.X) - 0.75D) < 1.0E-4D,
                "" + shape.max(Direction.Axis.X));
        check("shape full height", Math.abs(shape.max(Direction.Axis.Y) - 1.0D) < 1.0E-4D,
                "" + shape.max(Direction.Axis.Y));

        // --- 掉落带能量 ---
        level.setBlockAndUpdate(pos, state);
        if (!(level.getBlockEntity(pos) instanceof MachineBlockEntity machine)) {
            check("block entity", false, "null");
            log("===== checked=" + OK[0] + " diff=" + BAD[0] + " =====");
            return;
        }
        machine.setEnergy(1234.0F);
        machine.setRendingEnergy(0, 77);
        machine.setRendingEnergy(1, 11);
        machine.setRendingEnergy(2, 22);
        machine.setRendingEnergy(3, 33);

        List<ItemStack> drops = state.getDrops(new LootParams.Builder(level)
                .withParameter(LootContextParams.BLOCK_ENTITY, machine));
        check("one drop", drops.size() == 1, "" + drops.size());
        ItemStack drop = drops.isEmpty() ? ItemStack.EMPTY : drops.get(0);
        check("drop is pedestal", drop.is(ACBlocks.RENDING_PEDESTAL.get().asItem()), drop.toString());
        CustomData data = drop.get(DataComponents.CUSTOM_DATA);
        check("drop has data", data != null, "null");
        if (data != null) {
            check("drop pot energy", Math.abs(data.copyTag().getFloat("PotEnergy") - 1234.0F) < 0.01F,
                    "" + data.copyTag().getFloat("PotEnergy"));
            check("drop shadow", data.copyTag().getInt("energyShadow") == 77,
                    "" + data.copyTag().getInt("energyShadow"));
            check("drop abyssal", data.copyTag().getInt("energyAbyssal") == 11,
                    "" + data.copyTag().getInt("energyAbyssal"));
            check("drop dread", data.copyTag().getInt("energyDread") == 22,
                    "" + data.copyTag().getInt("energyDread"));
            check("drop omothol", data.copyTag().getInt("energyOmothol") == 33,
                    "" + data.copyTag().getInt("energyOmothol"));
        }

        // --- 放置还原 ---
        BlockPos pos2 = pos.offset(3, 0, 0);
        level.setBlockAndUpdate(pos2, state);
        ACBlocks.RENDING_PEDESTAL.get().setPlacedBy(level, pos2, state, null, drop);
        if (level.getBlockEntity(pos2) instanceof MachineBlockEntity restored) {
            check("restored pe", Math.abs(restored.getContainedEnergy() - 1234.0F) < 0.01F,
                    "" + restored.getContainedEnergy());
            check("restored shadow", restored.rendingEnergy(0) == 77, "" + restored.rendingEnergy(0));
            check("restored omothol", restored.rendingEnergy(3) == 33, "" + restored.rendingEnergy(3));
        } else {
            check("restored block entity", false, "null");
        }

        // --- 物品提示四行 ---
        List<Component> lines = new ArrayList<>();
        drop.getItem().appendHoverText(drop, Item.TooltipContext.of(level), lines, TooltipFlag.NORMAL);
        check("tooltip 4 lines", lines.size() == 4, "" + lines.size());
        String all = lines.toString();
        check("tooltip shadow 77/200", all.contains("77/200"), all);
        check("tooltip abyssal 11/100", all.contains("11/100"), all);
        check("tooltip dread 22/100", all.contains("22/100"), all);
        check("tooltip omothol 33/100", all.contains("33/100"), all);

        log("===== checked=" + OK[0] + " diff=" + BAD[0] + " =====");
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
        System.out.println("[T84] " + message);
    }
}
