package com.shinoow.abyssalcraft.common.debug;

import com.mojang.authlib.GameProfile;
import com.shinoow.abyssalcraft.AbyssalCraft;
import com.shinoow.abyssalcraft.api.ritual.NecronomiconRitual;
import com.shinoow.abyssalcraft.api.ritual.RitualRegistry;
import com.shinoow.abyssalcraft.api.spell.ScrollType;
import com.shinoow.abyssalcraft.common.item.ItemScroll;
import com.shinoow.abyssalcraft.common.ritual.RitualUtil;
import com.shinoow.abyssalcraft.common.spell.ACSpellRuntime;
import com.shinoow.abyssalcraft.common.spell.SpellKind;
import com.shinoow.abyssalcraft.registry.ACItems;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * 新增两张卷轴（矿工 / 自由）的实机探针（{@code -Pnewscrollprobe=true}）。
 *
 * <p>核对四件事：
 * <ol>
 *   <li>数据侧：两条法术存在、品质为 UNIQUE、两道仪式的 PE / 供品 / 活体祭品表正确；</li>
 *   <li>矿工卷轴：真的挖空 16×16×16、逐层推进、40 tick（2 秒）内完成、基岩保留；</li>
 *   <li>自由卷轴：真的拿到 mayfly + 0.2 飞行速度，到期自动还原；</li>
 *   <li>活体献祭：4 鸡 4 猪检查与消耗，多出来的动物不被误杀。</li>
 * </ol>
 * 日志关键字 {@code [NEWSCROLL]}，末尾汇总 {@code PASS/FAIL} 后 halt。
 */
@EventBusSubscriber(modid = AbyssalCraft.MOD_ID, value = Dist.DEDICATED_SERVER)
public final class NewScrollProbe {

    private static final boolean ENABLED = Boolean.getBoolean("abyssalcraft.newscrollprobe");

    private static int startedTick = -1;
    private static ServerLevel level;
    private static FakePlayer player;
    private static BlockPos origin;
    private static BlockPos mineCenter;
    private static int pass;
    private static int fail;

    private static int phase;
    private static int phaseStart;
    private static int mineStartTick;
    private static int mineDoneTick = -1;

    private NewScrollProbe() {}

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        if (!ENABLED) {
            return;
        }
        startedTick = event.getServer().getTickCount();
        level = event.getServer().overworld();
        level.setDayTime(6000L);
        event.getServer().getGameRules().getRule(net.minecraft.world.level.GameRules.RULE_DAYLIGHT)
                .set(false, event.getServer());
        event.getServer().getGameRules().getRule(net.minecraft.world.level.GameRules.RULE_DOMOBSPAWNING)
                .set(false, event.getServer());

        BlockPos spawn = level.getSharedSpawnPos();
        origin = level.getHeightmapPos(Heightmap.Types.WORLD_SURFACE,
                new BlockPos(spawn.getX() + 40, 0, spawn.getZ() + 40));
        origin = new BlockPos(origin.getX(), 160, origin.getZ());

