package com.shinoow.abyssalcraft.common.blockentity;

import com.shinoow.abyssalcraft.api.energy.AmplifierType;
import com.shinoow.abyssalcraft.api.energy.DeityType;
import com.shinoow.abyssalcraft.api.energy.IEnergyManipulator;
import com.shinoow.abyssalcraft.api.energy.structure.IStructureComponent;
import com.shinoow.abyssalcraft.common.block.StatueBlock;
import com.shinoow.abyssalcraft.registry.ACBlockEntities;
import java.util.Objects;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 雕像方块实体（原作 {@code TileEntityStatue}）。
 * <p>
 * 两个身份：
 * <ul>
 *   <li>{@link IEnergyManipulator}：插了符咒之后给对应类型提供增幅，
 *       数值沿用原作（神祇匹配时 连续 4 / 能量 2.5 / 范围 6，不匹配时 2 / 1.5 / 4）；</li>
 *   <li>{@link IStructureComponent}：能量之地成型后记录主方块位置，可读结构增幅。</li>
 * </ul>
 */
public class StatueBlockEntity extends BlockEntity implements IStructureComponent, IEnergyManipulator {

    /** 原作里累计到这个值就触发扰乱。 */
    public static final int TOLERANCE_LIMIT = 100;

    private boolean inMultiblock;
    @Nullable
    private BlockPos basePosition;

    @Nullable
    private AmplifierType activeAmplifier;
    @Nullable
    private DeityType activeDeity;
    private int tolerance;

    /** 原作 {@code Timer}：给玩家供 PE 的节流计数（到 {@code 120/(持续增幅)} 触发一次）。 */
    private int timer;
    /** 原作 {@code positions}：这台雕像锁定、会被定期灌 PE 的收集器。必须可变（会被 clear）。 */
    private final java.util.Set<BlockPos> energyCollectors = new java.util.HashSet<>();

    public StatueBlockEntity(BlockPos pos, BlockState state) {
        super(ACBlockEntities.STATUE.get(), pos, state);
    }

    // ------------------------------------------------------------ 结构组件

    @Override
    public boolean isInMultiblock() {
        return inMultiblock;
    }

    @Override
    public void setInMultiblock(boolean value) {
        if (inMultiblock != value) {
            inMultiblock = value;
            setChanged();
            sync();
        }
    }

    @Override
    @Nullable
    public BlockPos getBasePosition() {
        return basePosition;
    }

    @Override
    public void setBasePosition(@Nullable BlockPos pos) {
        if (!Objects.equals(basePosition, pos)) {
            basePosition = pos;
            setChanged();
            sync();
        }
    }

    /** 当前结构给的增幅（基础能量之地是范围 +2）；没有结构时为 0。 */
    public float getStructureAmplifier(AmplifierType type) {
        if (!inMultiblock || level == null || basePosition == null) {
            return 0.0F;
        }
        if (level.getBlockEntity(basePosition) instanceof MultiblockBlockEntity core) {
            return core.getAmplifier(type);
        }
        return 0.0F;
    }

    /** 兼容旧调用：结构提供的范围增幅。 */
    public float getRangeAmplifier() {
        return getStructureAmplifier(AmplifierType.RANGE);
    }

    // ------------------------------------------------------------ 操纵器

    @Override
    public boolean isActive() {
        return activeAmplifier != null;
    }

    @Override
    public void setActive(AmplifierType amplifier, @Nullable DeityType deity) {
        if (!isActive()) {
            setActiveDeity(deity);
            setActiveAmplifier(amplifier);
        }
    }

    @Override
    public void setActiveAmplifier(@Nullable AmplifierType amplifier) {
        if (activeAmplifier != amplifier) {
            activeAmplifier = amplifier;
            setChanged();
            updateAmplifierState();
        }
    }

    @Override
    public void setActiveDeity(@Nullable DeityType deity) {
        if (activeDeity != deity) {
            activeDeity = deity;
            setChanged();
        }
    }

    @Override
    @Nullable
    public AmplifierType getActiveAmplifier() {
        return activeAmplifier;
    }

    @Override
    @Nullable
    public DeityType getActiveDeity() {
        return activeDeity;
    }

    @Override
    @Nullable
    public DeityType getDeity() {
        Block block = getBlockState().getBlock();
        return block instanceof StatueBlock ? StatueBlock.deityOf(block) : null;
    }

