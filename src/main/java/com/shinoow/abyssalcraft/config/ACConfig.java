package com.shinoow.abyssalcraft.config;

import java.util.List;

import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * 公共配置：原作 {@code InitHandler} 里 1.12.2 {@code Configuration} 的全部配置项，
 * 按 1.21.1 NeoForge {@link ModConfigSpec} 重写。
 *
 * <p>键名由原作英文显示名直接 snake_case 而来，默认值与原作一致；注释保留原作英文名便于逐条对照。
 * 分类顺序也照抄原作：General / Client / Dimensions / Mobs / Rituals / Shoggoth / Worldgen /
 * Silly Settings / Wet Noodle / Mod Compat / Spells / Modules / Ghoul。</p>
 *
 * <p>注意：1.21.1 的属性供应商、方块注册等发生在 mod 构造阶段，此时配置文件尚未加载，
 * 所以所有 getter 都做了 {@link IllegalStateException} 容错，未加载时返回原作默认值。</p>
 */
public final class ACConfig {

    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    // ------------------------------------------------------------------ General
    /** 原作 {@code shouldSpread}：液态珊瑚把接触的水/石头转化。 */
    public static final ModConfigSpec.BooleanValue LIQUID_CORALIUM_TRANSMUTATION = BUILDER
            .comment("Liquid Coralium transmutation (original: shouldSpread)")
            .define("liquid_coralium_transmutation", true);

    /** 原作 {@code shouldInfect}：珊瑚瘟疫是否在生物间扩散。 */
    public static final ModConfigSpec.BooleanValue CORALIUM_PLAGUE_SPREADING = BUILDER
            .comment("Coralium Plague spreading (original: shouldInfect)")
            .define("coralium_plague_spreading", false);

    /** 原作 {@code destroyOcean}：海洋是否会被珊瑚污染。 */
    public static final ModConfigSpec.BooleanValue OCEANIC_CORALIUM_POLLUTION = BUILDER
            .comment("Oceanic Coralium Pollution (original: destroyOcean)")
            .define("oceanic_coralium_pollution", false);

    /** 原作 {@code hardcoreMode}。 */
    public static final ModConfigSpec.BooleanValue HARDCORE_MODE = BUILDER
            .comment("Hardcore mode: all mobs (in the mod) become tougher")
            .define("hardcore_mode", false);

    /** 原作 {@code antiItemDisintegration}：液态反物质分解物品。 */
    public static final ModConfigSpec.BooleanValue LIQUID_ANTIMATTER_DISINTEGRATION = BUILDER
            .comment("Liquid Antimatter item disintegration (original: antiItemDisintegration)")
            .define("liquid_antimatter_disintegration", true);

    /** 原作 {@code smeltingRecipes}。 */
    public static final ModConfigSpec.BooleanValue SMELTING_RECIPES = BUILDER
            .comment("Smelting Recipes (original: smeltingRecipes)")
            .define("smelting_recipes", true);

    /** 原作 {@code purgeMobSpawns}。 */
    public static final ModConfigSpec.BooleanValue PURGE_MOB_SPAWNS = BUILDER
            .comment("Clear and repopulate the monster spawn list of all dimension biomes "
                    + "(original: purgeMobSpawns)")
            .define("purge_mob_spawns", false);

    /** 原作 {@code interdimensionalCageBlacklist}。 */
    public static final ModConfigSpec.ConfigValue<List<? extends String>> INTERDIMENSIONAL_CAGE_BLACKLIST = BUILDER
            .comment("Interdimensional Cage Blacklist (original: interdimensionalCageBlacklist)")
            .defineList("interdimensional_cage_blacklist", List.of(), o -> o instanceof String);

    /**
     * 原作 {@code demon_transformations}（Demon Animal Transformations）。
     * 格式 {@code 实体id;恶魔动物;概率}，例如 {@code minecraft:pig;abyssalcraft:demon_pig;0.1}。
     * 原作默认是空表，也就是「不做任何转化」；这里照抄默认值。
     */
    public static final ModConfigSpec.ConfigValue<List<? extends String>> DEMON_TRANSFORMATIONS = BUILDER
            .comment("Mobs that turn into demon animals when killed, format: entityid;demonanimal;chance "
                    + "(original: Demon Animal Transformations)")
            .defineList("demon_animal_transformations", List.of(), o -> o instanceof String);

    /** 原作 {@code damageAmpl}（1.0 ~ 10.0）。 */
    public static final ModConfigSpec.DoubleValue DAMAGE_AMPLIFIER = BUILDER
            .comment("Hardcore mode damage multiplier applied to mobs' armor-piercing damage "
                    + "[range: 1.0 ~ 10.0, default: 1.0] (original: damageAmpl)")
            .defineInRange("hardcore_damage_amplifier", 1.0D, 1.0D, 10.0D);

    /** 原作 {@code mimicFire}。 */
    public static final ModConfigSpec.BooleanValue MIMIC_FIRE = BUILDER
            .comment("Mimic Fire (original: mimicFire)")
            .define("mimic_fire", true);

    /** 原作 {@code armorPotionEffects}。 */
    public static final ModConfigSpec.BooleanValue ARMOR_POTION_EFFECTS = BUILDER
            .comment("Armor sets give / dispel potion effects (original: armorPotionEffects)")
            .define("armor_potion_effects", true);

    /** 原作 {@code syncDataOnBookOpening}。 */
    public static final ModConfigSpec.BooleanValue NECRONOMICON_DATA_SYNCING = BUILDER
            .comment("Sync Necronomicon knowledge server->client whenever the book is opened "
                    + "(original: syncDataOnBookOpening)")
            .define("necronomicon_data_syncing", true);

    /** 原作 {@code blackHoleBlacklist}：黑洞不会把实体丢进这些维度 ID。 */
    public static final ModConfigSpec.ConfigValue<List<? extends Integer>> BLACK_HOLE_BLACKLIST = BUILDER
            .comment("Dimension IDs not used as black hole destinations (original: blackHoleBlacklist)")
            .defineList("black_hole_blacklist", List.of(), o -> o instanceof Integer);

    /** 原作 {@code portalSpawnsNearPlayer}。 */
    public static final ModConfigSpec.BooleanValue PORTAL_SPAWNS_NEAR_PLAYER = BUILDER
            .comment("Portals require a nearby player to rarely spawn mobs (original: portalSpawnsNearPlayer)")
            .define("portal_spawns_near_player", true);

    /** 原作 {@code showBossDialogs}：Boss 在聊天栏说话。 */
    public static final ModConfigSpec.BooleanValue SHOW_BOSS_DIALOGS = BUILDER
            .comment("Bosses talk in chat (original: showBossDialogs)")
            .define("show_boss_dialogs", true);

    /** 原作 {@code knowledgeSyncDelay}（20 ~ 400 tick）。 */
    public static final ModConfigSpec.IntValue KNOWLEDGE_SYNC_DELAY = BUILDER
            .comment("Delay in ticks until Knowledge is synced to the client upon changing dimensions "
                    + "[range: 20 ~ 400, default: 60] (original: knowledgeSyncDelay)")
            .defineInRange("knowledge_sync_delay", 60, 20, 400);

    /** 原作 {@code lootTableContent}。 */
    public static final ModConfigSpec.BooleanValue LOOT_TABLE_CONTENT = BUILDER
            .comment("Insert AbyssalCraft items into vanilla loot tables (original: lootTableContent)")
            .define("loot_table_content", true);

    /** 原作 {@code nightVisionEverywhere}。 */
    public static final ModConfigSpec.BooleanValue PLATED_CORALIUM_NIGHT_VISION_EVERYWHERE = BUILDER
            .comment("Plated Coralium Helmet night vision in all dimensions "
                    + "(original: nightVisionEverywhere)")
            .define("plated_coralium_night_vision_everywhere", true);

