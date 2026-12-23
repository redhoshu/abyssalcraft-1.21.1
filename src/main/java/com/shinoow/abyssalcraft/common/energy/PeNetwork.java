package com.shinoow.abyssalcraft.common.energy;

import com.shinoow.abyssalcraft.api.energy.AmplifierType;
import com.shinoow.abyssalcraft.api.energy.IEnergyContainer;
import com.shinoow.abyssalcraft.api.energy.IEnergyManipulator;
import com.shinoow.abyssalcraft.api.energy.structure.IStructureBase;
import com.shinoow.abyssalcraft.api.energy.structure.IStructureComponent;
import com.shinoow.abyssalcraft.common.blockentity.PeDeviceBlockEntity;
import com.shinoow.abyssalcraft.common.capability.ACCapabilities;
import com.shinoow.abyssalcraft.common.util.ACPeStreamFx;
import com.shinoow.abyssalcraft.registry.ACItems;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/**
 * PE 网络中继几何（原作 {@code api/energy/PEUtils} 里与中继器相关的那几支，逐行对齐）。
 * <p>
 * 原作的中继器不是"六个相邻面直连"，而是**定向**的：从朝向的背面收、沿朝向正面按
 * {@code getRange()} 格去够一个容器，且中间不能被整块方块挡住。这三个方法是那套语义的全部。
 */
public final class PeNetwork {

    private PeNetwork() {
    }

    /**
     * 原作 {@code PEUtils.getContainer}：沿 {@code face} 方向第 {@code 1..dist} 格找第一个容器。
     * <p>
     * 注意它**不看遮挡**（原作同款），遮挡只由 {@link #canTransfer} 判。
     */
    public static IEnergyContainer getContainer(Level level, BlockPos pos, Direction face, int dist) {
        for (int i = 1; i <= dist; i++) {
            BlockPos target = pos.relative(face, i);
            if (!level.isLoaded(target)) {
                return null;
            }
            IEnergyContainer container = level.getCapability(ACCapabilities.PE_CONTAINER, target, face.getOpposite());
            if (container != null) {
                return container;
            }
        }
        return null;
    }

    /**
     * 原作 {@code PEUtils.canTransfer}：沿方向逐格检查 —— 撞到整块方块就断线返回 false，
     * 撞到第一个容器就返回它能不能收。
     * <p>
     * 与原作字面的一处差别：原作先判 {@code isFullCube} 再看容器，因为原作的 PE 机器模型是半高的
     * （{@code isFullCube=false}）；本仓 21 台机器都是整格碰撞箱，如果照抄顺序，容器自己就会把线挡断，
     * 中继器永远传不出去。所以这里先看容器、再看遮挡 —— 等价于原作在"容器不是整块"时的行为。
     */
    public static boolean canTransfer(Level level, BlockPos pos, Direction face, int dist) {
        for (int i = 1; i <= dist; i++) {
            BlockPos target = pos.relative(face, i);
            if (!level.isLoaded(target)) {
                return false;
            }
            IEnergyContainer container = level.getCapability(ACCapabilities.PE_CONTAINER, target, face.getOpposite());
            if (container != null) {
                return container.canAcceptPE();
            }
            if (level.getBlockState(target).isCollisionShapeFullBlock(level, target)) {
                return false;
            }
        }
        return false;
    }

    /**
     * 原作 {@code PEUtils.collectNearbyPE}：从 {@code face} 方向**紧邻**一格抽 {@code amount} PE，
     * 条件是自己还能装、对方还有货。
     */
    public static void collectNearbyPE(IEnergyContainer relay, Level level, BlockPos pos, Direction face,
                                       float amount) {
        if (!relay.canAcceptPE()) {
            return;
        }
        IEnergyContainer container = getContainer(level, pos, face, 1);
        if (container == null || container == relay || !container.canTransferPE()) {
            return;
        }
        // 原作：container.addEnergy(relay.addEnergy(container.consumeEnergy(amount)))——溢出原路退回
        container.addEnergy(relay.addEnergy(container.consumeEnergy(amount)));
    }

    /**
     * 原作 {@code IEnergyTransporter#transferPE}（{@code TileEntityEnergyRelay} 的实现）：
     * 先判 {@link #canTransfer}，再找容器，再确认能收，最后把 {@code consumeEnergy(amount)} 搬过去。
     *
     * @return 实际搬走并给出的量，0 表示没搬
     */
    public static float transferPE(IEnergyContainer relay, Level level, BlockPos pos, Direction face, int range,
                                   float amount) {
        if (!canTransfer(level, pos, face, range)) {
            return 0.0F;
        }
        IEnergyContainer container = getContainer(level, pos, face, range);
        if (container == null || container == relay || !container.canAcceptPE()) {
            return 0.0F;
        }
        float moved = container.addEnergy(relay.consumeEnergy(amount));
        // addEnergy 返回的是溢出量，真正进对方的是 amount-溢出
        return amount - moved;
    }

