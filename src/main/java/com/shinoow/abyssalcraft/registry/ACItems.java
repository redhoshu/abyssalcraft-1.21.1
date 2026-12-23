package com.shinoow.abyssalcraft.registry;

import com.shinoow.abyssalcraft.AbyssalCraft;
import com.shinoow.abyssalcraft.api.energy.AmplifierType;
import com.shinoow.abyssalcraft.api.energy.DeityType;
import com.shinoow.abyssalcraft.common.item.ItemACArmor;
import com.shinoow.abyssalcraft.common.item.ItemCharm;
import com.shinoow.abyssalcraft.common.material.ACArmorMaterials;
import com.shinoow.abyssalcraft.common.material.ACTiers;
import com.shinoow.abyssalcraft.common.item.ItemGatewayKey;
import com.shinoow.abyssalcraft.common.item.NecronomiconItem;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * 物品注册表。
 * <p>
 * 原版物品注册集中在 {@code init/ItemHandler}（约 46KB），物品类位于 {@code common/items}。
 * 1.21.1 需要为每个物品提供 {@code DataComponentMap}，食物走 {@code FoodProperties}。
 * <p>
 * 符咒命名在本移植里统一成「<神祇>_charm[_<增幅>]」，
 * 原作是 {@code cthulhucharm_range} 这类无下划线写法，语义一一对应。
 */
public final class ACItems {

    public static final DeferredRegister.Items ITEMS =
            DeferredRegister.createItems(AbyssalCraft.MOD_ID);

    /** 死灵之书（第 1 册）。原作按册分 4 本，后续随维度解锁逐步补齐。 */
    public static final DeferredItem<Item> NECRONOMICON =
            ITEMS.register("necronomicon", () -> new NecronomiconItem(new Item.Properties().stacksTo(1)));

    /** 水晶袋：36 格随身储物（9×4，正好贴满 crystalbag.png 的四行槽位）。 */
    public static final DeferredItem<com.shinoow.abyssalcraft.common.item.ItemStorageContainer> CRYSTAL_BAG =
            ITEMS.register("crystal_bag", () -> new com.shinoow.abyssalcraft.common.item.ItemStorageContainer(
                    new Item.Properties().stacksTo(1), 9, 4, 8, 17, 89, 143, 167, "crystalbag", 173,
                    ACItems::isCrystal, "tooltip.crystalbag"));

    /** 灵魂石板：5 格过滤器 + 三模式传输配置器（原作 ItemSpiritTablet / configurator）。 */
    public static final DeferredItem<com.shinoow.abyssalcraft.common.item.ItemSpiritTablet> SPIRIT_TABLET =
            ITEMS.register("spirit_tablet", () -> new com.shinoow.abyssalcraft.common.item.ItemSpiritTablet(
                    new Item.Properties()));

    /** 界门钥匙：对着传送门锚点使用，开启下一深渊维度。 */
    public static final DeferredItem<ItemGatewayKey> GATEWAY_KEY =
            ITEMS.register("gateway_key", () -> new ItemGatewayKey(new Item.Properties().stacksTo(1), 0));

    // ---------------------------------------------------------------- Boss 掉落与深渊材料
    // 这四个 Boss 的原作掉落物此前缺注册，导致战利品表只能留空；贴图直接取自 1.12.2 资源包。

    /** 恐惧碎片：恐惧系生物与查加罗斯的通用掉落。 */
    public static final DeferredItem<Item> DREAD_FRAGMENT =
            ITEMS.register("dread_fragment", () -> new Item(new Item.Properties()));

    /** 恐惧渊素碎片：守门人/大恐惧孽生/小恐惧兽掉落，可转化为恐惧锭。 */
    public static final DeferredItem<Item> DREADED_SHARD_OF_ABYSSALNITE =
            ITEMS.register("dreaded_shard_of_abyssalnite", () -> new Item(new Item.Properties()));

    /** 恐惧锭。 */
    public static final DeferredItem<Item> DREADIUM_INGOT =
            ITEMS.register("dreadium_ingot", () -> new Item(new Item.Properties()));

    /** 染疫界门钥匙：查加罗斯掉落，需在转化器中净化。 */
    public static final DeferredItem<Item> DREAD_PLAGUED_GATEWAY_KEY =
            ITEMS.register("dread_plagued_gateway_key", () -> new Item(new Item.Properties().stacksTo(1)));

    /** 深渊之眼：末尾之龙（阿索拉）掉落，升级界门钥匙所需。 */
    public static final DeferredItem<Item> EYE_OF_THE_ABYSS =
            // 原作走 ItemACBasic#addInformation 的专用分支，只给这一件加 "tooltip.eoa"。
            ITEMS.register("eye_of_the_abyss", () -> new Item(new Item.Properties().stacksTo(1)) {
                @Override
                public void appendHoverText(net.minecraft.world.item.ItemStack stack,
                                            net.minecraft.world.item.Item.TooltipContext context,
                                            List<net.minecraft.network.chat.Component> tooltip,
                                            net.minecraft.world.item.TooltipFlag flag) {
                    super.appendHoverText(stack, context, tooltip, flag);
                    tooltip.add(net.minecraft.network.chat.Component.translatable("tooltip.eoa")
                            .withStyle(net.minecraft.ChatFormatting.GRAY));
                }
            });

    /** 萨克索斯的噬魂之刃。 */
    public static final DeferredItem<Item> SACTHOTHS_SOUL_HARVESTING_BLADE =
            ITEMS.register("sacthoths_soul_harvesting_blade", () -> new net.minecraft.world.item.SwordItem(
                    net.minecraft.world.item.Tiers.NETHERITE,
                    new Item.Properties().rarity(Rarity.EPIC).fireResistant()
                            .attributes(net.minecraft.world.item.SwordItem.createAttributes(
                                    net.minecraft.world.item.Tiers.NETHERITE, 5, -2.4F))));

    /** 暗影碎片：暗影生物掉落。 */
    public static final DeferredItem<Item> SHADOW_FRAGMENT =
            ITEMS.register("shadow_fragment", () -> new Item(new Item.Properties()));

    /** 暗影宝石碎片。 */
    public static final DeferredItem<Item> SHADOW_GEM_SHARD =
            ITEMS.register("shadow_gem_shard", () -> new Item(new Item.Properties()));

    /** 暗影宝石。 */
    public static final DeferredItem<Item> SHADOW_GEM =
            ITEMS.register("shadow_gem", () -> new Item(new Item.Properties()));

    /** 湮灭碎片。 */
    /** 湮灭弹物品形态（原作 {@code ItemODB}：深红名字 + tooltip）。 */
    public static final DeferredItem<Item> OBLIVION_DEATHBOMB =
            ITEMS.registerItem("oblivion_deathbomb", properties -> new com.shinoow.abyssalcraft.common.item.ItemODB(
                    com.shinoow.abyssalcraft.registry.ACBlocks.OBLIVION_DEATHBOMB.get(), properties));
    public static final DeferredItem<Item> SHARD_OF_OBLIVION =
            ITEMS.register("shard_of_oblivion", () -> new Item(new Item.Properties()));

    // ---------------------------------------------------------------- 撕裂之杖家族
    // 原作 ItemHandler 里的四把 drainstaff（tier 0..3）与三枚精华，此前整族缺失。

    /** 撕裂之杖（普通，tier 0）：每次吸取 1 点。 */
    public static final DeferredItem<com.shinoow.abyssalcraft.common.item.ItemStaffOfRending> STAFF_OF_RENDING =
            ITEMS.register("staff_of_rending", () -> new com.shinoow.abyssalcraft.common.item.ItemStaffOfRending(
                    new Item.Properties(), 0));

    /** 荒原之海撕裂之杖（tier 1）。 */
    public static final DeferredItem<com.shinoow.abyssalcraft.common.item.ItemStaffOfRending> ABYSSAL_WASTELAND_STAFF_OF_RENDING =
            ITEMS.register("abyssal_wasteland_staff_of_rending",
                    () -> new com.shinoow.abyssalcraft.common.item.ItemStaffOfRending(new Item.Properties(), 1));

    /** 恐惧之地撕裂之杖（tier 2）。 */
    public static final DeferredItem<com.shinoow.abyssalcraft.common.item.ItemStaffOfRending> DREADLANDS_STAFF_OF_RENDING =
            ITEMS.register("dreadlands_staff_of_rending",
                    () -> new com.shinoow.abyssalcraft.common.item.ItemStaffOfRending(new Item.Properties(), 2));

    /** 奥莫托撕裂之杖（tier 3）。 */
    public static final DeferredItem<com.shinoow.abyssalcraft.common.item.ItemStaffOfRending> OMOTHOL_STAFF_OF_RENDING =
            ITEMS.register("omothol_staff_of_rending",
                    () -> new com.shinoow.abyssalcraft.common.item.ItemStaffOfRending(new Item.Properties(), 3));

