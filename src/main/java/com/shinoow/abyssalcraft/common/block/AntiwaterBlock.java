package com.shinoow.abyssalcraft.common.block;

import com.shinoow.abyssalcraft.api.entity.IAntiEntity;
import com.shinoow.abyssalcraft.config.ACConfig;
import com.shinoow.abyssalcraft.registry.ACBlocks;
import com.shinoow.abyssalcraft.registry.ACFluids;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.FluidState;

/**
 * 液态反物质方块（原作 {@code BlockAntiliquid}）。
 * <p>
 * 1:1 对照原作 {@code BlockAntiliquid:45-81}：
 * <ul>
 *   <li>{@code canDisplace}：能推开液态珊瑚、水、岩浆；</li>
 *   <li>{@code displaceIfPossible}：被推开的液态珊瑚固化珊瑚石、水变浮冰、岩浆变黑曜石；</li>
 *   <li>{@code onEntityCollision}：非反物质生物获得缓慢/失明/虚弱/饥饿/夜视各 400 tick，
 *       物品掉进去直接销毁（受 {@code antiItemDisintegration} 控制）。</li>
 * </ul>
 *
 * <p>原作在碰撞里额外挂了一支自定义的 {@code antimatter_potion}（200 tick）。这支药水属于
 * 尚未移植的反物质药水系统，本仓用"每 5 tick 4 点魔法伤害"作为它的等效解离伤害，
 * 等药水系统落地后改成挂药水即可。
 */
public class AntiwaterBlock extends LiquidBlock {

    public AntiwaterBlock(FlowingFluid fluid, Properties properties) {
        super(fluid, properties);
    }

    /** 接触判定抽成静态方法，便于探针直接驱动（{@code entityInside} 是 protected）。 */
    public static void applyContact(net.minecraft.world.level.Level level, Entity entity) {
        if (!level.isClientSide) {
            if (entity instanceof LivingEntity living && !(living instanceof IAntiEntity)) {
                living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 400));
                living.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 400));
                living.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 400));
                living.addEffect(new MobEffectInstance(MobEffects.HUNGER, 400));
                living.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 400));
                // 原作此处挂 antimatter_potion(200)：解离伤害由该药水本体负责
                if (!living.hasEffect(com.shinoow.abyssalcraft.registry.ACEffects.ANTIMATTER)) {
                    living.addEffect(new MobEffectInstance(com.shinoow.abyssalcraft.registry.ACEffects.ANTIMATTER, 200));
                }
            }
            if (entity instanceof ItemEntity && ACConfig.liquidAntimatterDisintegration()) {
                entity.discard();
            }
        }
    }

    @Override
    protected void entityInside(BlockState state, net.minecraft.world.level.Level level, BlockPos pos, Entity entity) {
        applyContact(level, entity);
        super.entityInside(state, level, pos, entity);
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        for (Direction direction : Direction.values()) {
            BlockPos neighbor = pos.relative(direction);
            FluidState fluid = level.getFluidState(neighbor);
            BlockState neighborState = level.getBlockState(neighbor);

            // 液态珊瑚 → 珊瑚石
            if (fluid.getType() == ACFluids.LIQUID_CORALIUM.get()
                    || neighborState.is(ACBlocks.LIQUID_CORALIUM.get())) {
                level.setBlockAndUpdate(neighbor, ACBlocks.CORALIUM_STONE.get().defaultBlockState());
            } else if (fluid.getType() == net.minecraft.world.level.material.Fluids.WATER
                    || fluid.getType() == net.minecraft.world.level.material.Fluids.FLOWING_WATER) {
                // 水 → 浮冰
                level.setBlockAndUpdate(neighbor, net.minecraft.world.level.block.Blocks.PACKED_ICE.defaultBlockState());
            } else if (fluid.getType() == net.minecraft.world.level.material.Fluids.LAVA
                    || fluid.getType() == net.minecraft.world.level.material.Fluids.FLOWING_LAVA) {
                // 岩浆 → 黑曜石
                level.setBlockAndUpdate(neighbor, net.minecraft.world.level.block.Blocks.OBSIDIAN.defaultBlockState());
            }
        }
        super.randomTick(state, level, pos, random);
    }

    @Override
    public boolean isRandomlyTicking(BlockState state) {
        return true;
    }
}
