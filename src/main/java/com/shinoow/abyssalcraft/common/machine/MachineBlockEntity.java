package com.shinoow.abyssalcraft.common.machine;

import com.shinoow.abyssalcraft.api.energy.IEnergyContainer;
import com.shinoow.abyssalcraft.api.entity.IOmotholEntity;
import com.shinoow.abyssalcraft.api.entity.IShadowEntity;
import com.shinoow.abyssalcraft.common.energy.ItemPE;
import com.shinoow.abyssalcraft.common.item.ItemStaffOfRending;
import com.shinoow.abyssalcraft.common.world.ACDimensionIds;
import com.shinoow.abyssalcraft.registry.ACEffects;
import com.shinoow.abyssalcraft.registry.ACItems;
import com.shinoow.abyssalcraft.registry.ACBlockEntities;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Mth;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * 机器方块实体（对应原作 37 个 {@code TileEntity*} 的公共部分）。
 * <p>
 * 一台机器 = 物品栏 + PE 存量 + 一条进度条。加工逻辑按 {@link MachineKind} 分派：
 * 结晶/转化走「输入 → 计时 → 产物」，物质化器只吃 PE，能量容器/沉积器负责物品充放能，
 * 酿造台按原版酿造表出药水，研究台不加工（界面只读知识）。
 */
