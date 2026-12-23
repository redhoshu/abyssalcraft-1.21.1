package com.shinoow.abyssalcraft.common.ritual;

import static com.shinoow.abyssalcraft.api.ritual.Offering.anyOf;
import static com.shinoow.abyssalcraft.api.ritual.Offering.of;

import com.shinoow.abyssalcraft.AbyssalCraft;
import com.shinoow.abyssalcraft.api.ritual.NecronomiconRitual;
import com.shinoow.abyssalcraft.api.ritual.Offering;
import com.shinoow.abyssalcraft.api.ritual.RitualAction;
import com.shinoow.abyssalcraft.api.ritual.RitualParticle;
import com.shinoow.abyssalcraft.api.ritual.RitualRegistry;
import com.shinoow.abyssalcraft.common.entity.dread.EntityDreadSpawn;
import com.shinoow.abyssalcraft.common.entity.dread.EntityGreaterDreadSpawn;
import com.shinoow.abyssalcraft.common.entity.dread.EntityLesserDreadbeast;
import com.shinoow.abyssalcraft.common.util.BossDialog;
import com.shinoow.abyssalcraft.common.world.ACDimensionIds;
import com.shinoow.abyssalcraft.common.worldgen.ACJzaharTemple;
import com.shinoow.abyssalcraft.config.ACConfig;
import com.shinoow.abyssalcraft.registry.ACEffects;
import com.shinoow.abyssalcraft.registry.ACEntities;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;

/**
 * 内置仪式全表（对应原作 {@code AbyssalCrafting#addRitualRecipes}，共 57 条）。
 * <p>
 * 每条仪式的「书等级 / 维度 / PE / 供品 / 祭品」都照抄原作，效果落到
 * {@link RitualEffects} 的公共操作上。原作把每条仪式写成一个子类，这里用「数据 + 动作」表达，
 * 好处是全表能一眼对着原作核对。
 */
public final class ACRituals {

    public static final String ABYSSAL_WASTELAND = "abyssal_wasteland";
    public static final String DREADLANDS = "dreadlands";
    public static final String OMOTHOL = "omothol";

    /** 七座神像（原作 {@code APIUtils.getAllDecorativeStatues()}）。 */
    /** 原作 "plankWood" oreDict 在 1.21 的等价清单（原版全部木板 + 本仓黑地橡木）。 */
    private static final List<String> PLANK_WOOD = List.of(
            "minecraft:oak_planks", "minecraft:spruce_planks", "minecraft:birch_planks",
            "minecraft:jungle_planks", "minecraft:acacia_planks", "minecraft:dark_oak_planks",
            "minecraft:mangrove_planks", "minecraft:cherry_planks", "minecraft:bamboo_planks",
            "minecraft:pale_oak_planks", "minecraft:crimson_planks", "minecraft:warped_planks",
            "abyssalcraft:darklands_oak_planks");

    /** 原作 "stairWood" oreDict 在 1.21 的等价清单。 */
    private static final List<String> STAIR_WOOD = List.of(
            "minecraft:oak_stairs", "minecraft:spruce_stairs", "minecraft:birch_stairs",
            "minecraft:jungle_stairs", "minecraft:acacia_stairs", "minecraft:dark_oak_stairs",
            "minecraft:mangrove_stairs", "minecraft:cherry_stairs", "minecraft:bamboo_stairs",
            "minecraft:pale_oak_stairs", "minecraft:crimson_stairs", "minecraft:warped_stairs",
            "abyssalcraft:darklands_oak_stairs");
    private static final List<String> STATUES = List.of(
            "abyssalcraft:cthulhu_statue", "abyssalcraft:hastur_statue", "abyssalcraft:jzahar_statue",
            "abyssalcraft:azathoth_statue", "abyssalcraft:nyarlathotep_statue",
            "abyssalcraft:yogsothoth_statue", "abyssalcraft:shubniggurath_statue");

    private ACRituals() {}