        player = new FakePlayer(level, new GameProfile(
                UUID.nameUUIDFromBytes("ac-newscroll-probe".getBytes()), "NewScrollProbe"));
        player.moveTo(origin.getX() + 0.5D, origin.getY() + 1.0D, origin.getZ() + 0.5D, 0.0F, 20.0F);
        player.setHealth(player.getMaxHealth());
        AbyssalCraft.LOGGER.info("[NEWSCROLL] 探针就位 origin={}", origin);
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        if (!ENABLED || startedTick < 0) {
            return;
        }
        int t = event.getServer().getTickCount() - startedTick;
        switch (phase) {
            case 0 -> {
                if (t >= 20) {
                    staticChecks();
                    phase = 1;
                }
            }
            case 1 -> {
                buildArena();
                ACSpellRuntime.clearAll();
                // 真实链路：右键卷轴 → 蓄力结束 → 法术生效（PE 由副手那本满能量死灵之书支付）。
                itemChain();
                ACSpellRuntime.clearAll();
                resetFlight();
                mineStartTick = t;
                ACSpellRuntime.scheduleMining(level, mineCenter, Direction.SOUTH, null);
                AbyssalCraft.LOGGER.info("[NEWSCROLL] 开始挖掘 center={} facing=SOUTH", mineCenter);
                phase = 2;
            }
            case 2 -> {
                if (ACSpellRuntime.pendingLayers() == 0) {
                    mineDoneTick = t;
                    minerResult();
                    phase = 3;
                    phaseStart = t;
                } else if (t - mineStartTick > 200) {
                    check("miner_timeout", false, "200 tick 后仍未挖完，剩余层 " + ACSpellRuntime.pendingLayers());
                    phase = 3;
                    phaseStart = t;
                }
            }
            case 3 -> {
                // 立刻授予，然后留 5 tick 让 ACSpellRuntime 自己把 3 tick 的授权收回。
                freedomResult();
                phaseStart = t;
                phase = 4;
            }
            case 4 -> {
                if (t - phaseStart >= 5) {
                    freedomExpired();
                    sacrifice();
                    phase = 5;
                }
            }
            case 5 -> finish(event);
            default -> {
            }
        }
    }

    // ------------------------------------------------------------------ 场景

    private static void buildArena() {
        // 20 × 22 × 31 的整块石头，足够包住以 mineCenter 为起点的 16×16×16。
        BlockPos min = origin.offset(-10, -22, -2);
        for (int x = 0; x < 20; x++) {
            for (int y = 0; y < 22; y++) {
                for (int z = 0; z < 31; z++) {
                    level.setBlock(min.offset(x, y, z), Blocks.STONE.defaultBlockState(), 2);
                }
            }
        }
        // 在挖掘区正中塞两块基岩，验证「除基岩外全挖」。
        mineCenter = origin.offset(0, -11, 6);
        level.setBlock(mineCenter.offset(2, 2, 4), Blocks.BEDROCK.defaultBlockState(), 2);
        level.setBlock(mineCenter.offset(-3, -2, 6), Blocks.BEDROCK.defaultBlockState(), 2);
    }

    private static int airCount(BlockPos from, BlockPos to) {
        int air = 0;
        for (BlockPos pos : BlockPos.betweenClosed(from, to)) {
            if (level.getBlockState(pos).isAir()) {
                ++air;
            }
        }
        return air;
    }

    /** 给一台假玩家装一本满能量的死灵之书当 PE 钱袋（法术扣费只认副手与快捷栏）。 */
    private static void armPE() {
        ItemStack book = new ItemStack(ACItems.NECRONOMICON.get());
        com.shinoow.abyssalcraft.common.energy.ItemPE.set(book,
                com.shinoow.abyssalcraft.common.energy.ItemPE.capacity(book));
        player.setItemInHand(net.minecraft.world.InteractionHand.OFF_HAND, book);
    }

    private static void resetFlight() {
        var abilities = player.getAbilities();
        abilities.mayfly = false;
        abilities.flying = false;
        abilities.setFlyingSpeed(0.05F);
        player.onUpdateAbilities();
    }

    /**
     * 完整走一遍玩家会走的路：主手拿卷轴 → 右键进蓄力 → 蓄力结束（finishUsingItem）→ 法术生效。
     * 两张卷轴各一次，验证的不只是 {@code SpellKind.cast}，还有卷轴物品、PE 扣费与法术分派。
     */
    private static void itemChain() {
        armPE();
        ItemStack minerStack = new ItemStack(ACItems.MINER_SCROLL.get());
        player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, minerStack);
        var minerUse = ACItems.MINER_SCROLL.get().use(level, player, net.minecraft.world.InteractionHand.MAIN_HAND);
        boolean minerCharged = minerUse.getResult().consumesAction();
        ACItems.MINER_SCROLL.get().finishUsingItem(minerStack, level, player);
        check("scroll_use_miner", minerCharged && ACSpellRuntime.pendingLayers() > 0,
                "charged=" + minerCharged + " pendingLayers=" + ACSpellRuntime.pendingLayers());

        ItemStack freedomStack = new ItemStack(ACItems.FREEDOM_SCROLL.get());
        player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, freedomStack);
        // 上一张矿工卷轴吃掉了整本书的 5000 PE，这张重新灌满再放。
        armPE();
        var freedomUse = ACItems.FREEDOM_SCROLL.get().use(level, player, net.minecraft.world.InteractionHand.MAIN_HAND);
        boolean freedomCharged = freedomUse.getResult().consumesAction();
        ACItems.FREEDOM_SCROLL.get().finishUsingItem(freedomStack, level, player);
        check("scroll_use_freedom", freedomCharged
                        && Math.abs(player.getAbilities().getFlyingSpeed() - 0.2F) < 1.0E-4F
                        && player.getAbilities().mayfly,
                "charged=" + freedomCharged + " speed=" + player.getAbilities().getFlyingSpeed()
                        + " mayfly=" + player.getAbilities().mayfly);
        player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, ItemStack.EMPTY);
    }

    // ------------------------------------------------------------------ 用例

    private static void staticChecks() {
        SpellKind miner = SpellKind.byId("miner");
        SpellKind freedom = SpellKind.byId("freedom");
        check("spell_miner", miner != null && miner.scrollType() == ScrollType.UNIQUE,
                "kind=" + miner + " tier=" + (miner == null ? "-" : miner.scrollType()));
        check("spell_freedom", freedom != null && freedom.scrollType() == ScrollType.UNIQUE,
                "kind=" + freedom + " tier=" + (freedom == null ? "-" : freedom.scrollType()));

        ItemStack minerStack = new ItemStack(ACItems.MINER_SCROLL.get());
        ItemStack freedomStack = new ItemStack(ACItems.FREEDOM_SCROLL.get());
        check("scroll_miner_inscribed", "miner".equals(ItemScroll.getInscribedSpell(minerStack)),
                "spell=" + ItemScroll.getInscribedSpell(minerStack));
        check("scroll_freedom_inscribed", "freedom".equals(ItemScroll.getInscribedSpell(freedomStack)),
                "spell=" + ItemScroll.getInscribedSpell(freedomStack));

        NecronomiconRitual minerRitual = RitualRegistry.instance()
                .getById(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("abyssalcraft", "minerscroll"));
        NecronomiconRitual freedomRitual = RitualRegistry.instance()
                .getById(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("abyssalcraft", "freedomscroll"));
        check("ritual_miner", minerRitual != null && minerRitual.getRequiredEnergy() == 5000F,
                "pe=" + (minerRitual == null ? "-" : minerRitual.getRequiredEnergy()));
        check("ritual_freedom", freedomRitual != null
                        && Integer.valueOf(4).equals(freedomRitual.getSacrificeMobs().get("minecraft:chicken"))
                        && Integer.valueOf(4).equals(freedomRitual.getSacrificeMobs().get("minecraft:pig")),
                "mobs=" + (freedomRitual == null ? "-" : freedomRitual.getSacrificeMobs()));
    }

    private static void minerResult() {
        int used = mineDoneTick - mineStartTick;
        BlockPos from = mineCenter.offset(-8, -8, 0);
        BlockPos to = mineCenter.offset(7, 7, 15);
        int air = airCount(from, to);
        boolean bedrockKept = level.getBlockState(mineCenter.offset(2, 2, 4)).is(Blocks.BEDROCK)
                && level.getBlockState(mineCenter.offset(-3, -2, 6)).is(Blocks.BEDROCK);
        check("miner_time", used <= 40, "used=" + used + " tick（要求 ≤ 40）");
        check("miner_volume", air >= 4094, "air=" + air + " / 4096");
        check("miner_bedrock", bedrockKept, "两块基岩都还在=" + bedrockKept);
    }

    private static void freedomResult() {
        pendingFreedomBase = player.getAbilities().getFlyingSpeed();
        pendingFreedomFly = player.getAbilities().mayfly;
        ACSpellRuntime.grantFlight(player, 3, 0.2F);
        boolean granted = player.getAbilities().mayfly
                && Math.abs(player.getAbilities().getFlyingSpeed() - 0.2F) < 1.0E-4F;
        check("freedom_grant", granted,
                "mayfly=" + player.getAbilities().mayfly + " speed=" + player.getAbilities().getFlyingSpeed()
                        + "（原值 speed=" + pendingFreedomBase + " mayfly=" + pendingFreedomFly + "）");
    }

    private static float pendingFreedomBase;
    private static boolean pendingFreedomFly;

    /** 授权只有 3 tick，探针已经等过 5 tick，这里断言 ACSpellRuntime 把它还原了。 */
    private static void freedomExpired() {
        boolean restored = Math.abs(player.getAbilities().getFlyingSpeed() - pendingFreedomBase) < 1.0E-4F
                && player.getAbilities().mayfly == pendingFreedomFly;
        check("freedom_expired", restored,
                "speed=" + player.getAbilities().getFlyingSpeed() + " mayfly=" + player.getAbilities().mayfly
                        + "（应回到 " + pendingFreedomBase + " / " + pendingFreedomFly + "）");
    }

    private static void sacrifice() {
        for (int i = 0; i < 6; i++) {
            Chicken chicken = EntityType.CHICKEN.create(level);
            if (chicken == null) {
                continue;
            }
            chicken.moveTo(origin.getX() + 2.0D + i * 0.6D, origin.getY() + 1.0D, origin.getZ() + 2.0D, 0.0F, 0.0F);
            chicken.setNoAi(true);
            level.addFreshEntity(chicken);
        }
        for (int i = 0; i < 4; i++) {
            Pig pig = EntityType.PIG.create(level);
            if (pig == null) {
                continue;
            }
            pig.moveTo(origin.getX() - 2.0D - i * 0.8D, origin.getY() + 1.0D, origin.getZ() + 2.0D, 0.0F, 0.0F);
            pig.setNoAi(true);
            level.addFreshEntity(pig);
        }
        var need = java.util.Map.of("minecraft:chicken", 4, "minecraft:pig", 4);
        var missingBefore = RitualUtil.missingSacrificeMobs(level, origin, need);
        RitualUtil.consumeSacrificeMobs(level, origin, need);
        int chickensLeft = level.getEntitiesOfClass(Chicken.class, area()).size();
        int pigsLeft = level.getEntitiesOfClass(Pig.class, area()).size();
        check("sacrifice_ready", missingBefore.isEmpty(), "missing=" + missingBefore);
        check("sacrifice_consumed", chickensLeft == 2 && pigsLeft == 0,
                "chickenLeft=" + chickensLeft + " pigLeft=" + pigsLeft);
        // 收尾：把剩下的鸡清掉，避免残留实体污染后续探针
        level.getEntitiesOfClass(Chicken.class, area()).forEach(LivingEntity::discard);
    }

    private static net.minecraft.world.phys.AABB area() {
        return net.minecraft.world.phys.AABB.encapsulatingFullBlocks(
                origin.offset(-12, -4, -12), origin.offset(12, 6, 12));
    }

    private static void finish(ServerTickEvent.Post event) {
        AbyssalCraft.LOGGER.info("[NEWSCROLL] ===== 汇总 PASS={} FAIL={} =====", pass, fail);
        event.getServer().halt(false);
        phase = 99;
    }

    private static void check(String name, boolean ok, String detail) {
        if (ok) {
            ++pass;
        } else {
            ++fail;
        }
        AbyssalCraft.LOGGER.info("[NEWSCROLL] {} {} {}", name, ok ? "PASS" : "FAIL", detail);
    }
}
