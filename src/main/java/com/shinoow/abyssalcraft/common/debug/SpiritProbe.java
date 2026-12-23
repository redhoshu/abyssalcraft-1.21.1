package com.shinoow.abyssalcraft.common.debug;

import com.shinoow.abyssalcraft.AbyssalCraft;
import com.shinoow.abyssalcraft.common.blockentity.SpiritAltarBlockEntity;
import com.shinoow.abyssalcraft.common.item.ItemSpiritTablet;
import com.shinoow.abyssalcraft.common.transfer.TransferConfig;
import com.shinoow.abyssalcraft.common.transfer.TransferData;
import com.shinoow.abyssalcraft.registry.ACBlocks;
import com.shinoow.abyssalcraft.registry.ACItems;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * 灵魂物品传输系统自检（{@code -Pspiritprobe=true}）。
 *
 * <p>布场：源箱子（装 32 个泥土）→ 灵魂祭坛 → 终点箱子。然后用灵魂石板按原作流程
 * 走一遍「模式 0 记路径 → 模式 1 应用 → 祭坛开传输 → 等物品到货 → 模式 2 清除」。</p>
 */
@EventBusSubscriber(modid = AbyssalCraft.MOD_ID, value = net.neoforged.api.distmarker.Dist.DEDICATED_SERVER)
public final class SpiritProbe {

    private static final boolean ENABLED = Boolean.getBoolean("abyssalcraft.spiritprobe");

    private static int startedTick = -1;
    private static boolean setup;
    private static boolean reported;
    private static ServerLevel level;
    private static FakePlayer fake;
    private static BlockPos srcPos;
    private static BlockPos dstPos;
    private static BlockPos altarPos;
    private static int srcBefore;

