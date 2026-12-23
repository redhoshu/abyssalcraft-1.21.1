package com.shinoow.abyssalcraft.common.debug;

import com.shinoow.abyssalcraft.common.entity.misc.EntityPSDLTracker;
import com.shinoow.abyssalcraft.common.item.ItemPowerstoneTracker;
import com.shinoow.abyssalcraft.common.world.ACDimensionIds;
import com.shinoow.abyssalcraft.common.world.ACStrongholdExplored;
import com.shinoow.abyssalcraft.registry.ACBlocks;
import com.shinoow.abyssalcraft.registry.ACEntities;
import com.shinoow.abyssalcraft.registry.ACItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

/**
 * 第 41 批自检：恐惧之地蕴能石方块本体 + 蕴能石追踪器整条链路。
 */
@EventBusSubscriber(modid = "abyssalcraft")
public final class PsdlTrackerProbe {

    private static int pass;
    private static int fail;

    private PsdlTrackerProbe() {
    }

    private static void expect(String name, boolean ok, String detail) {
        if (ok) {
            pass++;
            System.out.println("[PASS] " + name + (detail.isEmpty() ? "" : " -> " + detail));
        } else {
            fail++;
            System.out.println("[FAIL] " + name + (detail.isEmpty() ? "" : " -> " + detail));
        }
    }

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        if (!Boolean.getBoolean("abyssalcraft.psdlprobe")) {
            return;
        }
        MinecraftServer server = event.getServer();
        System.out.println("[PSDL] ===== 第 41 批：蕴能石方块 + 追踪器链路 =====");

        // ---- 方块本体 ----
        Block block = ACBlocks.DREADLANDS_INFUSED_POWERSTONE.get();
        expect("block_is_blockpsdl", block instanceof com.shinoow.abyssalcraft.common.block.BlockPSDL,
                block.getClass().getSimpleName());
        BlockState state = block.defaultBlockState();
        VoxelShape shape = state.getShape(null, null);
        expect("block_shape_0.2_0.8", Math.abs(shape.min(net.minecraft.core.Direction.Axis.X) - 0.2D) < 1.0E-4
                        && Math.abs(shape.max(net.minecraft.core.Direction.Axis.X) - 0.8D) < 1.0E-4
                        && Math.abs(shape.max(net.minecraft.core.Direction.Axis.Y) - 1.0D) < 1.0E-4,
                "x=" + shape.min(net.minecraft.core.Direction.Axis.X) + "~" + shape.max(net.minecraft.core.Direction.Axis.X)
                        + " y=" + shape.max(net.minecraft.core.Direction.Axis.Y));
        expect("block_not_full_cube", !state.isCollisionShapeFullBlock(null, null), "");
        expect("block_hardness_50", Math.abs(state.getDestroySpeed(null, null) - 50.0F) < 1.0E-4,
                String.valueOf(state.getDestroySpeed(null, null)));
        expect("block_requires_tool", state.requiresCorrectToolForDrops(), "");

        // ---- 物品与实体 ----
        expect("item_is_tracker", ACItems.POWERSTONE_TRACKER.get() instanceof ItemPowerstoneTracker,
                ACItems.POWERSTONE_TRACKER.get().getClass().getSimpleName());
        expect("item_foil", ACItems.POWERSTONE_TRACKER.get().isFoil(
                new net.minecraft.world.item.ItemStack(ACItems.POWERSTONE_TRACKER.get())), "");

        ServerLevel wasteland = server.getLevel(ACDimensionIds.ABYSSAL_WASTELAND);
        if (wasteland == null) {
            expect("wasteland_dimension", false, "维度未加载");
            summary();
            server.halt(false);
            return;
        }
        expect("wasteland_dimension", true, wasteland.dimension().location().toString());

        // ---- 结构标签能找到深渊要塞 ----
        TagKey<Structure> tag = TagKey.create(Registries.STRUCTURE,
                ResourceLocation.fromNamespaceAndPath("abyssalcraft", "aby_strongholds"));
        var holderSet = wasteland.registryAccess().registryOrThrow(Registries.STRUCTURE).getTag(tag);
        expect("tag_by_strongholds", holderSet.isPresent() && holderSet.get().size() >= 1,
                holderSet.map(set -> "size=" + set.size()).orElse("absent"));

