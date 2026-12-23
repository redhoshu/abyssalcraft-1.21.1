package com.shinoow.abyssalcraft.common.machine;

import com.mojang.serialization.MapCodec;
import com.shinoow.abyssalcraft.registry.ACBlockEntities;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;

/**
 * 通用机器方块：正面朝向玩家放置，工作时 {@link #ACTIVE} 为真（换「亮起」的正面贴图）。
 */
public class MachineBlock extends BaseEntityBlock implements com.shinoow.abyssalcraft.common.energy.PeCapacitySource {

    public static final BooleanProperty ACTIVE = BooleanProperty.create("active");
    /**
     * 撕裂基座的倾斜状态（原作 {@code BlockTiltablePedestal.TILTED}）：放置时按玩家朝向决定，
     * {@code i % 4 != 0} 就换成倾斜模型。其它机器没有这个属性。
     */
    public static final BooleanProperty TILTED = BooleanProperty.create("tilted");
    /** 原作 {@code BlockRendingPedestal#getBoundingBox}：(0.25, 0, 0.25) → (0.75, 1, 0.75)。 */
    private static final net.minecraft.world.phys.shapes.VoxelShape PEDESTAL_SHAPE =
            Block.box(4.0D, 0.0D, 4.0D, 12.0D, 16.0D, 12.0D);
    public static final MapCodec<MachineBlock> CODEC = simpleCodec(MachineBlock::new);

    private final MachineKind kind;
    /** 容量覆盖值（0 = 用 {@link MachineKind#peCapacity()}）。原作 tiered 容器是 {@code 10000 * {2,6,24,120}}。 */
    private final int peCapacityOverride;
    /** 层级（原作 {@code ITieredBlock#getTier()}；0 = 无 tier 提示）。 */
    private final int peTier;

    public MachineBlock(Properties properties) {
        this(properties, MachineKind.CRYSTALLIZER);
    }

    public MachineBlock(Properties properties, MachineKind kind) {
        this(properties, kind, 0, 0);
    }

