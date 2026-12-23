package com.shinoow.abyssalcraft.common.block;

import net.minecraft.core.Direction;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 能量中继器的 6 向碰撞箱，逐条照抄原作 {@code BlockEnergyRelay#getBoundingBox}。
 * <p>
 * 原作里中继器不是整格方块：它是一个靠某一面立着的薄盒子，横向 0.1–0.9、纵向 0.1–0.9，
 * 只在朝向那一侧占 0.6 格厚。之前本仓没写 {@code getShape}，所以它是一整格实心立方体，
 * 走上去会被挡住、也贴不住墙。
 */
public final class PeRelayShapes {

    /** 按 {@link Direction#get3DDataValue()} 索引：DOWN=0, UP=1, NORTH=2, SOUTH=3, WEST=4, EAST=5。 */
    private static final VoxelShape[] BY_DIRECTION = new VoxelShape[6];

    static {
        // 原作：EAST (0.0,0.1,0.1)-(0.6,0.9,0.9) / WEST (0.4,0.1,0.1)-(1.0,0.9,0.9)
        //       SOUTH (0.1,0.1,0.0)-(0.9,0.9,0.6) / NORTH (0.1,0.1,0.4)-(0.9,0.9,1.0)
        //       UP (0.1,0.0,0.1)-(0.9,0.6,0.9) / DOWN (0.1,0.4,0.1)-(0.9,1.0,0.9)
        BY_DIRECTION[Direction.EAST.get3DDataValue()] = Shapes.box(0.0, 0.1, 0.1, 0.6, 0.9, 0.9);
        BY_DIRECTION[Direction.WEST.get3DDataValue()] = Shapes.box(0.4, 0.1, 0.1, 1.0, 0.9, 0.9);
        BY_DIRECTION[Direction.SOUTH.get3DDataValue()] = Shapes.box(0.1, 0.1, 0.0, 0.9, 0.9, 0.6);
        BY_DIRECTION[Direction.NORTH.get3DDataValue()] = Shapes.box(0.1, 0.1, 0.4, 0.9, 0.9, 1.0);
        BY_DIRECTION[Direction.UP.get3DDataValue()] = Shapes.box(0.1, 0.0, 0.1, 0.9, 0.6, 0.9);
        BY_DIRECTION[Direction.DOWN.get3DDataValue()] = Shapes.box(0.1, 0.4, 0.1, 0.9, 1.0, 0.9);
    }

    private PeRelayShapes() {}

    public static VoxelShape of(Direction facing) {
        if (facing == null) {
            return BY_DIRECTION[Direction.NORTH.get3DDataValue()];
        }
        return BY_DIRECTION[facing.get3DDataValue()];
    }
}