    /** 荒原之海精华：撕裂之杖在荒原之海吸满 100 点后产出。 */
    public static final DeferredItem<Item> ABYSSAL_WASTELAND_ESSENCE =
            ITEMS.register("abyssal_wasteland_essence", () -> new Item(new Item.Properties()));

    /** 恐惧之地精华。 */
    public static final DeferredItem<Item> DREADLANDS_ESSENCE =
            ITEMS.register("dreadlands_essence", () -> new Item(new Item.Properties()));

    /** 奥莫托精华。 */
    public static final DeferredItem<Item> OMOTHOL_ESSENCE =
            ITEMS.register("omothol_essence", () -> new Item(new Item.Properties()));

    /** 仪式符咒（无神祇）：amp 为 null 的那枚负责「卸下」。 */
    public static final DeferredItem<ItemCharm> RITUAL_CHARM = charm("charm", null, null);
    public static final DeferredItem<ItemCharm> RITUAL_CHARM_RANGE = charm("charm_range", AmplifierType.RANGE, null);
    public static final DeferredItem<ItemCharm> RITUAL_CHARM_DURATION = charm("charm_duration", AmplifierType.DURATION, null);
    public static final DeferredItem<ItemCharm> RITUAL_CHARM_POWER = charm("charm_power", AmplifierType.POWER, null);

    /** 神祇符咒：键为注册名，供数据生成与调试命令遍历。 */
    private static final Map<String, DeferredItem<ItemCharm>> DEITY_CHARMS = new LinkedHashMap<>();

    /** 7 尊神祇 × （空 / 范围 / 连续 / 能量）。 */
    private static final Map<String, DeferredItem<ItemCharm>> DEITY_CHARM_TABLE = buildDeityCharms();

    private ACItems() {}

    private static Map<String, DeferredItem<ItemCharm>> buildDeityCharms() {
        Map<String, DeferredItem<ItemCharm>> table = new LinkedHashMap<>();
        for (DeityType deity : DeityType.values()) {
            String base = deity.getUnlocalizedName() + "_charm";
            table.put(base, charm(base, null, deity));
            table.put(base + "_range", charm(base + "_range", AmplifierType.RANGE, deity));
            table.put(base + "_duration", charm(base + "_duration", AmplifierType.DURATION, deity));
            table.put(base + "_power", charm(base + "_power", AmplifierType.POWER, deity));
        }
        DEITY_CHARMS.putAll(table);
        return table;
    }

    private static DeferredItem<ItemCharm> charm(String name,
                                                 @Nullable AmplifierType amplifier,
                                                 @Nullable DeityType deity) {
        return ITEMS.register(name, () -> new ItemCharm(
                new Item.Properties().rarity(Rarity.UNCOMMON), amplifier, deity));
    }

    /** 全部神祇符咒（28 枚），顺序固定：神祇 → 空/范围/连续/能量。 */
    public static List<DeferredItem<ItemCharm>> deityCharms() {
        return new ArrayList<>(DEITY_CHARMS.values());
    }

    /** 食尸鬼腐肉（原作 {@code ghoul_flesh}）：食尸鬼的固定掉落物。 */
    public static final DeferredItem<Item> GHOUL_FLESH = flesh("ghoul_flesh", 2, 0.1F);

    /** 深渊食尸鬼的腐肉。 */
    public static final DeferredItem<Item> ABYSSAL_GHOUL_FLESH = flesh("abyssal_ghoul_flesh", 2, 0.1F);

    /** 恐惧食尸鬼的腐肉。 */
    public static final DeferredItem<Item> DREADED_GHOUL_FLESH = flesh("dreaded_ghoul_flesh", 2, 0.1F);

    /** 奥莫索食尸鬼的腐肉（原作注册名就是 {@code omotholflesh}，无下划线）。 */
    public static final DeferredItem<Item> OMOTHOL_GHOUL_FLESH = flesh("omotholflesh", 3, 0.3F);

    /** 暗影食尸鬼的腐肉。 */
    public static final DeferredItem<Item> SHADOW_GHOUL_FLESH = flesh("shadow_ghoul_flesh", 2, 0.1F);

    /** 食尸鬼家族生成蛋。 */
    public static final DeferredItem<Item> GHOUL_SPAWN_EGG = spawnEgg("ghoul_spawn_egg",
            ACEntities.GHOUL, 0x6B6B57, 0x2E2E24);
    public static final DeferredItem<Item> DEPTHS_GHOUL_SPAWN_EGG = spawnEgg("depths_ghoul_spawn_egg",
            ACEntities.DEPTHS_GHOUL, 0x4C5A63, 0x1E262B);
    public static final DeferredItem<Item> DREADED_GHOUL_SPAWN_EGG = spawnEgg("dreaded_ghoul_spawn_egg",
            ACEntities.DREADED_GHOUL, 0x5B3A3A, 0x2A1A1A);
    public static final DeferredItem<Item> OMOTHOL_GHOUL_SPAWN_EGG = spawnEgg("omothol_ghoul_spawn_egg",
            ACEntities.OMOTHOL_GHOUL, 0x7A6E5A, 0x332C22);
    public static final DeferredItem<Item> SHADOW_GHOUL_SPAWN_EGG = spawnEgg("shadow_ghoul_spawn_egg",
            ACEntities.SHADOW_GHOUL, 0x2B2B33, 0x111116);
    public static final DeferredItem<Item> ABYSSAL_ZOMBIE_SPAWN_EGG = spawnEgg("abyssal_zombie_spawn_egg",
            ACEntities.ABYSSAL_ZOMBIE, 0x3E5B4A, 0x14251C);

    /** 珊瑚瘟疫腐肉（原作注册名 {@code corflesh}）：深渊僵尸掉落，食物 2 点。 */
    public static final DeferredItem<Item> CORALIUM_PLAGUED_FLESH =
            flesh("corflesh", 2, 0.1F);

    /** 珊瑚锭（原作 {@code coralium}）：深渊僵尸极低概率掉落，材料。 */
    public static final DeferredItem<Item> CORALIUM =
            ITEMS.register("coralium", () -> new Item(new Item.Properties()));

    /** 反物质系掉落物：反食尸鬼肉 / 腐烂反物质肉 / 反珊瑚瘟疫腐肉（原作都是 0 点食物）。 */
    public static final DeferredItem<Item> ANTI_GHOUL_FLESH = flesh("anti_ghoul_flesh", 0, 0.0F);
    public static final DeferredItem<Item> ROTTEN_ANTI_FLESH = flesh("antiflesh", 0, 0.0F);
    public static final DeferredItem<Item> ANTI_PLAGUED_FLESH = flesh("anticorflesh", 0, 0.0F);

    /** 反骨（原作 {@code antibone}）。 */
    public static final DeferredItem<Item> ANTI_BONE =
            ITEMS.register("antibone", () -> new Item(new Item.Properties()));

    public static final DeferredItem<Item> ANTI_GHOUL_SPAWN_EGG = spawnEgg("anti_ghoul_spawn_egg",
            ACEntities.ANTI_GHOUL, 0x9BB0C8, 0x2A3A4D);
    public static final DeferredItem<Item> ANTI_ZOMBIE_SPAWN_EGG = spawnEgg("anti_zombie_spawn_egg",
            ACEntities.ANTI_ZOMBIE, 0x7FA0C0, 0x22364A);
    public static final DeferredItem<Item> ANTI_ABYSSAL_ZOMBIE_SPAWN_EGG = spawnEgg("anti_abyssal_zombie_spawn_egg",
            ACEntities.ANTI_ABYSSAL_ZOMBIE, 0x6F9BB0, 0x1B2C36);
    public static final DeferredItem<Item> ANTI_SKELETON_SPAWN_EGG = spawnEgg("anti_skeleton_spawn_egg",
            ACEntities.ANTI_SKELETON, 0xC8D3DE, 0x3A4A5A);
    public static final DeferredItem<Item> ANTI_COW_SPAWN_EGG = spawnEgg("anti_cow_spawn_egg",
            ACEntities.ANTI_COW, 0xA8BCC8, 0x2F3F4A);
    public static final DeferredItem<Item> ANTI_PIG_SPAWN_EGG = spawnEgg("anti_pig_spawn_egg",
            ACEntities.ANTI_PIG, 0xC0B0B8, 0x4A3A42);
    public static final DeferredItem<Item> ANTI_CHICKEN_SPAWN_EGG = spawnEgg("anti_chicken_spawn_egg",
            ACEntities.ANTI_CHICKEN, 0xD8D8D8, 0x5A5A5A);
    public static final DeferredItem<Item> ANTI_BAT_SPAWN_EGG = spawnEgg("anti_bat_spawn_egg",
            ACEntities.ANTI_BAT, 0x6E5F72, 0x241F28);
    public static final DeferredItem<Item> ANTI_SPIDER_SPAWN_EGG = spawnEgg("anti_spider_spawn_egg",
            ACEntities.ANTI_SPIDER, 0x5C4F63, 0x1E1822);
    public static final DeferredItem<Item> ANTI_CREEPER_SPAWN_EGG = spawnEgg("anti_creeper_spawn_egg",
            ACEntities.ANTI_CREEPER, 0x7FB48A, 0x24402C);
    public static final DeferredItem<Item> ANTI_PLAYER_SPAWN_EGG = spawnEgg("anti_player_spawn_egg",
            ACEntities.ANTI_PLAYER, 0xC6A88A, 0x3A2C22);