    public static void init() {
        // ---------------------------------------------------------------- 主世界进程
        add("transmutationGem", 0, null, 300F,
                offerings(of("minecraft:diamond"), of("minecraft:blaze_powder"),
                        of("minecraft:ender_pearl"), of("minecraft:blaze_powder"),
                        of("minecraft:diamond"), of("minecraft:blaze_powder"),
                        of("minecraft:ender_pearl"), of("minecraft:blaze_powder")),
                List.of("abyssalcraft:coralium_pearl"),
                give("abyssalcraft:transmutation_gem"));

        add("oblivionCatalyst", 0, null, 5000F,
                offerings(of("minecraft:redstone"), of("abyssalcraft:shard_of_oblivion"),
                        of("minecraft:redstone"), of("abyssalcraft:shard_of_oblivion"),
                        of("minecraft:redstone"), of("abyssalcraft:shard_of_oblivion"),
                        of("minecraft:redstone"), of("abyssalcraft:shard_of_oblivion")),
                List.of("minecraft:ender_eye"),
                give("abyssalcraft:oblivion_catalyst"));

        add("portal", 0, null, 1000F,
                offerings(of("abyssalcraft:shadow_gem"), Offering.EMPTY,
                        of("abyssalcraft:shadow_gem"), Offering.EMPTY,
                        of("abyssalcraft:shadow_gem"), Offering.EMPTY,
                        of("abyssalcraft:shadow_gem"), Offering.EMPTY),
                List.of("abyssalcraft:gateway_key", "abyssalcraft:gateway_key_dreadlands",
                        "abyssalcraft:gateway_key_omothol"),
                (level, pos, player, sacrifice) -> RitualEffects.openPortal(level, pos, player, sacrifice))
                // 原作 canCompleteRitual 三条：祭坛上确实是界门钥匙、目标不是当前维度、目标在钥匙等级覆盖内。
                .withWorldCondition((world, altar) -> {
                    if (!(world.getBlockEntity(altar)
                            instanceof com.shinoow.abyssalcraft.common.blockentity.RitualAltarBlockEntity be)) {
                        return false;
                    }
                    net.minecraft.world.item.ItemStack key = be.getStored();
                    if (!(key.getItem() instanceof com.shinoow.abyssalcraft.common.item.ItemGatewayKey)) {
                        return false;
                    }
                    net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> destination =
                            com.shinoow.abyssalcraft.common.item.ItemGatewayKey.targetOf(key, world.dimension());
                    return !world.dimension().equals(destination)
                            && com.shinoow.abyssalcraft.common.item.ItemGatewayKey.reachable(key).contains(destination);
                });

        // ---------------------------------------------------------------- 荒原之海进程
        add("summonAsorah", 1, ABYSSAL_WASTELAND, 1000F,
                offerings(of("minecraft:gold_ingot"), of("abyssalcraft:transmutation_gem"),
                        of("minecraft:gold_ingot"), of("abyssalcraft:coralium_gem"),
                        of("minecraft:gold_ingot"), of("minecraft:enchanting_table"),
                        of("minecraft:gold_ingot")),
                List.of(),
                summon("dragon_boss", 1));

        add("dreadInfusedGatewayKey", 1, ABYSSAL_WASTELAND, 10000F,
                offerings(of("abyssalcraft:transmutation_gem"), Offering.EMPTY,
                        of("abyssalcraft:dreadlands_infused_powerstone"), Offering.EMPTY,
                        of("abyssalcraft:eye_of_the_abyss")),
                List.of("abyssalcraft:gateway_key"),
                give("abyssalcraft:gateway_key_dreadlands"));

        depthArmor("depthsHelmet", "depths_helmet", "refined_coralium_helmet");
        depthArmor("depthsChestplate", "depths_chestplate", "refined_coralium_chestplate");
        depthArmor("depthsLeggings", "depths_leggings", "refined_coralium_leggings");
        depthArmor("depthsBoots", "depths_boots", "refined_coralium_boots");

        // ---------------------------------------------------------------- 恐惧之地进程
        add("sealingKey", 2, DREADLANDS, 20000F,
                offerings(of("abyssalcraft:dread_cloth"), of("abyssalcraft:abyssalnite_crystal"),
                        of("abyssalcraft:dreadium_crystal"), of("abyssalcraft:elysian_stone"),
                        of("abyssalcraft:dread_cloth"), of("abyssalcraft:elysian_stone"),
                        of("abyssalcraft:dreadium_crystal"), of("abyssalcraft:abyssalnite_crystal")),
                List.of("abyssalcraft:gateway_key_dreadlands"),
                give("abyssalcraft:sealing_key"));

        add("interdimensionalcage", 2, null, 1000F,
                offerings(of("minecraft:iron_bars"), of("minecraft:iron_bars"),
                        of("minecraft:iron_bars"), of("minecraft:iron_bars"),
                        of("minecraft:iron_bars"), of("minecraft:iron_bars"),
                        of("minecraft:iron_bars"), of("minecraft:iron_bars")),
                List.of("abyssalcraft:shard_of_oblivion"),
                give("abyssalcraft:interdimensional_cage"));

        // ---------------------------------------------------------------- 奥穆索进程
        add("respawnJzahar", 3, OMOTHOL, 20000F,
                offerings(of("abyssalcraft:omothol_essence"), of("abyssalcraft:shard_of_oblivion"),
                        of("abyssalcraft:omothol_essence"), of("abyssalcraft:shard_of_oblivion"),
                        of("abyssalcraft:omothol_essence"), of("abyssalcraft:shard_of_oblivion"),
                        of("abyssalcraft:omothol_essence"), of("abyssalcraft:shard_of_oblivion")),
                List.of(), respawnJzahar());

        // ---------------------------------------------------------------- 环境仪式
        add("cleansing", 1, null, 10000F,
                offerings(anyOf(STATUES), anyOf(STATUES), anyOf(STATUES), anyOf(STATUES),
                        anyOf(STATUES), anyOf(STATUES), anyOf(STATUES), anyOf(STATUES)),
                List.of(),
                (level, pos, player, sacrifice) -> {
                    // 原作 NecronomiconCleansingRitual：范围 = cleansingRitualRange * 8 格，
                    // 只处理暗黑之地系群系的柱子，方块改写后再把群系换回主世界对应群系。
                    int radius = ACConfig.cleansingRitualRange() * 8;
                    var mapping = mapOf(CLEANSING_PAIRS);
                    RitualClimate.run(level, pos, radius,
                            holder -> RitualClimate.is(holder, DARKLANDS_BIOMES),
                            (column, source) -> {
                                RitualClimate.convertColumn(level, column, state -> {
                                    var target = mapping.get(state.getBlock());
                                    return target == null ? null
                                            : RitualClimate.copyProperties(state, target.defaultBlockState());
                                });
                                var cleaned = cleanedBiome(level, source);
                                if (cleaned != null) {
                                    RitualClimate.setBiome(level, column, cleaned);
                                }
                            });
                    RitualUtil.announce(level, player, (radius * 2 + 1) * (radius * 2 + 1));
                    // 原作：净化仪式完成时扎哈尔会抱怨一句
                    if (ACConfig.SHOW_BOSS_DIALOGS.get()) {
                        BossDialog.jzahar(level, Component.translatable("message.jzahar.cleansing"));
                    }
                })
                .withWorldCondition((world, altar) -> hasBiomeWithin(world, altar, 24,
                        holder -> RitualClimate.is(holder, DARKLANDS_BIOMES)));

        add("corruption", 1, null, 10000F,
                offerings(anyOf(STATUES), of("abyssalcraft:darkstone"),
                        anyOf(STATUES), of("abyssalcraft:darkstone"),
                        anyOf(STATUES), of("abyssalcraft:darkstone"),
                        anyOf(STATUES), of("abyssalcraft:darkstone")),
                List.of(),
                (level, pos, player, sacrifice) -> {
                    // 原作 NecronomiconCorruptionRitual：把范围内的主世界群系整片改造成暗黑之地，
                    // 并把整列的原版方块替换成暗石/黑地橡木全家（原来这里只把 24 格内的草方块换成暗石，错的）
                    int radius = ACConfig.corruptionRitualRange() * 8;
                    boolean flip = level.random.nextBoolean();
                    int[] converted = {0};
                    RitualClimate.run(level, pos, radius,
                            holder -> RitualClimate.is(holder, CORRUPTIBLE_BIOMES),
                            (column, source) -> {
                                converted[0] += RitualClimate.convertColumn(level, column,
                                        state -> RitualEffects.corruptionTarget(state, flip));
                                var corrupted = RitualEffects.corruptedBiome(level, source, flip);
                                if (corrupted != null) {
                                    RitualClimate.setBiome(level, column, corrupted);
                                }
                            });
                    RitualUtil.announce(level, player, converted[0]);
                    // 原作：腐化仪式完成时扎哈尔得意一句
                    if (ACConfig.SHOW_BOSS_DIALOGS.get()) {
                        BossDialog.jzahar(level, Component.translatable("message.jzahar.corrupting"));
                    }
                })
                .withWorldCondition((world, altar) -> hasBiomeWithin(world, altar, 24,
                        holder -> RitualClimate.is(holder, CORRUPTIBLE_BIOMES)));

        add("curing", 4, null, 20000F,
                offerings(of("abyssalcraft:dread_antidote"), Offering.EMPTY,
                        of("abyssalcraft:dread_antidote"), Offering.EMPTY,
                        of("abyssalcraft:dread_antidote"), Offering.EMPTY,
                        of("abyssalcraft:dread_antidote"), Offering.EMPTY),
                List.of(),
                (level, pos, player, sacrifice) -> {
                    // 原作 NecronomiconCuringRitual：把恐惧之地的柱子杀光瘟疫携带者、群系换回邻近的普通群系。
                    var replacement = replacementBiome(level, pos);
                    if (replacement == null) {
                        RitualUtil.announce(level, player, 0);
                        return;
                    }
                    int radius = ACConfig.curingRitualRange() * 8;
                    java.util.List<? extends String> carriers = ACConfig.DREAD_PLAGUE_CARRIER_LIST.get();
                    RitualClimate.run(level, pos, radius,
                            holder -> RitualClimate.is(holder, DREADLANDS_BIOMES),
                            (column, source) -> {
                                var box = new net.minecraft.world.phys.AABB(column).inflate(3, 128, 3);
                                for (Entity entity : level.getEntitiesOfClass(
                                        net.minecraft.world.entity.LivingEntity.class, box)) {
                                    if (entity instanceof net.minecraft.world.entity.player.Player) {
                                        continue;
                                    }
                                    if (isPlagueCarrier(entity, carriers)) {
                                        entity.discard();
                                    }
                                }
                                RitualClimate.setBiome(level, column, replacement);
                            });
                    RitualUtil.announce(level, player, (radius * 2 + 1) * (radius * 2 + 1));
                })
                .withWorldCondition((world, altar) -> !world.dimension().equals(ACDimensionIds.DREADLANDS)
                        && hasBiomeWithin(world, altar, 24, holder -> RitualClimate.is(holder, DREADLANDS_BIOMES))
                        && replacementBiome(world, altar) != null);

        add("purging", 2, null, 10000F,
                offerings(of("abyssalcraft:calcium_crystal_cluster"), Offering.EMPTY,
                        of("abyssalcraft:calcium_crystal_cluster"), Offering.EMPTY,
                        of("abyssalcraft:calcium_crystal_cluster"), Offering.EMPTY,
                        of("abyssalcraft:calcium_crystal_cluster"), Offering.EMPTY),
                List.of(),
                (level, pos, player, sacrifice) -> {
                    // 原作 NecronomiconPurgingRitual：先清掉活物，再把能拆的方块全钙化成 calcified_stone，
                    // 群系改成 purged。
                    int radius = ACConfig.purgingRitualRange() * 8;
                    var calcified = com.shinoow.abyssalcraft.registry.ACBlocks.CALCIFIED_STONE.get();
                    var purged = RitualClimate.biome(level, "purged");
                    RitualClimate.run(level, pos, radius,
                            holder -> RitualClimate.is(holder, DREADLANDS_BIOMES),
                            (column, source) -> {
                                var box = new net.minecraft.world.phys.AABB(column).inflate(0, 128, 0);
                                for (Entity entity : level.getEntitiesOfClass(
                                        net.minecraft.world.entity.LivingEntity.class, box)) {
                                    if (!(entity instanceof net.minecraft.world.entity.player.Player)) {
                                        entity.discard();
                                    }
                                }
                                var cursor = new net.minecraft.core.BlockPos.MutableBlockPos();
                                for (int y = level.getMaxBuildHeight() - 1; y >= level.getMinBuildHeight(); --y) {
                                    cursor.set(column.getX(), y, column.getZ());
                                    var state = level.getBlockState(cursor);
                                    if (state.isAir()) {
                                        continue;
                                    }
                                    if (state.hasBlockEntity()) {
                                        continue;
                                    }
                                    if (state.getDestroySpeed(level, cursor) == -1.0F) {
                                        continue;
                                    }
                                    boolean passable = state.liquid()
                                            || !state.isCollisionShapeFullBlock(level, cursor);
                                    level.setBlock(cursor, passable ? net.minecraft.world.level.block.Blocks.AIR
                                            .defaultBlockState() : calcified.defaultBlockState(), 2);
                                }
                                RitualClimate.setBiome(level, column, purged);
                            });
                    RitualUtil.announce(level, player, (radius * 2 + 1) * (radius * 2 + 1));
                })
                .withWorldCondition((world, altar) -> !world.dimension().equals(ACDimensionIds.DREADLANDS)
                        && hasBiomeWithin(world, altar, 24, holder -> RitualClimate.is(holder, DREADLANDS_BIOMES)));

        add("infesting", 3, null, 10000F,
                offerings(anyOf(STATUES), of("abyssalcraft:coralium_stone"),
                        anyOf(STATUES), of("abyssalcraft:coralium_stone"),
                        anyOf(STATUES), of("abyssalcraft:coralium_stone"),
                        anyOf(STATUES), of("abyssalcraft:coralium_stone")),
                List.of(),
                (level, pos, player, sacrifice) -> {
                    // 原作 NecronomiconInfestingRitual：沼泽柱子改成腐化沼泽群系，
                    // 另外有 1/3000 的概率在柱子里刷一个反物质湖。
                    int radius = ACConfig.infestingRitualRange() * 8;
                    var infested = RitualClimate.biome(level, "cor_swamp");
                    RitualClimate.run(level, pos, radius,
                            holder -> RitualClimate.is(holder, SWAMP_BIOMES),
                            (column, source) -> {
                                RitualClimate.setBiome(level, column, infested);
                                if (level.random.nextInt(3000) == 0) {
                                    trySpawnAntimatterLake(level, column);
                                }
                            });
                    RitualUtil.announce(level, player, (radius * 2 + 1) * (radius * 2 + 1));
                })
                .withWorldCondition((world, altar) -> hasBiomeWithin(world, altar, 24,
                        holder -> RitualClimate.is(holder, SWAMP_BIOMES)));

        add("weather", 0, null, 100F,
                offerings(of("minecraft:feather"), of("minecraft:feather"),
                        of("minecraft:feather"), of("minecraft:feather"),
                        of("minecraft:feather"), of("minecraft:feather"),
                        of("minecraft:feather"), of("minecraft:feather")),
                List.of(),
                (level, pos, player, sacrifice) -> RitualEffects.weather(level));

        // ---------------------------------------------------------------- 杂项
        add("breeding", 0, null, 500F,
                offerings(of("minecraft:wheat"), of("minecraft:potato"), of("minecraft:carrot"),
                        of("minecraft:melon"), of("minecraft:pumpkin"), of("minecraft:wheat_seeds"),
                        of("minecraft:melon_seeds"), of("minecraft:pumpkin_seeds")),
                List.of(),
                (level, pos, player, sacrifice) ->
                        RitualUtil.announce(level, player, RitualEffects.breed(level, pos)))
                // 原作 canCompleteRitual：16,3,16 内至少要有一只动物，否则仪式不该启动（白烧 500 PE）。
                .withWorldCondition((world, altar) -> !world.getEntitiesOfClass(
                        net.minecraft.world.entity.animal.Animal.class, RitualEffects.AREA.move(altar)).isEmpty());

        add("dreadSpawn", 2, null, 500F,
                offerings(of("abyssalcraft:dread_fragment"), of("abyssalcraft:dreadstone"),
                        of("abyssalcraft:elysian_stone"), of("abyssalcraft:shoggoth_flesh_dreadlands"),
                        of("minecraft:leather"), of("minecraft:rotten_flesh"),
                        of("abyssalcraft:dreaded_shard_of_abyssalnite"),
                        of("abyssalcraft:abyssalnite_ingot")),
                List.of(),
                (level, pos, player, sacrifice) -> {
                    int created = RitualEffects.duplicate(level, pos, EntityDreadSpawn.class)
                            + RitualEffects.duplicate(level, pos, EntityGreaterDreadSpawn.class)
                            + RitualEffects.duplicate(level, pos, EntityLesserDreadbeast.class);
                    RitualUtil.announce(level, player, created);
                })
                // 原作 canCompleteRitual：16,3,16 内要有恐惧生成 / 巨型恐惧生成 / 次级恐惧兽之一。
                .withWorldCondition((world, altar) -> !world.getEntitiesOfClass(
                        net.minecraft.world.entity.Entity.class, RitualEffects.AREA.move(altar),
                        entity -> entity instanceof EntityDreadSpawn
                                || entity instanceof EntityGreaterDreadSpawn
                                || entity instanceof EntityLesserDreadbeast).isEmpty());

        add("summonSacthoth", 1, null, 1000F,
                offerings(of("abyssalcraft:oblivion_catalyst"), of("minecraft:obsidian"),
                        of("abyssalcraft:coralium_gem"), of("minecraft:obsidian"),
                        of("abyssalcraft:shard_of_oblivion"), of("minecraft:obsidian"),
                        of("abyssalcraft:odb_core"), of("minecraft:obsidian")),
                List.of(), summon("sacthoth", 1));

        add("corPotionAoE", 1, null, 300F,
                fleshPotionOfferings("abyssalcraft:corflesh"),
                List.of(),
                (level, pos, player, sacrifice) -> RitualEffects.potionAoe(level, pos, player,
                        ACEffects.CORALIUM_PLAGUE, 400, 0));

        add("drePotionAoE", 2, null, 300F,
                fleshPotionOfferings("abyssalcraft:dread_fragment"),
                List.of(),
                (level, pos, player, sacrifice) -> RitualEffects.potionAoe(level, pos, player,
                        ACEffects.DREAD_PLAGUE, 400, 0));

        add("antiPotionAoE", 0, null, 300F,
                fleshPotionOfferings("abyssalcraft:antiflesh"),
                List.of(),
                (level, pos, player, sacrifice) -> RitualEffects.potionAoe(level, pos, player,
                        ACEffects.ANTIMATTER, 400, 0));

        add("powerStone", 2, DREADLANDS, 5000F,
                offerings(of("abyssalcraft:dreadlands_essence"), of("abyssalcraft:dreadlands_essence"),
                        of("abyssalcraft:dreadlands_essence"), of("abyssalcraft:dreadlands_essence"),
                        of("abyssalcraft:dreadlands_essence"), of("abyssalcraft:dreadlands_essence"),
                        of("abyssalcraft:dreadlands_essence"), of("abyssalcraft:dreadlands_essence")),
                List.of("abyssalcraft:coralium_infused_stone"),
                place("abyssalcraft:dreadlands_infused_powerstone"));

        add("facebook", 2, null, 2000F,
                offerings(of("abyssalcraft:carbon_crystal"), of("abyssalcraft:hydrogen_crystal"),
                        of("abyssalcraft:nitrogen_crystal"), of("abyssalcraft:oxygen_crystal"),
                        of("abyssalcraft:phosphorus_crystal"), of("abyssalcraft:sulfur_crystal"),
                        of("minecraft:feather"), anyOf(dyes())),
                List.of("minecraft:book"),
                give("abyssalcraft:book_of_many_faces"));

        add("resurrection", 2, null, 1000F,
                offerings(
                        anyOf("abyssalcraft:carbon_crystal_shard", "abyssalcraft:carbon_crystal",
                                "abyssalcraft:carbon_crystal_cluster"),
                        anyOf("abyssalcraft:hydrogen_crystal_shard", "abyssalcraft:hydrogen_crystal",
                                "abyssalcraft:hydrogen_crystal_cluster"),
                        anyOf("abyssalcraft:nitrogen_crystal_shard", "abyssalcraft:nitrogen_crystal",
                                "abyssalcraft:nitrogen_crystal_cluster"),
                        anyOf("abyssalcraft:oxygen_crystal_shard", "abyssalcraft:oxygen_crystal",
                                "abyssalcraft:oxygen_crystal_cluster"),
                        anyOf("abyssalcraft:phosphorus_crystal_shard", "abyssalcraft:phosphorus_crystal",
                                "abyssalcraft:phosphorus_crystal_cluster"),
                        anyOf("abyssalcraft:sulfur_crystal_shard", "abyssalcraft:sulfur_crystal",
                                "abyssalcraft:sulfur_crystal_cluster")),
                List.of("minecraft:name_tag"),
                new RitualAction() {
                    @Override
                    public void complete(net.minecraft.server.level.ServerLevel level,
                                         net.minecraft.core.BlockPos pos,
                                         net.minecraft.server.level.ServerPlayer player,
                                         net.minecraft.world.item.ItemStack sacrifice) {
                        // 复活仪式需要知道基座上摆的是哪一档结晶，只走 completeWith
                    }

                    @Override
                    public void completeWith(net.minecraft.server.level.ServerLevel level,
                                             net.minecraft.core.BlockPos pos,
                                             net.minecraft.server.level.ServerPlayer player,
                                             net.minecraft.world.item.ItemStack sacrifice,
                                             java.util.List<net.minecraft.world.item.ItemStack> offered) {
                        net.minecraft.world.entity.LivingEntity revived =
                                RitualEffects.resurrect(level, pos, sacrifice, offered);
                        if (revived == null) {
                            player.displayClientMessage(net.minecraft.network.chat.Component.translatable(
                                    "message.abyssalcraft.ritual.resurrection_failed"), true);
                            return;
                        }
                        player.displayClientMessage(net.minecraft.network.chat.Component.translatable(
                                "message.abyssalcraft.ritual.resurrection_done",
                                revived.getDisplayName()), true);
                    }
                })
                // 原作 canCompleteRitual 的 mismatch：基座上的结晶必须统一成同一档
                // （要多大由被复活生物的身高决定，这里只能先保证「彼此一致」，具体尺寸在复活时再比对）
                .withPrecondition((sacrifice, offered) -> {
                    if (sacrifice.isEmpty()
                            || !sacrifice.is(net.minecraft.world.item.Items.NAME_TAG)) {
                        return false;
                    }
                    int size = -1;
                    for (net.minecraft.world.item.ItemStack stack : offered) {
                        if (stack.isEmpty()) {
                            continue;
                        }
                        int current = RitualEffects.crystalSizeOf(stack);
                        if (current < 0) {
                            return false;
                        }
                        if (size < 0) {
                            size = current;
                        } else if (size != current) {
                            return false;
                        }
                    }
                    return true;
                });

        // 原作 NecronomiconMassEnchantRitual：书 4（深渊法典）、50000 PE、八本附魔书在基座上，
        // 祭坛上放「待附魔的物品」或一本空白书；效果是把八本书的魔咒合计后写进祭坛那件东西。
        addAnySacrifice("massEnchantment", 4, null, 50000F,
                offerings(of("minecraft:enchanted_book"), of("minecraft:enchanted_book"),
                        of("minecraft:enchanted_book"), of("minecraft:enchanted_book"),
                        of("minecraft:enchanted_book"), of("minecraft:enchanted_book"),
                        of("minecraft:enchanted_book"), of("minecraft:enchanted_book")),
                new RitualAction() {
                    @Override
                    public void complete(net.minecraft.server.level.ServerLevel level,
                                         net.minecraft.core.BlockPos pos,
                                         net.minecraft.server.level.ServerPlayer player,
                                         ItemStack sacrifice) {
                        completeWith(level, pos, player, sacrifice, List.of());
                    }

                    @Override
                    public void completeWith(net.minecraft.server.level.ServerLevel level,
                                             net.minecraft.core.BlockPos pos,
                                             net.minecraft.server.level.ServerPlayer player,
                                             ItemStack sacrifice, List<ItemStack> offered) {
                        RitualUtil.announce(level, player,
                                RitualEffects.massEnchant(level, pos, player, sacrifice, offered));
                    }
                })
                .withPrecondition((item, books) -> {
                    if (item.isEmpty() || !(item.is(net.minecraft.world.item.Items.BOOK) || item.isEnchantable())
                            || books.size() != 8) {
                        return false;
                    }
                    // 原作 canCompleteRitual：空白书改附魔书要开 enchantBooks。
                    if (item.is(net.minecraft.world.item.Items.BOOK)
                            && !com.shinoow.abyssalcraft.config.ACConfig.ENCHANT_BOOKS.get()) {
                        return false;
                    }
                    // 原作：关掉 enchantMergedBooks 后，铁砧修过的书（带 RepairCost）判为篡改，仪式不成立。
                    if (!com.shinoow.abyssalcraft.config.ACConfig.ENCHANT_MERGED_BOOKS.get()) {
                        for (ItemStack book : books) {
                            Integer cost = book.get(net.minecraft.core.component.DataComponents.REPAIR_COST);
                            if (cost != null && cost > 0) {
                                return false;
                            }
                        }
                    }
                    return true;
                });
        // ---------------------------------------------------------------- 深渊法典
        add("jzaharStaff", 4, OMOTHOL, 15000F,
                offerings(of("abyssalcraft:dreadlands_essence"), of("abyssalcraft:omothol_essence"),
                        of("abyssalcraft:eldritch_scale"), of("abyssalcraft:ethaxium_ingot"),
                        of("abyssalcraft:eldritch_scale"), of("abyssalcraft:ethaxium_ingot"),
                        of("abyssalcraft:eldritch_scale"), of("abyssalcraft:abyssal_wasteland_essence")),
                List.of("abyssalcraft:gateway_key", "abyssalcraft:gateway_key_dreadlands",
                        "abyssalcraft:gateway_key_omothol"),
                give("abyssalcraft:staff_of_the_gatekeeper"));

        add("silverKey", 4, OMOTHOL, 20000F,
                offerings(of("abyssalcraft:ethaxium_ingot"), of("abyssalcraft:ethaxium_ingot"),
                        of("abyssalcraft:ethaxium_ingot"), of("abyssalcraft:ethaxium_ingot"),
                        of("abyssalcraft:ethaxium_ingot"), of("abyssalcraft:ethaxium_ingot"),
                        of("abyssalcraft:ethaxium_ingot"), of("abyssalcraft:ethaxium_ingot")),
                List.of("abyssalcraft:gateway_key_omothol"),
                give("abyssalcraft:silver_key"));

        add("unchainedPortalAnchor", 4, null, 20000F,
                offerings(of("abyssalcraft:ethaxium"), Offering.EMPTY,
                        of("abyssalcraft:ethaxium"), Offering.EMPTY,
                        of("abyssalcraft:ethaxium"), Offering.EMPTY,
                        of("abyssalcraft:ethaxium"), Offering.EMPTY),
                List.of("abyssalcraft:unchained_portal_anchor"),
                place("abyssalcraft:unchained_portal_anchor"));

        // 神像
        statue("cthulhuStatue", "abyssalcraft:cthulhu_statue", "abyssalcraft:shoggoth_flesh_overworld");
        statue("hasturStatue", "abyssalcraft:hastur_statue", "abyssalcraft:shoggoth_flesh_abyssalwasteland");
        statue("azathothStatue", "abyssalcraft:azathoth_statue", "abyssalcraft:shoggoth_flesh_overworld");
        statue("nyarlathotepStatue", "abyssalcraft:nyarlathotep_statue", "abyssalcraft:shoggoth_flesh_dreadlands");
        statue("yogsothothStatue", "abyssalcraft:yogsothoth_statue", "abyssalcraft:shoggoth_flesh_omothol");
        statue("shubniggurathStatue", "abyssalcraft:shubniggurath_statue", "abyssalcraft:shoggoth_flesh_darkrealm");

        add("jzaharStatue", 4, null, 20000F,
                offerings(of("abyssalcraft:eldritch_scale"), of("abyssalcraft:eldritch_scale"),
                        of("abyssalcraft:eldritch_scale"), of("abyssalcraft:eldritch_scale"),
                        of("abyssalcraft:eldritch_scale"), of("abyssalcraft:abyssal_wasteland_essence"),
                        of("abyssalcraft:dreadlands_essence"), of("abyssalcraft:omothol_essence")),
                List.of("abyssalcraft:monolithstone"),
                place("abyssalcraft:jzahar_statue"));

        // ---------------------------------------------------------------- 魂素
        add("ethaxium", 3, OMOTHOL, 10000F,
                offerings(of("minecraft:soul_sand"), of("minecraft:soul_sand"),
                        of("minecraft:soul_sand"), of("minecraft:soul_sand"),
                        of("minecraft:soul_sand"), of("minecraft:soul_sand"),
                        of("minecraft:soul_sand"), of("minecraft:soul_sand")),
                List.of(),
                (level, pos, player, sacrifice) -> RitualUtil.announce(level, player,
                        RitualEffects.convert(level, pos, 3, 3,
                                "minecraft:soul_sand", "abyssalcraft:ethaxium")));

        add("ethaxiumIngot", 3, OMOTHOL, 1000F,
                offerings(of("abyssalcraft:ethaxium_brick"), Offering.EMPTY,
                        of("abyssalcraft:ethaxium_brick"), Offering.EMPTY,
                        of("abyssalcraft:ethaxium_brick"), Offering.EMPTY,
                        of("abyssalcraft:ethaxium_brick"), Offering.EMPTY),
                List.of("abyssalcraft:life_crystal"),
                give("abyssalcraft:ethaxium_ingot"));

        add("jzaharCoin", 3, null, 500F,
                offerings(of("abyssalcraft:transmutation_gem")),
                List.of("abyssalcraft:coin"),
                give("abyssalcraft:token_of_jzahar"));

        // ---------------------------------------------------------------- 符咒
        charm("cthulhuCharm", "abyssalcraft:cthulhu_charm", "minecraft:cyan_dye");
        charm("hasturCharm", "abyssalcraft:hastur_charm", "minecraft:yellow_dye");
        charm("jzaharCharm", "abyssalcraft:jzahar_charm", "minecraft:gray_dye");
        charm("azathothCharm", "abyssalcraft:azathoth_charm", "minecraft:purple_dye");
        charm("nyarlathotepCharm", "abyssalcraft:nyarlathotep_charm", "minecraft:lapis_lazuli");
        charm("yogsothothCharm", "abyssalcraft:yogsothoth_charm", "minecraft:orange_dye");
        charm("shubniggurathCharm", "abyssalcraft:shubniggurath_charm", "minecraft:ink_sac");

        // ---------------------------------------------------------------- PE 方块与维度戒指
        add("energyContainer", 0, null, 100F,
                offerings(of("abyssalcraft:overworld_energy_collector"), of("abyssalcraft:shadow_gem_shard"),
                        of("abyssalcraft:overworld_energy_collector"), of("abyssalcraft:shadow_gem_shard"),
                        of("abyssalcraft:overworld_energy_collector"), of("abyssalcraft:shadow_gem_shard"),
                        of("abyssalcraft:overworld_energy_collector"), of("abyssalcraft:shadow_gem_shard")),
                List.of("abyssalcraft:overworld_energy_pedestal"),
                place("abyssalcraft:energy_container"));

        add("overworld_ring", 0, null, 400F,
                offerings(of("abyssalcraft:shadow_gem_shard"), of("minecraft:cobblestone"),
                        of("abyssalcraft:coralium_gem"), of("minecraft:cobblestone"),
                        of("abyssalcraft:shadow_gem_shard"), of("minecraft:cobblestone"),
                        of("abyssalcraft:coralium_gem"), of("minecraft:cobblestone")),
                List.of("abyssalcraft:ring"),
                give("abyssalcraft:ring_overworld"));

        add("abyssal_wasteland_ring", 1, null, 400F,
                offerings(of("abyssalcraft:shadow_gem_shard"), of("abyssalcraft:abyssal_cobblestone"),
                        of("abyssalcraft:coralium_gem"), of("abyssalcraft:coralium_cobblestone"),
                        of("abyssalcraft:shadow_gem_shard"), of("abyssalcraft:abyssal_cobblestone"),
                        of("abyssalcraft:coralium_gem"), of("abyssalcraft:coralium_cobblestone")),
                List.of("abyssalcraft:ring", "abyssalcraft:ring_overworld"),
                give("abyssalcraft:ring_abyssal_wasteland"));

        add("dreadlands_ring", 2, null, 400F,
                offerings(of("abyssalcraft:shadow_gem_shard"), of("abyssalcraft:dreadstone_cobblestone"),
                        of("abyssalcraft:coralium_gem"), of("abyssalcraft:elysian_cobblestone"),
                        of("abyssalcraft:shadow_gem_shard"), of("abyssalcraft:dreadstone_cobblestone"),
                        of("abyssalcraft:coralium_gem"), of("abyssalcraft:elysian_cobblestone")),
                List.of("abyssalcraft:ring", "abyssalcraft:ring_overworld",
                        "abyssalcraft:ring_abyssal_wasteland"),
                give("abyssalcraft:ring_dreadlands"));

        add("omothol_ring", 3, null, 400F,
                offerings(of("abyssalcraft:shadow_gem_shard"), of("abyssalcraft:ethaxium_brick"),
                        of("abyssalcraft:coralium_gem"), of("abyssalcraft:dark_ethaxium_brick"),
                        of("abyssalcraft:shadow_gem_shard"), of("abyssalcraft:ethaxium_brick"),
                        of("abyssalcraft:coralium_gem"), of("abyssalcraft:dark_ethaxium_brick")),
                List.of("abyssalcraft:ring", "abyssalcraft:ring_overworld",
                        "abyssalcraft:ring_abyssal_wasteland", "abyssalcraft:ring_dreadlands"),
                give("abyssalcraft:ring_omothol"));

        // ---------------------------------------------------------------- 撕裂之杖升级
        add("sorAWupgrade", 1, ABYSSAL_WASTELAND, 1000F,
                offerings(of("abyssalcraft:shadow_gem"), of("abyssalcraft:abyssal_stone"),
                        of("abyssalcraft:shoggoth_flesh_abyssalwasteland"), of("abyssalcraft:abyssal_stone"),
                        of("abyssalcraft:shoggoth_flesh_abyssalwasteland"), of("abyssalcraft:abyssal_stone"),
                        of("abyssalcraft:shoggoth_flesh_abyssalwasteland"), of("abyssalcraft:abyssal_stone")),
                List.of("abyssalcraft:staff_of_rending"),
                give("abyssalcraft:abyssal_wasteland_staff_of_rending"));

        add("sorDLupgrade", 2, DREADLANDS, 2000F,
                offerings(of("abyssalcraft:shadow_gem"), of("abyssalcraft:dreadstone"),
                        of("abyssalcraft:dread_fragment"), of("abyssalcraft:dreadstone"),
                        of("abyssalcraft:dread_fragment"), of("abyssalcraft:dreadstone"),
                        of("abyssalcraft:dread_fragment"), of("abyssalcraft:dreadstone")),
                List.of("abyssalcraft:abyssal_wasteland_staff_of_rending"),
                give("abyssalcraft:dreadlands_staff_of_rending"));

        add("sorOMTupgrade", 3, OMOTHOL, 3000F,
                offerings(of("abyssalcraft:shadow_gem"), of("abyssalcraft:omothol_stone"),
                        of("abyssalcraft:shoggoth_flesh_omothol"), of("abyssalcraft:omothol_stone"),
                        of("abyssalcraft:shoggoth_flesh_omothol"), of("abyssalcraft:omothol_stone"),
                        of("abyssalcraft:shoggoth_flesh_omothol"), of("abyssalcraft:omothol_stone")),
                List.of("abyssalcraft:dreadlands_staff_of_rending"),
                give("abyssalcraft:omothol_staff_of_rending"));

        // ---------------------------------------------------------------- 隐藏仪式：房屋
        // 原作 NecronomiconHouseRitual 是「灌注仪式」：八槽是任意木板 / 任意木楼梯（oreDict plankWood / stairWood），
        // 祭坛上放任意一种门，产物是 house 方块（abyssalcraft:engraver_on）。
        // 那个方块本身不是房子：放下后右键才生成，且只有珊瑚ium 化的玩家才能出真房子。
        add("house", 0, null, 0F,
                offerings(anyOf(PLANK_WOOD), anyOf(STAIR_WOOD), anyOf(PLANK_WOOD), anyOf(PLANK_WOOD),
                        anyOf(PLANK_WOOD), anyOf(PLANK_WOOD), anyOf(PLANK_WOOD), anyOf(STAIR_WOOD)),
                List.of("minecraft:oak_door", "minecraft:spruce_door", "minecraft:birch_door",
                        "minecraft:jungle_door", "minecraft:acacia_door", "minecraft:dark_oak_door"),
                give("abyssalcraft:engraver_on"))
                // 原作 canCompleteRitual：EntityUtil.isPlayerCoralium(player)
                .withPlayerCondition(p -> p.hasEffect(
                        com.shinoow.abyssalcraft.registry.ACEffects.CORALIUM_PLAGUE));

        // ---------------------------------------------------------------- 卷轴
        add("basicScroll", 0, null, 100F,
                offerings(of("minecraft:book"), Offering.EMPTY, of("minecraft:book"), Offering.EMPTY,
                        of("minecraft:book"), Offering.EMPTY, of("minecraft:book")),
                List.of(), give("abyssalcraft:basic_scroll"));

        add("lesserScroll", 1, null, 1000F,
                offerings(of("minecraft:book"), Offering.EMPTY, of("abyssalcraft:wasteland_thorn"),
                        Offering.EMPTY, of("minecraft:book"), Offering.EMPTY,
                        of("abyssalcraft:luminous_thistle")),
                List.of(), give("abyssalcraft:lesser_scroll"));

        add("moderateScroll", 2, null, 2000F,
                offerings(of("minecraft:book"), Offering.EMPTY, of("abyssalcraft:dread_fragment"),
                        Offering.EMPTY, of("minecraft:book"), Offering.EMPTY,
                        of("abyssalcraft:dreaded_shard_of_abyssalnite")),
                List.of(), give("abyssalcraft:moderate_scroll"));

        // ---------------------------------------------------------------- 灵魂石板与祭坛
        add("spiritTablet", 1, null, 5000F,
                offerings(Offering.EMPTY, of("abyssalcraft:spirit_tablet_shard"), Offering.EMPTY,
                        of("abyssalcraft:spirit_tablet_shard"), Offering.EMPTY,
                        of("abyssalcraft:spirit_tablet_shard"), Offering.EMPTY,
                        of("abyssalcraft:spirit_tablet_shard")),
                List.of("abyssalcraft:shadow_gem"),
                give("abyssalcraft:spirit_tablet"));

        add("spiritAltar", 1, null, 1000F,
                offerings(of("minecraft:gold_ingot"), of("minecraft:gold_ingot"),
                        of("minecraft:gold_ingot"), of("abyssalcraft:darkstone_cobblestone"),
                        of("abyssalcraft:darkstone_cobblestone"), of("abyssalcraft:darkstone_cobblestone"),
                        of("abyssalcraft:darkstone_cobblestone"), of("abyssalcraft:darkstone_cobblestone")),
                List.of("abyssalcraft:shadow_gem"),
                place("abyssalcraft:spirit_altar"));

        // ------------------------------------------------------- 本移植新增的两张专属卷轴（原作没有）
        // 矿工的卷轴：三把钻石镐 + 一本死灵之书。挖出 16×16×16、逐层向内、2 秒内清完、除基岩全挖。
        add("minerScroll", 0, null, 5000F,
                offerings(of("minecraft:diamond_pickaxe"), Offering.EMPTY,
                        of("minecraft:diamond_pickaxe"), Offering.EMPTY,
                        of("minecraft:diamond_pickaxe"), Offering.EMPTY,
                        Offering.EMPTY, Offering.EMPTY),
                List.of(), give("abyssalcraft:miner_scroll"));

        // 自由的卷轴：四根羽毛 + 四块金锭，并当场献祭祭坛周围 4 只鸡与 4 只猪。
        // 效果：5 分钟的 4 倍速创造模式飞行（创造默认 0.05 → 0.2）。
        add("freedomScroll", 0, null, 5000F,
                offerings(of("minecraft:feather"), of("minecraft:feather"),
                        of("minecraft:gold_ingot"), of("minecraft:gold_ingot"),
                        of("minecraft:feather"), of("minecraft:feather"),
                        of("minecraft:gold_ingot"), of("minecraft:gold_ingot")),
                List.of(), give("abyssalcraft:freedom_scroll"))
                .withSacrificeMobs(java.util.Map.of("minecraft:chicken", 4, "minecraft:pig", 4));

        verifyItemIds();
        AbyssalCraft.LOGGER.info("[AbyssalCraft] 已注册 {} 个仪式", RitualRegistry.instance().getAll().size());
    }