    /** 原作 {@code itemTransportBlacklist}。 */
    public static final ModConfigSpec.ConfigValue<List<? extends String>> ITEM_TRANSPORT_BLACKLIST = BUILDER
            .comment("Item Transportation System Blacklist (original: itemTransportBlacklist)")
            .defineList("item_transport_blacklist", List.of(), o -> o instanceof String);

    /** 原作 {@code no_potion_clouds}。 */
    public static final ModConfigSpec.BooleanValue NO_PLAGUE_POTION_CLOUDS = BUILDER
            .comment("No plague Potion Clouds (original: no_potion_clouds)")
            .define("no_plague_potion_clouds", false);

    /** 原作 {@code vanilla_handling}。 */
    public static final ModConfigSpec.BooleanValue GATEWAY_KEY_VANILLA_DIMENSIONS = BUILDER
            .comment("Gateway Key and Ritual support for Vanilla dimensions (original: vanilla_handling)")
            .define("gateway_key_vanilla_dimensions", true);

    // ------------------------------------------------------------------ Client
    /** 原作 {@code depthsHelmetOverlayOpacity}。 */
    public static final ModConfigSpec.DoubleValue VISAGE_OVERLAY_OPACITY = BUILDER
            .comment("Visage of The Depths Overlay Opacity (original: depthsHelmetOverlayOpacity)")
            .defineInRange("visage_overlay_opacity", 1.0D, 0.0D, 1.0D);

    /** 原作 {@code particleBlock}。 */
    public static final ModConfigSpec.BooleanValue BLOCK_PARTICLES = BUILDER
            .comment("Block particles (original: particleBlock)")
            .define("block_particles", true);

    /** 原作 {@code particleEntity}。 */
    public static final ModConfigSpec.BooleanValue ENTITY_PARTICLES = BUILDER
            .comment("Entity particles (original: particleEntity)")
            .define("entity_particles", true);

    /** 原作 {@code darkRealmSmokeParticles}。 */
    public static final ModConfigSpec.BooleanValue DARK_REALM_SMOKE_PARTICLES = BUILDER
            .comment("Dark Realm Smoke Particles (original: darkRealmSmokeParticles)")
            .define("dark_realm_smoke_particles", true);

    // ------------------------------------------------------------------ Dimensions
    public static final ModConfigSpec.BooleanValue KEEP_LOADED_WASTELAND = BUILDER
            .comment("Prevent unloading: The Abyssal Wasteland (original: keepLoaded1)")
            .define("keep_loaded_abyssal_wasteland", false);

    public static final ModConfigSpec.BooleanValue KEEP_LOADED_DREADLANDS = BUILDER
            .comment("Prevent unloading: The Dreadlands (original: keepLoaded2)")
            .define("keep_loaded_dreadlands", false);

    public static final ModConfigSpec.BooleanValue KEEP_LOADED_OMOTHOL = BUILDER
            .comment("Prevent unloading: Omothol (original: keepLoaded3)")
            .define("keep_loaded_omothol", false);

    public static final ModConfigSpec.BooleanValue KEEP_LOADED_DARK_REALM = BUILDER
            .comment("Prevent unloading: The Dark Realm (original: keepLoaded4)")
            .define("keep_loaded_dark_realm", false);

    /** 原作 {@code portalCooldown}：传送后的冷却 tick。 */
    public static final ModConfigSpec.IntValue PORTAL_COOLDOWN = BUILDER
            .comment("Portal cooldown (original: portalCooldown)")
            .defineInRange("portal_cooldown", 200, 0, 72000);

    /** 原作 {@code startDimension}：首个传送门通向的维度 ID（0 = 关闭）。 */
    public static final ModConfigSpec.IntValue FIRST_PORTAL_DIMENSION = BUILDER
            .comment("First Portal Dimension (original: startDimension)")
            .defineInRange("first_portal_dimension", 0, Integer.MIN_VALUE, Integer.MAX_VALUE);

    /** 原作 {@code startDimensionColors}：RGB 三元组。 */
    public static final ModConfigSpec.ConfigValue<List<? extends Integer>> FIRST_PORTAL_DIMENSION_COLORS = BUILDER
            .comment("Portal color for the first portal dimension, RGB (original: startDimensionColors)")
            .defineList("first_portal_dimension_colors", List.of(255, 255, 255), o -> o instanceof Integer);

    /** 原作 {@code startDimensionName}。 */
    public static final ModConfigSpec.ConfigValue<String> FIRST_PORTAL_DIMENSION_NAME = BUILDER
            .comment("Name of the first portal dimension (original: startDimensionName)")
            .define("first_portal_dimension_name", "[INSERT NAME HERE]");

    // ------------------------------------------------------------------ Mobs
    /** 原作 {@code demonAnimalFire}：恶魔动物是否会在主世界自燃（默认关）。 */
    public static final ModConfigSpec.BooleanValue DEMON_ANIMAL_FIRE = BUILDER
            .comment("Demon Animals (Pigs, Cows, Chickens) burn in the overworld (original: demonAnimalFire)")
            .define("demon_animal_fire", false);

    public static final ModConfigSpec.IntValue EVIL_ANIMAL_SPAWN_WEIGHT = BUILDER
            .comment("Evil Animal spawn weight (original: evilAnimalSpawnWeight)")
            .defineInRange("evil_animal_spawn_weight", 15, 0, 1000);

    public static final ModConfigSpec.IntValue DEMON_ANIMAL_SPAWN_WEIGHT = BUILDER
            .comment("Demon Animal spawn weight (original: demonAnimalSpawnWeight)")
            .defineInRange("demon_animal_spawn_weight", 15, 0, 1000);

    public static final ModConfigSpec.ConfigValue<List<? extends String>> DREAD_PLAGUE_IMMUNITY_LIST = BUILDER
            .comment("Dread Plague Immunity List (original: dreadPlagueImmunityList)")
            .defineList("dread_plague_immunity_list", List.of(), o -> o instanceof String);

    public static final ModConfigSpec.ConfigValue<List<? extends String>> DREAD_PLAGUE_CARRIER_LIST = BUILDER
            .comment("Dread Plague Carrier List (original: dreadPlagueCarrierList)")
            .defineList("dread_plague_carrier_list", List.of(), o -> o instanceof String);

    public static final ModConfigSpec.ConfigValue<List<? extends String>> CORALIUM_PLAGUE_IMMUNITY_LIST = BUILDER
            .comment("Coralium Plague Immunity List (original: coraliumPlagueImmunityList)")
            .defineList("coralium_plague_immunity_list", List.of(), o -> o instanceof String);

    public static final ModConfigSpec.ConfigValue<List<? extends String>> CORALIUM_PLAGUE_CARRIER_LIST = BUILDER
            .comment("Coralium Plague Carrier List (original: coraliumPlagueCarrierList)")
            .defineList("coralium_plague_carrier_list", List.of(), o -> o instanceof String);

    public static final ModConfigSpec.BooleanValue DEPTHS_GHOUL_BIOME_DICT_SPAWN = BUILDER
            .comment("Depths Ghoul Biome Dictionary Spawning (original: depthsGhoulBiomeDictSpawn)")
            .define("depths_ghoul_biome_dict_spawn", true);

    public static final ModConfigSpec.BooleanValue ABYSSAL_ZOMBIE_BIOME_DICT_SPAWN = BUILDER
            .comment("Abyssal Zombie Biome Dictionary Spawning (original: abyssalZombieBiomeDictSpawn)")
            .define("abyssal_zombie_biome_dict_spawn", true);

