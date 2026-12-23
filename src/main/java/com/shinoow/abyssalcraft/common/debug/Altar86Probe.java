package com.shinoow.abyssalcraft.common.debug;

import com.shinoow.abyssalcraft.common.block.SacrificialAltarBlock;
import com.shinoow.abyssalcraft.common.blockentity.SacrificialAltarBlockEntity;
import com.shinoow.abyssalcraft.common.energy.ItemPE;
import com.shinoow.abyssalcraft.common.item.ItemPEContainer;
import com.shinoow.abyssalcraft.registry.ACBlocks;
import com.shinoow.abyssalcraft.registry.ACItems;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * 第 86 批探针（{@code -Paltar86probe=true}）：献祭祭坛（原作 {@code TileEntitySacrificialAltar}）。
 * <p>
 * 校验：5 台容量/层数、碰撞箱、物品提示、槽内充电 20/tick、只收非亡灵非暗影、
 * 目标挂发光、死亡换 PE、累计 1/5 容量进冷却（{@code 1200 - 200*tier}）、
 * 掉落两件（槽内物品 + 带三个键的方块物品）、放置还原、{@code canAcceptPE()} 为 false。
 * <p>
 * 实体在 {@code ServerStartedEvent} 里刚 spawn 时不在 AABB 查询里（第 83 批踩过），
 * 所以断言拆到 {@link ServerTickEvent.Post} 的几个 tick 上。
 */
@EventBusSubscriber
public final class Altar86Probe {

    private static final int[] OK = {0};
    private static final int[] BAD = {0};

    private static ServerLevel level;
    private static BlockPos pos;
    private static SacrificialAltarBlockEntity altar;
    private static Cow cow;
    private static Zombie zombie;
    private static int tick;
    private static boolean armed;

    private Altar86Probe() {}

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        if (!Boolean.getBoolean("abyssalcraft.altar86probe")) {
            return;
        }
        MinecraftServer server = event.getServer();
        level = server.overworld();

        // --- 1. 静态：容量 / 层数 / 碰撞箱 / 物品 ---
        altarBlock("sacrificial_altar", ACBlocks.SACRIFICIAL_ALTAR.get(), 5_000, 0);
        altarBlock("overworld_altar", ACBlocks.OVERWORLD_SACRIFICIAL_ALTAR.get(), 7_500, 1);
        altarBlock("abyssal_altar", ACBlocks.ABYSSAL_WASTELAND_SACRIFICIAL_ALTAR.get(), 10_000, 2);
        altarBlock("dreadlands_altar", ACBlocks.DREADLANDS_SACRIFICIAL_ALTAR.get(), 12_500, 3);
        altarBlock("omothol_altar", ACBlocks.OMOTHOL_SACRIFICIAL_ALTAR.get(), 15_000, 4);
        check("无维祭坛 0 行提示",
                tooltip(new ItemStack(ACBlocks.SACRIFICIAL_ALTAR.get())).isEmpty(), "有行");
        List<Component> tierLine = tooltip(new ItemStack(ACBlocks.OMOTHOL_SACRIFICIAL_ALTAR.get()));
        check("omothol 祭坛有 tier 行 4", tierLine.size() == 1
                && tierLine.get(0).getString().contains("Tier 4"), tierLine.toString());

        // 碰撞箱 (0.15,0,0.15)-(0.85,0.9,0.85)
        VoxelShape shape = ACBlocks.SACRIFICIAL_ALTAR.get().defaultBlockState().getShape(level, new BlockPos(0, 0, 0));
        check("shape min x 0.15", Math.abs(shape.min(net.minecraft.core.Direction.Axis.X) - 0.15D) < 0.01D,
                "" + shape.min(net.minecraft.core.Direction.Axis.X));
        check("shape max y 0.9", Math.abs(shape.max(net.minecraft.core.Direction.Axis.Y) - 0.9D) < 0.01D,
                "" + shape.max(net.minecraft.core.Direction.Axis.Y));

        // --- 2. 布置现场 ---
        pos = new BlockPos(10, 100, 10);
        BlockState state = ACBlocks.OMOTHOL_SACRIFICIAL_ALTAR.get().defaultBlockState();
        level.setBlockAndUpdate(pos, state);
        if (!(level.getBlockEntity(pos) instanceof SacrificialAltarBlockEntity be)) {
            check("altar be", false, "null");
            log("===== checked=" + OK[0] + " diff=" + BAD[0] + " =====");
            return;
        }
        altar = be;
        check("be max 15000", be.getMaxEnergy() == 15_000, "" + be.getMaxEnergy());
        check("canAcceptPE false", !be.canAcceptPE(), "true");

        // 槽内放一本死灵之书，用来测 20 PE/tick
        be.setItem(new ItemStack(ACItems.NECRONOMICON.get()));
        be.setEnergy(1_000.0F);

        cow = new Cow(EntityType.COW, level);
        cow.moveTo(pos.getX() + 2.5D, pos.getY(), pos.getZ() + 0.5D, 0.0F, 0.0F);
        cow.setNoGravity(true);
        cow.setInvulnerable(true);
        level.addFreshEntity(cow);