    /** 启动时把供品/祭品里的每个物品 id 对着注册表核一遍，写错的 id 会立刻在日志里点名。 */
    private static void verifyItemIds() {
        java.util.Set<String> missing = new java.util.TreeSet<>();
        for (NecronomiconRitual ritual : RitualRegistry.instance().getAll()) {
            for (Offering offering : ritual.getOfferings()) {
                for (String id : offering.ids()) {
                    check(id, missing);
                }
            }
            for (String id : ritual.getSacrifices()) {
                check(id, missing);
            }
        }
        if (!missing.isEmpty()) {
            AbyssalCraft.LOGGER.warn("[AbyssalCraft] 仪式表里有 {} 个物品 id 没注册：{}", missing.size(), missing);
        }
    }

    private static void check(String id, java.util.Set<String> missing) {
        ResourceLocation key = ResourceLocation.tryParse(id);
        if (key == null || !net.minecraft.core.registries.BuiltInRegistries.ITEM.containsKey(key)) {
            missing.add(id);
        }
    }

    // ------------------------------------------------------------------ 便捷构造

    private static NecronomiconRitual add(String path, int book, @Nullable String dimension, float pe,
                                          List<Offering> offerings, List<String> sacrifices, RitualAction action) {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(AbyssalCraft.MOD_ID,
                path.toLowerCase(java.util.Locale.ROOT));
        NecronomiconRitual ritual = new NecronomiconRitual(id, "ac.ritual." + path, book, dim(dimension), pe,
                offerings, sacrifices, false, false, null, action);
        register(ritual);
        return ritual;
    }

