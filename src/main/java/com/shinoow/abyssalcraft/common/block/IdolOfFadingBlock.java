package com.shinoow.abyssalcraft.common.block;

import com.mojang.serialization.MapCodec;
import com.shinoow.abyssalcraft.common.blockentity.IdolOfFadingBlockEntity;
import com.shinoow.abyssalcraft.common.energy.PeCapacitySource;
import com.shinoow.abyssalcraft.registry.ACBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * 衰败神像（原作 {@code BlockIdolOfFading extends BlockContainer implements IEnergyBlock}）。
 * <p>
 * 原作参数：硬度 1.0 / 抗性 18 / 石音 / {@code setLightLevel(0.5F)}（换算成 1.21 的 8 级光）/
 * 不是满方块也不是不透明方块 / 碰撞箱 {@code (0.25,0,0.25)-(0.75,1,0.75)} / 容量 1000。
 * <p>
 * 掉落：原作 {@code getDrops} 没覆写，走默认「掉自身」，所以**挖掉时 PE 会丢**；
 * 放置时 {@code onBlockPlacedBy} 又把 {@code PotEnergy} 读回去 —— 那是给创造栏里
 * 「满能量副本」用的（{@code ItemPEContainerBlock} 会写 NBT）。这里照抄：
 * 掉自身、不带能量；放下来时若物品带 {@code PotEnergy} 则装回。
 */
public class IdolOfFadingBlock extends BaseEntityBlock implements PeCapacitySource {

    public static final MapCodec<IdolOfFadingBlock> CODEC = simpleCodec(IdolOfFadingBlock::new);

    /** 原作 {@code new AxisAlignedBB(0.25,0,0.25,0.75,1,0.75)}。 */
    private static final VoxelShape SHAPE = Shapes.or(
            box(4.0D, 0.0D, 4.0D, 12.0D, 16.0D, 12.0D));

    public IdolOfFadingBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new IdolOfFadingBlockEntity(pos, state);
    }

    /** 自检用：getTicker 被问过几次、返回非 null 几次。 */
    public static int TICKER_ASKS = 0;
    public static int TICKER_GIVEN = 0;

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state,
                                                                 BlockEntityType<T> type) {
        TICKER_ASKS++;
        if (level.isClientSide) {
            return null;
        }
        BlockEntityTicker<T> ticker = createTickerHelper(type, ACBlockEntities.IDOL_OF_FADING.get(),
                IdolOfFadingBlockEntity::serverTick);
        if (ticker != null) {
            TICKER_GIVEN++;
        }
        return ticker;
    }

    @Override
    public int peCapacity() {
        return 1_000;
    }

    @Override
    public int peTier() {
        return 0;
    }

    @Override
    public int peRange() {
        return 0;
    }

    /** 原作没覆写 getDrops：掉自身，能量丢失。 */
    @Override
    public List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        return List.of(new ItemStack(this));
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer,
                            ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        CompoundTag tag = stack.getOrDefault(DataComponents.CUSTOM_DATA,
                net.minecraft.world.item.component.CustomData.EMPTY).copyTag();
        if (tag.isEmpty()) {
            return;
        }
        if (level.getBlockEntity(pos) instanceof IdolOfFadingBlockEntity idol) {
            idol.setEnergy(tag.getFloat("PotEnergy"));
            idol.setChanged();
        }
    }
}
