package com.shinoow.abyssalcraft.common.entity.demon;

import com.shinoow.abyssalcraft.api.entity.IDreadEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * 恶魔动物基类（原作 {@code EntityDemonAnimal}）。
 * <p>
 * 仇恨生物、免疫火焰（在 {@code EntityType} 上开 {@code fireImmune}）、移速 0.35、叫声音调固定 0.2，
 * 主动攻击玩家；子类只改血量与体型。
 */
public abstract class EntityDemonAnimal extends Monster implements IDreadEntity {

    protected EntityDemonAnimal(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        com.shinoow.abyssalcraft.common.entity.ACHardcoreStats.apply(this);
        this.xpReward = 5;
    }

    /** 所有恶魔动物共享的属性底子：原作只写血量，攻击落回 EntityMob 默认 2 点、移速落回 0.7、跟随 16。 */
    public static AttributeSupplier.Builder createDemonAttributes() {
        return Monster.createMonsterAttributes()
                // 硬核的 4 点攻击由 ACHardcoreStats 补
                .add(Attributes.ATTACK_DAMAGE, 2.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.7D)
                .add(Attributes.FOLLOW_RANGE, 16.0D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 0.35D, true));
        this.goalSelector.addGoal(3, new WaterAvoidingRandomStrollGoal(this, 0.35D));
        this.goalSelector.addGoal(4, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(4, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    /** 原作 {@code getSoundPitch()} 固定 0.2——低沉的巨兽嗓。 */
    @Override
    public float getVoicePitch() {
        return 0.2F;
    }

    /** 原作 {@code canBurn}：只有它为 true 时恶魔动物才会真的被火伤到。 */
    private boolean canBurn;

    public boolean canBurn() {
        return this.canBurn;
    }

    /**
     * 原作 {@code setFire(int)}：{@code demonAnimalFire || hardcoreMode} 时允许点燃自己。
     * 1.21 的 {@code igniteForSeconds} 是 final，改从 {@code igniteForTicks} 拦。
     */
    @Override
    public void igniteForTicks(int ticks) {
        if (com.shinoow.abyssalcraft.config.ACConfig.demonAnimalFire()
                || com.shinoow.abyssalcraft.config.ACConfig.hardcore()) {
            this.canBurn = true;
        }
        super.igniteForTicks(ticks);
    }

    /** 原作：{@code canBurn} 之前免疫火焰伤害。 */
    @Override
    public boolean fireImmune() {
        return !this.canBurn;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!this.canBurn
                && (com.shinoow.abyssalcraft.config.ACConfig.demonAnimalFire()
                        || com.shinoow.abyssalcraft.config.ACConfig.hardcore())
                && !this.level().isClientSide) {
            // 原作 {@code world.isFlammableWithin(getEntityBoundingBox())}：脚下/身边有可燃方块就允许烧
            var pos = this.blockPosition();
            for (var probe : new net.minecraft.core.BlockPos[] { pos, pos.below() }) {
                var state = this.level().getBlockState(probe);
                if (!state.isAir() && state.isFlammable(this.level(), probe, net.minecraft.core.Direction.UP)) {
                    this.canBurn = true;
                    break;
                }
            }
        }

        // 原作：淋雨/泡水就浇灭（1.21 没有 isWet()，等价于进水/进雨）
        if (this.canBurn && this.isInWaterRainOrBubble()) {
            this.canBurn = false;
        }

        // 原作 {@code onLivingUpdate}：着火的恶魔动物每 tick 在脚下 4 个采样点铺火
        if (!this.level().isClientSide && this.canBurn) {
            net.minecraft.world.level.block.state.BlockState fire =
                    com.shinoow.abyssalcraft.config.ACConfig.mimicFire()
                            ? com.shinoow.abyssalcraft.registry.ACBlocks.MIMIC_FIRE.get().defaultBlockState()
                            : net.minecraft.world.level.block.Blocks.FIRE.defaultBlockState();
            double px = this.getX();
            double py = this.getY();
            double pz = this.getZ();
            for (int l = 0; l < 4; ++l) {
                int x = net.minecraft.util.Mth.floor(px + (l % 2 * 2 - 1) * 0.25F);
                int y = net.minecraft.util.Mth.floor(py);
                int z = net.minecraft.util.Mth.floor(pz + (l / 2 % 2 * 2 - 1) * 0.25F);
                net.minecraft.core.BlockPos target = new net.minecraft.core.BlockPos(x, y, z);
                if (this.level().getBlockState(target).isAir() && fire.canSurvive(this.level(), target)) {
                    this.level().setBlockAndUpdate(target, fire);
                }
            }
        }
    }

    /** 原作 {@code processInteract}：拿打火石点它一下，它就开始烧。 */
    @Override
    public net.minecraft.world.InteractionResult mobInteract(net.minecraft.world.entity.player.Player player,
            net.minecraft.world.InteractionHand hand) {
        net.minecraft.world.item.ItemStack stack = player.getItemInHand(hand);
        if ((com.shinoow.abyssalcraft.config.ACConfig.demonAnimalFire()
                || com.shinoow.abyssalcraft.config.ACConfig.hardcore())
                && !stack.isEmpty()
                && stack.is(net.minecraft.world.item.Items.FLINT_AND_STEEL)
                && !this.canBurn) {
            this.level().playSound(player, this.blockPosition(),
                    net.minecraft.sounds.SoundEvents.FLINTANDSTEEL_USE, this.getSoundSource(),
                    1.0F, this.random.nextFloat() * 0.4F + 0.8F);
            player.swing(hand);
            this.canBurn = true;
            if (!this.level().isClientSide) {
                stack.hurtAndBreak(1, player,
                        hand == net.minecraft.world.InteractionHand.MAIN_HAND
                                ? net.minecraft.world.entity.EquipmentSlot.MAINHAND
                                : net.minecraft.world.entity.EquipmentSlot.OFFHAND);
                return net.minecraft.world.InteractionResult.SUCCESS;
            }
        }
        return super.mobInteract(player, hand);
    }

    /** 原作 NBT 键 {@code CanBurn}。 */
    @Override
    public void addAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("CanBurn", this.canBurn);
    }

    @Override
    public void readAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.canBurn = tag.getBoolean("CanBurn");
    }

    /** 原作 {@code onInitialSpawn}：主世界（且开了 demonAnimalFire）1/3、下界 1/2 概率生来就能烧。 */
    @Override
    public net.minecraft.world.entity.SpawnGroupData finalizeSpawn(net.minecraft.world.level.ServerLevelAccessor level,
            net.minecraft.world.DifficultyInstance difficulty, net.minecraft.world.entity.MobSpawnType reason,
            @org.jetbrains.annotations.Nullable net.minecraft.world.entity.SpawnGroupData data) {
        data = super.finalizeSpawn(level, difficulty, reason, data);
        boolean overworld = level.getLevel().dimension() == net.minecraft.world.level.Level.OVERWORLD;
        boolean nether = level.getLevel().dimension() == net.minecraft.world.level.Level.NETHER;
        if ((overworld && com.shinoow.abyssalcraft.config.ACConfig.demonAnimalFire()
                && this.random.nextInt(3) == 0)
                || (nether && this.random.nextBoolean())) {
            this.canBurn = true;
        }
        return data;
    }
}