    @Override
    public float getAmplifier(AmplifierType type) {
        if (type != activeAmplifier) {
            return 0.0F;
        }
        boolean matched = activeDeity != null && activeDeity == getDeity();
        return switch (type) {
            case DURATION -> matched ? 4.0F : 2.0F;
            case POWER -> matched ? 2.5F : 1.5F;
            case RANGE -> matched ? 6.0F : 4.0F;
        };
    }

    @Override
    public void addTolerance(int amount) {
        if (!inMultiblock) {
            tolerance += amount;
            if (tolerance >= TOLERANCE_LIMIT) {
                disrupt();
            }
        }
    }

    @Override
    public int getTolerance() {
        return tolerance;
    }

    /**
     * 扰乱（原作 {@code TileEntityStatue#disrupt}）：
     * 不稳定度清零，然后——只要「不在奥莫索维度、不在多方块结构里、且没被配置关掉」——
     * 按本尊雕像的神祇抽一条扰乱打出来，目标玩家取 16 格半径。
     * <p>
     * 原作<b>不会</b>清掉当前的增幅与神祇（雕像还在工作，只是挨了一道雷），此处同步。
     */
    public void disrupt() {
        tolerance = 0;
        if (!(level instanceof net.minecraft.server.level.ServerLevel serverLevel)) {
            return;
        }
        if (serverLevel.dimension().equals(com.shinoow.abyssalcraft.common.world.ACDimensionIds.OMOTHOL)
                || inMultiblock
                || com.shinoow.abyssalcraft.config.ACConfig.NO_DISRUPTIONS.get()) {
            return;
        }
        java.util.List<net.minecraft.server.level.ServerPlayer> nearby = serverLevel.getEntitiesOfClass(
                net.minecraft.server.level.ServerPlayer.class,
                net.minecraft.world.phys.AABB.encapsulatingFullBlocks(worldPosition, worldPosition).inflate(16));
        com.shinoow.abyssalcraft.api.energy.disruption.DisruptionHandler.instance()
                .generateDisruption(getDeity(), serverLevel, worldPosition, nearby);
        setChanged();
    }

    @Override
    @SuppressWarnings("unchecked")
    public java.util.Set<BlockPos> getEnergyCollectors() {
        return energyCollectors;
    }

    /** 原作 {@code TileEntityStatue#getEnergyQuanta}：未激活 5，激活后 {@code 10 × (力量增幅 + 结构力量增幅)}。 */
    public float getEnergyQuanta() {
        if (activeAmplifier == null) {
            return 5.0F;
        }
        return 10.0F * (Math.max(getAmplifier(AmplifierType.POWER), 1.0F)
                + getStructureAmplifier(AmplifierType.POWER));
    }

