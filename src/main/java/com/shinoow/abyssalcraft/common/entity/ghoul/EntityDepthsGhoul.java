package com.shinoow.abyssalcraft.common.entity.ghoul;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FleeSunGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;

/**
 * 深渊食尸鬼（原作 {@code EntityDepthsGhoul}）：35 血、6 攻，会浸在水里，
 * 5% 概率刷出三种「有名有姓」的变体（Pete / Mr. Wilson / Dr. Orange），各自一套贴图与叫声。
 */
public class EntityDepthsGhoul extends EntityGhoulBase {

    private static final EntityDataAccessor<Integer> DATA_TYPE =
            SynchedEntityData.defineId(EntityDepthsGhoul.class, EntityDataSerializers.INT);

    public EntityDepthsGhoul(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        // 原作 {@code if(ACConfig.ghouls_burn) tasks.addTask(3, new EntityAIFleeSun(...))}
        if (com.shinoow.abyssalcraft.config.ACConfig.flag(
                com.shinoow.abyssalcraft.config.ACConfig.GHOULS_BURN)) {
            this.goalSelector.addGoal(3, new FleeSunGoal(this, 1.0D));
        }
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, EntityGhoul.class, true));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, EntityDreadedGhoul.class, true));
    }

    public static AttributeSupplier.Builder createAttributes() {
        return createGhoulAttributes()
                .add(Attributes.MAX_HEALTH, com.shinoow.abyssalcraft.config.ACConfig.hardcore() ? 70D : 35.0D)
                .add(Attributes.ATTACK_DAMAGE, com.shinoow.abyssalcraft.config.ACConfig.hardcore() ? 12D : 6.0D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_TYPE, 0);
    }

    public int getGhoulType() {
        return this.entityData.get(DATA_TYPE);
    }

    public void setGhoulType(int type) {
        this.entityData.set(DATA_TYPE, type);
    }

    @Override
    public Component getName() {
        return switch (getGhoulType()) {
            case 1 -> Component.literal("Pete");
            case 2 -> Component.literal("Mr. Wilson");
            case 3 -> Component.literal("Dr. Orange");
            default -> super.getName();
        };
    }

    /**
     * 战利品表按名字变体选（原作 {@code EntityDepthsGhoul#getLootTable}）：
     * 0 普通 → {@code depths_ghoul}，1 Pete，2 Mr. Wilson，3 Dr. Orange。
     * <p>
     * 四张表只有 pool1 的专属头颅不同（{@code depths_ghoul_head} / {@code pete_head} /
     * {@code mr_wilson_head} / {@code dr_orange_head}），其余完全一样。
     */
    @Override
    protected net.minecraft.resources.ResourceKey<net.minecraft.world.level.storage.loot.LootTable> getDefaultLootTable() {
        String path = switch (getGhoulType()) {
            case 1 -> "entities/depths_ghoul_pete";
            case 2 -> "entities/depths_ghoul_wilson";
            case 3 -> "entities/depths_ghoul_orange";
            default -> "entities/depths_ghoul";
        };
        return net.minecraft.resources.ResourceKey.create(
                net.minecraft.core.registries.Registries.LOOT_TABLE,
                net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(
                        com.shinoow.abyssalcraft.AbyssalCraft.MOD_ID, path));
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty,
                                        MobSpawnType reason, SpawnGroupData spawnData) {
        // 原作：20% 概率从 4 种类型里抽一个（抽到 0 仍算普通，故 Pete/Wilson/Orange 各约 5%）
        int type = 0;
        if (this.random.nextFloat() < 0.2F) {
            type = this.random.nextInt(4);
        }
        setGhoulType(type);
        return super.finalizeSpawn(level, difficulty, reason, spawnData);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("GhoulType", getGhoulType());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("GhoulType")) {
            setGhoulType(tag.getInt("GhoulType"));
        }
    }

    @Override
    public void aiStep() {
        if (!this.level().isClientSide && this.isAlive() && this.isSunBurnTick()
                && com.shinoow.abyssalcraft.config.ACConfig.flag(
                        com.shinoow.abyssalcraft.config.ACConfig.GHOULS_BURN)) {
            this.igniteForSeconds(8F);
        }
        super.aiStep();
    }

    @Override
    protected net.minecraft.sounds.SoundEvent getAmbientSound() {
        return switch (getGhoulType()) {
            case 1 -> com.shinoow.abyssalcraft.registry.ACSounds.GHOUL_PETE_AMBIENT.get();
            case 2 -> com.shinoow.abyssalcraft.registry.ACSounds.GHOUL_WILSON_AMBIENT.get();
            case 3 -> com.shinoow.abyssalcraft.registry.ACSounds.GHOUL_ORANGE_AMBIENT.get();
            default -> super.getAmbientSound();
        };
    }

    /** 原作 {@code EntityDepthsGhoul#onAttacking}：荒原内无条件、其它维度看 {@code shouldInfect}。 */
    @Override
    public void onAttacking(LivingEntity target) {
        boolean wasteland = this.level().dimension()
                .equals(com.shinoow.abyssalcraft.common.world.ACDimensionIds.ABYSSAL_WASTELAND);
        if ((wasteland || com.shinoow.abyssalcraft.config.ACConfig.coraliumPlagueSpreading())
                && !(target instanceof com.shinoow.abyssalcraft.api.entity.ICoraliumEntity)) {
            com.shinoow.abyssalcraft.common.entity.ACPlague.coralium(target, 100);
        }
        // 空手 + 自燃时按难度点燃目标（原作同一段）
        if (this.getMainHandItem().isEmpty() && this.isOnFire()) {
            int id = this.level().getDifficulty().getId();
            if (this.getRandom().nextFloat() < id * 0.3F) {
                target.setRemainingFireTicks(2 * id * 20);
            }
        }
    }
}