    /** 反物质动物掉落：反牛肉 / 反猪肉 / 反鸡肉 / 反蜘蛛眼（原作都是 0 点食物）。 */
    public static final DeferredItem<Item> ANTI_BEEF = flesh("antibeef", 0, 0.0F);
    public static final DeferredItem<Item> ANTI_PORK = flesh("antipork", 0, 0.0F);
    public static final DeferredItem<Item> ANTI_CHICKEN_MEAT = flesh("antichicken", 0, 0.0F);
    public static final DeferredItem<Item> ANTI_SPIDER_EYE = flesh("antispidereye", 0, 0.0F);

    private static DeferredItem<Item> flesh(String name, int nutrition, float saturation) {
        return ITEMS.register(name, () -> new com.shinoow.abyssalcraft.common.item.ItemACFlesh(
                new Item.Properties().food(new net.minecraft.world.food.FoodProperties.Builder()
                        .nutrition(nutrition).saturationModifier(saturation).build())));
    }


    public static final DeferredItem<Item> DEMON_COW_SPAWN_EGG = spawnEgg("demon_cow_spawn_egg",
            ACEntities.DEMON_COW, 0x6B2B2B, 0x2A0D0D);
    public static final DeferredItem<Item> DEMON_PIG_SPAWN_EGG = spawnEgg("demon_pig_spawn_egg",
            ACEntities.DEMON_PIG, 0x7A3A3A, 0x2A1010);
    public static final DeferredItem<Item> DEMON_CHICKEN_SPAWN_EGG = spawnEgg("demon_chicken_spawn_egg",
            ACEntities.DEMON_CHICKEN, 0x8A4A3A, 0x3A1A10);
    public static final DeferredItem<Item> DEMON_SHEEP_SPAWN_EGG = spawnEgg("demon_sheep_spawn_egg",
            ACEntities.DEMON_SHEEP, 0x5A2A2A, 0x200A0A);
    public static final DeferredItem<Item> EVIL_COW_SPAWN_EGG = spawnEgg("evil_cow_spawn_egg",
            ACEntities.EVIL_COW, 0x8A7A6A, 0x3A2A20);
    public static final DeferredItem<Item> EVIL_PIG_SPAWN_EGG = spawnEgg("evil_pig_spawn_egg",
            ACEntities.EVIL_PIG, 0xC09090, 0x5A3A3A);
    public static final DeferredItem<Item> EVIL_CHICKEN_SPAWN_EGG = spawnEgg("evil_chicken_spawn_egg",
            ACEntities.EVIL_CHICKEN, 0xD0D0D0, 0x505050);
    public static final DeferredItem<Item> EVIL_SHEEP_SPAWN_EGG = spawnEgg("evil_sheep_spawn_egg",
            ACEntities.EVIL_SHEEP, 0xE0E0E0, 0x606060);

    public static final DeferredItem<Item> SHADOW_CREATURE_SPAWN_EGG = spawnEgg("shadow_creature_spawn_egg",
            ACEntities.SHADOW_CREATURE, 0x2A2A33, 0x0D0D12);
    public static final DeferredItem<Item> SHADOW_MONSTER_SPAWN_EGG = spawnEgg("shadow_monster_spawn_egg",
            ACEntities.SHADOW_MONSTER, 0x2A2A33, 0x151520);
    public static final DeferredItem<Item> SHADOW_BEAST_SPAWN_EGG = spawnEgg("shadow_beast_spawn_egg",
            ACEntities.SHADOW_BEAST, 0x1A1A22, 0x0A0A0E);
    public static final DeferredItem<Item> SHUB_OFFSPRING_SPAWN_EGG = spawnEgg("shub_offspring_spawn_egg",
            ACEntities.SHUB_OFFSPRING, 0x6A4A5A, 0x2A1A22);
    public static final DeferredItem<Item> SKELETON_GOLIATH_SPAWN_EGG = spawnEgg("skeleton_goliath_spawn_egg",
            ACEntities.SKELETON_GOLIATH, 0xD8D8D0, 0x6A6A60);
    public static final DeferredItem<Item> DREADLING_SPAWN_EGG = spawnEgg("dreadling_spawn_egg",
            ACEntities.DREADLING, 0x4A3A2A, 0x1A120A);
    public static final DeferredItem<Item> DREAD_SPAWN_SPAWN_EGG = spawnEgg("dread_spawn_spawn_egg",
            ACEntities.DREAD_SPAWN, 0x3A2A2A, 0x120A0A);
    public static final DeferredItem<Item> GREATER_DREAD_SPAWN_SPAWN_EGG = spawnEgg("greater_dread_spawn_spawn_egg",
            ACEntities.GREATER_DREAD_SPAWN, 0x4A2A2A, 0x1A0A0A);
    public static final DeferredItem<Item> LESSER_DREADBEAST_SPAWN_EGG = spawnEgg("lesser_dreadbeast_spawn_egg",
            ACEntities.LESSER_DREADBEAST, 0x2A2A3A, 0x0A0A12);
    public static final DeferredItem<Item> DREADGUARD_SPAWN_EGG = spawnEgg("dreadguard_spawn_egg",
            ACEntities.DREADGUARD, 0x8A7A6A, 0x3A2A20);

    public static final DeferredItem<Item> SHOGGOTH_SPAWN_EGG = spawnEgg("shoggoth_spawn_egg",
            ACEntities.SHOGGOTH, 0x3A4A3A, 0x141A14);
    public static final DeferredItem<Item> LESSER_SHOGGOTH_SPAWN_EGG = spawnEgg("lesser_shoggoth_spawn_egg",
            ACEntities.LESSER_SHOGGOTH, 0x3A4A3A, 0x1A221A);
    public static final DeferredItem<Item> GREATER_SHOGGOTH_SPAWN_EGG = spawnEgg("greater_shoggoth_spawn_egg",
            ACEntities.GREATER_SHOGGOTH, 0x2A3A2A, 0x0E140E);
    public static final DeferredItem<Item> CORALIUM_SQUID_SPAWN_EGG = spawnEgg("coralium_squid_spawn_egg",
            ACEntities.CORALIUM_SQUID, 0x2E8A7A, 0x0E2A26);
    public static final DeferredItem<Item> GATEKEEPER_MINION_SPAWN_EGG = spawnEgg("gatekeeper_minion_spawn_egg",
            ACEntities.GATEKEEPER_MINION, 0x4A4A5A, 0x1A1A22);
    public static final DeferredItem<Item> DRAGON_MINION_SPAWN_EGG = spawnEgg("dragon_minion_spawn_egg",
            ACEntities.DRAGON_MINION, 0x1A1A22, 0x0A0A0E);
    public static final DeferredItem<Item> REMNANT_SPAWN_EGG = spawnEgg("remnant_spawn_egg",
            ACEntities.REMNANT, 0xB0A89A, 0x4A4238);
    public static final DeferredItem<Item> CHAGAROTH_SPAWN_EGG = spawnEgg("chagaroth_spawn_egg",
            ACEntities.CHAGAROTH, 0x5A1A1A, 0x1A0505);
    public static final DeferredItem<Item> CHAGAROTH_FIST_SPAWN_EGG = spawnEgg("chagaroth_fist_spawn_egg",
            ACEntities.CHAGAROTH_FIST, 0x5A2A2A, 0x1A0A0A);
    public static final DeferredItem<Item> CHAGAROTH_SPAWN_SPAWN_EGG = spawnEgg("chagaroth_spawn_spawn_egg",
            ACEntities.CHAGAROTH_SPAWN, 0x4A1A1A, 0x140505);
    public static final DeferredItem<Item> JZAHAR_SPAWN_EGG = spawnEgg("jzahar_spawn_egg",
            ACEntities.JZAHAR, 0x2A2A5A, 0x0A0A1A);
    public static final DeferredItem<Item> SACTHOTH_SPAWN_EGG = spawnEgg("sacthoth_spawn_egg",
            ACEntities.SACTHOTH, 0x3A1A2A, 0x12060A);
    public static final DeferredItem<Item> DRAGON_BOSS_SPAWN_EGG = spawnEgg("dragon_boss_spawn_egg",
            ACEntities.DRAGON_BOSS, 0x0A0A0E, 0x2A2A33);

