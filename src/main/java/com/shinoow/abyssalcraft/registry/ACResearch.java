package com.shinoow.abyssalcraft.registry;

import com.shinoow.abyssalcraft.AbyssalCraft;
import com.shinoow.abyssalcraft.api.knowledge.IResearchItem;
import com.shinoow.abyssalcraft.api.knowledge.ResearchItem;
import com.shinoow.abyssalcraft.api.knowledge.ResearchRegistry;
import com.shinoow.abyssalcraft.api.knowledge.UnlockCondition;
import net.minecraft.resources.ResourceLocation;

/**
 * 内置研究条目（对应原作 {@code common/CommonProxy#initResearchItems}）。
 * <p>
 * 原作一共 44 条：{@code DEFAULT}（恒解锁）与 {@code ALWAYS_LOCKED}（恒锁，requiredLevel=-2）
 * 两条特殊条目，加上 42 条真实条目。这里逐条照抄——名称（翻译键 {@code ac.research.<name>}）、
 * id、条件全部与原作一致；只有「实体 / 群系 / 维度」的 id 按 1.21.1 本仓命名空间改写
 * （原作 {@code abyssalzombie} → 本仓 {@code abyssal_zombie} 等，注册名差异不改）。
 * <p>
 * 原作所有条目的 requiredLevel 都是 0、cost 都是 0、KnowledgeType 都是 BASE，
 * 这里同样如此——之前几版给部分条目自造的 level/cost/分支已全部抹平。
 */
public final class ACResearch {

    // ---------------------------------------------------------------- 群系组

    /** 原作 {@code IDarklandsBiome}：本仓拆成 4 个子群系。 */
    public static final String[] DARKLANDS_BIOMES = {
            "abyssalcraft:darklands_plains", "abyssalcraft:darklands_forest",
            "abyssalcraft:darklands_hills", "abyssalcraft:darklands_mountains"};

    /** 原作 {@code IAbyssalWastelandBiome} + {@code coralium_infested_swamp}。 */
    public static final String[] ABYSSAL_BIOMES = {
            "abyssalcraft:abyssal_wasteland", "abyssalcraft:abyssal_desert",
            "abyssalcraft:abyssal_plateau", "abyssalcraft:abyssal_swamp",
            "abyssalcraft:coralium_lake", "abyssalcraft:cor_swamp"};

    // ---------------------------------------------------------------- 特殊条目

    /** 原作 {@code ResearchItems.DEFAULT}：恒解锁的占位条目（结构等默认引用它）。 */
    public static final IResearchItem DEFAULT = register(
            new ResearchItem("", -1, id("default")).conditions(UnlockCondition.always()));

    /** 原作 {@code ResearchItems.ALWAYS_LOCKED}：requiredLevel=-2，永远锁着。 */
    public static final IResearchItem ALWAYS_LOCKED = register(
            new ResearchItem("", -2, id("locked")).conditions(UnlockCondition.impossible()));

    // ---------------------------------------------------------------- 群系条件

    public static final IResearchItem DARKLANDS = register(
            new ResearchItem("darklands", 0, id("darklands"))
                    .conditions(UnlockCondition.biome(DARKLANDS_BIOMES)));

    public static final IResearchItem CORALIUM_INFESTED_SWAMP = register(
            new ResearchItem("coralium_infused_swamp", 0, id("coralium_infused_swamp"))
                    .conditions(UnlockCondition.biome("abyssalcraft:cor_swamp")));

    public static final IResearchItem CORALIUM_BIOMES = register(
            new ResearchItem("coralium_biomes", 0, id("coralium_biomes"))
                    .conditions(UnlockCondition.biome(ABYSSAL_BIOMES)));

    // ---------------------------------------------------------------- 维度条件

    public static final IResearchItem ABYSSAL_WASTELAND = register(
            new ResearchItem("abyssal_wasteland", 0, id("abyssal_wasteland"))
                    .conditions(UnlockCondition.dimension("abyssalcraft:abyssal_wasteland")));

    public static final IResearchItem DREADLANDS = register(
            new ResearchItem("dreadlands", 0, id("dreadlands"))
                    .conditions(UnlockCondition.dimension("abyssalcraft:dreadlands")));

    public static final IResearchItem OMOTHOL = register(
            new ResearchItem("omothol", 0, id("omothol"))
                    .conditions(UnlockCondition.dimension("abyssalcraft:omothol")));

    public static final IResearchItem DARK_REALM = register(
            new ResearchItem("dark_realm", 0, id("dark_realm"))
                    .conditions(UnlockCondition.dimension("abyssalcraft:dark_realm")));

    /** 原作 {@code DimensionCondition(-1)}：下界。 */
    public static final IResearchItem NETHER = register(
            new ResearchItem("nether", 0, id("nether"))
                    .conditions(UnlockCondition.dimension("minecraft:the_nether")));