        // ---- 最近的未探索要塞 ----
        BlockPos origin = new BlockPos(0, 64, 0);
        BlockPos found = wasteland.findNearestMapStructure(tag, origin, 100, false);
        expect("find_nearest_stronghold", found != null, String.valueOf(found));

        // ---- 已探索记录：标记 + 持久化字段 + 重新读取 ----
        ACStrongholdExplored data = ACStrongholdExplored.get(wasteland);
        BlockPos sample = found != null ? found : new BlockPos(512, 64, 512);
        expect("explored_before_mark", !data.isExplored(sample), String.valueOf(sample));
        data.markExplored(sample);
        expect("explored_after_mark", data.isExplored(sample), "");
        var tag2 = data.save(new net.minecraft.nbt.CompoundTag(),
                wasteland.registryAccess());
        expect("explored_saved_longarray", tag2.getLongArray("Explored").length >= 1,
                "len=" + tag2.getLongArray("Explored").length);

        // ---- 追踪器实体行为 ----
        EntityPSDLTracker tracker = ACEntities.PSDL_TRACKER.get().create(wasteland);
        if (tracker == null) {
            expect("tracker_spawn", false, "create 返回 null");
            summary();
            server.halt(false);
            return;
        }
        tracker.moveTo(100.5D, 70.0D, 100.5D, 0.0F, 0.0F);
        expect("tracker_size_0.25", Math.abs(tracker.getBbWidth() - 0.25F) < 1.0E-4
                && Math.abs(tracker.getBbHeight() - 0.25F) < 1.0E-4,
                tracker.getBbWidth() + "x" + tracker.getBbHeight());

        tracker.moveTowards(new BlockPos(200, 64, 100));  // 100 格远 → 只取 12 格方向 + 抬高 8
        wasteland.addFreshEntity(tracker);
        double startX = tracker.getX();
        double startZ = tracker.getZ();
        double startY = tracker.getY();
        for (int i = 0; i < 20; i++) {
            tracker.tick();
        }
        double moved = Math.sqrt(Math.pow(tracker.getX() - startX, 2) + Math.pow(tracker.getZ() - startZ, 2));
        expect("tracker_flies_towards_target", moved > 0.5D && tracker.getX() > startX,
                "dx=" + (tracker.getX() - startX) + " dz=" + (tracker.getZ() - startZ));
        expect("tracker_no_gravity", tracker.getY() >= startY - 0.5D,
                "dy=" + (tracker.getY() - startY));

        for (int i = 0; i < 70; i++) {
            if (!tracker.isAlive()) {
                break;
            }
            tracker.tick();
        }
        expect("tracker_despawns_80ticks", !tracker.isAlive(), "alive=" + tracker.isAlive());

        // ---- 短距离目标直指（12 格内）----
        EntityPSDLTracker near = ACEntities.PSDL_TRACKER.get().create(wasteland);
        if (near != null) {
            near.moveTo(100.5D, 70.0D, 100.5D, 0.0F, 0.0F);
            near.moveTowards(new BlockPos(105, 70, 105));
            net.minecraft.nbt.CompoundTag saved = new net.minecraft.nbt.CompoundTag();
            near.saveWithoutId(saved);
            expect("tracker_target_in_12_direct",
                    Math.abs(saved.getDouble("TargetX") - 105.0D) < 1.0E-4
                            && Math.abs(saved.getDouble("TargetZ") - 105.0D) < 1.0E-4,
                    saved.getDouble("TargetX") + "," + saved.getDouble("TargetY") + "," + saved.getDouble("TargetZ"));
            near.discard();
        }

        summary();
        server.halt(false);
    }

    private static void summary() {
        System.out.println("[SUMMARY] PASS=" + pass + " FAIL=" + fail);
        System.out.println("[PSDL] ===== 结束 =====");
    }
}