    public MachineBlock(Properties properties, MachineKind kind, int peCapacityOverride, int peTier) {
        super(properties);
        this.kind = kind;
        this.peCapacityOverride = peCapacityOverride;
        this.peTier = peTier;
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(HorizontalDirectionalBlock.FACING, Direction.NORTH)
                .setValue(ACTIVE, false));
    }

    public MachineKind kind() {
        return this.kind;
    }

    @Override
    public int peCapacity() {
        return this.peCapacityOverride > 0 ? this.peCapacityOverride : this.kind.peCapacity();
    }

    @Override
    public int peTier() {
        return this.peTier;
    }

    @Override
    public int peRange() {
        return 0;
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(HorizontalDirectionalBlock.FACING, ACTIVE);
    }

    @Override
    public net.minecraft.world.phys.shapes.VoxelShape getShape(BlockState state,
            net.minecraft.world.level.BlockGetter level, BlockPos pos,
            net.minecraft.world.phys.shapes.CollisionContext context) {
        return this.kind == MachineKind.RENDING_PEDESTAL ? PEDESTAL_SHAPE : super.getShape(state, level, pos, context);
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState()
                .setValue(HorizontalDirectionalBlock.FACING, context.getHorizontalDirection().getOpposite())
                .setValue(ACTIVE, false);
    }

    @Override
    protected BlockState rotate(BlockState state, net.minecraft.world.level.block.Rotation rotation) {
        return state.setValue(HorizontalDirectionalBlock.FACING,
                rotation.rotate(state.getValue(HorizontalDirectionalBlock.FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, net.minecraft.world.level.block.Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(HorizontalDirectionalBlock.FACING)));
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new MachineBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state,
                                                                 BlockEntityType<T> type) {
        if (level.isClientSide) {
            return null;
        }
        return createTickerHelper(type, ACBlockEntities.MACHINE.get(), MachineBlockEntity::serverTick);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                               Player player, BlockHitResult hit) {
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity instanceof MachineBlockEntity machine) {
            if (player.isShiftKeyDown() && machine.kind() == MachineKind.STATE_TRANSFORMER) {
            if (!level.isClientSide() && player instanceof net.minecraft.server.level.ServerPlayer serverPlayer) {
                machine.toggleMode();
                serverPlayer.displayClientMessage(net.minecraft.network.chat.Component.translatable(
                        machine.mode() == 0 ? "gui.abyssalcraft.state_transformer.store"
                                : "gui.abyssalcraft.state_transformer.restore"), true);
            }
            return InteractionResult.sidedSuccess(level.isClientSide());
        }
        player.openMenu(machine, buffer -> {
                buffer.writeBlockPos(pos);
                buffer.writeVarInt(machine.kind().ordinal());
            });
        }
        return InteractionResult.CONSUME;
    }

    @Nullable
    @Override
    public MenuProvider getMenuProvider(BlockState state, Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof MachineBlockEntity machine ? machine : null;
    }

    /**
     * 原作的 PE 容器方块（{@code BlockRendingPedestal#breakBlock} 等）破坏时不是走战利品表，
     * 而是手动 spawn 一件把 {@code PotEnergy}（以及撕裂基座的四类能量）写进 NBT 的方块物品。
     * 本仓这三台的战利品表本来就是空的，这里补回那件带数据的物品。
     */
    @Override
    public List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        if (!carriesEnergy()) {
            return super.getDrops(state, params);
        }
        ItemStack stack = new ItemStack(this);
        if (params.getOptionalParameter(LootContextParams.BLOCK_ENTITY) instanceof MachineBlockEntity machine) {
            CompoundTag tag = new CompoundTag();
            tag.putFloat("PotEnergy", machine.getContainedEnergy());
            if (this.kind == MachineKind.RENDING_PEDESTAL) {
                for (int type = 0; type < 4; ++type) {
                    tag.putInt(MachineBlockEntity.RENDING_NBT_KEYS[type], machine.rendingEnergy(type));
                }
            }
            stack.set(net.minecraft.core.component.DataComponents.CUSTOM_DATA,
                    net.minecraft.world.item.component.CustomData.of(tag));
        }
        return List.of(stack);
    }

    /** 原作 {@code BlockRendingPedestal#onBlockPlacedBy}：带着 {@code PotEnergy} 放下就把能量装回去。 */
    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer,
                            ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (!carriesEnergy()) {
            return;
        }
        net.minecraft.world.item.component.CustomData data =
                stack.get(net.minecraft.core.component.DataComponents.CUSTOM_DATA);
        if (data == null) {
            return;
        }
        CompoundTag tag = data.copyTag();
        if (!tag.contains("PotEnergy")) {
            return;
        }
        if (level.getBlockEntity(pos) instanceof MachineBlockEntity machine) {
            machine.setEnergy(tag.getFloat("PotEnergy"));
            if (this.kind == MachineKind.RENDING_PEDESTAL) {
                for (int type = 0; type < 4; ++type) {
                    machine.setRendingEnergy(type, tag.getInt(MachineBlockEntity.RENDING_NBT_KEYS[type]));
                }
            }
            machine.setChanged();
        }
    }

    /**
     * 这两台在原作里是「会把 PE 写进掉落物 NBT」的方块：
     * {@code BlockRendingPedestal}、{@code BlockEnergyContainer}。
     * 能量沉积器（{@code BlockEnergyDepositioner}）虽然也有 PE 缓冲（上限 10000），
     * 但它的 {@code getDrops} 返回空表、也不写 {@code PotEnergy}，所以不在这条链上。
     */
    private boolean carriesEnergy() {
        return this.kind == MachineKind.RENDING_PEDESTAL || this.kind == MachineKind.ENERGY_CONTAINER;
    }

    /**
     * 方块粒子（原作各机器的 {@code randomDisplayTick}，统一受 {@code ACConfig.particleBlock} 控制）。
     *
     * <ul>
     *   <li>水晶机 / 转化机：只在点亮（{@link #ACTIVE}）时，正面喷「烟 + 火」；</li>
     *   <li>研究台：四个朝向各有一组「大 / 中 / 小三簇 火 + 烟」，原作无条件常亮；</li>
     *   <li>其余机器原作没有粒子。</li>
     * </ul>
     */
    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, net.minecraft.util.RandomSource random) {
        if (!com.shinoow.abyssalcraft.config.ACConfig.particleBlock()) {
            return;
        }
        Direction facing = state.getValue(HorizontalDirectionalBlock.FACING);
        if (this.kind == MachineKind.CRYSTALLIZER || this.kind == MachineKind.TRANSMUTATOR) {
            if (!state.getValue(ACTIVE)) {
                return;
            }
            double x = pos.getX() + 0.5D;
            double y = pos.getY() + random.nextDouble() * 6.0D / 16.0D;
            double z = pos.getZ() + 0.5D;
            double face = 0.52D;
            double wobble = random.nextDouble() * 0.6D - 0.3D;
            double px;
            double pz;
            switch (facing) {
                case WEST -> { px = x - face; pz = z + wobble; }
                case EAST -> { px = x + face; pz = z + wobble; }
                case NORTH -> { px = x + wobble; pz = z - face; }
                case SOUTH -> { px = x + wobble; pz = z + face; }
                default -> { return; }
            }
            level.addParticle(net.minecraft.core.particles.ParticleTypes.SMOKE, px, y, pz, 0.0D, 0.0D, 0.0D);
            level.addParticle(net.minecraft.core.particles.ParticleTypes.FLAME, px, y, pz, 0.0D, 0.0D, 0.0D);
            return;
        }
        if (this.kind == MachineKind.RESEARCH_TABLE) {
            double bx = pos.getX();
            double by = pos.getY();
            double bz = pos.getZ();
            double[][] spots = switch (facing) {
                case EAST -> new double[][] {
                        {bx + 0.2, by + 1.05, bz + 0.75},
                        {bx + 0.3, by + 1.00, bz + 0.77},
                        {bx + 0.2, by + 0.95, bz + 0.65}};
                case NORTH -> new double[][] {
                        {bx + 0.75, by + 1.05, bz + 0.8},
                        {bx + 0.75, by + 1.00, bz + 0.68},
                        {bx + 0.65, by + 0.95, bz + 0.8}};
                case SOUTH -> new double[][] {
                        {bx + 0.25, by + 1.05, bz + 0.2},
                        {bx + 0.25, by + 1.00, bz + 0.32},
                        {bx + 0.35, by + 0.95, bz + 0.2}};
                case WEST -> new double[][] {
                        {bx + 0.8, by + 1.05, bz + 0.25},
                        {bx + 0.7, by + 1.00, bz + 0.2},
                        {bx + 0.8, by + 0.95, bz + 0.35}};
                default -> new double[0][];
            };
            for (double[] spot : spots) {
                level.addParticle(net.minecraft.core.particles.ParticleTypes.FLAME, spot[0], spot[1], spot[2],
                        0.0D, 0.0D, 0.0D);
                level.addParticle(net.minecraft.core.particles.ParticleTypes.SMOKE, spot[0], spot[1], spot[2],
                        0.0D, 0.0D, 0.0D);
            }
        }
    }
}
