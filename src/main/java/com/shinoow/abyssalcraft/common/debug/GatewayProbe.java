package com.shinoow.abyssalcraft.common.debug;

import com.shinoow.abyssalcraft.AbyssalCraft;
import com.shinoow.abyssalcraft.common.entity.misc.EntityPortal;
import com.shinoow.abyssalcraft.registry.ACBlocks;
import com.shinoow.abyssalcraft.registry.ACItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * 传送门安置器自检（{@code -Pgatewayprobe=true}）。
 *
 * <p>用例：① 拿钥匙右键锚点 → 锚点激活且出现传送门实体；② 再右键 → 锚点熄灭、传送门消失；
 * ③ 把钥匙目标改成当前维度再右键 → 不开门（原作 message.portalplacer.error.2）；
 * ④ 全程钥匙不被消耗。</p>
 */
@EventBusSubscriber(modid = AbyssalCraft.MOD_ID, value = net.neoforged.api.distmarker.Dist.DEDICATED_SERVER)
public final class GatewayProbe {

    private static final boolean ENABLED = Boolean.getBoolean("abyssalcraft.gatewayprobe");

    private static int startedTick = -1;
    private static boolean done;
    private static ServerLevel level;
    private static FakePlayer fake;
    private static BlockPos anchorPos;
    private static ItemStack key;

    private GatewayProbe() {}

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        if (ENABLED) {
            startedTick = event.getServer().getTickCount();
        }
    }

    @SubscribeEvent
    public static void onTick(ServerTickEvent.Post event) {
        if (!ENABLED || startedTick < 0 || done) {
            return;
        }
        MinecraftServer server = event.getServer();
        if (server.getTickCount() - startedTick < 60) {
            return;
        }
        done = true;
        level = server.overworld();
        BlockPos spawn = level.getSharedSpawnPos();
        anchorPos = new BlockPos((spawn.getX() >> 4 << 4) + 8, spawn.getY(), (spawn.getZ() >> 4 << 4) - 6);
        level.setBlockAndUpdate(anchorPos, ACBlocks.PORTAL_ANCHOR.get().defaultBlockState());
        // 清掉可能残留的门
        removePortals();

        fake = FakePlayerFactory.getMinecraft(level);
        fake.moveTo(anchorPos.getX() + 0.5D, anchorPos.getY() + 1.0D, anchorPos.getZ() + 2.0D, 0.0F, 0.0F);
        level.addFreshEntity(fake);
        key = new ItemStack(ACItems.SILVER_KEY.get());
        fake.setItemInHand(InteractionHand.MAIN_HAND, key);
        // 默认目标是主世界（原作 NBT=0），开门用例先显式指到深渊荒原
        com.shinoow.abyssalcraft.common.item.ItemGatewayKey.setTarget(key,
                net.minecraft.resources.ResourceKey.create(
                        net.minecraft.core.registries.Registries.DIMENSION,
                        net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("abyssalcraft", "abyssal_wasteland")));

        // 第 99 批：基础界门钥匙（keyType 0）无权开关锚点，只有银钥匙（keyType 3）可以，原作如此。
        ItemStack weak = new ItemStack(ACItems.GATEWAY_KEY.get());
        com.shinoow.abyssalcraft.common.item.ItemGatewayKey.setTarget(weak,
                net.minecraft.resources.ResourceKey.create(
                        net.minecraft.core.registries.Registries.DIMENSION,
                        net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("abyssalcraft", "abyssal_wasteland")));
        rightClickWith(weak);
        boolean weakRejected = !level.getBlockState(anchorPos).getValue(
                com.shinoow.abyssalcraft.common.block.PortalAnchorBlock.ACTIVE)
                && countPortals() == 0;
        fake.setItemInHand(InteractionHand.MAIN_HAND, key);

        int countBefore = key.getCount();
        boolean opened = rightClick();
        boolean activeAfterOpen = level.getBlockState(anchorPos).getValue(
                com.shinoow.abyssalcraft.common.block.PortalAnchorBlock.ACTIVE);
        int portalsAfterOpen = countPortals();

        boolean closed = rightClick();
        boolean activeAfterClose = level.getBlockState(anchorPos).getValue(
                com.shinoow.abyssalcraft.common.block.PortalAnchorBlock.ACTIVE);
        int portalsAfterClose = countPortals();

        // 目标设成当前维度 → 应拒绝
        CompoundTag tag = new CompoundTag();
        tag.putString("Dimension", level.dimension().location().toString());
        key.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        rightClick();
        boolean stayedClosed = !level.getBlockState(anchorPos).getValue(
                com.shinoow.abyssalcraft.common.block.PortalAnchorBlock.ACTIVE);

        boolean notConsumed = key.getCount() == countBefore;
        AbyssalCraft.LOGGER.info(
                "[GATEWAY] 开门 激活={} 门数={} | 关门 激活={} 门数={} | 同维度被拒={} | 钥匙未消耗={} | 基础钥匙被拒={}",
                activeAfterOpen, portalsAfterOpen, activeAfterClose, portalsAfterClose, stayedClosed, notConsumed,
                weakRejected);
        boolean ok = activeAfterOpen && portalsAfterOpen > 0 && !activeAfterClose && portalsAfterClose == 0
                && stayedClosed && notConsumed && weakRejected;
        AbyssalCraft.LOGGER.info("[GATEWAY] 结论={}", ok ? "PASS" : "FAIL");
        server.halt(false);
    }

    private static boolean rightClick() {
        return rightClickWith(key);
    }

    /** 用指定物品右键锚点（第 99 批加：要能换着钥匙试）。 */
    private static boolean rightClickWith(ItemStack held) {
        var state = level.getBlockState(anchorPos);
        fake.setItemInHand(InteractionHand.MAIN_HAND, held);
        var result = state.useItemOn(held, level, fake, InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(anchorPos), Direction.UP, anchorPos, false));
        AbyssalCraft.LOGGER.info("[GATEWAY] 右键 {} 结果={}", anchorPos, result);
        return result.consumesAction();
    }

    private static int countPortals() {
        return level.getEntitiesOfClass(EntityPortal.class, new AABB(anchorPos).inflate(4.0D)).size();
    }

    private static void removePortals() {
        for (EntityPortal portal : level.getEntitiesOfClass(EntityPortal.class, new AABB(anchorPos).inflate(4.0D))) {
            portal.discard();
        }
    }
}
