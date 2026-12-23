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
 * 邪恶牛：15 血，普通牛外观但主动攻击。
 */
public class EntityEvilCow extends EntityEvilAnimal {

    public EntityEvilCow(EntityType<? extends Monster> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return EntityEvilAnimal.createEvilAttributes()
                .add(Attributes.MAX_HEALTH, com.shinoow.abyssalcraft.config.ACConfig.hardcore() ? 30D : 15D);
    }

    @Override
    protected net.minecraft.world.entity.EntityType<? extends EntityDemonAnimal> getDemonType() {
        return com.shinoow.abyssalcraft.registry.ACEntities.DEMON_COW.get();
    }

    /** 原作 {@code getAmbientSound}：普通牛的叫声。 */
    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.COW_AMBIENT;
    }

    /** 原作 {@code getDeathSound}：普通牛的死亡声。 */
    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.COW_DEATH;
    }

    /** 原作 {@code playStepSound}：牛蹄步声，音量 0.15。 */
    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        this.playSound(SoundEvents.COW_STEP, 0.15F, 1.0F);
    }

    /** 原作 {@code getSoundVolume}：牛叫得闷，音量只有 0.4。 */
    @Override
    protected float getSoundVolume() {
        return 0.4F;
    }

    /** 原作 {@code getShearingDrop}：剪下来一张皮革。 */
    @Override
    public ItemStack getShearingDrop() {
        return new ItemStack(Items.LEATHER);
    }
}