    // ================================================================== 能量操纵器（雕像）一侧
    //
    // 原作 TileEntityStatue#update 每 tick 做四件事，全部在 api/energy/PEUtils 里：
    //   1) 每 200 tick 重新 locateCollectors（最多 20 台，3×3 空心范围内的收集器）；
    //   2) 节流后给范围内「手持死灵之书 + PE 物品」的玩家灌 PE；
    //   3) 给范围内的 PE 掉落物随机灌；
    //   4) 给已经锁定的收集器随机灌。
    // 本仓以前把这条链子整个砍掉、改让收集器自己每 20 tick 凭空产 0.25×20 PE，
    // 是「和原作不一样又不是用户要求」的偏差，本批按原作补齐。

    /**
     * 原作 {@code PEUtils.isCollector} = {@code tile instanceof IEnergyCollector}。
     * <p>
     * 原作实现这三个接口的方块实体正好三种：<b>能量收集器</b>、<b>能量基座</b>（含 tiered）、
     * <b>献祭祭坛</b>（含 tiered）。只看 {@code COLLECTOR} 会漏掉后两种，
     * 导致雕像不会把 PE 灌进基座/祭坛。
     */
    public static boolean isCollector(Level level, BlockPos pos) {
        net.minecraft.world.level.block.entity.BlockEntity entity = level.getBlockEntity(pos);
        if (entity instanceof PeDeviceBlockEntity device) {
            return device.kind() == PeDeviceKind.COLLECTOR || device.kind() == PeDeviceKind.PEDESTAL;
        }
        return entity instanceof com.shinoow.abyssalcraft.common.blockentity.SacrificialAltarBlockEntity;
    }

    /**
     * 原作 {@code PEUtils.isManipulator}。
     * <p>
     * 本仓 {@code MachineBlockEntity} 也实现了 {@link IEnergyManipulator}（只有能量沉积器这一台有实际语义），
     * 这里必须精确到「雕像 + 能量沉积器」，否则任何机器挨着雕像都会把雕像的供能打断。
     */
    public static boolean isManipulator(Level level, BlockPos pos) {
        net.minecraft.world.level.block.entity.BlockEntity entity = level.getBlockEntity(pos);
        if (entity instanceof com.shinoow.abyssalcraft.common.blockentity.StatueBlockEntity) {
            return true;
        }
        return entity instanceof com.shinoow.abyssalcraft.common.machine.MachineBlockEntity machine
                && machine.kind() == com.shinoow.abyssalcraft.common.machine.MachineKind.ENERGY_DEPOSITIONER;
    }

    /** 原作 {@code PEUtils.checkForAdjacentCollectors}：六面都没有别的收集器才算独立的一台。 */
    public static boolean checkForAdjacentCollectors(Level level, BlockPos pos) {
        for (Direction face : Direction.values()) {
            if (isCollector(level, pos.relative(face))) {
                return false;
            }
        }
        return true;
    }

    /** 原作 {@code PEUtils.checkForAdjacentManipulators}：六面 + 上二格 + 下二格都不能有别的操纵器。 */
    public static boolean checkForAdjacentManipulators(Level level, BlockPos pos) {
        for (Direction face : Direction.values()) {
            if (isManipulator(level, pos.relative(face))) {
                return false;
            }
        }
        return !isManipulator(level, pos.above(2)) && !isManipulator(level, pos.below(2));
    }

    /**
     * 原作 {@code PEUtils.getRangeAmplifiers}：雕像正下方 1~2 格的范围增幅方块数量（0~2），
     * 再加上多方块结构给的范围增幅。
     * <p>
     * 本仓还没有「范围增幅方块」这一族（原作 {@code IEnergyAmplifier} 方块），所以第一段恒为 0，
     * 只把结构增幅那一支补上。
     */
    public static int getRangeAmplifiers(Level level, BlockPos pos, IEnergyManipulator manipulator) {
        int num = 0;
        if (manipulator instanceof IStructureComponent component
                && component.isInMultiblock() && component.getBasePosition() != null
                && level.getBlockEntity(component.getBasePosition()) instanceof IStructureBase core) {
            num += (int) core.getAmplifier(AmplifierType.RANGE);
        }
        return num;
    }

    /**
     * 原作 {@code PEUtils.locateCollectors}：以操纵器为心，x/z 各 {@code 3+boost}、向下 {@code 0..rangeAmp}，
     * <b>跳过中心 5×5 竖井</b>（{@code |x|<=2 && |z|<=2}），最多收 20 台收集器。
     */
    public static void locateCollectors(Level level, BlockPos pos, IEnergyManipulator manipulator) {
        Set<BlockPos> positions = manipulator.getEnergyCollectors();
        positions.clear();

        int rangeAmps = getRangeAmplifiers(level, pos, manipulator);
        int boost = (int) (rangeAmps + manipulator.getAmplifier(AmplifierType.RANGE) / 2.0F);
        int spread = 3 + boost;

        outer:
        for (int x = -spread; x <= spread; x++) {
            for (int y = 0; y <= rangeAmps; y++) {
                for (int z = -spread; z <= spread; z++) {
                    if (x < -2 || x > 2 || z < -2 || z > 2) {
                        if (positions.size() == 20) {
                            break outer;
                        }
                        BlockPos target = new BlockPos(pos.getX() + x, pos.getY() - y, pos.getZ() + z);
                        if (isCollector(level, target)) {
                            positions.add(target);
                        }
                    }
                }
            }
        }
    }

