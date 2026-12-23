package com.shinoow.abyssalcraft.datagen;

import com.shinoow.abyssalcraft.AbyssalCraft;
import com.shinoow.abyssalcraft.common.block.StatueBlock;
import com.shinoow.abyssalcraft.registry.ACBlocks;
import net.minecraft.core.Direction;
import net.minecraft.data.PackOutput;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.client.model.generators.ConfiguredModel;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

import java.util.function.Supplier;

/**
 * 方块状态与方块模型生成。
 */
public final class ACBlockStateProvider extends BlockStateProvider {

    public ACBlockStateProvider(PackOutput output, ExistingFileHelper helper) {
        super(output, AbyssalCraft.MOD_ID, helper);
    }

    @Override
    protected void registerStatesAndModels() {
        doorBlock(ACBlocks.DARKLANDS_OAK_DOOR.get(),
                modLoc("block/darklands_oak_door_lower"), modLoc("block/darklands_oak_door_upper"));
        itemModels().withExistingParent("darklands_oak_door", "item/generated")
                .texture("layer0", modLoc("item/darklands_oak_door"));
        doorBlock(ACBlocks.DREADWOOD_DOOR.get(),
                modLoc("block/dreadwood_door_lower"), modLoc("block/dreadwood_door_upper"));
        itemModels().withExistingParent("dreadwood_door", "item/generated")
                .texture("layer0", modLoc("item/dreadwood_door"));
        cubeAll("darkstone", ACBlocks.DARKSTONE, "ds");
        cubeAll("dreadstone", ACBlocks.DREADSTONE, "drs");
        // pe_relay：原作 BlockEnergyRelay 用 Blockbench 手搭的 energyrelay 模型（20 段：石框 + 绿玻璃 + 十字指针），
        // blockstates/energyrelay.json 是 6 向 variant（north 不转、south 180、west 270、east 90、up -90 X、down 90 X）。
        // 之前这里是 cubeAll("pe_relay", "block/energycontainer")，地上看到的就是一整格方块，跟原作完全不是一个东西。
        var peRelayModel = models().getExistingFile(modLoc("block/energyrelay"));
        var peRelayBuilder = getVariantBuilder(ACBlocks.PE_RELAY.get());
        peRelayBuilder.partialState()
                .with(com.shinoow.abyssalcraft.common.block.PeDeviceBlock.FACING, Direction.NORTH)
                .modelForState().modelFile(peRelayModel).addModel()
                .partialState()
                .with(com.shinoow.abyssalcraft.common.block.PeDeviceBlock.FACING, Direction.SOUTH)
                .modelForState().modelFile(peRelayModel).rotationY(180).addModel()
                .partialState()
                .with(com.shinoow.abyssalcraft.common.block.PeDeviceBlock.FACING, Direction.WEST)
                .modelForState().modelFile(peRelayModel).rotationY(270).addModel()
                .partialState()
                .with(com.shinoow.abyssalcraft.common.block.PeDeviceBlock.FACING, Direction.EAST)
                .modelForState().modelFile(peRelayModel).rotationY(90).addModel()
                .partialState()
                .with(com.shinoow.abyssalcraft.common.block.PeDeviceBlock.FACING, Direction.UP)
                .modelForState().modelFile(peRelayModel).rotationX(-90).addModel()
                .partialState()
                .with(com.shinoow.abyssalcraft.common.block.PeDeviceBlock.FACING, Direction.DOWN)
                .modelForState().modelFile(peRelayModel).rotationX(90).addModel();
        cubeAll("monolithstone", ACBlocks.MONOLITHSTONE, "monolithstone");
        cubeAll("multi_block", ACBlocks.MULTI_BLOCK, "multiblock");


        // ---------------------------------------------------------------- 建材（M10）
        cubeAll("darkstone_brick", ACBlocks.DARKSTONE_BRICK, "dsb");
        cubeAll("chiseled_darkstone_brick", ACBlocks.CHISELED_DARKSTONE_BRICK, "dsbc");
        cubeAll("cracked_darkstone_brick", ACBlocks.CRACKED_DARKSTONE_BRICK, "dsbcr");
        cubeAll("glowing_darkstone_bricks", ACBlocks.GLOWING_DARKSTONE_BRICKS, "dsglow");
        cubeAll("darkstone_cobblestone", ACBlocks.DARKSTONE_COBBLESTONE, "dsc");
        slabBlock("darkstone_brick_slab", ACBlocks.DARKSTONE_BRICK_SLAB.get(), "dsb", "dsb");
        slabBlock("darkstone_cobblestone_slab", ACBlocks.DARKSTONE_COBBLESTONE_SLAB.get(), "dsc", "dsc");
        slabBlock("darkstone_slab", ACBlocks.DARKSTONE_SLAB.get(), "ds", "ds");
        stairsBlock("darkstone_brick_stairs", ACBlocks.DARKSTONE_BRICK_STAIRS.get(), "dsb");
        stairsBlock("darkstone_cobblestone_stairs", ACBlocks.DARKSTONE_COBBLESTONE_STAIRS.get(), "dsc");
        wallBlock("darkstone_cobblestone_wall", ACBlocks.DARKSTONE_COBBLESTONE_WALL.get(), "dsc");
        fenceBlock("darkstone_brick_fence", ACBlocks.DARKSTONE_BRICK_FENCE.get(), "dsbf");
        simpleBlockWithItem(ACBlocks.IDOL_OF_FADING.get(), models().getExistingFile(modLoc("block/idol_of_fading")));


        // ---------------------------------------------------------------- 结构与植被（M10 第二批）
        cubeAll("shoggoth_biomass", ACBlocks.SHOGGOTH_BIOMASS, "shoggothbiomass");
        cubeColumn("darklands_oak_log", ACBlocks.DARKLANDS_OAK_LOG.get(), "dlttside", "dltttop");
        cubeAll("darklands_oak_leaves", ACBlocks.DARKLANDS_OAK_LEAVES, "dlt_l");
        cubeAll("darklands_oak_planks", ACBlocks.DARKLANDS_OAK_PLANKS, "dltplank");
        cubeColumn("dreadwood_log", ACBlocks.DREADWOOD_LOG.get(), "drtside", "drttop");
        cubeAll("dreadwood_leaves", ACBlocks.DREADWOOD_LEAVES, "drt_l");
        cubeAll("dreadwood_planks", ACBlocks.DREADWOOD_PLANKS, "drtplank");
        cubeColumn("dead_tree_log", ACBlocks.DEAD_TREE_LOG.get(), "dead_tree", "dead_tree_top");
        cubeAll("dreadlands_dirt", ACBlocks.DREADLANDS_DIRT, "dreadlandsdirt");
        for (var tombstone : ACBlocks.TOMBSTONES) {
            String name = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(tombstone.get()).getPath();
            horizontalBlock(tombstone.get(), models().getExistingFile(modLoc("block/" + name)));
            itemModels().withExistingParent(name, modLoc("block/" + name));
        }


        // ---------------------------------------------------------------- 第三批结构建材（M10）
        for (String[] spec : ACBlocks.ALL_DECOR) {
            String name = spec[0];
            String kind = spec[1];
            String tex = spec[2];
            String tex2 = spec[3];
            // 四维度能量中继器不在这里生成：它们跟 pe_relay 一样是手搭的 tiered_energyrelay 模型 + 6 向，
            // 只有贴图 #4（该维度的石头）不同，见下面 relayVariants 段。
            if (name.endsWith("_energy_relay")) {
                continue;
            }
            Block block = net.minecraft.core.registries.BuiltInRegistries.BLOCK
                    .get(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("abyssalcraft", name));
            switch (kind) {
                case "slab" -> slabBlock(name, (net.minecraft.world.level.block.SlabBlock) block, tex, tex);
                case "stairs" -> stairsBlock(name, (net.minecraft.world.level.block.StairBlock) block, tex);
                case "fence" -> fenceBlock(name, (net.minecraft.world.level.block.FenceBlock) block, tex);
                case "pillar" -> cubeColumn(name, (net.minecraft.world.level.block.RotatedPillarBlock) block, tex, tex2);
                case "wall" -> wallBlock(name, (net.minecraft.world.level.block.WallBlock) block, tex);
                case "fence_gate" -> {
                    fenceGateBlock((net.minecraft.world.level.block.FenceGateBlock) block, modLoc("block/" + tex));
                    itemModels().withExistingParent(name, modLoc("block/" + name));
                }
                case "button" -> {
                    buttonBlock((net.minecraft.world.level.block.ButtonBlock) block, modLoc("block/" + tex));
                    itemModels().singleTexture(name, mcLoc("block/button_inventory"),
                            "texture", modLoc("block/" + tex));
                }
                case "pressure_plate" -> {
                    pressurePlateBlock((net.minecraft.world.level.block.PressurePlateBlock) block, modLoc("block/" + tex));
                    itemModels().singleTexture(name, modLoc("block/" + name), "texture", modLoc("block/" + tex));
                }
                case "grass3" -> {
                    simpleBlockWithItem(block, models().withExistingParent(name, "block/cube_bottom_top")
                            .texture("bottom", modLoc("block/" + tex))
                            .texture("side", modLoc("block/" + tex2))
                            .texture("top", mcLoc("block/grass_block_top")));
                }
                case "cross" -> {
                    simpleBlockWithItem(block, models().cross(name, modLoc("block/" + tex)).renderType("cutout"));
                }
                case "glass" -> simpleBlockWithItem(block, models().cubeAll(name, modLoc("block/" + tex)).renderType("translucent"));
                case "grass" -> simpleBlockWithItem(block, models().withExistingParent(name, "block/cube_bottom_top")
                        .texture("bottom", modLoc("block/" + tex))
                        .texture("side", modLoc("block/" + tex2))
                        .texture("top", mcLoc("block/grass_block_top")));
                // 有 FACING 的方块（四维度款能量中继器）要按 6 向出 variant，不能走 simpleBlock
                default -> {
                    var model = models().cubeAll(name, modLoc("block/" + tex));
                    if (block.defaultBlockState()
                            .hasProperty(com.shinoow.abyssalcraft.common.block.PeDeviceBlock.FACING)) {
                        getVariantBuilder(block)
                                .forAllStates(s -> ConfiguredModel.builder().modelFile(model).build());
                        itemModels().withExistingParent(name, modLoc("block/" + name));
                    } else {
                        simpleBlockWithItem(block, model);
                    }
                }
            }
        }

        // 四维度能量中继器：原作 4 个 blockstate 都指向 tiered_energyrelay 模型 + 各自的 defaults.textures."4"
        // （主世界 = 原版石头、荒原 = as、恐惧之地 = drs、奥莫索尔 = os），每个也是 6 向。
        String[][] tieredRelays = {
                {"overworld_energy_relay", "minecraft:block/stone"},
                {"abyssal_wasteland_energy_relay", "abyssalcraft:block/as"},
                {"dreadlands_energy_relay", "abyssalcraft:block/drs"},
                {"omothol_energy_relay", "abyssalcraft:block/os"},
        };
        var tieredRelayParent = models().getExistingFile(modLoc("block/tiered_energyrelay"));
        for (String[] spec : tieredRelays) {
            String name = spec[0];
            Block block = net.minecraft.core.registries.BuiltInRegistries.BLOCK
                    .get(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("abyssalcraft", name));
            var model = models().getBuilder(name + "_model")
                    .parent(tieredRelayParent)
                    .texture("4", net.minecraft.resources.ResourceLocation.parse(spec[1]));
            var builder = getVariantBuilder(block);
            builder.partialState()
                    .with(com.shinoow.abyssalcraft.common.block.PeDeviceBlock.FACING, Direction.NORTH)
                    .modelForState().modelFile(model).addModel()
                    .partialState()
                    .with(com.shinoow.abyssalcraft.common.block.PeDeviceBlock.FACING, Direction.SOUTH)
                    .modelForState().modelFile(model).rotationY(180).addModel()
                    .partialState()
                    .with(com.shinoow.abyssalcraft.common.block.PeDeviceBlock.FACING, Direction.WEST)
                    .modelForState().modelFile(model).rotationY(270).addModel()
                    .partialState()
                    .with(com.shinoow.abyssalcraft.common.block.PeDeviceBlock.FACING, Direction.EAST)
                    .modelForState().modelFile(model).rotationY(90).addModel()
                    .partialState()
                    .with(com.shinoow.abyssalcraft.common.block.PeDeviceBlock.FACING, Direction.UP)
                    .modelForState().modelFile(model).rotationX(-90).addModel()
                    .partialState()
                    .with(com.shinoow.abyssalcraft.common.block.PeDeviceBlock.FACING, Direction.DOWN)
                    .modelForState().modelFile(model).rotationX(90).addModel();
        }

        // 独石柱：原作直接用原版 wall_post 模型 + wall 贴图
        simpleBlock(ACBlocks.MONOLITH_PILLAR.get(),
                models().withExistingParent("monolith_pillar", mcLoc("block/template_wall_post"))
                        .texture("wall", modLoc("block/monolithpillar")));

        // ---------------------------------------------------------------- 机器（M8）
        machineFacing("crystallizer", ACBlocks.CRYSTALLIZER, "crystallizer_front_off", "crystallizer_front_on");
        machineFacing("transmutator", ACBlocks.TRANSMUTATOR, "transmutator_front_off", "transmutator_front_on");
        machineFacing("materializer", ACBlocks.MATERIALIZER, "materializer_front", "materializer_front");
        machineCube("energy_container", ACBlocks.ENERGY_CONTAINER, "energycontainer");
        machineCube("energy_depositioner", ACBlocks.ENERGY_DEPOSITIONER, "energydepositioner");
        // 状态转换器：原作 blockstates/statetransformer.json 是 facing × tablet 两个变体
        // （tablet=true 时在基座上叠一份 stonetablet 子模型），模型是 Blockbench 手搭的那份，
        // 这里直接引用，不再生成 cube —— 否则地上看到的是方块、手里拿的却是精模型。
        var stateTransformerModel = models().getExistingFile(modLoc("block/statetransformer"));
        var stateTransformerTablet = models().getExistingFile(modLoc("block/statetransformer_tablet"));
        var stateTransformerBuilder = getVariantBuilder(ACBlocks.STATE_TRANSFORMER.get());
        for (Direction facing : Direction.Plane.HORIZONTAL) {
            for (boolean active : new boolean[]{false, true}) {
                for (boolean tablet : new boolean[]{false, true}) {
                    stateTransformerBuilder.partialState()
                            .with(HorizontalDirectionalBlock.FACING, facing)
                            .with(com.shinoow.abyssalcraft.common.machine.MachineBlock.ACTIVE, active)
                            .with(com.shinoow.abyssalcraft.common.machine.StateTransformerBlock.TABLET, tablet)
                            .modelForState()
                            .modelFile(tablet ? stateTransformerTablet : stateTransformerModel)
                            .rotationY((int) facing.getOpposite().toYRot()).addModel();
                }
            }
        }
        // 撕裂基座：原作 blockstates/rendingpedestal.json 就两个变体（tilted=false/true），
        // 模型是手搭的柱状台（rendingpedestal.json / rendingpedestal_tilted.json），这里直接引用，不再生成方块模型。
        getVariantBuilder(ACBlocks.RENDING_PEDESTAL.get())
                .partialState().with(com.shinoow.abyssalcraft.common.machine.MachineBlock.TILTED, false)
                .modelForState().modelFile(models().getExistingFile(modLoc("block/rendingpedestal"))).addModel()
                .partialState().with(com.shinoow.abyssalcraft.common.machine.MachineBlock.TILTED, true)
                .modelForState().modelFile(models().getExistingFile(modLoc("block/rendingpedestal_tilted"))).addModel();
        // 物品模型在 ACItemModelProvider 里单独指向 item/rendingpedestal。

        // 连续酿造台：原版酿造台模型 + 一根朝向正面的管道
        var brewBuilder = getMultipartBuilder(ACBlocks.SEQUENTIAL_BREWING_STAND.get());
        brewBuilder.part().modelFile(models().getExistingFile(
                net.minecraft.resources.ResourceLocation.withDefaultNamespace("block/brewing_stand"))).addModel();
        var pipeModel = models().getExistingFile(modLoc("block/brewing_stand_pipe"));
        for (Direction facing : Direction.Plane.HORIZONTAL) {
            brewBuilder.part().modelFile(pipeModel)
                    .rotationY((int) facing.getOpposite().toYRot()).addModel()
                    .condition(HorizontalDirectionalBlock.FACING, facing);
        }


        // 研究台：原作是 Blockbench 手搭模型，直接沿用那份 JSON，只按朝向旋转
        var researchModel = models().getExistingFile(modLoc("block/research_table"));
        var researchBuilder = getVariantBuilder(ACBlocks.RESEARCH_TABLE.get());
        for (Direction facing : Direction.Plane.HORIZONTAL) {
            for (boolean active : new boolean[]{false, true}) {
                researchBuilder.partialState()
                        .with(HorizontalDirectionalBlock.FACING, facing)
                        .with(com.shinoow.abyssalcraft.common.machine.MachineBlock.ACTIVE, active)
                        .modelForState().modelFile(researchModel)
                        .rotationY((int) facing.getOpposite().toYRot()).addModel();
            }
        }

        // 雕像：方块本身不画几何（交给 StatueRenderer），这里只占位并声明粒子贴图。
        // 状态有 facing × amplifier 共 16 种，全部指向同一个空模型（原作同样是单模型多状态）。
        for (var statue : ACBlocks.STATUES) {
            String id = statue.getId().getPath();
            String texture = id.replace("_", "");
            var statueModel = models().getBuilder(id + "_block")
                    .texture("particle", modLoc("model/blocks/" + texture));
            var builder = getVariantBuilder(statue.get());
            for (Direction facing : Direction.Plane.HORIZONTAL) {
                for (int amplifier = 0; amplifier <= 3; amplifier++) {
                    builder.partialState()
                            .with(HorizontalDirectionalBlock.FACING, facing)
                            .with(StatueBlock.AMPLIFIER, amplifier)
                            .modelForState().modelFile(statueModel).addModel();
                }
            }
        }

        // 装饰雕像：同一套空模型 + 4 朝向（原作 BlockDecorativeStatue 只有 facing，没有 amplifier）。
        for (var statue : ACBlocks.DECORATIVE_STATUES) {
            String id = statue.getId().getPath();
            String texture = id.substring("decorative_".length()).replace("_", "");
            var statueModel = models().getBuilder(id + "_block")
                    .texture("particle", modLoc("model/blocks/" + texture));
            var builder = getVariantBuilder(statue.get());
            for (Direction facing : Direction.Plane.HORIZONTAL) {
                builder.partialState()
                        .with(HorizontalDirectionalBlock.FACING, facing)
                        .modelForState().modelFile(statueModel).addModel();
            }
        }

        // ---------------------------------------------------------------- 湮灭弹（ODB / ODBc）
        // 原作 BlockODB / BlockODBcore 带 explode 布尔状态；模型不随状态变化，只是渲染/逻辑标记
        explodeVariants(ACBlocks.ODB_CORE.get(),
                com.shinoow.abyssalcraft.common.block.BlockODBcore.EXPLODE,
                models().getExistingFile(modLoc("block/odbcore")), true);
        explodeVariants(ACBlocks.OBLIVION_DEATHBOMB.get(),
                com.shinoow.abyssalcraft.common.block.BlockODB.EXPLODE,
                models().getExistingFile(modLoc("block/odb")), false);
    }