    private static DeferredItem<Item> spawnEgg(String name,
                                               net.neoforged.neoforge.registries.DeferredHolder<net.minecraft.world.entity.EntityType<?>, ?> type,
                                               int primary, int secondary) {
        return ITEMS.register(name, () -> new net.minecraft.world.item.SpawnEggItem(
                (net.minecraft.world.entity.EntityType<? extends net.minecraft.world.entity.Mob>) type.get(),
                primary, secondary, new Item.Properties()));
    }

    // ---------------------------------------------------------------- 批次A：材料与装备七族
    // 数值与贴图均取自原作：工具走 ACTiers（1261/1800/2300/2800 耐久），护甲走 ACArmorMaterials。

    public static final DeferredItem<Item> ABYSSALNITE_INGOT = simple("abyssalnite_ingot");  // Abyssalnite Ingot
    public static final DeferredItem<Item> CORALIUM_GEM = simple("coralium_gem");  // Coralium Gem
    public static final DeferredItem<Item> REFINED_CORALIUM_INGOT = simple("refined_coralium_ingot");  // Refined Coralium Ingot
    public static final DeferredItem<Item> CORALIUM_PLATE = simple("coralium_plate");  // Coralium Plate
    public static final DeferredItem<Item> DREAD_PLATE = simple("dread_plate");  // Dreadium Plate
    public static final DeferredItem<Item> DREAD_CLOTH = simple("dread_cloth");  // Dread Cloth
    public static final DeferredItem<Item> DREADIUM_KATANA_BLADE = simple("dreadium_katana_blade");  // Dreadium Katana Blade
    public static final DeferredItem<Item> ETHAXIUM_INGOT = simple("ethaxium_ingot");  // Ethaxium Ingot
    public static final DeferredItem<Item> ELDRITCH_SCALE = simple("eldritch_scale");  // Eldritch Scale

    public static final DeferredItem<net.minecraft.world.item.SwordItem> ABYSSALNITE_SWORD = sword("abyssalnite_sword", ACTiers.ABYSSALNITE);  // Abyssalnite Sword
    public static final DeferredItem<net.minecraft.world.item.PickaxeItem> ABYSSALNITE_PICKAXE = pickaxe("abyssalnite_pickaxe", ACTiers.ABYSSALNITE);  // Abyssalnite Pickaxe
    public static final DeferredItem<net.minecraft.world.item.AxeItem> ABYSSALNITE_AXE = axe("abyssalnite_axe", ACTiers.ABYSSALNITE);  // Abyssalnite Axe
    public static final DeferredItem<net.minecraft.world.item.ShovelItem> ABYSSALNITE_SHOVEL = shovel("abyssalnite_shovel", ACTiers.ABYSSALNITE);  // Abyssalnite Shovel
    public static final DeferredItem<net.minecraft.world.item.HoeItem> ABYSSALNITE_HOE = hoe("abyssalnite_hoe", ACTiers.ABYSSALNITE);  // Abyssalnite Hoe
    public static final DeferredItem<net.minecraft.world.item.SwordItem> REFINED_CORALIUM_SWORD = sword("refined_coralium_sword", ACTiers.REFINED_CORALIUM);  // Refined Coralium Sword
    public static final DeferredItem<net.minecraft.world.item.PickaxeItem> REFINED_CORALIUM_PICKAXE = pickaxe("refined_coralium_pickaxe", ACTiers.REFINED_CORALIUM);  // Refined Coralium Pickaxe
    public static final DeferredItem<net.minecraft.world.item.AxeItem> REFINED_CORALIUM_AXE = axe("refined_coralium_axe", ACTiers.REFINED_CORALIUM);  // Refined Coralium Axe
    public static final DeferredItem<net.minecraft.world.item.ShovelItem> REFINED_CORALIUM_SHOVEL = shovel("refined_coralium_shovel", ACTiers.REFINED_CORALIUM);  // Refined Coralium Shovel
    public static final DeferredItem<net.minecraft.world.item.HoeItem> REFINED_CORALIUM_HOE = hoe("refined_coralium_hoe", ACTiers.REFINED_CORALIUM);  // Refined Coralium Hoe
    public static final DeferredItem<net.minecraft.world.item.SwordItem> DREADIUM_SWORD = sword("dreadium_sword", ACTiers.DREADIUM);  // Dreadium Sword
    public static final DeferredItem<net.minecraft.world.item.PickaxeItem> DREADIUM_PICKAXE = pickaxe("dreadium_pickaxe", ACTiers.DREADIUM);  // Dreadium Pickaxe
    public static final DeferredItem<net.minecraft.world.item.AxeItem> DREADIUM_AXE = axe("dreadium_axe", ACTiers.DREADIUM);  // Dreadium Axe
    public static final DeferredItem<net.minecraft.world.item.ShovelItem> DREADIUM_SHOVEL = shovel("dreadium_shovel", ACTiers.DREADIUM);  // Dreadium Shovel
    public static final DeferredItem<net.minecraft.world.item.HoeItem> DREADIUM_HOE = hoe("dreadium_hoe", ACTiers.DREADIUM);  // Dreadium Hoe
    public static final DeferredItem<net.minecraft.world.item.SwordItem> ETHAXIUM_SWORD = sword("ethaxium_sword", ACTiers.ETHAXIUM);  // Ethaxium Sword
    public static final DeferredItem<com.shinoow.abyssalcraft.common.tool.ItemEthaxiumPickaxe> ETHAXIUM_PICKAXE =
            ITEMS.register("ethaxium_pickaxe", () -> new com.shinoow.abyssalcraft.common.tool.ItemEthaxiumPickaxe(
                    ACTiers.ETHAXIUM, new Item.Properties().attributes(
                            net.minecraft.world.item.DiggerItem.createAttributes(ACTiers.ETHAXIUM, 1.0F, -2.8F))));  // Ethaxium Pickaxe
    public static final DeferredItem<net.minecraft.world.item.AxeItem> ETHAXIUM_AXE = axe("ethaxium_axe", ACTiers.ETHAXIUM);  // Ethaxium Axe
    public static final DeferredItem<net.minecraft.world.item.ShovelItem> ETHAXIUM_SHOVEL = shovel("ethaxium_shovel", ACTiers.ETHAXIUM);  // Ethaxium Shovel
    public static final DeferredItem<net.minecraft.world.item.HoeItem> ETHAXIUM_HOE = hoe("ethaxium_hoe", ACTiers.ETHAXIUM);  // Ethaxium Hoe

