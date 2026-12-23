package com.shinoow.abyssalcraft.registry;

import com.shinoow.abyssalcraft.AbyssalCraft;
import com.shinoow.abyssalcraft.common.block.BlockHouse;
import com.shinoow.abyssalcraft.common.block.BlockMimicFire;
import com.shinoow.abyssalcraft.common.block.BlockShoggothOoze;
import com.shinoow.abyssalcraft.common.block.BlockShoggothBiomass;
import com.shinoow.abyssalcraft.common.block.MonolithPillarBlock;
import com.shinoow.abyssalcraft.common.block.MultiblockBlock;
import com.shinoow.abyssalcraft.common.machine.MachineBlock;
import com.shinoow.abyssalcraft.common.machine.MachineKind;
import com.shinoow.abyssalcraft.common.block.PeRelayBlock;
import com.shinoow.abyssalcraft.common.block.PortalAnchorBlock;
import com.shinoow.abyssalcraft.common.block.RitualAltarBlock;
import com.shinoow.abyssalcraft.common.block.RitualPedestalBlock;
import com.shinoow.abyssalcraft.common.block.StatueBlock;
import com.shinoow.abyssalcraft.common.block.ACPlantBlock;
import com.shinoow.abyssalcraft.common.block.AntiwaterBlock;
import com.shinoow.abyssalcraft.common.block.CrystalClusterBlock;
import com.shinoow.abyssalcraft.common.block.PeDeviceBlock;
import com.shinoow.abyssalcraft.common.energy.PeDeviceKind;
import com.shinoow.abyssalcraft.common.block.TombstoneBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.PressurePlateBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * 方块注册表。
 * <p>
 * M1 先落 2 个纯石块作为管线验证样本，其余 124 个方块按模块逐步补入。
 * 纹理沿用原作文件名（{@code block/ds.png}、{@code block/drs.png}），
 * 以便后续批量迁移时不用重建资源映射。
 */
public final class ACBlocks {

    public static final DeferredRegister.Blocks BLOCKS =
            DeferredRegister.createBlocks(AbyssalCraft.MOD_ID);

    /** 黑暗石：深渊维度的基础岩石。 */
    public static final DeferredBlock<Block> DARKSTONE = registerBlock("darkstone",
            stoneProps(1.65F, 12.0F, MapColor.COLOR_BLACK));

    /** 液态珊瑚方块：荒原之海的本体，由 {@link ACFluids} 的源流体驱动。 */
    public static final DeferredBlock<com.shinoow.abyssalcraft.common.block.BlockLiquidCoralium> LIQUID_CORALIUM = BLOCKS.registerBlock("liquid_coralium",
            properties -> new com.shinoow.abyssalcraft.common.block.BlockLiquidCoralium(ACFluids.LIQUID_CORALIUM.get(), properties),
            BlockBehaviour.Properties.ofFullCopy(Blocks.WATER).strength(100.0F, 500.0F).lightLevel(state -> 15));

    /** 液态反物质：荒原之海深处与珊瑚侵染沼泽地下的反物质液体，碰到的实体会被解离。 */
    public static final DeferredBlock<AntiwaterBlock> LIQUID_ANTIMATTER = BLOCKS.registerBlock("liquid_antimatter",
            properties -> new AntiwaterBlock(ACFluids.LIQUID_ANTIMATTER.get(), properties),
            BlockBehaviour.Properties.ofFullCopy(Blocks.WATER).strength(100.0F, 500.0F).lightLevel(state -> 7));

    /** 恐惧石：恐惧之地的基础岩石。 */
    public static final DeferredBlock<Block> DREADSTONE = registerBlock("dreadstone",
            stoneProps(2.5F, 20.0F, MapColor.COLOR_RED));

    /** 能量继电器：PE 传输节点。 */
    public static final DeferredBlock<PeRelayBlock> PE_RELAY = registerPeRelay("pe_relay");

    /** 仪式祭坛：仪式场地的中心（石材质，原作 {@code ritual_altar_stone} 外观）。 */
    public static final DeferredBlock<RitualAltarBlock> RITUAL_ALTAR = registerBlock("ritual_altar",
            RitualAltarBlock::new, ritualAltarProps());

    /** 仪式基座：八个围成一圈，各摆一件供品（石材质）。 */
    public static final DeferredBlock<RitualPedestalBlock> RITUAL_PEDESTAL = registerBlock("ritual_pedestal",
            RitualPedestalBlock::new, ritualPedestalProps());

    // 原作 8 种独立祭坛/基座方块（不是 blockstate 变体）：贴图随底座材质与 cloth 编号变化。
    public static final DeferredBlock<RitualAltarBlock> RITUAL_ALTAR_DARKSTONE =
            registerBlock("ritual_altar_darkstone", RitualAltarBlock::new, ritualAltarProps());
    public static final DeferredBlock<RitualAltarBlock> RITUAL_ALTAR_ABYSSAL_STONE =
            registerBlock("ritual_altar_abyssal_stone", RitualAltarBlock::new, ritualAltarProps());
    public static final DeferredBlock<RitualAltarBlock> RITUAL_ALTAR_CORALIUM_STONE =
            registerBlock("ritual_altar_coralium_stone", RitualAltarBlock::new, ritualAltarProps());
    public static final DeferredBlock<RitualAltarBlock> RITUAL_ALTAR_DREADSTONE =
            registerBlock("ritual_altar_dreadstone", RitualAltarBlock::new, ritualAltarProps());
    public static final DeferredBlock<RitualAltarBlock> RITUAL_ALTAR_ELYSIAN_STONE =
            registerBlock("ritual_altar_elysian_stone", RitualAltarBlock::new, ritualAltarProps());
    public static final DeferredBlock<RitualAltarBlock> RITUAL_ALTAR_ETHAXIUM =
            registerBlock("ritual_altar_ethaxium", RitualAltarBlock::new, ritualAltarProps());
    public static final DeferredBlock<RitualAltarBlock> RITUAL_ALTAR_DARK_ETHAXIUM =
            registerBlock("ritual_altar_dark_ethaxium", RitualAltarBlock::new, ritualAltarProps());

    public static final DeferredBlock<RitualPedestalBlock> RITUAL_PEDESTAL_DARKSTONE =
            registerBlock("ritual_pedestal_darkstone", RitualPedestalBlock::new, ritualPedestalProps());
    public static final DeferredBlock<RitualPedestalBlock> RITUAL_PEDESTAL_ABYSSAL_STONE =
            registerBlock("ritual_pedestal_abyssal_stone", RitualPedestalBlock::new, ritualPedestalProps());
    public static final DeferredBlock<RitualPedestalBlock> RITUAL_PEDESTAL_CORALIUM_STONE =
            registerBlock("ritual_pedestal_coralium_stone", RitualPedestalBlock::new, ritualPedestalProps());
    public static final DeferredBlock<RitualPedestalBlock> RITUAL_PEDESTAL_DREADSTONE =
            registerBlock("ritual_pedestal_dreadstone", RitualPedestalBlock::new, ritualPedestalProps());
    public static final DeferredBlock<RitualPedestalBlock> RITUAL_PEDESTAL_ELYSIAN_STONE =
            registerBlock("ritual_pedestal_elysian_stone", RitualPedestalBlock::new, ritualPedestalProps());
    public static final DeferredBlock<RitualPedestalBlock> RITUAL_PEDESTAL_ETHAXIUM =
            registerBlock("ritual_pedestal_ethaxium", RitualPedestalBlock::new, ritualPedestalProps());
    public static final DeferredBlock<RitualPedestalBlock> RITUAL_PEDESTAL_DARK_ETHAXIUM =
            registerBlock("ritual_pedestal_dark_ethaxium", RitualPedestalBlock::new, ritualPedestalProps());

    /** 全部 8 种祭坛方块：仪式识别、方块实体与结构生成共用同一份清单。 */
    public static final java.util.List<DeferredBlock<RitualAltarBlock>> RITUAL_ALTARS = java.util.List.of(
            RITUAL_ALTAR, RITUAL_ALTAR_DARKSTONE, RITUAL_ALTAR_ABYSSAL_STONE, RITUAL_ALTAR_CORALIUM_STONE,
            RITUAL_ALTAR_DREADSTONE, RITUAL_ALTAR_ELYSIAN_STONE, RITUAL_ALTAR_ETHAXIUM, RITUAL_ALTAR_DARK_ETHAXIUM);

    /** 全部 8 种基座方块。 */
    public static final java.util.List<DeferredBlock<RitualPedestalBlock>> RITUAL_PEDESTALS = java.util.List.of(
            RITUAL_PEDESTAL, RITUAL_PEDESTAL_DARKSTONE, RITUAL_PEDESTAL_ABYSSAL_STONE,
            RITUAL_PEDESTAL_CORALIUM_STONE, RITUAL_PEDESTAL_DREADSTONE, RITUAL_PEDESTAL_ELYSIAN_STONE,
            RITUAL_PEDESTAL_ETHAXIUM, RITUAL_PEDESTAL_DARK_ETHAXIUM);

