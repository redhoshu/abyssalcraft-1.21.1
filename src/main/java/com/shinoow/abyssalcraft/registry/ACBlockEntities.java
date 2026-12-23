package com.shinoow.abyssalcraft.registry;

import com.shinoow.abyssalcraft.AbyssalCraft;
import com.shinoow.abyssalcraft.common.blockentity.MultiblockBlockEntity;
import com.shinoow.abyssalcraft.common.blockentity.PeDeviceBlockEntity;
import com.shinoow.abyssalcraft.common.blockentity.PeRelayBlockEntity;
import com.shinoow.abyssalcraft.common.blockentity.RitualAltarBlockEntity;
import com.shinoow.abyssalcraft.common.blockentity.RitualPedestalBlockEntity;
import com.shinoow.abyssalcraft.common.blockentity.ShoggothBiomassBlockEntity;
import com.shinoow.abyssalcraft.common.blockentity.SingleMobSpawnerBlockEntity;
import com.shinoow.abyssalcraft.common.blockentity.SpiritAltarBlockEntity;
import com.shinoow.abyssalcraft.common.blockentity.StatueBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.Set;

/**
 * 方块实体注册表。
 * <p>
 * 原版 {@code TileEntity} 体系需要拆成「方块实体类型 + 能力（Capability）」两部分：
 * PE 能量、知识同步等能力在 1.21.1 用 {@code BlockCapability} 提供（见 {@code ACCapabilities}）。
 */
