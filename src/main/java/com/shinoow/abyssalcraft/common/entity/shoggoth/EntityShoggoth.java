package com.shinoow.abyssalcraft.common.entity.shoggoth;

import com.shinoow.abyssalcraft.common.util.ACParticles;

import com.shinoow.abyssalcraft.api.entity.IShoggothEntity;
import com.shinoow.abyssalcraft.common.entity.ACPlague;
import com.shinoow.abyssalcraft.common.entity.base.EntityACMonster;
import com.shinoow.abyssalcraft.common.entity.projectile.EntityAcidProjectile;
import com.shinoow.abyssalcraft.common.world.ACShoggothMonolith;
import com.shinoow.abyssalcraft.registry.ACBlocks;
import com.shinoow.abyssalcraft.registry.ACEntities;
import com.shinoow.abyssalcraft.registry.ACSounds;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.MoveTowardsRestrictionGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;

/**
 * 修格斯家族（原作 {@code EntityShoggothBase} + {@code EntityShoggoth}）。
 * <p>
 * 1:1 落地了原作的全部核心机制：
 * <ul>
 *   <li>5 种皮（普通 / 深渊 / 恐惧 / 奥莫索尔 / 暗影），按所在维度自动切换，命中附对应负面效果；</li>
 *   <li>头 + 身两段碰撞体（{@link ShoggothPart}），命中任一段都算打到本体；</li>
 *   <li>黏液足迹：每 tick 在脚下铺修格斯黏液，体型大的铺 2×2；黏液会逐层增厚；</li>
 *   <li>吞食生长：吃掉生物按体型折算食量（每 0.25 计 1 点），吃地上的食物 + 数量，
 *       非食物直接咬碎；食量满 8 点触发一次「增殖」（{@link #performFoodAction()}）；</li>
 *   <li>酸液：近距离对周围 1 格内的生物喷酸（伤害随距离衰减 + 融甲），
 *       大体型在 32 格平方外吐酸弹；被卡墙里也会喷酸自救；</li>
 *   <li>四只同类聚到一处会砌起独石（{@code monolithstone} 塔 + 生物质基座 + 顶端雕像）。</li>
 * </ul>
 * 免疫投射物、免疫仙人掌，可水下呼吸（实体类型标签），免疫中毒与摔落。
 */
public class EntityShoggoth extends EntityACMonster implements IShoggothEntity, com.shinoow.abyssalcraft.api.entity.IEliteEntity {

    public static final int TYPE_OVERWORLD = 0;
    public static final int TYPE_ABYSSAL = 1;
    public static final int TYPE_DREADED = 2;
    public static final int TYPE_OMOTHOL = 3;
    public static final int TYPE_SHADOW = 4;