    /** 祭坛上放任意物品即可成立的仪式（原作 {@code anySacrifice}）。 */
    private static NecronomiconRitual addAnySacrifice(String path, int book, @Nullable String dimension, float pe,
                                                       List<Offering> offerings, RitualAction action) {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(AbyssalCraft.MOD_ID,
                path.toLowerCase(java.util.Locale.ROOT));
        NecronomiconRitual ritual = new NecronomiconRitual(id, "ac.ritual." + path, book, dim(dimension), pe,
                offerings, List.of(), true, false, null, action);
        register(ritual);
        return ritual;
    }

    /**
     * 原作每条仪式的基座粒子类型（{@code Necronomicon*Ritual} 构造器里 setRitualParticle 的那 15 处）。
     * 名单按原作 RitualRegistry 注册时的 id 一一对应，没列到的保持默认 {@code ITEM}。
     */
    private static final java.util.Set<String> PARTICLE_PE_STREAM = java.util.Set.of(
            "corruption", "curing", "purging", "infesting", "weather", "ethaxium");

    private static final java.util.Set<String> PARTICLE_SMOKE_PILLARS = java.util.Set.of(
            "portal", "breeding", "dreadspawn", "resurrection", "summonasorah", "summonsacthoth");

    private static final java.util.Set<String> PARTICLE_GLYPHS = java.util.Set.of("massenchantment");

