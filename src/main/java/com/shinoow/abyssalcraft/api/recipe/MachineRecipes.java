package com.shinoow.abyssalcraft.api.recipe;

import java.util.ArrayList;
import java.util.List;

/**
 * 三台机器的配方表，由 {@code build/gen_machine_recipes.mjs} 从 1.12.2 的
 * {@code common/AbyssalCrafting.java} 机械搬运生成，请不要手改；要改就改脚本再重跑。
 * <p>
 * id 一律是 1.21 的注册名，运行时用 {@code BuiltInRegistries} 解析成 ItemStack，
 * 免得数据类依赖客户端/服务端的注册阶段。
 */
public final class MachineRecipes {

    public record Transmute(String input, int inputCount, String output, int outputCount, float xp) {}

    /**
     * 一条结晶配方。产物数量就是原作 {@code new ItemStack(item, n)} 上的 count。
     */
    public record Crystal(String input, int inputCount, String output1, int output1Count,
                         String output2, int output2Count, float xp) {}

    /** 物质化材料：一件产物要消耗 {@code count} 个该晶体（原作 {@code ItemStack(crystal, 4)}）。 */
    public record Input(String id, int count) {}

    public record Materialize(String output, int outputCount, List<Input> inputs) {}

    public static final List<Transmute> TRANSMUTES = new ArrayList<>();
    public static final List<Crystal> CRYSTALS = new ArrayList<>();
    public static final List<Materialize> MATERIALS = new ArrayList<>();

    private static void transmute(String in, int inN, String out, int outN, float xp) {
        TRANSMUTES.add(new Transmute(in, inN, out, outN, xp));
    }

    private static void crystal(String in, int inN, String o1, int n1, String o2, int n2, float xp) {
        CRYSTALS.add(new Crystal(in, inN, o1, n1, o2, n2, xp));
    }

    private static void materialize(String out, int outN, Input... inputs) {
        MATERIALS.add(new Materialize(out, outN, List.of(inputs)));
    }

    private static Input in(String id, int count) {
        return new Input(id, count);
    }

