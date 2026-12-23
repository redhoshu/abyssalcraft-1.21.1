package com.shinoow.abyssalcraft.common.disruptions;

import java.util.List;

import com.shinoow.abyssalcraft.api.energy.disruption.DisruptionEntry;
import com.shinoow.abyssalcraft.common.block.BlockShoggothOoze;
import com.shinoow.abyssalcraft.registry.ACBlocks;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 修格斯黏液（原作 {@code DisruptionOoze}）：以操纵器为中心 2..5 格的立方体里洒满修格斯黏液。
 * <p>
 * 判定照抄：中心 3×3×3 内以 1/2 概率落，其它位置以 1/3 概率落；
 * 只在“空气或可替换且非液体、且黏液能存活”的位置落；已经有机率的位置改为叠一层。
 */
public class DisruptionOoze extends DisruptionEntry {

    public DisruptionOoze() {
        super("ooze", null);
    }

    @Override
    public void disrupt(ServerLevel level, BlockPos pos, List<ServerPlayer> players) {
        int num = level.getRandom().nextInt(4) + 2;
        Block ooze = ACBlocks.SHOGGOTH_OOZE.get();
        BlockState oozeDefault = ooze.defaultBlockState();

        for (int i = -num; i < num + 1; i++) {
            for (int j = -num; j < num + 1; j++) {
                for (int k = -num; k < num + 1; k++) {
                    BlockPos target = pos.offset(i, j, k);
                    boolean center = i > -2 && i < 2 && j > -2 && j < 2 && k > -2 && k < 2;
                    if (!(center && level.getRandom().nextBoolean()) && level.getRandom().nextInt(3) != 0) {
                        continue;
                    }
                    BlockState state = level.getBlockState(target);
                    if (!(state.isAir() || state.canBeReplaced())) {
                        continue;
                    }
                    if (!oozeDefault.canSurvive(level, target)) {
                        continue;
                    }
                    if (!state.getFluidState().isEmpty()) {
                        continue;
                    }

                    if (state.getBlock() != ooze) {
                        level.setBlockAndUpdate(target,
                                oozeDefault.setValue(BlockShoggothOoze.LAYERS, 1 + level.getRandom().nextInt(5)));
                    } else {
                        int layers = state.getValue(BlockShoggothOoze.LAYERS);
                        if (layers < 8) {
                            level.setBlockAndUpdate(target, state.setValue(BlockShoggothOoze.LAYERS, layers + 1));
                        }
                    }
                }
            }
        }
    }
}
