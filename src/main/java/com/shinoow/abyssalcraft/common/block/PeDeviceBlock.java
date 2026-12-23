package com.shinoow.abyssalcraft.common.block;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.shinoow.abyssalcraft.common.blockentity.PeDeviceBlockEntity;
import com.shinoow.abyssalcraft.common.energy.PeCapacitySource;
import com.shinoow.abyssalcraft.common.energy.PeDeviceKind;
import com.shinoow.abyssalcraft.common.energy.ItemPE;
import com.shinoow.abyssalcraft.registry.ACBlockEntities;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

/**
 * PE 网络机器方块（基座 / 收集器 / 中继器 / 容器）。
 * <p>
 * 四个维度各有同名机器，行为一致，容量/层级/范围不同——这三项原作写在方块类常量里
 * （tiered 款按 {@code EnumDimType#getMeta()} 递推），所以这里作为方块实例字段，
 * 由 {@link #peCapacity()} / {@link #peTier()} / {@link #peRange()} 对外暴露，
 * 方块实体与方块物品都从这里取值，避免两处各写一份数字。
 */
public class PeDeviceBlock extends BaseEntityBlock implements PeCapacitySource {

    public static final MapCodec<PeDeviceBlock> CODEC = RecordCodecBuilder.mapCodec(instance -> instance
            .group(PeDeviceKind.CODEC.fieldOf("kind").forGetter(PeDeviceBlock::kind),
                    Codec.INT.fieldOf("capacity").forGetter(PeDeviceBlock::peCapacity),
                    Codec.INT.fieldOf("tier").forGetter(PeDeviceBlock::peTier),
                    Codec.INT.fieldOf("range").forGetter(PeDeviceBlock::peRange),
                    propertiesCodec())
            .apply(instance, (kind, capacity, tier, range, properties) ->
                    new PeDeviceBlock(kind, capacity, tier, range, properties)));

    private final PeDeviceKind kind;
    private final int capacity;
    private final int tier;
    private final int range;

    /**
     * 原作只有中继器（{@code BlockEnergyRelay} / {@code BlockTieredEnergyRelay}）带 {@code FACING}，
     * 基座 / 收集器 / 容器没有这个属性，所以这里按种类决定要不要挂。
     */
    public static final EnumProperty<Direction> FACING = BlockStateProperties.FACING;

    /** 无维度款：容量取种类基准值，没有层级行，中继器范围固定 4 格（原作 {@code BlockEnergyRelay#getRange}）。 */
    public PeDeviceBlock(PeDeviceKind kind, Properties properties) {
        this(kind, kind.capacity(), 0, kind == PeDeviceKind.RELAY ? 4 : 0, properties);
    }

    public PeDeviceBlock(PeDeviceKind kind, int capacity, int tier, int range, Properties properties) {
        super(properties);
        this.kind = kind;
        this.capacity = capacity;
        this.tier = tier;
        this.range = range;
    }

    /** 原作中继器的放置朝向 = 点中的那个面（只有子类 {@link TieredRelayBlock} 有 FACING）。 */
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState base = defaultBlockState();
        if (!base.hasProperty(FACING)) {
            return super.getStateForPlacement(context);
        }
        return base.setValue(FACING, context.getClickedFace());
    }

    public PeDeviceKind kind() {
        return kind;
    }

    /**
     * 原作 {@code BlockEnergyRelay} / {@code BlockTieredEnergyRelay#getBoundingBox}：中继器是 6 向薄盒子。
     * 基座 / 收集器 / 容器没有 FACING，继续走整格。
     */
    @Override
    protected net.minecraft.world.phys.shapes.VoxelShape getShape(BlockState state,
                                                                 net.minecraft.world.level.BlockGetter level,
                                                                 BlockPos pos,
                                                                 net.minecraft.world.phys.shapes.CollisionContext context) {
        if (!state.hasProperty(FACING)) {
            return super.getShape(state, level, pos, context);
        }
        return PeRelayShapes.of(state.getValue(FACING));
    }

    @Override
    public int peCapacity() {
        return capacity > 0 ? capacity : kind.capacity();
    }

    @Override
    public int peTier() {
        return tier;
    }

    @Override
    public int peRange() {
        return range;
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new PeDeviceBlockEntity(pos, state, kind);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide) {
            return null;
        }
        return createTickerHelper(type, ACBlockEntities.PE_DEVICE.get(), PeDeviceBlockEntity::serverTick);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        // 原作 BlockEnergyRelay#onBlockActivated：右键只轮转朝向，方块实体不重建，也不弹提示
        // （只有子类 TieredRelayBlock 带 FACING，基座/收集器/容器继续走下面的读 PE 提示）
        if (kind == PeDeviceKind.RELAY && state.hasProperty(FACING)) {
            if (!level.isClientSide) {
                level.setBlock(pos, state.cycle(FACING), 3);
            }
            return InteractionResult.SUCCESS;
        }
        if (level.isClientSide || !(level.getBlockEntity(pos) instanceof PeDeviceBlockEntity device)) {
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        ItemStack held = player.getMainHandItem();

        if (kind == PeDeviceKind.PEDESTAL) {
            // 原作基座：右键把 PE 物品放上去，空手右键取回；放上去后每 tick 自动充能 20 PE。
            if (!device.getStored().isEmpty()) {
                ItemStack out = device.getStored();
                device.setStored(ItemStack.EMPTY);
                if (!player.getInventory().add(out)) {
                    player.drop(out, false);
                }
            } else if (ItemPE.accepts(held)) {
                device.setStored(held.copy());
                if (!player.getAbilities().instabuild) {
                    held.shrink(1);
                }
            }
        }

        player.displayClientMessage(Component.translatable("ac.pe.readout",
                Math.round(device.getContainedEnergy()), device.getMaxEnergy()), true);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    /**
     * 原作 {@code BlockEnergyPedestal#breakBlock} 一族：破坏时手动 spawn 一件把 {@code PotEnergy}
     * 写进 NBT 的方块物品（这些方块战利品表是空的），放置时再读回来。打破 PE 机器不该白白烧掉一仓能量。
     */
    @Override
    public List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        ItemStack stack = new ItemStack(this);
        if (params.getOptionalParameter(LootContextParams.BLOCK_ENTITY) instanceof PeDeviceBlockEntity device) {
            net.minecraft.nbt.CompoundTag tag = new net.minecraft.nbt.CompoundTag();
            tag.putFloat("PotEnergy", device.getContainedEnergy());
            stack.set(net.minecraft.core.component.DataComponents.CUSTOM_DATA,
                    net.minecraft.world.item.component.CustomData.of(tag));
        }
        return List.of(stack);
    }

    /** 原作各 PE 方块的 {@code onBlockPlacedBy}：物品带 {@code PotEnergy} 才装回。 */
    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer,
                            ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        net.minecraft.world.item.component.CustomData data =
                stack.get(net.minecraft.core.component.DataComponents.CUSTOM_DATA);
        if (data == null) {
            return;
        }
        net.minecraft.nbt.CompoundTag tag = data.copyTag();
        if (!tag.contains("PotEnergy")) {
            return;
        }
        if (level.getBlockEntity(pos) instanceof PeDeviceBlockEntity device) {
            device.setEnergy(tag.getFloat("PotEnergy"));
            device.setChanged();
        }
    }
}

