package com.shinoow.abyssalcraft.common.debug;

import com.shinoow.abyssalcraft.common.block.IdolOfFadingBlock;
import com.shinoow.abyssalcraft.common.blockentity.IdolOfFadingBlockEntity;
import com.shinoow.abyssalcraft.common.energy.ItemPE;
import com.shinoow.abyssalcraft.common.energy.PEItemCapacity;
import com.shinoow.abyssalcraft.api.entity.IShadowEntity;
import com.shinoow.abyssalcraft.registry.ACBlocks;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * 第 87 批探针（{@code -Pidol87probe=true}）：衰败神像（原作 {@code TileEntityIdolOfFading}）。
 * <p>
 * 校验：容量 1000 / 光 8 / 碰撞箱 0.25-0.75 / 物品可存 PE / 看不见天时冷却递增 /
 * 看得见天不递增 / 能量不足不触发 / 满 200 tick 且有 100 PE 时召唤暗影并扣 25~100 PE /
 * 掉自身一件 / 放置读回 {@code PotEnergy}。
 */
@EventBusSubscriber
public final class Idol87Probe {

    private static final int[] OK = {0};
    private static final int[] BAD = {0};

    private static ServerLevel level;
    private static BlockPos pos;
    private static BlockPos openPos;
    private static IdolOfFadingBlockEntity idol;
    private static IdolOfFadingBlockEntity openIdol;
    private static int tick;
    private static int baselineShadows;
    private static float energyBeforeSummon;
    private static boolean armed;

    private Idol87Probe() {}

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        if (!Boolean.getBoolean("abyssalcraft.idol87probe")) {
            return;
        }
        MinecraftServer server = event.getServer();
        level = server.overworld();
        level.setDayTime(6000L);

        IdolOfFadingBlock block = (IdolOfFadingBlock) ACBlocks.IDOL_OF_FADING.get();

        // --- 1. 静态：方块参数 ---
        check("方块类型", block instanceof IdolOfFadingBlock, block.getClass().getSimpleName());
        check("容量 1000", block.peCapacity() == 1_000, "" + block.peCapacity());
        check("层数 0（原作不是 ITieredBlock）", block.peTier() == 0, "" + block.peTier());
        BlockState state = block.defaultBlockState();
        check("发光 8（原作 setLightLevel(0.5F)）", state.getLightEmission(level, BlockPos.ZERO) == 8,
                "" + state.getLightEmission(level, BlockPos.ZERO));
        VoxelShape shape = state.getShape(level, BlockPos.ZERO);
        check("碰撞箱宽 0.5", Math.abs(shape.max(net.minecraft.core.Direction.Axis.X)
                - shape.min(net.minecraft.core.Direction.Axis.X) - 0.5D) < 0.01D,
                shape.min(net.minecraft.core.Direction.Axis.X) + ".." + shape.max(net.minecraft.core.Direction.Axis.X));
        check("碰撞箱高 1.0", Math.abs(shape.max(net.minecraft.core.Direction.Axis.Y) - 1.0D) < 0.01D,
                "" + shape.max(net.minecraft.core.Direction.Axis.Y));

        // --- 2. 静态：物品 ---
        ItemStack stack = new ItemStack(block);
        check("物品可存 PE", stack.getItem() instanceof PEItemCapacity, stack.getItem().getClass().getSimpleName());
        check("物品容量 1000", Math.abs(ItemPE.capacity(stack) - 1_000.0F) < 0.01F, "" + ItemPE.capacity(stack));
        check("物品提示两行", tooltipLines(stack) >= 2, "" + tooltipLines(stack));

