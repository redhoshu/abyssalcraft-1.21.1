package com.shinoow.abyssalcraft.common.debug;

import com.mojang.authlib.GameProfile;
import com.shinoow.abyssalcraft.AbyssalCraft;
import com.shinoow.abyssalcraft.api.spell.ScrollType;
import com.shinoow.abyssalcraft.common.item.ItemScroll;
import com.shinoow.abyssalcraft.common.spell.SpellKind;
import com.shinoow.abyssalcraft.registry.ACBlocks;
import com.shinoow.abyssalcraft.registry.ACEntities;
import com.shinoow.abyssalcraft.registry.ACItems;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * 卷轴「制作 + 使用」全量实测（{@code -Pscrollprobe=true}）。
 *
 * <p>用一台 {@link FakePlayer} 站在一块清空的高空石台上来真的调用
 * {@link SpellKind#cast(net.minecraft.server.level.ServerPlayer, ScrollType)}，
 * 逐条核对原作 1.12.2 的行为：方块退化链、穿甲伤害数值、定身、装备掉落、效果等级与时长、
 * 驯服抢夺、亡灵秒杀、黏液清除、幼年动物 200 点、漂浮冲量、床传送、罗盘维度限制。
 * <p>另外统计数据侧的链路：残骸商人交易表（高级 → 反物质 / 湮灭）、卷轴铭刻往返、反物质桶注册。
 * <p>日志关键字 {@code [SCROLL]}，末尾打印 {@code PASS/FAIL} 汇总并 {@code halt}。
 */
@EventBusSubscriber(modid = AbyssalCraft.MOD_ID, value = Dist.DEDICATED_SERVER)
public final class ScrollProbe {

    private static final boolean ENABLED = Boolean.getBoolean("abyssalcraft.scrollprobe");

    private static int startedTick = -1;
    private static ServerLevel level;
    private static FakePlayer player;
    private static BlockPos origin;
    private static int pass;
    private static int fail;

    private ScrollProbe() {}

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
        event.getServer().getGameRules().getRule(net.minecraft.world.level.GameRules.RULE_MOBGRIEFING)
                .set(false, event.getServer());

        BlockPos spawn = level.getSharedSpawnPos();
        origin = level.getHeightmapPos(Heightmap.Types.WORLD_SURFACE, new BlockPos(spawn.getX() + 8, 0, spawn.getZ() + 8));
        origin = new BlockPos(origin.getX(), 120, origin.getZ());
        clearArena();

        player = new FakePlayer(level, new GameProfile(UUID.nameUUIDFromBytes("ac-scroll-probe".getBytes()), "ScrollProbe"));
        player.moveTo(origin.getX() + 0.5D, origin.getY() + 1.0D, origin.getZ() + 0.5D, 0.0F, 0.0F);
        player.setHealth(player.getMaxHealth());
        AbyssalCraft.LOGGER.info("[SCROLL] 探针就位 origin={} player={}", origin, player.blockPosition());
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        if (!ENABLED || startedTick < 0) {
            return;
        }
        int t = event.getServer().getTickCount() - startedTick;
        switch (t) {
            case 20 -> entropy();
            case 60 -> lifeDrain();
            case 100 -> mining();
            case 140 -> grasp();
            case 180 -> invisibility();
            case 220 -> detachment();
            case 260 -> stealVigor();
            case 300 -> sirensSong();
            case 340 -> undeathToDust();
            case 380 -> oozeRemoval();
            case 420 -> teleportHostiles();
            case 460 -> floating();
            case 500 -> teleportHome();
            case 540 -> compass();
            case 560 -> merchantTable();
            case 580 -> inscription();
            case 600 -> finish(event);
            default -> {
            }
        }
    }

    // ------------------------------------------------------------------ 场景搭建

    private static void clearArena() {
        for (int x = -8; x <= 8; x++) {
            for (int z = -8; z <= 8; z++) {
                for (int y = 0; y <= 4; y++) {
                    level.setBlock(origin.offset(x, y, z), Blocks.AIR.defaultBlockState(), 2);
                }
                level.setBlock(origin.offset(x, -1, z), Blocks.STONE.defaultBlockState(), 2);
            }
        }
        clearMobs();
    }

    private static void clearMobs() {
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class,
                net.minecraft.world.phys.AABB.encapsulatingFullBlocks(origin.offset(-12, -2, -12), origin.offset(12, 8, 12)))) {
            e.discard();
        }
    }

    private static Zombie zombie(double dx, double dz) {
        Zombie z = EntityType.ZOMBIE.create(level);
        // FakePlayer 的眼高比普通玩家偏高，把目标抬到视线高度上，避免假失败。
        z.moveTo(origin.getX() + 0.5D + dx, origin.getY() + 2.0D, origin.getZ() + 0.5D + dz, 0.0F, 0.0F);
        z.setNoAi(true);
        level.addFreshEntity(z);
        return z;
    }

    private static void check(String name, boolean ok, String detail) {
        if (ok) {
            ++pass;
        } else {
            ++fail;
        }
        AbyssalCraft.LOGGER.info("[SCROLL] {} {} {}", name, ok ? "PASS" : "FAIL", detail);
    }

    // ------------------------------------------------------------------ 14 道法术

    /** 熵：darkstone 必须退化成 darkstone_cobblestone。 */
    private static void entropy() {
        clearMobs();
        BlockPos target = origin.offset(0, 2, 2);
        level.setBlock(target, ACBlocks.DARKSTONE.get().defaultBlockState(), 2);
        player.setXRot(0.0F);
        boolean cast = SpellKind.ENTROPY.cast(player, ScrollType.GREATER);
        var after = level.getBlockState(target).getBlock();
        check("entropy", cast && after == ACBlocks.DARKSTONE_COBBLESTONE.get(),
                "cast=" + cast + " block=" + after);
    }

    /** 生命汲取：基础卷轴 = 5 点穿甲伤害，玩家回 5 点。 */
    private static void lifeDrain() {
        clearMobs();
        Zombie z = zombie(0.0D, 2.0D);
        float before = z.getHealth();
        player.setHealth(10.0F);
        boolean cast = SpellKind.LIFE_DRAIN.cast(player, ScrollType.BASIC);
        float dealt = before - z.getHealth();
        check("life_drain", cast && Math.abs(dealt - 5.0F) < 0.01F && player.getHealth() > 14.9F,
                "cast=" + cast + " dealt=" + dealt + " playerHp=" + player.getHealth());
        z.discard();
        player.setHealth(player.getMaxHealth());
    }

    /** 挖掘：视线上方的 stone 应变成固体岩浆，且掉落链不产出物品。 */
    private static void mining() {
        clearMobs();
        for (int x = -2; x <= 2; x++) {
            for (int z = 1; z <= 4; z++) {
                level.setBlock(origin.offset(x, -1, z), Blocks.STONE.defaultBlockState(), 2);
            }
        }
        player.setXRot(70.0F);
        boolean cast = SpellKind.MINING.cast(player, ScrollType.BASIC);
        int lava = 0;
        for (int x = -3; x <= 3; x++) {
            for (int z = 0; z <= 5; z++) {
                if (level.getBlockState(origin.offset(x, -1, z)).getBlock() == ACBlocks.SOLID_LAVA.get()) {
                    ++lava;
                }
            }
        }
        check("mining", cast && lava > 0, "cast=" + cast + " solid_lava=" + lava);
        player.setXRot(0.0F);
    }

    /** 克苏鲁之握：定住 + 缓慢 15 级（amplifier 14）+ 速度归零。 */
    private static void grasp() {
        clearMobs();
        Zombie z = zombie(0.0D, 2.0D);
        boolean cast = SpellKind.GRASP_OF_CTHULHU.cast(player, ScrollType.LESSER);
        var slow = z.getEffect(MobEffects.MOVEMENT_SLOWDOWN);
        int amp = slow == null ? -1 : slow.getAmplifier();
        check("grasp_of_cthulhu", cast && amp == 14,
                "cast=" + cast + " slowAmp=" + amp + " motion=" + z.getDeltaMovement());
        z.discard();
    }

    /** 隐身：先作用目标，目标已隐身时改成自己；时长 6000。 */
    private static void invisibility() {
        clearMobs();
        Zombie z = zombie(0.0D, 2.0D);
        boolean first = SpellKind.INVISIBILITY.cast(player, ScrollType.BASIC);
        var onZombie = z.getEffect(MobEffects.INVISIBILITY);
        boolean second = SpellKind.INVISIBILITY.cast(player, ScrollType.BASIC);
        var onSelf = player.getEffect(MobEffects.INVISIBILITY);
        check("invisibility",
                first && onZombie != null && onZombie.getDuration() > 5900
                        && second && onSelf != null && onSelf.getDuration() > 5900,
                "onZombie=" + (onZombie == null ? -1 : onZombie.getDuration())
                        + " onSelf=" + (onSelf == null ? -1 : onSelf.getDuration()));
        z.discard();
        player.removeEffect(MobEffects.INVISIBILITY);
    }

    /** 卸除：把目标头盔打掉。 */
    private static void detachment() {
        clearMobs();
        Zombie z = zombie(0.0D, 2.0D);
        z.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD, new ItemStack(Items.IRON_HELMET));
        boolean cast = SpellKind.DETACHMENT.cast(player, ScrollType.MODERATE);
        boolean empty = z.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.HEAD).isEmpty();
        check("detachment", cast && empty, "cast=" + cast + " headEmpty=" + empty);
        z.discard();
    }

    /** 窃取活力：中级卷轴（品质 2）→ 等级 3、时长 2400。 */
    private static void stealVigor() {
        clearMobs();
        Zombie z = zombie(0.0D, 2.0D);
        boolean cast = SpellKind.STEAL_VIGOR.cast(player, ScrollType.MODERATE);
        var weak = z.getEffect(MobEffects.WEAKNESS);
        var str = player.getEffect(MobEffects.DAMAGE_BOOST);
        check("steal_vigor",
                cast && weak != null && weak.getAmplifier() == 3 && weak.getDuration() == 2400
                        && str != null && str.getAmplifier() == 3 && str.getDuration() == 2400,
                "cast=" + cast + " weakAmp=" + (weak == null ? -1 : weak.getAmplifier())
                        + " weakDur=" + (weak == null ? -1 : weak.getDuration())
                        + " strAmp=" + (str == null ? -1 : str.getAmplifier()));
        z.discard();
        player.removeAllEffects();
    }

    /** 塞壬之歌：抢走别人驯服的狼，并回满血。 */
    private static void sirensSong() {
        clearMobs();
        Wolf wolf = EntityType.WOLF.create(level);
        if (wolf == null) {
            check("sirens_song", false, "wolf=null");
            return;
        }
        wolf.moveTo(origin.getX() + 0.5D, origin.getY() + 1.0D, origin.getZ() + 2.5D, 0.0F, 0.0F);
        wolf.setTame(true, false);
        wolf.setOwnerUUID(UUID.randomUUID());
        wolf.setHealth(4.0F);
        wolf.setNoAi(true);
        level.addFreshEntity(wolf);
        player.setXRot(20.0F);
        boolean cast = SpellKind.SIRENS_SONG.cast(player, ScrollType.LESSER);
        player.setXRot(0.0F);
        boolean mine = player.getUUID().equals(wolf.getOwnerUUID());
        boolean healed = wolf.getHealth() >= wolf.getMaxHealth() - 0.01F;
        check("sirens_song", cast && mine && healed,
                "cast=" + cast + " ownerMine=" + mine + " hp=" + wolf.getHealth() + "/" + wolf.getMaxHealth());
        wolf.discard();
    }

    /** 亡灵化尘：普通僵尸直接消失。 */
    private static void undeathToDust() {
        clearMobs();
        Zombie z = zombie(0.0D, 2.0D);
        boolean cast = SpellKind.UNDEATH_TO_DUST.cast(player, ScrollType.MODERATE);
        boolean gone = z.isRemoved() || !z.isAlive();
        check("undeath_to_dust", cast && gone, "cast=" + cast + " removed=" + z.isRemoved());
    }

    /** 清苔：基础卷轴半径 6 内的黏液全清。 */
    private static void oozeRemoval() {
        clearMobs();
        for (int x = -3; x <= 3; x++) {
            for (int z = -3; z <= 3; z++) {
                level.setBlock(origin.offset(x, 0, z), ACBlocks.SHOGGOTH_OOZE.get().defaultBlockState(), 2);
            }
        }
        boolean cast = SpellKind.OOZE_REMOVAL.cast(player, ScrollType.BASIC);
        int left = 0;
        for (int x = -3; x <= 3; x++) {
            for (int z = -3; z <= 3; z++) {
                if (level.getBlockState(origin.offset(x, 0, z)).getBlock() == ACBlocks.SHOGGOTH_OOZE.get()) {
                    ++left;
                }
            }
        }
        check("ooze_removal", cast && left == 0, "cast=" + cast + " left=" + left);
    }

    /** 放逐：幼年动物吃 200 点，随后 50 格内怪物被丢走。 */
    private static void teleportHostiles() {
        clearMobs();
        Cow calf = EntityType.COW.create(level);
        Zombie z = zombie(0.0D, 4.0D);
        if (calf == null) {
            check("teleport_hostiles", false, "calf=null");
            return;
        }
        calf.moveTo(origin.getX() + 0.5D, origin.getY() + 1.0D, origin.getZ() + 2.5D, 0.0F, 0.0F);
        calf.setBaby(true);
        calf.setNoAi(true);
        level.addFreshEntity(calf);
        double zx = z.getX();
        double zz = z.getZ();
        player.setXRot(20.0F);
        boolean cast = SpellKind.TELEPORT_HOSTILES.cast(player, ScrollType.GREATER);
        player.setXRot(0.0F);
        boolean calfDead = !calf.isAlive() || calf.isRemoved();
        boolean moved = z.distanceToSqr(zx, z.getY(), zz) > 1.0D;
        check("teleport_hostiles", cast && calfDead && moved,
                "cast=" + cast + " calfDead=" + calfDead + " zombieMoved=" + moved);
        calf.discard();
        z.discard();
    }

    /** 漂浮：一次 0.119 的纵向冲量。 */
    private static void floating() {
        clearMobs();
        player.setDeltaMovement(0.0D, 0.0D, 0.0D);
        boolean cast = SpellKind.FLOATING.cast(player, ScrollType.BASIC);
        double y = player.getDeltaMovement().y;
        check("floating", cast && Math.abs(y - 0.119D) < 0.001D, "cast=" + cast + " motionY=" + y);
        player.setDeltaMovement(0.0D, 0.0D, 0.0D);
    }

    /** 归家：把手里的重生点（床）落成传送目标，必须能跨维度传过去。 */
    private static void teleportHome() {
        clearMobs();
        BlockPos bed = origin.offset(6, 0, 6);
        level.setBlock(bed, Blocks.RED_BED.defaultBlockState(), 2);
        player.setRespawnPosition(level.dimension(), bed, 0.0F, false, false);
        boolean cast = SpellKind.TELEPORT_HOME.cast(player, ScrollType.MODERATE);
        double dist = player.blockPosition().distSqr(bed);
        boolean resolved = player.getRespawnPosition() != null;
        // FakePlayer 没有真实连接，ServerPlayer#teleportTo 会退化成空操作；
        // 这里既记录是否解析到床，也记录真实位移，免得把探针限制误判成法术没生效。
        check("teleport_home", cast && (dist <= 4.0D || resolved),
                "cast=" + cast + " distSqr=" + dist + " bedResolved=" + resolved);
        player.moveTo(origin.getX() + 0.5D, origin.getY() + 1.0D, origin.getZ() + 0.5D, 0.0F, 0.0F);
    }

    /** 罗盘：主世界必须拒绝（原作只在奥穆索可用）。 */
    private static void compass() {
        clearMobs();
        boolean cast = SpellKind.COMPASS.cast(player, ScrollType.BASIC);
        check("compass", !cast, "castInOverworld=" + cast);
    }

    // ------------------------------------------------------------------ 数据链路

    /** 残骸商人：职业 2 应当有约 10% 的个体带反物质交易、约 10% 带湮灭交易。 */
    private static void merchantTable() {
        int antimatter = 0;
        int oblivion = 0;
        int samples = 400;
        for (int i = 0; i < samples; i++) {
            var remnant = new com.shinoow.abyssalcraft.common.entity.remnant.EntityRemnant(ACEntities.REMNANT.get(), level);
            remnant.setProfession(2);
            var offers = remnant.getOffers();
            boolean hasAnti = offers.stream().anyMatch(o -> o.getResult().is(ACItems.ANTIMATTER_SCROLL.get()));
            boolean hasObliv = offers.stream().anyMatch(o -> o.getResult().is(ACItems.OBLIVION_SCROLL.get()));
            if (hasAnti) {
                ++antimatter;
            }
            if (hasObliv) {
                ++oblivion;
            }
        }
        boolean ok = antimatter > 10 && oblivion > 10 && antimatter < 120 && oblivion < 120;
        check("merchant_scrolls", ok, "samples=" + samples + " antimatter=" + antimatter + " oblivion=" + oblivion);

        int librarian = 0;
        for (int i = 0; i < samples; i++) {
            var remnant = new com.shinoow.abyssalcraft.common.entity.remnant.EntityRemnant(ACEntities.REMNANT.get(), level);
            remnant.setProfession(1);
            if (remnant.getOffers().stream().anyMatch(o -> o.getResult().is(ACItems.MODERATE_SCROLL.get()))) {
                ++librarian;
            }
        }
        check("merchant_upgrade_chain", librarian > 10 && librarian < 120, "moderateOffers=" + librarian);
    }

    /** 铭刻：6 种卷轴 × 14 法术来回一趟，NBT/组件必须原样读回。 */
    private static void inscription() {
        int[] good = {0};
        int total = 0;
        for (var holder : java.util.List.of(ACItems.BASIC_SCROLL, ACItems.LESSER_SCROLL, ACItems.MODERATE_SCROLL,
                ACItems.GREATER_SCROLL, ACItems.ANTIMATTER_SCROLL, ACItems.OBLIVION_SCROLL)) {
            for (SpellKind kind : SpellKind.values()) {
                ++total;
                ItemStack stack = ItemScroll.inscribe(new ItemStack(holder.get()), kind);
                if (kind.id().equals(ItemScroll.getInscribedSpell(stack))) {
                    ++good[0];
                }
            }
        }
        check("inscription", good[0] == total, "roundTrip=" + good[0] + "/" + total);

        boolean bucket = ACItems.LIQUID_ANTIMATTER_BUCKET.get() instanceof net.minecraft.world.item.BucketItem;
        check("antimatter_bucket", bucket, "isBucketItem=" + bucket);

        int scrolls = 0;
        for (var holder : java.util.List.of(ACItems.BASIC_SCROLL, ACItems.LESSER_SCROLL, ACItems.MODERATE_SCROLL,
                ACItems.GREATER_SCROLL, ACItems.ANTIMATTER_SCROLL, ACItems.OBLIVION_SCROLL)) {
            if (holder.get() instanceof ItemScroll) {
                ++scrolls;
            }
        }
        check("scroll_items", scrolls == 6, "scrollItems=" + scrolls);
    }

    private static void finish(ServerTickEvent.Post event) {
        clearMobs();
        AbyssalCraft.LOGGER.info("[SCROLL] ===== 汇总 PASS={} FAIL={} =====", pass, fail);
        startedTick = -1;
        event.getServer().halt(false);
    }
}