    private static BlockBehaviour.Properties ritualAltarProps() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.STONE)
                .requiresCorrectToolForDrops()
                .strength(6.0F, 12.0F)
                .sound(SoundType.STONE)
                .lightLevel(state -> 6)
                .noOcclusion();
    }

    private static BlockBehaviour.Properties ritualPedestalProps() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.STONE)
                .requiresCorrectToolForDrops()
                .strength(6.0F, 12.0F)
                .sound(SoundType.STONE)
                .noOcclusion();
    }

    /** 独石：能量之地的基础建材。 */
    public static final DeferredBlock<Block> MONOLITHSTONE = registerBlock("monolithstone",
            stoneProps(6.0F, 24.0F, MapColor.COLOR_BLACK));

    /** 独石柱：能量之地的四角，提供范围增幅。 */
    public static final DeferredBlock<MonolithPillarBlock> MONOLITH_PILLAR = registerBlock("monolith_pillar",
            MonolithPillarBlock::new,
            stoneProps(6.0F, 24.0F, MapColor.COLOR_BLACK).noOcclusion());

    /** 传送门锚点：插上界门钥匙后开一道通往下一深渊维度的门户。 */
    public static final DeferredBlock<PortalAnchorBlock> PORTAL_ANCHOR = registerBlock("portal_anchor",
            PortalAnchorBlock::new,
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .requiresCorrectToolForDrops()
                    .strength(4.0F, 12.0F)
                    .sound(SoundType.STONE)
                    .noOcclusion());

    /** 修格斯黏液：修格斯爬过的地面残留，1–8 层。 */
    public static final DeferredBlock<BlockShoggothOoze> SHOGGOTH_OOZE = registerBlock("shoggoth_ooze",
            p -> new BlockShoggothOoze(),
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_GREEN)
                    .strength(0.6F)
                    .sound(SoundType.SLIME_BLOCK)
                    .noOcclusion()
                    .randomTicks());

    /**
     * 拟态火焰（原作 {@code mimic_fire}）：只有 {@code demonAnimalFire + mimicFire} 两条配置都开时，
     * 着火的恶魔动物才会铺这种火。原作没有对应物品，所以这里只注册方块、不注册方块物品。
     */
    public static final DeferredBlock<BlockMimicFire> MIMIC_FIRE = BLOCKS.registerBlock("mimic_fire",
            p -> new BlockMimicFire(p),
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.FIRE)
                    .replaceable()
                    .noCollission()
                    .instabreak()
                    .lightLevel(state -> 15)
                    .sound(SoundType.WOOL)
                    .pushReaction(PushReaction.DESTROY)
                    .noLootTable());

    /** 库图鲁（克苏鲁）雕像。 */
    public static final DeferredBlock<StatueBlock> CTHULHU_STATUE = registerStatue("cthulhu_statue");
    /** 哈斯塔雕像。 */
    public static final DeferredBlock<StatueBlock> HASTUR_STATUE = registerStatue("hastur_statue");
    /** 扎哈尔雕像。 */
    public static final DeferredBlock<StatueBlock> JZAHAR_STATUE = registerStatue("jzahar_statue");
    /** 阿撒托斯雕像。 */
    public static final DeferredBlock<StatueBlock> AZATHOTH_STATUE = registerStatue("azathoth_statue");
    /** 奈亚拉托提普雕像。 */
    public static final DeferredBlock<StatueBlock> NYARLATHOTEP_STATUE = registerStatue("nyarlathotep_statue");
    /** 犹格·索托斯雕像。 */
    public static final DeferredBlock<StatueBlock> YOGSOTHOTH_STATUE = registerStatue("yogsothoth_statue");
    /** 莎布·尼古拉丝雕像。 */
    public static final DeferredBlock<StatueBlock> SHUBNIGGURATH_STATUE = registerStatue("shubniggurath_statue");

    // ---------------------------------------------------------------- 装饰雕像（原作 BlockDecorativeStatue）
    // 作用：纯装饰。外观与崇拜雕像相同（同一套 OBJ），但不参与能量之地、不产 PE。
    // 这两个族系在原作里是分开注册的：崇拜雕像只能靠仪式产出，装饰雕像可由"巨石块 + 粘土 + 染料"合成。
    /** 装饰用克苏鲁雕像（青色染料）。 */
    public static final DeferredBlock<com.shinoow.abyssalcraft.common.block.DecorativeStatueBlock>
            DECORATIVE_CTHULHU_STATUE = registerDecorativeStatue("decorative_cthulhu_statue");
    /** 装饰用哈斯塔雕像（蒲公英黄）。 */
    public static final DeferredBlock<com.shinoow.abyssalcraft.common.block.DecorativeStatueBlock>
            DECORATIVE_HASTUR_STATUE = registerDecorativeStatue("decorative_hastur_statue");
    /** 装饰用扎哈尔雕像（灰色染料）。 */
    public static final DeferredBlock<com.shinoow.abyssalcraft.common.block.DecorativeStatueBlock>
            DECORATIVE_JZAHAR_STATUE = registerDecorativeStatue("decorative_jzahar_statue");
    /** 装饰用阿撒托斯雕像（紫色染料）。 */
    public static final DeferredBlock<com.shinoow.abyssalcraft.common.block.DecorativeStatueBlock>
            DECORATIVE_AZATHOTH_STATUE = registerDecorativeStatue("decorative_azathoth_statue");
    /** 装饰用奈亚拉托提普雕像（青金石）。 */
    public static final DeferredBlock<com.shinoow.abyssalcraft.common.block.DecorativeStatueBlock>
            DECORATIVE_NYARLATHOTEP_STATUE = registerDecorativeStatue("decorative_nyarlathotep_statue");
    /** 装饰用犹格·索托斯雕像（橙色染料）。 */
    public static final DeferredBlock<com.shinoow.abyssalcraft.common.block.DecorativeStatueBlock>
            DECORATIVE_YOGSOTHOTH_STATUE = registerDecorativeStatue("decorative_yogsothoth_statue");
    /** 装饰用莎布·尼古拉丝雕像（墨囊 / 黑色染料）。 */
    public static final DeferredBlock<com.shinoow.abyssalcraft.common.block.DecorativeStatueBlock>
            DECORATIVE_SHUBNIGGURATH_STATUE = registerDecorativeStatue("decorative_shubniggurath_statue");

    /** 全部 7 尊装饰雕像。 */
    public static final java.util.List<DeferredBlock<com.shinoow.abyssalcraft.common.block.DecorativeStatueBlock>>
            DECORATIVE_STATUES = java.util.List.of(
            DECORATIVE_CTHULHU_STATUE, DECORATIVE_HASTUR_STATUE, DECORATIVE_JZAHAR_STATUE,
            DECORATIVE_AZATHOTH_STATUE, DECORATIVE_NYARLATHOTEP_STATUE,
            DECORATIVE_YOGSOTHOTH_STATUE, DECORATIVE_SHUBNIGGURATH_STATUE);

    /** 全部 7 尊雕像，供注册表与数据生成统一遍历。 */
    public static final java.util.List<DeferredBlock<StatueBlock>> STATUES = java.util.List.of(
            CTHULHU_STATUE, HASTUR_STATUE, JZAHAR_STATUE, AZATHOTH_STATUE,
            NYARLATHOTEP_STATUE, YOGSOTHOTH_STATUE, SHUBNIGGURATH_STATUE);

    /** 能量之地主方块：成型后取代中央的独石。 */
    public static final DeferredBlock<MultiblockBlock> MULTI_BLOCK = registerBlock("multi_block",
            MultiblockBlock::new,
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .requiresCorrectToolForDrops()
                    .strength(6.0F, 24.0F)
                    .sound(SoundType.STONE));

    // ---------------------------------------------------------------- 机器（M8）
    // 六台机器的方块；具体行为与界面配置在 common/machine/MachineKind。

    /** 结晶器。 */
    public static final DeferredBlock<MachineBlock> CRYSTALLIZER = registerBlock("crystallizer",
            properties -> new MachineBlock(properties, MachineKind.CRYSTALLIZER),
            stoneProps(2.5F, 12.0F, MapColor.STONE).lightLevel(s -> s.getValue(MachineBlock.ACTIVE) ? 13 : 0));

    /** 嬗变器。 */
    public static final DeferredBlock<MachineBlock> TRANSMUTATOR = registerBlock("transmutator",
            properties -> new MachineBlock(properties, MachineKind.TRANSMUTATOR),
            stoneProps(2.5F, 12.0F, MapColor.STONE).lightLevel(s -> s.getValue(MachineBlock.ACTIVE) ? 13 : 0));

    /** 物质化器。 */
    public static final DeferredBlock<MachineBlock> MATERIALIZER = registerBlock("materializer",
            properties -> new MachineBlock(properties, MachineKind.MATERIALIZER),
            stoneProps(100.0F, 0.0F, MapColor.STONE));

    /** 能量容器。 */
    public static final DeferredBlock<MachineBlock> ENERGY_CONTAINER = registerBlock("energy_container",
            properties -> new MachineBlock(properties, MachineKind.ENERGY_CONTAINER),
            stoneProps(6.0F, 12.0F, MapColor.STONE));

    /** 能量沉积器。 */
    public static final DeferredBlock<MachineBlock> ENERGY_DEPOSITIONER = registerBlock("energy_depositioner",
            properties -> new MachineBlock(properties, MachineKind.ENERGY_DEPOSITIONER),
            stoneProps(6.0F, 12.0F, MapColor.STONE));

    /** 连续酿造台。 */
    public static final DeferredBlock<MachineBlock> SEQUENTIAL_BREWING_STAND = registerBlock("sequential_brewing_stand",
            properties -> new MachineBlock(properties, MachineKind.BREWING_STAND),
            stoneProps(0.5F, 0.0F, MapColor.STONE).noOcclusion());

    /** 状态转换器（多一个 {@code tablet} 状态，见 {@link com.shinoow.abyssalcraft.common.machine.StateTransformerBlock}）。 */
    public static final DeferredBlock<com.shinoow.abyssalcraft.common.machine.StateTransformerBlock> STATE_TRANSFORMER =
            registerBlock("state_transformer",
                    properties -> new com.shinoow.abyssalcraft.common.machine.StateTransformerBlock(properties),
                    stoneProps(6.0F, 12.0F, MapColor.STONE));

    /** 撕裂基座。 */
    public static final DeferredBlock<com.shinoow.abyssalcraft.common.machine.RendingPedestalBlock> RENDING_PEDESTAL = registerBlockWithItem("rending_pedestal",
            properties -> new com.shinoow.abyssalcraft.common.machine.RendingPedestalBlock(properties),
            com.shinoow.abyssalcraft.common.item.ItemRendingPedestal::new,
            stoneProps(6.0F, 12.0F, MapColor.STONE).noOcclusion());

    /** 研究台（只有界面，不加工物品）。 */
    public static final DeferredBlock<MachineBlock> RESEARCH_TABLE = registerBlock("research_table",
            properties -> new MachineBlock(properties, MachineKind.RESEARCH_TABLE),
            stoneProps(2.0F, 5.0F, MapColor.STONE).noOcclusion());


    // ---------------------------------------------------------------- 建材（M10 结构用）
    // 数值 1:1 取自原作 init/BlockHandler：黑石砖族 1.65 / 12，
    // 发光黑石砖 55 / 3000（原作就是"几乎挖不动"的祭坛建材，亮度 15）。

    /** 黑石砖。 */
    public static final DeferredBlock<Block> DARKSTONE_BRICK = registerBlock("darkstone_brick", stoneProps(1.65F, 12.0F, MapColor.COLOR_BLACK));
    /** 雕纹黑石砖。 */
    public static final DeferredBlock<Block> CHISELED_DARKSTONE_BRICK = registerBlock("chiseled_darkstone_brick", stoneProps(1.65F, 12.0F, MapColor.COLOR_BLACK));
    /** 裂纹黑石砖。 */
    public static final DeferredBlock<Block> CRACKED_DARKSTONE_BRICK = registerBlock("cracked_darkstone_brick", stoneProps(1.65F, 12.0F, MapColor.COLOR_BLACK));
    /** 发光黑石砖。 */
    public static final DeferredBlock<Block> GLOWING_DARKSTONE_BRICKS = registerBlock("glowing_darkstone_bricks",
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BLACK)
                    .requiresCorrectToolForDrops()
                    .strength(55.0F, 3000.0F)
                    .sound(SoundType.STONE)
                    .lightLevel(state -> 15));
    /** 黑石圆石。 */
    public static final DeferredBlock<Block> DARKSTONE_COBBLESTONE = registerBlock("darkstone_cobblestone", stoneProps(2.2F, 12.0F, MapColor.COLOR_BLACK));
    /** 黑石砖台阶。 */
    public static final DeferredBlock<SlabBlock> DARKSTONE_BRICK_SLAB = registerBlock("darkstone_brick_slab", SlabBlock::new, stoneProps(1.65F, 12.0F, MapColor.COLOR_BLACK));
    /** 黑石圆石台阶。 */
    public static final DeferredBlock<SlabBlock> DARKSTONE_COBBLESTONE_SLAB = registerBlock("darkstone_cobblestone_slab", SlabBlock::new, stoneProps(1.65F, 12.0F, MapColor.COLOR_BLACK));
    /** 黑石台阶。 */
    public static final DeferredBlock<SlabBlock> DARKSTONE_SLAB = registerBlock("darkstone_slab", SlabBlock::new, stoneProps(1.65F, 12.0F, MapColor.COLOR_BLACK));
    /** 黑石砖楼梯。 */
    public static final DeferredBlock<StairBlock> DARKSTONE_BRICK_STAIRS = registerBlock("darkstone_brick_stairs",
            properties -> new StairBlock(DARKSTONE_BRICK.get().defaultBlockState(), properties), stoneProps(1.65F, 12.0F, MapColor.COLOR_BLACK));
    /** 黑石圆石楼梯。 */
    public static final DeferredBlock<StairBlock> DARKSTONE_COBBLESTONE_STAIRS = registerBlock("darkstone_cobblestone_stairs",
            properties -> new StairBlock(DARKSTONE_COBBLESTONE.get().defaultBlockState(), properties), stoneProps(1.65F, 12.0F, MapColor.COLOR_BLACK));
    /** 黑石圆石墙。 */
    public static final DeferredBlock<WallBlock> DARKSTONE_COBBLESTONE_WALL = registerBlock("darkstone_cobblestone_wall", WallBlock::new, stoneProps(1.65F, 12.0F, MapColor.COLOR_BLACK));
    /** 黑石砖栅栏。 */
    public static final DeferredBlock<FenceBlock> DARKSTONE_BRICK_FENCE = registerBlock("darkstone_brick_fence", FenceBlock::new, stoneProps(1.65F, 12.0F, MapColor.COLOR_BLACK));
    /** 衰败神像：结构里立在独石柱上的小雕像。 */
    public static final DeferredBlock<Block> IDOL_OF_FADING = registerBlockWithItem("idol_of_fading",
            com.shinoow.abyssalcraft.common.block.IdolOfFadingBlock::new,
            com.shinoow.abyssalcraft.common.item.ItemIdolOfFading::new,
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BLACK)
                    .instrument(net.minecraft.world.level.block.state.properties.NoteBlockInstrument.BASEDRUM)
                    .requiresCorrectToolForDrops()
                    .strength(1.0F, 18.0F)
                    .sound(SoundType.STONE)
                    .lightLevel(state -> 8)
                    .noOcclusion());

    /** 全部黑石砖建材，结构代码与数据生成统一遍历。 */
    public static final java.util.List<DeferredBlock<? extends Block>> DARKSTONE_DECOR = java.util.List.of(
            DARKSTONE_BRICK, CHISELED_DARKSTONE_BRICK, CRACKED_DARKSTONE_BRICK, GLOWING_DARKSTONE_BRICKS,
            DARKSTONE_COBBLESTONE, DARKSTONE_BRICK_SLAB, DARKSTONE_COBBLESTONE_SLAB, DARKSTONE_SLAB,
            DARKSTONE_BRICK_STAIRS, DARKSTONE_COBBLESTONE_STAIRS, DARKSTONE_COBBLESTONE_WALL, DARKSTONE_BRICK_FENCE);


    // ---------------------------------------------------------------- 结构与植被（M10）
    /** 修格斯生物质：坑道地面上蠕动的肉块，实体按原作周期召唤修格斯。 */
    public static final DeferredBlock<BlockShoggothBiomass> SHOGGOTH_BIOMASS = registerBlock("shoggoth_biomass",
            BlockShoggothBiomass::new,
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_GREEN)
                    .strength(1.0F, 3.0F)
                    .sound(SoundType.SLIME_BLOCK)
                    .noOcclusion());

    /** 墓碑：九个材质变体，朝向由结构摆放时写入。 */
    public static final DeferredBlock<TombstoneBlock> TOMBSTONE_STONE = registerTombstone("tombstone_stone");
    /** 黑石墓碑。 */
    public static final DeferredBlock<TombstoneBlock> TOMBSTONE_DARKSTONE = registerTombstone("tombstone_darkstone");
    /** 深渊石墓碑。 */
    public static final DeferredBlock<TombstoneBlock> TOMBSTONE_ABYSSAL_STONE = registerTombstone("tombstone_abyssal_stone");
    /** 珊瑚石墓碑。 */
    public static final DeferredBlock<TombstoneBlock> TOMBSTONE_CORALIUM_STONE = registerTombstone("tombstone_coralium_stone");
    /** 恐惧石墓碑。 */
    public static final DeferredBlock<TombstoneBlock> TOMBSTONE_DREADSTONE = registerTombstone("tombstone_dreadstone");
    /** 极乐石墓碑。 */
    public static final DeferredBlock<TombstoneBlock> TOMBSTONE_ELYSIAN_STONE = registerTombstone("tombstone_elysian_stone");
    /** 以太墓碑。 */
    public static final DeferredBlock<TombstoneBlock> TOMBSTONE_ETHAXIUM = registerTombstone("tombstone_ethaxium");
    /** 独石墓碑。 */
    public static final DeferredBlock<TombstoneBlock> TOMBSTONE_MONOLITH_STONE = registerTombstone("tombstone_monolith_stone");
    /** 奥莫索石墓碑。 */
    public static final DeferredBlock<TombstoneBlock> TOMBSTONE_OMOTHOL_STONE = registerTombstone("tombstone_omothol_stone");

    /** 全部墓碑。 */
    public static final java.util.List<DeferredBlock<TombstoneBlock>> TOMBSTONES = java.util.List.of(
            TOMBSTONE_STONE, TOMBSTONE_DARKSTONE, TOMBSTONE_ABYSSAL_STONE, TOMBSTONE_CORALIUM_STONE,
            TOMBSTONE_DREADSTONE, TOMBSTONE_ELYSIAN_STONE, TOMBSTONE_ETHAXIUM, TOMBSTONE_MONOLITH_STONE,
            TOMBSTONE_OMOTHOL_STONE);

    /** 暗地橡木原木。 */
    public static final DeferredBlock<RotatedPillarBlock> DARKLANDS_OAK_LOG = registerBlock("darklands_oak_log",
            RotatedPillarBlock::new, woodProps(2.0F, 1.0F, MapColor.COLOR_BROWN));
    /** 暗地橡木树叶。 */
    public static final DeferredBlock<Block> DARKLANDS_OAK_LEAVES = registerBlock("darklands_oak_leaves", BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_LEAVES).mapColor(MapColor.COLOR_BLACK).strength(0.2F, 1.0F));
    /** 暗地橡木板。 */
    public static final DeferredBlock<Block> DARKLANDS_OAK_PLANKS = registerBlock("darklands_oak_planks", woodProps(2.0F, 5.0F, MapColor.COLOR_BROWN));
    /** 恐惧木原木。 */
    public static final DeferredBlock<RotatedPillarBlock> DREADWOOD_LOG = registerBlock("dreadwood_log",
            RotatedPillarBlock::new, woodProps(2.0F, 12.0F, MapColor.COLOR_RED));
    /** 恐惧木树叶。 */
    public static final DeferredBlock<Block> DREADWOOD_LEAVES = registerBlock("dreadwood_leaves", BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_LEAVES).mapColor(MapColor.COLOR_RED).strength(0.2F, 1.0F));
    /** 恐惧木板。 */
    public static final DeferredBlock<Block> DREADWOOD_PLANKS = registerBlock("dreadwood_planks", woodProps(2.0F, 5.0F, MapColor.COLOR_RED));
    /** 恐惧木栅栏（恐惧矿道支护）。 */
    public static final DeferredBlock<FenceBlock> DREADWOOD_FENCE = registerBlock("dreadwood_fence", FenceBlock::new, woodProps(2.0F, 5.0F, MapColor.COLOR_RED));
    /** 死亡树原木。 */
    public static final DeferredBlock<RotatedPillarBlock> DEAD_TREE_LOG = registerBlock("dead_tree_log",
            RotatedPillarBlock::new, woodProps(2.0F, 1.0F, MapColor.COLOR_GREEN));
    /** 恐惧之地泥土。 */
    public static final DeferredBlock<Block> DREADLANDS_DIRT = registerBlock("dreadlands_dirt",
            BlockBehaviour.Properties.ofFullCopy(Blocks.DIRT).mapColor(MapColor.COLOR_BROWN));


    // ---------------------------------------------------------------- 第三批结构建材（M10）
    /** 恐惧石砖。 */
    public static final DeferredBlock<Block> DREADSTONE_BRICK = registerBlock("dreadstone_brick", stoneProps(2.5F, 20.0F, MapColor.COLOR_RED));
    /** 雕纹恐惧石砖。 */
    public static final DeferredBlock<Block> CHISELED_DREADSTONE_BRICK = registerBlock("chiseled_dreadstone_brick", stoneProps(2.5F, 20.0F, MapColor.COLOR_RED));
    /** 裂纹恐惧石砖。 */
    public static final DeferredBlock<Block> CRACKED_DREADSTONE_BRICK = registerBlock("cracked_dreadstone_brick", stoneProps(2.5F, 20.0F, MapColor.COLOR_RED));
    /** 恐惧石砖台阶。 */
    public static final DeferredBlock<SlabBlock> DREADSTONE_BRICK_SLAB = registerBlock("dreadstone_brick_slab", SlabBlock::new, stoneProps(2.5F, 20.0F, MapColor.COLOR_RED));
    /** 恐惧石砖楼梯。 */
    public static final DeferredBlock<StairBlock> DREADSTONE_BRICK_STAIRS = registerBlock("dreadstone_brick_stairs",
            properties -> new StairBlock(Blocks.DEEPSLATE_BRICKS.defaultBlockState(), properties), stoneProps(2.5F, 20.0F, MapColor.COLOR_RED));
    /** 恐惧石砖栅栏。 */
    public static final DeferredBlock<FenceBlock> DREADSTONE_BRICK_FENCE = registerBlock("dreadstone_brick_fence", FenceBlock::new, stoneProps(2.5F, 20.0F, MapColor.COLOR_RED));
    /** 恐惧圆石。 */
    public static final DeferredBlock<Block> DREADSTONE_COBBLESTONE = registerBlock("dreadstone_cobblestone", stoneProps(3.3F, 20.0F, MapColor.COLOR_RED));
    /** 恐惧圆石台阶。 */
    public static final DeferredBlock<SlabBlock> DREADSTONE_COBBLESTONE_SLAB = registerBlock("dreadstone_cobblestone_slab", SlabBlock::new, stoneProps(3.3F, 20.0F, MapColor.COLOR_RED));
    /** 恐惧圆石楼梯。 */
    public static final DeferredBlock<StairBlock> DREADSTONE_COBBLESTONE_STAIRS = registerBlock("dreadstone_cobblestone_stairs",
            properties -> new StairBlock(Blocks.DEEPSLATE_BRICKS.defaultBlockState(), properties), stoneProps(3.3F, 20.0F, MapColor.COLOR_RED));
    /** 极乐石。 */
    public static final DeferredBlock<Block> ELYSIAN_STONE = registerBlock("elysian_stone", stoneProps(2.5F, 20.0F, MapColor.COLOR_LIGHT_BLUE));
    /** 极乐石砖。 */
    public static final DeferredBlock<Block> ELYSIAN_STONE_BRICK = registerBlock("elysian_stone_brick", stoneProps(2.5F, 20.0F, MapColor.COLOR_LIGHT_BLUE));
    /** 雕纹极乐石砖。 */
    public static final DeferredBlock<Block> CHISELED_ELYSIAN_STONE_BRICK = registerBlock("chiseled_elysian_stone_brick", stoneProps(2.5F, 20.0F, MapColor.COLOR_LIGHT_BLUE));
    /** 裂纹极乐石砖。 */
    public static final DeferredBlock<Block> CRACKED_ELYSIAN_STONE_BRICK = registerBlock("cracked_elysian_stone_brick", stoneProps(2.5F, 20.0F, MapColor.COLOR_LIGHT_BLUE));
    /** 极乐石砖台阶。 */
    public static final DeferredBlock<SlabBlock> ELYSIAN_STONE_BRICK_SLAB = registerBlock("elysian_stone_brick_slab", SlabBlock::new, stoneProps(2.5F, 20.0F, MapColor.COLOR_LIGHT_BLUE));
    /** 极乐石砖楼梯。 */
    public static final DeferredBlock<StairBlock> ELYSIAN_STONE_BRICK_STAIRS = registerBlock("elysian_stone_brick_stairs",
            properties -> new StairBlock(Blocks.DEEPSLATE_BRICKS.defaultBlockState(), properties), stoneProps(2.5F, 20.0F, MapColor.COLOR_LIGHT_BLUE));
    /** 极乐石砖栅栏。 */
    public static final DeferredBlock<FenceBlock> ELYSIAN_STONE_BRICK_FENCE = registerBlock("elysian_stone_brick_fence", FenceBlock::new, stoneProps(2.5F, 20.0F, MapColor.COLOR_LIGHT_BLUE));
    /** 极乐圆石。 */
    public static final DeferredBlock<Block> ELYSIAN_COBBLESTONE = registerBlock("elysian_cobblestone", stoneProps(3.3F, 20.0F, MapColor.COLOR_PURPLE));
    /** 极乐圆石台阶。 */
    public static final DeferredBlock<SlabBlock> ELYSIAN_COBBLESTONE_SLAB = registerBlock("elysian_cobblestone_slab", SlabBlock::new, stoneProps(3.3F, 20.0F, MapColor.COLOR_LIGHT_BLUE));
    /** 以太石。 */
    public static final DeferredBlock<Block> ETHAXIUM = registerBlock("ethaxium", stoneProps(100.0F, java.lang.Float.MAX_VALUE, MapColor.WOOL));
    /** 以太砖。 */
    public static final DeferredBlock<Block> ETHAXIUM_BRICK = registerBlock("ethaxium_brick", stoneProps(100.0F, java.lang.Float.MAX_VALUE, MapColor.WOOL));
    /** 雕纹以太砖。 */
    public static final DeferredBlock<Block> CHISELED_ETHAXIUM_BRICK = registerBlock("chiseled_ethaxium_brick", stoneProps(100.0F, java.lang.Float.MAX_VALUE, MapColor.WOOL));
    /** 裂纹以太砖。 */
    public static final DeferredBlock<Block> CRACKED_ETHAXIUM_BRICK = registerBlock("cracked_ethaxium_brick", stoneProps(100.0F, java.lang.Float.MAX_VALUE, MapColor.WOOL));
    /** 以太砖台阶。 */
    public static final DeferredBlock<SlabBlock> ETHAXIUM_BRICK_SLAB = registerBlock("ethaxium_brick_slab", SlabBlock::new, stoneProps(100.0F, java.lang.Float.MAX_VALUE, MapColor.WOOL));
    /** 以太砖楼梯。 */
    public static final DeferredBlock<StairBlock> ETHAXIUM_BRICK_STAIRS = registerBlock("ethaxium_brick_stairs",
            properties -> new StairBlock(Blocks.DEEPSLATE_BRICKS.defaultBlockState(), properties), stoneProps(100.0F, java.lang.Float.MAX_VALUE, MapColor.WOOL));
    /** 以太栅栏。 */
    public static final DeferredBlock<FenceBlock> ETHAXIUM_FENCE = registerBlock("ethaxium_fence", FenceBlock::new, stoneProps(100.0F, java.lang.Float.MAX_VALUE, MapColor.WOOL));
    /** 以太柱。 */
    public static final DeferredBlock<RotatedPillarBlock> ETHAXIUM_PILLAR = registerBlock("ethaxium_pillar",
            RotatedPillarBlock::new, stoneProps(100.0F, java.lang.Float.MAX_VALUE, MapColor.WOOL));
    /** 暗以太砖。 */
    public static final DeferredBlock<Block> DARK_ETHAXIUM_BRICK = registerBlock("dark_ethaxium_brick", stoneProps(150.0F, java.lang.Float.MAX_VALUE, MapColor.STONE));
    /** 雕纹暗以太砖。 */
    public static final DeferredBlock<Block> CHISELED_DARK_ETHAXIUM_BRICK = registerBlock("chiseled_dark_ethaxium_brick", stoneProps(150.0F, java.lang.Float.MAX_VALUE, MapColor.STONE));
    /** 暗以太砖台阶。 */
    public static final DeferredBlock<SlabBlock> DARK_ETHAXIUM_BRICK_SLAB = registerBlock("dark_ethaxium_brick_slab", SlabBlock::new, stoneProps(150.0F, java.lang.Float.MAX_VALUE, MapColor.STONE));
    /** 暗以太砖楼梯。 */
    public static final DeferredBlock<StairBlock> DARK_ETHAXIUM_BRICK_STAIRS = registerBlock("dark_ethaxium_brick_stairs",
            properties -> new StairBlock(Blocks.DEEPSLATE_BRICKS.defaultBlockState(), properties), stoneProps(150.0F, java.lang.Float.MAX_VALUE, MapColor.STONE));
    /** 暗以太砖栅栏。 */
    public static final DeferredBlock<FenceBlock> DARK_ETHAXIUM_BRICK_FENCE = registerBlock("dark_ethaxium_brick_fence", FenceBlock::new, stoneProps(150.0F, java.lang.Float.MAX_VALUE, MapColor.STONE));
    /** 暗以太柱。 */
    public static final DeferredBlock<RotatedPillarBlock> DARK_ETHAXIUM_PILLAR = registerBlock("dark_ethaxium_pillar",
            RotatedPillarBlock::new, stoneProps(150.0F, java.lang.Float.MAX_VALUE, MapColor.STONE));
    /** 奥莫索石。 */
    public static final DeferredBlock<Block> OMOTHOL_STONE = registerBlock("omothol_stone", stoneProps(10.0F, 12.0F, MapColor.COLOR_BLACK));
    /** 钙化石。 */
    public static final DeferredBlock<Block> CALCIFIED_STONE = registerBlock("calcified_stone", stoneProps(12.0F, 30.0F, MapColor.COLOR_GRAY));
    /** 恐惧金属块。 */
    public static final DeferredBlock<Block> DREADIUM_BLOCK = registerBlock("dreadium_block", metalProperties());
    /** 木箱。 */
    public static final DeferredBlock<Block> WOODEN_CRATE = registerBlock("wooden_crate", woodProps(3.0F, 6.0F, MapColor.WOOD));
    /** 封印锁。 */
    public static final DeferredBlock<Block> SEALING_LOCK = registerBlock("sealing_lock", com.shinoow.abyssalcraft.common.block.BlockSealingLock::new, stoneProps(2.5F, 20.0F, MapColor.STONE).noOcclusion());
    /** 解封的封印锁。 */
    public static final DeferredBlock<Block> UNLOCKED_SEALING_LOCK = registerBlock("unlocked_sealing_lock", stoneProps(2.5F, 20.0F, MapColor.STONE));


    // ---------------------------------------------------------------- 批次B：矿石、金属块、木套装、石制开关
    /** 渊素矿石。 */
    public static final DeferredBlock<Block> ABYSSALNITE_ORE = registerBlock("abyssalnite_ore", oreProps(3.0F, 6.0F));
    /** 珊瑚矿石。 */
    public static final DeferredBlock<Block> CORALIUM_ORE = registerBlock("coralium_ore", oreProps(3.0F, 6.0F));
    /** 硝石矿石。 */
    public static final DeferredBlock<Block> NITRE_ORE = registerBlock("nitre_ore", oreProps(3.0F, 6.0F));
    /** 深渊珊瑚矿石。 */
    public static final DeferredBlock<Block> ABYSSAL_CORALIUM_ORE = registerBlock("abyssal_coralium_ore", oreProps(3.0F, 6.0F));
    /** 深渊钻石矿石。 */
    public static final DeferredBlock<Block> ABYSSAL_DIAMOND_ORE = registerBlock("abyssal_diamond_ore", oreProps(5.0F, 10.0F));
    /** 深渊金矿石。 */
    public static final DeferredBlock<Block> ABYSSAL_GOLD_ORE = registerBlock("abyssal_gold_ore", oreProps(5.0F, 10.0F));
    /** 深渊铁矿石。 */
    public static final DeferredBlock<Block> ABYSSAL_IRON_ORE = registerBlock("abyssal_iron_ore", oreProps(3.0F, 6.0F));
    /** 深渊硝石矿石。 */
    public static final DeferredBlock<Block> ABYSSAL_NITRE_ORE = registerBlock("abyssal_nitre_ore", oreProps(3.0F, 6.0F));
    /** 珠光珊瑚矿石。 */
    public static final DeferredBlock<Block> PEARLESCENT_CORALIUM_ORE = registerBlock("pearlescent_coralium_ore", oreProps(8.0F, 10.0F));
    /** 液化珊瑚矿石。 */
    public static final DeferredBlock<Block> LIQUIFIED_CORALIUM_ORE = registerBlock("liquified_coralium_ore", oreProps(10.0F, 12.0F));
    /** 恐惧之地渊素矿石。 */
    public static final DeferredBlock<Block> DREADLANDS_ABYSSALNITE_ORE = registerBlock("dreadlands_abyssalnite_ore", oreProps(2.5F, 20.0F));
    /** 恐惧渊素矿石。 */
    public static final DeferredBlock<Block> DREADED_ABYSSALNITE_ORE = registerBlock("dreaded_abyssalnite_ore", oreProps(2.5F, 20.0F));

    /** 渊素块。 */
    public static final DeferredBlock<Block> BLOCK_OF_ABYSSALNITE = registerBlock("block_of_abyssalnite", metalProperties());
    /** 精炼珊瑚块。 */
    public static final DeferredBlock<Block> BLOCK_OF_REFINED_CORALIUM = registerBlock("block_of_refined_coralium", metalProperties());
    /** 恐惧之地淤泥。 */
    public static final DeferredBlock<Block> DREADLANDS_MUCK = registerBlock("dreadlands_muck",
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BROWN).strength(0.6F).sound(SoundType.GRAVEL));
    /** 恐惧之地草方块。 */
    public static final DeferredBlock<Block> DREADLANDS_GRASS = registerBlock("dreadlands_grass",
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BROWN).strength(0.4F).sound(SoundType.GRASS));

    /** 黑暗橡木台阶。 */
    public static final DeferredBlock<SlabBlock> DARKLANDS_OAK_SLAB = registerBlock("darklands_oak_slab", SlabBlock::new, woodProps(2.0F, 5.0F, MapColor.COLOR_BROWN).noOcclusion());
    /** 黑暗橡木楼梯。 */
    public static final DeferredBlock<StairBlock> DARKLANDS_OAK_STAIRS = registerBlock("darklands_oak_stairs",
            properties -> new StairBlock(Blocks.OAK_PLANKS.defaultBlockState(), properties), woodProps(2.0F, 5.0F, MapColor.COLOR_BROWN).noOcclusion());
    /** 黑暗橡木栅栏门。 */
    public static final DeferredBlock<FenceGateBlock> DARKLANDS_OAK_FENCE_GATE = registerBlock("darklands_oak_fence_gate",
            properties -> new FenceGateBlock(net.minecraft.world.level.block.state.properties.WoodType.OAK, properties), woodProps(2.0F, 5.0F, MapColor.COLOR_BROWN).noOcclusion());
    /** 黑暗橡木按钮。 */
    public static final DeferredBlock<ButtonBlock> DARKLANDS_OAK_BUTTON = registerBlock("darklands_oak_button",
            properties -> new ButtonBlock(BlockSetType.OAK, 30, properties), woodProps(0.5F, 0.5F, MapColor.COLOR_BROWN));
    /** 黑暗橡木压力板。 */
    public static final DeferredBlock<PressurePlateBlock> DARKLANDS_OAK_PRESSURE_PLATE = registerBlock("darklands_oak_pressure_plate",
            properties -> new PressurePlateBlock(BlockSetType.OAK, properties), woodProps(0.5F, 0.5F, MapColor.COLOR_BROWN));

    /** 恐惧木台阶。 */
    public static final DeferredBlock<SlabBlock> DREADWOOD_SLAB = registerBlock("dreadwood_slab", SlabBlock::new, woodProps(2.0F, 5.0F, MapColor.COLOR_RED).noOcclusion());
    /** 恐惧木楼梯。 */
    public static final DeferredBlock<StairBlock> DREADWOOD_STAIRS = registerBlock("dreadwood_stairs",
            properties -> new StairBlock(Blocks.OAK_PLANKS.defaultBlockState(), properties), woodProps(2.0F, 5.0F, MapColor.COLOR_RED).noOcclusion());
    /** 恐惧木栅栏门。 */
    public static final DeferredBlock<FenceGateBlock> DREADWOOD_FENCE_GATE = registerBlock("dreadwood_fence_gate",
            properties -> new FenceGateBlock(net.minecraft.world.level.block.state.properties.WoodType.OAK, properties), woodProps(2.0F, 5.0F, MapColor.COLOR_RED).noOcclusion());
    /** 恐惧木按钮。 */
    public static final DeferredBlock<ButtonBlock> DREADWOOD_BUTTON = registerBlock("dreadwood_button",
            properties -> new ButtonBlock(BlockSetType.OAK, 30, properties), woodProps(0.5F, 0.5F, MapColor.COLOR_RED));
    /** 恐惧木压力板。 */
    public static final DeferredBlock<PressurePlateBlock> DREADWOOD_PRESSURE_PLATE = registerBlock("dreadwood_pressure_plate",
            properties -> new PressurePlateBlock(BlockSetType.OAK, properties), woodProps(0.5F, 0.5F, MapColor.COLOR_RED));
    /** 恐惧之地木门。 */
    public static final DeferredBlock<DoorBlock> DREADWOOD_DOOR = registerBlock("dreadwood_door",
            properties -> new DoorBlock(BlockSetType.OAK, properties), woodNoOcclusion());

    /** 黑暗石按钮。 */
    public static final DeferredBlock<ButtonBlock> DARKSTONE_BUTTON = registerBlock("darkstone_button",
            properties -> new ButtonBlock(BlockSetType.STONE, 20, properties), stoneButtonProperties(0.6F, 12.0F));
    /** 黑暗石压力板。 */
    public static final DeferredBlock<PressurePlateBlock> DARKSTONE_PRESSURE_PLATE = registerBlock("darkstone_pressure_plate",
            properties -> new PressurePlateBlock(BlockSetType.STONE, properties), stonePlateProperties(0.6F, 12.0F));
    /** 深渊石按钮。 */
    public static final DeferredBlock<ButtonBlock> ABYSSAL_STONE_BUTTON = registerBlock("abyssal_stone_button",
            properties -> new ButtonBlock(BlockSetType.STONE, 20, properties), stoneButtonProperties(0.8F, 12.0F));
    /** 深渊石压力板。 */
    public static final DeferredBlock<PressurePlateBlock> ABYSSAL_STONE_PRESSURE_PLATE = registerBlock("abyssal_stone_pressure_plate",
            properties -> new PressurePlateBlock(BlockSetType.STONE, properties), stonePlateProperties(0.8F, 12.0F));
    /** 珊瑚石按钮。 */
    public static final DeferredBlock<ButtonBlock> CORALIUM_STONE_BUTTON = registerBlock("coralium_stone_button",
            properties -> new ButtonBlock(BlockSetType.STONE, 20, properties), stoneButtonProperties(0.6F, 12.0F));
    /** 珊瑚石压力板。 */
    public static final DeferredBlock<PressurePlateBlock> CORALIUM_STONE_PRESSURE_PLATE = registerBlock("coralium_stone_pressure_plate",
            properties -> new PressurePlateBlock(BlockSetType.STONE, properties), stonePlateProperties(0.6F, 12.0F));

    /** 恐惧圆石墙。 */
    public static final DeferredBlock<WallBlock> DREADSTONE_COBBLESTONE_WALL = registerBlock("dreadstone_cobblestone_wall", WallBlock::new, stoneProps(3.3F, 20.0F, MapColor.COLOR_RED));
    /** 乐土圆石墙。 */
    public static final DeferredBlock<WallBlock> ELYSIAN_COBBLESTONE_WALL = registerBlock("elysian_cobblestone_wall", WallBlock::new, stoneProps(3.3F, 20.0F, MapColor.COLOR_LIGHT_BLUE));

    public static final DeferredBlock<Block> ABYSSAL_ABYSSALNITE_ORE = registerBlock("abyssal_abyssalnite_ore",
            Block::new, oreProps(3.0F, 6.0F));
    public static final DeferredBlock<Block> CORALIUM_INFUSED_STONE = registerBlock("coralium_infused_stone",
            Block::new, oreProps(3.0F, 6.0F));
    public static final DeferredBlock<Block> CHA_GAROTH_ALTAR_BOTTOM = registerBlock("cha_garoth_altar_bottom",
            Block::new, altarProps());
    public static final DeferredBlock<Block> CHA_GAROTH_ALTAR_TOP = registerBlock("cha_garoth_altar_top",
            Block::new, altarProps());
    public static final DeferredBlock<PortalAnchorBlock> UNCHAINED_PORTAL_ANCHOR = registerBlock(
            "unchained_portal_anchor", props -> new PortalAnchorBlock(props, true), altarProps());

    // ---------------------------------------------------------------- 批次C：PE 能量网络 / 祭坛 / 生成器 / 杂项
    /**
     * 能量基座（无维度款，原作 {@code ACBlocks.energy_pedestal}）：PE 场的中心，给设备供能。
     * <p>
     * 下面 21 台 PE 机器的容量/层级/范围逐项照抄原作 {@code getMaxEnergy / getTier / getRange}：
     * tiered 款 pedestal/collector 是 {@code base * (1.5 + 0.5 * meta)}，
     * container 是 {@code 10000 * {2, 6, 24, 120}}，relay 是 {@code 600 + 100 * meta} 且范围 {@code 6 + 2 * meta}。
     */
    public static final DeferredBlock<Block> ENERGY_PEDESTAL = registerPeDevice("energy_pedestal",
            PeDeviceKind.PEDESTAL, 5_000, 0, 0);
    /** 能量收集器（无维度款，原作 {@code ACBlocks.energy_collector}）：从祭坛收集 PE。 */
    public static final DeferredBlock<Block> ENERGY_COLLECTOR = registerPeDevice("energy_collector",
            PeDeviceKind.COLLECTOR, 1_000, 0, 0);
    public static final DeferredBlock<Block> OVERWORLD_ENERGY_PEDESTAL = registerPeDevice("overworld_energy_pedestal",
            PeDeviceKind.PEDESTAL, 7_500, 1, 0);
    public static final DeferredBlock<Block> OVERWORLD_ENERGY_COLLECTOR = registerPeDevice("overworld_energy_collector",
            PeDeviceKind.COLLECTOR, 1_500, 1, 0);
    public static final DeferredBlock<Block> OVERWORLD_ENERGY_RELAY = registerPeDevice("overworld_energy_relay",
            PeDeviceKind.RELAY, 600, 1, 6);
    public static final DeferredBlock<MachineBlock> OVERWORLD_ENERGY_CONTAINER = registerPeMachine("overworld_energy_container",
            20_000, 1);
    public static final DeferredBlock<Block> ABYSSAL_WASTELAND_ENERGY_PEDESTAL = registerPeDevice("abyssal_wasteland_energy_pedestal",
            PeDeviceKind.PEDESTAL, 10_000, 2, 0);
    public static final DeferredBlock<Block> ABYSSAL_WASTELAND_ENERGY_COLLECTOR = registerPeDevice("abyssal_wasteland_energy_collector",
            PeDeviceKind.COLLECTOR, 2_000, 2, 0);
    public static final DeferredBlock<Block> ABYSSAL_WASTELAND_ENERGY_RELAY = registerPeDevice("abyssal_wasteland_energy_relay",
            PeDeviceKind.RELAY, 700, 2, 8);
    public static final DeferredBlock<MachineBlock> ABYSSAL_WASTELAND_ENERGY_CONTAINER = registerPeMachine("abyssal_wasteland_energy_container",
            60_000, 2);
    public static final DeferredBlock<Block> DREADLANDS_ENERGY_PEDESTAL = registerPeDevice("dreadlands_energy_pedestal",
            PeDeviceKind.PEDESTAL, 12_500, 3, 0);
    public static final DeferredBlock<Block> DREADLANDS_ENERGY_COLLECTOR = registerPeDevice("dreadlands_energy_collector",
            PeDeviceKind.COLLECTOR, 2_500, 3, 0);
    public static final DeferredBlock<Block> DREADLANDS_ENERGY_RELAY = registerPeDevice("dreadlands_energy_relay",
            PeDeviceKind.RELAY, 800, 3, 10);
    public static final DeferredBlock<MachineBlock> DREADLANDS_ENERGY_CONTAINER = registerPeMachine("dreadlands_energy_container",
            240_000, 3);
    public static final DeferredBlock<Block> OMOTHOL_ENERGY_PEDESTAL = registerPeDevice("omothol_energy_pedestal",
            PeDeviceKind.PEDESTAL, 15_000, 4, 0);
    public static final DeferredBlock<Block> OMOTHOL_ENERGY_COLLECTOR = registerPeDevice("omothol_energy_collector",
            PeDeviceKind.COLLECTOR, 3_000, 4, 0);
    public static final DeferredBlock<Block> OMOTHOL_ENERGY_RELAY = registerPeDevice("omothol_energy_relay",
            PeDeviceKind.RELAY, 900, 4, 12);
    public static final DeferredBlock<MachineBlock> OMOTHOL_ENERGY_CONTAINER = registerPeMachine("omothol_energy_container",
            1_200_000, 4);
    public static final DeferredBlock<Block> SACRIFICIAL_ALTAR = registerSacrificialAltar("sacrificial_altar", 0);
    public static final DeferredBlock<Block> OVERWORLD_SACRIFICIAL_ALTAR = registerSacrificialAltar("overworld_sacrificial_altar", 1);
    public static final DeferredBlock<Block> ABYSSAL_WASTELAND_SACRIFICIAL_ALTAR = registerSacrificialAltar("abyssal_wasteland_sacrificial_altar", 2);
    public static final DeferredBlock<Block> DREADLANDS_SACRIFICIAL_ALTAR = registerSacrificialAltar("dreadlands_sacrificial_altar", 3);
    public static final DeferredBlock<Block> OMOTHOL_SACRIFICIAL_ALTAR = registerSacrificialAltar("omothol_sacrificial_altar", 4);
    public static final DeferredBlock<Block> SPIRIT_ALTAR = registerBlock("spirit_altar",
            com.shinoow.abyssalcraft.common.block.SpiritAltarBlock::new, stoneProps(2.5F, 20.0F, MapColor.STONE));
    public static final DeferredBlock<Block> ALTAR = registerBlock("altar",
            Block::new, stoneProps(4.0F, 300.0F, MapColor.STONE).lightLevel(state -> 6).noOcclusion());
    public static final DeferredBlock<Block> CHAGAROTH_SPAWNER = registerBlock("chagaroth_spawner",
            p -> new com.shinoow.abyssalcraft.common.block.BlockSingleMobSpawner(p,
                    () -> ACEntities.CHAGAROTH.get(), 32, false), spawnerProps());
    public static final DeferredBlock<Block> DREADGUARD_SPAWNER = registerBlock("dreadguard_spawner",
            p -> new com.shinoow.abyssalcraft.common.block.BlockSingleMobSpawner(p,
                    () -> ACEntities.DREADGUARD.get(), 16, false), spawnerProps());
    public static final DeferredBlock<Block> GATEKEEPER_MINION_SPAWNER = registerBlock("gatekeeper_minion_spawner",
            p -> new com.shinoow.abyssalcraft.common.block.BlockSingleMobSpawner(p,
                    () -> ACEntities.GATEKEEPER_MINION.get(), 16, false), spawnerProps());
    public static final DeferredBlock<Block> JZAHAR_SPAWNER = registerBlock("jzahar_spawner",
            p -> new com.shinoow.abyssalcraft.common.block.BlockSingleMobSpawner(p,
                    () -> ACEntities.JZAHAR.get(), 12, true), spawnerProps());
    public static final DeferredBlock<Block> DEPTHS_GHOUL_HEAD = registerBlock("depths_ghoul_head",
            Block::new, headProps());
    public static final DeferredBlock<Block> DR_ORANGE_HEAD = registerBlock("dr_orange_head",
            Block::new, headProps());
    public static final DeferredBlock<Block> PETE_HEAD = registerBlock("pete_head",
            Block::new, headProps());
    public static final DeferredBlock<Block> MR_WILSON_HEAD = registerBlock("mr_wilson_head",
            Block::new, headProps());
    /** 恐惧之地蕴能石（原作 {@code BlockPSDL}：碰撞箱 0.2~0.8、硬度 50、抗性 3000、破坏时标记要塞已探索）。 */
    public static final DeferredBlock<com.shinoow.abyssalcraft.common.block.BlockPSDL> DREADLANDS_INFUSED_POWERSTONE =
            registerBlock("dreadlands_infused_powerstone",
            com.shinoow.abyssalcraft.common.block.BlockPSDL::new,
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .requiresCorrectToolForDrops()
                    .strength(50.0F, 3000.0F)
                    .sound(SoundType.STONE)
                    .noOcclusion());
    /** 湮灭弹核心（原作 {@code BlockODBcore}：碰撞箱 4/16~12/16，镐子 3 级）。 */
    public static final DeferredBlock<com.shinoow.abyssalcraft.common.block.BlockODBcore> ODB_CORE =
            registerBlock("odb_core", com.shinoow.abyssalcraft.common.block.BlockODBcore::new, stoneProps(3.0F, 0.0F, MapColor.METAL));
    /** 湮灭弹（原作 {@code BlockODB}：碰撞箱 0.1~0.8 高，红石/打火石/火焰弹/燃烧箭引爆）。 */
    public static final DeferredBlock<com.shinoow.abyssalcraft.common.block.BlockODB> OBLIVION_DEATHBOMB =
            BLOCKS.registerBlock("oblivion_deathbomb", com.shinoow.abyssalcraft.common.block.BlockODB::new,
                    stoneProps(3.0F, 0.0F, MapColor.METAL).noOcclusion());
    public static final DeferredBlock<Block> MURAL = registerBlockWithItem("mural",
            Block::new, com.shinoow.abyssalcraft.common.item.ItemMural::new, altarProps());
    public static final DeferredBlock<Block> SOLID_LAVA = registerBlock("solid_lava",
            Block::new, lavaProps());
    public static final DeferredBlock<Block> SUMMONING_STATUE_BOTTOM = registerBlock("summoning_statue_bottom",
            Block::new, altarProps());
    public static final DeferredBlock<Block> SUMMONING_STATUE_TOP = registerBlock("summoning_statue_top",
            Block::new, altarProps());
    /** 原作 {@code BlockHouse}：木质音效、硬度 1、抗性无限，右键生成房屋（珊瑚ium 化玩家才会出真房子）。 */
    public static final DeferredBlock<BlockHouse> ENGRAVER_ON = registerBlock("engraver_on",
            BlockHouse::new, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.WOOD)
                    .strength(1.0F, java.lang.Float.MAX_VALUE)
                    .sound(SoundType.WOOD)
                    .noOcclusion());
    public static final DeferredBlock<Block> BLOCK_OF_ETHAXIUM = registerBlock("block_of_ethaxium",
            Block::new, stoneProps(4.0F, java.lang.Float.MAX_VALUE, MapColor.WOOL));
    public static final DeferredBlock<StairBlock> ELYSIAN_COBBLESTONE_STAIRS = registerBlock("elysian_cobblestone_stairs",
            p -> new StairBlock(ELYSIAN_COBBLESTONE.get().defaultBlockState(), p), stoneProps(3.3F, 20.0F, MapColor.COLOR_LIGHT_BLUE));
    public static final DeferredBlock<FenceBlock> DARKLANDS_OAK_FENCE = registerBlock("darklands_oak_fence",
            FenceBlock::new, woodProps(2.0F, 5.0F, MapColor.COLOR_BROWN));
    public static final DeferredBlock<ACPlantBlock> DARKLANDS_OAK_SAPLING = registerBlock("darklands_oak_sapling",
            ACPlantBlock::new, plantProps());
    public static final DeferredBlock<ACPlantBlock> DREADWOOD_SAPLING = registerBlock("dreadwood_sapling",
            ACPlantBlock::new, plantProps());
    public static final DeferredBlock<ACPlantBlock> LUMINOUS_THISTLE = registerBlock("luminous_thistle",
            ACPlantBlock::new, glowPlantProps());
    public static final DeferredBlock<ACPlantBlock> WASTELAND_THORN = registerBlock("wasteland_thorn",
            ACPlantBlock::new, plantProps());

    /**
     * PE 网络全部机器（无维度款 2 台 + 4 维度 ×3，共用一种方块实体类型）。
     * <p>
     * 无维度款 {@code energy_pedestal} / {@code energy_collector} 必须在这里：方块实体类型是按这份
     * 列表校验合法方块的，漏掉的话往世界里放一台就会抛
     * {@code Invalid block entity abyssalcraft:pe_device ... got Block{abyssalcraft:energy_collector}} 并崩服。
     */
    public static final java.util.List<DeferredBlock<?>> PE_DEVICES = java.util.List.of(
            ENERGY_PEDESTAL, ENERGY_COLLECTOR,
            OVERWORLD_ENERGY_PEDESTAL, OVERWORLD_ENERGY_COLLECTOR, OVERWORLD_ENERGY_RELAY, ABYSSAL_WASTELAND_ENERGY_PEDESTAL, ABYSSAL_WASTELAND_ENERGY_COLLECTOR, ABYSSAL_WASTELAND_ENERGY_RELAY, DREADLANDS_ENERGY_PEDESTAL, DREADLANDS_ENERGY_COLLECTOR, DREADLANDS_ENERGY_RELAY, OMOTHOL_ENERGY_PEDESTAL, OMOTHOL_ENERGY_COLLECTOR, OMOTHOL_ENERGY_RELAY);

    /** 批次B 的 blockstate / 模型 / 文案规格（注册名, 形态, 主贴图, 副贴图）。 */
    public static final java.util.List<String[]> BATCH_B_DECOR = java.util.List.of(
            new String[]{"abyssalnite_ore", "block", "abyssalnite_ore", ""},
            new String[]{"coralium_ore", "block", "coralium_ore", ""},
            new String[]{"nitre_ore", "block", "nitre_ore", ""},
            new String[]{"abyssal_coralium_ore", "block", "abyssal_coralium_ore", ""},
            new String[]{"abyssal_diamond_ore", "block", "abyssal_diamond_ore", ""},
            new String[]{"abyssal_gold_ore", "block", "abyssal_gold_ore", ""},
            new String[]{"abyssal_iron_ore", "block", "abyssal_iron_ore", ""},
            new String[]{"abyssal_nitre_ore", "block", "abyssal_nitre_ore", ""},
            new String[]{"pearlescent_coralium_ore", "block", "pearlescent_coralium_ore", ""},
            new String[]{"liquified_coralium_ore", "block", "liquified_coralium_ore", ""},
            new String[]{"dreadlands_abyssalnite_ore", "block", "dreadlands_abyssalnite_ore", ""},
            new String[]{"dreaded_abyssalnite_ore", "block", "dreaded_abyssalnite_ore", ""},
            new String[]{"block_of_abyssalnite", "block", "block_of_abyssalnite", ""},
            new String[]{"block_of_refined_coralium", "block", "block_of_refined_coralium", ""},
            new String[]{"dreadlands_muck", "block", "dreadlands_muck", ""},
            new String[]{"dreadlands_grass", "grass3", "dreadlands_grass_bottom", "dreadlands_grass_side"},
            new String[]{"darklands_oak_slab", "slab", "dltplank", ""},
            new String[]{"darklands_oak_stairs", "stairs", "dltplank", ""},
            new String[]{"darklands_oak_fence_gate", "fence_gate", "dltplank", ""},
            new String[]{"darklands_oak_button", "button", "dltplank", ""},
            new String[]{"darklands_oak_pressure_plate", "pressure_plate", "dltplank", ""},
            new String[]{"dreadwood_slab", "slab", "drtplank", ""},
            new String[]{"dreadwood_stairs", "stairs", "drtplank", ""},
            new String[]{"dreadwood_fence_gate", "fence_gate", "drtplank", ""},
            new String[]{"dreadwood_button", "button", "drtplank", ""},
            new String[]{"dreadwood_pressure_plate", "pressure_plate", "drtplank", ""},
            new String[]{"darkstone_button", "button", "ds", ""},
            new String[]{"darkstone_pressure_plate", "pressure_plate", "ds", ""},
            new String[]{"abyssal_stone_button", "button", "as", ""},
            new String[]{"abyssal_stone_pressure_plate", "pressure_plate", "as", ""},
            new String[]{"coralium_stone_button", "button", "cstone", ""},
            new String[]{"coralium_stone_pressure_plate", "pressure_plate", "cstone", ""},
            new String[]{"dreadstone_cobblestone_wall", "wall", "dreadstonecobblestone", ""},
            new String[]{"elysian_cobblestone_wall", "wall", "abyssalnitecobblestone", ""}
    );


    // ---------------------------------------------------------------- 批次E：晶体簇方块
    /** 26 种元素的晶体簇方块，顺序与 {@link ACItems#CRYSTAL_ELEMENTS} 一致。 */
    public static final java.util.List<DeferredBlock<CrystalClusterBlock>> CRYSTAL_CLUSTERS =
            new java.util.ArrayList<>();

    static {
        for (String element : ACItems.CRYSTAL_ELEMENTS) {
            CRYSTAL_CLUSTERS.add(registerBlock(element + "_crystal_cluster",
                    CrystalClusterBlock::new,
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.COLOR_PURPLE)
                            .strength(4.0F, 8.0F)
                            .sound(SoundType.GLASS)
                            .noOcclusion()
                            .lightLevel(state -> 3)));
        }
    }

    private static BlockBehaviour.Properties peDeviceProps() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.COLOR_PURPLE)
                .requiresCorrectToolForDrops()
                .strength(6.0F, 12.0F)
                .sound(SoundType.STONE)
                .noOcclusion();
    }

    private static BlockBehaviour.Properties altarProps() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.STONE)
                .requiresCorrectToolForDrops()
                .strength(6.0F, 12.0F)
                .sound(SoundType.STONE)
                .lightLevel(state -> 6)
                .noOcclusion();
    }

    /** 原作 {@code BlockSingleMobSpawner}：不可见、无碰撞、不可拾取（掉落表在 ACBlockLoot 里清空）。 */
    private static BlockBehaviour.Properties spawnerProps() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.STONE)
                .requiresCorrectToolForDrops()
                .strength(5.0F, 12.0F)
                .noCollission()
                .noOcclusion()
                .sound(SoundType.STONE);
    }

    private static BlockBehaviour.Properties headProps() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.STONE)
                .strength(1.0F, 4.0F)
                .sound(SoundType.STONE);
    }

    private static BlockBehaviour.Properties lavaProps() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.FIRE)
                .strength(1.0F, 4.0F)
                .lightLevel(state -> 15)
                .sound(SoundType.STONE);
    }

    private static BlockBehaviour.Properties plantProps() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.PLANT)
                .noCollission()
                .instabreak()
                .sound(SoundType.GRASS)
                .noOcclusion();
    }

    private static BlockBehaviour.Properties glowPlantProps() {
        return plantProps().lightLevel(state -> 8);
    }

    /** 按原作 {@code BlockACOre(harvest, hardness, resistance)} 的硬度/抗爆逐条设定。 */
    private static BlockBehaviour.Properties oreProps(float hardness, float resistance) {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.STONE)
                .requiresCorrectToolForDrops()
                .strength(hardness, resistance)
                .sound(SoundType.STONE);
    }
    private static BlockBehaviour.Properties oreProperties() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.STONE)
                .requiresCorrectToolForDrops()
                .strength(3.0F, 3.0F)
                .sound(SoundType.STONE);
    }

    private static BlockBehaviour.Properties woodNoOcclusion() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.WOOD)
                .strength(2.0F, 3.0F)
                .sound(SoundType.WOOD)
                .noOcclusion();
    }

    private static BlockBehaviour.Properties woodButtonProperties() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.WOOD)
                .noCollission()
                .strength(0.5F)
                .sound(SoundType.WOOD);
    }

    private static BlockBehaviour.Properties woodPlateProperties() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.WOOD)
                .noCollission()
                .strength(0.5F)
                .sound(SoundType.WOOD);
    }

    /** 石质按钮：原作三种石按钮的硬度/抗性各不相同（黑石 0.6/12、深渊石 0.8/12、珊瑚石 0.6/12）。 */
    private static BlockBehaviour.Properties stoneButtonProperties(float hardness, float resistance) {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.STONE)
                .noCollission()
                .strength(hardness, resistance)
                .sound(SoundType.STONE);
    }

    /** 石质压力板：数值与同材质按钮一致。 */
    private static BlockBehaviour.Properties stonePlateProperties(float hardness, float resistance) {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.STONE)
                .noCollission()
                .strength(hardness, resistance)
                .sound(SoundType.STONE);
    }

    /** 第三批建材：(注册名, 形态, 主贴图, 副贴图)，供 blockstate / 模型 / 语言生成使用。 */
    public static final java.util.List<String[]> STRUCTURE_DECOR = java.util.List.of(
            new String[]{"dreadstone_brick", "block", "drsb", ""},
            new String[]{"chiseled_dreadstone_brick", "block", "drsbc", ""},
            new String[]{"cracked_dreadstone_brick", "block", "drsbcr", ""},
            new String[]{"dreadstone_brick_slab", "slab", "drsb", ""},
            new String[]{"dreadstone_brick_stairs", "stairs", "drsb", ""},
            new String[]{"dreadstone_brick_fence", "fence", "drsb", ""},
            new String[]{"dreadstone_cobblestone", "block", "dreadstonecobblestone", ""},
            new String[]{"dreadstone_cobblestone_slab", "slab", "dreadstonecobblestone", ""},
            new String[]{"dreadstone_cobblestone_stairs", "stairs", "dreadstonecobblestone", ""},
            new String[]{"elysian_stone", "block", "abydrs", ""},
            new String[]{"elysian_stone_brick", "block", "abydrsb", ""},
            new String[]{"chiseled_elysian_stone_brick", "block", "abydrsbc", ""},
            new String[]{"cracked_elysian_stone_brick", "block", "abydrsbcr", ""},
            new String[]{"elysian_stone_brick_slab", "slab", "abydrsb", ""},
            new String[]{"elysian_stone_brick_stairs", "stairs", "abydrsb", ""},
            new String[]{"elysian_stone_brick_fence", "fence", "abydrsb", ""},
            new String[]{"elysian_cobblestone", "block", "abyssalnitecobblestone", ""},
            new String[]{"elysian_cobblestone_slab", "slab", "abyssalnitecobblestone", ""},
            new String[]{"ethaxium", "block", "eth", ""},
            new String[]{"ethaxium_brick", "block", "eb", ""},
            new String[]{"chiseled_ethaxium_brick", "block", "ebc", ""},
            new String[]{"cracked_ethaxium_brick", "block", "ebcr", ""},
            new String[]{"ethaxium_brick_slab", "slab", "eb", ""},
            new String[]{"ethaxium_brick_stairs", "stairs", "eb", ""},
            new String[]{"ethaxium_fence", "fence", "eb", ""},
            new String[]{"ethaxium_pillar", "pillar", "ebp", "ebp_top"},
            new String[]{"dark_ethaxium_brick", "block", "deb", ""},
            new String[]{"chiseled_dark_ethaxium_brick", "block", "debc", ""},
            new String[]{"dark_ethaxium_brick_slab", "slab", "deb", ""},
            new String[]{"dark_ethaxium_brick_stairs", "stairs", "deb", ""},
            new String[]{"dark_ethaxium_brick_fence", "fence", "deb", ""},
            new String[]{"dark_ethaxium_pillar", "pillar", "debp", "debp_top"},
            new String[]{"omothol_stone", "block", "os", ""},
            new String[]{"calcified_stone", "block", "calcifiedstone", ""},
            new String[]{"dreadium_block", "metal", "bod", ""},
            new String[]{"wooden_crate", "wood", "crate", ""},
new String[]{"dreadwood_fence", "fence", "drtplank", ""},
            new String[]{"sealing_lock", "block", "sealinglock_misc", ""},
            new String[]{"unlocked_sealing_lock", "block", "sealinglock_misc", ""}
    );


    // ---------------------------------------------------------------- 深渊荒原建材（M10 第四批）
    /** 深渊石。 */
    public static final DeferredBlock<Block> ABYSSAL_STONE = registerBlock("abyssal_stone", stoneProps(1.8F, 12.0F, MapColor.COLOR_GREEN));
    /** 深渊石砖。 */
    public static final DeferredBlock<Block> ABYSSAL_STONE_BRICK = registerBlock("abyssal_stone_brick", stoneProps(1.8F, 12.0F, MapColor.COLOR_GREEN));

    /** 暗地橡木门：深渊要塞的木门（原作 darklands_oak_door）。 */
    public static final DeferredBlock<DoorBlock> DARKLANDS_OAK_DOOR = registerBlock("darklands_oak_door",
            properties -> new DoorBlock(BlockSetType.OAK, properties),
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.WOOD)
                    .strength(3.0F)
                    .sound(SoundType.WOOD)
                    .noOcclusion());
    /** 錾制深渊石砖。 */
    public static final DeferredBlock<Block> CHISELED_ABYSSAL_STONE_BRICK = registerBlock("chiseled_abyssal_stone_brick", stoneProps(1.8F, 12.0F, MapColor.COLOR_GREEN));
    /** 裂纹深渊石砖。 */
    public static final DeferredBlock<Block> CRACKED_ABYSSAL_STONE_BRICK = registerBlock("cracked_abyssal_stone_brick", stoneProps(1.8F, 12.0F, MapColor.COLOR_GREEN));
    /** 深渊石砖台阶。 */
    public static final DeferredBlock<SlabBlock> ABYSSAL_STONE_BRICK_SLAB = registerBlock("abyssal_stone_brick_slab", SlabBlock::new, stoneProps(1.8F, 12.0F, MapColor.COLOR_GREEN));
    /** 深渊石砖楼梯。 */
    public static final DeferredBlock<StairBlock> ABYSSAL_STONE_BRICK_STAIRS = registerBlock("abyssal_stone_brick_stairs",
            properties -> new StairBlock(Blocks.DEEPSLATE_BRICKS.defaultBlockState(), properties), stoneProps(1.65F, 12.0F, MapColor.COLOR_GREEN));
    /** 深渊石砖栅栏。 */
    public static final DeferredBlock<FenceBlock> ABYSSAL_STONE_BRICK_FENCE = registerBlock("abyssal_stone_brick_fence", FenceBlock::new, stoneProps(1.8F, 12.0F, MapColor.COLOR_GREEN));
    /** 珊瑚石。 */
    public static final DeferredBlock<Block> CORALIUM_STONE = registerBlock("coralium_stone", stoneProps(1.5F, 10.0F, MapColor.COLOR_CYAN));
    /** 珊瑚砖块。 */
    public static final DeferredBlock<Block> CORALIUM_STONE_BRICK = registerBlock("coralium_stone_brick", stoneProps(1.5F, 10.0F, MapColor.COLOR_CYAN));
    /** 錾制珊瑚砖块。 */
    public static final DeferredBlock<Block> CHISELED_CORALIUM_STONE_BRICK = registerBlock("chiseled_coralium_stone_brick", stoneProps(1.5F, 10.0F, MapColor.COLOR_CYAN));
    /** 裂纹珊瑚砖块。 */
    public static final DeferredBlock<Block> CRACKED_CORALIUM_STONE_BRICK = registerBlock("cracked_coralium_stone_brick", stoneProps(1.5F, 10.0F, MapColor.COLOR_CYAN));
    /** 珊瑚砖台阶。 */
    public static final DeferredBlock<SlabBlock> CORALIUM_STONE_BRICK_SLAB = registerBlock("coralium_stone_brick_slab", SlabBlock::new, stoneProps(1.5F, 10.0F, MapColor.COLOR_CYAN));
    /** 珊瑚砖楼梯。 */
    public static final DeferredBlock<StairBlock> CORALIUM_STONE_BRICK_STAIRS = registerBlock("coralium_stone_brick_stairs",
            properties -> new StairBlock(Blocks.DEEPSLATE_BRICKS.defaultBlockState(), properties), stoneProps(1.5F, 10.0F, MapColor.COLOR_CYAN));
    /** 珊瑚砖栅栏。 */
    public static final DeferredBlock<FenceBlock> CORALIUM_STONE_BRICK_FENCE = registerBlock("coralium_stone_brick_fence", FenceBlock::new, stoneProps(1.5F, 10.0F, MapColor.COLOR_CYAN));
    /** 深渊圆石。 */
    public static final DeferredBlock<Block> ABYSSAL_COBBLESTONE = registerBlock("abyssal_cobblestone", stoneProps(2.6F, 12.0F, MapColor.COLOR_GREEN));
    /** 深渊圆石台阶。 */
    public static final DeferredBlock<SlabBlock> ABYSSAL_COBBLESTONE_SLAB = registerBlock("abyssal_cobblestone_slab", SlabBlock::new, stoneProps(2.6F, 12.0F, MapColor.COLOR_GREEN));
    /** 深渊圆石楼梯。 */
    public static final DeferredBlock<StairBlock> ABYSSAL_COBBLESTONE_STAIRS = registerBlock("abyssal_cobblestone_stairs",
            properties -> new StairBlock(Blocks.DEEPSLATE_BRICKS.defaultBlockState(), properties), stoneProps(2.6F, 12.0F, MapColor.COLOR_GREEN));
    /** 深渊圆石墙。 */
    public static final DeferredBlock<WallBlock> ABYSSAL_COBBLESTONE_WALL = registerBlock("abyssal_cobblestone_wall", WallBlock::new, stoneProps(2.6F, 12.0F, MapColor.COLOR_GREEN));
    /** 珊瑚圆石。 */
    public static final DeferredBlock<Block> CORALIUM_COBBLESTONE = registerBlock("coralium_cobblestone", stoneProps(2.0F, 10.0F, MapColor.COLOR_CYAN));
    /** 珊瑚圆石台阶。 */
    public static final DeferredBlock<SlabBlock> CORALIUM_COBBLESTONE_SLAB = registerBlock("coralium_cobblestone_slab", SlabBlock::new, stoneProps(2.0F, 10.0F, MapColor.COLOR_CYAN));
    /** 珊瑚圆石楼梯。 */
    public static final DeferredBlock<StairBlock> CORALIUM_COBBLESTONE_STAIRS = registerBlock("coralium_cobblestone_stairs",
            properties -> new StairBlock(Blocks.DEEPSLATE_BRICKS.defaultBlockState(), properties), stoneProps(2.0F, 10.0F, MapColor.COLOR_CYAN));
    /** 珊瑚圆石墙。 */
    public static final DeferredBlock<WallBlock> CORALIUM_COBBLESTONE_WALL = registerBlock("coralium_cobblestone_wall", WallBlock::new, stoneProps(2.0F, 10.0F, MapColor.COLOR_CYAN));
    /** 深渊沙子。 */
    public static final DeferredBlock<com.shinoow.abyssalcraft.common.block.AbyssalSandBlock> ABYSSAL_SAND = registerBlock("abyssal_sand", com.shinoow.abyssalcraft.common.block.AbyssalSandBlock::new,
            stoneProperties().sound(SoundType.SAND).strength(0.5F));
    /** 深渊熔沙。 */
    public static final DeferredBlock<Block> FUSED_ABYSSAL_SAND = registerBlock("fused_abyssal_sand", stoneProperties());
    /** 深渊沙玻璃。 */
    public static final DeferredBlock<Block> ABYSSAL_SAND_GLASS = registerBlock("abyssal_sand_glass",
            properties -> new net.minecraft.world.level.block.HalfTransparentBlock(properties),
            BlockBehaviour.Properties.of().mapColor(MapColor.SAND).strength(0.4F).sound(SoundType.GLASS).noOcclusion());

    /** 深渊荒原建材：(注册名, 形态, 主贴图, 副贴图[, 顶贴图])。 */
    public static final java.util.List<String[]> ABYSS_DECOR = java.util.List.of(
            new String[]{"abyssal_stone", "block", "as", ""},
            new String[]{"abyssal_stone_brick", "block", "asb", ""},
            new String[]{"chiseled_abyssal_stone_brick", "block", "asbc", ""},
            new String[]{"cracked_abyssal_stone_brick", "block", "asbcr", ""},
            new String[]{"abyssal_stone_brick_slab", "slab", "asb", ""},
            new String[]{"abyssal_stone_brick_stairs", "stairs", "asb", ""},
            new String[]{"abyssal_stone_brick_fence", "fence", "asbf", ""},
            new String[]{"coralium_stone", "block", "cstone", ""},
            new String[]{"coralium_stone_brick", "block", "csb", ""},
            new String[]{"chiseled_coralium_stone_brick", "block", "csbc", ""},
            new String[]{"cracked_coralium_stone_brick", "block", "csbcr", ""},
            new String[]{"coralium_stone_brick_slab", "slab", "csb", ""},
            new String[]{"coralium_stone_brick_stairs", "stairs", "csb", ""},
            new String[]{"coralium_stone_brick_fence", "fence", "csb", ""},
            new String[]{"abyssal_cobblestone", "block", "abyssalcobblestone", ""},
            new String[]{"abyssal_cobblestone_slab", "slab", "abyssalcobblestone", ""},
            new String[]{"abyssal_cobblestone_stairs", "stairs", "abyssalcobblestone", ""},
            new String[]{"abyssal_cobblestone_wall", "wall", "abyssalcobblestone", ""},
            new String[]{"coralium_cobblestone", "block", "coraliumcobblestone", ""},
            new String[]{"coralium_cobblestone_slab", "slab", "coraliumcobblestone", ""},
            new String[]{"coralium_cobblestone_stairs", "stairs", "coraliumcobblestone", ""},
            new String[]{"coralium_cobblestone_wall", "wall", "coraliumcobblestone", ""},
            new String[]{"abyssal_sand", "sand", "abyssalsand", ""},
            new String[]{"fused_abyssal_sand", "grass", "abyssalsand", "fusedabyssalsand_side", "fusedabyssalsand"},
            new String[]{"abyssal_sand_glass", "glass", "abyssalsandglass", ""}
    );

    /** 批次C 的 blockstate / 模型 / 文案规格。 */
    public static final java.util.List<String[]> BATCH_C_DECOR = java.util.List.of(
            new String[]{"abyssal_abyssalnite_ore", "block", "abyssal_abyssalnite_ore", ""},
            new String[]{"coralium_infused_stone", "block", "cstone", ""},
            new String[]{"cha_garoth_altar_bottom", "block", "monolithstone", ""},
            new String[]{"cha_garoth_altar_top", "block", "monolithstone", ""},
            new String[]{"unchained_portal_anchor", "block", "unchained_portal_anchor", ""},
            new String[]{"overworld_energy_pedestal", "block", "energycontainer", ""},
            new String[]{"overworld_energy_collector", "block", "energycontainer", ""},
            new String[]{"overworld_energy_relay", "block", "energycontainer", ""},
            new String[]{"overworld_energy_container", "block", "energycontainer", ""},
            new String[]{"abyssal_wasteland_energy_pedestal", "block", "energycontainer", ""},
            new String[]{"abyssal_wasteland_energy_collector", "block", "energycontainer", ""},
            new String[]{"abyssal_wasteland_energy_relay", "block", "energycontainer", ""},
            new String[]{"abyssal_wasteland_energy_container", "block", "energycontainer", ""},
            new String[]{"dreadlands_energy_pedestal", "block", "energycontainer", ""},
            new String[]{"dreadlands_energy_collector", "block", "energycontainer", ""},
            new String[]{"dreadlands_energy_relay", "block", "energycontainer", ""},
            new String[]{"dreadlands_energy_container", "block", "energycontainer", ""},
            new String[]{"omothol_energy_pedestal", "block", "energycontainer", ""},
            new String[]{"omothol_energy_collector", "block", "energycontainer", ""},
            new String[]{"omothol_energy_relay", "block", "energycontainer", ""},
            new String[]{"omothol_energy_container", "block", "energycontainer", ""},
            new String[]{"sacrificial_altar", "block", "monolithstone", ""},
            new String[]{"overworld_sacrificial_altar", "block", "monolithstone", ""},
            new String[]{"abyssal_wasteland_sacrificial_altar", "block", "monolithstone", ""},
            new String[]{"dreadlands_sacrificial_altar", "block", "monolithstone", ""},
            new String[]{"omothol_sacrificial_altar", "block", "monolithstone", ""},
            new String[]{"spirit_altar", "block", "monolithstone", ""},
            new String[]{"altar", "block", "monolithstone", ""},
            new String[]{"chagaroth_spawner", "block", "monolithstone", ""},
            new String[]{"dreadguard_spawner", "block", "monolithstone", ""},
            new String[]{"gatekeeper_minion_spawner", "block", "monolithstone", ""},
            new String[]{"jzahar_spawner", "block", "monolithstone", ""},
            new String[]{"depths_ghoul_head", "block", "depths_ghoul_head", ""},
            new String[]{"dr_orange_head", "block", "dr_orange_head", ""},
            new String[]{"pete_head", "block", "pete_head", ""},
            new String[]{"mr_wilson_head", "block", "mr_wilson_head", ""},
            new String[]{"dreadlands_infused_powerstone", "block", "dreadlands_infused_powerstone", ""},
            new String[]{"mural", "block", "monolithstone", ""},
            new String[]{"solid_lava", "block", "solid_lava", ""},
            new String[]{"summoning_statue_bottom", "block", "summoning_statue", ""},
            new String[]{"summoning_statue_top", "block", "summoning_statue", ""},
            new String[]{"engraver_on", "block", "crate", ""},
            new String[]{"block_of_ethaxium", "block", "block_of_ethaxium", ""},
            new String[]{"elysian_cobblestone_stairs", "stairs", "abyssalnitecobblestone", ""},
            new String[]{"darklands_oak_fence", "fence", "dltplank", ""},
            new String[]{"darklands_oak_sapling", "cross", "darklands_oak_sapling", ""},
            new String[]{"dreadwood_sapling", "cross", "dreadwood_sapling", ""},
            new String[]{"luminous_thistle", "cross", "luminous_thistle", ""},
            new String[]{"wasteland_thorn", "cross", "wasteland_thorn", ""}
    );

    /** 裂纹黑暗魂素砖：原作由深色砖底 + 裂纹叠加渲染。 */
    public static final DeferredBlock<Block> CRACKED_DARK_ETHAXIUM_BRICK = registerBlock("cracked_dark_ethaxium_brick",
            stoneProps(150.0F, java.lang.Float.MAX_VALUE, MapColor.STONE));

    /** 批次E 追加的建材规格。 */
    public static final java.util.List<String[]> BATCH_E_DECOR = java.util.List.<String[]>of(
            new String[]{"cracked_dark_ethaxium_brick", "block", "ethaxium_bricks/cracked_dark_bricks", ""}
    );

    /** 所有需要生成 blockstate / 模型 / 语言的建材。 */
    public static final java.util.List<String[]> ALL_DECOR = java.util.stream.Stream
            .concat(java.util.stream.Stream.concat(STRUCTURE_DECOR.stream(), ABYSS_DECOR.stream()),
                    java.util.stream.Stream.concat(java.util.stream.Stream.concat(BATCH_B_DECOR.stream(),
                            BATCH_C_DECOR.stream()), BATCH_E_DECOR.stream())).toList();

    private ACBlocks() {}

    private static DeferredBlock<StatueBlock> registerStatue(String name) {
        return registerBlock(name,
                StatueBlock::new,
                BlockBehaviour.Properties.of()
                        .mapColor(MapColor.STONE)
                        .requiresCorrectToolForDrops()
                        .strength(6.0F, 12.0F)
                        .sound(SoundType.STONE)
                        .noOcclusion());
    }

    /** 装饰雕像：硬度 6 / 抗性 12 / 石头音，与原作 {@code BlockDecorativeStatue} 完全一致。 */
    private static DeferredBlock<com.shinoow.abyssalcraft.common.block.DecorativeStatueBlock>
            registerDecorativeStatue(String name) {
        return registerBlockWithItem(name,
                com.shinoow.abyssalcraft.common.block.DecorativeStatueBlock::new,
                (block, props) -> new com.shinoow.abyssalcraft.common.item.ItemDecorativeStatue(block, props),
                BlockBehaviour.Properties.of()
                        .mapColor(MapColor.STONE)
                        .requiresCorrectToolForDrops()
                        .strength(6.0F, 12.0F)
                        .sound(SoundType.STONE)
                        .noOcclusion());
    }


    private static BlockBehaviour.Properties logProperties() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.WOOD)
                .strength(2.0F)
                .sound(SoundType.WOOD);
    }

    private static DeferredBlock<TombstoneBlock> registerTombstone(String name) {
        return registerBlock(name, TombstoneBlock::new,
                BlockBehaviour.Properties.of()
                        .mapColor(MapColor.STONE)
                        .requiresCorrectToolForDrops()
                        .strength(2.5F, 20.0F)
                        .sound(SoundType.STONE)
                        .noOcclusion());
    }


    /** 按原作 {@code BlockACStone/BlockACCobblestone} 枚举的硬度、抗爆、地图色逐条设定。 */
    private static BlockBehaviour.Properties stoneProps(float hardness, float resistance, MapColor mapColor) {
        return BlockBehaviour.Properties.of()
                .mapColor(mapColor)
                .requiresCorrectToolForDrops()
                .strength(hardness, resistance)
                .sound(SoundType.STONE);
    }
    private static BlockBehaviour.Properties stoneProperties() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.COLOR_BLACK)
                .requiresCorrectToolForDrops()
                .strength(1.65F, 12.0F)
                .sound(SoundType.STONE);
    }

    private static BlockBehaviour.Properties metalProperties() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(4.0F, 12.0F)
                .sound(SoundType.METAL);
    }

    /** 按原作 `BlockACBasic(Material.WOOD, hardness, resistance, SoundType.WOOD, mapColor)` 的木类属性。 */
    private static BlockBehaviour.Properties woodProps(float hardness, float resistance, MapColor color) {
        return BlockBehaviour.Properties.of()
                .mapColor(color)
                .strength(hardness, resistance)
                .sound(SoundType.WOOD);
    }
    private static BlockBehaviour.Properties woodProperties() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.WOOD)
                .strength(2.5F)
                .sound(SoundType.WOOD);
    }

    private static BlockBehaviour.Properties darkstoneBrick() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.COLOR_BLACK)
                .requiresCorrectToolForDrops()
                .strength(1.65F, 12.0F)
                .sound(SoundType.STONE);
    }

    private static BlockBehaviour.Properties machineProperties() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.STONE)
                .requiresCorrectToolForDrops()
                .strength(3.5F, 8.0F)
                .sound(SoundType.STONE);
    }

    private static DeferredBlock<Block> registerBlock(String name, BlockBehaviour.Properties properties) {
        DeferredBlock<Block> block = BLOCKS.registerBlock(name, Block::new, properties);
        ACItems.ITEMS.registerSimpleBlockItem(block);
        return block;
    }

    private static <T extends Block> DeferredBlock<T> registerBlock(String name,
                                                                   java.util.function.Function<BlockBehaviour.Properties, T> factory,
                                                                   BlockBehaviour.Properties properties) {
        DeferredBlock<T> block = BLOCKS.registerBlock(name, factory, properties);
        ACItems.ITEMS.registerSimpleBlockItem(block);
        return block;
    }

    /**
     * PE 机器方块 + 它自己的方块物品（原作 {@code ItemPEContainerBlock}：可存 PE、带 tier/range 提示、
     * 掉落保 {@code PotEnergy}）。容量/层级/范围直接交给方块，物品端反查方块取值。
     */
    /**
     * 带 GUI 的 tiered PE 容器（原作 {@code BlockTieredEnergyContainer extends BlockEnergyContainer}）。
     * 它跟无维度款 {@code energy_container} 共用同一套 GUI（PE 物品槽 + 充放电），
     * 差别只在容量 {@code 10000 * {2,6,24,120}} 和 {@code getTier()} 返回值。
     */
    private static DeferredBlock<MachineBlock> registerPeMachine(String name, int capacity, int tier) {
        DeferredBlock<MachineBlock> block = BLOCKS.registerBlock(name,
                props -> new MachineBlock(props, MachineKind.ENERGY_CONTAINER, capacity, tier),
                stoneProps(6.0F, 12.0F, MapColor.STONE));
        ACItems.ITEMS.register(name, () -> new com.shinoow.abyssalcraft.common.item.ItemPEContainer(
                block.get(), new net.minecraft.world.item.Item.Properties()));
        return block;
    }
    /**
     * 能量继电器 + 它的 PE 方块物品（原作 {@code BlockEnergyRelay} 挂 {@code ItemPEContainerBlock}）。
     */
    private static DeferredBlock<PeRelayBlock> registerPeRelay(String name) {
        DeferredBlock<PeRelayBlock> block = BLOCKS.registerBlock(name, PeRelayBlock::new,
                BlockBehaviour.Properties.of()
                        .mapColor(MapColor.COLOR_PURPLE)
                        .requiresCorrectToolForDrops()
                        .strength(6.0F, 12.0F)
                        .sound(SoundType.STONE)
                        .noOcclusion());
        ACItems.ITEMS.register(name, () -> new com.shinoow.abyssalcraft.common.item.ItemPEContainer(
                block.get(), new net.minecraft.world.item.Item.Properties()));
        return block;
    }
    private static DeferredBlock<Block> registerPeDevice(String name, PeDeviceKind kind,
                                                         int capacity, int tier, int range) {
        DeferredBlock<Block> block = BLOCKS.registerBlock(name,
                p -> (Block) (kind == PeDeviceKind.RELAY
                        ? new com.shinoow.abyssalcraft.common.block.TieredRelayBlock(kind, capacity, tier, range, p)
                        : new PeDeviceBlock(kind, capacity, tier, range, p)),
                peDeviceProps());
        ACItems.ITEMS.register(name, () -> new com.shinoow.abyssalcraft.common.item.ItemPEContainer(
                block.get(), new net.minecraft.world.item.Item.Properties()));
        return block;
    }

    /**
     * 献祭祭坛 + 它的方块物品（原作 {@code BlockSacrificialAltar} 挂 {@code ItemPEContainerBlock}）。
     * 注意不能用 {@code altarProps()}：那套属性带了 {@code lightLevel 6}，而原作献祭祭坛不发光。
     */
    private static DeferredBlock<Block> registerSacrificialAltar(String name, int tier) {
        DeferredBlock<Block> block = BLOCKS.registerBlock(name,
                p -> (Block) new com.shinoow.abyssalcraft.common.block.SacrificialAltarBlock(tier, p),
                sacrificialAltarProps());
        ACItems.ITEMS.register(name, () -> new com.shinoow.abyssalcraft.common.item.ItemPEContainer(
                block.get(), new net.minecraft.world.item.Item.Properties()));
        return block;
    }

    /** 原作 {@code BlockSacrificialAltar}：硬度 6 / 抗性 12 / 石音，无光源、非满方块。 */
    private static BlockBehaviour.Properties sacrificialAltarProps() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.STONE)
                .requiresCorrectToolForDrops()
                .strength(6.0F, 12.0F)
                .sound(SoundType.STONE)
                .noOcclusion();
    }

    /**
     * 注册方块并让它带自定义 {@link net.minecraft.world.item.BlockItem}（原作 {@code ItemBlockAC} 那一层：
     * 壁画要输出 "WIP"、衰败神像要输出两行说明，普通 {@code registerSimpleBlockItem} 办不到）。
     */
    private static <T extends Block> DeferredBlock<T> registerBlockWithItem(String name,
                                                                           java.util.function.Function<BlockBehaviour.Properties, T> blockFactory,
                                                                           java.util.function.BiFunction<T, net.minecraft.world.item.Item.Properties, ? extends net.minecraft.world.item.BlockItem> itemFactory,
                                                                           BlockBehaviour.Properties properties) {
        DeferredBlock<T> block = BLOCKS.registerBlock(name, blockFactory, properties);
        ACItems.ITEMS.register(name, () -> itemFactory.apply(block.get(),
                new net.minecraft.world.item.Item.Properties()));
        return block;
    }

    public static void register(IEventBus modBus) {
        BLOCKS.register(modBus);
    }
}