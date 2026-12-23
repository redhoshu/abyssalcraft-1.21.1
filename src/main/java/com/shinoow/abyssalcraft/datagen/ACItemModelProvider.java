package com.shinoow.abyssalcraft.datagen;

import com.shinoow.abyssalcraft.AbyssalCraft;
import com.shinoow.abyssalcraft.registry.ACBlocks;
import com.shinoow.abyssalcraft.registry.ACItems;
import net.minecraft.data.PackOutput;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

import java.util.function.Supplier;

/**
 * 物品模型生成：方块物品直接引用方块模型，独立物品后续用 {@code basicItem}。
 */
public final class ACItemModelProvider extends ItemModelProvider {

    public ACItemModelProvider(PackOutput output, ExistingFileHelper helper) {
        super(output, AbyssalCraft.MOD_ID, helper);
    }

    @Override
    protected void registerModels() {
        blockItem("darkstone", ACBlocks.DARKSTONE);
        blockItem("dreadstone", ACBlocks.DREADSTONE);
        // pe_relay / 四个维度中继器的物品模型是原作手写的（parent 指到 Blockbench 手搭的
        // block/energyrelay、block/tiered_energyrelay，并带完整 display 变换），已直接放在
        // src/main/resources/assets/abyssalcraft/models/item/ 下，这里不再生成，避免两套同名文件打架。
        blockItem("ritual_altar", ACBlocks.RITUAL_ALTAR);
        blockItem("ritual_pedestal", ACBlocks.RITUAL_PEDESTAL);
        // 原作 8 种祭坛/基座材质（方块的物品模型）
        blockItem("ritual_altar_darkstone", ACBlocks.RITUAL_ALTAR_DARKSTONE);
        blockItem("ritual_altar_abyssal_stone", ACBlocks.RITUAL_ALTAR_ABYSSAL_STONE);
        blockItem("ritual_altar_coralium_stone", ACBlocks.RITUAL_ALTAR_CORALIUM_STONE);
        blockItem("ritual_altar_dreadstone", ACBlocks.RITUAL_ALTAR_DREADSTONE);
        blockItem("ritual_altar_elysian_stone", ACBlocks.RITUAL_ALTAR_ELYSIAN_STONE);
        blockItem("ritual_altar_ethaxium", ACBlocks.RITUAL_ALTAR_ETHAXIUM);
        blockItem("ritual_altar_dark_ethaxium", ACBlocks.RITUAL_ALTAR_DARK_ETHAXIUM);
        blockItem("ritual_pedestal_darkstone", ACBlocks.RITUAL_PEDESTAL_DARKSTONE);
        blockItem("ritual_pedestal_abyssal_stone", ACBlocks.RITUAL_PEDESTAL_ABYSSAL_STONE);
        blockItem("ritual_pedestal_coralium_stone", ACBlocks.RITUAL_PEDESTAL_CORALIUM_STONE);
        blockItem("ritual_pedestal_dreadstone", ACBlocks.RITUAL_PEDESTAL_DREADSTONE);
        blockItem("ritual_pedestal_elysian_stone", ACBlocks.RITUAL_PEDESTAL_ELYSIAN_STONE);
        blockItem("ritual_pedestal_ethaxium", ACBlocks.RITUAL_PEDESTAL_ETHAXIUM);
        blockItem("ritual_pedestal_dark_ethaxium", ACBlocks.RITUAL_PEDESTAL_DARK_ETHAXIUM);
        blockItem("monolithstone", ACBlocks.MONOLITHSTONE);
        blockItem("monolith_pillar", ACBlocks.MONOLITH_PILLAR);
        blockItem("multi_block", ACBlocks.MULTI_BLOCK);
        blockItem("portal_anchor", ACBlocks.PORTAL_ANCHOR);
        // 后期批次新增的方块：补上物品模型，避免物品栏紫黑方块
        blockItem("dreadlands_dirt", ACBlocks.DREADLANDS_DIRT);
        blockItem("shoggoth_biomass", ACBlocks.SHOGGOTH_BIOMASS);
        blockItem("darklands_oak_planks", ACBlocks.DARKLANDS_OAK_PLANKS);
        blockItem("darklands_oak_leaves", ACBlocks.DARKLANDS_OAK_LEAVES);
        blockItem("dreadwood_planks", ACBlocks.DREADWOOD_PLANKS);
        blockItem("dreadwood_leaves", ACBlocks.DREADWOOD_LEAVES);
        blockItem("darkstone_brick", ACBlocks.DARKSTONE_BRICK);
        blockItem("chiseled_darkstone_brick", ACBlocks.CHISELED_DARKSTONE_BRICK);
        blockItem("cracked_darkstone_brick", ACBlocks.CRACKED_DARKSTONE_BRICK);
        blockItem("glowing_darkstone_bricks", ACBlocks.GLOWING_DARKSTONE_BRICKS);
        blockItem("darkstone_cobblestone", ACBlocks.DARKSTONE_COBBLESTONE);
        // 雕像：世界内由 BER 绘制 OBJ 原始几何，物品栏用 CPU 软渲染生成的 3/4 视角图标
        for (var statue : ACBlocks.STATUES) {
            String id = statue.getId().getPath();
            withExistingParent(id, mcLoc("item/generated"))
                    .texture("layer0", modLoc("item/" + id));
        }
        // 装饰雕像与崇拜雕像外形一致，物品图标直接复用同一张软渲染图（原作装饰雕像也没有独立贴图）。
        for (var statue : ACBlocks.DECORATIVE_STATUES) {
            String id = statue.getId().getPath();
            String source = id.substring("decorative_".length());
            withExistingParent(id, mcLoc("item/generated"))
                    .texture("layer0", modLoc("item/" + source));
        }
        // ---------------------------------------------------------------- 批次A：装备模型
        basicItem(ACItems.ABYSSALNITE_INGOT.get());
        basicItem(ACItems.CORALIUM_GEM.get());
        basicItem(ACItems.REFINED_CORALIUM_INGOT.get());
        basicItem(ACItems.CORALIUM_PLATE.get());
        basicItem(ACItems.DREAD_PLATE.get());
        basicItem(ACItems.DREAD_CLOTH.get());
        basicItem(ACItems.DREADIUM_KATANA_BLADE.get());
        basicItem(ACItems.ETHAXIUM_INGOT.get());
        basicItem(ACItems.ELDRITCH_SCALE.get());
        handheld("abyssalnite_sword", ACItems.ABYSSALNITE_SWORD.get());
        handheld("abyssalnite_pickaxe", ACItems.ABYSSALNITE_PICKAXE.get());
        handheld("abyssalnite_axe", ACItems.ABYSSALNITE_AXE.get());
        handheld("abyssalnite_shovel", ACItems.ABYSSALNITE_SHOVEL.get());
        handheld("abyssalnite_hoe", ACItems.ABYSSALNITE_HOE.get());
        handheld("refined_coralium_sword", ACItems.REFINED_CORALIUM_SWORD.get());
        handheld("refined_coralium_pickaxe", ACItems.REFINED_CORALIUM_PICKAXE.get());
        handheld("refined_coralium_axe", ACItems.REFINED_CORALIUM_AXE.get());
        handheld("refined_coralium_shovel", ACItems.REFINED_CORALIUM_SHOVEL.get());
        handheld("refined_coralium_hoe", ACItems.REFINED_CORALIUM_HOE.get());
        handheld("dreadium_sword", ACItems.DREADIUM_SWORD.get());
        handheld("dreadium_pickaxe", ACItems.DREADIUM_PICKAXE.get());
        handheld("dreadium_axe", ACItems.DREADIUM_AXE.get());
        handheld("dreadium_shovel", ACItems.DREADIUM_SHOVEL.get());
        handheld("dreadium_hoe", ACItems.DREADIUM_HOE.get());
        handheld("ethaxium_sword", ACItems.ETHAXIUM_SWORD.get());
        handheld("ethaxium_pickaxe", ACItems.ETHAXIUM_PICKAXE.get());
        handheld("ethaxium_axe", ACItems.ETHAXIUM_AXE.get());
        handheld("ethaxium_shovel", ACItems.ETHAXIUM_SHOVEL.get());
        handheld("ethaxium_hoe", ACItems.ETHAXIUM_HOE.get());
        basicItem(ACItems.ABYSSALNITE_HELMET.get());
        basicItem(ACItems.ABYSSALNITE_CHESTPLATE.get());
        basicItem(ACItems.ABYSSALNITE_LEGGINGS.get());
        basicItem(ACItems.ABYSSALNITE_BOOTS.get());
        basicItem(ACItems.REFINED_CORALIUM_HELMET.get());
        basicItem(ACItems.REFINED_CORALIUM_CHESTPLATE.get());
        basicItem(ACItems.REFINED_CORALIUM_LEGGINGS.get());
        basicItem(ACItems.REFINED_CORALIUM_BOOTS.get());
        basicItem(ACItems.PLATED_CORALIUM_HELMET.get());
        basicItem(ACItems.PLATED_CORALIUM_CHESTPLATE.get());
        basicItem(ACItems.PLATED_CORALIUM_LEGGINGS.get());
        basicItem(ACItems.PLATED_CORALIUM_BOOTS.get());
        basicItem(ACItems.DEPTHS_HELMET.get());
        basicItem(ACItems.DEPTHS_CHESTPLATE.get());
        basicItem(ACItems.DEPTHS_LEGGINGS.get());
        basicItem(ACItems.DEPTHS_BOOTS.get());
        basicItem(ACItems.DREADIUM_HELMET.get());
        basicItem(ACItems.DREADIUM_CHESTPLATE.get());
        basicItem(ACItems.DREADIUM_LEGGINGS.get());
        basicItem(ACItems.DREADIUM_BOOTS.get());
        basicItem(ACItems.DREADIUM_SAMURAI_HELMET.get());
        basicItem(ACItems.DREADIUM_SAMURAI_CHESTPLATE.get());
        basicItem(ACItems.DREADIUM_SAMURAI_LEGGINGS.get());
        basicItem(ACItems.DREADIUM_SAMURAI_BOOTS.get());
        basicItem(ACItems.ETHAXIUM_HELMET.get());
        basicItem(ACItems.ETHAXIUM_CHESTPLATE.get());
        basicItem(ACItems.ETHAXIUM_LEGGINGS.get());
        basicItem(ACItems.ETHAXIUM_BOOTS.get());

        basicItem(ACItems.NECRONOMICON.get());
        basicItem(ACItems.GATEWAY_KEY.get());
        blockItem("crystallizer", ACBlocks.CRYSTALLIZER);
        blockItem("transmutator", ACBlocks.TRANSMUTATOR);
        blockItem("materializer", ACBlocks.MATERIALIZER);
        blockItem("energy_container", ACBlocks.ENERGY_CONTAINER);
        blockItem("energy_depositioner", ACBlocks.ENERGY_DEPOSITIONER);
        blockItem("research_table", ACBlocks.RESEARCH_TABLE);
        // 状态转换器：方块模型名是 block/statetransformer（无下划线，Blockbench 手搭），
        // 物品模型沿用原作手写的 item/statetransformer（parent 指向同一个方块模型并带 display），
        // 所以不能走 blockItem 的默认拼名（会指到不存在的 block/state_transformer）。
        withExistingParent("state_transformer", modLoc("item/statetransformer"));
        // 撕裂基座：原作的物品模型是单独手搭的 item/rendingpedestal（不是 block 模型的普通父子），
        // 方块模型本身叫 block/rendingpedestal（无下划线），所以不能走 blockItem 的默认拼名。
        withExistingParent("rending_pedestal", modLoc("item/rendingpedestal"));
        basicItem(ACItems.CRYSTAL_BAG.get());
        basicItem(ACItems.SPIRIT_TABLET.get());
        basicItem(ACItems.DREAD_FRAGMENT.get());
        basicItem(ACItems.DREADED_SHARD_OF_ABYSSALNITE.get());
        basicItem(ACItems.DREADIUM_INGOT.get());
        basicItem(ACItems.DREAD_PLAGUED_GATEWAY_KEY.get());
        basicItem(ACItems.EYE_OF_THE_ABYSS.get());
        basicItem(ACItems.SACTHOTHS_SOUL_HARVESTING_BLADE.get());
        basicItem(ACItems.SHADOW_FRAGMENT.get());
        basicItem(ACItems.SHADOW_GEM_SHARD.get());
        basicItem(ACItems.SHADOW_GEM.get());
        // 撕裂之杖家族与三枚精华（原作 drainstaff + essence 系列）
        basicItem(ACItems.STAFF_OF_RENDING.get());
        basicItem(ACItems.ABYSSAL_WASTELAND_STAFF_OF_RENDING.get());
        basicItem(ACItems.DREADLANDS_STAFF_OF_RENDING.get());
        basicItem(ACItems.OMOTHOL_STAFF_OF_RENDING.get());
        basicItem(ACItems.ABYSSAL_WASTELAND_ESSENCE.get());
        basicItem(ACItems.DREADLANDS_ESSENCE.get());
        basicItem(ACItems.OMOTHOL_ESSENCE.get());
        basicItem(ACItems.SHARD_OF_OBLIVION.get());
        basicItem(ACItems.GHOUL_FLESH.get());
        basicItem(ACItems.ABYSSAL_GHOUL_FLESH.get());
        basicItem(ACItems.DREADED_GHOUL_FLESH.get());
        basicItem(ACItems.OMOTHOL_GHOUL_FLESH.get());
        basicItem(ACItems.SHADOW_GHOUL_FLESH.get());
        basicItem(ACItems.CORALIUM_PLAGUED_FLESH.get());
        basicItem(ACItems.CORALIUM.get());
        basicItem(ACItems.ANTI_GHOUL_FLESH.get());
        basicItem(ACItems.ROTTEN_ANTI_FLESH.get());
        basicItem(ACItems.ANTI_PLAGUED_FLESH.get());
        basicItem(ACItems.ANTI_BONE.get());
        basicItem(ACItems.ANTI_BEEF.get());
        basicItem(ACItems.ANTI_PORK.get());
        basicItem(ACItems.ANTI_CHICKEN_MEAT.get());
        basicItem(ACItems.ANTI_SPIDER_EYE.get());
        // 生成蛋统一用原版模板模型
        for (String egg : new String[]{"ghoul_spawn_egg", "depths_ghoul_spawn_egg", "dreaded_ghoul_spawn_egg",
                "omothol_ghoul_spawn_egg", "shadow_ghoul_spawn_egg", "abyssal_zombie_spawn_egg",
                "anti_ghoul_spawn_egg", "anti_zombie_spawn_egg", "anti_abyssal_zombie_spawn_egg",
                "anti_skeleton_spawn_egg", "anti_cow_spawn_egg", "anti_pig_spawn_egg", "anti_chicken_spawn_egg", "anti_bat_spawn_egg", "anti_spider_spawn_egg", "anti_creeper_spawn_egg", "anti_player_spawn_egg", "demon_cow_spawn_egg", "demon_pig_spawn_egg", "demon_chicken_spawn_egg", "demon_sheep_spawn_egg", "evil_cow_spawn_egg", "evil_pig_spawn_egg", "evil_chicken_spawn_egg", "evil_sheep_spawn_egg", "shadow_creature_spawn_egg", "shadow_monster_spawn_egg", "shadow_beast_spawn_egg", "shub_offspring_spawn_egg", "skeleton_goliath_spawn_egg", "dreadling_spawn_egg", "dread_spawn_spawn_egg", "greater_dread_spawn_spawn_egg", "lesser_dreadbeast_spawn_egg", "dreadguard_spawn_egg", "shoggoth_spawn_egg", "lesser_shoggoth_spawn_egg", "greater_shoggoth_spawn_egg", "coralium_squid_spawn_egg", "gatekeeper_minion_spawn_egg", "dragon_minion_spawn_egg", "remnant_spawn_egg", "chagaroth_spawn_egg", "chagaroth_fist_spawn_egg", "chagaroth_spawn_spawn_egg", "jzahar_spawn_egg", "sacthoth_spawn_egg", "dragon_boss_spawn_egg"}) {
            withExistingParent(egg, mcLoc("item/template_spawn_egg"));
        }

        // 增幅符咒：底图 charm.png + 神祇层 + 增幅层（原作 model/item 里的分层做法）
        charmModels();
    }