    // ---------------------------------------------------------------- 实体条件

    public static final IResearchItem ABYSSAL_ZOMBIE = register(
            new ResearchItem("abyssal_zombie", 0, id("abyssal_zombie"))
                    .conditions(UnlockCondition.entity("abyssalcraft:abyssal_zombie")));

    public static final IResearchItem DEPTHS_GHOUL = register(
            new ResearchItem("depths_ghoul", 0, id("depths_ghoul"))
                    .conditions(UnlockCondition.entity("abyssalcraft:depths_ghoul")));

    /** 原作 {@code shadowboss}。 */
    public static final IResearchItem SACTHOTH = register(
            new ResearchItem("sacthoth", 0, id("sacthoth"))
                    .conditions(UnlockCondition.entity("abyssalcraft:sacthoth")));

    public static final IResearchItem SHADOW_MOBS = register(
            new ResearchItem("shadow_mobs", 0, id("shadow_mobs"))
                    .conditions(UnlockCondition.entityAny("abyssalcraft:shadow_creature",
                            "abyssalcraft:shadow_monster", "abyssalcraft:shadow_beast")));

    public static final IResearchItem SHADOW_CREATURE = register(
            new ResearchItem("shadow_creature", 0, id("shadow_creature"))
                    .conditions(UnlockCondition.entity("abyssalcraft:shadow_creature")));

    public static final IResearchItem SHADOW_MONSTER = register(
            new ResearchItem("shadow_monster", 0, id("shadow_monster"))
                    .conditions(UnlockCondition.entity("abyssalcraft:shadow_monster")));

    public static final IResearchItem SHADOW_BEAST = register(
            new ResearchItem("shadow_beast", 0, id("shadow_beast"))
                    .conditions(UnlockCondition.entity("abyssalcraft:shadow_beast")));

    /** 原作 {@code gskeleton}。 */
    public static final IResearchItem SKELETON_GOLIATH = register(
            new ResearchItem("skeleton_goliath", 0, id("skeleton_goliath"))
                    .conditions(UnlockCondition.entity("abyssalcraft:skeleton_goliath")));

    /** 原作 {@code dragonminion}。 */
    public static final IResearchItem SPECTRAL_DRAGON = register(
            new ResearchItem("spectral_dragon", 0, id("spectral_dragon"))
                    .conditions(UnlockCondition.entity("abyssalcraft:dragon_minion")));

    public static final IResearchItem OMOTHOL_GHOUL = register(
            new ResearchItem("omothol_ghoul", 0, id("omothol_ghoul"))
                    .conditions(UnlockCondition.entity("abyssalcraft:omothol_ghoul")));

    public static final IResearchItem ELITE_DREAD_MOB = register(
            new ResearchItem("elite_dread_mob", 0, id("elite_dread_mob"))
                    .conditions(UnlockCondition.entityAny("abyssalcraft:dreadguard",
                            "abyssalcraft:greater_dread_spawn", "abyssalcraft:lesser_dreadbeast")));

    /** 原作 {@code EntityPredicateCondition(IDreadEntity)}。 */
    public static final IResearchItem DREAD_MOB = register(
            new ResearchItem("dread_mob", 0, id("dread_mob"))
                    .conditions(UnlockCondition.entityClass("dread")));

    /** 原作 {@code MandatoryMultiEntityCondition}：四只 Boss 必须全杀。 */
    public static final IResearchItem KILLED_ALL_BOSSES = register(
            new ResearchItem("kill_all_bosses", 0, id("kill_all_bosses"))
                    .conditions(UnlockCondition.entityAll("abyssalcraft:dragon_boss", "abyssalcraft:chagaroth",
                            "abyssalcraft:jzahar", "abyssalcraft:sacthoth")));

    /** 原作 {@code EntityPredicateCondition(IAntiEntity)}。 */
    public static final IResearchItem ANTI_MOB = register(
            new ResearchItem("anti_mob", 0, id("anti_mob"))
                    .conditions(UnlockCondition.entityClass("anti")));

    /** 原作 {@code EntityPredicateCondition(EntityEvilAnimal)}。 */
    public static final IResearchItem EVIL_ANIMAL = register(
            new ResearchItem("evil_animal", 0, id("evil_animal"))
                    .conditions(UnlockCondition.entityClass("evil_animal")));

    /** 原作 {@code EntityPredicateCondition(EntityShoggothBase)}。 */
    public static final IResearchItem SHOGGOTH = register(
            new ResearchItem("shoggoth", 0, id("shoggoth"))
                    .conditions(UnlockCondition.entityClass("shoggoth")));

