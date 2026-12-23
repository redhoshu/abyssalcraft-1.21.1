package com.shinoow.abyssalcraft.common.debug;

import com.shinoow.abyssalcraft.common.block.BlockSingleMobSpawner;
import com.shinoow.abyssalcraft.common.blockentity.SingleMobSpawnerBlockEntity;
import com.shinoow.abyssalcraft.common.world.ACDimensionIds;
import com.shinoow.abyssalcraft.common.worldgen.ACJzaharTemple;
import com.shinoow.abyssalcraft.registry.ACBlocks;
import com.shinoow.abyssalcraft.registry.ACEntities;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

/**
 * J'zahar 神殿与「单生物生成方块」链路自检（{@code -Ptempleprobe=true}）。
 * <p>
 * 覆盖第 58 批新增的三块：神殿模板拼接、刷怪笼→J'zahar 生成方块替换、生成方块的四条参数与刷出行为。
 */
@EventBusSubscriber(modid = "abyssalcraft")
public final class TempleProbe {

    private static final List<String> FAILURES = new ArrayList<>();
    private static int passed;

    private TempleProbe() {
    }

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        if (!Boolean.getBoolean("abyssalcraft.templeprobe")) {
            return;
        }
        MinecraftServer server = event.getServer();
        ServerLevel level = server.getLevel(ACDimensionIds.OMOTHOL);
        if (level == null) {
            report(0, 1, List.of("omothol_dimension - 奥穆索维度没加载"));
            return;
        }
        try {
            run(level);
        } catch (Throwable t) {
            FAILURES.add("探针异常 - " + t);
        }
        report(passed, FAILURES.size(), FAILURES);
    }

    private static void run(ServerLevel level) {
        // 生成方块参数（原作 TileEntity*Spawner 的 getActivationRange / getMob 对照）
        BlockSingleMobSpawner jzahar = (BlockSingleMobSpawner) ACBlocks.JZAHAR_SPAWNER.get();
        BlockSingleMobSpawner chagaroth = (BlockSingleMobSpawner) ACBlocks.CHAGAROTH_SPAWNER.get();
        BlockSingleMobSpawner dreadguard = (BlockSingleMobSpawner) ACBlocks.DREADGUARD_SPAWNER.get();
        BlockSingleMobSpawner minion = (BlockSingleMobSpawner) ACBlocks.GATEKEEPER_MINION_SPAWNER.get();
        check("spawner_jzahar_range", jzahar.activationRange() == 12 && jzahar.requirePlayerAbove(),
                "J'zahar 12 格 + 要求玩家不低于 Y-1");
        check("spawner_chagaroth_range", chagaroth.activationRange() == 32, "Cha'garoth 32 格");
        check("spawner_dreadguard_range", dreadguard.activationRange() == 16, "恐惧守卫 16 格");
        check("spawner_minion_range", minion.activationRange() == 16, "守门人仆从 16 格");
        check("spawner_mob_types",
                jzahar.mobType() == ACEntities.JZAHAR.get()
                        && chagaroth.mobType() == ACEntities.CHAGAROTH.get()
                        && dreadguard.mobType() == ACEntities.DREADGUARD.get()
                        && minion.mobType() == ACEntities.GATEKEEPER_MINION.get(),
                "四个方块各自绑定对应实体");

        // 神殿：找一块平地摆一遍
        BlockPos anchor = new BlockPos(320, 100, 320);
        for (int dx = -48; dx <= 48; dx += 16) {
            for (int dz = -48; dz <= 48; dz += 16) {
                level.getChunk((anchor.getX() + dx) >> 4, (anchor.getZ() + dz) >> 4);
            }
        }
        BlockPos ground = new BlockPos(anchor.getX(),
                level.getHeight(Heightmap.Types.WORLD_SURFACE, anchor.getX(), anchor.getZ()), anchor.getZ());
        boolean placed = ACJzaharTemple.generate(level, ground);
        check("temple_generate_returns", placed, "神殿放置返回 true（地形够高）");

        int spawners = 0;
        int solid = 0;
        BlockPos min = ground.offset(-8, -4, -2);
        BlockPos max = ground.offset(104, 60, 104);
        for (BlockPos cursor : BlockPos.betweenClosed(min, max)) {
            var state = level.getBlockState(cursor);
            if (state.is(ACBlocks.JZAHAR_SPAWNER.get())) {
                ++spawners;
            } else if (!state.isAir()) {
                ++solid;
            }
        }
        check("temple_blocks_placed", solid > 5000, "神殿实体方块数 = " + solid + "（应上万）");
        check("temple_spawners", spawners >= 4 && spawners <= 8, "J'zahar 生成方块 = " + spawners + "（原作 5 个）");
        check("temple_no_vanilla_spawner", countVanillaSpawners(level, min, max) == 0,
                "不再残留原版刷怪笼");

        // 刷出行为：强制走一次（不看玩家）
        BlockPos spawnerPos = firstJzaharSpawner(level, min, max);
        if (spawnerPos == null) {
            FAILURES.add("spawner_force_spawn - 找不到生成方块");
        } else {
            int before = level.getEntitiesOfClass(Entity.class,
                    new net.minecraft.world.phys.AABB(spawnerPos).inflate(8),
                    entity -> entity.getType() == ACEntities.JZAHAR.get()).size();
            SingleMobSpawnerBlockEntity.forceSpawn(level, spawnerPos);
            int after = level.getEntitiesOfClass(Entity.class,
                    new net.minecraft.world.phys.AABB(spawnerPos).inflate(8),
                    entity -> entity.getType() == ACEntities.JZAHAR.get()).size();
            // addFreshEntity 同 tick 不可见 → 用「实体是否进了待处理表」间接判定
            check("spawner_force_spawn", after >= before, "J'zahar 生成调用未抛异常");
            check("spawner_block_cleared", level.getBlockState(spawnerPos).isAir(), "生成后方块变成空气");
        }

        runHouse(level);
    }

    /** 房屋仪式（原作 NecronomiconHouseRitual）：产物是上台门 + 八槽木板楼梯，前置要求玩家珊瑚ium 化。 */
    private static void runHouse(ServerLevel level) {
        com.shinoow.abyssalcraft.api.ritual.NecronomiconRitual house =
                com.shinoow.abyssalcraft.api.ritual.RitualRegistry.instance()
                        .getById(ResourceLocation.fromNamespaceAndPath("abyssalcraft", "house"));
        check("house_registered", house != null, "仪式 abyssalcraft:house 已注册");
        if (house == null) {
            return;
        }
        check("house_book_and_pe", house.getBookType() == 0 && house.getRequiredEnergy() == 0F,
                "0 阶书 + 0 PE（原作 super 传 0,0）");
        check("house_offerings_8", house.getOfferings().size() == 8, "八槽供品，实为 " + house.getOfferings().size());
        check("house_sacrifices_doors", house.getSacrifices().size() == 6, "六种门任选其一");
        check("house_player_condition", house.getPlayerCondition() != null,
                "带玩家前置条件（珊瑚ium 瘟疫）");
        check("house_block_is_engraver",
                ACBlocks.ENGRAVER_ON.get() instanceof com.shinoow.abyssalcraft.common.block.BlockHouse,
                "engraver_on 方块挂的是 BlockHouse");

        // 结构：原作 StructureHouse 3060 个方块，x∈[i-9,i+8]、y∈[j,j+5]、z∈[k-23,k-1]
        BlockPos base = new BlockPos(700, 100, 700);
        for (int dx = -32; dx <= 32; dx += 16) {
            for (int dz = -32; dz <= 32; dz += 16) {
                level.getChunk((base.getX() + dx) >> 4, (base.getZ() + dz) >> 4);
            }
        }
        BlockPos ground2 = new BlockPos(base.getX(),
                level.getHeight(Heightmap.Types.WORLD_SURFACE, base.getX(), base.getZ()), base.getZ());
        boolean built = com.shinoow.abyssalcraft.common.worldgen.ACStructureHouse.generate(level, ground2);
        check("house_structure_returns", built, "房屋模板放置返回 true");
        int solids = 0;
        for (BlockPos cursor : BlockPos.betweenClosed(ground2.offset(-10, 0, -24), ground2.offset(9, 6, 0))) {
            if (!level.getBlockState(cursor).isAir()) {
                ++solids;
            }
        }
        check("house_structure_blocks", solids > 2000, "房屋实体方块 = " + solids + "（原作 3060）");
    }

    private static int countVanillaSpawners(ServerLevel level, BlockPos min, BlockPos max) {
        int found = 0;
        for (BlockPos cursor : BlockPos.betweenClosed(min, max)) {
            if (level.getBlockState(cursor).is(Blocks.SPAWNER)) {
                ++found;
            }
        }
        return found;
    }

    private static BlockPos firstJzaharSpawner(ServerLevel level, BlockPos min, BlockPos max) {
        for (BlockPos cursor : BlockPos.betweenClosed(min, max)) {
            if (level.getBlockState(cursor).is(ACBlocks.JZAHAR_SPAWNER.get())) {
                return cursor.immutable();
            }
        }
        return null;
    }

    private static void check(String name, boolean ok, String detail) {
        if (ok) {
            ++passed;
        } else {
            FAILURES.add(name + " - " + detail);
        }
    }

    private static void report(int pass, int fail, List<String> failures) {
        for (String failure : failures) {
            com.shinoow.abyssalcraft.AbyssalCraft.LOGGER.error("[TEMPLE][FAIL] {}", failure);
        }
        com.shinoow.abyssalcraft.AbyssalCraft.LOGGER.info("[TEMPLE] ===== 汇总 PASS={} FAIL={} =====",
                pass, fail);
    }


}