    public static final ModConfigSpec.IntValue DARK_OFFSPRING_SPAWN_WEIGHT = BUILDER
            .comment("Dark Offspring Spawn Weight (original: darkOffspringSpawnWeight)")
            .defineInRange("dark_offspring_spawn_weight", 5, 0, 1000);

    public static final ModConfigSpec.BooleanValue DEMON_ANIMALS_SPAWN_ON_DEATH = BUILDER
            .comment("Demon Animals Spawn on Death (original: demonAnimalsSpawnOnDeath)")
            .define("demon_animals_spawn_on_death", true);

    public static final ModConfigSpec.BooleanValue EVIL_ANIMAL_NEW_MOON_SPAWNING = BUILDER
            .comment("Evil Animal New Moon Spawning (original: evilAnimalNewMoonSpawning)")
            .define("evil_animal_new_moon_spawning", true);

    /** 原作 {@code antiPlayersPickupLoot}：反玩家能否捡装备（默认开）。 */
    public static final ModConfigSpec.BooleanValue ANTI_PLAYERS_PICKUP_LOOT = BUILDER
            .comment("Allow Anti-Players to pick up loot (original: antiPlayersPickupLoot)")
            .define("anti_players_pickup_loot", true);

    public static final ModConfigSpec.IntValue DREAD_SPAWN_SPAWN_LIMIT = BUILDER
            .comment("Dread Spawn Spawn Limit (original: dreadSpawnSpawnLimit)")
            .defineInRange("dread_spawn_spawn_limit", 20, 0, 1000);

    public static final ModConfigSpec.IntValue GREATER_DREAD_SPAWN_SPAWN_LIMIT = BUILDER
            .comment("Greater Dread Spawn Spawn Limit (original: greaterDreadSpawnSpawnLimit)")
            .defineInRange("greater_dread_spawn_spawn_limit", 10, 0, 1000);

    public static final ModConfigSpec.ConfigValue<List<? extends String>> MOB_ITEM_PICKUP_BLACKLIST = BUILDER
            .comment("Items not picked up by AbyssalCraft mobs, format modid:name:meta "
                    + "(original: mobItemPickupBlacklist)")
            .defineList("mob_item_pickup_blacklist",
                    List.of("minecraft:rotten_flesh", "minecraft:bone", "abyssalcraft:antiflesh",
                            "abyssalcraft:corflesh", "abyssalcraft:anticorflesh"),
                    o -> o instanceof String);

    public static final ModConfigSpec.IntValue JZAHAR_HEALING_PACE = BUILDER
            .comment("J'zahar Healing Pace (original: jzaharHealingPace)")
            .defineInRange("jzahar_healing_pace", 200, 1, 72000);

    public static final ModConfigSpec.IntValue JZAHAR_HEALING_AMOUNT = BUILDER
            .comment("J'zahar Heal Amount (original: jzaharHealingAmount)")
            .defineInRange("jzahar_healing_amount", 1, 0, 1000);

    public static final ModConfigSpec.IntValue CHAGAROTH_HEALING_PACE = BUILDER
            .comment("Cha'garoth Healing Pace (original: chagarothHealingPace)")
            .defineInRange("chagaroth_healing_pace", 200, 1, 72000);

    public static final ModConfigSpec.IntValue CHAGAROTH_HEALING_AMOUNT = BUILDER
            .comment("Cha'garoth Heal Amount (original: chagarothHealingAmount)")
            .defineInRange("chagaroth_healing_amount", 1, 0, 1000);

    public static final ModConfigSpec.IntValue SACTHOTH_HEALING_PACE = BUILDER
            .comment("Sacthoth Healing Pace (original: sacthothHealingPace)")
            .defineInRange("sacthoth_healing_pace", 200, 1, 72000);

    public static final ModConfigSpec.IntValue SACTHOTH_HEALING_AMOUNT = BUILDER
            .comment("Sacthoth Heal Amount (original: sacthothHealingAmount)")
            .defineInRange("sacthoth_healing_amount", 1, 0, 1000);

    // ------------------------------------------------------------------ Rituals
    public static final ModConfigSpec.IntValue CORRUPTION_RITUAL_RANGE = BUILDER
            .comment("Corruption Ritual Range (original: corruptionRitualRange)")
            .defineInRange("corruption_ritual_range", 32, 1, 256);

    public static final ModConfigSpec.IntValue CLEANSING_RITUAL_RANGE = BUILDER
            .comment("Cleansing Ritual Range (original: cleansingRitualRange)")
            .defineInRange("cleansing_ritual_range", 32, 1, 256);

    public static final ModConfigSpec.IntValue PURGING_RITUAL_RANGE = BUILDER
            .comment("Purging Ritual Range (original: purgingRitualRange)")
            .defineInRange("purging_ritual_range", 32, 1, 256);

    public static final ModConfigSpec.IntValue ENCHANTMENT_MAX_LEVEL = BUILDER
            .comment("Mass Enchantment Max Level (original: enchantmentMaxLevel). 原作默认 10；本版按用户要求默认 100")
            .defineInRange("enchantment_max_level", 100, 1, 255);

    /** 原作 {@code enchantBooks}：允许附魔仪式把附魔书的等级累加。 */
    public static final ModConfigSpec.BooleanValue ENCHANT_BOOKS = BUILDER
            .comment("Allow the mass enchantment ritual to merge enchanted books (original: enchantBooks)")
            .define("enchant_books", true);

    public static final ModConfigSpec.IntValue CURING_RITUAL_RANGE = BUILDER
            .comment("Curing Ritual Range (original: curingRitualRange)")
            .defineInRange("curing_ritual_range", 32, 1, 256);

    public static final ModConfigSpec.IntValue INFESTING_RITUAL_RANGE = BUILDER
            .comment("Infesting Ritual Range (original: infestingRitualRange)")
            .defineInRange("infesting_ritual_range", 32, 1, 256);

    /**
     * 原作 {@code enchantMergedBooks}：允许把铁砧修过的书（带 RepairCost）也拿来合并。
     * 关掉后这类书会被判为「篡改」，仪式取消并提示 {@code message.ritual.massenchanttamper}。
     */
    public static final ModConfigSpec.BooleanValue ENCHANT_MERGED_BOOKS = BUILDER
            .comment("Allow anvil-repaired books (RepairCost set) in the mass enchantment ritual "
                    + "(original: enchantMergedBooks)")
            .define("enchant_merged_books", true);

    // ------------------------------------------------------------------ Shoggoth
    public static final ModConfigSpec.BooleanValue SHOGGOTH_OOZE_SPREAD = BUILDER
            .comment("Shoggoth Ooze Spread (original: shoggothOoze)")
            .define("shoggoth_ooze_spread", true);

    public static final ModConfigSpec.BooleanValue OOZE_EXPIRATION = BUILDER
            .comment("Ooze expiration (original: oozeExpire)")
            .define("ooze_expiration", true);

    public static final ModConfigSpec.BooleanValue SHOGGOTH_CONSUME_ITEMS = BUILDER
            .comment("Item Consumption (original: consumeItems)")
            .define("shoggoth_consume_items", false);

    /** 原作 {@code shieldsBlockAcid}：盾牌能否挡下小修格斯吐的酸。 */
    public static final ModConfigSpec.BooleanValue SHIELDS_BLOCK_ACID = BUILDER
            .comment("Toggles whether or not Shields can block the acid projectiles spat by "
                    + "Lesser Shoggoths (original: shieldsBlockAcid)")
            .define("shields_block_acid", true);