public final class ACBlockEntities {

    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, AbyssalCraft.MOD_ID);

    /** 能量继电器。 */
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PeRelayBlockEntity>> PE_RELAY =
            BLOCK_ENTITIES.register("pe_relay", () -> new BlockEntityType<PeRelayBlockEntity>(
                    PeRelayBlockEntity::new, Set.of(ACBlocks.PE_RELAY.get()), null));

    /** PE 网络机器（基座 / 收集器 / 中继器 / 容器，四维度共用）。 */
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PeDeviceBlockEntity>> PE_DEVICE =
            BLOCK_ENTITIES.register("pe_device", () -> new BlockEntityType<PeDeviceBlockEntity>(
                    PeDeviceBlockEntity::new,
                    ACBlocks.PE_DEVICES.stream().map(holder -> (net.minecraft.world.level.block.Block) holder.get())
                            .collect(java.util.stream.Collectors.toSet()),
                    null));

    /** 单生物生成方块（原作 BlockSingleMobSpawner：J'zahar / Cha'garoth / 恐惧守卫 / 守门人仆从）。 */
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SingleMobSpawnerBlockEntity>> SINGLE_MOB_SPAWNER =
            BLOCK_ENTITIES.register("single_mob_spawner", () -> new BlockEntityType<SingleMobSpawnerBlockEntity>(
                    SingleMobSpawnerBlockEntity::new, Set.of(ACBlocks.JZAHAR_SPAWNER.get(),
                            ACBlocks.CHAGAROTH_SPAWNER.get(), ACBlocks.DREADGUARD_SPAWNER.get(),
                            ACBlocks.GATEKEEPER_MINION_SPAWNER.get()), null));

    /** 修格斯生物质（按原作周期召唤修格斯）。 */
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ShoggothBiomassBlockEntity>> SHOGGOTH_BIOMASS =
            BLOCK_ENTITIES.register("shoggoth_biomass", () -> new BlockEntityType<ShoggothBiomassBlockEntity>(
                    ShoggothBiomassBlockEntity::new, Set.of(ACBlocks.SHOGGOTH_BIOMASS.get()), null));

    /** 墓碑（原作 {@code TileEntityTombstone}：夜里按材质爬出食尸鬼）。 */
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<
            com.shinoow.abyssalcraft.common.blockentity.TombstoneBlockEntity>> TOMBSTONE =
            BLOCK_ENTITIES.register("tombstone", () -> new BlockEntityType<
                    com.shinoow.abyssalcraft.common.blockentity.TombstoneBlockEntity>(
                    com.shinoow.abyssalcraft.common.blockentity.TombstoneBlockEntity::new,
                    ACBlocks.TOMBSTONES.stream()
                            .map(holder -> (net.minecraft.world.level.block.Block) holder.get())
                            .collect(java.util.stream.Collectors.toSet()),
                    null));

    /** 仪式祭坛（8 种材质共用同一方块实体类型）。 */
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RitualAltarBlockEntity>> RITUAL_ALTAR =
            BLOCK_ENTITIES.register("ritual_altar", () -> new BlockEntityType<RitualAltarBlockEntity>(
                    RitualAltarBlockEntity::new, altarBlockSet(), null));

    /** 仪式基座（同样 8 种材质）。 */
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RitualPedestalBlockEntity>> RITUAL_PEDESTAL =
            BLOCK_ENTITIES.register("ritual_pedestal", () -> new BlockEntityType<RitualPedestalBlockEntity>(
                    RitualPedestalBlockEntity::new, pedestalBlockSet(), null));

    private static Set<net.minecraft.world.level.block.Block> altarBlockSet() {
        return ACBlocks.RITUAL_ALTARS.stream()
                .map(holder -> (net.minecraft.world.level.block.Block) holder.get())
                .collect(java.util.stream.Collectors.toSet());
    }

    private static Set<net.minecraft.world.level.block.Block> pedestalBlockSet() {
        return ACBlocks.RITUAL_PEDESTALS.stream()
                .map(holder -> (net.minecraft.world.level.block.Block) holder.get())
                .collect(java.util.stream.Collectors.toSet());
    }

    /** 衰败神像（原作 TileEntityIdolOfFading：1000 PE 缓冲 + 看不见天时召唤暗影）。 */
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<
            com.shinoow.abyssalcraft.common.blockentity.IdolOfFadingBlockEntity>> IDOL_OF_FADING =
            BLOCK_ENTITIES.register("idol_of_fading", () -> new BlockEntityType<>(
                    com.shinoow.abyssalcraft.common.blockentity.IdolOfFadingBlockEntity::new,
                    Set.of(ACBlocks.IDOL_OF_FADING.get()), null));
    /** 献祭祭坛（5 台共用一种方块实体类型，容量与层数由方块决定）。 */
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<
            com.shinoow.abyssalcraft.common.blockentity.SacrificialAltarBlockEntity>> SACRIFICIAL_ALTAR =
            BLOCK_ENTITIES.register("sacrificial_altar", () -> new BlockEntityType<>(
                    com.shinoow.abyssalcraft.common.blockentity.SacrificialAltarBlockEntity::new,
                    Set.of(ACBlocks.SACRIFICIAL_ALTAR.get(), ACBlocks.OVERWORLD_SACRIFICIAL_ALTAR.get(),
                            ACBlocks.ABYSSAL_WASTELAND_SACRIFICIAL_ALTAR.get(),
                            ACBlocks.DREADLANDS_SACRIFICIAL_ALTAR.get(), ACBlocks.OMOTHOL_SACRIFICIAL_ALTAR.get()),
                    null));

    /** 灵魂祭坛（原作 TileEntitySpiritAltar）：按灵魂石板配置搬运物品。 */
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SpiritAltarBlockEntity>> SPIRIT_ALTAR =
            BLOCK_ENTITIES.register("spirit_altar", () -> new BlockEntityType<SpiritAltarBlockEntity>(
                    SpiritAltarBlockEntity::new, Set.of(ACBlocks.SPIRIT_ALTAR.get()), null));

    /** 能量之地主方块。 */
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MultiblockBlockEntity>> MULTI_BLOCK =
            BLOCK_ENTITIES.register("multi_block", () -> new BlockEntityType<MultiblockBlockEntity>(
                    MultiblockBlockEntity::new, Set.of(ACBlocks.MULTI_BLOCK.get()), null));

    /** 雕像（7 尊共用一种方块实体类型）。 */
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<StatueBlockEntity>> STATUE =
            BLOCK_ENTITIES.register("statue", () -> new BlockEntityType<StatueBlockEntity>(
                    StatueBlockEntity::new,
                    ACBlocks.STATUES.stream().map(holder -> holder.get()).collect(java.util.stream.Collectors.toSet()),
                    null));

    /** 装饰雕像（7 尊共用一种方块实体类型，只为 OBJ 渲染存在）。 */
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<
            com.shinoow.abyssalcraft.common.blockentity.DecorativeStatueBlockEntity>> DECORATIVE_STATUE =
            BLOCK_ENTITIES.register("decorative_statue", () -> new BlockEntityType<>(
                    com.shinoow.abyssalcraft.common.blockentity.DecorativeStatueBlockEntity::new,
                    ACBlocks.DECORATIVE_STATUES.stream().map(holder -> holder.get())
                            .collect(java.util.stream.Collectors.toSet()),
                    null));

    /** 通用机器（六台机器共用一种方块实体类型，种类由方块决定）。 */
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<com.shinoow.abyssalcraft.common.machine.MachineBlockEntity>> MACHINE =
            BLOCK_ENTITIES.register("machine", () -> new BlockEntityType<>(
                    com.shinoow.abyssalcraft.common.machine.MachineBlockEntity::new,
                    Set.of(ACBlocks.CRYSTALLIZER.get(), ACBlocks.TRANSMUTATOR.get(), ACBlocks.MATERIALIZER.get(),
                            ACBlocks.ENERGY_CONTAINER.get(), ACBlocks.ENERGY_DEPOSITIONER.get(),
                            ACBlocks.RESEARCH_TABLE.get(), ACBlocks.SEQUENTIAL_BREWING_STAND.get(),
                            ACBlocks.STATE_TRANSFORMER.get(), ACBlocks.RENDING_PEDESTAL.get(),
                            ACBlocks.OVERWORLD_ENERGY_CONTAINER.get(), ACBlocks.ABYSSAL_WASTELAND_ENERGY_CONTAINER.get(),
                            ACBlocks.DREADLANDS_ENERGY_CONTAINER.get(), ACBlocks.OMOTHOL_ENERGY_CONTAINER.get()),
                    null));

    private ACBlockEntities() {}

    public static void register(IEventBus modBus) {
        BLOCK_ENTITIES.register(modBus);
    }
}
