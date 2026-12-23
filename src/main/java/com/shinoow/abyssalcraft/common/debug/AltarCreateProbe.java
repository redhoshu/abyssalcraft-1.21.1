package com.shinoow.abyssalcraft.common.debug;

import com.shinoow.abyssalcraft.AbyssalCraft;
import com.shinoow.abyssalcraft.api.ritual.NecronomiconRitual;
import com.shinoow.abyssalcraft.api.ritual.Offering;
import com.shinoow.abyssalcraft.api.ritual.RitualRegistry;
import com.shinoow.abyssalcraft.common.block.RitualAltarBlock;
import com.shinoow.abyssalcraft.common.blockentity.RitualPedestalBlockEntity;
import com.shinoow.abyssalcraft.common.ritual.RitualUtil;
import com.shinoow.abyssalcraft.common.structure.RitualAltarStructure;
import com.shinoow.abyssalcraft.registry.ACBlocks;
import com.shinoow.abyssalcraft.registry.ACItems;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * 「用死灵之书创建仪式祭坛」自检（{@code -Paltarprobe=true}）。
 *
 * <p>抽样两处：① 出生点上方空中摆「中心 + 八格」圆石，书右键中心 → 应变成祭坛 + 八基座；
 * ② 在区块边界上摆同一图案（基座跨到下一区块）→ 应拒绝成型，并由
 * {@code canConstruct} 返回 false 触发 {@code message.ritual.notsamechunk} 提示。</p>
 */
@EventBusSubscriber(modid = AbyssalCraft.MOD_ID, value = net.neoforged.api.distmarker.Dist.DEDICATED_SERVER)
public final class AltarCreateProbe {

    private static final boolean ENABLED = Boolean.getBoolean("abyssalcraft.altarprobe");

    private static int startedTick = -1;
    private static boolean done;
    private static ServerLevel level;
    private static FakePlayer fake;

    private AltarCreateProbe() {}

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
        fake = FakePlayerFactory.getMinecraft(level);
        ItemStack book = new ItemStack(ACItems.NECRONOMICON.get());
        fake.setItemInHand(InteractionHand.MAIN_HAND, book);

        BlockPos spawn = level.getSharedSpawnPos();
        // 取出生点所在区块的正中心，保证 ±3 的基座不会意外跨区块。
        BlockPos chunkCenter = new BlockPos(
                (spawn.getX() >> 4 << 4) + 8, spawn.getY() + 6, (spawn.getZ() >> 4 << 4) + 8);
        BlockPos center = clearPad(chunkCenter);
        boolean sameChunkOk = runCase(center, "同区块", true);

        // 区块边界：基座 +3 会跨进下一个区块
        int edgeX = (center.getX() >> 4 << 4) + 15;
        BlockPos crossing = clearPad(new BlockPos(edgeX, center.getY(), center.getZ()));
        boolean crossingOk = runCase(crossing, "跨区块", false);

        boolean sacrificeOk = runMissingSacrifice(spawn.offset(0, 6, -16));

        // 原作 8 种材质：每种都搭一套祭坛 + 8 基座，验证方块实体与成型判定都跟着走
        boolean variantsOk = runMaterialVariants(center);