    private static final java.util.Set<String> PARTICLE_SPRINKLER = java.util.Set.of("house");

    /** 原作全部 {@code new NecronomiconInfusionRitual(...)} 的 id（构造器默认 ITEM_SMOKE_COMBO）。 */
    private static final java.util.Set<String> PARTICLE_ITEM_SMOKE = java.util.Set.of(
            "abyssal_wasteland_ring", "azathothcharm", "azathothstatue", "cthulhucharm", "cthulhustatue",
            "depthsboots", "depthschestplate", "depthshelmet", "depthsleggings", "dreadinfusedgatewaykey",
            "dreadlands_ring", "energycontainer", "ethaxiumingot", "facebook", "hasturcharm", "hasturstatue",
            "interdimensionalcage", "jzaharcharm", "jzaharcoin", "jzaharstaff", "jzaharstatue",
            "nyarlathotepcharm", "nyarlathotepstatue", "oblivioncatalyst", "omothol_ring", "overworld_ring",
            "powerstone", "sealingkey", "shubniggurathcharm", "shubniggurathstatue", "silverkey",
            "sorawupgrade", "sordlupgrade", "soromtupgrade", "spiritaltar", "spirittablet", "transmutationgem",
            "unchainedportalanchor", "yogsothothcharm", "yogsothothstatue");