    public static final ModConfigSpec.DoubleValue ACID_RESISTANCE_HARDNESS = BUILDER
            .comment("Acid Resistance Hardness (original: acidResistanceHardness)")
            .defineInRange("acid_resistance_hardness", 3.0D, 0.0D, 100.0D);

    public static final ModConfigSpec.IntValue ACID_SPIT_FREQUENCY = BUILDER
            .comment("Acid Spit Frequency (original: acidSpitFrequency)")
            .defineInRange("acid_spit_frequency", 120, 0, 300);

    public static final ModConfigSpec.IntValue MONOLITH_BUILDING_COOLDOWN = BUILDER
            .comment("Monolith Building Cooldown (original: monolithBuildingCooldown)")
            .defineInRange("monolith_building_cooldown", 1500, 0, 2400);

    public static final ModConfigSpec.BooleanValue SHOGGOTH_GLOWING_EYES = BUILDER
            .comment("Glowing Eyes, client side only (original: shoggothGlowingEyes)")
            .define("shoggoth_glowing_eyes", true);

    public static final ModConfigSpec.IntValue BIOMASS_PLAYER_DISTANCE = BUILDER
            .comment("Biomass: Player Distance (original: biomassPlayerDistance)")
            .defineInRange("biomass_player_distance", 16, 5, 48);

    public static final ModConfigSpec.IntValue BIOMASS_MAX_SPAWN = BUILDER
            .comment("Biomass: Spawn Limit (original: biomassMaxSpawn)")
            .defineInRange("biomass_max_spawn", 6, 1, 10);

    public static final ModConfigSpec.IntValue BIOMASS_COOLDOWN = BUILDER
            .comment("Biomass: Cooldown Time (original: biomassCooldown)")
            .defineInRange("biomass_cooldown", 400, 1, 72000);

    public static final ModConfigSpec.IntValue BIOMASS_SHOGGOTH_DISTANCE = BUILDER
            .comment("Biomass: Shoggoth Distance (original: biomassShoggothDistance)")
            .defineInRange("biomass_shoggoth_distance", 32, 1, 128);

    // ------------------------------------------------------------------ Worldgen
    public static final ModConfigSpec.BooleanValue GENERATE_DARKLANDS_STRUCTURES = BUILDER
            .comment("Darklands Structures (original: generateDarklandsStructures)")
            .define("generate_darklands_structures", true);

    public static final ModConfigSpec.BooleanValue GENERATE_SHOGGOTH_LAIRS = BUILDER
            .comment("Shoggoth Lairs (original: generateShoggothLairs)")
            .define("generate_shoggoth_lairs", true);

    public static final ModConfigSpec.BooleanValue GENERATE_ABYSSAL_WASTELAND_PILLARS = BUILDER
            .comment("Abyssal Wasteland Pillars (original: generateAbyssalWastelandPillars)")
            .define("generate_abyssal_wasteland_pillars", true);

    public static final ModConfigSpec.BooleanValue GENERATE_ABYSSAL_WASTELAND_RUINS = BUILDER
            .comment("Abyssal Wasteland Ruins (original: generateAbyssalWastelandRuins)")
            .define("generate_abyssal_wasteland_ruins", true);

    public static final ModConfigSpec.BooleanValue GENERATE_ANTIMATTER_LAKE = BUILDER
            .comment("Liquid Antimatter Lakes (original: generateAntimatterLake)")
            .define("generate_antimatter_lake", true);

    public static final ModConfigSpec.BooleanValue GENERATE_CORALIUM_LAKE = BUILDER
            .comment("Liquid Coralium Lakes (original: generateCoraliumLake)")
            .define("generate_coralium_lake", true);

    public static final ModConfigSpec.BooleanValue GENERATE_DREADLANDS_STALAGMITE = BUILDER
            .comment("Dreadlands Stalagmites (original: generateDreadlandsStalagmite)")
            .define("generate_dreadlands_stalagmite", true);

    public static final ModConfigSpec.BooleanValue GENERATE_GRAVEYARDS = BUILDER
            .comment("Generate Graveyards (original: generateGraveyards)")
            .define("generate_graveyards", true);

    public static final ModConfigSpec.BooleanValue GENERATE_OMOTHOL_STRUCTURES = BUILDER
            .comment("Generate Omothol City (original: generateOmotholStructures)")
            .define("generate_omothol_structures", true);

    public static final ModConfigSpec.BooleanValue GENERATE_CORALIUM_ORE = BUILDER
            .comment("Coralium Ore (original: generateCoraliumOre)")
            .define("generate_coralium_ore", true);

    public static final ModConfigSpec.BooleanValue GENERATE_NITRE_ORE = BUILDER
            .comment("Nitre Ore (original: generateNitreOre)")
            .define("generate_nitre_ore", true);

    public static final ModConfigSpec.BooleanValue GENERATE_ABYSSALNITE_ORE = BUILDER
            .comment("Abyssalnite Ore (original: generateAbyssalniteOre)")
            .define("generate_abyssalnite_ore", true);

    public static final ModConfigSpec.BooleanValue GENERATE_ABYSSAL_CORALIUM_ORE = BUILDER
            .comment("Abyssal Coralium Ore (original: generateAbyssalCoraliumOre)")
            .define("generate_abyssal_coralium_ore", true);

    public static final ModConfigSpec.BooleanValue GENERATE_DREADLANDS_ABYSSALNITE_ORE = BUILDER
            .comment("Dreadlands Abyssalnite Ore (original: generateDreadlandsAbyssalniteOre)")
            .define("generate_dreadlands_abyssalnite_ore", true);

    public static final ModConfigSpec.BooleanValue GENERATE_DREADED_ABYSSALNITE_ORE = BUILDER
            .comment("Dreaded Abyssalnite Ore (original: generateDreadedAbyssalniteOre)")
            .define("generate_dreaded_abyssalnite_ore", true);

    public static final ModConfigSpec.BooleanValue GENERATE_ABYSSAL_IRON_ORE = BUILDER
            .comment("Abyssal Iron Ore (original: generateAbyssalIronOre)")
            .define("generate_abyssal_iron_ore", true);

    public static final ModConfigSpec.BooleanValue GENERATE_ABYSSAL_GOLD_ORE = BUILDER
            .comment("Abyssal Gold Ore (original: generateAbyssalGoldOre)")
            .define("generate_abyssal_gold_ore", true);

    public static final ModConfigSpec.BooleanValue GENERATE_ABYSSAL_DIAMOND_ORE = BUILDER
            .comment("Abyssal Diamond Ore (original: generateAbyssalDiamondOre)")
            .define("generate_abyssal_diamond_ore", true);

    public static final ModConfigSpec.BooleanValue GENERATE_ABYSSAL_NITRE_ORE = BUILDER
            .comment("Abyssal Nitre Ore (original: generateAbyssalNitreOre)")
            .define("generate_abyssal_nitre_ore", true);

    public static final ModConfigSpec.BooleanValue GENERATE_PEARLESCENT_CORALIUM_ORE = BUILDER
            .comment("Pearlescent Coralium Ore (original: generatePearlescentCoraliumOre)")
            .define("generate_pearlescent_coralium_ore", true);

    public static final ModConfigSpec.BooleanValue GENERATE_LIQUIFIED_CORALIUM_ORE = BUILDER
            .comment("Liquified Coralium Ore (original: generateLiquifiedCoraliumOre)")
            .define("generate_liquified_coralium_ore", true);

    public static final ModConfigSpec.IntValue SHOGGOTH_LAIR_SPAWN_RATE = BUILDER
            .comment("Shoggoth Lair Generation Chance: Swamps (original: shoggothLairSpawnRate)")
            .defineInRange("shoggoth_lair_spawn_rate", 35, 0, 1000);