public class MachineBlockEntity extends BlockEntity implements IEnergyContainer, MenuProvider,
        com.shinoow.abyssalcraft.api.energy.IEnergyManipulator {

    private static final int DATA_ENERGY = 0;
    private static final int DATA_PROGRESS = 1;
    private static final int DATA_MAX = 2;
    private static final int DATA_ACTIVE = 3;
    private static final int DATA_SCROLL = 4;
    private static final int DATA_ENTRIES = 5;
    /** 剩余燃烧时间（原作 {@code crystallizerShapeTime} / {@code currentItemBurnTime} 的剩余部分）。 */
    private static final int DATA_BURN = 6;
    /** 当前这份燃料的总燃烧时间（原作 {@code currentItemShapingTime}），GUI 用它算火焰条高度。 */
    private static final int DATA_BURN_TOTAL = 7;
    /** 撕裂基座四类能量在 {@link ContainerData} 里的起始下标（原作 GuiRendingPedestal 的四行数字）。 */
    private static final int DATA_RENDING = 8;

    private final MachineKind kind;
    private final ItemStackHandler items;
    private float energy;
    private int progress;
    private int maxProgress;
    private boolean active;
    private int brewFuel;
    /** 结晶器 / 转化器：当前这份燃料还能烧多少 tick。 */
    private int burnTime;
    /** 结晶器 / 转化器：当前这份燃料烧完总共多少 tick。 */
    private int burnTimeTotal;
    /** 物质化器：上一 tick 的袋子快照，用来判断要不要重铺展示格。 */
    private ItemStack lastBag = ItemStack.EMPTY;
    /** 物质化器展示格滚动到的行（0 = 最上面）。 */
    private int materializeScroll;

    // ---------------------------------------------------------------- 能量沉积器（原作 TileEntityEnergyDepositioner）
    /** 原作 {@code ProcessingTime}：正在转化的石板已经烧了多少 tick（满 200 执行一次）。 */
    private int depositionTime;
    /** 原作 {@code ProcessingStack}：从槽 0 取出来、正在转化的那块灵魂石板。 */
    private ItemStack processingStack = ItemStack.EMPTY;
    /** 原作 {@code Tolerance}（沉积器阈值是 200，雕像才是 100）。 */
    private int depositionTolerance;
    /** 原作 {@code currentAmplifier}。 */
    @Nullable
    private com.shinoow.abyssalcraft.api.energy.AmplifierType depositionAmplifier;
    /** 原作 {@code positions}：沉积器也是能量操纵器，会把 PE 分给锁定的收集器。 */
    private final java.util.Set<BlockPos> depositionCollectors = new java.util.HashSet<>();

    /**
     * 撕裂基座的四类能量（原作 {@code TileEntityRendingPedestal.EnergyType}）：
     * 0 阴影 / 1 深渊 / 2 恐惧 / 3 奥莫索尔。上限依次 200 / 100 / 100 / 100，
     * 攒满就把上限那部分换成一件对应产物放进槽 2~5（原作 {@code update()} 末尾）。
     */
    private final int[] rendingEnergy = new int[4];
    /** 原作 NBT 键：{@code "energy" + EnergyType.name}。 */
    public static final String[] RENDING_NBT_KEYS = {"energyShadow", "energyAbyssal", "energyDread", "energyOmothol"};
    /** 原作 {@code EnergyType.limit}。 */
    public static final int[] RENDING_LIMITS = {200, 100, 100, 100};
    /** 原作 {@code EnergyType.name}（也是法杖上存能量的键名）。 */
    private static final String[] RENDING_STAFF_NAMES = {"Shadow", "Abyssal", "Dread", "Omothol"};
    /** 原作 {@code ticksExisted}：法杖抽能与扫场每 40 tick 一次（不持久化，重载归零）。 */
    private int rendingTicks;

    public final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            if (index >= DATA_RENDING && index < DATA_RENDING + 4) {
                return MachineBlockEntity.this.rendingEnergy[index - DATA_RENDING];
            }
            return switch (index) {
                case DATA_ENERGY -> (int) MachineBlockEntity.this.energy;
                case DATA_PROGRESS -> MachineBlockEntity.this.progress;
                case DATA_MAX -> MachineBlockEntity.this.maxProgress;
                case DATA_SCROLL -> MachineBlockEntity.this.materializeScroll;
                case DATA_ENTRIES -> MachineBlockEntity.this.materializeEntryCount();
                case DATA_BURN -> MachineBlockEntity.this.burnTime;
                case DATA_BURN_TOTAL -> MachineBlockEntity.this.burnTimeTotal;
                default -> MachineBlockEntity.this.active ? 1 : 0;
            };
        }

        @Override
        public void set(int index, int value) {
            if (index >= DATA_RENDING && index < DATA_RENDING + 4) {
                MachineBlockEntity.this.rendingEnergy[index - DATA_RENDING] = value;
                return;
            }
            switch (index) {
                case DATA_ENERGY -> MachineBlockEntity.this.energy = value;
                case DATA_PROGRESS -> MachineBlockEntity.this.progress = value;
                case DATA_MAX -> MachineBlockEntity.this.maxProgress = value;
                case DATA_BURN -> MachineBlockEntity.this.burnTime = value;
                case DATA_BURN_TOTAL -> MachineBlockEntity.this.burnTimeTotal = value;
                default -> MachineBlockEntity.this.active = value != 0;
            }
        }

        @Override
        public int getCount() {
            return 12;
        }
    };

    public MachineBlockEntity(BlockPos pos, BlockState state) {
        super(ACBlockEntities.MACHINE.get(), pos, state);
        this.kind = state.getBlock() instanceof MachineBlock machine ? machine.kind() : MachineKind.CRYSTALLIZER;
        this.items = new ItemStackHandler(this.kind.slotCount()) {
            @Override
            protected void onContentsChanged(int slot) {
                MachineBlockEntity.this.setChanged();
                // 原作 BlockStateTransformer#getActualState 每次渲染都按槽 0 重算 tablet；
                // 1.21 里方块状态必须显式同步，否则叠在上面的石板模型不会出现/消失。
                MachineBlockEntity.this.syncTabletState();
            }

            @Override
            public boolean isItemValid(int slot, ItemStack stack) {
                return switch (MachineBlockEntity.this.kind) {
                    // 结晶器 / 转化器的 slot 1 是燃料槽（原作 isItemValidForSlot: par1 == 1 -> isItemFuel）
                    case CRYSTALLIZER, TRANSMUTATOR -> slot == MachineBlockEntity.this.kind.fuelSlot()
                            ? MachineBlockEntity.this.kind.fuelBurnTime(stack) > 0
                            : slot < MachineBlockEntity.this.kind.inputCount();
                    case MATERIALIZER -> slot >= MachineBlockEntity.this.kind.firstExtra();
                    case BREWING_STAND -> slot >= MachineBlockEntity.this.kind.firstExtra();
                    default -> slot >= MachineBlockEntity.this.kind.firstInput()
                            && slot < MachineBlockEntity.this.kind.firstOutput();
                };
            }

            @Override
            public ItemStack extractItem(int slot, int amount, boolean simulate) {
                // 物质化器的展示格：取走一件 = 用水晶袋里的晶体换一件（原作 SlotMaterializer）
                if (MachineBlockEntity.this.kind == MachineKind.MATERIALIZER
                        && slot >= MachineBlockEntity.this.kind.firstOutput()
                        && slot < MachineBlockEntity.this.kind.firstOutput()
                                + MachineBlockEntity.this.kind.outputCount()) {
                    ItemStack shown = getStackInSlot(slot);
                    if (shown.isEmpty() || amount <= 0) {
                        return ItemStack.EMPTY;
                    }
                    ItemStack bag = getStackInSlot(MachineBlockEntity.this.kind.firstExtra());
                    ItemStack out = shown.copy();
                    out.setCount(Math.min(amount, shown.getCount()));
                    if (!com.shinoow.abyssalcraft.api.recipe.MachineRecipeTable.canMaterialize(out, bag)) {
                        return ItemStack.EMPTY;
                    }
                    if (!simulate) {
                        ItemStack bagCopy = bag.copy();
                        com.shinoow.abyssalcraft.api.recipe.MachineRecipeTable.consumeFor(out, bagCopy);
                        setStackInSlot(MachineBlockEntity.this.kind.firstExtra(), bagCopy);
                        MachineBlockEntity.this.setChanged();
                    }
                    return out;
                }
                return super.extractItem(slot, amount, simulate);
            }

            /**
             * 老存档里的物品栏槽位数可能和现在的布局不一样（物质化器展示格从 12 扩到 18 时就会这样）。
             * NeoForge 默认按存档里的 {@code Size} 直接把整个物品栏缩水，之后再访问新槽位就越界崩服，
             * 所以这里强制按当前布局的槽位数反序列化，越界物品丢弃。
             */
            @Override
            public void deserializeNBT(net.minecraft.core.HolderLookup.Provider provider,
                    net.minecraft.nbt.CompoundTag tag) {
                net.minecraft.nbt.CompoundTag copy = tag.copy();
                net.minecraft.nbt.ListTag kept = new net.minecraft.nbt.ListTag();
                net.minecraft.nbt.ListTag stored = copy.getList("Items", net.minecraft.nbt.Tag.TAG_COMPOUND);
                int slots = this.getSlots();
                for (int i = 0; i < stored.size(); ++i) {
                    net.minecraft.nbt.CompoundTag entry = stored.getCompound(i);
                    if (entry.getInt("Slot") < slots) {
                        kept.add(entry);
                    }
                }
                copy.put("Items", kept);
                copy.putInt("Size", slots);
                super.deserializeNBT(provider, copy);
            }
        };
        this.maxProgress = this.kind.ticks();
    }

    public MachineKind kind() {
        return this.kind;
    }

    public ItemStackHandler items() {
        return this.items;
    }

    /** 撕裂基座四类能量的读/写（0 阴影 / 1 深渊 / 2 恐惧 / 3 奥莫索尔）。 */
    public int rendingEnergy(int type) {
        return this.rendingEnergy[type];
    }

    public void setRendingEnergy(int type, int amount) {
        this.rendingEnergy[type] = amount;
    }

    // ---------------------------------------------------------------- PE

    @Override
    public float getContainedEnergy() {
        return this.energy;
    }

    @Override
    public int getMaxEnergy() {
        if (this.getBlockState().getBlock() instanceof com.shinoow.abyssalcraft.common.energy.PeCapacitySource src
                && src.peCapacity() > 0) {
            return Math.max(1, src.peCapacity());
        }
        return Math.max(1, this.kind.peCapacity());
    }

    @Override
    public void setEnergy(float value) {
        float clamped = Mth.clamp(value, 0.0F, this.getMaxEnergy());
        if (clamped != this.energy) {
            this.energy = clamped;
        }
    }

    // ---------------------------------------------------------------- 能量操纵器（仅沉积器）

    /**
     * 本仓只有「能量沉积器」这一台机器同时是能量操纵器（原作 {@code TileEntityEnergyDepositioner
     * implements IEnergyManipulator}）。其余机器的这几个方法都走默认值，不参与 PE 分派。
     */
    private boolean isDepositioner() {
        return this.kind == MachineKind.ENERGY_DEPOSITIONER;
    }

    @Override
    public boolean isActive() {
        return this.isDepositioner() && this.depositionAmplifier != null;
    }

    @Override
    public void setActive(com.shinoow.abyssalcraft.api.energy.AmplifierType amplifier,
                          @Nullable com.shinoow.abyssalcraft.api.energy.DeityType deity) {
        if (this.isDepositioner() && !this.isActive()) {
            this.setActiveAmplifier(amplifier);
        }
    }

    @Override
    public void setActiveAmplifier(@Nullable com.shinoow.abyssalcraft.api.energy.AmplifierType amplifier) {
        if (this.isDepositioner() && this.depositionAmplifier != amplifier) {
            this.depositionAmplifier = amplifier;
            this.setChanged();
        }
    }

    @Override
    public void setActiveDeity(@Nullable com.shinoow.abyssalcraft.api.energy.DeityType deity) {
        // 原作沉积器没有神祇概念（getDeity 恒 null、setActiveDeity 空实现）
    }

    @Override
    @Nullable
    public com.shinoow.abyssalcraft.api.energy.DeityType getActiveDeity() {
        return null;
    }

    @Override
    @Nullable
    public com.shinoow.abyssalcraft.api.energy.DeityType getDeity() {
        return null;
    }

    @Override
    @Nullable
    public com.shinoow.abyssalcraft.api.energy.AmplifierType getActiveAmplifier() {
        return this.depositionAmplifier;
    }

    /** 原作沉积器的增幅是固定值、不分神祇：持续 2 / 力量 1.5 / 范围 4。 */
    @Override
    public float getAmplifier(com.shinoow.abyssalcraft.api.energy.AmplifierType type) {
        if (!this.isDepositioner() || type != this.depositionAmplifier) {
            return 0.0F;
        }
        return switch (type) {
            case DURATION -> 2.0F;
            case POWER -> 1.5F;
            case RANGE -> 4.0F;
        };
    }

    @Override
    public void addTolerance(int amount) {
        if (this.isDepositioner()) {
            this.depositionTolerance += amount;
        }
    }

    @Override
    public int getTolerance() {
        return this.depositionTolerance;
    }

    /**
     * 原作 {@code getEnergyQuanta}：激活时 {@code 20 × max(力量增幅,1)}、否则 15，**并且直接从内部缓冲里扣** ——
     * 沉积器给收集器/玩家的每一份 PE 都是它自己转化出来的那点存货。
     */
    @Override
    public float getEnergyQuanta() {
        if (!this.isDepositioner()) {
            return 5.0F;
        }
        float quanta = this.isActive()
                ? 20.0F * Math.max(this.getAmplifier(com.shinoow.abyssalcraft.api.energy.AmplifierType.POWER), 1.0F)
                : 15.0F;
        if (quanta < this.energy) {
            this.energy -= quanta;
            this.setChanged();
            return quanta;
        }
        float rest = this.energy;
        this.energy = 0.0F;
        this.setChanged();
        return rest;
    }

    @Override
    public boolean canTransferPE() {
        return this.isDepositioner() && this.energy > 0.0F;
    }

    @Override
    public void disrupt() {
        if (this.isDepositioner()) {
            this.depositionTolerance = 0;
            this.setChanged();
            // 原作 TileEntityEnergyDepositioner#disrupt：未禁扰乱时随机挑一个神祇打一条扰乱
            // （和雕像不同，沉积器没有自己的神祇，所以是从全部神祇里随便挑一个）。
            if (this.level instanceof net.minecraft.server.level.ServerLevel serverLevel
                    && !com.shinoow.abyssalcraft.config.ACConfig.NO_DISRUPTIONS.get()) {
                com.shinoow.abyssalcraft.api.energy.DeityType[] deities =
                        com.shinoow.abyssalcraft.api.energy.DeityType.values();
                com.shinoow.abyssalcraft.api.energy.DeityType deity =
                        deities[serverLevel.getRandom().nextInt(deities.length)];
                java.util.List<net.minecraft.server.level.ServerPlayer> nearby = serverLevel.getEntitiesOfClass(
                        net.minecraft.server.level.ServerPlayer.class,
                        net.minecraft.world.phys.AABB.encapsulatingFullBlocks(this.worldPosition, this.worldPosition)
                                .inflate(16));
                com.shinoow.abyssalcraft.api.energy.disruption.DisruptionHandler.instance()
                        .generateDisruption(deity, serverLevel, this.worldPosition, nearby);
            }
        }
    }

    @Override
    public java.util.Set<BlockPos> getEnergyCollectors() {
        return this.depositionCollectors;
    }

    // ---------------------------------------------------------------- 存档

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("Items", this.items.serializeNBT(registries));
        tag.putFloat("Pe", this.energy);
        tag.putInt("Progress", this.progress);
        tag.putBoolean("Active", this.active);
        tag.putInt("BrewFuel", this.brewFuel);
        tag.putInt("Mode", this.mode);
        tag.putInt("BurnTime", this.burnTime);
        tag.putInt("BurnTimeTotal", this.burnTimeTotal);
        for (int type = 0; type < 4; ++type) {
            tag.putInt(RENDING_NBT_KEYS[type], this.rendingEnergy[type]);
        }
        tag.putInt("ProcessingTime", this.depositionTime);
        tag.put("ProcessingStack", this.processingStack.saveOptional(registries));
        tag.putInt("Tolerance", this.depositionTolerance);
        if (this.depositionAmplifier != null) {
            tag.putString("ActiveAmplifier", this.depositionAmplifier.name());
        }
        long[] collectors = new long[this.depositionCollectors.size()];
        int index = 0;
        for (BlockPos pos : this.depositionCollectors) {
            collectors[index++] = pos.asLong();
        }
        tag.putLongArray("Collectors", collectors);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.items.deserializeNBT(registries, tag.getCompound("Items"));
        this.energy = tag.getFloat("Pe");
        this.progress = tag.getInt("Progress");
        this.active = tag.getBoolean("Active");
        this.brewFuel = tag.getInt("BrewFuel");
        this.mode = tag.getInt("Mode");
        this.burnTime = tag.getInt("BurnTime");
        this.burnTimeTotal = tag.getInt("BurnTimeTotal");
        for (int type = 0; type < 4; ++type) {
            this.rendingEnergy[type] = tag.getInt(RENDING_NBT_KEYS[type]);
        }
        this.depositionTime = tag.getInt("ProcessingTime");
        this.processingStack = ItemStack.parseOptional(registries, tag.getCompound("ProcessingStack"));
        this.depositionTolerance = tag.getInt("Tolerance");
        this.depositionAmplifier = tag.contains("ActiveAmplifier")
                ? readAmplifier(tag.getString("ActiveAmplifier")) : null;
        this.depositionCollectors.clear();
        for (long packed : tag.getLongArray("Collectors")) {
            this.depositionCollectors.add(BlockPos.of(packed));
        }
    }

    @Nullable
    private static com.shinoow.abyssalcraft.api.energy.AmplifierType readAmplifier(String name) {
        try {
            return com.shinoow.abyssalcraft.api.energy.AmplifierType.valueOf(name);
        } catch (IllegalArgumentException exception) {
            return null;
        }
    }

    // ---------------------------------------------------------------- 菜单

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.abyssalcraft." + this.kind.id());
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory inventory, Player player) {
        return new MachineMenu(containerId, inventory, this);
    }

    // ---------------------------------------------------------------- tick

    public static void serverTick(Level level, BlockPos pos, BlockState state, MachineBlockEntity machine) {
        if (machine.kind.usesPe() && !level.isClientSide()
                && com.shinoow.abyssalcraft.common.energy.EnergyDisruption.isDisrupted(level, pos)) {
            machine.active = false;
            return;
        }
        if (level.isClientSide) {
            return;
        }
        boolean wasActive = machine.active;
        switch (machine.kind) {
            case CRYSTALLIZER, TRANSMUTATOR -> machine.tickProcessor();
            case MATERIALIZER -> machine.tickMaterializer();
            case ENERGY_CONTAINER -> machine.tickEnergyContainer();
            case ENERGY_DEPOSITIONER -> machine.tickDepositioner();
            case BREWING_STAND -> machine.tickBrewing();
            case STATE_TRANSFORMER -> machine.tickStateTransformer();
            case RENDING_PEDESTAL -> machine.tickRendingPedestal();
            default -> machine.active = false;
        }
        if (wasActive != machine.active) {
            level.setBlock(pos, state.setValue(MachineBlock.ACTIVE, machine.active), 3);
            machine.setChanged();
        }
    }

    private void tickProcessor() {
        if (this.kind.usesFuel()) {
            this.tickFuelProcessor();
            return;
        }
        if (this.progress > 0) {
            --this.progress;
            this.active = true;
            if (this.progress == 0) {
                this.finishProcessing();
            }
            return;
        }
        ItemStack input = this.items.getStackInSlot(0);
        List<ItemStack> results = this.kind.findResults(input);
        if (results.isEmpty() || !this.canOutput(results)) {
            this.active = false;
            return;
        }
        if (this.kind.usesPe() && this.energy < this.kind.peCost()) {
            this.active = false;
            return;
        }
        this.consumeEnergy(this.kind.peCost());
        this.progress = this.kind.ticks();
        this.maxProgress = this.kind.ticks();
        this.active = true;
    }

    /**
     * 结晶器 / 转化器的原作主循环（{@code TileEntityCrystallizer#update} / {@code TileEntityTransmutator#update}）：
     * <ol>
     *   <li>每 tick 先把剩余燃烧时间减 1；</li>
     *   <li>烧完且当前能开工时，从燃料槽（slot 1）取一件燃料，按 {@link MachineKind#fuelBurnTime} 换燃烧时间；</li>
     *   <li>还有火、且能开工，就把进度加 1；进度满 {@code ticks()} 出一批产物；</li>
     *   <li>没火或做不了时进度清零（原作 {@code else crystallizerFormTime = 0}）。</li>
     * </ol>
     * 与 PE 通路互斥：这两台机器不扣任何位能。
     */
    private void tickFuelProcessor() {
        if (this.burnTime > 0) {
            --this.burnTime;
        }
        ItemStack input = this.items.getStackInSlot(0);
        List<ItemStack> results = this.kind.findResults(input);
        boolean canWork = !results.isEmpty() && this.canOutput(results);

        if (this.burnTime <= 0 && canWork) {
            int slot = this.kind.fuelSlot();
            ItemStack fuel = this.items.getStackInSlot(slot);
            int burn = this.kind.fuelBurnTime(fuel);
            if (burn > 0) {
                this.items.extractItem(slot, 1, false);
                this.burnTime = burn;
                this.burnTimeTotal = burn;
                this.setChanged();
            }
        }

        if (this.burnTime > 0 && canWork) {
            ++this.progress;
            this.maxProgress = this.kind.ticks();
            this.active = true;
            if (this.progress >= this.kind.ticks()) {
                this.progress = 0;
                this.finishProcessing();
            }
        } else {
            this.progress = 0;
            this.active = false;
        }
    }

    private void finishProcessing() {
        ItemStack input = this.items.getStackInSlot(0);
        List<ItemStack> results = this.kind.findResults(input);
        if (results.isEmpty() || !this.canOutput(results)) {
            return;
        }
        this.items.extractItem(0, 1, false);
        this.insertOutputs(results);
        this.active = false;
        this.setChanged();
    }

    private boolean canOutput(List<ItemStack> results) {
        for (ItemStack result : results) {
            if (!this.canOutput(result)) {
                return false;
            }
        }
        return true;
    }

    private boolean canOutput(ItemStack result) {
        for (int i = this.kind.firstOutput(); i < this.kind.firstOutput() + this.kind.outputCount(); ++i) {
            ItemStack slot = this.items.getStackInSlot(i);
            if (slot.isEmpty()) {
                return true;
            }
            if (ItemStack.isSameItemSameComponents(slot, result)
                    && slot.getCount() + result.getCount() <= slot.getMaxStackSize()) {
                return true;
            }
        }
        return false;
    }

    private void insertOutputs(List<ItemStack> results) {
        for (ItemStack result : results) {
            this.insertOutput(result);
        }
    }

    private void insertOutput(ItemStack result) {
        for (int i = this.kind.firstOutput(); i < this.kind.firstOutput() + this.kind.outputCount(); ++i) {
            ItemStack slot = this.items.getStackInSlot(i);
            if (slot.isEmpty()) {
                this.items.setStackInSlot(i, result);
                return;
            }
            if (ItemStack.isSameItemSameComponents(slot, result)) {
                slot.grow(result.getCount());
                this.items.setStackInSlot(i, slot);
                return;
            }
        }
    }

    /**
     * 物质化器（原作 {@code TileEntityMaterializer#refreshRecipes}）：袋子内容一变就把展示格重新铺一遍，
     * 展示的不是产物而是「菜单」——取走一件时由 {@link #extractItem} 扣掉配方要求的晶体。
     */
    private void tickMaterializer() {
        if (this.kind.firstExtra() >= this.items.getSlots()) {
            return;
        }
        ItemStack bag = this.items.getStackInSlot(this.kind.firstExtra());
        if (!ItemStack.matches(bag, this.lastBag)) {
            this.lastBag = bag.copy();
            this.refreshMaterializerDisplay();
        }
        this.active = false;
    }

    /** 物质化器当前可物质化的条目总数（界面用来决定滚动条是否可用）。 */
    public int materializeEntryCount() {
        return com.shinoow.abyssalcraft.api.recipe.MachineRecipeTable
                .materializable(this.items.getStackInSlot(this.kind.firstExtra())).size();
    }

    /** 可视行数（原作 6×3 展示格 = 3 行）。 */
    public int materializeRows() {
        return Math.max(1, this.kind.outputCount() / 6);
    }

    public int materializeScroll() {
        return this.materializeScroll;
    }

    /** 滚轮：正数往下（原作 {@code Scrollbar#wheel}）。 */
    public void scrollMaterializer(int delta) {
        int rows = Math.max(1, (this.materializeEntryCount() + 5) / 6);
        int max = Math.max(0, rows - this.materializeRows());
        int next = Mth.clamp(this.materializeScroll + delta, 0, max);
        if (next != this.materializeScroll) {
            this.materializeScroll = next;
            this.lastBag = ItemStack.EMPTY; // 强制重铺窗口
            this.refreshMaterializerDisplay();
            this.setChanged();
        }
    }

    private void refreshMaterializerDisplay() {
        int start = this.kind.firstOutput();
        int end = start + this.kind.outputCount();
        List<ItemStack> available = com.shinoow.abyssalcraft.api.recipe.MachineRecipeTable
                .materializable(this.items.getStackInSlot(this.kind.firstExtra()));
        int rows = Math.max(1, (available.size() + 5) / 6);
        this.materializeScroll = Mth.clamp(this.materializeScroll, 0, Math.max(0, rows - this.materializeRows()));
        int from = this.materializeScroll * 6;
        boolean changed = false;
        for (int i = start; i < end; ++i) {
            int index = from + (i - start);
            ItemStack wanted = index < available.size()
                    ? available.get(index).copy() : ItemStack.EMPTY;
            if (!ItemStack.matches(this.items.getStackInSlot(i), wanted)) {
                this.items.setStackInSlot(i, wanted);
                changed = true;
            }
        }
        if (changed) {
            this.setChanged();
        }
    }

    /**
     * 能量容器（原作 {@code TileEntityEnergyContainer#update}）：**两个槽每 tick 各处理一次、互不排斥**，
     * 速率都是 20 ——
     * <pre>
     * PEUtils.transferPEToContainer(slot0, this, 20);   // 物品 → 容器
     * PEUtils.transferPEFromContainer(slot1, this, 20);  // 容器 → 物品
     * </pre>
     * 之前这里是「左槽 200/tick、右槽 200/tick，且左边有活就不管右边」，速率快 10 倍还互斥。
     */
    private void tickEnergyContainer() {
        boolean worked = false;

        // 槽 0：物品 → 容器（20/tick）
        ItemStack drainSlot = this.items.getStackInSlot(0);
        if (!drainSlot.isEmpty() && this.energy < this.getMaxEnergy()) {
            float taken = ItemPE.drain(drainSlot, Math.min(20.0F, this.getMaxEnergy() - this.energy));
            if (taken > 0.0F) {
                this.energy += taken;
                this.items.setStackInSlot(0, drainSlot);
                worked = true;
            }
        }

        // 槽 1：容器 → 物品（20/tick）
        ItemStack chargeSlot = this.items.getStackInSlot(1);
        if (!chargeSlot.isEmpty() && this.energy > 0) {
            float moved = Math.min(20.0F, this.energy);
            float overflow = ItemPE.add(chargeSlot, moved);
            float used = moved - overflow;
            if (used > 0.0F) {
                this.energy -= used;
                this.items.setStackInSlot(1, chargeSlot);
                worked = true;
            }
        }

        this.active = worked;
    }

    /**
     * 能量沉积器（原作 {@code TileEntityEnergyDepositioner#update}）。
     * <p>
     * <b>它不是给石板充电的机器</b>：塞进一块「未诅咒、且带物品清单」的灵魂石板后，机器每 tick 从这块石板
     * 里抽 {@code PotEnergy / 200} 存进自己的内部缓冲，满 <b>200 tick</b> 就把 9×9 范围里的原版石头/木头/石砖族
     * 换成黑暗之地对应方块、并把每一柱的群系改写成黑暗之地；结束时清掉石板的物品清单与能量、
     * 按 {@code rand < n/289} 决定要不要诅咒它，产物进槽 1。另外它自己也是能量操纵器，
     * 会按距离给附近锁定的收集器分 PE。
     * <p>
     * 之前这里是「把 PE 压进输入槽物品、充满后诅咒并挪到输出槽、400/tick」，和原作完全不是一件事。
     */
    private void tickDepositioner() {
        if (this.level == null) {
            this.active = false;
            return;
        }

        // 1) 有增幅时冒传送门粒子（原作 spawnParticle(PORTAL) 每 tick），没有就清掉增幅数据
        if (this.isActive()) {
            if (this.level instanceof net.minecraft.server.level.ServerLevel server) {
                server.sendParticles(net.minecraft.core.particles.ParticleTypes.PORTAL,
                        this.worldPosition.getX() + 0.5D, this.worldPosition.getY() + 0.9D,
                        this.worldPosition.getZ() + 0.5D, 1, 0.0D, 0.0D, 0.0D, 0.0D);
            }
        } else if (this.depositionAmplifier != null) {
            this.depositionAmplifier = null;
            this.setChanged();
        }

        boolean flag = false;

        // 2) 转化进度
        if (this.canProcess()) {
            ++this.depositionTime;
            this.energy += this.drainPEFromInput();
            if (this.energy > 10_000.0F) {
                this.energy = 10_000.0F;
            }
            if (this.depositionTime == 200) {
                this.depositionTime = 0;
                this.processItem();
                flag = true;
            }
        } else {
            this.depositionTime = 0;
        }
        if (flag) {
            this.setChanged();
        }

        // 3) 作为能量操纵器给收集器分 PE（原作 200 tick 重新定位一次）
        if (com.shinoow.abyssalcraft.common.energy.PeNetwork.checkForAdjacentManipulators(this.level, this.worldPosition)) {
            if (this.level.getGameTime() % 200L == 0L) {
                com.shinoow.abyssalcraft.common.energy.PeNetwork.locateCollectors(
                        this.level, this.worldPosition, this);
            }
            com.shinoow.abyssalcraft.common.energy.PeNetwork.transferPEToCollectors(
                    this.level, this.worldPosition, this);
        }

        if (this.depositionTolerance >= 200) {
            this.disrupt();
        }

        this.active = !this.processingStack.isEmpty();
    }

    /** 原作 {@code canProcess}：手里有活就继续；否则把槽 0 里「未诅咒且带物品清单」的石板取出来开工。 */
    private boolean canProcess() {
        if (!this.processingStack.isEmpty()) {
            return true;
        }
        ItemStack input = this.items.getStackInSlot(0);
        if (input.isEmpty()) {
            return false;
        }
        if (input.getItem() == com.shinoow.abyssalcraft.registry.ACItems.STONE_TABLET.get()
                && !com.shinoow.abyssalcraft.common.item.ItemStoneTablet.isCursed(input)
                && com.shinoow.abyssalcraft.common.item.ItemStoneTablet.hasInventory(input)) {
            this.processingStack = input.copy();
            this.items.setStackInSlot(0, ItemStack.EMPTY);
        }
        return !this.processingStack.isEmpty();
    }

    /** 原作 {@code drainPEFromInput}：这块石板存的 PE 分 200 tick 抽完。 */
    private float drainPEFromInput() {
        if (this.processingStack.isEmpty()) {
            return 0.0F;
        }
        float stored = this.processingStack.getOrDefault(
                com.shinoow.abyssalcraft.registry.ACDataComponents.TABLET_POT_ENERGY.get(), 0.0F);
        return stored / 200.0F;
    }

    /**
     * 原作 {@code processItem}：统计 9×9 里「还不是黑暗之地」的柱数 n，逐柱按 {@code rand(289) > n} 跳过，
     * 没跳过就把整柱换成黑暗之地对应方块并改写群系；最后按 {@code rand < n/289} 诅咒石板。
     */
    private void processItem() {
        if (!(this.level instanceof net.minecraft.server.level.ServerLevel server)) {
            return;
        }
        float n = 0.0F;
        java.util.List<BlockPos> columns = new java.util.ArrayList<>();
        int baseX = this.worldPosition.getX();
        int baseY = this.worldPosition.getY();
        int baseZ = this.worldPosition.getZ();

        for (int x = baseX - 8; x < baseX + 9; x++) {
            for (int z = baseZ - 8; z < baseZ + 9; z++) {
                net.minecraft.core.Holder<net.minecraft.world.level.biome.Biome> biome =
                        server.getNoiseBiome(x >> 2, baseY >> 2, z >> 2);
                if (isDarklandsBiome(biome)) {
                    n++;
                    continue;
                }
                columns.add(new BlockPos(x, baseY, z));
            }
        }

        net.minecraft.core.Holder<net.minecraft.world.level.biome.Biome> darklands =
                com.shinoow.abyssalcraft.common.ritual.RitualClimate.biome(server, "darklands_plains");

        for (BlockPos column : columns) {
            if (server.random.nextInt(289) > n) {
                continue;
            }
            n++;
            com.shinoow.abyssalcraft.common.ritual.RitualClimate.convertColumn(
                    server, column, MachineBlockEntity::depositionMap);
            com.shinoow.abyssalcraft.common.ritual.RitualClimate.setBiome(server, column, darklands);
        }

        // 收尾：清清单与能量、按概率诅咒、产物进槽 1
        if (!this.processingStack.isEmpty()) {
            ItemStack stack = this.processingStack;
            stack.remove(com.shinoow.abyssalcraft.registry.ACDataComponents.TABLET_ITEMS.get());
            stack.remove(com.shinoow.abyssalcraft.registry.ACDataComponents.TABLET_POT_ENERGY.get());
            if (server.random.nextFloat() < n / 289.0F) {
                com.shinoow.abyssalcraft.common.item.ItemStoneTablet.setCursed(stack);
            }
            this.items.setStackInSlot(1, stack);
            this.processingStack = ItemStack.EMPTY;
        }
    }

    /** 原作 {@code world.getBiome(pos) instanceof IDarklandsBiome}：本仓四个黑暗之之子群系。 */
    private static boolean isDarklandsBiome(net.minecraft.core.Holder<net.minecraft.world.level.biome.Biome> holder) {
        return com.shinoow.abyssalcraft.common.ritual.RitualClimate.is(holder,
                "darklands", "darklands_plains", "darklands_forest", "darklands_hills", "darklands_mountains");
    }

    /**
     * 原作 {@code processItem} 里那张方块替换表。原作用 {@code getDefaultState()} 后再逐个带属性，
     * 这里统一走 {@code copyProperties}：同名的 {@code half}/{@code facing}/{@code axis} 会自动跟过去。
     */
    @Nullable
    private static BlockState depositionMap(BlockState state) {
        if (state.is(net.minecraft.world.level.block.Blocks.STONE)) {
            return com.shinoow.abyssalcraft.registry.ACBlocks.DARKSTONE.get().defaultBlockState();
        }
        if (state.is(net.minecraft.world.level.block.Blocks.OAK_LEAVES)) {
            return com.shinoow.abyssalcraft.common.ritual.RitualClimate.copyProperties(state,
                    com.shinoow.abyssalcraft.registry.ACBlocks.DARKLANDS_OAK_LEAVES.get().defaultBlockState());
        }
        if (state.is(net.minecraft.world.level.block.Blocks.OAK_LOG)) {
            return com.shinoow.abyssalcraft.common.ritual.RitualClimate.copyProperties(state,
                    com.shinoow.abyssalcraft.registry.ACBlocks.DARKLANDS_OAK_LOG.get().defaultBlockState());
        }
        if (state.is(net.minecraft.world.level.block.Blocks.COBBLESTONE)) {
            return com.shinoow.abyssalcraft.registry.ACBlocks.DARKSTONE_COBBLESTONE.get().defaultBlockState();
        }
        if (state.is(net.minecraft.world.level.block.Blocks.CHISELED_STONE_BRICKS)) {
            return com.shinoow.abyssalcraft.registry.ACBlocks.CHISELED_DARKSTONE_BRICK.get().defaultBlockState();
        }
        if (state.is(net.minecraft.world.level.block.Blocks.CRACKED_STONE_BRICKS)) {
            return com.shinoow.abyssalcraft.registry.ACBlocks.CRACKED_DARKSTONE_BRICK.get().defaultBlockState();
        }
        if (state.is(net.minecraft.world.level.block.Blocks.STONE_BRICKS)) {
            return com.shinoow.abyssalcraft.registry.ACBlocks.DARKSTONE_BRICK.get().defaultBlockState();
        }
        if (state.is(net.minecraft.world.level.block.Blocks.COBBLESTONE_WALL)) {
            return com.shinoow.abyssalcraft.common.ritual.RitualClimate.copyProperties(state,
                    com.shinoow.abyssalcraft.registry.ACBlocks.DARKSTONE_COBBLESTONE_WALL.get().defaultBlockState());
        }
        if (state.is(com.shinoow.abyssalcraft.registry.ACBlocks.RITUAL_ALTAR.get())) {
            return com.shinoow.abyssalcraft.registry.ACBlocks.RITUAL_ALTAR_DARKSTONE.get().defaultBlockState();
        }
        if (state.is(com.shinoow.abyssalcraft.registry.ACBlocks.RITUAL_PEDESTAL.get())) {
            return com.shinoow.abyssalcraft.registry.ACBlocks.RITUAL_PEDESTAL_DARKSTONE.get().defaultBlockState();
        }
        // 原作 SMOOTHBRICK 变体的石台阶 → 黑暗石砖台阶
        if (state.is(net.minecraft.world.level.block.Blocks.SMOOTH_STONE_SLAB)) {
            return com.shinoow.abyssalcraft.common.ritual.RitualClimate.copyProperties(state,
                    com.shinoow.abyssalcraft.registry.ACBlocks.DARKSTONE_BRICK_SLAB.get().defaultBlockState());
        }
        if (state.is(net.minecraft.world.level.block.Blocks.COBBLESTONE_SLAB)) {
            return com.shinoow.abyssalcraft.common.ritual.RitualClimate.copyProperties(state,
                    com.shinoow.abyssalcraft.registry.ACBlocks.DARKSTONE_COBBLESTONE_SLAB.get().defaultBlockState());
        }
        if (state.is(net.minecraft.world.level.block.Blocks.STONE_SLAB)) {
            // 1.21 的「双石台阶」就是 stone_slab[type=double]，copyProperties 会把 type 带过去
            return com.shinoow.abyssalcraft.common.ritual.RitualClimate.copyProperties(state,
                    com.shinoow.abyssalcraft.registry.ACBlocks.DARKSTONE_SLAB.get().defaultBlockState());
        }
        if (state.is(net.minecraft.world.level.block.Blocks.STONE_BRICK_STAIRS)) {
            return com.shinoow.abyssalcraft.common.ritual.RitualClimate.copyProperties(state,
                    com.shinoow.abyssalcraft.registry.ACBlocks.DARKSTONE_BRICK_STAIRS.get().defaultBlockState());
        }
        if (state.is(net.minecraft.world.level.block.Blocks.STONE_STAIRS)) {
            return com.shinoow.abyssalcraft.common.ritual.RitualClimate.copyProperties(state,
                    com.shinoow.abyssalcraft.registry.ACBlocks.DARKSTONE_COBBLESTONE_STAIRS.get().defaultBlockState());
        }
        if (state.is(net.minecraft.world.level.block.Blocks.OAK_PLANKS)) {
            return com.shinoow.abyssalcraft.registry.ACBlocks.DARKLANDS_OAK_PLANKS.get().defaultBlockState();
        }
        if (state.is(net.minecraft.world.level.block.Blocks.OAK_STAIRS)) {
            return com.shinoow.abyssalcraft.common.ritual.RitualClimate.copyProperties(state,
                    com.shinoow.abyssalcraft.registry.ACBlocks.DARKLANDS_OAK_STAIRS.get().defaultBlockState());
        }
        if (state.is(net.minecraft.world.level.block.Blocks.OAK_SLAB)) {
            return com.shinoow.abyssalcraft.common.ritual.RitualClimate.copyProperties(state,
                    com.shinoow.abyssalcraft.registry.ACBlocks.DARKLANDS_OAK_SLAB.get().defaultBlockState());
        }
        if (state.is(net.minecraft.world.level.block.Blocks.OAK_FENCE)) {
            return com.shinoow.abyssalcraft.common.ritual.RitualClimate.copyProperties(state,
                    com.shinoow.abyssalcraft.registry.ACBlocks.DARKLANDS_OAK_FENCE.get().defaultBlockState());
        }
        return null;
    }

    /** 连续酿造：燃料槽每格顶 20 次；一次处理全部可酿的药水位。 */
    private void tickBrewing() {
        if (this.brewFuel <= 0) {
            ItemStack fuel = this.items.getStackInSlot(7);
            if (fuel.is(Items.BLAZE_POWDER)) {
                fuel.shrink(1);
                this.items.setStackInSlot(7, fuel);
                this.brewFuel += 20;
            }
        }
        if (this.progress > 0) {
            --this.progress;
            this.active = true;
            if (this.progress == 0) {
                this.finishBrewing();
            }
            return;
        }
        if (this.brewFuel <= 0 || this.items.getStackInSlot(6).isEmpty() || !this.hasBrewCandidate()) {
            this.active = false;
            return;
        }
        this.progress = this.kind.ticks();
        this.maxProgress = this.kind.ticks();
        this.active = true;
    }

    private boolean hasBrewCandidate() {
        ItemStack ingredient = this.items.getStackInSlot(6);
        for (int i = 0; i < 3; ++i) {
            if (!this.kind.brew(this.items.getStackInSlot(i), ingredient).isEmpty()) {
                return true;
            }
        }
        return false;
    }

    private void finishBrewing() {
        ItemStack ingredient = this.items.getStackInSlot(6);
        boolean brewed = false;
        for (int i = 0; i < 3; ++i) {
            ItemStack potion = this.items.getStackInSlot(i);
            ItemStack result = this.kind.brew(potion, ingredient);
            if (result.isEmpty()) {
                continue;
            }
            for (int out = 3; out < 6; ++out) {
                ItemStack slot = this.items.getStackInSlot(out);
                if (slot.isEmpty()) {
                    this.items.setStackInSlot(out, result);
                    brewed = true;
                    break;
                }
                if (ItemStack.isSameItemSameComponents(slot, result) && slot.getCount() < slot.getMaxStackSize()) {
                    slot.grow(1);
                    this.items.setStackInSlot(out, slot);
                    brewed = true;
                    break;
                }
            }
            if (brewed) {
                potion.shrink(1);
                this.items.setStackInSlot(i, potion);
                ingredient.shrink(1);
                this.items.setStackInSlot(6, ingredient);
                --this.brewFuel;
                break;
            }
        }
        this.active = false;
        this.setChanged();
    }

    // ---------------------------------------------------------------- 状态转换器 / 撕裂基座

    /** 状态转换器方向：0 = 网格写入石板，1 = 石板还原到网格（原作靠界面按钮切换）。 */
    private int mode;

    public int mode() {
        return this.mode;
    }

    public void toggleMode() {
        this.mode = (this.mode + 1) % 2;
        this.progress = 0;
        this.setChanged();
    }

    private boolean gridHasItems() {
        for (int i = 1; i < this.kind.slotCount(); ++i) {
            if (!this.items.getStackInSlot(i).isEmpty()) {
                return true;
            }
        }
        return false;
    }

    private boolean gridIsEmpty() {
        return !this.gridHasItems();
    }

    /**
     * 原作 {@code BlockStateTransformer#getActualState}：{@code tablet} 取「槽 0 是否非空」。
     * 1.12 是每次渲染动态算的，1.21 得把结果写进方块状态，槽位一变就同步。
     */
    private void syncTabletState() {
        if (this.kind != MachineKind.STATE_TRANSFORMER) {
            return;
        }
        Level level = this.level;
        if (level == null || level.isClientSide) {
            return;
        }
        BlockPos pos = this.worldPosition;
        BlockState state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof StateTransformerBlock)) {
            return;
        }
        boolean tablet = !this.items.getStackInSlot(0).isEmpty();
        if (state.getValue(StateTransformerBlock.TABLET) != tablet) {
            level.setBlock(pos, state.setValue(StateTransformerBlock.TABLET, tablet), 3);
        }
    }

    /** 存档读回后补一次同步（旧存档里保存的 tablet 可能和槽位内容不一致）。 */
    @Override
    public void onLoad() {
        super.onLoad();
        this.syncTabletState();
    }

    /**
     * 状态转换器：网格有货就把它们压进槽 0 的石板，石板有货而网格空就还原。
     * 原作靠界面按钮切模式，这里按状态自动判向，200 tick 一次。
     */
    private void tickStateTransformer() {
        ItemStack tablet = this.items.getStackInSlot(0);
        if (tablet.isEmpty()) {
            this.progress = 0;
            this.active = false;
            return;
        }
        List<ItemStack> stored = tablet.getOrDefault(
                com.shinoow.abyssalcraft.registry.ACDataComponents.TABLET_ITEMS.get(), List.of());
        boolean store = this.mode == 0 && this.gridHasItems();
        boolean restore = this.mode == 1 && !stored.isEmpty() && this.gridIsEmpty();
        if (!store && !restore) {
            this.progress = 0;
            this.active = false;
            return;
        }
        this.maxProgress = this.kind.ticks();
        ++this.progress;
        this.active = true;
        if (this.progress < this.kind.ticks()) {
            return;
        }
        this.progress = 0;
        if (store) {
            // 逐格保留位置（原来第 3 格的东西还原后仍在第 3 格），空位用空栈占位。
            // 同时按原作算 "潜在能量"：pe += count * (64 / maxStackSize)，整数除法，逐格累加。
            List<ItemStack> collected = new ArrayList<>();
            float potential = 0.0F;
            for (int i = 1; i < this.kind.slotCount(); ++i) {
                ItemStack slot = this.items.getStackInSlot(i);
                collected.add(slot.isEmpty() ? ItemStack.EMPTY : slot.copy());
                if (!slot.isEmpty()) {
                    potential += slot.getCount() * (64 / Math.max(1, slot.getMaxStackSize()));
                    this.items.setStackInSlot(i, ItemStack.EMPTY);
                }
            }
            tablet.set(com.shinoow.abyssalcraft.registry.ACDataComponents.TABLET_ITEMS.get(), collected);
            tablet.set(com.shinoow.abyssalcraft.registry.ACDataComponents.TABLET_POT_ENERGY.get(), potential);
            this.items.setStackInSlot(0, tablet);
        } else {
            for (int i = 0; i < stored.size() && i + 1 < this.kind.slotCount(); ++i) {
                ItemStack saved = stored.get(i);
                this.items.setStackInSlot(i + 1, saved.isEmpty() ? ItemStack.EMPTY : saved.copy());
            }
            tablet.remove(com.shinoow.abyssalcraft.registry.ACDataComponents.TABLET_ITEMS.get());
            tablet.remove(com.shinoow.abyssalcraft.registry.ACDataComponents.TABLET_POT_ENERGY.get());
            this.items.setStackInSlot(0, tablet);
        }
        this.active = false;
        this.setChanged();
    }

    /**
     * 撕裂基座（原作 {@code TileEntityRendingPedestal#update}）：
     * <ol>
     *   <li>每 tick 给槽 0 的物品充 20 PE（{@code PEUtils.transferPEToContainer(input, this, 20)}）；</li>
     *   <li>槽 1 放撕裂法杖时，每 40 tick 抽干法杖上的四类能量存进基座，
     *       并扫描 15×3×15 内的非 Boss 活体，把阴影生物 / 带珊瑚瘟疫 / 带恐惧瘟疫 / 奥莫索尔生物
     *       分别按 0/1/2/3 类「撕裂」掉（扣基座一半目标血上限的 PE，换等同法杖吸取量的能量）；</li>
     *   <li>某一类能量攒到上限就扣掉上限、往槽 2~5 产出一件对应物品。</li>
     * </ol>
     */
    private void tickRendingPedestal() {
        if (this.level == null) {
            this.active = false;
            return;
        }
        boolean worked = false;
        ++this.rendingTicks;

        // 1) 槽 0 物品充 PE
        ItemStack chargeTarget = this.items.getStackInSlot(0);
        if (!chargeTarget.isEmpty() && this.energy > 0) {
            float moved = Math.min(20.0F, this.energy);
            float overflow = ItemPE.add(chargeTarget, moved);
            this.energy -= moved - overflow;
            this.items.setStackInSlot(0, chargeTarget);
            worked |= moved - overflow > 0;
        }

        // 2) 法杖槽：每 40 tick 抽能 + 扫场
        ItemStack staffStack = this.items.getStackInSlot(1);
        if (!staffStack.isEmpty() && staffStack.getItem() instanceof ItemStaffOfRending staff
                && this.rendingTicks % 40 == 0) {
            for (int type = 0; type < 4; ++type) {
                int stored = staff.getEnergy(staffStack, RENDING_STAFF_NAMES[type]);
                if (stored > 0) {
                    this.rendingEnergy[type] += stored;
                    staff.setEnergy(staffStack, RENDING_STAFF_NAMES[type], 0);
                    worked = true;
                }
            }
            this.items.setStackInSlot(1, staffStack);
            worked |= this.rendingSweep(staffStack, staff);
        }

        // 3) 攒满一类就产出一件
        for (int type = 0; type < 4; ++type) {
            if (this.rendingEnergy[type] >= RENDING_LIMITS[type]) {
                this.rendingEnergy[type] -= RENDING_LIMITS[type];
                int slot = 2 + type;
                ItemStack out = this.items.getStackInSlot(slot);
                Item product = rendingProduct(type);
                if (!out.isEmpty() && out.is(product)) {
                    out.grow(1);
                    this.items.setStackInSlot(slot, out);
                } else {
                    this.items.setStackInSlot(slot, new ItemStack(product));
                }
                worked = true;
            }
        }

        this.active = worked;
        if (worked) {
            this.setChanged();
        }
    }

    /**
     * 原作 {@code EntityLivingBase::isNonBoss}（1.12.2 里默认 true，本模组四只 Boss 覆写成 false）。
     * 1.21 没有这个开关，沿用 {@code ACDeathHooks#isBoss} 的等价判据。
     */
    private static boolean isNonBoss(LivingEntity entity) {
        return !(entity instanceof com.shinoow.abyssalcraft.common.entity.boss.EntityDragonBoss)
                && !(entity instanceof com.shinoow.abyssalcraft.common.entity.boss.EntityJzahar)
                && !(entity instanceof com.shinoow.abyssalcraft.common.entity.boss.EntitySacthoth)
                && !(entity instanceof com.shinoow.abyssalcraft.common.entity.boss.EntityChagaroth);
    }

    /** 原作 {@code EnergyType.item}：阴影 → 暗影宝石、其余三类 → 对应维度精华。 */
    private static Item rendingProduct(int type) {
        return switch (type) {
            case 0 -> ACItems.SHADOW_GEM.get();
            case 1 -> ACItems.ABYSSAL_WASTELAND_ESSENCE.get();
            case 2 -> ACItems.DREADLANDS_ESSENCE.get();
            default -> ACItems.OMOTHOL_ESSENCE.get();
        };
    }

    /** 扫描半径内（原作 {@code grow(15, 3, 15)}）的非 Boss 活体，按类型逐只尝试撕裂。 */
    private boolean rendingSweep(ItemStack staffStack, ItemStaffOfRending staff) {
        boolean hit = false;
        List<LivingEntity> targets = this.level.getEntitiesOfClass(LivingEntity.class,
                new AABB(this.worldPosition).inflate(15.0D, 3.0D, 15.0D),
                e -> e.isAlive() && isNonBoss(e));
        for (LivingEntity target : targets) {
            int type = this.rendingTypeOf(target);
            if (type >= 0) {
                hit |= this.rendingConsume(target, staffStack, staff, type);
            }
        }
        return hit;
    }

    /** 原作 {@code update()} 里的四段 if/else 判定，返回 0~3，-1 表示不属于任何一类。 */
    private int rendingTypeOf(LivingEntity target) {
        if (target instanceof IShadowEntity) {
            return 0;
        }
        ResourceKey<Level> dim = this.level.dimension();
        if (ACDimensionIds.ABYSSAL_WASTELAND.equals(dim) && target.hasEffect(ACEffects.CORALIUM_PLAGUE)) {
            return 1;
        }
        if (ACDimensionIds.DREADLANDS.equals(dim) && target.hasEffect(ACEffects.DREAD_PLAGUE)) {
            return 2;
        }
        if (ACDimensionIds.OMOTHOL.equals(dim) && target instanceof IOmotholEntity) {
            return 3;
        }
        return -1;
    }

    /**
     * 原作 {@code consumeIfApplicable}：目标还活着、且基座 PE 够付它一半血量上限时，
     * 用「通用」伤害按法杖吸取量打一下；真打中了才扣 PE 并把吸取量记进对应能量。
     */
    private boolean rendingConsume(LivingEntity target, ItemStack staffStack, ItemStaffOfRending staff, int type) {
        float cost = target.getMaxHealth() / 2.0F;
        if (!target.isAlive() || this.energy < cost) {
            return false;
        }
        int drain = staff.getDrainAmount(staffStack);
        if (target.hurt(this.level.damageSources().generic(), drain)) {
            this.energy -= cost;
            this.rendingEnergy[type] += drain;
            return true;
        }
        return false;
    }
}

