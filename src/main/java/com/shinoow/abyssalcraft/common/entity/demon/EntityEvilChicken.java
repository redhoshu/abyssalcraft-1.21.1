package com.shinoow.abyssalcraft.common.entity.demon;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 邪恶鸡：10 血，普通鸡外观但主动攻击。
 */
public class EntityEvilChicken extends EntityEvilAnimal {

    public EntityEvilChicken(EntityType<? extends Monster> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return EntityEvilAnimal.createEvilAttributes()
                .add(Attributes.MAX_HEALTH, com.shinoow.abyssalcraft.config.ACConfig.hardcore() ? 20D : 10D);
    }

    @Override
    protected net.minecraft.world.entity.EntityType<? extends EntityDemonAnimal> getDemonType() {
        return com.shinoow.abyssalcraft.registry.ACEntities.DEMON_CHICKEN.get();
    }

    /** 原作 {@code getAmbientSound}：普通鸡的叫声。 */
    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.CHICKEN_AMBIENT;
    }

    /** 原作 {@code getDeathSound}：普通鸡的死亡声。 */
    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.CHICKEN_DEATH;
    }

    /** 原作 {@code playStepSound}：鸡爪步声，音量 0.15。 */
    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        this.playSound(SoundEvents.CHICKEN_STEP, 0.15F, 1.0F);
    }

    /** 原作 {@code getShearingDrop}：剪下来一根羽毛。 */
    @Override
    public ItemStack getShearingDrop() {
        return new ItemStack(Items.FEATHER);
    }
}
