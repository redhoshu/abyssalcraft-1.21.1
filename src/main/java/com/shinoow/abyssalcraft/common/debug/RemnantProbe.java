package com.shinoow.abyssalcraft.common.debug;

import com.shinoow.abyssalcraft.AbyssalCraft;
import com.shinoow.abyssalcraft.common.entity.remnant.EntityRemnant;
import com.shinoow.abyssalcraft.registry.ACEntities;
import com.shinoow.abyssalcraft.registry.ACItems;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * 残骸商人自检（{@code -Premnantprobe=true}）。
 *
 * <p>交易表是"看着像对、实际全错"的重灾区：职业错一位、概率写反、产物物品名拼错，游戏都不报错，
 * 只是你打开交易界面发现货不对。这条探针把 7 个职业的交易表各铺 400 次，核对产物都落在原作清单里；
 * 再把补货、库存消耗、剪毛、发怒计时器、中毒免疫逐条跑一遍。
 */
@EventBusSubscriber(modid = AbyssalCraft.MOD_ID, value = Dist.DEDICATED_SERVER)
public final class RemnantProbe {

    private static final boolean ENABLED = Boolean.getBoolean("abyssalcraft.remnantprobe");

    /** 每个职业允许出现的产物（{@code minecraft:} 前缀省略）。 */
    private static final Map<Integer, Set<String>> ALLOWED = new HashMap<>();

    static {
        Set<String> farmer = Set.of("wheat", "white_wool", "chicken", "cooked_cod", "bread", "melon_slice",
                "apple", "cookie", "shears", "flint_and_steel", "arrow", "flint", "gold_ingot", "token_of_jzahar");
        Set<String> librarian = Set.of("paper", "book", "written_book", "bookshelf", "glass", "compass", "clock",
                "necronomicon", "necronomicon_abyssal_wasteland", "necronomicon_dreadlands",
                "basic_scroll", "lesser_scroll", "moderate_scroll", "enchanted_book", "gold_ingot", "token_of_jzahar");
        Set<String> priest = Set.of("ender_eye", "experience_bottle", "redstone", "glowstone", "rotten_flesh",
                "coralium_plagued_flesh", "dread_fragment", "omothol_ghoul_flesh", "rotten_anti_flesh",
                "ritual_charm", "charm", "cthulhu_charm", "hastur_charm", "jzahar_charm", "azathoth_charm",
                "nyarlathotep_charm", "yogsothoth_charm", "shubniggurath_charm", "staff_of_rending",
                "antimatter_scroll", "oblivion_scroll", "ethaxium_sword", "ethaxium_chestplate", "ethaxium_axe",
                "ethaxium_pickaxe", "ethaxium_shovel", "gold_ingot", "token_of_jzahar");
        Set<String> blacksmith = Set.of("coal", "abyssalnite_ingot", "refined_coralium_ingot", "dreadium_ingot",
                "ethaxium_ingot", "ethaxium_sword", "ethaxium_axe", "ethaxium_pickaxe", "ethaxium_shovel",
                "ethaxium_hoe", "ethaxium_boots", "ethaxium_helmet", "ethaxium_chestplate", "ethaxium_leggings",
                "spirit_tablet_shard", "gold_ingot", "token_of_jzahar");
        Set<String> butcher = Set.of("coal", "porkchop", "beef", "chicken", "cookie", "golden_carrot",
                "pumpkin_pie", "rabbit_stew", "cake", "gold_ingot", "token_of_jzahar");
        // 铁匠（3）在原作里贯穿到屠夫（4），所以是两边并集
        Set<String> blacksmithButcher = new HashSet<>(blacksmith);
        blacksmithButcher.addAll(butcher);
        Set<String> banker = Set.of("coin", "token_of_jzahar", "gold_ingot");
        Set<String> masterBlacksmith = new HashSet<>(Set.of("coal", "abyssalnite_ingot", "refined_coralium_ingot",
                "dreadium_ingot", "ethaxium_ingot", "ethaxium_sword", "ethaxium_axe", "ethaxium_pickaxe",
                "ethaxium_shovel", "ethaxium_hoe", "plated_coralium_boots", "dreadium_samurai_boots",
                "plated_coralium_helmet", "dreadium_samurai_helmet", "plated_coralium_chestplate",
                "dreadium_samurai_chestplate", "plated_coralium_leggings", "dreadium_samurai_leggings",
                "ethaxium_boots", "ethaxium_helmet", "ethaxium_chestplate", "ethaxium_leggings",
                "spirit_tablet_shard", "gold_ingot", "token_of_jzahar"));

        ALLOWED.put(0, farmer);
        ALLOWED.put(1, librarian);
        ALLOWED.put(2, priest);
        ALLOWED.put(3, blacksmithButcher);
        ALLOWED.put(4, butcher);
        ALLOWED.put(5, banker);
        ALLOWED.put(6, masterBlacksmith);
    }

    private static int startedTick = -1;
    private static int pass;
    private static int fail;
    private static net.minecraft.server.MinecraftServer server;

