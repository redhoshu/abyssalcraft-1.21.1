package com.shinoow.abyssalcraft.common.structure;

import com.shinoow.abyssalcraft.api.energy.AmplifierType;
import com.shinoow.abyssalcraft.api.energy.structure.IPlaceOfPower;
import com.shinoow.abyssalcraft.api.energy.structure.IStructureBase;
import com.shinoow.abyssalcraft.api.energy.structure.IStructureComponent;
import com.shinoow.abyssalcraft.api.knowledge.IResearchItem;
import com.shinoow.abyssalcraft.common.block.StatueBlock;
import com.shinoow.abyssalcraft.registry.ACBlocks;
import com.shinoow.abyssalcraft.registry.ACResearch;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 基础能量之地（原作 {@code BasicStructure}）。
 * <p>
 * 三层，自下而上：
 * <ol>
 *   <li>3×3 独石块</li>
 *   <li>十字五块独石块 + 四角独石柱</li>
 *   <li>中央独石块，四向各一尊雕像</li>
 * </ol>
 * 玩家手持死灵之书右键最上层中央的独石块即可成型，中央会变成 {@code multi_block}。
 */
public class BasicStructure implements IPlaceOfPower {

    private static final ResourceLocation ID =
            ResourceLocation.fromNamespaceAndPath("abyssalcraft", "basic");

    @Override
    public ResourceLocation getId() {
        return ID;
    }

    @Override
    public IResearchItem getResearchItem() {
        return ACResearch.DEFAULT;
    }

    @Override
    public float getAmplifier(AmplifierType type) {
        return type == AmplifierType.RANGE ? 2.0F : 0.0F;
    }

    @Override
    public boolean canConstruct(Level level, BlockPos pos, Player player) {
        return matches(level, pos, false);
    }

    @Override
    public boolean validate(Level level, BlockPos pos) {
        boolean valid = matches(level, pos, true);
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            if (level.getBlockEntity(pos.relative(direction)) instanceof IStructureComponent component) {
                component.setInMultiblock(valid);
                component.setBasePosition(valid ? pos : null);
            }
        }
        if (!valid && level.getBlockEntity(pos) instanceof IStructureBase base) {
            base.setMultiblock(null);
        }
        return valid;
    }

    @Override
    public void construct(ServerLevel level, BlockPos pos) {
        level.setBlockAndUpdate(pos, ACBlocks.MULTI_BLOCK.get().defaultBlockState());
        if (level.getBlockEntity(pos) instanceof IStructureBase base) {
            base.setMultiblock(this);
        }
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            if (level.getBlockEntity(pos.relative(direction)) instanceof IStructureComponent component) {
                component.setInMultiblock(true);
                component.setBasePosition(pos);
            }
        }
    }

    /**
     * 结构判定。
     *
     * @param formed 为 true 时要求中心已经是 {@code multi_block}（复查用），
     *               为 false 时要求中心还是独石块（成型前用）
     */
    private boolean matches(Level level, BlockPos pos, boolean formed) {
        BlockState center = level.getBlockState(pos);
        boolean centerOk = formed
                ? center.is(ACBlocks.MULTI_BLOCK.get())
                : isMonolithStone(center);
        if (!centerOk) {
            return false;
        }
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            if (!StatueBlock.isStatue(level.getBlockState(pos.relative(direction)))) {
                return false;
            }
        }

        BlockPos middle = pos.below();
        if (!isMonolithStone(level.getBlockState(middle))) {
            return false;
        }
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            if (!isMonolithStone(level.getBlockState(middle.relative(direction)))) {
                return false;
            }
        }
        for (BlockPos corner : new BlockPos[]{
                middle.offset(1, 0, 1), middle.offset(1, 0, -1),
                middle.offset(-1, 0, 1), middle.offset(-1, 0, -1)}) {
            if (!level.getBlockState(corner).is(ACBlocks.MONOLITH_PILLAR.get())) {
                return false;
            }
        }

        BlockPos bottom = middle.below();
        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                if (!isMonolithStone(level.getBlockState(bottom.offset(x, 0, z)))) {
                    return false;
                }
            }
        }
        return true;
    }

    private static boolean isMonolithStone(BlockState state) {
        return state.is(ACBlocks.MONOLITHSTONE.get());
    }
}