    private static RitualParticle particleFor(String path) {
        String key = path.toLowerCase(java.util.Locale.ROOT);
        if (PARTICLE_PE_STREAM.contains(key)) {
            return RitualParticle.PE_STREAM;
        }
        if (PARTICLE_SMOKE_PILLARS.contains(key)) {
            return RitualParticle.SMOKE_PILLARS;
        }
        if (PARTICLE_GLYPHS.contains(key)) {
            return RitualParticle.GLYPHS;
        }
        if (PARTICLE_SPRINKLER.contains(key)) {
            return RitualParticle.SPRINKLER;
        }
        if (PARTICLE_ITEM_SMOKE.contains(key)) {
            return RitualParticle.ITEM_SMOKE_COMBO;
        }
        return RitualParticle.ITEM;
    }

    private static void register(NecronomiconRitual ritual) {
        ritual.setRitualParticle(particleFor(ritual.getId().getPath()));
        RitualRegistry.instance().register(ritual);
    }

    @Nullable
    private static ResourceLocation dim(@Nullable String path) {
        return path == null ? null : RitualEffects.id(path);
    }

    private static List<Offering> offerings(Offering... offerings) {
        return List.of(offerings);
    }

    /**
     * 原作那三条 AoE 腐化仪式的供品：四份腐肉夹三瓶药水，最后一格火药。
     * 原作的写法是 {@code PotionUtils.addPotionToItemStack(new ItemStack(Items.POTIONITEM), PotionTypes.WATER)}，
     * 但仪式判定走 {@code APIUtils.areStacksEqual(stack1, stack2)}（不带 NBT 的重载），
     * 只比 item + damage，而药水种类在 1.12 是写在 NBT 上、damage 恒为 0 ——
     * 所以<b>任意普通药水都算数</b>，喷溅/滞留药水因为 item 不同才不行。
     */
    private static List<Offering> fleshPotionOfferings(String flesh) {
        return offerings(of(flesh), Offering.potion(), of(flesh), Offering.potion(),
                of(flesh), Offering.potion(), of(flesh), of("minecraft:gunpowder"));
    }

