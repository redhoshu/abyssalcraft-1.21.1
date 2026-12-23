package com.shinoow.abyssalcraft.common.structure;

import com.shinoow.abyssalcraft.api.energy.AmplifierType;
import com.shinoow.abyssalcraft.api.energy.structure.IPlaceOfPower;
import com.shinoow.abyssalcraft.api.knowledge.IResearchItem;
import com.shinoow.abyssalcraft.common.item.NecronomiconItem;
import com.shinoow.abyssalcraft.common.ritual.RitualUtil;
import com.shinoow.abyssalcraft.registry.ACBlocks;
import com.shinoow.abyssalcraft.registry.ACSounds;
import java.util.IdentityHashMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/**
 * 「创建仪式祭坛」（原作 {@code common/actions/CreateAltarAction} + {@code RitualUtil.canCreateAltar/createAltar}）。
 * <p>
 * 原作里祭坛不是直接合成物：玩家先用某一档石头摆出「中心 + 八个基座位」的图案，再用足够等级的死灵之书
 * 右键中心方块，中心变成祭坛、八格变成基座。材料档位决定所需书等级：
 * <ul>
 *   <li>0 档：圆石 / 暗石圆石</li>
 *   <li>1 档：深渊圆石 / 珊瑚圆石</li>
 *   <li>2 档：恐惧石圆石 / 极乐圆石</li>
 *   <li>3 档：埃萨修砖 / 暗埃萨修砖</li>
 * </ul>
 * 另外三个条件照搬原作：八个位置必须与中心同档、每个基座位周围的 3×3 不能有完整方块（斜角位会与正交位
 * 重叠，等价于保持整圈地面平坦）、全部方块必须位于同一区块（否则提示 {@code message.ritual.notsamechunk}）。
 * <p>
 * 已知偏差：原作按材料分 8 种外观不同的祭坛/基座方块，本移植只有一套 {@code ritual_altar}/{@code ritual_pedestal}，
 * 因此成型后外观统一，材料只影响摆放条件。
 */
public class RitualAltarStructure implements IPlaceOfPower {

    private static final ResourceLocation ID =
            ResourceLocation.fromNamespaceAndPath("abyssalcraft", "ritual_altar");

    /** 材料 → 所需书等级。用 IdentityHashMap 按方块实例比对，注册期后不会变化。 */
    private static final Map<Block, Integer> TIERS = new IdentityHashMap<>();

    static {
        // 由 init() 在方块注册完成后填充，见 {@link #bootstrap()}。
    }

    private static boolean bootstrapped;

    /** 方块注册完成后调用一次，建立材料档位表。 */
    public static void bootstrap() {
        if (bootstrapped) {
            return;
        }
        bootstrapped = true;
        put(Blocks.COBBLESTONE, 0);
        put(ACBlocks.DARKSTONE_COBBLESTONE.get(), 0);
        put(ACBlocks.ABYSSAL_COBBLESTONE.get(), 1);
        put(ACBlocks.CORALIUM_COBBLESTONE.get(), 1);
        put(ACBlocks.DREADSTONE_COBBLESTONE.get(), 2);
        put(ACBlocks.ELYSIAN_COBBLESTONE.get(), 2);
        put(ACBlocks.ETHAXIUM_BRICK.get(), 3);
        put(ACBlocks.DARK_ETHAXIUM_BRICK.get(), 3);
    }

    private static void put(Block block, int tier) {
        if (block != null) {
            TIERS.put(block, tier);
        }
    }

    /** 该方块作为祭坛材料时的档位；不是材料返回 -1。 */
    public static int tierOf(Block block) {
        Integer tier = TIERS.get(block);
        return tier == null ? -1 : tier;
    }

    @Override
    public ResourceLocation getId() {
        return ID;
    }

    @Override
    public IResearchItem getResearchItem() {
        // 原作这里不校验知识点，只看书等级与摆放。
        return null;
    }

    @Override
    public int getBookType() {
        // 材料档位才是真正的门槛，书等级在 canConstruct 里单独比对。
        return 0;
    }

    @Override
    public float getAmplifier(AmplifierType type) {
        return 0.0F;
    }

    @Override
    public boolean canConstruct(Level level, BlockPos pos, Player player) {
        int tier = tierOf(level.getBlockState(pos).getBlock());
        if (tier < 0) {
            return false;
        }
        if (heldBookType(player) < tier) {
            return false;
        }
        for (BlockPos offset : RitualUtil.PEDESTAL_OFFSETS) {
            BlockPos pedestalPos = pos.offset(offset);
            if (tierOf(level.getBlockState(pedestalPos).getBlock()) != tier) {
                return false;
            }
            // 基座周围 3×3 不能有完整方块（原作 isBlockFullCube 检查）。
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    if (dx == 0 && dz == 0) {
                        continue;
                    }
                    BlockPos neighbour = pedestalPos.offset(dx, 0, dz);
                    if (level.getBlockState(neighbour).isCollisionShapeFullBlock(level, neighbour)) {
                        return false;
                    }
                }
            }
        }
        if (!sameChunk(level, pos)) {
            if (player instanceof ServerPlayer serverPlayer) {
                serverPlayer.displayClientMessage(
                        Component.translatable("message.ritual.notsamechunk"), false);
            }
            return false;
        }
        return true;
    }

    @Override
    public void construct(ServerLevel level, BlockPos pos) {
        level.setBlockAndUpdate(pos, ACBlocks.RITUAL_ALTAR.get().defaultBlockState());
        for (BlockPos offset : RitualUtil.PEDESTAL_OFFSETS) {
            level.setBlockAndUpdate(pos.offset(offset), ACBlocks.RITUAL_PEDESTAL.get().defaultBlockState());
        }
        level.playSound(null, pos, ACSounds.REMNANT_SCREAM.get(), SoundSource.PLAYERS, 3.0F, 1.0F);
    }

    @Override
    public boolean validate(Level level, BlockPos pos) {
        return level.getBlockState(pos).getBlock() instanceof com.shinoow.abyssalcraft.common.block.RitualAltarBlock;
    }

    /** 主手或副手拿着的死灵之书等级；没拿书返回 -1。 */
    private static int heldBookType(Player player) {
        if (player == null) {
            return -1;
        }
        for (ItemStack stack : new ItemStack[]{
                player.getMainHandItem(), player.getOffhandItem()}) {
            if (stack.getItem() instanceof NecronomiconItem book) {
                return book.getBookType();
            }
        }
        return -1;
    }

    /** 中心与八个位置是否同区块（原作 RitualUtil.sameChunk）。 */
    private static boolean sameChunk(Level level, BlockPos pos) {
        int chunkX = pos.getX() >> 4;
        int chunkZ = pos.getZ() >> 4;
        for (BlockPos offset : RitualUtil.PEDESTAL_OFFSETS) {
            BlockPos pedestalPos = pos.offset(offset);
            if ((pedestalPos.getX() >> 4) != chunkX || (pedestalPos.getZ() >> 4) != chunkZ) {
                return false;
            }
        }
        return true;
    }
}