    private void charmModels() {
        // 仪式符咒（无神祇）：amp 为空的是空符咒，其余叠一层增幅图
        withExistingParent("charm", mcLoc("item/generated"))
                .texture("layer0", modLoc("item/charms/charm"));
        ritualCharm("charm_range", "range");
        ritualCharm("charm_duration", "duration");
        ritualCharm("charm_power", "power");

        // 神祇符咒：base = 仪式符咒底图 + 神祇层；带增幅的再叠 *_alt 层
        for (var entry : ACItems.deityCharmTable().entrySet()) {
            String name = entry.getKey();
            var charm = entry.getValue().get();
            String deityArt = charm.getDeity().getUnlocalizedName();
            if (charm.getAmplifier() == null) {
                withExistingParent(name, modLoc("item/charm"))
                        .texture("layer1", modLoc("item/charms/" + deityArt));
            } else {
                String base = deityArt + "_charm";
                withExistingParent(name, modLoc("item/" + base))
                        .texture("layer2", modLoc("item/charms/"
                                + charm.getAmplifier().getUnlocalizedName() + "_alt"));
            }
        }
    }

    private void ritualCharm(String name, String overlay) {
        withExistingParent(name, modLoc("item/charm"))
                .texture("layer1", modLoc("item/charms/" + overlay));
    }


    private void handheld(String name, net.minecraft.world.item.Item item) {
        withExistingParent(name, mcLoc("item/handheld")).texture("layer0", modLoc("item/" + name));
    }

    private void blockItem(String name, Supplier<? extends Block> block) {
        withExistingParent(name, modLoc("block/" + name));
        // ---------------------------------------------------------------- 批次D：杂项模型
        for (var s : ACItems.BATCH_D_PLAIN) {
            basicItem(s.get());
        }
        withExistingParent("coralium_longbow", mcLoc("item/bow")).texture("layer0", modLoc("item/coralium_longbow"));
        handheld("cudgel", ACItems.CUDGEL.get());
        handheld("dreadium_katana", ACItems.DREADIUM_KATANA.get());
        handheld("staff_of_the_gatekeeper", ACItems.STAFF_OF_THE_GATEKEEPER.get());
        handheld("soul_reaper_blade", ACItems.SOUL_REAPER_BLADE.get());
    }
}

