package com.shinoow.abyssalcraft.common.spell;

import com.shinoow.abyssalcraft.api.spell.ScrollType;
import com.shinoow.abyssalcraft.common.damage.ACDamageTypes;
import com.shinoow.abyssalcraft.common.entity.misc.EntityCompassTentacle;
import com.shinoow.abyssalcraft.common.world.ACDimensionIds;
import com.shinoow.abyssalcraft.registry.ACBlocks;
import com.shinoow.abyssalcraft.registry.ACEntities;
import com.shinoow.abyssalcraft.registry.ACSounds;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * 死灵之书里的 14 道法术，逐个对照原作 {@code common/spells/*.java} 的 1.12.2 实现。
 * <p>
 * 每道法术声明 PE 消耗、卷轴下限与是否蓄力；效果集中在 {@link #cast(ServerPlayer, ScrollType)} 里分派。
 * 品质（{@link ScrollType}）会参与数值计算：生命汲取伤害、克苏鲁之握周期伤害、窃取活力的等级时长、
 * 矿采的平面宽度与硬度预算、脱装的二连次数、清苔的立方半径，都是原作 {@code scrollType.getQuality()} 的直接映射。
 * <p>
 * 原作把「射线找目标」放在客户端、服务端只收目标 id（{@code processEntitySpell}）；
 * 1.21 的服务端拿得到玩家视角朝向，因此直接在服务端做等价的射线检测，行为一致且少一次往返。
 */
public enum SpellKind {

    // 最后一列是原作的 {@code setRequiresCharging()}：true = 按住右键蓄力 50 tick 才施放，false = 点一下立即施放。
    // 11 道蓄力、3 道瞬发（熵 / 漂浮 / 克苏鲁之握），与原作 Spell 子类逐一对应。
    COMPASS("compass", 1000, Target.SELF, ScrollType.BASIC, true),
    DETACHMENT("detachment", 100, Target.ENTITY, ScrollType.MODERATE, true),
    ENTROPY("entropy", 0, Target.AREA, ScrollType.GREATER, false),
    FLOATING("floating", 15, Target.SELF, ScrollType.BASIC, false),
    GRASP_OF_CTHULHU("grasp_of_cthulhu", 20, Target.ENTITY, ScrollType.LESSER, false),
    INVISIBILITY("invisibility", 500, Target.SELF, ScrollType.BASIC, true),
    LIFE_DRAIN("life_drain", 100, Target.ENTITY, ScrollType.BASIC, true),
    MINING("mining", 500, Target.BLOCK, ScrollType.BASIC, true),
    OOZE_REMOVAL("ooze_removal", 100, Target.AREA, ScrollType.BASIC, true),
    SIRENS_SONG("sirens_song", 1000, Target.AREA, ScrollType.LESSER, true),
    STEAL_VIGOR("steal_vigor", 500, Target.ENTITY, ScrollType.BASIC, true),
    TELEPORT_HOME("teleport_home", 1000, Target.SELF, ScrollType.MODERATE, true),
    TELEPORT_HOSTILES("teleport_hostiles", 10000, Target.AREA, ScrollType.GREATER, true),
    UNDEATH_TO_DUST("undeath_to_dust", 1000, Target.AREA, ScrollType.MODERATE, true),
    // 以下两道是本移植新增（原作 1.12.2 没有），只由专属卷轴提供，见 ACRituals 的 minerScroll / freedomScroll。
    MINER("miner", 5000, Target.BLOCK, ScrollType.UNIQUE, true),
    FREEDOM("freedom", 2500, Target.SELF, ScrollType.UNIQUE, true);

    /** 法术目标形态，界面上用来提示。 */
    public enum Target { SELF, ENTITY, BLOCK, AREA }

    /** 原作 {@code EntityTargetSpell#getRange()} 的默认值：15 格。 */
    public static final double ENTITY_RANGE = 15.0D;

    private final String id;
    private final int peCost;
    private final Target target;
    private final ScrollType scrollType;
    private final boolean requiresCharging;

    SpellKind(String id, int peCost, Target target, ScrollType scrollType, boolean requiresCharging) {
        this.id = id;
        this.peCost = peCost;
        this.target = target;
        this.scrollType = scrollType;
        this.requiresCharging = requiresCharging;
    }

    /** 原作 {@code Spell#requiresCharging()}：是否按住右键蓄力才施放。 */
    public boolean requiresCharging() {
        return this.requiresCharging;
    }

    /** 原作 {@code ItemScroll#getMaxItemUseDuration}：蓄力型 50 tick，瞬发型 0。 */
    public int useDuration() {
        return this.requiresCharging ? 50 : 0;
    }

    /** 原作 {@code Spell#getScrollType()}：施放这道法术所需的最低卷轴等级。 */
    public ScrollType scrollType() {
        return this.scrollType;
    }

    /** 按法术 id（原作 NBT {@code Spell} 里的字符串）反查。 */
    public static SpellKind byId(String id) {
        for (SpellKind kind : values()) {
            if (kind.id.equals(id)) {
                return kind;
            }
        }
        return null;
    }

    public String id() {
        return this.id;
    }

    /**
     * 原作 {@code SPELLS} 分类的 14 个独立开关（{@code entropy_spell} 等），
     * 关掉之后该法术既不能起手，也不能施放。
     */
    public boolean enabled() {
        return switch (this) {
            case COMPASS -> com.shinoow.abyssalcraft.config.ACConfig.flag(
                    com.shinoow.abyssalcraft.config.ACConfig.SPELL_ELDRITCH_DIRECTIONS);
            case DETACHMENT -> com.shinoow.abyssalcraft.config.ACConfig.flag(
                    com.shinoow.abyssalcraft.config.ACConfig.SPELL_DETACHMENT);
            case ENTROPY -> com.shinoow.abyssalcraft.config.ACConfig.flag(
                    com.shinoow.abyssalcraft.config.ACConfig.SPELL_ENTROPY);
            case FLOATING -> com.shinoow.abyssalcraft.config.ACConfig.flag(
                    com.shinoow.abyssalcraft.config.ACConfig.SPELL_FLOATING);
            case GRASP_OF_CTHULHU -> com.shinoow.abyssalcraft.config.ACConfig.flag(
                    com.shinoow.abyssalcraft.config.ACConfig.SPELL_GRASP_OF_CTHULHU);
            case INVISIBILITY -> com.shinoow.abyssalcraft.config.ACConfig.flag(
                    com.shinoow.abyssalcraft.config.ACConfig.SPELL_HIDE_FROM_THE_EYE);
            case LIFE_DRAIN -> com.shinoow.abyssalcraft.config.ACConfig.flag(
                    com.shinoow.abyssalcraft.config.ACConfig.SPELL_LIFE_DRAIN);
            case MINING -> com.shinoow.abyssalcraft.config.ACConfig.flag(
                    com.shinoow.abyssalcraft.config.ACConfig.SPELL_MINING);
            case OOZE_REMOVAL -> com.shinoow.abyssalcraft.config.ACConfig.flag(
                    com.shinoow.abyssalcraft.config.ACConfig.SPELL_OOZE_REMOVAL);
            case SIRENS_SONG -> com.shinoow.abyssalcraft.config.ACConfig.flag(
                    com.shinoow.abyssalcraft.config.ACConfig.SPELL_SIRENS_SONG);
            case STEAL_VIGOR -> com.shinoow.abyssalcraft.config.ACConfig.flag(
                    com.shinoow.abyssalcraft.config.ACConfig.SPELL_STEAL_VIGOR);
            case TELEPORT_HOME -> com.shinoow.abyssalcraft.config.ACConfig.flag(
                    com.shinoow.abyssalcraft.config.ACConfig.SPELL_TELEPORT_HOME);
            case TELEPORT_HOSTILES -> com.shinoow.abyssalcraft.config.ACConfig.flag(
                    com.shinoow.abyssalcraft.config.ACConfig.SPELL_SACRIFICIAL_INTERDICTION);
            case UNDEATH_TO_DUST -> com.shinoow.abyssalcraft.config.ACConfig.flag(
                    com.shinoow.abyssalcraft.config.ACConfig.SPELL_UNDEATH_TO_DUST);
            // 新增法术不占用原作的 14 个配置开关，始终可用（避免破坏「配置项总数 = 143」的对照）。
            case MINER, FREEDOM -> true;
        };
    }

    public int peCost() {
        return this.peCost;
    }

    public Target target() {
        return this.target;
    }

    /** 命令用入口：按 BASIC 品质施放（原作命令也只给了法术 id）。 */
    public boolean cast(ServerPlayer player) {
        return cast(player, ScrollType.BASIC);
    }

    /**
     * 施放法术。返回 false = 没找到合用的目标/没有可转化的方块，PE 不该扣除。
     *
     * @param quality 卷轴品质，参与数值计算（伤害、范围、时长），对应原作 {@code castSpellOnTarget(..., scrollType)}
     */
    public boolean cast(ServerPlayer player, ScrollType quality) {
        if (!this.enabled()) {
            return false;
        }
        ScrollType q = quality == null ? ScrollType.BASIC : quality;
        ServerLevel level = player.serverLevel();
        return switch (this) {
            case COMPASS -> castCompass(player, level);
            case DETACHMENT -> castDetachment(player, level, q);
            case ENTROPY -> castEntropy(player, level);
            case FLOATING -> castFloating(player);
            case GRASP_OF_CTHULHU -> castGrasp(player, level, q);
            case INVISIBILITY -> castInvisibility(player, level);
            case LIFE_DRAIN -> castLifeDrain(player, level, q);
            case MINING -> castMining(player, level, q);
            case OOZE_REMOVAL -> castOozeRemoval(player, level, q);
            case SIRENS_SONG -> castSirensSong(player, level);
            case STEAL_VIGOR -> castStealVigor(player, level, q);
            case TELEPORT_HOME -> castTeleportHome(player);
            case TELEPORT_HOSTILES -> castTeleportHostiles(player, level);
            case UNDEATH_TO_DUST -> castUndeathToDust(player, level);
            case MINER -> castMiner(player, level);
            case FREEDOM -> castFreedom(player, level);
        };
    }

    // ------------------------------------------------------------------ 目标获取

    /**
     * 原作 {@code SpellUtils.rayTraceTarget(range)}：沿视线取最近的、可被玩家攻击的生物。
     * <p>range 默认 15 格（{@code EntityTargetSpell#getRange()}）。
     */
    private static LivingEntity rayTarget(ServerPlayer player, double range) {
        Level level = player.level();
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getLookAngle();
        Vec3 end = eye.add(look.scale(range));
        AABB search = player.getBoundingBox().expandTowards(look.scale(range)).inflate(1.0D);
        LivingEntity best = null;
        double bestDist = range * range;
        for (Entity e : level.getEntities(player, search, e -> e instanceof LivingEntity le && le.isAlive() && le != player)) {
            if (e instanceof Player other && (other.isCreative() || other.isSpectator())) {
                continue;
            }
            // 原作 SpellUtils#canPlayerHurt：目标是玩家时还要过 canAttackPlayer（同队/友伤规则）
            if (e instanceof Player other && !player.canHarmPlayer(other)) {
                continue;
            }
            AABB box = e.getBoundingBox().inflate(0.3D + e.getPickRadius());
            var clip = box.clip(eye, end);
            if (clip.isEmpty()) {
                continue;
            }
            double d = eye.distanceToSqr(clip.get());
            if (d < bestDist && player.hasLineOfSight(e)) {
                bestDist = d;
                best = (LivingEntity) e;
            }
        }
        return best;
    }

    /** 原作 {@code rayTraceBlocks(..., true, false, true)}：撞到液体也停（矿采用）。 */
    private static BlockHitResult rayBlock(ServerPlayer player, double reach, boolean stopOnLiquid) {
        Vec3 eye = player.getEyePosition();
        Vec3 end = eye.add(player.getLookAngle().scale(reach));
        return player.level().clip(new ClipContext(eye, end, ClipContext.Block.OUTLINE,
                stopOnLiquid ? ClipContext.Fluid.ANY : ClipContext.Fluid.NONE, player));
    }

    private static void fx(ServerLevel level, Vec3 at, int count) {
        level.sendParticles(ParticleTypes.PORTAL, at.x, at.y, at.z, count, 0.3, 0.4, 0.3, 0.05);
    }

    /**
     * 原作 {@code spawnPEStream(pos, target, dim)}：从施法者到目标拉一条能量流。
     * <p>
     * 逐点发 {@code abyssalcraft:pe_stream}（密度 15，速度 {@code dir*0.1, 0.15, dir*0.1}），
     * 与原作 {@code PEStreamMessage → ParticleUtil.spawnParticleLine(...)} 的参数完全一致；
     * {@code ServerLevel#sendParticles} 自带 32 格范围裁剪，对应原作的 30 格广播半径。
     * </p>
     */
    private static void peStream(ServerLevel level, Vec3 from, Vec3 to) {
        Vec3 dir = to.subtract(from);
        double len = dir.length();
        if (len <= 0.0D) {
            return;
        }
        Vec3 unit = dir.normalize();
        for (double i = 0; i < len * 15.0D; i += 1.0D) {
            double s = i / 15.0D;
            level.sendParticles(com.shinoow.abyssalcraft.registry.ACParticles.PE_STREAM.get(),
                    from.x + unit.x * s, from.y + unit.y * s, from.z + unit.z * s,
                    0, unit.x * 0.1D, 0.15D, unit.z * 0.1D, 1.0D);
        }
    }

    /** 原作 {@code spawnParticle(FLAME, ...)} 拉出的火焰粒子线。 */
    private static void flameLine(ServerLevel level, Vec3 from, Vec3 to) {
        Vec3 dir = to.subtract(from);
        double len = dir.length();
        Vec3 unit = dir.normalize();
        int steps = (int) (len * 15);
        for (int i = 0; i < steps; i++) {
            double i1 = i / 15.0D;
            level.sendParticles(ParticleTypes.FLAME, from.x + unit.x * i1, from.y + unit.y * i1,
                    from.z + unit.z * i1, 1, unit.x * 0.1, 0.15, unit.z * 0.1, 1.0);
        }
    }

    private static boolean isBoss(LivingEntity e) {
        return e instanceof EnderDragon || e instanceof WitherBoss
                || e.getTags().contains("abyssalcraft_boss");
    }

    // ------------------------------------------------------------------ 具体效果

    /**
     * 指北（{@code CompassSpell}）：只在奥穆索生效。
     * <p>原作：生成一只 {@code EntityCompassTentacle} + 播 {@code ACSounds.compass}（音量 3）+ 对玩家说一句台词。
     */
    private static boolean castCompass(ServerPlayer player, ServerLevel level) {
        if (!level.dimension().equals(ACDimensionIds.OMOTHOL)) {
            return false;
        }
        BlockPos pos = player.blockPosition();
        EntityCompassTentacle tentacle = ACEntities.COMPASS_TENTACLE.get().create(level);
        if (tentacle != null) {
            tentacle.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, 0.0F, 0.0F);
            level.addFreshEntity(tentacle);
        }
        level.playSound(null, pos, ACSounds.MISC_COMPASS.get(), SoundSource.PLAYERS, 3.0F, 1.0F);
        player.sendSystemMessage(Component.literal("Ftah J'zahar fhtagn, nog"));
        return true;
    }

    /**
     * 卸除（{@code DetachmentSpell}）：随机卸掉目标身上一件装备并落地。
     * <p>品质高于 MODERATE（即大卷轴）时二连击，相当于一次卸两件。
     */
    private static boolean castDetachment(ServerPlayer player, ServerLevel level, ScrollType q) {
        LivingEntity target = rayTarget(player, ENTITY_RANGE);
        if (target == null) {
            return false;
        }
        int first = detachOne(player, target);
        if (first == 0) {
            return false;
        }
        if (q.getQuality() > ScrollType.MODERATE.getQuality()) {
            detachOne(player, target);
        }
        fx(level, target.getEyePosition(), 24);
        level.playSound(null, target.blockPosition(), SoundEvents.ITEM_BREAK, SoundSource.PLAYERS, 1.0F, 0.8F);
        return true;
    }

    private static int detachOne(ServerPlayer player, LivingEntity target) {
        List<net.minecraft.world.entity.EquipmentSlot> slots = new ArrayList<>();
        for (net.minecraft.world.entity.EquipmentSlot slot : net.minecraft.world.entity.EquipmentSlot.values()) {
            if (target.hasItemInSlot(slot)) {
                slots.add(slot);
            }
        }
        if (slots.isEmpty()) {
            return 0;
        }
        var slot = slots.get(player.getRandom().nextInt(slots.size()));
        ItemStack stack = target.getItemBySlot(slot);
        target.setItemSlot(slot, ItemStack.EMPTY);
        target.spawnAtLocation(stack);
        return 1;
    }

    /**
     * 熵（{@code EntropySpell}）：把视线 16 格内的方块按固定退化链降一级，并把溢出的 5~9 PE 灌给快捷栏第一件能量容器。
     * <p>退化链：各维度原石→对应圆石；石头→圆石；各圆石/圆石→砂砾；砂砾→沙子；沙子→空气。
     */
    private static boolean castEntropy(ServerPlayer player, ServerLevel level) {
        BlockHitResult hit = rayBlock(player, 16.0D, false);
        if (hit.getType() != HitResult.Type.BLOCK) {
            return false;
        }
        BlockPos pos = hit.getBlockPos();
        BlockState degraded = degradation(level.getBlockState(pos));
        if (degraded == null || !level.mayInteract(player, pos)) {
            return false;
        }
        level.destroyBlock(pos, false);
        level.setBlock(pos, degraded, 3);
        peStream(level, player.getEyePosition(), Vec3.atCenterOf(pos));
        for (int i = 0; i < 9; i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (com.shinoow.abyssalcraft.common.energy.ItemPE.accepts(stack)) {
                com.shinoow.abyssalcraft.common.energy.ItemPE.add(stack, 5 + level.random.nextInt(5));
                break;
            }
        }
        return true;
    }

    private static BlockState degradation(BlockState state) {
        Block b = state.getBlock();
        if (b == ACBlocks.DARKSTONE.get()) {
            return ACBlocks.DARKSTONE_COBBLESTONE.get().defaultBlockState();
        }
        if (b == ACBlocks.ABYSSAL_STONE.get()) {
            return ACBlocks.ABYSSAL_COBBLESTONE.get().defaultBlockState();
        }
        if (b == ACBlocks.CORALIUM_STONE.get()) {
            return ACBlocks.CORALIUM_COBBLESTONE.get().defaultBlockState();
        }
        if (b == ACBlocks.DREADSTONE.get()) {
            return ACBlocks.DREADSTONE_COBBLESTONE.get().defaultBlockState();
        }
        if (b == ACBlocks.ELYSIAN_STONE.get()) {
            return ACBlocks.ELYSIAN_COBBLESTONE.get().defaultBlockState();
        }
        if (b == Blocks.STONE) {
            return Blocks.COBBLESTONE.defaultBlockState();
        }
        if (b == ACBlocks.DARKSTONE_COBBLESTONE.get() || b == ACBlocks.ABYSSAL_COBBLESTONE.get()
                || b == ACBlocks.CORALIUM_COBBLESTONE.get() || b == ACBlocks.DREADSTONE_COBBLESTONE.get()
                || b == ACBlocks.ELYSIAN_COBBLESTONE.get() || b == Blocks.COBBLESTONE) {
            return Blocks.GRAVEL.defaultBlockState();
        }
        if (b == Blocks.GRAVEL) {
            return Blocks.SAND.defaultBlockState();
        }
        if (b == Blocks.SAND) {
            return Blocks.AIR.defaultBlockState();
        }
        return null;
    }

    /**
     * 漂浮（{@code FloatingSpell}）：不是漂浮药水，而是一次 {@code motionY = 0.119} 的小冲量，并清掉摔落高度。
     */
    private static boolean castFloating(ServerPlayer player) {
        Vec3 motion = player.getDeltaMovement();
        player.setDeltaMovement(motion.x, 0.119D, motion.z);
        player.resetFallDistance();
        player.hurtMarked = true;
        return true;
    }

    /**
     * 克苏鲁之握（{@code GraspofCthulhuSpell}）：定住目标（速度清零 + 踩蛛网 + 缓慢 15 级 10 tick），
     * 并且目标每 20 tick 只要血还大于 1 就吃一次品质点穿甲伤害。
     */
    private static boolean castGrasp(ServerPlayer player, ServerLevel level, ScrollType q) {
        LivingEntity target = rayTarget(player, ENTITY_RANGE);
        if (target == null) {
            return false;
        }
        target.setDeltaMovement(Vec3.ZERO);
        target.setSprinting(false);
        target.hurtMarked = true;
        target.makeStuckInBlock(Blocks.COBWEB.defaultBlockState(), new Vec3(0.25D, 0.05D, 0.25D));
        target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 10, 14, false, false));
        if (target.tickCount % 20 == 0 && target.getHealth() > 1.0F) {
            target.hurt(ACDamageTypes.spellPiercing(level, player), q.getQuality());
        }
        fx(level, target.getEyePosition(), 20);
        return true;
    }

    /**
     * 隐身（{@code InvisibilitySpell}）：6000 tick。优先作用于瞄到的目标；目标已经隐身就改成自己。
     */
    private static boolean castInvisibility(ServerPlayer player, ServerLevel level) {
        LivingEntity target = rayTarget(player, ENTITY_RANGE);
        if (target != null && !target.hasEffect(MobEffects.INVISIBILITY)) {
            target.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 6000, 0, false, false));
            return true;
        }
        if (!player.hasEffect(MobEffects.INVISIBILITY)) {
            player.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 6000, 0, false, false));
            return true;
        }
        return false;
    }

    /**
     * 生命汲取（{@code LifeDrainSpell}）：穿甲绝对伤害 {@code 5 + 2.5 × 品质}，施法者回等量血，并拉一条火焰粒子线。
     */
    private static boolean castLifeDrain(ServerPlayer player, ServerLevel level, ScrollType q) {
        LivingEntity target = rayTarget(player, ENTITY_RANGE);
        if (target == null || !target.isAlive()) {
            return false;
        }
        float amount = 5.0F + 2.5F * q.getQuality();
        if (target.hurt(ACDamageTypes.spellPiercing(level, player), amount)) {
            player.heal(amount);
            flameLine(level, player.getEyePosition(), target.getEyePosition());
            return true;
        }
        return false;
    }

    /**
     * 挖掘（{@code MiningSpell}）：沿视线把命中面往后一层层「平面推进」。
     * <ul>
     *   <li>内圈（{@code getPositions}，宽 {@code 3+品质}）里，可提炼的方块变成固体岩浆、水变空气、珊瑚石变液态珊瑚；</li>
     *   <li>外圈（{@code getOuterPositions}）里，可转化的方块（圆石→原石、沙子→玻璃、深渊沙→深渊玻璃）直接置换；</li>
     *   <li>硬度预算 {@code 500×(品质+1)}（品质 ≥ GREATER 再加 1000），层数上限 {@code 128×(品质+1)}（再加 256）。</li>
     * </ul>
     * 预算耗尽或层数到顶就停，全程不掉落物品。
     */
    private static boolean castMining(ServerPlayer player, ServerLevel level, ScrollType q) {
        BlockHitResult hit = rayBlock(player, 16.0D, true);
        if (hit.getType() != HitResult.Type.BLOCK) {
            return false;
        }
        Direction facing = hit.getDirection().getOpposite();
        double hardness = 0.0D;
        double maxHardness = 500.0D * (q.getQuality() + 1);
        int maxDepth = 128 * (q.getQuality() + 1);
        if (q.getQuality() >= ScrollType.GREATER.getQuality()) {
            maxHardness += 1000.0D;
            maxDepth += 256;
        }
        int changed = 0;
        boolean any = false;
        BlockPos origin = hit.getBlockPos();
        for (int i = 0; hardness < maxHardness; i++) {
            BlockPos layer = origin.relative(facing, i);
            for (BlockPos pos : positions(layer, facing, q)) {
                if (!level.mayInteract(player, pos)) {
                    continue;
                }
                BlockState current = level.getBlockState(pos);
                BlockState remains = remains(current);
                if (remains != null) {
                    hardness += hardnessOf(level, pos, current);
                    if (i == 0) {
                        level.destroyBlock(pos, false);
                    }
                    level.setBlock(pos, remains, 3);
                    any = true;
                    ++changed;
                    if (hardness >= maxHardness) {
                        break;
                    }
                } else {
                    BlockState result = result(current);
                    if (result != null) {
                        hardness += hardnessOf(level, pos, current);
                        // 原作内圈 else 分支只 destroyBlock 两次（等价一次、不掉落），并不把方块换成 result；
                        // 「圆石 → 原石」这类置换只发生在 getOuterPositions 那一圈。
                        level.destroyBlock(pos, false);
                        any = true;
                        ++changed;
                        if (hardness >= maxHardness) {
                            break;
                        }
                    }
                }
            }
            for (BlockPos pos : outerPositions(layer, facing, q)) {
                if (!level.mayInteract(player, pos)) {
                    continue;
                }
                BlockState current = level.getBlockState(pos);
                BlockState result = result(current);
                if (result == null) {
                    continue;
                }
                hardness += hardnessOf(level, pos, current);
                if (i == 0) {
                    level.destroyBlock(pos, false);
                }
                level.setBlock(pos, result, 3);
                any = true;
                ++changed;
                if (hardness >= maxHardness) {
                    break;
                }
            }
            if (i >= maxDepth) {
                break;
            }
        }
        if (any) {
            level.playSound(null, origin, SoundEvents.STONE_BREAK, SoundSource.PLAYERS, 1.0F, 0.9F);
        }
        if (Boolean.getBoolean("abyssalcraft.spellprobe")) {
            com.shinoow.abyssalcraft.AbyssalCraft.LOGGER.info("[SPELLTRACE] mining changed={} budget={} center={}",
                    changed, Math.round(hardness), origin);
        }
        return any;
    }

    private static double hardnessOf(ServerLevel level, BlockPos pos, BlockState state) {
        float base = state.getDestroySpeed(level, pos);
        if (base < 0) {
            return 0.0D;
        }
        return base * (state.liquid() ? 0.5D : 2.0D);
    }

    /** 原作 {@code MiningSpell#getRemains}：可被「炼成」的方块。 */
    private static BlockState remains(BlockState state) {
        Block b = state.getBlock();
        if (b == Blocks.STONE || b == Blocks.DIRT || b == ACBlocks.DARKSTONE.get()
                || b == ACBlocks.ABYSSAL_STONE.get() || b == ACBlocks.DREADSTONE.get()
                || b == ACBlocks.ELYSIAN_STONE.get() || b == ACBlocks.OMOTHOL_STONE.get()
                || b == ACBlocks.MONOLITHSTONE.get() || b == Blocks.GRAVEL
                || b == Blocks.SANDSTONE || b == ACBlocks.DREADLANDS_DIRT.get()) {
            return ACBlocks.SOLID_LAVA.get().defaultBlockState();
        }
        if (b == Blocks.WATER) {
            return Blocks.AIR.defaultBlockState();
        }
        if (b == ACBlocks.CORALIUM_STONE.get()) {
            return ACBlocks.LIQUID_CORALIUM.get().defaultBlockState();
        }
        return null;
    }

    /** 原作 {@code MiningSpell#getResult}：可被「置换」的方块。 */
    private static BlockState result(BlockState state) {
        Block b = state.getBlock();
        if (b == Blocks.COBBLESTONE) {
            return Blocks.STONE.defaultBlockState();
        }
        if (b == ACBlocks.DARKSTONE_COBBLESTONE.get()) {
            return ACBlocks.DARKSTONE.get().defaultBlockState();
        }
        if (b == ACBlocks.ABYSSAL_COBBLESTONE.get()) {
            return ACBlocks.ABYSSAL_STONE.get().defaultBlockState();
        }
        if (b == ACBlocks.CORALIUM_COBBLESTONE.get()) {
            return ACBlocks.CORALIUM_STONE.get().defaultBlockState();
        }
        if (b == ACBlocks.DREADSTONE_COBBLESTONE.get()) {
            return ACBlocks.DREADSTONE.get().defaultBlockState();
        }
        if (b == ACBlocks.ELYSIAN_COBBLESTONE.get()) {
            return ACBlocks.ELYSIAN_STONE.get().defaultBlockState();
        }
        if (b == Blocks.SAND) {
            return Blocks.GLASS.defaultBlockState();
        }
        if (b == Blocks.RED_SAND) {
            return Blocks.RED_STAINED_GLASS.defaultBlockState();
        }
        if (b == ACBlocks.ABYSSAL_SAND.get()) {
            return ACBlocks.ABYSSAL_SAND_GLASS.get().defaultBlockState();
        }
        return null;
    }

    /** 原作 {@code getPositions}：命中面平面，宽 {@code 2q+3}（min=-(2+q)、max=1+q）。 */
    static Set<BlockPos> positions(BlockPos pos, Direction facing, ScrollType q) {
        int min = -1 * (2 + q.getQuality());
        int max = 1 + q.getQuality();
        Set<BlockPos> out = new HashSet<>();
        Direction.Axis axis = facing.getAxis();
        if (axis.isHorizontal()) {
            for (int i = max; i > min; i--) {
                for (int j = max; j > min; j--) {
                    out.add(pos.offset(axis == Direction.Axis.Z ? i : 0, j, axis == Direction.Axis.X ? i : 0));
                }
            }
        } else {
            for (int i = max; i > min; i--) {
                for (int j = max; j > min; j--) {
                    out.add(pos.offset(i, 0, j));
                }
            }
        }
        return out;
    }

    /** 原作 {@code getOuterPositions}：比内圈再向外扩一圈（min=-(3+q)、max=2+q），减掉内圈。 */
    static Set<BlockPos> outerPositions(BlockPos pos, Direction facing, ScrollType q) {
        int min = -1 * (3 + q.getQuality());
        int max = 2 + q.getQuality();
        Set<BlockPos> out = new HashSet<>();
        Direction.Axis axis = facing.getAxis();
        if (axis.isHorizontal()) {
            for (int i = max; i > min; i--) {
                for (int j = max; j > min; j--) {
                    out.add(pos.offset(axis == Direction.Axis.Z ? i : 0, j, axis == Direction.Axis.X ? i : 0));
                }
            }
        } else {
            for (int i = max; i > min; i--) {
                for (int j = max; j > min; j--) {
                    out.add(pos.offset(i, 0, j));
                }
            }
        }
        out.removeAll(positions(pos, facing, q));
        return out;
    }

    /** 清苔（{@code OozeRemovalSpell}）：{@code 6×(品质+1)} 的立方体内所有修格斯黏液直接抹掉。 */
    private static boolean castOozeRemoval(ServerPlayer player, ServerLevel level, ScrollType q) {
        int dist = 6 * (q.getQuality() + 1);
        BlockPos origin = player.blockPosition();
        int removed = 0;
        for (BlockPos pos : BlockPos.betweenClosed(origin.offset(-dist, -dist, -dist), origin.offset(dist, dist, dist))) {
            if (level.getBlockState(pos).is(ACBlocks.SHOGGOTH_OOZE.get())) {
                level.destroyBlock(pos, false);
                level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, ACBlocks.SHOGGOTH_OOZE.get().defaultBlockState()),
                        pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, 4, 0.2D, 0.2D, 0.2D, 0.02D);
                ++removed;
            }
        }
        return removed > 0;
    }

    /**
     * 塞壬之歌（{@code SirensSongSpell}）：只对「别人驯服的」可驯服生物 / 马生效，抢过来并回满血。
     * <p>自己已经驯服的、野生的，都不满足条件。
     */
    private static boolean castSirensSong(ServerPlayer player, ServerLevel level) {
        LivingEntity target = rayTarget(player, ENTITY_RANGE);
        if (target == null) {
            return false;
        }
        boolean stolen = false;
        if (target instanceof TamableAnimal tameable) {
            // 原作判据是 `!isOwner(player)`：野生的也算「不是你的」，同样能被驯服。
            if (tameable.isTame() && player.getUUID().equals(tameable.getOwnerUUID())) {
                return false;
            }
            tameable.tame(player);
            stolen = true;
        } else if (target instanceof AbstractHorse horse) {
            if (player.getUUID().equals(horse.getOwnerUUID())) {
                return false;
            }
            horse.setTamed(true);
            horse.setOwnerUUID(player.getUUID());
            stolen = true;
        }
        if (!stolen) {
            return false;
        }
        target.setHealth(target.getMaxHealth());
        level.playSound(null, target.blockPosition(), SoundEvents.AMBIENT_CAVE.value(), SoundSource.PLAYERS, 1.0F, 1.4F);
        fx(level, target.getEyePosition(), 24);
        return true;
    }

    /**
     * 窃取活力（{@code StealVigorSpell}）：目标吃虚弱 / 缓慢 / 挖掘疲劳，自己拿力量 / 速度 / 急迫。
     * <p>等级 = 品质+1，时长 = 600 + 600×(品质+1)。
     */
    private static boolean castStealVigor(ServerPlayer player, ServerLevel level, ScrollType q) {
        LivingEntity target = rayTarget(player, ENTITY_RANGE);
        if (target == null) {
            return false;
        }
        int lvl = q.getQuality() + 1;
        int duration = 600 + 600 * lvl;
        target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, duration, lvl));
        target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, duration, lvl));
        target.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, duration, lvl));
        player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, duration, lvl));
        player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, duration, lvl));
        player.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, duration, lvl));
        fx(level, target.getEyePosition(), 24);
        return true;
    }

    /**
     * 归家（{@code TeleportHomeSpell}）：传送到重生点（床）。
     * <p>同维度直接挪位置，跨维度整维传送；没设重生点返回 false。
     */
    private static boolean castTeleportHome(ServerPlayer player) {
        BlockPos bed = player.getRespawnPosition();
        if (bed == null) {
            return false;
        }
        var respawnDim = player.getRespawnDimension();
        ServerLevel target = player.server.getLevel(respawnDim);
        if (target == null) {
            return false;
        }
        if (player.level().dimension().equals(respawnDim)) {
            // 原作同维度分支走 setPositionAndUpdate（= 直接挪位置）。
            player.teleportTo(bed.getX() + 0.5D, bed.getY(), bed.getZ() + 0.5D);
        } else {
            player.teleportTo(target, bed.getX() + 0.5D, bed.getY(), bed.getZ() + 0.5D, player.getYRot(), player.getXRot());
        }
        target.playSound(null, bed, SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1.0F, 1.0F);
        return true;
    }

    /**
     * 放逐（{@code TeleportHostilesSpell}）：先对瞄到的幼年动物造成 200 点穿甲伤害，
     * 命中之后把 50 格内所有怪物随机丢到离玩家 50 格开外。
     */
    private static boolean castTeleportHostiles(ServerPlayer player, ServerLevel level) {
        LivingEntity target = rayTarget(player, ENTITY_RANGE);
        if (target == null || !(target instanceof Animal) || !target.isBaby()) {
            return false;
        }
        if (!target.hurt(ACDamageTypes.spellPiercing(level, player), 200.0F)) {
            return false;
        }
        int moved = 0;
        AABB area = player.getBoundingBox().inflate(50.0D);
        for (Entity e : level.getEntities(player, area, e -> e instanceof Monster && e.isAlive())) {
            if (e instanceof Mob mob && teleportAwayFromPlayer(mob, level, player)) {
                ++moved;
            }
        }
        if (Boolean.getBoolean("abyssalcraft.spellprobe")) {
            com.shinoow.abyssalcraft.AbyssalCraft.LOGGER.info("[SPELLTRACE] teleport_hostiles moved={}", moved);
        }
        return true;
    }

    /**
     * 原作 {@code TeleportHostilesSpell#teleportRandomly}：
     * <ul>
     *   <li>先在实体周围 <b>64</b> 格范围里抽一个落点；</li>
     *   <li>只要这个落点离玩家不到 50 格，就换成 <b>96</b> 格范围重抽，最多抽 20 次；</li>
     *   <li>抽到合格的落点后<b>立刻</b>尝试传送（原作 {@code teleportTo} 就写在 while 里面）；</li>
     *   <li>循环结束后还有一次兜底尝试，此时哪怕距离仍不足 50 格也会试。</li>
     * </ul>
     */
    private static boolean teleportAwayFromPlayer(Mob mob, ServerLevel level, ServerPlayer player) {
        double ox = mob.getX();
        double oy = mob.getY();
        double oz = mob.getZ();
        double tx = ox + (level.random.nextDouble() - 0.5D) * 64.0D;
        double ty = oy + (level.random.nextInt(64) - 32);
        double tz = oz + (level.random.nextDouble() - 0.5D) * 64.0D;
        int tries = 0;
        while (player.distanceToSqr(tx, ty, tz) < 2500.0D) {
            if (tries == 20) {
                break;
            }
            tries++;
            tx = ox + (level.random.nextDouble() - 0.5D) * 96.0D;
            ty = oy + (level.random.nextInt(64) - 32);
            tz = oz + (level.random.nextDouble() - 0.5D) * 96.0D;
            if (teleportTo(mob, level, tx, ty, tz, ox, oy, oz)) {
                return true;
            }
        }
        return teleportTo(mob, level, tx, ty, tz, ox, oy, oz);
    }

    /**
     * 原作 {@code TeleportHostilesSpell#teleportTo}：post 末影传送事件 → 从落点向下找地面 →
     * 检查碰撞箱为空且不沾液体 → 位移 + 沿线 128 颗传送门粒子 + 两端末影人音效；任一步失败就还原旧坐标。
     */
    private static boolean teleportTo(Mob mob, ServerLevel level, double tx, double ty, double tz,
                                      double ox, double oy, double oz) {
        net.neoforged.neoforge.event.entity.EntityTeleportEvent.EnderEntity event =
                new net.neoforged.neoforge.event.entity.EntityTeleportEvent.EnderEntity(mob, tx, ty, tz);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(event);
        if (event.isCanceled()) {
            return false;
        }
        tx = event.getTargetX();
        ty = event.getTargetY();
        tz = event.getTargetZ();

        boolean landed = false;
        BlockPos pos = BlockPos.containing(tx, ty, tz);
        if (level.hasChunkAt(pos)) {
            boolean foundGround = false;
            while (!foundGround && pos.getY() > level.getMinBuildHeight()) {
                BlockPos below = pos.below();
                if (level.getBlockState(below).blocksMotion()) {
                    foundGround = true;
                } else {
                    --ty;
                    pos = below;
                }
            }
            if (foundGround) {
                mob.teleportTo(tx, ty, tz);
                if (level.noCollision(mob) && !level.containsAnyLiquid(mob.getBoundingBox())) {
                    landed = true;
                }
            }
        }
        if (!landed) {
            mob.teleportTo(ox, oy, oz);
            return false;
        }

        double nx = mob.getX();
        double ny = mob.getY();
        double nz = mob.getZ();
        float half_width = mob.getBbWidth();
        float height = mob.getBbHeight();
        // 原作 short1 = 128：沿「旧坐标 → 新坐标」插值撒 128 颗 PORTAL，每颗带 (rand-0.5)*0.2 的初速。
        for (int l = 0; l < 128; ++l) {
            double t = l / 127.0D;
            float vx = (level.random.nextFloat() - 0.5F) * 0.2F;
            float vy = (level.random.nextFloat() - 0.5F) * 0.2F;
            float vz = (level.random.nextFloat() - 0.5F) * 0.2F;
            double px = ox + (nx - ox) * t + (level.random.nextDouble() - 0.5D) * half_width * 2.0D;
            double py = oy + (ny - oy) * t + level.random.nextDouble() * height;
            double pz = oz + (nz - oz) * t + (level.random.nextDouble() - 0.5D) * half_width * 2.0D;
            // count=0 时 xDist/yDist/zDist 就是每颗粒子的速度，speed 是倍率。
            level.sendParticles(ParticleTypes.PORTAL, px, py, pz, 0, vx, vy, vz, 1.0D);
        }
        level.playSound(null, BlockPos.containing(ox, oy, oz), SoundEvents.ENDERMAN_TELEPORT,
                SoundSource.PLAYERS, 1.0F, 1.0F);
        mob.playSound(SoundEvents.ENDERMAN_TELEPORT, 1.0F, 1.0F);
        return true;
    }

    /**
     * 亡灵化尘（{@code UndeathtoDustSpell}）：亡灵系且非 Boss → 直接消失，并爆一团大爆炸粒子。
     */
    private static boolean castUndeathToDust(ServerPlayer player, ServerLevel level) {
        LivingEntity target = rayTarget(player, ENTITY_RANGE);
        if (target == null) {
            return false;
        }
        if (!target.getType().is(EntityTypeTags.UNDEAD) || isBoss(target)) {
            return false;
        }
        level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, target.getX(), target.getY() + 2.0D, target.getZ(), 1, 0.0D, 0.0D, 0.0D, 1.0D);
        level.sendParticles(ParticleTypes.WHITE_ASH, target.getX(), target.getY() + 0.8D, target.getZ(), 24, 0.3D, 0.5D, 0.3D, 0.02D);
        target.discard();
        return true;
    }

    // ------------------------------------------------------------------ 本移植新增的两道法术

    /**
     * 矿工卷轴：以视线命中的方块为起点，沿视线方向挖出 16×16×16 的立方体，逐层向内推进，
     * 全程 32 tick（1.6 秒）内完成，落在「2 秒」的要求之内。
     * <p>
     * 挖掘等级不设硬度上限：只要方块不是基岩、且没有「不可破坏」标记（硬度 &lt; 0，例如屏障、
     * 命令方块），一律挖掉并正常掉落，相当于一把无限的钻石镐。
     */
    private static boolean castMiner(ServerPlayer player, ServerLevel level) {
        BlockHitResult hit = rayBlock(player, 16.0D, false);
        BlockPos origin;
        Direction facing;
        if (hit.getType() == HitResult.Type.BLOCK) {
            origin = hit.getBlockPos();
            // 往玩家这一侧退一格，保证命中的方块本身也在立方体里，同时「向内」= 远离玩家。
            facing = hit.getDirection().getOpposite();
        } else {
            // 没瞄到方块（对天空右键）：以视线与玩家同高的落点为中心，沿视线的水平轴推进。
            Vec3 look = player.getLookAngle();
            Vec3 at = player.getEyePosition().add(look.scale(8.0D));
            origin = BlockPos.containing(at.x, at.y, at.z);
            facing = Direction.getNearest(look.x, 0.0D, look.z).getOpposite();
        }
        ACSpellRuntime.scheduleMining(level, origin, facing, player);
        return true;
    }

    /**
     * 自由卷轴：授予 4 倍速的创造模式飞行（创造默认 0.05，四倍 0.2），持续 5 分钟。
     * <p>
     * 到期由 {@link ACSpellRuntime} 回收到原状；重复施放只刷新时长，不会叠加倍率。
     */
    private static boolean castFreedom(ServerPlayer player, ServerLevel level) {
        ACSpellRuntime.grantFlight(player, 6000, 0.05F * 4.0F);
        level.sendParticles(ParticleTypes.CLOUD, player.getX(), player.getY() + 1.0D, player.getZ(),
                40, 0.6D, 0.8D, 0.6D, 0.08D);
        level.playSound(null, player.blockPosition(), SoundEvents.ENDER_DRAGON_FLAP, SoundSource.PLAYERS, 0.8F, 1.4F);
        return true;
    }
}