    /** explode=false/true 两套变体共用同一模型；{@code rotate} 时补 4 个水平朝向（对齐原作 odbcore.json）。 */
    private void explodeVariants(Block block, net.minecraft.world.level.block.state.properties.BooleanProperty property,
                                 net.neoforged.neoforge.client.model.generators.ModelFile model, boolean rotate) {
        var builder = getVariantBuilder(block);
        for (boolean value : new boolean[]{false, true}) {
            if (rotate) {
                var models = new net.neoforged.neoforge.client.model.generators.ConfiguredModel[4];
                for (int i = 0; i < 4; i++) {
                    models[i] = new net.neoforged.neoforge.client.model.generators.ConfiguredModel(model, 0, i * 90, false);
                }
                builder.partialState().with(property, value).setModels(models);
            } else {
                builder.partialState().with(property, value).setModels(
                        new net.neoforged.neoforge.client.model.generators.ConfiguredModel(model));
            }
        }
    }

    /**
     * 生成六面同贴图的方块：模型名用注册名，贴图沿用原作短名。
     */
    private void cubeAll(String name, Supplier<? extends Block> block, String texture) {
        simpleBlock(block.get(), models().cubeAll(name, modLoc("block/" + texture)));
    }

    /** 有正面的机器：正面贴图 on/off 各一份，模型正面朝北，靠 blockstate 旋转。 */
    private void machineFacing(String name, java.util.function.Supplier<? extends Block> block,
                               String frontOff, String frontOn) {
        String side = name + "_side";
        String top = name + "_top";
        var off = models().cube(name,
                modLoc("block/" + top), modLoc("block/" + top),
                modLoc("block/" + frontOff), modLoc("block/" + side),
                modLoc("block/" + side), modLoc("block/" + side))
                .texture("particle", modLoc("block/" + side));
        var on = frontOff.equals(frontOn) ? off : models().cube(name + "_active",
                modLoc("block/" + top), modLoc("block/" + top),
                modLoc("block/" + frontOn), modLoc("block/" + side),
                modLoc("block/" + side), modLoc("block/" + side))
                .texture("particle", modLoc("block/" + side));
        var builder = getVariantBuilder(block.get());
        for (Direction facing : Direction.Plane.HORIZONTAL) {
            int y = (int) facing.getOpposite().toYRot();
            builder.partialState()
                    .with(HorizontalDirectionalBlock.FACING, facing)
                    .with(com.shinoow.abyssalcraft.common.machine.MachineBlock.ACTIVE, false)
                    .modelForState().modelFile(off).rotationY(y).addModel();
            builder.partialState()
                    .with(HorizontalDirectionalBlock.FACING, facing)
                    .with(com.shinoow.abyssalcraft.common.machine.MachineBlock.ACTIVE, true)
                    .modelForState().modelFile(on).rotationY(y).addModel();
        }
    }

