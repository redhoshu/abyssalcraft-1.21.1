package com.shinoow.abyssalcraft.common.debug;

import com.shinoow.abyssalcraft.common.item.ItemStaffOfRending;
import com.shinoow.abyssalcraft.common.machine.MachineBlockEntity;
import com.shinoow.abyssalcraft.common.machine.MachineKind;
import com.shinoow.abyssalcraft.registry.ACBlocks;
import com.shinoow.abyssalcraft.registry.ACEntities;
import com.shinoow.abyssalcraft.registry.ACItems;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

/**
 * 第 83 批探针（{@code -Prending83probe=true}）：撕裂基座四类能量。
 * <p>
 * 原作 {@code TileEntityRendingPedestal}：PE 上限 5000；槽 0 充 PE（20/t）；
 * 槽 1 法杖每 40 tick 抽能 + 扫 15×3×15 内非 Boss 活体；
 * 四类能量（S 200 / A 100 / D 100 / O 100）满额产出暗影宝石 / 三色精华到槽 2~5。
 */
@EventBusSubscriber
public final class Rending83Probe {

    private static final int[] OK = {0};
    private static final int[] BAD = {0};

    private Rending83Probe() {}

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        if (!Boolean.getBoolean("abyssalcraft.rending83probe")) {
            return;
        }
        MinecraftServer server = event.getServer();
        var level = server.overworld();

        // --- 静态配置 ---
        check("pe capacity 5000", MachineKind.RENDING_PEDESTAL.peCapacity() == 5000,
                "" + MachineKind.RENDING_PEDESTAL.peCapacity());
        check("6 slots", MachineKind.RENDING_PEDESTAL.slotCount() == 6,
                "" + MachineKind.RENDING_PEDESTAL.slotCount());
        check("pe text shown", MachineKind.RENDING_PEDESTAL.peText(), "false");
        check("slot0 pe item",
                MachineKind.RENDING_PEDESTAL.inputRule(0) == com.shinoow.abyssalcraft.common.machine.SlotRule.PE_ITEM,
                MachineKind.RENDING_PEDESTAL.inputRule(0).name());
        check("slot1 staff",
                MachineKind.RENDING_PEDESTAL.inputRule(1) == com.shinoow.abyssalcraft.common.machine.SlotRule.RENDING_STAFF,
                MachineKind.RENDING_PEDESTAL.inputRule(1).name());
        check("limits", MachineBlockEntity.RENDING_LIMITS[0] == 200 && MachineBlockEntity.RENDING_LIMITS[1] == 100
                && MachineBlockEntity.RENDING_LIMITS[2] == 100 && MachineBlockEntity.RENDING_LIMITS[3] == 100,
                java.util.Arrays.toString(MachineBlockEntity.RENDING_LIMITS));

        // --- 放一台基座 ---
        BlockPos pos = new BlockPos(8, 100, 8);
        BlockState state = ACBlocks.RENDING_PEDESTAL.get().defaultBlockState();
        level.setBlockAndUpdate(pos, state);
        if (!(level.getBlockEntity(pos) instanceof MachineBlockEntity machine)) {
            check("block entity created", false, "null");
            log("===== checked=" + OK[0] + " diff=" + BAD[0] + " =====");
            return;
        }
        check("block entity created", machine.kind() == MachineKind.RENDING_PEDESTAL, machine.kind().name());
        check("max pe 5000", machine.getMaxEnergy() == 5000, "" + machine.getMaxEnergy());

        // --- 法杖抽能：Shadow 150 应在第 40 tick 被搬进基座 ---
        ItemStack staff = new ItemStack(ACItems.STAFF_OF_RENDING.get());
        ItemStaffOfRending staffItem = (ItemStaffOfRending) staff.getItem();
        staffItem.setEnergy(staff, "Shadow", 150);
        machine.items().setStackInSlot(1, staff);
        machine.setEnergy(5000.0F);
        for (int i = 0; i < 40; ++i) {
            MachineBlockEntity.serverTick(level, pos, state, machine);
        }
        check("staff drained", staffItem.getEnergy(machine.items().getStackInSlot(1), "Shadow") == 0,
                "" + staffItem.getEnergy(machine.items().getStackInSlot(1), "Shadow"));
        check("shadow stored 150", machine.data.get(8) == 150, "" + machine.data.get(8));