    public static final ModConfigSpec.ConfigValue<List<? extends Integer>> CORALIUM_ORE_GENERATION = BUILDER
            .comment("Coralium Ore generation: vein count, ores per vein, max height "
                    + "(original: coraliumOreGeneration)")
            .defineList("coralium_ore_generation", List.of(12, 8, 40), o -> o instanceof Integer);

    public static final ModConfigSpec.IntValue SHOGGOTH_LAIR_SPAWN_RATE_RIVERS = BUILDER
            .comment("Shoggoth Lair Generation Chance: Rivers (original: shoggothLairSpawnRateRivers)")
            .defineInRange("shoggoth_lair_spawn_rate_rivers", 30, 0, 1000);

    public static final ModConfigSpec.BooleanValue USE_AMPLIFIED_WORLD_TYPE = BUILDER
            .comment("Use Amplified World Type (original: useAmplifiedWorldType)")
            .define("use_amplified_world_type", true);

    public static final ModConfigSpec.BooleanValue GENERATE_STATUES_IN_LAIRS = BUILDER
            .comment("Generate Statues In Lairs (original: generateStatuesInLairs)")
            .define("generate_statues_in_lairs", true);

    public static final ModConfigSpec.IntValue SHOGGOTH_LAIR_GENERATION_DISTANCE = BUILDER
            .comment("Shoggoth Lair Generation Distance (original: shoggothLairGenerationDistance)")
            .defineInRange("shoggoth_lair_generation_distance", 100, 1, 10000);

    /** 原作 {@code darkShrineSpawnRate}：黑暗神龛生成概率（10 = 10%/区块）。 */
    public static final ModConfigSpec.IntValue DARK_SHRINE_SPAWN_RATE = BUILDER
            .comment("Dark Shrine Generation Chance (original: darkShrineSpawnRate)")
            .defineInRange("dark_shrine_spawn_rate", 10, 0, 1000);

    /** 原作 {@code darkRitualGroundsSpawnRate}。 */
    public static final ModConfigSpec.IntValue DARK_RITUAL_GROUNDS_SPAWN_RATE = BUILDER
            .comment("Dark Ritual Grounds Generation Chance (original: darkRitualGroundsSpawnRate)")
            .defineInRange("dark_ritual_grounds_spawn_rate", 10, 0, 1000);

    public static final ModConfigSpec.IntValue GRAVEYARD_GENERATION_DISTANCE = BUILDER
            .comment("Graveyard Generation Distance (original: graveyardGenerationDistance)")
            .defineInRange("graveyard_generation_distance", 150, 1, 10000);

    public static final ModConfigSpec.IntValue GRAVEYARD_GENERATION_CHANCE = BUILDER
            .comment("Graveyard Generation Chance (original: graveyardGenerationChance)")
            .defineInRange("graveyard_generation_chance", 50, 0, 1000);

    public static final ModConfigSpec.ConfigValue<List<? extends Integer>> ORE_GEN_DIM_BLACKLIST = BUILDER
            .comment("Ore Generation Dimension Blacklist (original: oreGenDimBlacklist)")
            .defineList("ore_gen_dim_blacklist", List.of(), o -> o instanceof Integer);

    public static final ModConfigSpec.ConfigValue<List<? extends Integer>> STRUCTURE_GEN_DIM_BLACKLIST = BUILDER
            .comment("Structure Generation Dimension Blacklist (original: structureGenDimBlacklist)")
            .defineList("structure_gen_dim_blacklist", List.of(), o -> o instanceof Integer);

    // ------------------------------------------------------------------ Silly Settings
    public static final ModConfigSpec.BooleanValue LIQUID_CORALIUM_PHYSICS = BUILDER
            .comment("Liquid Coralium Physics (original: breakLogic)")
            .define("liquid_coralium_physics", false);

    public static final ModConfigSpec.BooleanValue NUCLEAR_ANTIMATTER_EXPLOSIONS = BUILDER
            .comment("Nuclear Antimatter Explosions (original: nuclearAntimatterExplosions)")
            .define("nuclear_antimatter_explosions", false);

    /** 原作 {@code jzaharBreaksFourthWall}：扎哈尔会针对创造模式玩家出手。 */
    public static final ModConfigSpec.BooleanValue JZAHAR_BREAKS_FOURTH_WALL = BUILDER
            .comment("J'zahar can break the fourth wall (original: jzaharBreaksFourthWall)")
            .define("jzahar_breaks_fourth_wall", true);

    public static final ModConfigSpec.IntValue ODB_EXPLOSION_SIZE = BUILDER
            .comment("ODB Explosion Size (original: odbExplosionSize)")
            .defineInRange("odb_explosion_size", 160, 0, 1000);

    public static final ModConfigSpec.IntValue ANTIMATTER_EXPLOSION_SIZE = BUILDER
            .comment("Antimatter Explosion Size (original: antimatterExplosionSize)")
            .defineInRange("antimatter_explosion_size", 80, 40, 200);

    // ------------------------------------------------------------------ Wet Noodle
    public static final ModConfigSpec.BooleanValue NO_DREADLANDS_SPREAD = BUILDER
            .comment("Disable Dreadlands Spread (original: no_dreadlands_spread)")
            .define("no_dreadlands_spread", false);

    public static final ModConfigSpec.BooleanValue NO_ACID_BREAKING_BLOCKS = BUILDER
            .comment("Disable Acid Projectiles Breaking Blocks (original: no_acid_breaking_blocks)")
            .define("no_acid_breaking_blocks", false);

    public static final ModConfigSpec.BooleanValue NO_SPECTRAL_DRAGONS = BUILDER
            .comment("Disable Spectral Dragons (original: no_spectral_dragons)")
            .define("no_spectral_dragons", false);

    public static final ModConfigSpec.BooleanValue NO_PROJECTILE_DAMAGE_IMMUNITY = BUILDER
            .comment("Disable Projectile Damage Immunity (original: no_projectile_damage_immunity)")
            .define("no_projectile_damage_immunity", false);

    public static final ModConfigSpec.BooleanValue NO_DISRUPTIONS = BUILDER
            .comment("Disable Disruptions (original: no_disruptions)")
            .define("no_disruptions", false);

    public static final ModConfigSpec.BooleanValue NO_BLACK_HOLES = BUILDER
            .comment("Disable Black Holes (original: no_black_holes)")
            .define("no_black_holes", false);

    public static final ModConfigSpec.BooleanValue NO_ODB_EXPLOSIONS = BUILDER
            .comment("Disable ODB Explosions (original: no_odb_explosions)")
            .define("no_odb_explosions", false);

    // ------------------------------------------------------------------ Mod Compat
    public static final ModConfigSpec.BooleanValue HARDCORE_DARKNESS_WASTELAND = BUILDER
            .comment("Hardcore Darkness: Abyssal Wasteland (original: hcdarkness_aw)")
            .define("hardcore_darkness_abyssal_wasteland", true);

    public static final ModConfigSpec.BooleanValue HARDCORE_DARKNESS_DREADLANDS = BUILDER
            .comment("Hardcore Darkness: Dreadlands (original: hcdarkness_dl)")
            .define("hardcore_darkness_dreadlands", true);

    public static final ModConfigSpec.BooleanValue HARDCORE_DARKNESS_OMOTHOL = BUILDER
            .comment("Hardcore Darkness: Omothol (original: hcdarkness_omt)")
            .define("hardcore_darkness_omothol", true);

    public static final ModConfigSpec.BooleanValue HARDCORE_DARKNESS_DARK_REALM = BUILDER
            .comment("Hardcore Darkness: Dark Realm (original: hcdarkness_dr)")
            .define("hardcore_darkness_dark_realm", true);

