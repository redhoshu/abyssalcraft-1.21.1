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
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 拱门能量之地（原作 {@code ArchwayStructure}）。
 * <p>
 * 造型：中央独石 + 上方雕像，四向 ±2 各立三格高的墙，第四层用楼梯收口、第五层用台阶盖顶。
 * 只要墙 / 楼梯 / 台阶的<b>种类</b>对得上即可，材质不限（原作 {@code instanceof BlockWall} 等）。
 */
public class ArchwayStructure implements IPlaceOfPower {

    private static final ResourceLocation ID =
            ResourceLocation.fromNamespaceAndPath("abyssalcraft", "archway");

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
        return type == AmplifierType.RANGE ? 1.0F : 0.0F;
    }

    @Override
    public boolean canConstruct(Level level, BlockPos pos, Player player) {
        if (!level.getBlockState(pos).is(ACBlocks.MONOLITHSTONE.get())) {
            return false;
        }
        if (!StatueBlock.isStatue(level.getBlockState(pos.above()))) {
            return false;
        }
        return matchesFrame(level, pos, false);
    }

    @Override
    public boolean validate(Level level, BlockPos pos) {
        boolean valid = level.getBlockState(pos).is(ACBlocks.MULTI_BLOCK.get())
                && StatueBlock.isStatue(level.getBlockState(pos.above()))
                && matchesFrame(level, pos, true);
        if (level.getBlockEntity(pos.above()) instanceof IStructureComponent component) {
            component.setInMultiblock(valid);
            component.setBasePosition(valid ? pos : null);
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
        if (level.getBlockEntity(pos.above()) instanceof IStructureComponent component) {
            component.setInMultiblock(true);
            component.setBasePosition(pos);
        }
    }

    /**
     * 框架判定：三层墙 + 第四层楼梯 + 第五层台阶。
     *
     * @param formed 复查时中心已经是 {@code multi_block}，不再重复检查中心材质
     */
    private boolean matchesFrame(Level level, BlockPos pos, boolean formed) {
        if (!formed && !level.getBlockState(pos).is(ACBlocks.MONOLITHSTONE.get())) {
            return false;
        }
        BlockPos[] ring = {
                pos.east(2), pos.west(2), pos.north(2), pos.south(2)};
        for (int i = 0; i < 3; i++) {
            boolean anyWall = false;
            for (BlockPos p : ring) {
                if (level.getBlockState(p.above(i)).getBlock() instanceof WallBlock) {
                    anyWall = true;
                    break;
                }
            }
            if (!anyWall) {
                return false;
            }
        }
        BlockPos[] top = {
                pos.above(3).north(2), pos.above(3).north(1), pos.above(3), pos.above(3).south(1),
                pos.above(3).south(2), pos.above(3).east(2), pos.above(3).east(1),
                pos.above(3).west(1), pos.above(3).west(2)};
        boolean anyStair = false;
        for (BlockPos p : top) {
            BlockState state = level.getBlockState(p);
            if (state.getBlock() instanceof StairBlock || state.getBlock() instanceof SlabBlock) {
                anyStair = true;
                break;
            }
        }
        if (!anyStair) {
            return false;
        }
        BlockPos[] cap = {
                pos.above(4).north(2), pos.above(4).north(1), pos.above(4), pos.above(4).south(1),
                pos.above(4).south(2), pos.above(4).east(2), pos.above(4).east(1),
                pos.above(4).west(1), pos.above(4).west(2)};
        for (BlockPos p : cap) {
            if (level.getBlockState(p).getBlock() instanceof SlabBlock) {
                return true;
            }
        }
        return false;
    }
}