        // --- 再补 60 阴影能量 → 越过 200 上限，产出一颗暗影宝石到槽 2 ---
        staff = machine.items().getStackInSlot(1);
        staffItem.setEnergy(staff, "Shadow", 60);
        machine.items().setStackInSlot(1, staff);
        machine.setEnergy(5000.0F);
        for (int i = 0; i < 40; ++i) {
            MachineBlockEntity.serverTick(level, pos, state, machine);
        }
        check("shadow overflow kept 10", machine.data.get(8) == 10, "" + machine.data.get(8));
        check("shadow gem produced", machine.items().getStackInSlot(2).is(ACItems.SHADOW_GEM.get()),
                machine.items().getStackInSlot(2).toString());

        // --- 槽 0 充 PE：20/t ---
        ItemStack gem = new ItemStack(ACItems.SHADOW_GEM.get());
        machine.items().setStackInSlot(0, gem);
        machine.setEnergy(100.0F);
        float peBefore = machine.getContainedEnergy();
        MachineBlockEntity.serverTick(level, pos, state, machine);
        check("slot0 charged", machine.getContainedEnergy() <= peBefore - 20.0F + 0.01F,
                "" + machine.getContainedEnergy());

        // --- 扫场：阴影生物应被撕裂，法杖吸取量的能量进 0 类 ---
        // ServerStartedEvent 阶段新 spawn 的实体还没进 AABB 查询，所以 spawn 与断言都挪到 ServerTickEvent。
        machine.items().setStackInSlot(0, ItemStack.EMPTY);
        PENDING = new Pending((net.minecraft.server.level.ServerLevel) level, pos, state, machine);
    }

    /** 等到服务器第 6 tick 再 spawn 阴影生物并做扫场断言。 */
    private static final class Pending {
        final net.minecraft.server.level.ServerLevel level;
        final BlockPos pos;
        final BlockState state;
        final MachineBlockEntity machine;
        Mob shadow;
        int ticks;

        Pending(net.minecraft.server.level.ServerLevel level, BlockPos pos, BlockState state,
                MachineBlockEntity machine) {
            this.level = level;
            this.pos = pos;
            this.state = state;
            this.machine = machine;
        }
    }

    private static Pending PENDING;

    @SubscribeEvent
    public static void onServerTick(net.neoforged.neoforge.event.tick.ServerTickEvent.Post event) {
        Pending pending = PENDING;
        if (pending == null) {
            return;
        }
        ++pending.ticks;
        if (pending.ticks == 1) {
            // 阴影生物是亡灵：主世界正午会被晒死，先拨到午夜。
            pending.level.setDayTime(18000L);
            pending.shadow = ACEntities.SHADOW_CREATURE.get().create(pending.level);
            if (pending.shadow == null) {
                PENDING = null;
                finish();
                return;
            }
            pending.shadow.moveTo(pending.pos.getX() + 3.5D, pending.pos.getY(), pending.pos.getZ() + 3.5D, 0.0F, 0.0F);
            boolean added = pending.level.addFreshEntity(pending.shadow);
            int instant = pending.level.getEntitiesOfClass(net.minecraft.world.entity.LivingEntity.class,
                    new net.minecraft.world.phys.AABB(pending.pos).inflate(15.0D, 3.0D, 15.0D)).size();
            log("[DIAG] spawned=" + added + " removed=" + pending.shadow.isRemoved()
                    + " sameLevel=" + (pending.shadow.level() == pending.level)
                    + " instantNearby=" + instant + " id=" + pending.shadow.getId());
            return;
        }
        if (pending.ticks < 6) {
            return;
        }
        PENDING = null;
        Mob shadow = pending.shadow;
        MachineBlockEntity machine = pending.machine;
        BlockPos pos = pending.pos;
        BlockState state = pending.state;
        int nearby = pending.level.getEntitiesOfClass(net.minecraft.world.entity.LivingEntity.class,
                new net.minecraft.world.phys.AABB(pos).inflate(15.0D, 3.0D, 15.0D)).size();
        log("[DIAG] nearby=" + nearby + " alive=" + shadow.isAlive() + " hp=" + shadow.getHealth());
        float before = shadow.getHealth();
        machine.setEnergy(5000.0F);
        int energyBefore = machine.data.get(8);
        for (int i = 0; i < 40; ++i) {
            MachineBlockEntity.serverTick(pending.level, pos, state, machine);
        }
        log("[DIAG] energyBefore=" + energyBefore + " energyAfter=" + machine.data.get(8)
                + " hp=" + shadow.getHealth() + " pe=" + machine.getContainedEnergy());
        check("shadow mob hurt", shadow.getHealth() < before || !shadow.isAlive(),
                before + "->" + shadow.getHealth());
        check("shadow mob energy gained", machine.data.get(8) > energyBefore,
                energyBefore + "->" + machine.data.get(8));
        shadow.discard();
        finish();
    }

    private static void finish() {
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
        System.out.println("[T83] " + message);
    }
}
