package com.shinoow.abyssalcraft.client.debug;

import com.shinoow.abyssalcraft.AbyssalCraft;
import com.shinoow.abyssalcraft.common.blockentity.ItemDisplayHolder;
import com.shinoow.abyssalcraft.registry.ACBlocks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/**
 * 开发期供品渲染探针（{@code -Dabyssalcraft.displayprobe=true}）。
 * <p>
 * 目的：真机验证「仪式基座/祭坛放上供品后，客户端是否立刻看见悬浮物品」。
 * 走的是和玩家放置完全一样的路径——服务端 {@code setStored()}（内部 {@code sendBlockUpdated}），
 * 然后只读客户端方块实体：客户端能读到非空物品 = 同步链路通 = 渲染器有东西可画。
 */
@EventBusSubscriber(modid = AbyssalCraft.MOD_ID, value = Dist.CLIENT)
public final class DisplayProbe {

    private static final boolean ENABLED = Boolean.getBoolean("abyssalcraft.displayprobe");

    private static BlockPos pedestalPos;
    private static BlockPos altarPos;
    private static int ticks = -1;
    private static boolean done;

    private DisplayProbe() {}

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        if (!ENABLED || done) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null || mc.player.connection == null) {
            return;
        }
        ticks++;
        if (ticks == 30) {
            mc.options.hideGui = true;
            mc.player.connection.sendCommand("gamerule doDaylightCycle false");
            mc.player.connection.sendCommand("time set noon");
            mc.player.connection.sendCommand("weather clear");
            placeBlocks(mc);
        } else if (ticks == 70) {
            verify(mc);
        }
    }

    private static void placeBlocks(Minecraft mc) {
        MinecraftServer server = mc.getSingleplayerServer();
        if (server == null) {
            AbyssalCraft.LOGGER.warn("[DISPLAY] 没有内置服务端，探针跳过");
            done = true;
            mc.stop();
            return;
        }
        Vec3 eye = mc.player.getEyePosition();
        Vec3 look = mc.player.getLookAngle();
        Vec3 at = eye.add(look.scale(3.0D));
        pedestalPos = BlockPos.containing(at);
        // 基座右边两格放祭坛，两个一起入镜
        altarPos = pedestalPos.offset(2, 0, 2);
        BlockPos base = pedestalPos;

        server.execute(() -> {
            ServerLevel level = server.overworld();
            clear(level, base);
            clear(level, altarPos);
            level.setBlockAndUpdate(base, ACBlocks.RITUAL_PEDESTAL.get().defaultBlockState());
            level.setBlockAndUpdate(altarPos, ACBlocks.RITUAL_ALTAR.get().defaultBlockState());

            ItemStack stack = new ItemStack(BuiltInRegistries.ITEM
                    .get(ResourceLocation.parse("abyssalcraft:refined_coralium_ingot")));
            fill(level, base, stack);
            fill(level, altarPos, stack.copy());
            AbyssalCraft.LOGGER.info("[DISPLAY] 服务端已放置基座 {} 与祭坛 {}，供品={}", base, altarPos,
                    BuiltInRegistries.ITEM.getKey(stack.getItem()));
        });
    }

    private static void clear(ServerLevel level, BlockPos pos) {
        for (int dx = -1; dx <= 2; dx++) {
            for (int dy = 0; dy <= 2; dy++) {
                for (int dz = -1; dz <= 2; dz++) {
                    BlockPos p = pos.offset(dx, dy, dz);
                    if (!level.getBlockState(p).isAir()) {
                        level.setBlockAndUpdate(p, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState());
                    }
                }
            }
        }
    }

    private static void fill(ServerLevel level, BlockPos pos, ItemStack stack) {
        BlockEntity be = level.getBlockEntity(pos);
        if (be instanceof com.shinoow.abyssalcraft.common.blockentity.RitualPedestalBlockEntity pedestal) {
            pedestal.setStored(stack);
        } else if (be instanceof com.shinoow.abyssalcraft.common.blockentity.RitualAltarBlockEntity altar) {
            altar.setStored(stack);
        } else {
            AbyssalCraft.LOGGER.warn("[DISPLAY] {} 没有方块实体：{}", pos, be);
        }
    }

    private static void verify(Minecraft mc) {
        done = true;
        Level level = mc.level;
        report(mc, level, "基座", pedestalPos);
        report(mc, level, "祭坛", altarPos);
        Screenshot.grab(mc.gameDirectory, mc.getMainRenderTarget(),
                msg -> AbyssalCraft.LOGGER.info("[DISPLAY] screenshot -> {}", msg.getString()));
        new Thread(() -> {
            try {
                Thread.sleep(3000L);
            } catch (InterruptedException ignored) {
                Thread.currentThread().interrupt();
            }
            Minecraft.getInstance().execute(() -> Minecraft.getInstance().stop());
        }, "display-probe-exit").start();
    }

    private static void report(Minecraft mc, Level level, String label, BlockPos pos) {
        BlockEntity be = level.getBlockEntity(pos);
        if (!(be instanceof ItemDisplayHolder holder)) {
            AbyssalCraft.LOGGER.error("[DISPLAY] {} @{} 客户端方块实体异常：{}", label, pos, be);
            return;
        }
        ItemStack shown = holder.getDisplayedItem();
        boolean hasRenderer = mc.getBlockEntityRenderDispatcher().getRenderer(be) != null;
        AbyssalCraft.LOGGER.info("[DISPLAY] {} @{} 客户端读到 items={} ({}) 渲染器={}", label, pos,
                shown.isEmpty() ? "EMPTY" : shown.getItem() + " x" + shown.getCount(),
                shown.isEmpty() ? "❌ 同步失败" : "✅ 同步成功", hasRenderer ? "OK" : "MISSING");
    }
}