        // --- 3. 布置：y=30 地下，头顶两格空气、再往上石头 = 看不见天 ---
        pos = new BlockPos(40, 30, 40);
        level.setBlockAndUpdate(pos.below(), Blocks.STONE.defaultBlockState());
        for (int dy = 1; dy <= 2; dy++) {
            level.setBlockAndUpdate(pos.above(dy), Blocks.AIR.defaultBlockState());
        }
        for (int dy = 3; dy <= 10; dy++) {
            level.setBlockAndUpdate(pos.above(dy), Blocks.STONE.defaultBlockState());
        }
        level.setBlockAndUpdate(pos, block.defaultBlockState());
        check("头顶两格是空气", level.isEmptyBlock(pos.above()) && level.isEmptyBlock(pos.above(2)),
                level.getBlockState(pos.above()) + "/" + level.getBlockState(pos.above(2)));
        check("看不见天", !level.canSeeSky(pos.above()), "canSeeSky=" + level.canSeeSky(pos.above())
                + " 上方方块=" + level.getBlockState(pos.above())
                + " 高度=" + level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING,
                        pos.getX(), pos.getZ()));

        if (level.getBlockEntity(pos) instanceof IdolOfFadingBlockEntity be) {
            idol = be;
            check("容量问方块", be.getMaxEnergy() == 1_000, "" + be.getMaxEnergy());
            be.setEnergy(999.0F);
            be.setCooldown(197);
            IdolOfFadingBlockEntity.TEST_PLAYER_PRESENT = true;
        } else {
            BAD[0]++;
            log("[DIFF] 方块实体没建出来 pos=" + pos);
        }

        // --- 4. 布置对照：看得见天的同一台神像 ---
        openPos = new BlockPos(60, 120, 40);
        level.setBlockAndUpdate(openPos, block.defaultBlockState());
        if (level.getBlockEntity(openPos) instanceof IdolOfFadingBlockEntity be) {
            openIdol = be;
            be.setEnergy(0.0F);
            be.setCooldown(0);
        }
        check("对照组看得见天", level.canSeeSky(openPos.above()), "canSeeSky=" + level.canSeeSky(openPos.above()));

        // --- 5. 掉落：掉自身一件 ---
        LootParams.Builder params = new LootParams.Builder(level)
                .withParameter(LootContextParams.ORIGIN, net.minecraft.world.phys.Vec3.atCenterOf(pos))
                .withParameter(LootContextParams.TOOL, new ItemStack(net.minecraft.world.item.Items.NETHERITE_PICKAXE));
        List<ItemStack> drops = block.getDrops(block.defaultBlockState(), params);
        check("掉落一件", drops.size() == 1, "" + drops.size());
        check("掉的是自身", drops.size() == 1 && drops.get(0).is(block.asItem()), drops.isEmpty() ? "空" : "" + drops.get(0));
        check("掉落不带能量（原作不覆写 getDrops）",
                drops.size() == 1 && drops.get(0).get(DataComponents.CUSTOM_DATA) == null, "带 NBT");

        armed = true;
        log("armed at " + pos + " difficulty=" + level.getDifficulty()
                + " doMobSpawning=" + level.getGameRules().getBoolean(
                        net.minecraft.world.level.GameRules.RULE_DOMOBSPAWNING));
        if (idol != null) {
            log("idol valid=" + idol.isValidState() + " hash=" + System.identityHashCode(idol));
        }
        log("open valid=" + (openIdol == null ? "null" : "" + openIdol.isValidState())
                + " hash=" + System.identityHashCode(openIdol) + " same=" + (idol == openIdol));
    }

    @SubscribeEvent
    public static void onTick(ServerTickEvent.Post event) {
        if (!armed) {
            return;
        }
        tick++;
        if (tick == 1) {
            baselineShadows = level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class,
                    new net.minecraft.world.phys.AABB(pos).inflate(8), m -> m instanceof IShadowEntity).size();
            log("baseline shadows=" + baselineShadows);
        }
        if (tick == 2 && idol != null) {
            energyBeforeSummon = idol.getContainedEnergy();
            log("energy before summon=" + energyBeforeSummon + " cooldown=" + idol.getCooldown());
        }
        if (tick == 4 && idol != null) {
            // 冷却 197 起跳，第 3 tick 达到 200 → 触发一次
            int shadows = level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class,
                    new net.minecraft.world.phys.AABB(pos).inflate(8), m -> m instanceof IShadowEntity).size();
            check("召唤出一只暗影", shadows == baselineShadows + 1, "before=" + baselineShadows + " after=" + shadows);
            check("冷却归零", idol.getCooldown() <= 1, "" + idol.getCooldown());
            float spent = energyBeforeSummon - idol.getContainedEnergy();
            check("按品种扣 25/50/100 PE", spent == 25.0F || spent == 50.0F || spent == 100.0F, "" + spent);
            check("扣完仍有剩余", idol.getContainedEnergy() > 0.0F, "" + idol.getContainedEnergy());

            // 再看对照组：看得见天 → 冷却不涨
            if (openIdol != null) {
                check("看得见天时冷却不涨", openIdol.getCooldown() == 0, "" + openIdol.getCooldown());
            }

            // 能量不足：清空能量、重置冷却，再跑几 tick 不应召唤
            idol.setEnergy(99.0F);
            idol.setCooldown(197);
        }
        if (tick == 6 && idol != null) {
            check("能量 99 不触发", idol.getContainedEnergy() == 99.0F, "" + idol.getContainedEnergy());
            check("能量不足时冷却继续涨", idol.getCooldown() >= 199, "" + idol.getCooldown());

            // 放置读回 PotEnergy
            ItemStack loaded = new ItemStack(ACBlocks.IDOL_OF_FADING.get());
            CompoundTag tag = new CompoundTag();
            tag.putFloat("PotEnergy", 500.0F);
            loaded.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
            BlockPos fresh = new BlockPos(40, 100, 46);
            level.setBlockAndUpdate(fresh, ACBlocks.IDOL_OF_FADING.get().defaultBlockState());
            ACBlocks.IDOL_OF_FADING.get().setPlacedBy(level, fresh, level.getBlockState(fresh), null, loaded);
            if (level.getBlockEntity(fresh) instanceof IdolOfFadingBlockEntity placed) {
                check("放置读回 500 PE", placed.getContainedEnergy() == 500.0F, "" + placed.getContainedEnergy());
            } else {
                BAD[0]++;
                log("[DIFF] 放置后没有方块实体");
            }

            log("===== checked=" + (OK[0] + BAD[0]) + " diff=" + BAD[0] + " =====");
            armed = false;
        }
    }

    private static int tooltipLines(ItemStack stack) {
        List<net.minecraft.network.chat.Component> lines = new java.util.ArrayList<>();
        stack.getItem().appendHoverText(stack, net.minecraft.world.item.Item.TooltipContext.of(level), lines,
                net.minecraft.world.item.TooltipFlag.NORMAL);
        return lines.size();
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
        System.out.println("[T87] " + message);
    }
}