    /**
     * 原作 {@code TileEntityStatue#update}，逐 tick 对齐：
     * <ol>
     *   <li>没有增幅时清掉增幅/神祇数据；</li>
     *   <li>范围 = {@code 7 + 范围增幅方块×4 + 范围增幅}；</li>
     *   <li>只有「看得见天空」或「属于多方块」、且相邻（含上二格/下二格）没有别的操纵器时才工作；</li>
     *   <li>每 200 tick 重新锁定收集器；</li>
     *   <li>最近的玩家持死灵之书且主/副手拿着 PE 物品时，{@code timer} 每 tick +1，
     *       到 {@code 120/(max(持续增幅,1)+结构持续增幅)} 就灌一次并重置成 {@code rand(10)}；</li>
     *   <li>每 tick 也给范围内的 PE 掉落物与已锁定的收集器按概率灌；</li>
     *   <li>不稳定度满 100 就扰乱。</li>
     * </ol>
     * 本仓以前是「每 20 tick 无条件给范围内玩家灌一次、不要求死灵之书、不给收集器/掉落物」。
     */
    public static void serverTick(net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos,
                                  net.minecraft.world.level.block.state.BlockState state,
                                  StatueBlockEntity statue) {
        if (level.isClientSide) {
            return;
        }
        if (!statue.isActive() && (statue.activeAmplifier != null || statue.activeDeity != null)) {
            statue.setActiveDeity(null);
            statue.setActiveAmplifier(null);
        }

        int range = (int) (7
                + com.shinoow.abyssalcraft.common.energy.PeNetwork.getRangeAmplifiers(level, pos, statue) * 4
                + statue.getAmplifier(AmplifierType.RANGE));

        if (level.canSeeSky(pos) || statue.isInMultiblock()) {
            if (com.shinoow.abyssalcraft.common.energy.PeNetwork.checkForAdjacentManipulators(level, pos)
                    || statue.isInMultiblock()) {
                if (level.getGameTime() % 200L == 0L) {
                    com.shinoow.abyssalcraft.common.energy.PeNetwork.locateCollectors(level, pos, statue);
                }
                if (Boolean.getBoolean("abyssalcraft.enchantprobe") && level.getGameTime() % 100L == 0L) {
                    com.shinoow.abyssalcraft.AbyssalCraft.LOGGER.info("[ENCHTEST] 雕像 tick {} quanta={} 范围={}",
                            pos, statue.getEnergyQuanta(), range);
                }

                net.minecraft.world.entity.player.Player player = level.getNearestPlayer(
                        pos.getX(), pos.getY(), pos.getZ(), range, false);
                if (player != null && com.shinoow.abyssalcraft.common.energy.PeNetwork.hasNecronomicon(player)) {
                    net.minecraft.world.item.ItemStack main =
                            player.getItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND);
                    net.minecraft.world.item.ItemStack off =
                            player.getItemInHand(net.minecraft.world.InteractionHand.OFF_HAND);
                    boolean holdsPeItem = com.shinoow.abyssalcraft.common.energy.ItemPE.accepts(main)
                            || com.shinoow.abyssalcraft.common.energy.ItemPE.accepts(off);
                    if (holdsPeItem) {
                        statue.timer++;
                        float duration = Math.max(statue.getAmplifier(AmplifierType.DURATION), 1.0F)
                                + statue.getStructureAmplifier(AmplifierType.DURATION);
                        int threshold = Math.max(1, (int) (120 / duration));
                        if (statue.timer >= threshold) {
                            statue.timer = level.random.nextInt(10);
                            com.shinoow.abyssalcraft.common.energy.PeNetwork.transferPEToNearbyPlayers(
                                    level, pos, statue, range);
                        }
                    }
                }

                com.shinoow.abyssalcraft.common.energy.PeNetwork.transferPEToNearbyDroppedItems(level, pos, statue, range);
                com.shinoow.abyssalcraft.common.energy.PeNetwork.transferPEToCollectors(level, pos, statue);
            }
        }

        if (statue.getTolerance() >= TOLERANCE_LIMIT) {
            statue.disrupt();
        }
    }

    /** 把增幅类型写回方块状态（原作靠 flag + update 回写同一件事）。 */
    private void updateAmplifierState() {
        if (level == null || level.isClientSide || !(level instanceof net.minecraft.server.level.ServerLevel)) {
            return;
        }
        BlockState state = getBlockState();
        int amplifier = StatueBlock.amplifierNumber(activeAmplifier);
        if (state.hasProperty(StatueBlock.AMPLIFIER) && state.getValue(StatueBlock.AMPLIFIER) != amplifier) {
            BlockState updated = state.setValue(StatueBlock.AMPLIFIER, amplifier);
            level.setBlock(worldPosition, updated, Block.UPDATE_ALL);
            level.sendBlockUpdated(worldPosition, updated, updated, Block.UPDATE_ALL);
        }
    }

    private void sync() {
        if (level != null && !level.isClientSide) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_ALL);
        }
    }

    // ------------------------------------------------------------ 存档

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putBoolean("InMultiblock", inMultiblock);
        if (basePosition != null) {
            tag.putLong("Base", basePosition.asLong());
        }
        tag.putInt("Tolerance", tolerance);
        tag.putInt("Timer", timer);
        if (activeAmplifier != null) {
            tag.putString("Amplifier", activeAmplifier.name());
        }
        if (activeDeity != null) {
            tag.putString("ActiveDeity", activeDeity.name());
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        inMultiblock = tag.getBoolean("InMultiblock");
        basePosition = tag.contains("Base") ? BlockPos.of(tag.getLong("Base")) : null;
        tolerance = tag.getInt("Tolerance");
        timer = tag.getInt("Timer");
        activeAmplifier = tag.contains("Amplifier") ? readEnum(AmplifierType.class, tag.getString("Amplifier")) : null;
        activeDeity = tag.contains("ActiveDeity") ? readEnum(DeityType.class, tag.getString("ActiveDeity")) : null;
    }

    @Nullable
    private static <E extends Enum<E>> E readEnum(Class<E> type, String name) {
        try {
            return Enum.valueOf(type, name);
        } catch (IllegalArgumentException exception) {
            return null;
        }
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }

    /** 雕像要同步能量/朝向等状态，同样必须显式给 update packet。 */
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}