    public static final DeferredItem<ItemACArmor> ABYSSALNITE_HELMET = armor("abyssalnite_helmet", ACArmorMaterials.ABYSSALNITE, 35, net.minecraft.world.item.ArmorItem.Type.HELMET, "abyssalnite");  // Abyssalnite Helmet
    public static final DeferredItem<ItemACArmor> ABYSSALNITE_CHESTPLATE = armor("abyssalnite_chestplate", ACArmorMaterials.ABYSSALNITE, 35, net.minecraft.world.item.ArmorItem.Type.CHESTPLATE, "abyssalnite");  // Abyssalnite Chestplate
    public static final DeferredItem<ItemACArmor> ABYSSALNITE_LEGGINGS = armor("abyssalnite_leggings", ACArmorMaterials.ABYSSALNITE, 35, net.minecraft.world.item.ArmorItem.Type.LEGGINGS, "abyssalnite");  // Abyssalnite Leggings
    public static final DeferredItem<ItemACArmor> ABYSSALNITE_BOOTS = armor("abyssalnite_boots", ACArmorMaterials.ABYSSALNITE, 35, net.minecraft.world.item.ArmorItem.Type.BOOTS, "abyssalnite");  // Abyssalnite Boots
    public static final DeferredItem<ItemACArmor> REFINED_CORALIUM_HELMET = armor("refined_coralium_helmet", ACArmorMaterials.REFINED_CORALIUM, 37, net.minecraft.world.item.ArmorItem.Type.HELMET, "coralium");  // Refined Coralium Helmet
    public static final DeferredItem<ItemACArmor> REFINED_CORALIUM_CHESTPLATE = armor("refined_coralium_chestplate", ACArmorMaterials.REFINED_CORALIUM, 37, net.minecraft.world.item.ArmorItem.Type.CHESTPLATE, "coralium");  // Refined Coralium Chestplate
    public static final DeferredItem<ItemACArmor> REFINED_CORALIUM_LEGGINGS = armor("refined_coralium_leggings", ACArmorMaterials.REFINED_CORALIUM, 37, net.minecraft.world.item.ArmorItem.Type.LEGGINGS, "coralium");  // Refined Coralium Leggings
    public static final DeferredItem<ItemACArmor> REFINED_CORALIUM_BOOTS = armor("refined_coralium_boots", ACArmorMaterials.REFINED_CORALIUM, 37, net.minecraft.world.item.ArmorItem.Type.BOOTS, "coralium");  // Refined Coralium Boots
    public static final DeferredItem<ItemACArmor> PLATED_CORALIUM_HELMET = armor("plated_coralium_helmet", ACArmorMaterials.PLATED_CORALIUM, 55, net.minecraft.world.item.ArmorItem.Type.HELMET, "coraliump");  // Plated Coralium Helmet
    public static final DeferredItem<ItemACArmor> PLATED_CORALIUM_CHESTPLATE = armor("plated_coralium_chestplate", ACArmorMaterials.PLATED_CORALIUM, 55, net.minecraft.world.item.ArmorItem.Type.CHESTPLATE, "coraliump");  // Plated Coralium Chestplate
    public static final DeferredItem<ItemACArmor> PLATED_CORALIUM_LEGGINGS = armor("plated_coralium_leggings", ACArmorMaterials.PLATED_CORALIUM, 55, net.minecraft.world.item.ArmorItem.Type.LEGGINGS, "coraliump");  // Plated Coralium Leggings
    public static final DeferredItem<ItemACArmor> PLATED_CORALIUM_BOOTS = armor("plated_coralium_boots", ACArmorMaterials.PLATED_CORALIUM, 55, net.minecraft.world.item.ArmorItem.Type.BOOTS, "coraliump");  // Plated Coralium Boots
    public static final DeferredItem<ItemACArmor> DEPTHS_HELMET = armor("depths_helmet", ACArmorMaterials.DEPTHS, 33, net.minecraft.world.item.ArmorItem.Type.HELMET, "depths");  // Visage of The Depths
    public static final DeferredItem<ItemACArmor> DEPTHS_CHESTPLATE = armor("depths_chestplate", ACArmorMaterials.DEPTHS, 33, net.minecraft.world.item.ArmorItem.Type.CHESTPLATE, "depths");  // Chestplate of The Depths
    public static final DeferredItem<ItemACArmor> DEPTHS_LEGGINGS = armor("depths_leggings", ACArmorMaterials.DEPTHS, 33, net.minecraft.world.item.ArmorItem.Type.LEGGINGS, "depths");  // Legguards of The Depths
    public static final DeferredItem<ItemACArmor> DEPTHS_BOOTS = armor("depths_boots", ACArmorMaterials.DEPTHS, 33, net.minecraft.world.item.ArmorItem.Type.BOOTS, "depths");  // Boots of The Depths
    public static final DeferredItem<ItemACArmor> DREADIUM_HELMET = armor("dreadium_helmet", ACArmorMaterials.DREADIUM, 40, net.minecraft.world.item.ArmorItem.Type.HELMET, "dreadium");  // Dreadium Helmet
    public static final DeferredItem<ItemACArmor> DREADIUM_CHESTPLATE = armor("dreadium_chestplate", ACArmorMaterials.DREADIUM, 40, net.minecraft.world.item.ArmorItem.Type.CHESTPLATE, "dreadium");  // Dreadium Chestplate
    public static final DeferredItem<ItemACArmor> DREADIUM_LEGGINGS = armor("dreadium_leggings", ACArmorMaterials.DREADIUM, 40, net.minecraft.world.item.ArmorItem.Type.LEGGINGS, "dreadium");  // Dreadium Leggings
    public static final DeferredItem<ItemACArmor> DREADIUM_BOOTS = armor("dreadium_boots", ACArmorMaterials.DREADIUM, 40, net.minecraft.world.item.ArmorItem.Type.BOOTS, "dreadium");  // Dreadium Boots
    public static final DeferredItem<ItemACArmor> DREADIUM_SAMURAI_HELMET = armor("dreadium_samurai_helmet", ACArmorMaterials.DREADIUM_SAMURAI, 45, net.minecraft.world.item.ArmorItem.Type.HELMET, "dreadiums");  // Dreadium Samurai Helmet
    public static final DeferredItem<ItemACArmor> DREADIUM_SAMURAI_CHESTPLATE = armor("dreadium_samurai_chestplate", ACArmorMaterials.DREADIUM_SAMURAI, 45, net.minecraft.world.item.ArmorItem.Type.CHESTPLATE, "dreadiums");  // Dreadium Samurai Chestplate
    public static final DeferredItem<ItemACArmor> DREADIUM_SAMURAI_LEGGINGS = armor("dreadium_samurai_leggings", ACArmorMaterials.DREADIUM_SAMURAI, 45, net.minecraft.world.item.ArmorItem.Type.LEGGINGS, "dreadiums");  // Dreadium Samurai Leggings
    public static final DeferredItem<ItemACArmor> DREADIUM_SAMURAI_BOOTS = armor("dreadium_samurai_boots", ACArmorMaterials.DREADIUM_SAMURAI, 45, net.minecraft.world.item.ArmorItem.Type.BOOTS, "dreadiums");  // Dreadium Samurai Boots
    public static final DeferredItem<ItemACArmor> ETHAXIUM_HELMET = armor("ethaxium_helmet", ACArmorMaterials.ETHAXIUM, 50, net.minecraft.world.item.ArmorItem.Type.HELMET, "ethaxium");  // Ethaxium Helmet
    public static final DeferredItem<ItemACArmor> ETHAXIUM_CHESTPLATE = armor("ethaxium_chestplate", ACArmorMaterials.ETHAXIUM, 50, net.minecraft.world.item.ArmorItem.Type.CHESTPLATE, "ethaxium");  // Ethaxium Chestplate
    public static final DeferredItem<ItemACArmor> ETHAXIUM_LEGGINGS = armor("ethaxium_leggings", ACArmorMaterials.ETHAXIUM, 50, net.minecraft.world.item.ArmorItem.Type.LEGGINGS, "ethaxium");  // Ethaxium Leggings
    public static final DeferredItem<ItemACArmor> ETHAXIUM_BOOTS = armor("ethaxium_boots", ACArmorMaterials.ETHAXIUM, 50, net.minecraft.world.item.ArmorItem.Type.BOOTS, "ethaxium");  // Ethaxium Boots