    // ------------------------------------------------------------------ Spells
    public static final ModConfigSpec.BooleanValue SPELL_ENTROPY = BUILDER
            .comment("Entropy (original: entropy_spell)").define("spell_entropy", true);

    public static final ModConfigSpec.BooleanValue SPELL_LIFE_DRAIN = BUILDER
            .comment("Life Drain (original: life_drain_spell)").define("spell_life_drain", true);

    public static final ModConfigSpec.BooleanValue SPELL_MINING = BUILDER
            .comment("Mining (original: mining_spell)").define("spell_mining", true);

    public static final ModConfigSpec.BooleanValue SPELL_GRASP_OF_CTHULHU = BUILDER
            .comment("Grasp of Cthulhu (original: grasp_of_cthulhu_spell)").define("spell_grasp_of_cthulhu", true);

    public static final ModConfigSpec.BooleanValue SPELL_HIDE_FROM_THE_EYE = BUILDER
            .comment("Hide from the Eye (original: invisibility_spell)").define("spell_hide_from_the_eye", true);

    public static final ModConfigSpec.BooleanValue SPELL_DETACHMENT = BUILDER
            .comment("Detachment (original: detachment_spell)").define("spell_detachment", true);

    public static final ModConfigSpec.BooleanValue SPELL_STEAL_VIGOR = BUILDER
            .comment("Steal Vigor (original: steal_vigor_spell)").define("spell_steal_vigor", true);

    public static final ModConfigSpec.BooleanValue SPELL_SIRENS_SONG = BUILDER
            .comment("Siren's Song (original: sirens_song_spell)").define("spell_sirens_song", true);

    public static final ModConfigSpec.BooleanValue SPELL_UNDEATH_TO_DUST = BUILDER
            .comment("Undeath to Dust (original: undeath_to_dust_spell)").define("spell_undeath_to_dust", true);

    public static final ModConfigSpec.BooleanValue SPELL_OOZE_REMOVAL = BUILDER
            .comment("Ooze Removal (original: ooze_removal_spell)").define("spell_ooze_removal", true);

    public static final ModConfigSpec.BooleanValue SPELL_SACRIFICIAL_INTERDICTION = BUILDER
            .comment("Sacrificial Interdiction (original: teleport_hostile_spell)")
            .define("spell_sacrificial_interdiction", true);

    public static final ModConfigSpec.BooleanValue SPELL_FLOATING = BUILDER
            .comment("Floating (original: floating_spell)").define("spell_floating", true);

    public static final ModConfigSpec.BooleanValue SPELL_TELEPORT_HOME = BUILDER
            .comment("Teleport Home (original: teleport_home_spell)").define("spell_teleport_home", true);

    public static final ModConfigSpec.BooleanValue SPELL_ELDRITCH_DIRECTIONS = BUILDER
            .comment("Eldritch Directions (original: compass_spell)").define("spell_eldritch_directions", true);

    // ------------------------------------------------------------------ Modules
    public static final ModConfigSpec.BooleanValue SPIRIT_ITEMS = BUILDER
            .comment("Spirit Items (original: spirit_items)")
            .define("spirit_items", true);

    // ------------------------------------------------------------------ Ghoul
    public static final ModConfigSpec.BooleanValue GHOULS_BURN = BUILDER
            .comment("Ghouls Burn (original: ghouls_burn)")
            .define("ghouls_burn", false);

    public static final ModConfigSpec.IntValue TOMBSTONE_MAX_SPAWN = BUILDER
            .comment("Tombstone: Spawn Limit (original: tombstoneMaxSpawn)")
            .defineInRange("tombstone_max_spawn", 5, 0, 1000);

    public static final ModConfigSpec.IntValue TOMBSTONE_COOLDOWN = BUILDER
            .comment("Tombstone: Cooldown Time (original: tombstoneCooldown)")
            .defineInRange("tombstone_cooldown", 200, 1, 72000);

    public static final ModConfigSpec.IntValue TOMBSTONE_GHOUL_DISTANCE = BUILDER
            .comment("Tombstone: Ghoul Distance (original: tombstoneGhoulDistance)")
            .defineInRange("tombstone_ghoul_distance", 15, 1, 128);

    public static final ModConfigSpec SPEC = BUILDER.build();

    // ================================================================== 原作硬编码常量（非配置）
    /** 原作 {@code TileEntityEnergyRelay#getTransferQuanta()} 与 {@code PEUtils.transferPEToContainer(..., 20)}。 */
    public static final int PE_TRANSFER_PER_OPERATION = 20;

    private ACConfig() {}

    // ================================================================== 容错读取
    private static <T> T safe(ModConfigSpec.ConfigValue<T> value, T fallback) {
        try {
            T got = value.get();
            return got == null ? fallback : got;
        } catch (IllegalStateException | NullPointerException notLoadedYet) {
            return fallback;
        }
    }

    /** 布尔项（未加载时返回 false）。 */
    public static boolean flag(ModConfigSpec.BooleanValue value) {
        return safe(value, Boolean.FALSE);
    }

    /** 整数项（未加载时返回 0）。 */
    public static int num(ModConfigSpec.IntValue value) {
        return safe(value, Integer.valueOf(0));
    }

    /** 浮点项（未加载时返回 0.0）。 */
    public static double num(ModConfigSpec.DoubleValue value) {
        return safe(value, Double.valueOf(0.0D));
    }

    /** 字符串项（未加载时返回空串）。 */
    public static String text(ModConfigSpec.ConfigValue<String> value) {
        return safe(value, "");
    }

    /** 整型列表项（未加载时返回空列表）。 */
    public static List<? extends Integer> ints(ModConfigSpec.ConfigValue<List<? extends Integer>> value) {
        return safe(value, List.of());
    }

    /** 字符串列表项（未加载时返回空列表）。 */
    public static List<? extends String> strings(ModConfigSpec.ConfigValue<List<? extends String>> value) {
        return safe(value, List.of());
    }

    // ================================================================== 语义快捷方法
    /** 硬核模式当前值（原作 {@code ACConfig.hardcoreMode}）。 */
    public static boolean hardcore() {
        return flag(HARDCORE_MODE);
    }

    /** 反玩家拾取掉落（配置未加载时按原作默认 true）。 */
    public static boolean antiPlayersPickupLoot() {
        return safe(ANTI_PLAYERS_PICKUP_LOOT, Boolean.TRUE);
    }

    /** 硬核附伤倍数（配置未加载时按原作默认 1.0）。 */
    public static double damageAmplifier() {
        return safe(DAMAGE_AMPLIFIER, Double.valueOf(1.0D));
    }

    /** 恶魔动物自燃开关（配置未加载时按原作默认 false）。 */
    public static boolean demonAnimalFire() {
        return safe(DEMON_ANIMAL_FIRE, Boolean.FALSE);
    }

    /** 恶魔动物铺的火是不是拟态火焰（原作默认 true）。 */
    public static boolean mimicFire() {
        return safe(MIMIC_FIRE, Boolean.TRUE);
    }

    /** 反物质生物撞上正物质同类时的核爆开关（原作 {@code nuclearAntimatterExplosions}）。 */
    public static boolean nuclearAntimatterExplosions() {
        return safe(NUCLEAR_ANTIMATTER_EXPLOSIONS, Boolean.FALSE);
    }

    /** 核爆规模（原作 {@code antimatterExplosionSize}，默认 80，范围 40~200）。 */
    public static int antimatterExplosionSize() {
        return safe(ANTIMATTER_EXPLOSION_SIZE, Integer.valueOf(80));
    }