    /** 原作 {@code PEUtils.canStackAcceptPE}：能存 PE 且还没满。 */
    private static boolean canStackAcceptPE(ItemStack stack) {
        return !stack.isEmpty() && ItemPE.accepts(stack) && ItemPE.get(stack) < ItemPE.capacity(stack);
    }

    /** 原作 {@code PEUtils.transferPEToStack}：灌一份 {@code getEnergyQuanta()}，并按激活与否加不稳定度。 */
    private static void transferPEToStack(ItemStack stack, IEnergyManipulator manipulator) {
        if (canStackAcceptPE(stack)) {
            ItemPE.add(stack, manipulator.getEnergyQuanta());
            manipulator.addTolerance(manipulator.isActive() ? 4 : 2);
        }
    }

    /** 原作 {@code EntityUtil.hasNecronomicon}。 */
    public static boolean hasNecronomicon(Player player) {
        for (ItemStack stack : player.getInventory().items) {
            if (stack.is(ACItems.NECRONOMICON.get())) {
                return true;
            }
        }
        return false;
    }

    /**
     * 原作 {@code PEUtils.transferPEToNearbyPlayers}：范围 {@code range} 内**所有**带死灵之书、
     * 且主手/副手拿着能存 PE 物品的玩家，各灌一份 —— 这里没有概率判定，判概率的是调用方的时间节流。
     */
    public static void transferPEToNearbyPlayers(Level level, BlockPos pos, IEnergyManipulator manipulator,
                                                 int range) {
        if (level.isClientSide || !(level instanceof ServerLevel server)) {
            return;
        }
        AABB box = new AABB(net.minecraft.world.phys.Vec3.atLowerCornerOf(pos),
                net.minecraft.world.phys.Vec3.atLowerCornerOf(pos.offset(1, 1, 1))).inflate(range);
        for (Player player : level.getEntitiesOfClass(Player.class, box, PeNetwork::hasNecronomicon)) {
            ItemStack main = player.getItemInHand(InteractionHand.MAIN_HAND);
            ItemStack off = player.getItemInHand(InteractionHand.OFF_HAND);
            if (canStackAcceptPE(main) || canStackAcceptPE(off)) {
                if (manipulator.canTransferPE()) {
                    transferPEToStack(main, manipulator);
                    transferPEToStack(off, manipulator);
                    ACPeStreamFx.spawn(server, pos, player.position());
                }
            }
        }
    }

    /** 原作 {@code PEUtils.transferPEToNearbyDroppedItems}：每件掉落物按 {@code 1/(120-20×持续增幅)} 的概率。 */
    public static void transferPEToNearbyDroppedItems(Level level, BlockPos pos, IEnergyManipulator manipulator,
                                                      int range) {
        if (level.isClientSide || !(level instanceof ServerLevel server)) {
            return;
        }
        AABB box = new AABB(net.minecraft.world.phys.Vec3.atLowerCornerOf(pos),
                net.minecraft.world.phys.Vec3.atLowerCornerOf(pos.offset(1, 1, 1))).inflate(range);
        int bound = Math.max(1, 120 - (int) (20 * manipulator.getAmplifier(AmplifierType.DURATION)));
        for (ItemEntity item : level.getEntitiesOfClass(ItemEntity.class, box,
                e -> canStackAcceptPE(e.getItem()))) {
            if (level.random.nextInt(bound) != 0) {
                continue;
            }
            if (manipulator.canTransferPE()) {
                transferPEToStack(item.getItem(), manipulator);
                ACPeStreamFx.spawn(server, pos, item.position());
            }
        }
    }

    /**
     * 原作 {@code PEUtils.transferPEToCollectors}：对每台已锁定的收集器，若它六面没有别的收集器，
     * 按 {@code 1/(120-20×持续增幅)} 的概率灌一份 {@code getEnergyQuanta()}，不稳定度 +2（未激活 +1）。
     */
    public static void transferPEToCollectors(Level level, BlockPos pos, IEnergyManipulator manipulator) {
        if (level.isClientSide || !(level instanceof ServerLevel server)) {
            return;
        }
        int bound = Math.max(1, 120 - (int) (20 * manipulator.getAmplifier(AmplifierType.DURATION)));
        for (BlockPos collectorPos : manipulator.getEnergyCollectors()) {
            if (!isCollector(level, collectorPos)) {
                continue;
            }
            if (!checkForAdjacentCollectors(level, collectorPos)) {
                continue;
            }
            if (level.random.nextInt(bound) != 0) {
                continue;
            }
            if (level.getBlockEntity(collectorPos) instanceof IEnergyContainer container
                    && container.canAcceptPE() && manipulator.canTransferPE()) {
                container.addEnergy(manipulator.getEnergyQuanta());
                manipulator.addTolerance(manipulator.isActive() ? 2 : 1);
                ACPeStreamFx.spawn(server, pos, collectorPos);
            }
        }
    }
}