    // ---------------------------------------------------------------- 批次D：杂项物品
    public static final DeferredItem<Item> ABYSSALNOMICON =
            ITEMS.register("abyssalnomicon", () -> new NecronomiconItem(new Item.Properties().stacksTo(1), 4));
    public static final DeferredItem<com.shinoow.abyssalcraft.common.item.ItemScroll> ANTIMATTER_SCROLL =
            scroll("antimatter_scroll", com.shinoow.abyssalcraft.api.spell.ScrollType.UNIQUE);
    public static final DeferredItem<com.shinoow.abyssalcraft.common.item.ItemScroll> BASIC_SCROLL =
            scroll("basic_scroll", com.shinoow.abyssalcraft.api.spell.ScrollType.BASIC);
    public static final DeferredItem<Item> COIN = simple("coin");
    public static final DeferredItem<Item> CARBON_CLUSTER = simple("carbon_cluster");
    public static final DeferredItem<Item> CORALIUM_BRICK = simple("coralium_brick");
    public static final DeferredItem<Item> CORALIUM_CHUNK = simple("coralium_chunk");
    public static final DeferredItem<Item> CORALIUM_GEM_CLUSTER = simple("coralium_gem_cluster");
    /** 木炭块：原作 {@code ItemACBasic#getItemBurnTime} 里固定烧 1600 tick。 */
    public static final DeferredItem<Item> CHARCOAL_LUMP =
            ITEMS.register("charcoal_lump", () -> new com.shinoow.abyssalcraft.common.item.ItemACFuel(
                    new Item.Properties(), 1600));
    public static final DeferredItem<Item> SPIRIT_TABLET_SHARD = simple("spirit_tablet_shard");
    public static final DeferredItem<Item> COOKED_GENERIC_MEAT = flesh("cooked_generic_meat", 9, 0.9F);
    public static final DeferredItem<com.shinoow.abyssalcraft.common.tool.ItemCoraliumBow> CORALIUM_LONGBOW =
            ITEMS.register("coralium_longbow", () -> new com.shinoow.abyssalcraft.common.tool.ItemCoraliumBow(
                    new net.minecraft.world.item.Item.Properties().durability(637)));
    public static final DeferredItem<Item> CORALIUM_PEARL = simple("coralium_pearl");
    // 原作这四种袋子都是 ItemCrystalBag，容量由 setInventorySize 按物品写死 18/36/54/72，
    // 网格都是 9 列，行数 = 容量/9；玩家背包/快捷栏随行数整体下移（ContainerCrystalBag 的 (rows-4)*18）。
    // 这里按同一口径给出四套布局参数，GUI 贴图共用 crystalbag.png（256×256，够画到 8 行）。
    public static final DeferredItem<com.shinoow.abyssalcraft.common.item.ItemStorageContainer> CRYSTAL_BAG_HUGE =
            ITEMS.register("crystal_bag_huge", () -> new com.shinoow.abyssalcraft.common.item.ItemStorageContainer(
                    new Item.Properties().stacksTo(1), 9, 8, 8, 17, 161, 215, 239, "crystalbag", 173,
                    ACItems::isCrystal, "tooltip.crystalbag"));
    public static final DeferredItem<com.shinoow.abyssalcraft.common.item.ItemStorageContainer> CRYSTAL_BAG_LARGE =
            ITEMS.register("crystal_bag_large", () -> new com.shinoow.abyssalcraft.common.item.ItemStorageContainer(
                    new Item.Properties().stacksTo(1), 9, 6, 8, 17, 125, 179, 203, "crystalbag", 173,
                    ACItems::isCrystal, "tooltip.crystalbag"));
    public static final DeferredItem<com.shinoow.abyssalcraft.common.item.ItemStorageContainer> CRYSTAL_BAG_MEDIUM =
            ITEMS.register("crystal_bag_medium", () -> new com.shinoow.abyssalcraft.common.item.ItemStorageContainer(
                    new Item.Properties().stacksTo(1), 9, 4, 8, 17, 89, 143, 167, "crystalbag", 173,
                    ACItems::isCrystal, "tooltip.crystalbag"));
    public static final DeferredItem<com.shinoow.abyssalcraft.common.item.ItemStorageContainer> CRYSTAL_BAG_SMALL =
            ITEMS.register("crystal_bag_small", () -> new com.shinoow.abyssalcraft.common.item.ItemStorageContainer(
                    new Item.Properties().stacksTo(1), 9, 2, 8, 17, 53, 107, 131, "crystalbag", 173,
                    ACItems::isCrystal, "tooltip.crystalbag"));
    public static final DeferredItem<com.shinoow.abyssalcraft.common.tool.ItemCudgel> CUDGEL =
            ITEMS.register("cudgel", () -> new com.shinoow.abyssalcraft.common.tool.ItemCudgel(
                    new Item.Properties().stacksTo(1).durability(1500)
                            .attributes(net.minecraft.world.item.SwordItem.createAttributes(ACTiers.CUDGEL, 19.0F, -2.4F))));
    public static final DeferredItem<com.shinoow.abyssalcraft.common.item.ItemDevBlade> DEVSWORD =
            // 原作 init/ItemHandler.java:44 的 devsword（AbyssalCraftTool）：主手 500000 伤害、攻速 −2.4。
            ITEMS.register("devsword", () -> {
                net.minecraft.world.item.component.ItemAttributeModifiers attrs =
                        net.minecraft.world.item.component.ItemAttributeModifiers.builder()
                                .add(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE,
                                        new net.minecraft.world.entity.ai.attributes.AttributeModifier(
                                                net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(
                                                        "minecraft", "base_attack_damage"),
                                                com.shinoow.abyssalcraft.common.item.ItemDevBlade.WEAPON_DAMAGE,
                                                net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_VALUE),
                                        net.minecraft.world.entity.EquipmentSlotGroup.MAINHAND)
                                .add(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_SPEED,
                                        new net.minecraft.world.entity.ai.attributes.AttributeModifier(
                                                net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(
                                                        "minecraft", "base_attack_speed"),
                                                -2.4000000953674316D,
                                                net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_VALUE),
                                        net.minecraft.world.entity.EquipmentSlotGroup.MAINHAND)
                                .build();
                return new com.shinoow.abyssalcraft.common.item.ItemDevBlade(
                        new Item.Properties().stacksTo(1).attributes(attrs));
            });
    public static final DeferredItem<Item> DENSE_CARBON_CLUSTER = simple("dense_carbon_cluster");
    public static final DeferredItem<Item> DREADIUM_KATANA_HILT = simple("dreadium_katana_hilt");
    public static final DeferredItem<net.minecraft.world.item.SwordItem> DREADIUM_KATANA = ITEMS.register("dreadium_katana", () -> new net.minecraft.world.item.SwordItem(ACTiers.DREADIUM_KATANA, new Item.Properties().attributes(net.minecraft.world.item.SwordItem.createAttributes(ACTiers.DREADIUM_KATANA, 3.0F, -1.9F))));
    // 原作 ItemFaceBook / ItemGatekeeperEssence：各带两行提示，不是裸物品。
    public static final DeferredItem<Item> BOOK_OF_MANY_FACES =
            ITEMS.<Item>register("book_of_many_faces", () -> new com.shinoow.abyssalcraft.common.item.ItemBookOfManyFaces(
                    new Item.Properties()));
    public static final DeferredItem<Item> ESSENCE_OF_THE_GATEKEEPER =
            ITEMS.<Item>register("essence_of_the_gatekeeper", () -> new com.shinoow.abyssalcraft.common.item.ItemGatekeeperEssence(
                    new Item.Properties()));
    /** 守门者之杖：潜行右键切维度、右键地面放一次性传送门（原作 ItemStaff）。 */
    public static final DeferredItem<com.shinoow.abyssalcraft.common.item.ItemStaffOfTheGatekeeper> STAFF_OF_THE_GATEKEEPER =
            ITEMS.register("staff_of_the_gatekeeper",
                    () -> new com.shinoow.abyssalcraft.common.item.ItemStaffOfTheGatekeeper(
                            new Item.Properties().stacksTo(1)));
    public static final DeferredItem<Item> GATEWAY_KEY_DREADLANDS = ITEMS.register("gateway_key_dreadlands", () -> new ItemGatewayKey(new Item.Properties().stacksTo(1), 1));
    public static final DeferredItem<Item> GATEWAY_KEY_OMOTHOL = ITEMS.register("gateway_key_omothol", () -> new ItemGatewayKey(new Item.Properties().stacksTo(1), 2));
    public static final DeferredItem<Item> GENERIC_MEAT = flesh("generic_meat", 4, 0.4F);
    public static final DeferredItem<com.shinoow.abyssalcraft.common.item.ItemScroll> GREATER_SCROLL =
            scroll("greater_scroll", com.shinoow.abyssalcraft.api.spell.ScrollType.GREATER);
    public static final DeferredItem<Item> INTERDIMENSIONAL_CAGE =
            ITEMS.<Item>register("interdimensional_cage", () -> new com.shinoow.abyssalcraft.common.item.ItemInterdimensionalCage(
                    new Item.Properties().stacksTo(1)));
    public static final DeferredItem<Item> TOKEN_OF_JZAHAR = simple("token_of_jzahar");
    public static final DeferredItem<com.shinoow.abyssalcraft.common.item.ItemScroll> LESSER_SCROLL =
            scroll("lesser_scroll", com.shinoow.abyssalcraft.api.spell.ScrollType.LESSER);
    public static final DeferredItem<Item> LIFE_CRYSTAL = simple("life_crystal");
    /**
     * 液态反物质桶（原作 {@code liquid_antimatter_bucket}）。
     * <p>原作是「普通铁桶 + 流体 NBT」，1.21 落成真正的 {@link net.minecraft.world.item.BucketItem}。
     * 它同时是残骸商人把高级卷轴换成反物质卷轴的交换物，以及反物质牛的挤奶产物。
     */
    public static final DeferredItem<Item> LIQUID_ANTIMATTER_BUCKET = ITEMS.register("liquid_antimatter_bucket",
            () -> new net.minecraft.world.item.BucketItem(
                    com.shinoow.abyssalcraft.registry.ACFluids.LIQUID_ANTIMATTER.get(),
                    new Item.Properties().stacksTo(1)));
    /**
     * 液态珊瑚桶。原作靠 {@code FluidRegistry.enableUniversalBucket()} 给液态珊瑚也发了桶
     * （{@code ACItems.liquid_coralium_bucket_stack} 在供奉物里被用到），1.21 补成独立物品。
     */
    public static final DeferredItem<Item> LIQUID_CORALIUM_BUCKET = ITEMS.register("liquid_coralium_bucket",
            () -> new net.minecraft.world.item.BucketItem(
                    com.shinoow.abyssalcraft.registry.ACFluids.LIQUID_CORALIUM.get(),
                    new Item.Properties().stacksTo(1)));
    public static final DeferredItem<Item> LOST_PAGE = simple("lost_page");
    /** 甲烷：原作 {@code ItemACBasic#getItemBurnTime} 里固定烧 10000 tick。 */
    public static final DeferredItem<Item> METHANE =
            ITEMS.register("methane", () -> new com.shinoow.abyssalcraft.common.item.ItemACFuel(
                    new Item.Properties(), 10000));
    public static final DeferredItem<com.shinoow.abyssalcraft.common.item.ItemScroll> MODERATE_SCROLL =
            scroll("moderate_scroll", com.shinoow.abyssalcraft.api.spell.ScrollType.MODERATE);
    public static final DeferredItem<Item> NECRONOMICON_ABYSSAL_WASTELAND =
            ITEMS.register("necronomicon_abyssal_wasteland", () -> new NecronomiconItem(new Item.Properties().stacksTo(1), 1));
    public static final DeferredItem<Item> NECRONOMICON_DREADLANDS =
            ITEMS.register("necronomicon_dreadlands", () -> new NecronomiconItem(new Item.Properties().stacksTo(1), 2));
    public static final DeferredItem<Item> NECRONOMICON_OMOTHOL =
            ITEMS.register("necronomicon_omothol", () -> new NecronomiconItem(new Item.Properties().stacksTo(1), 3));
    public static final DeferredItem<Item> NITRE = simple("nitre");
    public static final DeferredItem<com.shinoow.abyssalcraft.common.item.ItemScroll> OBLIVION_SCROLL =
            scroll("oblivion_scroll", com.shinoow.abyssalcraft.api.spell.ScrollType.UNIQUE);
    public static final DeferredItem<Item> OBLIVION_CATALYST =
            ITEMS.<Item>register("oblivion_catalyst", () -> new com.shinoow.abyssalcraft.common.item.ItemOblivionCatalyst(
                    new Item.Properties()));
    // 本移植新增的两张专属卷轴（原作没有），法术在注册时就刻好，拿到即用。
    public static final DeferredItem<com.shinoow.abyssalcraft.common.item.ItemScroll> MINER_SCROLL =
            boundScroll("miner_scroll", com.shinoow.abyssalcraft.api.spell.ScrollType.UNIQUE, "miner");
    public static final DeferredItem<com.shinoow.abyssalcraft.common.item.ItemScroll> FREEDOM_SCROLL =
            boundScroll("freedom_scroll", com.shinoow.abyssalcraft.api.spell.ScrollType.UNIQUE, "freedom");
    /** 蕴能石追踪器（原作 {@code ItemPowerstoneTracker}：朝最近未探索的深渊要塞扔出追踪实体）。 */
    public static final DeferredItem<Item> POWERSTONE_TRACKER = ITEMS.register("powerstone_tracker",
            () -> new com.shinoow.abyssalcraft.common.item.ItemPowerstoneTracker(new Item.Properties()));
    public static final DeferredItem<Item> RING = simple("ring");
    public static final DeferredItem<Item> RING_ABYSSAL_WASTELAND = simple("ring_abyssal_wasteland");
    public static final DeferredItem<Item> RING_DREADLANDS = simple("ring_dreadlands");
    public static final DeferredItem<Item> RING_OMOTHOL = simple("ring_omothol");
    public static final DeferredItem<Item> RING_OVERWORLD = simple("ring_overworld");
    public static final DeferredItem<Item> SCRIPTURES_OF_OMNISCIENCE =
            ITEMS.<Item>register("scriptures_of_omniscience", () -> new com.shinoow.abyssalcraft.common.item.ItemScriptures(
                    new Item.Properties()));
    public static final DeferredItem<Item> SEALING_KEY = simple("sealing_key");
    public static final DeferredItem<Item> SHADOW_TITAN_ARMOR_PLATE = simple("shadow_titan_armor_plate");
    /** 银钥匙（原作 {@code silver_key}，keyType 3）：能开所有维度，也是唯一能开关传送门锚点的钥匙。 */
    public static final DeferredItem<ItemGatewayKey> SILVER_KEY =
            ITEMS.register("silver_key", () -> new ItemGatewayKey(new Item.Properties().stacksTo(1), 3));
    public static final DeferredItem<com.shinoow.abyssalcraft.common.tool.ItemSoulReaper> SOUL_REAPER_BLADE =
            ITEMS.register("soul_reaper_blade", () -> new com.shinoow.abyssalcraft.common.tool.ItemSoulReaper(
                    ACTiers.SOUL_REAPER, new Item.Properties().stacksTo(1)
                            .attributes(net.minecraft.world.item.SwordItem.createAttributes(
                                    ACTiers.SOUL_REAPER, 3.0F, -2.4F))));
    public static final DeferredItem<Item> STONE_TABLET =
            ITEMS.<Item>register("stone_tablet",
                    () -> new com.shinoow.abyssalcraft.common.item.ItemStoneTablet(new Item.Properties()));
    public static final DeferredItem<Item> SULFUR = simple("sulfur");
    // 原作 ItemCorb：耐久 10 的容器物品（每次合成磨损 1），不是一次性材料。
    public static final DeferredItem<Item> TRANSMUTATION_GEM =
            ITEMS.<Item>register("transmutation_gem", () -> new com.shinoow.abyssalcraft.common.item.ItemTransmutationGem(
                    new Item.Properties()));