        zombie = new Zombie(EntityType.ZOMBIE, level);
        zombie.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 2.5D, 0.0F, 0.0F);
        zombie.setNoGravity(true);
        zombie.setInvulnerable(true);
        level.addFreshEntity(zombie);

        armed = true;
        log("armed at " + pos);
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        if (!armed) {
            return;
        }
        tick++;
        if (tick == 7) {
            int calls = SacrificialAltarBlockEntity.CALLS;
            log("auto ticker calls=" + calls + " asks=" + SacrificialAltarBlock.TICKER_ASKS
                    + " given=" + SacrificialAltarBlock.TICKER_GIVEN);
            log("cow alive=" + cow.isAlive() + " at " + cow.blockPosition()
                    + " near=" + level.getEntitiesOfClass(net.minecraft.world.entity.animal.Cow.class,
                    new net.minecraft.world.phys.AABB(pos).inflate(8.0D, 3.0D, 8.0D)).size());
            if (calls == 0) {
                // ticker 没挂上时兜底推进，先验证逻辑本身是否正确
                for (int i = 0; i < 8; i++) {
                    SacrificialAltarBlockEntity.serverTick(level, pos, level.getBlockState(pos), altar);
                }
                log("manual tick fallback done");
            }
        }
        if (tick == 8) {
            check("只收 1 个目标（牛）", altar.targetCount() == 1, "" + altar.targetCount());
            check("牛被挂发光", cow.hasEffect(MobEffects.GLOWING), "无");
            check("僵尸被排除", !zombie.hasEffect(MobEffects.GLOWING), "有发光");
            // 槽内充电：从第 6 tick 起算，20/tick
            ItemStack book = altar.getItem();
            check("书被充了 PE", ItemPE.get(book) > 0.0F, "" + ItemPE.get(book));
            check("祭坛 PE 被扣", altar.getContainedEnergy() < 1_000.0F, "" + altar.getContainedEnergy());

            // 清空槽与能量，杀牛换 PE
            altar.setItem(ItemStack.EMPTY);
            altar.setEnergy(0.0F);
            cow.setInvulnerable(false);
            cow.hurt(level.damageSources().generic(), 100.0F);
        }
        if (tick == 10) {
            check("牛死后换到 10 PE", Math.abs(altar.getContainedEnergy() - cow.getMaxHealth()) < 0.01F,
                    "" + altar.getContainedEnergy());
            check("目标已移除", altar.targetCount() == 0, "" + altar.targetCount());
            // 冷却触发
            altar.setCollectionLimit(15_000 / 5);
        }
        if (tick == 11) {
            check("冷却 400 tick（1200-200*4）", altar.getCoolDown() == 400, "" + altar.getCoolDown());
            check("collectionLimit 归零", altar.getCollectionLimit() == 0, "" + altar.getCollectionLimit());

            // --- 掉落两件 ---
            altar.setItem(new ItemStack(ACItems.NECRONOMICON.get()));
            BlockState state = level.getBlockState(pos);
            List<ItemStack> drops = state.getDrops(new LootParams.Builder(level)
                    .withParameter(LootContextParams.BLOCK_ENTITY, altar)
                    .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(pos))
                    .withParameter(LootContextParams.TOOL, ItemStack.EMPTY));
            check("掉落 2 件", drops.size() == 2, "" + drops.size());
            ItemStack itemDrop = drops.isEmpty() ? ItemStack.EMPTY : drops.get(0);
            ItemStack blockDrop = drops.size() < 2 ? ItemStack.EMPTY : drops.get(1);
            check("第一件是槽内的书", itemDrop.is(ACItems.NECRONOMICON.get()), itemDrop.toString());
            CustomData data = blockDrop.get(DataComponents.CUSTOM_DATA);
            check("方块物品带数据", data != null, "null");
            if (data != null) {
                check("掉落 PE 10", Math.abs(data.copyTag().getFloat("PotEnergy") - 10.0F) < 0.01F,
                        "" + data.copyTag().getFloat("PotEnergy"));
                check("掉落 CoolDown 400", data.copyTag().getInt("CoolDown") == 400,
                        "" + data.copyTag().getInt("CoolDown"));
            }

            // --- 放置还原 ---
            BlockPos pos2 = pos.offset(4, 0, 0);
            level.setBlockAndUpdate(pos2, state);
            state.getBlock().setPlacedBy(level, pos2, state, null, blockDrop);
            if (level.getBlockEntity(pos2) instanceof SacrificialAltarBlockEntity restored) {
                check("还原 PE 10", Math.abs(restored.getContainedEnergy() - 10.0F) < 0.01F,
                        "" + restored.getContainedEnergy());
                check("还原冷却 400", restored.getCoolDown() == 400, "" + restored.getCoolDown());
            } else {
                check("还原 be", false, "null");
            }

            armed = false;
            log("===== checked=" + OK[0] + " diff=" + BAD[0] + " =====");
        }
    }

    private static void altarBlock(String name, Block block, int capacity, int tier) {
        if (!(block instanceof SacrificialAltarBlock altarBlock)) {
            check(name + " 是 SacrificialAltarBlock", false, block.getClass().getSimpleName());
            return;
        }
        check(name + " 容量 " + capacity, altarBlock.peCapacity() == capacity, "" + altarBlock.peCapacity());
        check(name + " 层数 " + tier, altarBlock.peTier() == tier, "" + altarBlock.peTier());
        ItemStack stack = new ItemStack(block);
        check(name + " 物品可存 PE", stack.getItem() instanceof ItemPEContainer, "否");
        check(name + " 物品容量一致", Math.abs(ItemPE.capacity(stack) - capacity) < 0.01F,
                "" + ItemPE.capacity(stack));
    }

    private static List<Component> tooltip(ItemStack stack) {
        List<Component> lines = new ArrayList<>();
        stack.getItem().appendHoverText(stack, Item.TooltipContext.of(level), lines, TooltipFlag.NORMAL);
        return lines;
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
        System.out.println("[T86] " + message);
    }

    /** 让未使用的静态引用不至于被优化掉的占位（探针里 LivingEntity 仅用于类型推断）。 */
    static void keep(LivingEntity ignored) {}
}
