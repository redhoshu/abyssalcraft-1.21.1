package com.shinoow.abyssalcraft.common.debug;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.shinoow.abyssalcraft.api.knowledge.IResearchItem;
import com.shinoow.abyssalcraft.api.knowledge.KnowledgeType;
import com.shinoow.abyssalcraft.api.knowledge.ResearchRegistry;
import com.shinoow.abyssalcraft.api.knowledge.UnlockCondition;
import com.shinoow.abyssalcraft.api.knowledge.UnlockType;
import com.shinoow.abyssalcraft.common.knowledge.PlayerKnowledge;
import com.shinoow.abyssalcraft.registry.ACResearch;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

/**
 * 第 95 批探针（{@code -Presearch95probe=true}）：死灵之书研究条目 + 解锁条件引擎。
 * <p>
 * 验证四件事：①条目数与 id 唯一性（原作 44 条）；②每条条件里的实体/群系/维度 id 都真实存在；
 * ③七种条件形态（单/任一/全部/谓词/群系/维度/书）的判定行为与原作处理器一致；
 * ④两个特殊条目（DEFAULT 恒解锁、ALWAYS_LOCKED 恒锁）与结构默认引用。
 */
@EventBusSubscriber
public final class Research95Probe {

    private static final int[] OK = {0};
    private static final int[] BAD = {0};
    private static final String TAG = "[T95] ";

    private Research95Probe() {}

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        if (!Boolean.getBoolean("abyssalcraft.research95probe")) {
            return;
        }
        MinecraftServer server = event.getServer();
        FakePlayer player = FakePlayerFactory.getMinecraft(server.overworld());

        registry();
        ids(server);
        behaviour(player);
        specials(player);