    private SpiritProbe() {}

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        if (ENABLED) {
            startedTick = event.getServer().getTickCount();
        }
    }

    @SubscribeEvent
    public static void onTick(ServerTickEvent.Post event) {
        if (!ENABLED || startedTick < 0) {
            return;
        }
        MinecraftServer server = event.getServer();
        int t = server.getTickCount() - startedTick;
        level = server.overworld();
        if (t < 60) {
            return;
        }
        if (!setup) {
            setup = true;
            build();
            return;
        }
        if (!reported && t >= 400) {
            reported = true;
            verify(server);
        }
    }

    private static void build() {
        BlockPos base = level.getSharedSpawnPos();
        srcPos = base.offset(8, 0, -6);
        dstPos = base.offset(8, 0, 2);
        altarPos = base.offset(8, 0, -2);
        level.setBlockAndUpdate(srcPos, Blocks.CHEST.defaultBlockState());
        level.setBlockAndUpdate(dstPos, Blocks.CHEST.defaultBlockState());
        level.setBlockAndUpdate(altarPos, ACBlocks.SPIRIT_ALTAR.get().defaultBlockState());
        if (level.getBlockEntity(srcPos) instanceof Container container) {
            container.setItem(0, new ItemStack(Items.DIRT, 32));
        }
        srcBefore = count(level, srcPos);
        AbyssalCraft.LOGGER.info("[SPIRIT] 布场 源={} 祭坛={} 终点={} 源箱子泥土={}", srcPos, altarPos, dstPos, srcBefore);

        fake = FakePlayerFactory.getMinecraft(level);
        fake.moveTo(altarPos.getX() + 0.5D, altarPos.getY() + 1.0D, altarPos.getZ() + 0.5D, 0.0F, 0.0F);
        ItemStack tablet = new ItemStack(ACItems.SPIRIT_TABLET.get());
        fake.setItemInHand(InteractionHand.MAIN_HAND, tablet);

        // 模式 0：先记源箱子（有物品栏 → 记录自身 + 点击面），再记终点箱子
        useTabletOn(srcPos, Direction.UP);
        useTabletOn(dstPos, Direction.UP);
        List<BlockPos> path = pathOf(tablet);
        AbyssalCraft.LOGGER.info("[SPIRIT] 路径点数={} 内容={}", path.size(), path);

        // 模式 1：右键起点方块应用线路
        ItemSpiritTablet.cycleMode(tablet);
        AbyssalCraft.LOGGER.info("[SPIRIT] 当前模式={}", ItemSpiritTablet.mode(tablet));
        useTabletOn(srcPos, Direction.UP);
        TransferData data = TransferData.get(level.getServer());
        TransferData.Holder holder = data.holder(level.dimension(), srcPos, false);
        AbyssalCraft.LOGGER.info("[SPIRIT] 配置数={}", holder == null ? 0 : holder.configs.size());

        // 灵魂石板右键灵魂祭坛：模式 1 = 打开传输
        if (level.getBlockEntity(altarPos) instanceof SpiritAltarBlockEntity altar) {
            altar.spiritTabletToggle(fake, 1);
            AbyssalCraft.LOGGER.info("[SPIRIT] 祭坛已开启 enabled={}", altar.isEnabled());
        }
    }

    private static void useTabletOn(BlockPos pos, Direction face) {
        ItemStack tablet = fake.getMainHandItem();
        InteractionResult result = tablet.getItem().useOn(new UseOnContext(level, fake, InteractionHand.MAIN_HAND, tablet,
                new BlockHitResult(Vec3.atCenterOf(pos).add(0.0D, 0.5D, 0.0D), face, pos, false)));
        AbyssalCraft.LOGGER.info("[SPIRIT] 石板右键 {} 面={} 结果={}", pos, face, result);
    }

    private static List<BlockPos> pathOf(ItemStack tablet) {
        var nbt = tablet.get(net.minecraft.core.component.DataComponents.CUSTOM_DATA);
        java.util.List<BlockPos> route = new java.util.ArrayList<>();
        if (nbt == null) {
            return route;
        }
        var tag = nbt.copyTag();
        var list = tag.getList("Path", net.minecraft.nbt.Tag.TAG_LONG);
        for (int i = 0; i < list.size(); ++i) {
            route.add(BlockPos.of(((net.minecraft.nbt.LongTag) list.get(i)).getAsLong()));
        }
        return route;
    }

    private static int count(ServerLevel level, BlockPos pos) {
        if (level.getBlockEntity(pos) instanceof Container container) {
            int total = 0;
            for (int slot = 0; slot < container.getContainerSize(); ++slot) {
                ItemStack stack = container.getItem(slot);
                if (stack.is(Items.DIRT)) {
                    total += stack.getCount();
                }
            }
            return total;
        }
        return -1;
    }

    private static void verify(MinecraftServer server) {
        int srcNow = count(level, srcPos);
        int dstNow = count(level, dstPos);
        TransferData data = TransferData.get(server);
        AbyssalCraft.LOGGER.info("[SPIRIT] 到货检查 源箱子={}（原 {}） 终点箱子={} 在途={}",
                srcNow, srcBefore, dstNow, data.inFlight());
        boolean moved = dstNow > 0 && srcNow < srcBefore;
        // 模式 2：清除线路
        ItemStack tablet = fake.getMainHandItem();
        ItemSpiritTablet.cycleMode(tablet);
        AbyssalCraft.LOGGER.info("[SPIRIT] 当前模式={}", ItemSpiritTablet.mode(tablet));
        useTabletOn(srcPos, Direction.UP);
        TransferData.Holder holder = data.holder(level.dimension(), srcPos, false);
        boolean cleared = holder == null || holder.configs.isEmpty();
        AbyssalCraft.LOGGER.info("[SPIRIT] 清除后配置数={}", holder == null ? 0 : holder.configs.size());
        AbyssalCraft.LOGGER.info("[SPIRIT] 结论={} 物品搬运={} 清除={}",
                moved && cleared ? "PASS" : "FAIL", moved, cleared);
        server.halt(false);
    }

    /** 供外部（命令/其它探针）复用的线路构造。 */
    public static TransferConfig route(BlockPos from, BlockPos to) {
        return new TransferConfig(List.of(from, to), Direction.UP, Direction.UP,
                List.of(ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY),
                false, false);
    }
}