    /** 邪恶动物被打死后是否变成恶魔动物（原作 {@code demonAnimalsSpawnOnDeath}）。 */
    public static boolean demonAnimalsSpawnOnDeath() {
        return safe(DEMON_ANIMALS_SPAWN_ON_DEATH, Boolean.TRUE);
    }

    /** 阻止深渊荒原出生区块卸载（原作 {@code keepLoaded1}）。 */
    public static boolean keepLoadedWasteland() {
        return safe(KEEP_LOADED_WASTELAND, Boolean.FALSE);
    }

    /** 阻止恐惧之地出生区块卸载（原作 {@code keepLoaded2}）。 */
    public static boolean keepLoadedDreadlands() {
        return safe(KEEP_LOADED_DREADLANDS, Boolean.FALSE);
    }

    /** 阻止奥莫索出生区块卸载（原作 {@code keepLoaded3}）。 */
    public static boolean keepLoadedOmothol() {
        return safe(KEEP_LOADED_OMOTHOL, Boolean.FALSE);
    }

    /** 阻止黑暗领域出生区块卸载（原作 {@code keepLoaded4}）。 */
    public static boolean keepLoadedDarkRealm() {
        return safe(KEEP_LOADED_DARK_REALM, Boolean.FALSE);
    }

    /** 护甲套装给/清药水效果的总开关（原作 {@code armorPotionEffects}）。 */
    public static boolean armorPotionEffects() {
        return safe(ARMOR_POTION_EFFECTS, Boolean.TRUE);
    }

    /** 珊瑚板甲头盔在非主世界维度也给夜视（原作 {@code nightVisionEverywhere}）。 */
    public static boolean nightVisionEverywhere() {
        return safe(PLATED_CORALIUM_NIGHT_VISION_EVERYWHERE, Boolean.TRUE);
    }

    /** 关掉修格斯对弹射物的免疫（原作 {@code no_projectile_damage_immunity}）。 */
    public static boolean noProjectileDamageImmunity() {
        return safe(NO_PROJECTILE_DAMAGE_IMMUNITY, Boolean.FALSE);
    }

    /** 液态反物质分解掉进去的物品（原作 {@code antiItemDisintegration}）。 */
    /** 珊瑚瘟疫是否人传人（原作 {@code shouldInfect}）。 */
    public static boolean coraliumPlagueSpreading() {
        return safe(CORALIUM_PLAGUE_SPREADING, Boolean.FALSE);
    }

    /** 关闭瘟疫药水云（原作 {@code no_potion_clouds}）。 */
    public static boolean noPlaguePotionClouds() {
        return safe(NO_PLAGUE_POTION_CLOUDS, Boolean.FALSE);
    }
    /** 海洋是否允许被珊瑚污染（原作 {@code destroyOcean}，默认 false = 保护海洋）。 */
    public static boolean oceanicCoraliumPollution() {
        return safe(OCEANIC_CORALIUM_POLLUTION, Boolean.FALSE);
    }
    /** 液态珊瑚转化开关（原作 {@code shouldSpread}）。 */
    public static boolean liquidCoraliumTransmutation() {
        return safe(LIQUID_CORALIUM_TRANSMUTATION, Boolean.TRUE);
    }

    /** 液态珊瑚流体力场开关（原作 {@code breakLogic}）。 */
    public static boolean liquidCoraliumPhysics() {
        return safe(LIQUID_CORALIUM_PHYSICS, Boolean.FALSE);
    }
    public static boolean liquidAntimatterDisintegration() {
        return safe(LIQUID_ANTIMATTER_DISINTEGRATION, Boolean.TRUE);
    }
    /** 腐化仪式范围（单位：区块，原作 {@code corruptionRitualRange * 8} 格）。 */
    public static int corruptionRitualRange() {
        return safe(CORRUPTION_RITUAL_RANGE, Integer.valueOf(32));
    }

    /** 净化仪式范围（单位：区块，原作 {@code cleansingRitualRange * 8} 格）。 */
    public static int cleansingRitualRange() {
        return safe(CLEANSING_RITUAL_RANGE, Integer.valueOf(32));
    }

    /** 清理仪式范围（单位：区块）。 */
    public static int purgingRitualRange() {
        return safe(PURGING_RITUAL_RANGE, Integer.valueOf(32));
    }

    /** 治疫仪式范围（单位：区块）。 */
    public static int curingRitualRange() {
        return safe(CURING_RITUAL_RANGE, Integer.valueOf(32));
    }

    /** 侵染仪式范围（单位：区块）。 */
    public static int infestingRitualRange() {
        return safe(INFESTING_RITUAL_RANGE, Integer.valueOf(32));
    }

    /** 盾牌能否挡酸（原作默认 true）。 */
    public static boolean shieldsBlockAcid() {
        return safe(SHIELDS_BLOCK_ACID, Boolean.TRUE);
    }

    /** 扎哈尔破坏第四面墙（原作默认 true）。 */
    public static boolean jzaharBreaksFourthWall() {
        return safe(JZAHAR_BREAKS_FOURTH_WALL, Boolean.TRUE);
    }

    /** 传送冷却 tick（原作默认 200）。 */
    public static int portalCooldown() {
        return safe(PORTAL_COOLDOWN, Integer.valueOf(200));
    }

    /** 首个传送门通向的维度（原作 {@code startDimension}，默认 0 = 主世界）。 */
    public static int firstPortalDimension() {
        return safe(FIRST_PORTAL_DIMENSION, Integer.valueOf(0));
    }

    /** 首发维度显示名（原作 {@code startDimensionName}）。 */
    public static String firstPortalDimensionName() {
        return safe(FIRST_PORTAL_DIMENSION_NAME, "[INSERT NAME HERE]");
    }

    /** 首发维度传送门颜色（原作 {@code startDimensionColors}，长度不是 3 时退回纯白）。 */
    public static int[] firstPortalDimensionColors() {
        List<? extends Integer> list = safe(FIRST_PORTAL_DIMENSION_COLORS, List.of(255, 255, 255));
        if (list == null || list.size() != 3) {
            return new int[] {255, 255, 255};
        }
        return new int[] {list.get(0), list.get(1), list.get(2)};
    }

    /** 显示 Boss 对话（原作默认 true）。 */
    public static boolean showBossDialogs() {
        return safe(SHOW_BOSS_DIALOGS, Boolean.TRUE);
    }

    /** 是否禁用黑洞（原作 {@code no_black_holes}）。 */
    public static boolean noBlackHoles() {
        return safe(NO_BLACK_HOLES, Boolean.FALSE);
    }

    /** 实体粒子总开关（原作 {@code particleEntity}）。 */
    public static boolean particleEntity() {
        return safe(ENTITY_PARTICLES, Boolean.TRUE);
    }

    /** 方块粒子总开关（原作 {@code particleBlock}）。 */
    public static boolean particleBlock() {
        return safe(BLOCK_PARTICLES, Boolean.TRUE);
    }

    /** 黑暗领域里非阴影生物冒黑烟（原作 {@code darkRealmSmokeParticles}）。 */
    public static boolean darkRealmSmokeParticles() {
        return safe(DARK_REALM_SMOKE_PARTICLES, Boolean.TRUE);
    }

    /** 小修格斯发光眼睛层开关（原作 {@code shoggothGlowingEyes}）。 */
    public static boolean shoggothGlowingEyes() {
        return safe(SHOGGOTH_GLOWING_EYES, Boolean.TRUE);
    }

    /** 恐惧孽生刷怪上限（原作 {@code dreadSpawnSpawnLimit}，查加罗斯用其一半）。 */
    public static int dreadSpawnSpawnLimit() {
        return safe(DREAD_SPAWN_SPAWN_LIMIT, Integer.valueOf(20));
    }

