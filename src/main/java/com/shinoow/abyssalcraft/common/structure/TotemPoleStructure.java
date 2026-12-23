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

/**
 * 图腾柱能量之地（原作 {@code TotemPoleStructure}）。
 * <p>
 * 最底层一块独石，其上竖直叠三尊雕像（任意神像，原作只判断 {@code BlockStatue}）。
 * 成型后中心变 {@code multi_block}，三尊雕像全部登记为组件。
 */
public class TotemPoleStructure implements IPlaceOfPower {

    private static final ResourceLocation ID =
            ResourceLocation.fromNamespaceAndPath("abyssalcraft", "totempole");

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
        return type == AmplifierType.RANGE ? 3.0F : 0.0F;
    }

    @Override
    public boolean canConstruct(Level level, BlockPos pos, Player player) {
        if (!level.getBlockState(pos).is(ACBlocks.MONOLITHSTONE.get())) {
            return false;
        }
        for (int i = 1; i <= 3; i++) {
            if (!StatueBlock.isStatue(level.getBlockState(pos.above(i)))) {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean validate(Level level, BlockPos pos) {
        boolean valid = level.getBlockState(pos).is(ACBlocks.MULTI_BLOCK.get());
        if (valid) {
            for (int i = 1; i <= 3; i++) {
                if (!StatueBlock.isStatue(level.getBlockState(pos.above(i)))) {
                    valid = false;
                    break;
                }
            }
        }
        for (int i = 1; i <= 3; i++) {
            if (level.getBlockEntity(pos.above(i)) instanceof IStructureComponent component) {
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
        for (int i = 1; i <= 3; i++) {
            if (level.getBlockEntity(pos.above(i)) instanceof IStructureComponent component) {
                component.setInMultiblock(true);
                component.setBasePosition(pos);
            }
        }
    }
}