    private static List<String> dyes() {
        return List.of("minecraft:white_dye", "minecraft:orange_dye", "minecraft:magenta_dye",
                "minecraft:light_blue_dye", "minecraft:yellow_dye", "minecraft:lime_dye",
                "minecraft:pink_dye", "minecraft:gray_dye", "minecraft:light_gray_dye",
                "minecraft:cyan_dye", "minecraft:purple_dye", "minecraft:blue_dye",
                "minecraft:brown_dye", "minecraft:green_dye", "minecraft:red_dye",
                "minecraft:black_dye");
    }

    // ---------------------------------------------------------------- 环境仪式辅助

    /** 暗黑之地系群系（原作 BiomeDarklands 全家，落到本仓的四个子群系）。 */
    /**
     * 腐化仪式能下手的原版群系（原作 {@code canCompleteRitual} 认的是 Plains / Hills / Forest / Ice Mountains
     * 这些 1.12 群系类，1.21 拆成了下面这些具体群系）。
     */
    static final String[] CORRUPTIBLE_BIOMES = {"minecraft:plains", "minecraft:sunflower_plains",
            "minecraft:forest", "minecraft:flower_forest", "minecraft:birch_forest",
            "minecraft:dark_forest", "minecraft:windswept_hills", "minecraft:windswept_gravelly_hills",
            "minecraft:wooded_hills", "minecraft:snowy_peaks"};

    static final String[] DARKLANDS_BIOMES = {            "darklands_plains", "darklands_forest", "darklands_hills", "darklands_mountains"};

    /** 恐惧之地系群系。 */
    static final String[] DREADLANDS_BIOMES = {"dreadlands"};

    /** 沼泽（原作 SWAMPLAND / MUTATED_SWAMPLAND）。 */
    static final String[] SWAMP_BIOMES = {"minecraft:swamp", "minecraft:mangrove_swamp"};

    /**
     * 净化仪式的方块改写表（原作 {@code NecronomiconCleansingRitual#completeRitualServer} 里那 21 组：
     * 暗石系全家 → 主世界对应方块，黑地橡木全家 → 橡木全家，深渊镍矿 → 铁矿）。
     */
    private static final String[] CLEANSING_PAIRS = {
            "abyssalcraft:darkstone", "minecraft:stone",
            "abyssalcraft:darkstone_cobblestone", "minecraft:cobblestone",
            "abyssalcraft:darkstone_brick", "minecraft:stone_bricks",
            "abyssalcraft:chiseled_darkstone_brick", "minecraft:chiseled_stone_bricks",
            "abyssalcraft:cracked_darkstone_brick", "minecraft:cracked_stone_bricks",
            "abyssalcraft:glowing_darkstone_bricks", "minecraft:chiseled_stone_bricks",
            "abyssalcraft:darklands_oak_leaves", "minecraft:oak_leaves",
            "abyssalcraft:darklands_oak_log", "minecraft:oak_log",
            "abyssalcraft:abyssalnite_ore", "minecraft:iron_ore",
            "abyssalcraft:darkstone_cobblestone_wall", "minecraft:cobblestone_wall",
            "abyssalcraft:ritual_altar_darkstone", "abyssalcraft:ritual_altar",
            "abyssalcraft:ritual_pedestal_darkstone", "abyssalcraft:ritual_pedestal",
            "abyssalcraft:darkstone_brick_slab", "minecraft:stone_brick_slab",
            "abyssalcraft:darkstone_cobblestone_slab", "minecraft:cobblestone_slab",
            "abyssalcraft:darkstone_slab", "minecraft:smooth_stone_slab",
            "abyssalcraft:darkstone_brick_stairs", "minecraft:stone_brick_stairs",
            "abyssalcraft:darkstone_cobblestone_stairs", "minecraft:cobblestone_stairs",
            "abyssalcraft:darklands_oak_planks", "minecraft:oak_planks",
            "abyssalcraft:darklands_oak_stairs", "minecraft:oak_stairs",
            "abyssalcraft:darklands_oak_slab", "minecraft:oak_slab",
            "abyssalcraft:darklands_oak_fence", "minecraft:oak_fence"};