    /** 批次D 中走 item/generated 的物品，供模型生成遍历。 */
    public static final java.util.List<java.util.function.Supplier<? extends Item>> BATCH_D_PLAIN = java.util.List.of(
            ABYSSALNOMICON,
            ANTI_GHOUL_FLESH,
            ANTI_PLAGUED_FLESH,
            ANTIMATTER_SCROLL,
            BASIC_SCROLL,
            COIN,
            CARBON_CLUSTER,
            CORALIUM_BRICK,
            CORALIUM_CHUNK,
            CORALIUM_GEM_CLUSTER,
            CHARCOAL_LUMP,
            SPIRIT_TABLET_SHARD,
            COOKED_GENERIC_MEAT,
            CORALIUM_PLAGUED_FLESH,
            CORALIUM_PEARL,
            CRYSTAL_BAG_HUGE,
            CRYSTAL_BAG_LARGE,
            CRYSTAL_BAG_MEDIUM,
            CRYSTAL_BAG_SMALL,
            DENSE_CARBON_CLUSTER,
            DREADIUM_KATANA_HILT,
            BOOK_OF_MANY_FACES,
            ESSENCE_OF_THE_GATEKEEPER,
            GATEWAY_KEY_DREADLANDS,
            GATEWAY_KEY_OMOTHOL,
            GENERIC_MEAT,
            GREATER_SCROLL,
            INTERDIMENSIONAL_CAGE,
            TOKEN_OF_JZAHAR,
            LESSER_SCROLL,
            LIFE_CRYSTAL,
            LOST_PAGE,
            METHANE,
            MODERATE_SCROLL,
            NECRONOMICON_ABYSSAL_WASTELAND,
            NECRONOMICON_DREADLANDS,
            NECRONOMICON_OMOTHOL,
            NITRE,
            OBLIVION_SCROLL,
            OBLIVION_CATALYST,
            POWERSTONE_TRACKER,
            SCRIPTURES_OF_OMNISCIENCE,
            SEALING_KEY,
            SHADOW_TITAN_ARMOR_PLATE,
            SILVER_KEY,
            STONE_TABLET,
            SULFUR,
            TRANSMUTATION_GEM);

    // ---------------------------------------------------------------- 批次E：晶体系统（26 元素 × 晶体/碎屑/碎片 + 晶体簇）
    /**
     * 晶体元素顺序与原作 {@code Crystals.crystalNames} 一致，颜色取自原作 {@code clientvars.json}
     * 的 {@code crystalColors}，逐色相乘着色后的贴图与 1.12.2 运行时 tint 的结果一致。
     */
    public static final String[] CRYSTAL_ELEMENTS = {
            "iron", "gold", "sulfur", "carbon", "oxygen", "hydrogen", "nitrogen", "phosphorus",
            "potassium", "nitrate", "methane", "redstone", "abyssalnite", "coralium", "dreadium",
            "blaze", "silicon", "magnesium", "aluminium", "silica", "alumina", "magnesia", "zinc",
            "calcium", "beryllium", "beryl"
    };

    /** 晶体三分形态（晶体 / 碎屑 / 碎片），按元素顺序连续排列，供数据生成遍历。 */
    public static final List<DeferredItem<Item>> CRYSTAL_ITEMS = new ArrayList<>();

    /** 珊瑚宝石簇 2~9 号（原作的 {@code ccluster} 已由批次D 的 {@code coralium_gem_cluster} 承担）。 */
    public static final List<DeferredItem<Item>> CORALIUM_GEM_CLUSTERS = new ArrayList<>();