        System.out.println(TAG + "===== checked=" + OK[0] + " diff=" + BAD[0] + " =====");
    }

    // ------------------------------------------------------------ 1. 注册表

    private static void registry() {
        List<IResearchItem> all = ResearchRegistry.instance().getResearchItems();
        check("registered 44", all.size() == 44, "" + all.size());

        Set<ResourceLocation> ids = new HashSet<>();
        boolean unique = true;
        for (IResearchItem item : all) {
            unique &= ids.add(item.getID());
        }
        check("ids unique", unique, "" + ids.size());

        boolean levelZero = true;
        boolean costZero = true;
        boolean baseType = true;
        for (IResearchItem item : all) {
            if (item == ACResearch.DEFAULT || item == ACResearch.ALWAYS_LOCKED) {
                continue;
            }
            levelZero &= item.getRequiredLevel() == 0;
            costZero &= item.getPointsCost() == 0;
            baseType &= item.getType() == KnowledgeType.BASE;
        }
        check("required level 0", levelZero, "some entry has non-zero level");
        check("points cost 0", costZero, "some entry has non-zero cost");
        check("knowledge type BASE", baseType, "some entry is not BASE");

        // 42 条真实条目 = 44 - 2 条特殊
        int real = 0;
        int conditions = 0;
        for (IResearchItem item : all) {
            if (item == ACResearch.DEFAULT || item == ACResearch.ALWAYS_LOCKED) {
                continue;
            }
            real++;
            conditions += item.getUnlockConditions().size();
        }
        check("42 real entries", real == 42, "" + real);
        check("one condition each", conditions == 42, "" + conditions);
    }

    // ------------------------------------------------------------ 2. 引用的 id 是否真实存在

    private static void ids(MinecraftServer server) {
        var biomes = server.registryAccess().registryOrThrow(Registries.BIOME);
        Set<String> dimensions = new HashSet<>();
        for (ResourceKey<Level> key : server.levelKeys()) {
            dimensions.add(key.location().toString());
        }

        int entityRefs = 0;
        int biomeRefs = 0;
        int dimensionRefs = 0;
        boolean entitiesOk = true;
        boolean biomesOk = true;
        boolean dimensionsOk = true;
        String firstBadEntity = "";
        String firstBadBiome = "";
        String firstBadDimension = "";

        for (IResearchItem item : ResearchRegistry.instance().getResearchItems()) {
            for (UnlockCondition condition : item.getUnlockConditions()) {
                if (condition.type() == UnlockType.ENTITY) {
                    for (String id : entityIds(condition.key())) {
                        entityRefs++;
                        boolean exists = ResourceLocation.tryParse(id) != null
                                && BuiltInRegistries.ENTITY_TYPE.containsKey(ResourceLocation.parse(id));
                        if (!exists && entitiesOk) {
                            entitiesOk = false;
                            firstBadEntity = id;
                        }
                    }
                } else if (condition.type() == UnlockType.BIOME) {
                    for (String id : condition.keys()) {
                        biomeRefs++;
                        boolean exists = ResourceLocation.tryParse(id) != null
                                && biomes.containsKey(ResourceLocation.parse(id));
                        if (!exists && biomesOk) {
                            biomesOk = false;
                            firstBadBiome = id;
                        }
                    }
                } else if (condition.type() == UnlockType.DIMENSION) {
                    dimensionRefs++;
                    if (!dimensions.contains(condition.key()) && dimensionsOk) {
                        dimensionsOk = false;
                        firstBadDimension = condition.key();
                    }
                }
            }
        }

        check("entity ids exist", entitiesOk, firstBadEntity);
        check("biome ids exist", biomesOk, firstBadBiome);
        check("dimension ids exist", dimensionsOk, firstBadDimension);
        log("refs entity=" + entityRefs + " biome=" + biomeRefs + " dimension=" + dimensionRefs);
    }

    private static List<String> entityIds(String key) {
        if (key.startsWith("all:")) {
            return List.of(key.substring(4).split(","));
        }
        if (key.startsWith("any:")) {
            return List.of(key.substring(4).split(","));
        }
        if (key.startsWith("iface:")) {
            return List.of();
        }
        return List.of(key);
    }

    // ------------------------------------------------------------ 3. 判定行为

    private static void behaviour(FakePlayer player) {
        // 群系：任一子群系
        check("darklands locked", !unlocked(ACResearch.DARKLANDS, player), "unlocked without trigger");
        PlayerKnowledge k = fresh(player);
        k.trigger(UnlockType.BIOME, "abyssalcraft:darklands_forest");
        check("darklands forest", unlocked(ACResearch.DARKLANDS, player), "forest did not unlock");
        fresh(player).trigger(UnlockType.BIOME, "abyssalcraft:darklands_mountains");
        check("darklands mountains", unlocked(ACResearch.DARKLANDS, player), "mountains did not unlock");

        PlayerKnowledge other = fresh(player);
        other.trigger(UnlockType.BIOME, "minecraft:plains");
        check("darklands rejects plains", !unlocked(ACResearch.DARKLANDS, player), "plains unlocked darklands");

        fresh(player).trigger(UnlockType.BIOME, "abyssalcraft:cor_swamp");
        check("coralium swamp", unlocked(ACResearch.CORALIUM_INFESTED_SWAMP, player), "cor_swamp did not unlock");
        check("coralium biomes", unlocked(ACResearch.CORALIUM_BIOMES, player), "cor_swamp did not unlock biomes");

        // 维度
        fresh(player).trigger(UnlockType.DIMENSION, "minecraft:the_nether");
        check("nether", unlocked(ACResearch.NETHER, player), "nether did not unlock");
        check("nether not abyssal", !unlocked(ACResearch.ABYSSAL_WASTELAND, player), "nether unlocked wasteland");

        fresh(player).trigger(UnlockType.DIMENSION, "abyssalcraft:omothol");
        check("omothol", unlocked(ACResearch.OMOTHOL, player), "omothol did not unlock");

        // 单实体
        fresh(player).trigger(UnlockType.ENTITY, "abyssalcraft:abyssal_zombie");
        check("abyssal zombie", unlocked(ACResearch.ABYSSAL_ZOMBIE, player), "did not unlock");
        check("ghoul still locked", !unlocked(ACResearch.GHOUL, player), "ghoul unlocked by zombie");

        // 任一实体
        fresh(player).trigger(UnlockType.ENTITY, "abyssalcraft:shadow_monster");
        check("shadow mobs any", unlocked(ACResearch.SHADOW_MOBS, player), "single shadow did not unlock group");
        check("shadow beast locked", !unlocked(ACResearch.SHADOW_BEAST, player), "beast unlocked by monster");

        // 强制全部实体
        PlayerKnowledge bosses = fresh(player);
        bosses.trigger(UnlockType.ENTITY, "abyssalcraft:dragon_boss");
        bosses.trigger(UnlockType.ENTITY, "abyssalcraft:chagaroth");
        bosses.trigger(UnlockType.ENTITY, "abyssalcraft:jzahar");
        check("all bosses partial", !unlocked(ACResearch.KILLED_ALL_BOSSES, player), "3/4 already unlocked");
        bosses.trigger(UnlockType.ENTITY, "abyssalcraft:sacthoth");
        check("all bosses full", unlocked(ACResearch.KILLED_ALL_BOSSES, player), "4/4 did not unlock");

        // 实体类谓词：恐惧
        fresh(player).trigger(UnlockType.ENTITY, "abyssalcraft:dreadling");
        check("dread class", unlocked(ACResearch.DREAD_MOB, player), "dreadling did not unlock dread_mob");
        fresh(player).trigger(UnlockType.ENTITY, "abyssalcraft:ghoul");
        check("dread rejects ghoul", !unlocked(ACResearch.DREAD_MOB, player), "ghoul unlocked dread_mob");

        // 实体类谓词：反物质
        fresh(player).trigger(UnlockType.ENTITY, "abyssalcraft:anti_zombie");
        check("anti class", unlocked(ACResearch.ANTI_MOB, player), "anti_zombie did not unlock anti_mob");
        fresh(player).trigger(UnlockType.ENTITY, "abyssalcraft:abyssal_zombie");
        check("anti rejects abyssal", !unlocked(ACResearch.ANTI_MOB, player), "abyssal zombie unlocked anti_mob");

        // 实体类谓词：邪恶动物 / 恶魔动物 / 修格斯
        fresh(player).trigger(UnlockType.ENTITY, "abyssalcraft:evil_cow");
        check("evil animal class", unlocked(ACResearch.EVIL_ANIMAL, player), "evil_cow did not unlock");
        fresh(player).trigger(UnlockType.ENTITY, "abyssalcraft:evil_pig");
        check("evil animal rejects pig ok", unlocked(ACResearch.EVIL_ANIMAL, player), "evil_pig did not unlock");
        fresh(player).trigger(UnlockType.ENTITY, "abyssalcraft:demon_cow");
        check("demon animal class", unlocked(ACResearch.DEMON_ANIMAL, player), "demon_cow did not unlock");
        fresh(player).trigger(UnlockType.ENTITY, "abyssalcraft:lesser_shoggoth");
        check("shoggoth class", unlocked(ACResearch.SHOGGOTH, player), "lesser_shoggoth did not unlock");
        fresh(player).trigger(UnlockType.ENTITY, "abyssalcraft:abyssal_zombie");
        check("shoggoth rejects zombie", !unlocked(ACResearch.SHOGGOTH, player), "zombie unlocked shoggoth");

        // 书卷条件：原作 type -1 恒 true
        fresh(player);
        check("book always true", unlocked(ACResearch.ABYSSAL_WASTELAND_NECRO, player), "book condition blocked");
        check("book 4 always true", unlocked(ACResearch.ABYSSALNOMICON, player), "book 4 condition blocked");
    }

    // ------------------------------------------------------------ 4. 特殊条目 + 结构引用

    private static void specials(FakePlayer player) {
        check("default level -1", ACResearch.DEFAULT.getRequiredLevel() == -1,
                "" + ACResearch.DEFAULT.getRequiredLevel());
        check("default unlocked", unlocked(ACResearch.DEFAULT, player), "default is locked");
        check("locked level -2", ACResearch.ALWAYS_LOCKED.getRequiredLevel() == -2,
                "" + ACResearch.ALWAYS_LOCKED.getRequiredLevel());
        check("locked never", !unlocked(ACResearch.ALWAYS_LOCKED, player), "always locked unlocked");

        check("archway uses default",
                new com.shinoow.abyssalcraft.common.structure.ArchwayStructure().getResearchItem()
                        == ACResearch.DEFAULT, "archway points elsewhere");
        check("basic uses default",
                new com.shinoow.abyssalcraft.common.structure.BasicStructure().getResearchItem()
                        == ACResearch.DEFAULT, "basic points elsewhere");
        check("totem uses default",
                new com.shinoow.abyssalcraft.common.structure.TotemPoleStructure().getResearchItem()
                        == ACResearch.DEFAULT, "totem points elsewhere");
    }

    // ------------------------------------------------------------ 工具

    /** 换一份干净的知识数据（同一 FakePlayer 反复用，省得造一堆假玩家）。 */
    private static PlayerKnowledge fresh(FakePlayer player) {
        player.setData(com.shinoow.abyssalcraft.registry.ACDataAttachments.KNOWLEDGE, new PlayerKnowledge());
        return PlayerKnowledge.of(player);
    }

    private static boolean unlocked(IResearchItem item, FakePlayer player) {
        PlayerKnowledge knowledge = PlayerKnowledge.of(player);
        for (UnlockCondition condition : item.getUnlockConditions()) {
            if (!knowledge.isUnlocked(condition, player)) {
                return false;
            }
        }
        return true;
    }

    private static void check(String name, boolean ok, String actual) {
        if (ok) {
            OK[0]++;
        } else {
            BAD[0]++;
            System.out.println(TAG + "[DIFF] " + name + " actual=" + actual);
        }
    }

    private static void log(String message) {
        System.out.println(TAG + message);
    }
}
