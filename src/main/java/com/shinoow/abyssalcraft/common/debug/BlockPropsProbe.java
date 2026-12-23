package com.shinoow.abyssalcraft.common.debug;

import com.shinoow.abyssalcraft.AbyssalCraft;
import java.lang.reflect.Field;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

/**
 * 方块属性全表导出（{@code -Pblkstatprobe=true}）。
 *
 * <p>遍历本模组注册的全部方块，打印「破坏耗时（硬度）/ 抗爆（explosionResistance）/ 发光等级」，
 * 用来和原作 1.12.2 {@code BlockHandler} 里逐个 {@code setHardness/setResistance/setLightLevel}
 * 显式写下的数值做人工比对。抗爆值 1.21 没有公开 getter，这里反射读
 * {@code BlockBehaviour#explosionResistance} 字段。</p>
 */
@EventBusSubscriber(modid = AbyssalCraft.MOD_ID, value = net.neoforged.api.distmarker.Dist.DEDICATED_SERVER)
public final class BlockPropsProbe {

    private static final boolean ENABLED = Boolean.getBoolean("abyssalcraft.blkstatprobe");
    private static boolean done;

    private BlockPropsProbe() {}

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        if (!ENABLED || done) {
            return;
        }
        done = true;
        run();
    }

    private static void run() {
        Field resist;
        try {
            resist = BlockBehaviour.class.getDeclaredField("explosionResistance");
            resist.setAccessible(true);
        } catch (ReflectiveOperationException e) {
            AbyssalCraft.LOGGER.error("[BLKSTAT] cannot read explosionResistance field：{}", e.toString());
            return;
        }

        int count = 0;
        for (Block block : BuiltInRegistries.BLOCK) {
            ResourceLocation id = BuiltInRegistries.BLOCK.getKey(block);
            if (!AbyssalCraft.MOD_ID.equals(id.getNamespace())) {
                continue;
            }
            float hardness = block.defaultDestroyTime();
            float resistance;
            try {
                resistance = resist.getFloat(block);
            } catch (IllegalAccessException e) {
                resistance = -1.0F;
            }
            int light = block.defaultBlockState().getLightEmission();
            count++;
            AbyssalCraft.LOGGER.info("[BLKSTAT] {} H={} R={} L={}",
                    id.getPath(), hardness, resistance, light);
        }
        AbyssalCraft.LOGGER.info("[BLKSTAT] ===== TOTAL {} blocks =====", count);
    }
}