    static {
        for (String element : CRYSTAL_ELEMENTS) {
            CRYSTAL_ITEMS.add(ITEMS.register(element + "_crystal",
                    () -> new Item(new Item.Properties())));
            CRYSTAL_ITEMS.add(ITEMS.register(element + "_crystal_shard",
                    () -> new Item(new Item.Properties())));
            CRYSTAL_ITEMS.add(ITEMS.register(element + "_crystal_fragment",
                    () -> new Item(new Item.Properties())));
        }
        for (int size = 2; size <= 9; size++) {
            String id = "ccluster" + size;
            CORALIUM_GEM_CLUSTERS.add(ITEMS.register(id, () -> new Item(new Item.Properties())));
        }
    }

    public static final DeferredItem<Item> NUGGET_ABYSSALNITE = ITEMS.register("nugget_abyssalnite",
            () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> NUGGET_CORALIUM = ITEMS.register("nugget_coralium",
            () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> NUGGET_DREADIUM = ITEMS.register("nugget_dreadium",
            () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> NUGGET_ETHAXIUM = ITEMS.register("nugget_ethaxium",
            () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> SKIN_ABYSSALWASTELAND = ITEMS.register("skin_abyssalwasteland",
            () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> SKIN_DREADLANDS = ITEMS.register("skin_dreadlands",
            () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> SKIN_OMOTHOL = ITEMS.register("skin_omothol",
            () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> SHOGGOTH_FLESH_OVERWORLD = ITEMS.register("shoggoth_flesh_overworld",
            () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> SHOGGOTH_FLESH_ABYSSALWASTELAND = ITEMS.register("shoggoth_flesh_abyssalwasteland",
            () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> SHOGGOTH_FLESH_DREADLANDS = ITEMS.register("shoggoth_flesh_dreadlands",
            () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> SHOGGOTH_FLESH_OMOTHOL = ITEMS.register("shoggoth_flesh_omothol",
            () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> SHOGGOTH_FLESH_DARKREALM = ITEMS.register("shoggoth_flesh_darkrealm",
            () -> new Item(new Item.Properties()));
    /** 珊瑚瘟疫解药：10 次用量，喝完清效果并挂 60 秒珊瑚解药（原作 ItemAntidote）。 */
    public static final DeferredItem<com.shinoow.abyssalcraft.common.item.ItemAntidote> CORALIUM_ANTIDOTE =
            ITEMS.register("coralium_antidote", () -> new com.shinoow.abyssalcraft.common.item.ItemAntidote(
                    new Item.Properties().stacksTo(1), ACEffects.CORALIUM_ANTIDOTE));
    /** 恐惧瘟疫解药：同上，对应恐惧瘟疫。 */
    public static final DeferredItem<com.shinoow.abyssalcraft.common.item.ItemAntidote> DREAD_ANTIDOTE =
            ITEMS.register("dread_antidote", () -> new com.shinoow.abyssalcraft.common.item.ItemAntidote(
                    new Item.Properties().stacksTo(1), ACEffects.DREAD_ANTIDOTE));

    // ---------------------------------------------------------------- 批次A 注册辅助

    private static DeferredItem<Item> simple(String id) {
        return ITEMS.register(id, () -> new Item(new Item.Properties()));
    }

    private static DeferredItem<net.minecraft.world.item.SwordItem> sword(
            String id, net.minecraft.world.item.Tier tier) {
        return ITEMS.register(id, () -> new net.minecraft.world.item.SwordItem(tier,
                new Item.Properties().attributes(
                        net.minecraft.world.item.SwordItem.createAttributes(tier, 3.0F, -2.4F))));
    }

    private static DeferredItem<net.minecraft.world.item.PickaxeItem> pickaxe(
            String id, net.minecraft.world.item.Tier tier) {
        return ITEMS.register(id, () -> new net.minecraft.world.item.PickaxeItem(tier,
                new Item.Properties().attributes(
                        net.minecraft.world.item.DiggerItem.createAttributes(tier, 1.0F, -2.8F))));
    }

    private static DeferredItem<net.minecraft.world.item.AxeItem> axe(
            String id, net.minecraft.world.item.Tier tier) {
        return ITEMS.register(id, () -> new net.minecraft.world.item.AxeItem(tier,
                new Item.Properties().attributes(
                        net.minecraft.world.item.DiggerItem.createAttributes(tier, 5.0F, -3.0F))));
    }

    private static DeferredItem<net.minecraft.world.item.ShovelItem> shovel(
            String id, net.minecraft.world.item.Tier tier) {
        return ITEMS.register(id, () -> new net.minecraft.world.item.ShovelItem(tier,
                new Item.Properties().attributes(
                        net.minecraft.world.item.DiggerItem.createAttributes(tier, 1.5F, -3.0F))));
    }

    private static DeferredItem<net.minecraft.world.item.HoeItem> hoe(
            String id, net.minecraft.world.item.Tier tier) {
        return ITEMS.register(id, () -> new net.minecraft.world.item.HoeItem(tier,
                new Item.Properties().attributes(
                        net.minecraft.world.item.DiggerItem.createAttributes(tier, 0.0F, 0.0F))));
    }

    private static DeferredItem<ItemACArmor> armor(String id,
                                                   net.neoforged.neoforge.registries.DeferredHolder<
                                                           net.minecraft.world.item.ArmorMaterial,
                                                           net.minecraft.world.item.ArmorMaterial> material,
                                                   int durability, net.minecraft.world.item.ArmorItem.Type type,
                                                   String set) {
        return ITEMS.register(id, () -> new ItemACArmor(material, type,
                new Item.Properties().durability(type.getDurability(durability)), set));
    }

    /** 供数据生成遍历的「注册名 → 物品」表，保持注册顺序（父模型先于子模型生成）。 */
    public static Map<String, DeferredItem<ItemCharm>> deityCharmTable() {
        return java.util.Collections.unmodifiableMap(DEITY_CHARM_TABLE);
    }

    // ---------------------------------------------------------------- 法术卷轴（原作 ItemScroll）
    // 法术不是书里的一页，而是刻在卷轴上的道具；六种卷轴对应原作六档 ScrollType，
    // 贴图与模型沿用 1.12.2 资源（models/item/scroll_*，贴图 item/scrolls/scroll_*）。
    // 注册项集中在「批次D」区块，这里只放构造助手。

    private static DeferredItem<com.shinoow.abyssalcraft.common.item.ItemScroll> scroll(
            String id, com.shinoow.abyssalcraft.api.spell.ScrollType type) {
        return ITEMS.register(id, () -> new com.shinoow.abyssalcraft.common.item.ItemScroll(
                new Item.Properties(), type));
    }

    /**
     * 自带法术的专属卷轴：注册时就写死 {@code SCROLL_SPELL} 组件，玩家拿到手即「已铭刻」，
     * 不需要再进法术书界面刻录。
     */
    private static DeferredItem<com.shinoow.abyssalcraft.common.item.ItemScroll> boundScroll(
            String id, com.shinoow.abyssalcraft.api.spell.ScrollType type, String spell) {
        return ITEMS.register(id, () -> new com.shinoow.abyssalcraft.common.item.ItemScroll(
                new Item.Properties().component(ACDataComponents.SCROLL_SPELL.get(), spell), type));
    }

    public static void register(IEventBus modBus) {
        ITEMS.register(modBus);
    }

    // ---------------------------------------------------------------- 晶体判定（原作 APIUtils#isCrystal）

    /** 懒建的晶体物品集合，首次用到时（注册早已完成）才填充。 */
    @Nullable
    private static java.util.Set<Item> crystalSet;

    /**
     * 原作 {@code APIUtils#isCrystal}：{@code instanceof ICrystal} 或列在 API 的晶体表里。
     * <p>
     * 原作 {@code ItemCrystal} / {@code ItemCrystalShard} / {@code ItemCrystalFragment} /
     * {@code ItemCrystalClusterBlock} 全部实现了 {@code ICrystal}；1.21.1 这边这批物品是裸
     * {@link Item}，没法 {@code instanceof}，所以按注册表里的实际物品身份建一个集合来判定。
     * 用途是水晶袋的槽位限制：原作 {@code SlotCrystal} 只认这些，袋子本身不是晶体。
     */
    public static boolean isCrystal(net.minecraft.world.item.ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        java.util.Set<Item> crystals = crystalSet;
        if (crystals == null) {
            crystals = new java.util.HashSet<>();
            for (DeferredItem<Item> item : CRYSTAL_ITEMS) {
                crystals.add(item.get());
            }
            for (DeferredItem<Item> cluster : CORALIUM_GEM_CLUSTERS) {
                crystals.add(cluster.get());
            }
            for (net.neoforged.neoforge.registries.DeferredBlock<com.shinoow.abyssalcraft.common.block.CrystalClusterBlock> cluster
                    : ACBlocks.CRYSTAL_CLUSTERS) {
                crystals.add(cluster.get().asItem());
            }
            crystalSet = crystals;
        }
        return crystals.contains(stack.getItem());
    }
}