    private RemnantProbe() {}

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        if (!ENABLED) {
            return;
        }
        server = event.getServer();
        startedTick = event.getServer().getTickCount();
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        if (!ENABLED || startedTick < 0) {
            return;
        }
        if (event.getServer().getTickCount() - startedTick < 40) {
            return;
        }
        startedTick = -1;
        server = event.getServer();
        ServerLevel level = server.overworld();

        checkTradingTables(level);
        checkMechanics(level);

        AbyssalCraft.LOGGER.info("[REMNANT] ===== 汇总 PASS={} FAIL={} =====", pass, fail);
        server.halt(false);
    }

    // ------------------------------------------------------------ 交易表

    private static void checkTradingTables(ServerLevel level) {
        for (int profession = 0; profession <= 6; profession++) {
            Set<String> seen = new HashSet<>();
            int nonEmpty = 0;
            int maxSize = 0;
            for (int i = 0; i < 400; i++) {
                EntityRemnant remnant = ACEntities.REMNANT.get().create(level);
                if (remnant == null) {
                    break;
                }
                remnant.setProfession(profession);
                MerchantOffers offers = remnant.getOffers();
                maxSize = Math.max(maxSize, offers.size());
                if (!offers.isEmpty()) {
                    ++nonEmpty;
                    seen.add(id(offers.get(0).getResult()));
                }
                remnant.discard();
            }
            check("trade_p" + profession + "_opens", nonEmpty > 0, "400 次里有 " + nonEmpty + " 次能开出交易");
            check("trade_p" + profession + "_single", maxSize <= 1, "首次打开最多 1 条（原作 addDefaultEquipmentAndRecipies(1)），实测 " + maxSize);

            Set<String> allowed = ALLOWED.get(profession);
            List<String> illegal = new ArrayList<>();
            for (String item : seen) {
                if (!allowed.contains(item)) {
                    illegal.add(item);
                }
            }
            check("trade_p" + profession + "_contents", illegal.isEmpty(),
                    "产物 " + seen.size() + " 种，越界 " + illegal);
        }

        // 银行家那 10 条固定兑换是唯一无概率的，必须全部能出
        Set<String> bankerSeen = new HashSet<>();
        for (int i = 0; i < 2000; i++) {
            EntityRemnant remnant = ACEntities.REMNANT.get().create(level);
            if (remnant == null) {
                break;
            }
            remnant.setProfession(5);
            MerchantOffers offers = remnant.getOffers();
            if (!offers.isEmpty()) {
                MerchantOffer offer = offers.get(0);
                bankerSeen.add(id(offer.getCostA()) + "x" + offer.getCostA().getCount()
                        + "->" + id(offer.getResult()) + "x" + offer.getResult().getCount());
            }
            remnant.discard();
        }
        check("banker_all_fixed", bankerSeen.size() == 10, "银行家 10 条固定兑换覆盖 " + bankerSeen.size() + " 条：" + bankerSeen);

        // 铁匠必须能出屠夫的货（原作 case 3 无 break 贯穿到 case 4）
        Set<String> blacksmithSeen = new HashSet<>();
        for (int i = 0; i < 3000; i++) {
            EntityRemnant remnant = ACEntities.REMNANT.get().create(level);
            if (remnant == null) {
                break;
            }
            remnant.setProfession(3);
            MerchantOffers offers = remnant.getOffers();
            if (!offers.isEmpty()) {
                blacksmithSeen.add(id(offers.get(0).getResult()));
            }
            remnant.discard();
        }
        boolean butcherReachable = blacksmithSeen.contains("porkchop") || blacksmithSeen.contains("beef")
                || blacksmithSeen.contains("cake") || blacksmithSeen.contains("cookie");
        check("blacksmith_falls_through_butcher", butcherReachable,
                "铁匠产物里出现屠夫货：" + blacksmithSeen);
    }

    // ------------------------------------------------------------ 机制

    private static void checkMechanics(ServerLevel level) {
        // 1) 职业只到 6（原作 rand.nextInt(7)）
        int maxProfession = -1;
        for (int i = 0; i < 300; i++) {
            EntityRemnant remnant = ACEntities.REMNANT.get().create(level);
            if (remnant == null) {
                break;
            }
            remnant.finalizeSpawn(level, level.getCurrentDifficultyAt(remnant.blockPosition()),
                    MobSpawnType.NATURAL, null);
            maxProfession = Math.max(maxProfession, remnant.getProfession());
            remnant.discard();
        }
        check("profession_max_6", maxProfession <= 6, "300 只里最大职业 = " + maxProfession);

        // 2) 水下呼吸（原作 canBreatheUnderwater = true，靠实体类型标签实现）
        EntityRemnant breather = ACEntities.REMNANT.get().create(level);
        if (breather != null) {
            check("breathes_underwater", breather.canBreatheUnderwater(), "残骸能在水下呼吸");
        }

        // 3) 中毒免疫
        if (breather != null) {
            check("poison_immune",
                    !breather.canBeAffected(new MobEffectInstance(MobEffects.POISON, 200, 0)),
                    "免疫中毒");
        }

        // 4) 剪刀剪毛：1–3 个邪术鳞，剪完不能再剪
        EntityRemnant shearable = ACEntities.REMNANT.get().create(level);
        if (shearable != null) {
            net.minecraft.world.entity.player.Player shearer = net.neoforged.neoforge.common.util.FakePlayerFactory
                    .get(level, new com.mojang.authlib.GameProfile(
                            java.util.UUID.nameUUIDFromBytes("ac-remnant-shear".getBytes()), "ShearProbe"));
            ItemStack shears = new ItemStack(Items.SHEARS);
            shearer.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, shears);
            boolean before = shearable.isShearable(shearer, shears, level, shearable.blockPosition());
            List<ItemStack> drops = shearable.onSheared(shearer, shears, level, shearable.blockPosition());
            int scales = drops.stream().mapToInt(ItemStack::getCount).sum();
            boolean allScales = drops.stream().allMatch(s -> s.is(ACItems.ELDRITCH_SCALE.get()));
            boolean after = shearable.isShearable(shearer, shears, level, shearable.blockPosition());
            check("shear_drops_scales", allScales && scales >= 1 && scales <= 3,
                    "剪下 " + scales + " 个邪术鳞");
            check("shear_wears_5", shears.getDamageValue() == 4,
                    "直接调 onSheared 磨了 " + shears.getDamageValue() + " 点，加上 ShearsItem 自己的 1 点 = 原作 damageItem(5)");
            check("shear_once_only", before && !after, "剪过之后不能再剪");
            shearable.discard();
        }

        // 5) 交易库存：工具/护甲一次吃 4 次、石板碎片 2 次、买死灵之书不消耗
        EntityRemnant trader = ACEntities.REMNANT.get().create(level);
        if (trader != null) {
            MerchantOffer sword = new MerchantOffer(
                    new net.minecraft.world.item.trading.ItemCost(ACItems.TOKEN_OF_JZAHAR.get(), 12),
                    new ItemStack(ACItems.ETHAXIUM_SWORD.get()), 7, 0, 0.0F);
            trader.notifyTrade(sword);
            check("tool_sale_costs_4_uses", sword.getUses() == 4, "卖工具一次涨 " + sword.getUses() + " 次库存");

            MerchantOffer shard = new MerchantOffer(
                    new net.minecraft.world.item.trading.ItemCost(ACItems.TOKEN_OF_JZAHAR.get(), 64),
                    new ItemStack(ACItems.SPIRIT_TABLET_SHARD.get()), 1, 0, 0.0F);
            trader.notifyTrade(shard);
            check("shard_sale_costs_2_uses", shard.getUses() == 2, "卖石板碎片一次涨 " + shard.getUses() + " 次");

            MerchantOffer book = new MerchantOffer(
                    new net.minecraft.world.item.trading.ItemCost(ACItems.TOKEN_OF_JZAHAR.get(), 10),
                    new ItemStack(ACItems.NECRONOMICON.get()), 7, 0, 0.0F);
            trader.notifyTrade(book);
            // 原作 compensateToolUses 判的是「玩家付的那一格」是不是死灵之书，代币换书走不到这条，照原样
            check("book_purchase_uses_1", book.getUses() == 1,
                    "代币换死灵之书涨 " + book.getUses() + " 次库存（原作补偿分支判的是支付格，走不到）");

            // 6) 补货：成交最后一条后 40 tick，交易表多一条
            trader.setProfession(5);
            MerchantOffers offers = trader.getOffers();
            level.addFreshEntity(trader);
            if (!offers.isEmpty()) {
                int before = offers.size();
                for (MerchantOffer offer : offers) {
                    trader.notifyTrade(offer);
                }
                for (int i = 0; i < 60; i++) {
                    trader.tick();
                }
                check("restock_adds_offer", trader.getOffers().size() > before,
                        "补货前 " + before + " 条 → 补货后 " + trader.getOffers().size() + " 条");
            }

            // 7) 发怒计时器 600 tick 后脱战
            Zombie attacker = EntityType.ZOMBIE.create(level);
            if (attacker != null) {
                trader.hurt(level.damageSources().mobAttack(attacker), 1.0F);
                boolean angryNow = trader.isAngry();
                for (int i = 0; i < 620; i++) {
                    trader.tick();
                }
                check("anger_600_ticks", angryNow && !trader.isAngry(),
                        "挨打后发怒=" + angryNow + "，620 tick 后发怒=" + trader.isAngry());
                attacker.discard();
            }
            trader.discard();
        }
    }

    private static String id(ItemStack stack) {
        if (stack.isEmpty()) {
            return "empty";
        }
        return stack.getItemHolder().unwrapKey()
                .map(k -> k.location().getPath())
                .orElse("unknown");
    }

    private static void check(String name, boolean ok, String detail) {
        if (ok) {
            ++pass;
        } else {
            ++fail;
        }
        AbyssalCraft.LOGGER.info("[REMNANT] {} {} {}", name, ok ? "PASS" : "FAIL", detail);
    }
}