    private static final EntityDataAccessor<Integer> DATA_TYPE =
            SynchedEntityData.defineId(EntityShoggoth.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_FOOD =
            SynchedEntityData.defineId(EntityShoggoth.class, EntityDataSerializers.INT);

    /** 独石建造门槛（tick），原作 {@code monolithBuildingCooldown}，0 表示禁用。 */
    private static int monolithCooldown() {
        return com.shinoow.abyssalcraft.config.ACConfig.num(
                com.shinoow.abyssalcraft.config.ACConfig.MONOLITH_BUILDING_COOLDOWN);
    }

    /** 酸弹冷却（tick），原作 {@code acidSpitFrequency}，0 表示禁用。 */
    private static int acidSpitFrequency() {
        return com.shinoow.abyssalcraft.config.ACConfig.num(
                com.shinoow.abyssalcraft.config.ACConfig.ACID_SPIT_FREQUENCY);
    }

    /** 酸液能熔掉的方块硬度上限，原作 {@code acidResistanceHardness}。 */
    private static float acidHardnessLimit() {
        return (float) com.shinoow.abyssalcraft.config.ACConfig.num(
                com.shinoow.abyssalcraft.config.ACConfig.ACID_RESISTANCE_HARDNESS);
    }

    public final ShoggothPart shoggothHead;
    public final ShoggothPart shoggothBody;
    private final net.neoforged.neoforge.entity.PartEntity<?>[] parts;

    private int monolithTimer;
    public boolean isBuilding;
    public boolean isAssisting;
    private int acidSpitCooldown;
    private int monolithAttempt;
    private final List<EntityShoggoth> monolithHelpers = new ArrayList<>();
    private BlockPos monolithTarget;

    public EntityShoggoth(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 12;
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 0.35D, true));
        // 原作 tasks.addTask(3, EntityAIFleeSun(this, 0.35D))
        this.goalSelector.addGoal(3, new net.minecraft.world.entity.ai.goal.FleeSunGoal(this, 0.35D));
        this.goalSelector.addGoal(4, new MoveTowardsRestrictionGoal(this, 0.35D));
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.35D));
        this.goalSelector.addGoal(8, new com.shinoow.abyssalcraft.common.entity.goal.WorshipGoal(this));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, Monster.class, 10, true, false,
                e -> !(e instanceof EntityShoggoth)));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, net.minecraft.world.entity.animal.Animal.class,
                10, true, false, e -> true));

        this.shoggothHead = new ShoggothPart(this, "head", headWidth(), headHeight());
        this.shoggothBody = new ShoggothPart(this, "body", bodyWidth(), bodyHeight());
        this.parts = new ShoggothPart[]{this.shoggothHead, this.shoggothBody};
    }

    public static AttributeSupplier.Builder createAttributes() {
        return baseAttributes()
                .add(Attributes.MAX_HEALTH, com.shinoow.abyssalcraft.config.ACConfig.hardcore() ? 100D : 50.0D)
                .add(Attributes.ATTACK_DAMAGE, com.shinoow.abyssalcraft.config.ACConfig.hardcore() ? 16D : 8.0D)
                // 原作没写移速与跟随，落回 0.7 / 16
                .add(Attributes.MOVEMENT_SPEED, 0.7D)
                .add(Attributes.FOLLOW_RANGE, 16.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.2D);
    }

    // ---------------------------------------------------------------- 体型

    /** 是否大体型（决定铺 2×2 黏液、是否吐酸弹），原作 {@code isBig()}。 */
    public boolean isBig() {
        return true;
    }

    protected float bodyWidth() {
        return 1.2F;
    }

    protected float bodyHeight() {
        return 1.4F;
    }

    protected float headWidth() {
        return 1.1F;
    }

    protected float headHeight() {
        return 0.6F;
    }

    /** 身体相对本体的后移距离。 */
    protected float bodyOffset() {
        return 0.5F;
    }

    /** 头部相对本体的前移距离。 */
    protected float headOffset() {
        return 0.5F;
    }

    /** 头部相对本体的抬高。 */
    protected float headYOffset() {
        return 1.2F;
    }

    /** 喷酸对护甲造成的额外耐久损失，原作 {@code getArmorAcidDamage()}。 */
    protected int getArmorAcidDamage() {
        return 8;
    }

    @Override
    public boolean isMultipartEntity() {
        return true;
    }

    @Override
    public net.neoforged.neoforge.entity.PartEntity<?>[] getParts() {
        return this.parts;
    }

    // ---------------------------------------------------------------- 数据

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_TYPE, TYPE_OVERWORLD);
        builder.define(DATA_FOOD, 0);
    }

    public int getShoggothType() {
        return this.entityData.get(DATA_TYPE);
    }

    public void setShoggothType(int type) {
        this.entityData.set(DATA_TYPE, type);
    }

    /**
     * 战利品表按「体型 × 皮」选（原作 {@code EntityShoggoth#getLootTable} 的 switch）。
     * <p>
     * 原作是 15 张表：{@code shoggoth} / {@code abyssal_shoggoth} / {@code dreaded_shoggoth} /
     * {@code omothol_shoggoth} / {@code shadow_shoggoth}，各再加 {@code lesser_} / {@code greater_} 前缀。
     * 体型由子类决定（{@link EntityLesserShoggoth} / {@link EntityGreaterShoggoth}），
     * 皮由同步数据 {@code ShoggothType} 决定。
     */
    @Override
    protected ResourceKey<LootTable> getDefaultLootTable() {
        String size = this instanceof EntityGreaterShoggoth ? "greater_"
                : this instanceof EntityLesserShoggoth ? "lesser_" : "";
        String skin = switch (this.getShoggothType()) {
            case TYPE_ABYSSAL -> "abyssal_";
            case TYPE_DREADED -> "dreaded_";
            case TYPE_OMOTHOL -> "omothol_";
            case TYPE_SHADOW -> "shadow_";
            default -> "";
        };
        return ResourceKey.create(Registries.LOOT_TABLE,
                ResourceLocation.fromNamespaceAndPath(com.shinoow.abyssalcraft.AbyssalCraft.MOD_ID,
                        "entities/" + size + skin + "shoggoth"));
    }

    public int getFoodLevel() {
        return this.entityData.get(DATA_FOOD);
    }

    public void setFoodLevel(int food) {
        this.entityData.set(DATA_FOOD, food);
    }

    @Override
    public void addAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("ShoggothType", this.getShoggothType());
        tag.putInt("FoodLevel", this.getFoodLevel());
        tag.putInt("MonolithTimer", this.monolithTimer);
    }

    @Override
    public void readAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.setShoggothType(tag.getInt("ShoggothType"));
        this.setFoodLevel(tag.getInt("FoodLevel"));
        this.monolithTimer = tag.getInt("MonolithTimer");
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty,
                                        MobSpawnType reason, @Nullable SpawnGroupData data) {
        data = super.finalizeSpawn(level, difficulty, reason, data);
        this.setShoggothType(typeForLevel(this.level()));
        return data;
    }

    /** 按维度决定皮：主世界 0、荒原 1、恐惧之地 2、奥莫索尔 3、黑暗领域 4。 */
    public static int typeForLevel(Level level) {
        String path = level.dimension().location().getPath();
        return switch (path) {
            case "abyssal_wasteland" -> TYPE_ABYSSAL;
            case "dreadlands" -> TYPE_DREADED;
            case "omothol" -> TYPE_OMOTHOL;
            case "dark_realm" -> TYPE_SHADOW;
            default -> TYPE_OVERWORLD;
        };
    }

    // ---------------------------------------------------------------- 每 tick

    @Override
    public void aiStep() {
        this.updateParts();
        super.aiStep();
        if (!this.level().isClientSide) {
            this.serverTick();
        } else if (this.getShoggothType() == TYPE_SHADOW) {
            com.shinoow.abyssalcraft.common.util.ACParticles.spawn(this.level(), net.minecraft.core.particles.ParticleTypes.SQUID_INK,
                    this.getX() + (this.random.nextDouble() - 0.5D) * this.getBbWidth(),
                    this.getY() + this.random.nextDouble() * this.getBbHeight(),
                    this.getZ() + (this.random.nextDouble() - 0.5D) * this.getBbWidth(),
                    0.0D, 0.0D, 0.0D);
        }
    }

    private void updateParts() {
        double yaw = Math.toRadians(this.getYRot());
        double ox = -Math.sin(yaw);
        double oz = Math.cos(yaw);
        this.shoggothBody.setPos(this.getX() - ox * this.bodyOffset(), this.getY(),
                this.getZ() - oz * this.bodyOffset());
        this.shoggothHead.setPos(this.getX() + ox * this.headOffset(), this.getY() + this.headYOffset(),
                this.getZ() + oz * this.headOffset());
    }

    private void serverTick() {
        // 水里的推力（原作：朝视线方向加速 0.005）
        if (this.isInWater()) {
            var look = this.getLookAngle();
            this.push(look.x * 0.005D, look.y * 0.005D, look.z * 0.005D);
        }

        ++this.monolithTimer;

        if (this.getFoodLevel() >= 8 && this.tickCount % 20 == 0) {
            this.setFoodLevel(this.getFoodLevel() - 8);
            this.performFoodAction();
        }

        // 原作 {@code ACConfig.shoggothOoze}：关掉之后修格斯不再铺黏液
        if (com.shinoow.abyssalcraft.config.ACConfig.flag(
                com.shinoow.abyssalcraft.config.ACConfig.SHOGGOTH_OOZE_SPREAD)) {
            this.spawnOozeHere();
        }
        this.eatItems();
        this.doAcid();

        if (this.isBuilding && this.monolithAttempt > 0) {
            this.tickMonolith();
        } else if (this.tickCount % 20 == 0) {
            this.tryStartMonolith();
        }
    }

    // ---------------------------------------------------------------- 黏液

    private void spawnOozeHere() {
        int x = Mth.floor(this.getX());
        int y = Mth.floor(this.getY());
        int z = Mth.floor(this.getZ());
        this.spawnOoze(x, y, z);
        if (this.isBig()) {
            this.spawnOoze(x - 1, y, z);
            this.spawnOoze(x, y, z - 1);
            this.spawnOoze(x - 1, y, z - 1);
        }
    }

    /** 在指定位置铺黏液；已有黏液时按 1/5 概率长一层（原作同款逻辑）。 */
    protected void spawnOoze(int x, int y, int z) {
        BlockPos pos = new BlockPos(x, y, z);
        BlockState state = this.level().getBlockState(pos);
        Block ooze = ACBlocks.SHOGGOTH_OOZE.get();
        if (state.isAir() || state.canBeReplaced()) {
            if (!state.getFluidState().isEmpty()) {
                return;
            }
            if (this.level().getBlockState(pos.below()).isFaceSturdy(this.level(), pos.below(), Direction.UP)
                    || this.level().getBlockState(pos.below()).is(ooze)) {
                this.level().setBlockAndUpdate(pos, ooze.defaultBlockState());
            }
        } else if (state.is(ooze) && this.tickCount % 10 == 0 && this.random.nextInt(5) == 0) {
            int layers = state.getValue(com.shinoow.abyssalcraft.common.block.BlockShoggothOoze.LAYERS);
            if (layers < 8) {
                this.level().setBlockAndUpdate(pos,
                        state.setValue(com.shinoow.abyssalcraft.common.block.BlockShoggothOoze.LAYERS, layers + 1));
            }
        }
    }

    // ---------------------------------------------------------------- 吞食

    private void eatItems() {
        // 原作 {@code ACConfig.consumeItems}（默认 false）：关掉时修格斯不吃地上的掉落物
        if (!com.shinoow.abyssalcraft.config.ACConfig.flag(
                com.shinoow.abyssalcraft.config.ACConfig.SHOGGOTH_CONSUME_ITEMS)) {
            return;
        }
        if (this.tickCount % 40 != 0) {
            return;
        }
        List<ItemEntity> items = this.level().getEntitiesOfClass(ItemEntity.class, this.getBoundingBox().inflate(0.4D));
        for (ItemEntity item : items) {
            ItemStack stack = item.getItem();
            if (stack.isEmpty()) {
                continue;
            }
            boolean food = stack.has(net.minecraft.core.component.DataComponents.FOOD);
            if (food) {
                this.setFoodLevel(this.getFoodLevel() + stack.getCount());
                this.playSound(SoundEvents.PLAYER_BURP, this.getSoundVolume(), this.getVoicePitch());
            } else {
                this.playSound(SoundEvents.ITEM_BREAK, this.getSoundVolume(), 1.0F);
            }
            item.discard();
        }
    }

    private void feed(LivingEntity entity) {
        int food = this.getFoodLevel() + pointsFromSize(entity.getBbHeight() * entity.getBbWidth());
        this.setFoodLevel(food);
        this.playSound(SoundEvents.PLAYER_BURP, this.getSoundVolume(), this.getVoicePitch());
    }

    private static int pointsFromSize(float size) {
        int points = 0;
        for (float n = size; n > 0.0F; n -= 0.25F) {
            ++points;
        }
        return points;
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        boolean hit = super.doHurtTarget(target);
        if (hit && !this.level().isClientSide) {
            if (target instanceof LivingEntity living && !living.isAlive()) {
                this.feed(living);
            }
            // 原作 attackEntityAsMob 尾巴：硬核模式下命中玩家再补一发穿甲固定伤害（3 × damageAmpl）
            if (com.shinoow.abyssalcraft.config.ACConfig.hardcore() && target instanceof Player player) {
                player.hurt(com.shinoow.abyssalcraft.common.damage.ACDamageTypes.hardcoreMobAttack(
                        this.level(), this), (float) (3.0D * Math.max(
                        com.shinoow.abyssalcraft.config.ACConfig.damageAmplifier(), 1.0D)));
            }
        }
        return hit;
    }

    /** 食量满 8 点时的增殖行为，普通修格斯生小修格斯。 */
    protected void performFoodAction() {
        if (!(this.level() instanceof ServerLevel server)) {
            return;
        }
        EntityShoggoth child = (this instanceof EntityLesserShoggoth
                ? ACEntities.SHOGGOTH.get().create(server)
                : ACEntities.LESSER_SHOGGOTH.get().create(server));
        if (child != null) {
            child.moveTo(this.getX(), this.getY(), this.getZ(), this.getYRot(), 0.0F);
            child.setShoggothType(this.getShoggothType());
            server.addFreshEntity(child);
        }
        this.playSound(SoundEvents.CHICKEN_EGG, 1.0F, (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F);
        if (this.getTarget() != null && this.getTarget().isAlive() && this.getRandom().nextInt(3) == 0) {
            this.sprayAcidAt(this.getTarget());
        }
    }

    // ---------------------------------------------------------------- 酸液

    private void doAcid() {
        LivingEntity target = this.getTarget();
        if (this.acidSpitCooldown > 0) {
            --this.acidSpitCooldown;
        }
        if (target == null) {
            return;
        }
        double reach = this.getBbWidth() * 1.5D * this.getBbWidth() * 1.5D + target.getBbWidth();
        double distSq = this.distanceToSqr(target);
        if (distSq > reach && this.getDeltaMovement().horizontalDistanceSqr() < 1.0E-4D) {
            this.sprayAcid(target.getY() >= this.getY());
        }
        // 原作 EntityAIShoggothAttackMelee：(isBig() || hardcoreMode) && acidSpitFrequency > 0 才吐酸弹
        int spitFrequency = acidSpitFrequency();
        if ((this.isBig() || com.shinoow.abyssalcraft.config.ACConfig.hardcore())
                && spitFrequency > 0 && this.acidSpitCooldown <= 0 && distSq > 32.0D) {
            this.acidSpitCooldown = spitFrequency;
            this.sprayAcidAt(target);
        }
    }

    public void sprayAcidAt(LivingEntity target) {
        EntityAcidProjectile acid = new EntityAcidProjectile(this.level(), this);
        double dx = target.getX() - this.getX();
        double dy = target.getY() + target.getEyeHeight() - 1.1D - acid.getY();
        double dz = target.getZ() - this.getZ();
        float arc = Mth.sqrt((float) (dx * dx + dz * dz)) * 0.2F;
        acid.shoot(dx, dy + arc, dz, 1.0F, 12.0F);
        this.playSound(SoundEvents.ARROW_SHOOT, 1.0F, 1.0F / (this.getRandom().nextFloat() * 0.4F + 0.8F));
        this.level().addFreshEntity(acid);
    }

    /** 贴身喷酸：1 格范围内生物受伤 + 融甲，脚下/头顶两格方块被酸蚀掉。 */
    public void sprayAcid(boolean above) {
        this.level().broadcastEntityEvent(this, (byte) 23);
        AABB box = this.getBoundingBox().inflate(1.0D, 0.0D, 1.0D);
        for (LivingEntity victim : this.level().getEntitiesOfClass(LivingEntity.class, box,
                e -> e != this && !(e instanceof EntityShoggoth))) {
            float damage = (float) (4.5D - this.distanceTo(victim));
            if (damage > 0.0F && victim.hurt(this.damageSources().mobAttack(this), damage)) {
                this.damageArmor(victim);
            }
        }
        if (!(this.level() instanceof ServerLevel server)
                || !server.getGameRules().getBoolean(net.minecraft.world.level.GameRules.RULE_MOBGRIEFING)
                // 原作 {@code no_acid_breaking_blocks}：关掉之后酸液只伤人不融方块
                || com.shinoow.abyssalcraft.config.ACConfig.flag(
                        com.shinoow.abyssalcraft.config.ACConfig.NO_ACID_BREAKING_BLOCKS)) {
            return;
        }
        int minX = Mth.floor(box.minX);
        int maxX = Mth.ceil(box.maxX);
        int minZ = Mth.floor(box.minZ);
        int maxZ = Mth.ceil(box.maxZ);
        int y = above ? Mth.ceil(box.maxY) : Mth.floor(box.minY);
        for (int x = minX; x <= maxX; ++x) {
            for (int z = minZ; z <= maxZ; ++z) {
                for (int dy = 0; above ? dy < 2 : dy > -2; dy += above ? 1 : -1) {
                    BlockPos pos = new BlockPos(x, y + dy, z);
                    BlockState state = server.getBlockState(pos);
                    if (state.isAir() || state.is(ACBlocks.MONOLITHSTONE.get()) || state.is(ACBlocks.SHOGGOTH_OOZE.get())) {
                        continue;
                    }
                    if (state.getBlock().defaultDestroyTime() > acidHardnessLimit()
                            || state.getBlock().defaultDestroyTime() < 0.0F
                            || state.hasBlockEntity()) {
                        continue;
                    }
                    server.destroyBlock(pos, false, this);
                }
            }
        }
    }

    private void damageArmor(LivingEntity victim) {
        for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST,
                EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            ItemStack armor = victim.getItemBySlot(slot);
            if (armor.isEmpty()) {
                continue;
            }
            armor.hurtAndBreak(this.getArmorAcidDamage(), victim, slot);
        }
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == 23) {
            this.spawnAcidParticles();
        } else {
            super.handleEntityEvent(id);
        }
    }

    private void spawnAcidParticles() {
        var look = this.getLookAngle();
        AABB box = this.getBoundingBox();
        for (int i = Mth.floor(box.minX); i < Mth.ceil(box.maxX); ++i) {
            for (int j = Mth.floor(box.minY); j < Mth.ceil(box.maxY); ++j) {
                for (int k = Mth.floor(box.minZ); k < Mth.ceil(box.maxZ); ++k) {
                    double spread = 5.0D + this.getRandom().nextDouble() * 2.5D;
                    double velocity = 0.5D + this.getRandom().nextDouble() * 0.5D;
                    double dx = (look.x + this.getRandom().nextGaussian() * 0.0075D * spread) * velocity;
                    double dy = (look.y + this.getRandom().nextGaussian() * 0.0075D * spread) * velocity;
                    double dz = (look.z + this.getRandom().nextGaussian() * 0.0075D * spread) * velocity;
                    com.shinoow.abyssalcraft.common.util.ACParticles.spawn(this.level(), net.minecraft.core.particles.ParticleTypes.ITEM_SLIME,
                            i + 0.5D, j + 0.5D, k + 0.5D, dx, dy, dz);
                }
            }
        }
    }

    // ---------------------------------------------------------------- 独石

    @SuppressWarnings("unchecked")
    private Class<EntityShoggoth> selfClass() {
        return (Class<EntityShoggoth>) (Class<?>) this.getClass();
    }

    private void tryStartMonolith() {
        // 原作 EntityAIShoggothBuildMonolith：cooldown == 0 直接禁用整套独石逻辑
        int cooldown = monolithCooldown();
        if (cooldown <= 0 || this.isBuilding || this.isAssisting || this.monolithTimer < cooldown) {
            return;
        }
        List<EntityShoggoth> kin = this.level().getEntitiesOfClass(this.selfClass(),
                this.getBoundingBox().inflate(16.0D), e -> e != this && !e.isBuilding && !e.isAssisting);
        if (kin.size() < 3) {
            return;
        }
        BlockPos target = this.findMonolithBase();
        if (target == null) {
            return;
        }
        this.monolithHelpers.clear();
        for (EntityShoggoth other : kin) {
            if (this.monolithHelpers.size() >= 3) {
                break;
            }
            if (other.distanceTo(this) <= 12.0F) {
                other.monolithTimer = Math.max(other.monolithTimer - 200, 0);
                other.isAssisting = true;
                other.monolithTarget = target;
                this.monolithHelpers.add(other);
            }
        }
        if (this.monolithHelpers.size() < 3) {
            for (EntityShoggoth other : this.monolithHelpers) {
                other.isAssisting = false;
                other.monolithTarget = null;
            }
            this.monolithHelpers.clear();
            return;
        }
        this.isBuilding = true;
        this.monolithAttempt = 400;
        this.monolithTarget = target;
        this.getNavigation().moveTo(target.getX() + (this.random.nextBoolean() ? 3 : -3), target.getY(),
                target.getZ() + (this.random.nextBoolean() ? 3 : -3), 0.38D);
        for (EntityShoggoth helper : this.monolithHelpers) {
            helper.getNavigation().moveTo(this, 0.38D);
        }
    }

    @Nullable
    private BlockPos findMonolithBase() {
        BlockPos origin = new BlockPos(Mth.floor(this.getX()), Mth.floor(this.getBoundingBox().minY), Mth.floor(this.getZ()));
        for (int i = 0; i < 10; ++i) {
            BlockPos pos = origin.offset(this.random.nextInt(20) - 10, this.random.nextInt(6) - 3,
                    this.random.nextInt(20) - 10);
            BlockState here = this.level().getBlockState(pos);
            boolean softHere = here.isAir() || here.canBeReplaced() || here.is(ACBlocks.SHOGGOTH_OOZE.get());
            if (!softHere || !this.level().getBlockState(pos.above()).isAir()) {
                continue;
            }
            BlockPos ground = pos.below();
            if (this.level().getBlockState(ground).is(ACBlocks.SHOGGOTH_OOZE.get())) {
                ground = ground.below();
            }
            BlockState below = this.level().getBlockState(ground);
            if (!below.is(ACBlocks.MONOLITHSTONE.get()) && !below.isAir()
                    && below.isFaceSturdy(this.level(), ground, Direction.UP)) {
                return pos;
            }
        }
        return null;
    }

    private void tickMonolith() {
        --this.monolithAttempt;
        if (!this.isBuilding || this.monolithTarget == null) {
            this.resetMonolith();
            return;
        }
        BlockPos target = this.monolithTarget;
        double dist = Math.sqrt(this.distanceToSqr(target.getX() + 0.5D, target.getY(), target.getZ() + 0.5D));
        boolean near = true;
        for (EntityShoggoth helper : this.monolithHelpers) {
            if (!helper.isAlive() || helper.distanceTo(this) > 8.0F) {
                near = false;
                break;
            }
        }
        if (dist <= 8.0D && near) {
            this.monolithTimer = 0;
            if (this.level() instanceof ServerLevel server) {
                BlockPos base = target;
                if (server.getBlockState(base.below()).is(ACBlocks.SHOGGOTH_OOZE.get())) {
                    base = base.below();
                }
                ACShoggothMonolith.build(server, this.getRandom(), base);
            }
            for (EntityShoggoth other : this.level().getEntitiesOfClass(this.selfClass(),
                    this.getBoundingBox().inflate(32.0D))) {
                if (other.distanceToSqr(target.getX() + 0.5D, target.getY(), target.getZ() + 0.5D) <= 25.0D) {
                    other.getNavigation().moveTo(
                            target.getX() + (other.getRandom().nextBoolean() ? 7 : -7), other.getY(),
                            target.getZ() + (other.getRandom().nextBoolean() ? 7 : -7), 0.7F);
                }
            }
            this.resetMonolith();
            return;
        }
        if (this.monolithAttempt <= 0) {
            this.resetMonolith();
        }
    }

    private void resetMonolith() {
        for (EntityShoggoth helper : this.monolithHelpers) {
            helper.isAssisting = false;
            helper.monolithTarget = null;
        }
        this.monolithHelpers.clear();
        this.isBuilding = false;
        this.isAssisting = false;
        this.monolithTarget = null;
        this.monolithAttempt = 0;
    }

    // ---------------------------------------------------------------- 伤害与声音

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (source.is(net.minecraft.tags.DamageTypeTags.IS_PROJECTILE)
                && !com.shinoow.abyssalcraft.config.ACConfig.noProjectileDamageImmunity()) {
            this.playSound(SoundEvents.SLIME_JUMP, this.getSoundVolume(),
                    ((this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F) / 0.8F);
            return false;
        }
        if (source.is(DamageTypes.IN_WALL)) {
            if (!this.level().getBlockState(this.blockPosition()).is(ACBlocks.MONOLITHSTONE.get())
                    && this.level().getGameRules().getBoolean(net.minecraft.world.level.GameRules.RULE_MOBGRIEFING)) {
                this.sprayAcid(true);
            }
            return false;
        }
        if (source.is(DamageTypes.CACTUS)) {
            return false;
        }
        return super.hurt(source, amount);
    }

    @Override
    public boolean canBeAffected(MobEffectInstance effect) {
        return !effect.is(MobEffects.POISON) && super.canBeAffected(effect);
    }

    @Override
    protected void onHitEffect(LivingEntity target) {
        switch (this.getShoggothType()) {
            case TYPE_ABYSSAL -> ACPlague.coralium(target, 100);
            case TYPE_DREADED -> ACPlague.dread(target, 100);
            case TYPE_OMOTHOL -> target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100));
            case TYPE_SHADOW -> target.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 100));
            default -> {
            }
        }
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        this.playSound(SoundEvents.SPIDER_STEP, 0.15F, 1.0F);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ACSounds.SHOGGOTH_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ACSounds.SHOGGOTH_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ACSounds.SHOGGOTH_DEATH.get();
    }
}
