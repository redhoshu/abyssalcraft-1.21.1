package com.shinoow.abyssalcraft.common.blockentity;

import com.shinoow.abyssalcraft.registry.ACBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 装饰雕像的方块实体：不存任何数据，只为让 {@code DecorativeStatueRenderer} 拿到朝向并绘制 OBJ 几何。
 * <p>
 * 原作装饰雕像是个纯 {@code Block}（OBJ 模型由烘焙模型器处理），1.21 里 OBJ 走方块实体渲染器，
 * 所以这里挂一个空壳；它刻意不实现 {@code IEnergyManipulator} / {@code IStructureComponent}，
 * 保证装饰雕像不会参与能量之地、也不会产 PE。
 */
public class DecorativeStatueBlockEntity extends BlockEntity {

    public DecorativeStatueBlockEntity(BlockPos pos, BlockState state) {
        super(ACBlockEntities.DECORATIVE_STATUE.get(), pos, state);
    }
}