    private void machineCube(String name, java.util.function.Supplier<? extends Block> block, String texture) {
        simpleBlockWithItem(block.get(), models().cubeAll(name, modLoc("block/" + texture)));
    }

    /** 只换正面贴图的机器（其余五面同一张贴图）。 */
    private void machineFront(String name, java.util.function.Supplier<? extends Block> block, String textureBase) {
        var all = modLoc("block/" + textureBase);
        var front = modLoc("block/" + textureBase + "_front");
        var model = models().cube(name, all, all, front, all, all, all).texture("particle", all);
        var builder = getVariantBuilder(block.get());
        for (Direction facing : Direction.Plane.HORIZONTAL) {
            for (boolean active : new boolean[]{false, true}) {
                builder.partialState()
                        .with(HorizontalDirectionalBlock.FACING, facing)
                        .with(com.shinoow.abyssalcraft.common.machine.MachineBlock.ACTIVE, active)
                        .modelForState().modelFile(model)
                        .rotationY((int) facing.getOpposite().toYRot()).addModel();
            }
        }
    }

    // ---------------------------------------------------------------- 建材辅助（M10）
    // 台阶/楼梯/墙/栅栏都用原版几何，只换贴图；item 模型指向同一份方块几何。

    private void slabBlock(String name, net.minecraft.world.level.block.SlabBlock block, String texture, String doubleTexture) {
        models().cubeAll(name + "_double", modLoc("block/" + doubleTexture));
        slabBlock(block, modLoc("block/" + name + "_double"), modLoc("block/" + texture));
        itemModels().withExistingParent(name, modLoc("block/" + name));
    }