    /** 大恐惧孽生刷怪上限（原作 {@code greaterDreadSpawnSpawnLimit}，查加罗斯用其一半）。 */
    public static int greaterDreadSpawnSpawnLimit() {
        return safe(GREATER_DREAD_SPAWN_SPAWN_LIMIT, Integer.valueOf(10));
    }

    /** 深渊食尸鬼按生物群系字典刷怪（原作 {@code depthsGhoulBiomeDictSpawn}）。 */
    public static boolean depthsGhoulBiomeDictSpawn() {
        return safe(DEPTHS_GHOUL_BIOME_DICT_SPAWN, Boolean.TRUE);
    }

    /** 深渊僵尸按生物群系字典刷怪（原作 {@code abyssalZombieBiomeDictSpawn}）。 */
    public static boolean abyssalZombieBiomeDictSpawn() {
        return safe(ABYSSAL_ZOMBIE_BIOME_DICT_SPAWN, Boolean.TRUE);
    }

    /** 清空并重建本源维度群系的怪物刷怪表（原作 {@code purgeMobSpawns}）。 */
    public static boolean purgeMobSpawns() {
        return safe(PURGE_MOB_SPAWNS, Boolean.FALSE);
    }

    /** 深渊荒原石柱（原作 {@code generateAbyssalWastelandPillars}）。 */
    public static boolean generateAbyssalWastelandPillars() {
        return safe(GENERATE_ABYSSAL_WASTELAND_PILLARS, Boolean.TRUE);
    }

    /** 修格斯巢穴里的雕像（原作 {@code generateStatuesInLairs}）。 */
    public static boolean generateStatuesInLairs() {
        return safe(GENERATE_STATUES_IN_LAIRS, Boolean.TRUE);
    }

    /** 液态反物质湖（原作 {@code generateAntimatterLake}）。 */
    public static boolean generateAntimatterLake() {
        return safe(GENERATE_ANTIMATTER_LAKE, Boolean.TRUE);
    }

    /** 关闭幽魂龙（原作 {@code no_spectral_dragons}，关闭后荒原系不再刷龙仆从）。 */
    public static boolean noSpectralDragons() {
        return safe(NO_SPECTRAL_DRAGONS, Boolean.FALSE);
    }

    /** 是否禁用 ODB 爆炸（原作 {@code no_odb_explosions}）。 */
    public static boolean noOdbExplosions() {
        return safe(NO_ODB_EXPLOSIONS, Boolean.FALSE);
    }

    /** ODB 爆炸尺寸（原作 {@code odbExplosionSize}，默认 160）。 */
    public static int odbExplosionSize() {
        return safe(ODB_EXPLOSION_SIZE, Integer.valueOf(160));
    }

    /** 黑暗神龛每区块生成概率（原作 {@code darkShrineSpawnRate}：1/N，N 越小越密，默认 10）。 */
    public static int darkShrineSpawnRate() {
        return safe(DARK_SHRINE_SPAWN_RATE, Integer.valueOf(10));
    }

    /** 黑暗仪式场每区块生成概率（原作 {@code darkRitualGroundsSpawnRate}，默认 10）。 */
    public static int darkRitualGroundsSpawnRate() {
        return safe(DARK_RITUAL_GROUNDS_SPAWN_RATE, Integer.valueOf(10));
    }

    /** 黑暗之地结构总开关（原作 {@code generateDarklandsStructures}）。 */
    public static boolean generateDarklandsStructures() {
        return flag(GENERATE_DARKLANDS_STRUCTURES);
    }
    /** 墓地最小间距（原作 {@code graveyardGenerationDistance}，默认 150）。 */
    public static int graveyardGenerationDistance() {
        return safe(GRAVEYARD_GENERATION_DISTANCE, Integer.valueOf(150));
    }

    /** 墓地生成概率（原作 {@code graveyardGenerationChance}，默认 50）。 */
    public static int graveyardGenerationChance() {
        return safe(GRAVEYARD_GENERATION_CHANCE, Integer.valueOf(50));
    }

    /** 修格斯坑最小间距（原作 {@code shoggothLairGenerationDistance}，默认 100）。 */
    public static int shoggothLairGenerationDistance() {
        return safe(SHOGGOTH_LAIR_GENERATION_DISTANCE, Integer.valueOf(100));
    }
    /** 邪恶动物刷怪权重（原作 {@code evilAnimalSpawnWeight}，默认 15；0 = 不生成）。 */
    public static int evilAnimalSpawnWeight() {
        return safe(EVIL_ANIMAL_SPAWN_WEIGHT, Integer.valueOf(15));
    }

    /** 恶魔动物刷怪权重（原作 {@code demonAnimalSpawnWeight}，默认 15）。 */
    public static int demonAnimalSpawnWeight() {
        return safe(DEMON_ANIMAL_SPAWN_WEIGHT, Integer.valueOf(15));
    }

    /** 黑暗子嗣刷怪权重（原作 {@code darkOffspringSpawnWeight}，默认 5；黑暗森林翻倍）。 */
    public static int darkOffspringSpawnWeight() {
        return safe(DARK_OFFSPRING_SPAWN_WEIGHT, Integer.valueOf(5));
    }
    /** 传送门刷怪要求 32 格内有玩家（原作 {@code portalSpawnsNearPlayer}，默认 true）。 */
    public static boolean portalSpawnsNearPlayer() {
        return flag(PORTAL_SPAWNS_NEAR_PLAYER);
    }


    /** 沼泽修格斯坑生成概率（原作 {@code shoggothLairSpawnRate}：1/N，默认 35；0 = 不生成）。 */
    public static int shoggothLairSpawnRate() {
        return safe(SHOGGOTH_LAIR_SPAWN_RATE, Integer.valueOf(35));
    }

    /** 河流修格斯坑生成概率（原作 {@code shoggothLairSpawnRateRivers}：1/N，默认 30；0 = 不生成）。 */
    public static int shoggothLairSpawnRateRivers() {
        return safe(SHOGGOTH_LAIR_SPAWN_RATE_RIVERS, Integer.valueOf(30));
    }

    /** 原作 {@code vanilla_handling}：原版维度（下界/末地）也接入传送门与仪式体系。 */
    public static boolean vanillaHandling() {
        return flag(GATEWAY_KEY_VANILLA_DIMENSIONS);
    }

    /** 知识同步间隔（原作 {@code knowledgeSyncDelay}，默认 60 tick）。 */
    public static int knowledgeSyncDelay() {
        return safe(KNOWLEDGE_SYNC_DELAY, Integer.valueOf(60));
    }
    /** 护甲回炉熔炼配方开关（原作 {@code smeltingRecipes}，默认 true）。 */
    public static boolean smeltingRecipes() {
        return flag(SMELTING_RECIPES);
    }
    /** 原版战利品箱注入开关（原作 {@code lootTableContent}，默认 true）。 */
    public static boolean lootTableContent() {
        return flag(LOOT_TABLE_CONTENT);
    }

    /** 面具遮罩不透明度（原作 {@code visageOverlayOpacity}）。 */
    public static double visageOverlayOpacity() {
        return safe(VISAGE_OVERLAY_OPACITY, 0.6D);
    }
    /** 恐惧之地扩散开关（原作 {@code no_dreadlands_spread}，true = 关掉扩散）。 */
    public static boolean noDreadlandsSpread() {
        return flag(NO_DREADLANDS_SPREAD);
    }
    /** 开书时同步死灵之书知识（原作 {@code syncDataOnBookOpening}）。 */
    public static boolean necronomiconDataSyncing() {
        return flag(NECRONOMICON_DATA_SYNCING);
    }
}