        boolean pass = sameChunkOk && crossingOk && sacrificeOk && variantsOk;
        AbyssalCraft.LOGGER.info("[ALTARCREATE] 结论={} 同区块成型={} 跨区块被拒={} 缺祭品提示={} 八材质={}",
                pass ? "PASS" : "FAIL", sameChunkOk, crossingOk, sacrificeOk, variantsOk);
        server.halt(false);
    }

    /** 8 种材质各搭一套：祭坛方块实体、8 个基座方块实体、成型判定必须全部成立。 */
    private static boolean runMaterialVariants(BlockPos anchor) {
        java.util.List<net.neoforged.neoforge.registries.DeferredBlock<com.shinoow.abyssalcraft.common.block.RitualAltarBlock>> altars =
                ACBlocks.RITUAL_ALTARS;
        java.util.List<net.neoforged.neoforge.registries.DeferredBlock<com.shinoow.abyssalcraft.common.block.RitualPedestalBlock>> pedestals =
                ACBlocks.RITUAL_PEDESTALS;
        boolean allOk = true;
        for (int i = 0; i < altars.size(); i++) {
            BlockPos c = clearPad(new BlockPos(
                    anchor.getX() + 40 + (i % 2) * 12, anchor.getY(), anchor.getZ() + (i / 2) * 12));
            level.setBlockAndUpdate(c, altars.get(i).get().defaultBlockState());
            boolean altarBe = level.getBlockEntity(c)
                    instanceof com.shinoow.abyssalcraft.common.blockentity.RitualAltarBlockEntity;
            int pedestalCount = 0;
            for (BlockPos off : RitualUtil.PEDESTAL_OFFSETS) {
                BlockPos pp = c.offset(off);
                level.setBlockAndUpdate(pp, pedestals.get(i).get().defaultBlockState());
                if (level.getBlockEntity(pp) instanceof RitualPedestalBlockEntity) {
                    pedestalCount++;
                }
            }
            boolean formed = level.getBlockState(c).getBlock() instanceof RitualAltarBlock;
            boolean ok = altarBe && pedestalCount == 8 && formed;
            allOk &= ok;
            AbyssalCraft.LOGGER.info("[ALTARCREATE] 材质 {} 祭坛实体={} 基座实体={}/8 成型={} => {}",
                    altars.get(i).get().getDescriptionId(), altarBe, pedestalCount, formed, ok ? "OK" : "BAD");
        }
        return allOk;
    }

    /** 清出一块 9×9×3 的空地（避免基座 3×3 判定被地形挡掉），返回中心。 */
    private static BlockPos clearPad(BlockPos center) {
        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -4; dz <= 4; dz++) {
                for (int dy = -1; dy <= 2; dy++) {
                    BlockPos pos = center.offset(dx, dy, dz);
                    if (!level.getBlockState(pos).isAir()) {
                        level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
                    }
                }
            }
        }
        return center;
    }

    /** 摆图案 → 书右键 → 校验结果是否是「祭坛 + 八基座」。 */
    private static boolean runCase(BlockPos center, String label, boolean expectForm) {
        for (BlockPos offset : RitualUtil.PEDESTAL_OFFSETS) {
            level.setBlockAndUpdate(center.offset(offset), Blocks.COBBLESTONE.defaultBlockState());
        }
        level.setBlockAndUpdate(center, Blocks.COBBLESTONE.defaultBlockState());

        boolean preCheck = RitualAltarStructure.tierOf(
                level.getBlockState(center).getBlock()) == 0;
        InteractionResult result = fake.getMainHandItem().getItem().useOn(new UseOnContext(
                level, fake, InteractionHand.MAIN_HAND, fake.getMainHandItem(),
                new BlockHitResult(Vec3.atCenterOf(center), Direction.UP, center, false)));

        BlockState centerState = level.getBlockState(center);
        boolean formed = centerState.getBlock() instanceof com.shinoow.abyssalcraft.common.block.RitualAltarBlock;
        int pedestals = 0;
        for (BlockPos offset : RitualUtil.PEDESTAL_OFFSETS) {
            if (level.getBlockState(center.offset(offset)).getBlock() instanceof com.shinoow.abyssalcraft.common.block.RitualPedestalBlock) {
                pedestals++;
            }
        }
        boolean ok = expectForm ? formed && pedestals == 8 : !formed;
        AbyssalCraft.LOGGER.info(
                "[ALTARCREATE] {} 中心={} 材料档位可识别={} 右键结果={} 成型={} 基座数={} 期望成型={} => {}",
                label, center, preCheck, result, formed, pedestals, expectForm, ok ? "OK" : "BAD");
        return ok;
    }

    /**
     * 「只差祭品」提示：找一个主世界、书等级 0、需要祭品的仪式，把供品摆满基座、祭坛留空，
     * 再用书右键祭坛 —— 期望走 {@code message.ritual.missingsacrifice} 分支而不是「没有匹配的仪式」。
     */
    private static boolean runMissingSacrifice(BlockPos rawCenter) {
        ResourceLocation overworld = Level.OVERWORLD.location();
        NecronomiconRitual chosen = null;
        for (NecronomiconRitual ritual : RitualRegistry.instance().getAll()) {
            ResourceLocation dimension = ritual.getDimension();
            if (ritual.getBookType() != 0 || !ritual.needsSacrifice()) {
                continue;
            }
            // getDimension() 为 null 表示「任意维度」。
            if (dimension != null && !dimension.equals(overworld)) {
                continue;
            }
            if (ritual.getResearchItem() != null) {
                continue;
            }
            boolean allOfferingsResolvable = true;
            for (Offering offering : ritual.getOfferings()) {
                if (!offering.isEmpty() && offering.stacks().isEmpty()) {
                    allOfferingsResolvable = false;
                    break;
                }
            }
            if (allOfferingsResolvable) {
                chosen = ritual;
                break;
            }
        }
        if (chosen == null) {
            AbyssalCraft.LOGGER.info("[ALTARCREATE] 缺祭品用例跳过：没找到可摆的主世界书 0 仪式");
            return false;
        }

        BlockPos center = clearPad(rawCenter);
        level.setBlockAndUpdate(center, ACBlocks.RITUAL_ALTAR.get().defaultBlockState());
        List<Offering> offerings = chosen.getOfferings();
        for (int i = 0; i < RitualUtil.PEDESTAL_OFFSETS.size(); i++) {
            BlockPos pedestalPos = center.offset(RitualUtil.PEDESTAL_OFFSETS.get(i));
            level.setBlockAndUpdate(pedestalPos, ACBlocks.RITUAL_PEDESTAL.get().defaultBlockState());
            if (i < offerings.size() && !offerings.get(i).isEmpty()
                    && level.getBlockEntity(pedestalPos) instanceof RitualPedestalBlockEntity pedestal) {
                pedestal.setStored(offerings.get(i).stacks().getFirst());
            }
        }

        int before = RitualAltarBlock.missingSacrificeHints;
        ItemStack book = fake.getMainHandItem();
        level.getBlockState(center).useItemOn(book, level, fake, InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(center), Direction.UP, center, false));
        boolean hinted = RitualAltarBlock.missingSacrificeHints > before;
        AbyssalCraft.LOGGER.info("[ALTARCREATE] 缺祭品 仪式={} 祭坛={} 提示触发={} => {}",
                chosen.getId(), center, hinted, hinted ? "OK" : "BAD");
        return hinted;
    }
}