    private static java.util.Map<net.minecraft.world.level.block.Block, net.minecraft.world.level.block.Block>
            mapOf(String... pairs) {
        java.util.Map<net.minecraft.world.level.block.Block, net.minecraft.world.level.block.Block> map =
                new java.util.HashMap<>();
        for (int i = 0; i + 1 < pairs.length; i += 2) {
            var from = net.minecraft.core.registries.BuiltInRegistries.BLOCK
                    .getOptional(ResourceLocation.parse(pairs[i]));
            var to = net.minecraft.core.registries.BuiltInRegistries.BLOCK
                    .getOptional(ResourceLocation.parse(pairs[i + 1]));
            if (from.isPresent() && to.isPresent()) {
                map.put(from.get(), to.get());
            }
        }
        return map;
    }

    /** 暗黑之地群系净化后的目标群系（原作 BiomeUtil.updateBiome 的映射）。 */
    @Nullable
    private static net.minecraft.core.Holder<net.minecraft.world.level.biome.Biome> cleanedBiome(
            net.minecraft.server.level.ServerLevel level,
            net.minecraft.core.Holder<net.minecraft.world.level.biome.Biome> current) {
        if (RitualClimate.is(current, "darklands_plains")) {
            return RitualClimate.vanityBiome(level, "minecraft:plains");
        }
        if (RitualClimate.is(current, "darklands_forest")) {
            return RitualClimate.vanityBiome(level, "minecraft:forest");
        }
        if (RitualClimate.is(current, "darklands_hills")) {
            return RitualClimate.vanityBiome(level, "minecraft:windswept_hills");
        }
        if (RitualClimate.is(current, "darklands_mountains")) {
            return RitualClimate.vanityBiome(level, "minecraft:snowy_peaks");
        }
        return null;
    }

    /** 祭坛周围 {@code ±radius} 内是否存在满足条件的群系（原作 {@code canCompleteRitual} 的扫描）。 */
    private static boolean hasBiomeWithin(net.minecraft.server.level.ServerLevel level,
                                          net.minecraft.core.BlockPos pos, int radius,
                                          java.util.function.Predicate<net.minecraft.core.Holder<
                                                  net.minecraft.world.level.biome.Biome>> test) {
        int y = pos.getY();
        for (int dx = -radius; dx <= radius; dx += 2) {
            for (int dz = -radius; dz <= radius; dz += 2) {
                if (test.test(level.getBiome(new net.minecraft.core.BlockPos(
                        pos.getX() + dx, y, pos.getZ() + dz)))) {
                    return true;
                }
            }
        }
        return false;
    }

    /** 治疫仪式要找的「替换群系」：附近第一个既不是恐惧之地、也不是 purged 的群系。 */
    @Nullable
    private static net.minecraft.core.Holder<net.minecraft.world.level.biome.Biome> replacementBiome(
            net.minecraft.server.level.ServerLevel level, net.minecraft.core.BlockPos pos) {
        int y = pos.getY();
        for (int dx = -24; dx <= 24; dx += 2) {
            for (int dz = -24; dz <= 24; dz += 2) {
                var holder = level.getNoiseBiome((pos.getX() + dx) >> 2, y >> 2, (pos.getZ() + dz) >> 2);
                if (!RitualClimate.is(holder, DREADLANDS_BIOMES) && !RitualClimate.is(holder, "purged")) {
                    return holder;
                }
            }
        }
        return null;
    }

    /** 恐惧瘟疫携带者：原作按 {@code dreadPlagueCarrierList} 里的实体 id 判定。 */
    private static boolean isPlagueCarrier(Entity entity, java.util.List<? extends String> carriers) {
        ResourceLocation id = net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE
                .getKey(entity.getType());
        return id != null && carriers.contains(id.toString());
    }

    /**
     * 侵染仪式里 1/3000 概率刷出的反物质湖（原作 {@code NecronomiconInfestingRitual} 直接调用
     * {@code WorldGenAntimatterLake}）：高度 {@code rand(40) + 40}，与珊瑚沼泽用的是同一套湖体算法。
     */
    private static void trySpawnAntimatterLake(net.minecraft.server.level.ServerLevel level,
                                               net.minecraft.core.BlockPos column) {
        var fluid = net.minecraft.core.registries.BuiltInRegistries.BLOCK
                .getOptional(ResourceLocation.fromNamespaceAndPath(AbyssalCraft.MOD_ID, "liquid_antimatter"));
        if (fluid.isEmpty()) {
            return;
        }
        int centerY = 40 + level.random.nextInt(40);
        var origin = new net.minecraft.core.BlockPos(column.getX(), centerY, column.getZ());
        com.shinoow.abyssalcraft.common.worldgen.ACLegacyTerrain.placeLake(level, level.random, origin,
                fluid.get().defaultBlockState());
    }

    private static void depthArmor(String path, String result, String base) {
        add(path, 1, ABYSSAL_WASTELAND, 300F,
                offerings(of("abyssalcraft:ccluster9"), of("abyssalcraft:ccluster9"),
                        of("abyssalcraft:coralium_gem"), of("minecraft:vine"),
                        of("minecraft:lily_pad"), of("abyssalcraft:transmutation_gem"),
                        of("abyssalcraft:shoggoth_flesh_abyssalwasteland")),
                List.of("abyssalcraft:" + base),
                give("abyssalcraft:" + result));
    }

    private static void statue(String path, String statue, String flesh) {
        add(path, 4, null, 20000F,
                offerings(of(flesh), of(flesh), of(flesh), of(flesh), of(flesh),
                        of("abyssalcraft:abyssal_wasteland_essence"),
                        of("abyssalcraft:dreadlands_essence"),
                        of("abyssalcraft:omothol_essence")),
                List.of("abyssalcraft:monolithstone"),
                place(statue));
    }

    private static void charm(String path, String charmId, String dye) {
        List<Offering> offers = new ArrayList<>(8);
        for (int i = 0; i < 8; i++) {
            offers.add(of(dye));
        }
        add(path, 4, null, 2000F, offers, List.of("abyssalcraft:charm"), give(charmId));
    }

    // ------------------------------------------------------------------ 效果片段

    private static RitualAction give(String itemId) {
        return (level, pos, player, sacrifice) -> {
            ItemStack result = RitualEffects.stackOrAir(itemId);
            if (!result.isEmpty()) {
                RitualEffects.give(level, pos, player, result);
            }
        };
    }

    private static RitualAction place(String blockId) {
        return (level, pos, player, sacrifice) -> RitualEffects.place(level, pos, blockId);
    }

    private static RitualAction summon(String entityId, int count) {
        return (level, pos, player, sacrifice) -> {
            RitualEffects.spawn(level, pos, entityId, count);
            // 原作 RitualEvent.Post 里按仪式类型补的登场台词
            if (!ACConfig.SHOW_BOSS_DIALOGS.get()) {
                return;
            }
            switch (entityId) {
                case "dragon_boss" -> BossDialog.asorah(level, Component.translatable("message.asorah.spawn"));
                case "sacthoth" -> BossDialog.sacthoth(level, Component.translatable("message.sacthoth.spawn.1"));
                default -> { }
            }
        };
    }

    /**
     * J'zahar 重生（原作 {@code NecronomiconRespawnJzaharRitual}）。
     * <p>
     * 原作效果只有三件事：把整座神殿按 {@code (4, 53, 7)} 重新生成一遍、校验该处祭坛配得上 4 级仪式、
     * 以 J'zahar 的口吻向全服广播一句 {@code message.jzahar.respawn}。
     * 神殿里自带 J'zahar 生成方块，所以「重生 Boss」是由结构本身完成的 —— 这里不做任何额外召唤，
     * 否则打死一次再施法会凭空多出一只。
     */
    private static RitualAction respawnJzahar() {
        return (level, pos, player, sacrifice) -> {
            boolean placed = ACJzaharTemple.generate(level, pos);
            if (ACConfig.SHOW_BOSS_DIALOGS.get()) {
                BossDialog.jzahar(level, Component.translatable("message.jzahar.respawn",
                        Component.literal(player.getName().getString())));
            }
            if (!placed) {
                AbyssalCraft.LOGGER.warn("[JZAHAR] 复活仪式没放下神殿：地形太低 @ {}", pos);
            }
        };
    }
}