    private static void build() {
        transmute("abyssalcraft:darkstone", 1, "minecraft:stone", 1, 0f);
        transmute("abyssalcraft:dreaded_shard_of_abyssalnite", 1, "abyssalcraft:dreadium_ingot", 1, 0.2f);
        transmute("minecraft:stone", 1, "abyssalcraft:darkstone", 1, 0f);
        transmute("minecraft:stone_bricks", 1, "abyssalcraft:darkstone_brick", 1, 0f);
        transmute("abyssalcraft:darkstone_brick", 1, "minecraft:stone_bricks", 1, 0f);
        transmute("minecraft:cobblestone", 1, "abyssalcraft:darkstone_cobblestone", 1, 0f);
        transmute("abyssalcraft:darkstone_cobblestone", 1, "minecraft:cobblestone", 1, 0f);
        transmute("abyssalcraft:coralium_stone_brick", 1, "abyssalcraft:coralium_brick", 4, 0f);
        transmute("abyssalcraft:coralium_brick", 1, "abyssalcraft:coralium_stone", 1, 0f);
        transmute("abyssalcraft:dense_carbon_cluster", 1, "minecraft:diamond", 1, 0.5f);
        transmute("abyssalcraft:dread_plagued_gateway_key", 1, "abyssalcraft:gateway_key_omothol", 1, 1f);
        transmute("abyssalcraft:ethaxium_brick", 1, "abyssalcraft:ethaxium", 1, 0f);
        transmute("abyssalcraft:antibeef", 1, "minecraft:cooked_beef", 1, 0.3f);
        transmute("abyssalcraft:antipork", 1, "minecraft:cooked_porkchop", 1, 0.3f);
        transmute("abyssalcraft:antichicken", 1, "minecraft:cooked_chicken", 1, 0.3f);
        transmute("abyssalcraft:antibone", 1, "minecraft:bone", 2, 0.3f);
        transmute("abyssalcraft:antiflesh", 1, "minecraft:rotten_flesh", 2, 0.3f);
        transmute("abyssalcraft:antispidereye", 1, "minecraft:spider_eye", 2, 0.3f);
        transmute("abyssalcraft:anti_plagued_flesh", 1, "abyssalcraft:corflesh", 2, 0.3f);
        transmute("abyssalcraft:anti_ghoul_flesh", 1, "abyssalcraft:ghoul_flesh", 2, 0.3f);
        transmute("abyssalcraft:abyssalnite_crystal_cluster", 1, "abyssalcraft:abyssalnite_ingot", 1, 0.2f);
        transmute("abyssalcraft:coralium_crystal_cluster", 1, "abyssalcraft:refined_coralium_ingot", 1, 0.2f);
        transmute("abyssalcraft:dreadium_crystal_cluster", 1, "abyssalcraft:dreadium_ingot", 1, 0.2f);
        transmute("abyssalcraft:iron_crystal_cluster", 1, "minecraft:iron_ingot", 1, 0.2f);
        transmute("abyssalcraft:gold_crystal_cluster", 1, "minecraft:gold_ingot", 1, 0.2f);
        transmute("abyssalcraft:sulfur_crystal_cluster", 1, "abyssalcraft:sulfur", 1, 0.2f);
        transmute("abyssalcraft:blaze_crystal_cluster", 1, "minecraft:blaze_powder", 1, 0.2f);
        transmute("abyssalcraft:redstone_crystal_cluster", 1, "minecraft:redstone", 1, 0.2f);
        transmute("abyssalcraft:methane_crystal_cluster", 1, "abyssalcraft:methane", 1, 0.2f);
        transmute("abyssalcraft:abyssalnite_crystal", 1, "abyssalcraft:nugget_abyssalnite", 1, 0.1f);
        transmute("abyssalcraft:coralium_crystal", 1, "abyssalcraft:nugget_coralium", 1, 0.1f);
        transmute("abyssalcraft:dreadium_crystal", 1, "abyssalcraft:nugget_dreadium", 1, 0.1f);
        transmute("abyssalcraft:iron_crystal", 1, "minecraft:iron_nugget", 1, 0.2f);
        transmute("abyssalcraft:gold_crystal", 1, "minecraft:gold_nugget", 1, 0.2f);
        crystal("minecraft:water_bucket", 1, "abyssalcraft:hydrogen_crystal", 12, "abyssalcraft:oxygen_crystal_shard", 6, 0.1f);
        crystal("minecraft:potion", 1, "abyssalcraft:hydrogen_crystal_shard", 6, "abyssalcraft:oxygen_crystal_shard", 3, 0.1f);
        crystal("abyssalcraft:methane", 1, "abyssalcraft:oxygen_crystal_shard", 4, "abyssalcraft:hydrogen_crystal", 16, 0.1f);
        crystal("minecraft:gunpowder", 1, "abyssalcraft:nitrate_crystal_shard", 16, "abyssalcraft:sulfur_crystal_shard", 4, 0.1f);
        crystal("minecraft:obsidian", 1, "abyssalcraft:silica_crystal_shard", 4, "abyssalcraft:magnesia_crystal_shard", 4, 0.1f);
        crystal("minecraft:stone", 1, "abyssalcraft:silica_crystal_shard", 4, "abyssalcraft:magnesia_crystal_shard", 4, 0.1f);
        crystal("abyssalcraft:silica_crystal", 1, "abyssalcraft:silicon_crystal", 1, "abyssalcraft:oxygen_crystal", 2, 0.1f);
        crystal("abyssalcraft:silica_crystal_shard", 1, "abyssalcraft:silicon_crystal_shard", 1, "abyssalcraft:oxygen_crystal_shard", 2, 0.1f);
        crystal("abyssalcraft:alumina_crystal", 1, "abyssalcraft:aluminium_crystal", 2, "abyssalcraft:oxygen_crystal", 3, 0.1f);
        crystal("abyssalcraft:alumina_crystal_shard", 1, "abyssalcraft:aluminium_crystal_shard", 2, "abyssalcraft:oxygen_crystal_shard", 3, 0.1f);
        crystal("abyssalcraft:magnesia_crystal", 1, "abyssalcraft:magnesium_crystal", 1, "abyssalcraft:oxygen_crystal", 1, 0.1f);
        crystal("abyssalcraft:magnesia_crystal_shard", 1, "abyssalcraft:magnesium_crystal_shard", 1, "abyssalcraft:oxygen_crystal_shard", 1, 0.1f);
        crystal("abyssalcraft:methane_crystal", 1, "abyssalcraft:carbon_crystal", 1, "abyssalcraft:hydrogen_crystal", 4, 0.1f);
        crystal("abyssalcraft:methane_crystal_shard", 1, "abyssalcraft:carbon_crystal_shard", 1, "abyssalcraft:hydrogen_crystal_shard", 4, 0.1f);
        crystal("abyssalcraft:nitrate_crystal", 1, "abyssalcraft:nitrogen_crystal", 1, "abyssalcraft:oxygen_crystal", 3, 0.1f);
        crystal("abyssalcraft:nitrate_crystal_shard", 1, "abyssalcraft:nitrogen_crystal_shard", 1, "abyssalcraft:oxygen_crystal_shard", 3, 0.1f);
        crystal("abyssalcraft:shoggoth_flesh_abyssalwasteland", 1, "abyssalcraft:phosphorus_crystal_shard", 8, "abyssalcraft:coralium_crystal_fragment", 2, 0.2f);
        crystal("abyssalcraft:shoggoth_flesh_dreadlands", 1, "abyssalcraft:phosphorus_crystal_shard", 8, "abyssalcraft:dreadium_crystal_fragment", 2, 0.2f);
        crystal("abyssalcraft:shoggothflesh_omothol", 1, "abyssalcraft:phosphorus_crystal_shard", 8, "abyssalcraft:carbon_crystal_fragment", 2, 0.2f);
        crystal("abyssalcraft:shoggoth_flesh_darkrealm", 1, "abyssalcraft:phosphorus_crystal_shard", 8, "abyssalcraft:shadow_gem", 1, 0.2f);
        crystal("abyssalcraft:corflesh", 1, "abyssalcraft:phosphorus_crystal_shard", 8, "abyssalcraft:coralium_crystal_shard", 1, 0.2f);
        crystal("abyssalcraft:skin_abyssalwasteland", 1, "abyssalcraft:phosphorus_crystal_shard", 8, "abyssalcraft:abyssal_wasteland_essence", 1, 0.2f);
        crystal("abyssalcraft:skin_dreadlands", 1, "abyssalcraft:phosphorus_crystal_shard", 8, "abyssalcraft:dreadlands_essence", 1, 0.2f);
        crystal("abyssalcraft:skin_omothol", 1, "abyssalcraft:phosphorus_crystal_shard", 8, "abyssalcraft:omothol_essence", 1, 0.2f);
        crystal("abyssalcraft:dreaded_shard_of_abyssalnite", 1, "abyssalcraft:abyssalnite_crystal_shard", 1, "abyssalcraft:dreadium_crystal_shard", 4, 0.2f);
        crystal("minecraft:prismarine_shard", 1, "abyssalcraft:silica_crystal_shard", 4, "abyssalcraft:beryl_crystal_shard", 4, 0.1f);
        crystal("minecraft:prismarine_crystals", 1, "abyssalcraft:silica_crystal_shard", 4, "abyssalcraft:beryl_crystal_shard", 4, 0.1f);
        crystal("minecraft:prismarine", 1, "abyssalcraft:silica_crystal_shard", 16, "abyssalcraft:beryl_crystal_shard", 27, 0.1f);
        crystal("minecraft:prismarine_bricks", 1, "abyssalcraft:silica_crystal", 4, "abyssalcraft:beryl_crystal", 4, 0.1f);
        crystal("minecraft:dark_prismarine", 1, "abyssalcraft:silica_crystal_shard", 32, "abyssalcraft:beryl_crystal_shard", 32, 0.1f);
        crystal("minecraft:egg", 1, "abyssalcraft:calcium_crystal_shard", 4, "abyssalcraft:phosphorus_crystal_shard", 4, 0.1f);
        crystal("abyssalcraft:abyssal_ghoul_flesh", 1, "abyssalcraft:phosphorus_crystal_shard", 12, "abyssalcraft:coralium_crystal_shard", 1, 0.2f);
        crystal("abyssalcraft:dreaded_ghoul_flesh", 1, "abyssalcraft:phosphorus_crystal_shard", 12, "abyssalcraft:dreadium_crystal_shard", 1, 0.2f);
        crystal("abyssalcraft:omotholflesh", 1, "abyssalcraft:phosphorus_crystal_shard", 12, "abyssalcraft:carbon_crystal_fragment", 2, 0.2f);
        crystal("abyssalcraft:shadow_ghoul_flesh", 1, "abyssalcraft:phosphorus_crystal_shard", 12, "abyssalcraft:shadow_gem_shard", 1, 0.2f);
        crystal("abyssalcraft:dreaded_abyssalnite_ore", 1, "abyssalcraft:abyssalnite_crystal", 2, "abyssalcraft:dreadium_crystal", 2, 0.2f);
        crystal("abyssalcraft:nitre", 1, "abyssalcraft:potassium_crystal", 1, "abyssalcraft:nitrate_crystal", 1, 0.1f);
        crystal("abyssalcraft:nitre_ore", 1, "abyssalcraft:potassium_crystal", 2, "abyssalcraft:nitrate_crystal", 2, 0.1f);
        crystal("minecraft:lapis_lazuli", 1, "abyssalcraft:silica_crystal", 6, "abyssalcraft:sulfur_crystal", 4, 0.15f);
        crystal("minecraft:lapis_ore", 1, "abyssalcraft:silica_crystal", 21, "abyssalcraft:potassium_crystal", 8, 0.15f);
        crystal("minecraft:lapis_block", 1, "abyssalcraft:silica_crystal_cluster", 6, "abyssalcraft:sulfur_crystal_cluster", 4, 1f);
        crystal("minecraft:blaze_powder", 1, "abyssalcraft:blaze_crystal_shard", 4, null, 0, 0.1f);
        crystal("minecraft:bone_meal", 1, "abyssalcraft:phosphorus_crystal_shard", 4, null, 0, 0f);
        crystal("minecraft:rotten_flesh", 1, "abyssalcraft:phosphorus_crystal_shard", 8, null, 0, 0.1f);
        crystal("abyssalcraft:shoggothflesh_overworld", 1, "abyssalcraft:phosphorus_crystal_shard", 8, null, 0, 0.2f);
        crystal("minecraft:bone", 1, "abyssalcraft:calcium_crystal_shard", 4, null, 0, 0.2f);
        crystal("abyssalcraft:ghoul_flesh", 1, "abyssalcraft:phosphorus_crystal_shard", 12, null, 0, 0.2f);
        crystal("abyssalcraft:refined_coralium_ingot", 1, "abyssalcraft:coralium_crystal", 1, null, 0, 0.1f);
        crystal("abyssalcraft:coralium_chunk", 1, "abyssalcraft:coralium_crystal", 1, null, 0, 0.1f);
        crystal("abyssalcraft:liquified_coralium_ore", 1, "abyssalcraft:coralium_crystal", 1, null, 0, 0.1f);
        crystal("abyssalcraft:abyssalnite_ingot", 1, "abyssalcraft:abyssalnite_crystal", 1, null, 0, 0.1f);
        crystal("abyssalcraft:dreadium_ingot", 1, "abyssalcraft:dreadium_crystal", 1, null, 0, 0.1f);
        crystal("minecraft:iron_ingot", 1, "abyssalcraft:iron_crystal", 1, null, 0, 0.1f);
        crystal("minecraft:gold_ingot", 1, "abyssalcraft:gold_crystal", 1, null, 0, 0.1f);
        crystal("minecraft:redstone", 1, "abyssalcraft:redstone_crystal", 1, null, 0, 0.1f);
        crystal("abyssalcraft:charcoal_lump", 1, "abyssalcraft:carbon_crystal", 1, null, 0, 0.1f);
        crystal("minecraft:coal", 1, "abyssalcraft:carbon_crystal", 1, null, 0, 0.1f);
        crystal("minecraft:charcoal", 1, "abyssalcraft:carbon_crystal", 1, null, 0, 0.1f);
        crystal("abyssalcraft:abyssalnite_ore", 1, "abyssalcraft:abyssalnite_crystal", 2, null, 0, 0.1f);
        crystal("abyssalcraft:coralium_ore", 1, "abyssalcraft:coralium_crystal", 2, null, 0, 0.1f);
        crystal("minecraft:iron_ore", 1, "abyssalcraft:iron_crystal", 2, null, 0, 0.1f);
        crystal("minecraft:gold_ore", 1, "abyssalcraft:gold_crystal", 2, null, 0, 0.1f);
        crystal("minecraft:gold_block", 1, "abyssalcraft:gold_crystal_cluster", 1, null, 0, 0.9f);
        crystal("minecraft:iron_block", 1, "abyssalcraft:iron_crystal_cluster", 1, null, 0, 0.9f);
        crystal("abyssalcraft:block_of_abyssalnite", 1, "abyssalcraft:abyssalnite_crystal_cluster", 1, null, 0, 0.9f);
        crystal("abyssalcraft:block_of_refined_coralium", 1, "abyssalcraft:coralium_crystal_cluster", 1, null, 0, 0.9f);
        crystal("abyssalcraft:dreadium_block", 1, "abyssalcraft:dreadium_crystal_cluster", 1, null, 0, 0.9f);
        crystal("minecraft:coal_ore", 1, "abyssalcraft:carbon_crystal", 2, null, 0, 0.1f);
        crystal("minecraft:coal_block", 1, "abyssalcraft:carbon_crystal_cluster", 1, null, 0, 0.9f);
        crystal("minecraft:redstone_ore", 1, "abyssalcraft:redstone_crystal", 2, null, 0, 0.1f);
        crystal("minecraft:redstone_block", 1, "abyssalcraft:redstone_crystal_cluster", 1, null, 0, 0.9f);
        crystal("minecraft:gold_nugget", 1, "abyssalcraft:gold_crystal_shard", 1, null, 0, 0.1f);
        crystal("abyssalcraft:abyssalnite_ingot", 1, "abyssalcraft:abyssalnite_crystal_shard", 1, null, 0, 0.1f);
        crystal("abyssalcraft:refined_coralium_ingot", 1, "abyssalcraft:coralium_crystal_shard", 1, null, 0, 0.1f);
        crystal("abyssalcraft:dreadium_ingot", 1, "abyssalcraft:dreadium_crystal_shard", 1, null, 0, 0.1f);
        crystal("minecraft:iron_nugget", 1, "abyssalcraft:iron_crystal_shard", 1, null, 0, 0.1f);
        crystal("abyssalcraft:coralium_gem", 1, "abyssalcraft:coralium_crystal_shard", 1, null, 0, 0.1f);
        crystal("abyssalcraft:sulfur", 1, "abyssalcraft:sulfur_crystal", 1, null, 0, 0.1f);
        materialize("minecraft:bone", 1, in("abyssalcraft:calcium_crystal", 1));
        materialize("minecraft:rotten_flesh", 1, in("abyssalcraft:phosphorus_crystal", 1));
        materialize("abyssalcraft:corflesh", 1, in("abyssalcraft:phosphorus_crystal", 1), in("abyssalcraft:coralium_crystal", 1));
        materialize("minecraft:coal", 1, in("abyssalcraft:carbon_crystal", 1));
        materialize("minecraft:charcoal", 1, in("abyssalcraft:carbon_crystal", 1));
        materialize("minecraft:iron_ingot", 1, in("abyssalcraft:iron_crystal", 1));
        materialize("minecraft:gold_ingot", 1, in("abyssalcraft:gold_crystal", 1));
        materialize("minecraft:blaze_powder", 1, in("abyssalcraft:blaze_crystal", 1));
        materialize("minecraft:blaze_rod", 1, in("abyssalcraft:blaze_crystal", 2));
        materialize("abyssalcraft:abyssalnite_ingot", 1, in("abyssalcraft:abyssalnite_crystal", 1));
        materialize("abyssalcraft:refined_coralium_ingot", 1, in("abyssalcraft:coralium_crystal", 1));
        materialize("abyssalcraft:dreadium_ingot", 1, in("abyssalcraft:dreadium_crystal", 1));
        materialize("abyssalcraft:methane", 1, in("abyssalcraft:methane_crystal", 1));
        materialize("abyssalcraft:nitre", 1, in("abyssalcraft:potassium_crystal", 1), in("abyssalcraft:nitrate_crystal", 1));
        materialize("abyssalcraft:sulfur", 1, in("abyssalcraft:sulfur_crystal", 1));
        materialize("minecraft:redstone", 1, in("abyssalcraft:redstone_crystal", 1));
        materialize("abyssalcraft:dread_fragment", 1, in("abyssalcraft:phosphorus_crystal", 2), in("abyssalcraft:dreadium_crystal", 1));
        materialize("minecraft:stone", 1, in("abyssalcraft:silica_crystal", 1), in("abyssalcraft:magnesia_crystal", 1));
        materialize("minecraft:gold_ore", 1, in("abyssalcraft:silica_crystal", 1), in("abyssalcraft:magnesia_crystal", 1), in("abyssalcraft:gold_crystal", 1));
        materialize("minecraft:iron_ore", 1, in("abyssalcraft:silica_crystal", 1), in("abyssalcraft:magnesia_crystal", 1), in("abyssalcraft:iron_crystal", 1));
        materialize("minecraft:coal_ore", 1, in("abyssalcraft:silica_crystal", 1), in("abyssalcraft:magnesia_crystal", 1), in("abyssalcraft:carbon_crystal", 1));
        materialize("minecraft:redstone_ore", 1, in("abyssalcraft:silica_crystal", 1), in("abyssalcraft:magnesia_crystal", 1), in("abyssalcraft:redstone_crystal", 1));
        materialize("abyssalcraft:coralium_ore", 1, in("abyssalcraft:silica_crystal", 1), in("abyssalcraft:magnesia_crystal", 1), in("abyssalcraft:coralium_crystal", 1));
        materialize("abyssalcraft:abyssalnite_ore", 1, in("abyssalcraft:silica_crystal", 1), in("abyssalcraft:magnesia_crystal", 1), in("abyssalcraft:abyssalnite_crystal", 1));
        materialize("abyssalcraft:coralium_infused_stone", 1, in("abyssalcraft:silica_crystal", 1), in("abyssalcraft:magnesia_crystal", 1), in("abyssalcraft:coralium_crystal", 2));
        materialize("abyssalcraft:nitre_ore", 1, in("abyssalcraft:silica_crystal", 1), in("abyssalcraft:magnesia_crystal", 1), in("abyssalcraft:potassium_crystal", 1), in("abyssalcraft:nitrate_crystal", 1));
        materialize("minecraft:sponge", 1, in("abyssalcraft:silica_crystal", 1), in("abyssalcraft:carbon_crystal", 1));
        materialize("minecraft:elytra", 1, in("abyssalcraft:carbon_crystal", 8), in("abyssalcraft:hydrogen_crystal", 13), in("abyssalcraft:oxygen_crystal", 5), in("abyssalcraft:nitrogen_crystal", 1));
        materialize("minecraft:prismarine_shard", 1, in("abyssalcraft:silica_crystal", 1), in("abyssalcraft:beryl_crystal", 1));
        materialize("minecraft:prismarine_crystals", 1, in("abyssalcraft:silica_crystal", 1), in("abyssalcraft:beryl_crystal", 1));
        materialize("minecraft:prismarine", 1, in("abyssalcraft:silica_crystal", 4), in("abyssalcraft:beryl_crystal", 4));
        materialize("minecraft:prismarine_bricks", 1, in("abyssalcraft:silica_crystal", 9), in("abyssalcraft:beryl_crystal", 9));
        materialize("minecraft:dark_prismarine", 1, in("abyssalcraft:silica_crystal", 8), in("abyssalcraft:beryl_crystal", 8), in("abyssalcraft:carbon_crystal", 1));
        materialize("minecraft:sea_lantern", 1, in("abyssalcraft:silica_crystal", 9), in("abyssalcraft:beryl_crystal", 9));
        materialize("minecraft:egg", 1, in("abyssalcraft:calcium_crystal", 1), in("abyssalcraft:phosphorus_crystal", 1));
        materialize("abyssalcraft:charcoal_lump", 1, in("abyssalcraft:carbon_crystal", 1), in("abyssalcraft:dreadium_crystal", 1));
        materialize("minecraft:coal_block", 1, in("abyssalcraft:carbon_crystal", 9));
        materialize("minecraft:redstone_block", 1, in("abyssalcraft:redstone_crystal", 9));
        materialize("minecraft:diamond", 1, in("abyssalcraft:carbon_crystal", 64));
        materialize("minecraft:diamond_ore", 1, in("abyssalcraft:silica_crystal", 1), in("abyssalcraft:magnesia_crystal", 1), in("abyssalcraft:carbon_crystal", 64));
        materialize("minecraft:granite", 1, in("abyssalcraft:silica_crystal", 1), in("abyssalcraft:magnesia_crystal", 1));
        materialize("minecraft:polished_granite", 1, in("abyssalcraft:silica_crystal", 1), in("abyssalcraft:magnesia_crystal", 1));
        materialize("minecraft:diorite", 1, in("abyssalcraft:silica_crystal", 1), in("abyssalcraft:magnesia_crystal", 1));
        materialize("minecraft:polished_diorite", 1, in("abyssalcraft:silica_crystal", 1), in("abyssalcraft:magnesia_crystal", 1));
        materialize("minecraft:andesite", 1, in("abyssalcraft:silica_crystal", 1), in("abyssalcraft:magnesia_crystal", 1));
        materialize("minecraft:polished_andesite", 1, in("abyssalcraft:silica_crystal", 1), in("abyssalcraft:magnesia_crystal", 1));
        materialize("minecraft:leather", 1, in("abyssalcraft:phosphorus_crystal", 1));
        materialize("minecraft:rabbit_hide", 1, in("abyssalcraft:phosphorus_crystal", 1));
        materialize("minecraft:rabbit_foot", 1, in("abyssalcraft:phosphorus_crystal", 1), in("abyssalcraft:calcium_crystal", 1));
        materialize("#minecraft:logs", 1, in("abyssalcraft:carbon_crystal", 6), in("abyssalcraft:hydrogen_crystal", 10), in("abyssalcraft:oxygen_crystal", 5));
        materialize("#minecraft:planks", 1, in("abyssalcraft:carbon_crystal", 6), in("abyssalcraft:hydrogen_crystal", 10), in("abyssalcraft:oxygen_crystal", 5));
        materialize("#minecraft:saplings", 1, in("abyssalcraft:carbon_crystal", 6), in("abyssalcraft:hydrogen_crystal", 10), in("abyssalcraft:oxygen_crystal", 5));
        materialize("#minecraft:leaves", 1, in("abyssalcraft:carbon_crystal", 6), in("abyssalcraft:hydrogen_crystal", 10), in("abyssalcraft:oxygen_crystal", 5));
        materialize("minecraft:vine", 1, in("abyssalcraft:carbon_crystal", 6), in("abyssalcraft:hydrogen_crystal", 10), in("abyssalcraft:oxygen_crystal", 5));
        materialize("minecraft:dead_bush", 1, in("abyssalcraft:carbon_crystal", 6), in("abyssalcraft:hydrogen_crystal", 10), in("abyssalcraft:oxygen_crystal", 5));
        materialize("minecraft:lapis_lazuli", 1, in("abyssalcraft:silica_crystal", 6), in("abyssalcraft:sulfur_crystal", 4));
        materialize("minecraft:lapis_ore", 1, in("abyssalcraft:silica_crystal", 7), in("abyssalcraft:sulfur_crystal", 4), in("abyssalcraft:magnesia_crystal", 1));
        materialize("minecraft:lapis_block", 1, in("abyssalcraft:silica_crystal", 54), in("abyssalcraft:sulfur_crystal", 36));
        materialize("#c:foods/raw_meat", 1, in("abyssalcraft:hydrogen_crystal", 14), in("abyssalcraft:carbon_crystal", 5), in("abyssalcraft:oxygen_crystal", 6), in("abyssalcraft:nitrogen_crystal", 1));
        materialize("minecraft:beef", 1, in("abyssalcraft:hydrogen_crystal", 14), in("abyssalcraft:carbon_crystal", 5), in("abyssalcraft:oxygen_crystal", 6), in("abyssalcraft:nitrogen_crystal", 1));
        materialize("minecraft:chicken", 1, in("abyssalcraft:hydrogen_crystal", 14), in("abyssalcraft:carbon_crystal", 5), in("abyssalcraft:oxygen_crystal", 6), in("abyssalcraft:nitrogen_crystal", 1));
        materialize("minecraft:porkchop", 1, in("abyssalcraft:hydrogen_crystal", 14), in("abyssalcraft:carbon_crystal", 5), in("abyssalcraft:oxygen_crystal", 6), in("abyssalcraft:nitrogen_crystal", 1));
        materialize("minecraft:mutton", 1, in("abyssalcraft:hydrogen_crystal", 14), in("abyssalcraft:carbon_crystal", 5), in("abyssalcraft:oxygen_crystal", 6), in("abyssalcraft:nitrogen_crystal", 1));
        materialize("minecraft:rabbit", 1, in("abyssalcraft:hydrogen_crystal", 14), in("abyssalcraft:carbon_crystal", 5), in("abyssalcraft:oxygen_crystal", 6), in("abyssalcraft:nitrogen_crystal", 1));
        materialize("abyssalcraft:generic_meat", 1, in("abyssalcraft:hydrogen_crystal", 14), in("abyssalcraft:carbon_crystal", 5), in("abyssalcraft:oxygen_crystal", 6), in("abyssalcraft:nitrogen_crystal", 1));
        materialize("abyssalcraft:ghoul_flesh", 1, in("abyssalcraft:phosphorus_crystal", 1));
        materialize("abyssalcraft:abyssal_ghoul_flesh", 1, in("abyssalcraft:phosphorus_crystal", 1), in("abyssalcraft:coralium_crystal", 1));
        materialize("abyssalcraft:dreaded_ghoul_flesh", 1, in("abyssalcraft:phosphorus_crystal", 1), in("abyssalcraft:dreadium_crystal", 1));
    }

    static {
        build();
    }

    private MachineRecipes() {}
}