    private void stairsBlock(String name, net.minecraft.world.level.block.StairBlock block, String texture) {
        stairsBlock(block, modLoc("block/" + texture));
        itemModels().withExistingParent(name, modLoc("block/" + name));
    }

    private void wallBlock(String name, net.minecraft.world.level.block.WallBlock block, String texture) {
        wallBlock(block, modLoc("block/" + texture));
        models().wallInventory(name + "_inventory", modLoc("block/" + texture));
        itemModels().withExistingParent(name, modLoc("block/" + name + "_inventory"));
    }

    private void fenceBlock(String name, net.minecraft.world.level.block.FenceBlock block, String texture) {
        fenceBlock(block, modLoc("block/" + texture));
        models().fenceInventory(name + "_inventory", modLoc("block/" + texture));
        itemModels().withExistingParent(name, modLoc("block/" + name + "_inventory"));
    }

    /** 原木一类的柱状方块：side 与 end 分开取图。 */
    private void cubeColumn(String name, net.minecraft.world.level.block.RotatedPillarBlock block, String side, String end) {
        var model = models().cubeColumn(name, modLoc("block/" + side), modLoc("block/" + end));
        var builder = getVariantBuilder(block);
        builder.partialState().with(net.minecraft.world.level.block.RotatedPillarBlock.AXIS,
                net.minecraft.core.Direction.Axis.Y).modelForState().modelFile(model).addModel();
        builder.partialState().with(net.minecraft.world.level.block.RotatedPillarBlock.AXIS,
                net.minecraft.core.Direction.Axis.X).modelForState().modelFile(model)
                .rotationX(90).rotationY(90).addModel();
        builder.partialState().with(net.minecraft.world.level.block.RotatedPillarBlock.AXIS,
                net.minecraft.core.Direction.Axis.Z).modelForState().modelFile(model)
                .rotationX(90).addModel();
        itemModels().withExistingParent(name, modLoc("block/" + name));
    }
}
