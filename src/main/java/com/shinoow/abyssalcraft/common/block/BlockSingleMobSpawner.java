package com.shinoow.abyssalcraft.common.block;

import com.mojang.serialization.MapCodec;
import com.shinoow.abyssalcraft.common.blockentity.SingleMobSpawnerBlockEntity;
import com.shinoow.abyssalcraft.registry.ACBlockEntities;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 单个生物生成方块（原作 {@code BlockSingleMobSpawner} + {@code TileEntitySingleMobSpawner}）。
 * <p>
 * 原作用一个方块 + 四个 TileEntity 子类区分「生成谁、多近触发」：
 * <ul>
 *   <li>{@code jzahar_spawner} —— J'zahar，12 格，且要求玩家不低于方块下方 1 格</li>
 *   <li>{@code chagaroth_spawner} —— Cha'garoth，32 格</li>
 *   <li>{@code dreadguard_spawner} —— 恐惧守卫，16 格</li>
 *   <li>{@code minion_of_the_gatekeeper_spawner} —— 守门人仆从，16 格</li>
 * </ul>
 * 四条共同语义：玩家必须**不是创造模式**；生成一次后方块自己变成空气；方块本身无碰撞、
 * 不可拾取、客户端不渲染（原作靠 TESR 画 Boss 虚影，本仓暂无该虚影）。
 */
public class BlockSingleMobSpawner extends BaseEntityBlock {

    public static final MapCodec<BlockSingleMobSpawner> CODEC = simpleCodec(BlockSingleMobSpawner::new);

    private final Supplier<EntityType<?>> mobType;
    private final int activationRange;
    private final boolean requirePlayerAbove;

    /** 仅给 {@link #CODEC} 反序列化用（真实实例都走四参构造）。 */
    public BlockSingleMobSpawner(Properties properties) {
        this(properties, () -> null, 0, false);
    }

    public BlockSingleMobSpawner(Properties properties, Supplier<EntityType<?>> mobType, int activationRange,
            boolean requirePlayerAbove) {
        super(properties);
        this.mobType = mobType;
        this.activationRange = activationRange;
        this.requirePlayerAbove = requirePlayerAbove;
    }

    public EntityType<?> mobType() {
        return mobType.get();
    }

    public int activationRange() {
        return activationRange;
    }

    /** 原作 {@code TileEntityJzaharSpawner#isActivated} 多出的「玩家不能站得太低」条件。 */
    public boolean requirePlayerAbove() {
        return requirePlayerAbove;
    }

    public boolean spawnsMob() {
        return activationRange > 0 && mobType.get() != null;
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    /** 原作 {@code getRenderType} 返回 INVISIBLE。 */
    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.INVISIBLE;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new SingleMobSpawnerBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state,
            BlockEntityType<T> type) {
        if (level.isClientSide) {
            return null;
        }
        return createTickerHelper(type, ACBlockEntities.SINGLE_MOB_SPAWNER.get(),
                SingleMobSpawnerBlockEntity::serverTick);
    }

    /** 生成一只并把自己抹掉（方块实体里调用，保证服务端语义）。 */
    public void spawnAndClear(net.minecraft.server.level.ServerLevel level, BlockPos pos, Mob mob) {
        level.addFreshEntity(mob);
        level.setBlock(pos, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 3);
    }
}