    public static final IResearchItem SHUB_OFFSPRING = register(
            new ResearchItem("shub_offspring", 0, id("shub_offspring"))
                    .conditions(UnlockCondition.entity("abyssalcraft:shub_offspring")));

    public static final IResearchItem CORALIUM_INFESTED_SQUID = register(
            new ResearchItem("coralium_infested_squid", 0, id("coralium_infested_squid"))
                    .conditions(UnlockCondition.entity("abyssalcraft:coralium_squid")));

    public static final IResearchItem DREAD_SPAWN = register(
            new ResearchItem("dread_spawn", 0, id("dread_spawn"))
                    .conditions(UnlockCondition.entityAny("abyssalcraft:dread_spawn",
                            "abyssalcraft:greater_dread_spawn", "abyssalcraft:lesser_dreadbeast")));

    public static final IResearchItem DREADLING = register(
            new ResearchItem("dreadling", 0, id("dreadling"))
                    .conditions(UnlockCondition.entity("abyssalcraft:dreadling")));

    /** 原作 {@code EntityPredicateCondition(EntityDemonAnimal)}。 */
    public static final IResearchItem DEMON_ANIMAL = register(
            new ResearchItem("demon_animal", 0, id("demon_animal"))
                    .conditions(UnlockCondition.entityClass("demon_animal")));

    public static final IResearchItem SPAWN_OF_CHAGAROTH = register(
            new ResearchItem("spawn_of_chagaroth", 0, id("spawn_of_chagaroth"))
                    .conditions(UnlockCondition.entity("abyssalcraft:chagaroth_spawn")));

    public static final IResearchItem FIST_OF_CHAGAROTH = register(
            new ResearchItem("fist_of_chagaroth", 0, id("fist_of_chagaroth"))
                    .conditions(UnlockCondition.entity("abyssalcraft:chagaroth_fist")));

    public static final IResearchItem DREADGUARD = register(
            new ResearchItem("dreadguard", 0, id("dreadguard"))
                    .conditions(UnlockCondition.entity("abyssalcraft:dreadguard")));

    /** 原作 {@code jzaharminion}。 */
    public static final IResearchItem MINION_OF_THE_GATEKEEPER = register(
            new ResearchItem("minion_of_the_gatekeeper", 0, id("minion_of_the_gatekeeper"))
                    .conditions(UnlockCondition.entity("abyssalcraft:gatekeeper_minion")));

    public static final IResearchItem GHOUL = register(
            new ResearchItem("ghoul", 0, id("ghoul"))
                    .conditions(UnlockCondition.entity("abyssalcraft:ghoul")));

    public static final IResearchItem DREADED_GHOUL = register(
            new ResearchItem("dreaded_ghoul", 0, id("dreaded_ghoul"))
                    .conditions(UnlockCondition.entity("abyssalcraft:dreaded_ghoul")));

    public static final IResearchItem SHADOW_GHOUL = register(
            new ResearchItem("shadow_ghoul", 0, id("shadow_ghoul"))
                    .conditions(UnlockCondition.entity("abyssalcraft:shadow_ghoul")));

    // ---------------------------------------------------------------- 杂项条件

    public static final IResearchItem CORALIUM_PLAGUE = register(
            new ResearchItem("coralium_plague", 0, id("coralium_plague"))
                    .conditions(UnlockCondition.misc("coralium_plague")));

    public static final IResearchItem DREAD_PLAGUE = register(
            new ResearchItem("dread_plague", 0, id("dread_plague"))
                    .conditions(UnlockCondition.misc("dread_plague")));

    // ---------------------------------------------------------------- 书卷条件

    public static final IResearchItem ABYSSAL_WASTELAND_NECRO = register(
            new ResearchItem("abyssal_wasteland_necro", 0, id("abyssal_wasteland_necro"))
                    .conditions(UnlockCondition.book(1)));

    public static final IResearchItem DREADLANDS_NECRO = register(
            new ResearchItem("dreadlands_necro", 0, id("dreadlands_necro"))
                    .conditions(UnlockCondition.book(2)));

    public static final IResearchItem OMOTHOL_NECRO = register(
            new ResearchItem("omothol_necro", 0, id("omothol_necro"))
                    .conditions(UnlockCondition.book(3)));

    public static final IResearchItem ABYSSALNOMICON = register(
            new ResearchItem("abyssalnomicon", 0, id("abyssalnomicon"))
                    .conditions(UnlockCondition.book(4)));

    private ACResearch() {}

    public static void init() {
        AbyssalCraft.LOGGER.info("[AbyssalCraft] 已注册 {} 条死灵之书条目", ResearchRegistry.instance().getResearchItems().size());
    }

    private static IResearchItem register(IResearchItem item) {
        ResearchRegistry.instance().register(item);
        return item;
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(AbyssalCraft.MOD_ID, path);
    }
}
