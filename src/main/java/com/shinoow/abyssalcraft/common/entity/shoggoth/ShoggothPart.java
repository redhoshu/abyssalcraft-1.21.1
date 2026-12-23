package com.shinoow.abyssalcraft.common.entity.shoggoth;

import javax.annotation.Nullable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.entity.PartEntity;

/**
 * 修格斯的部位碰撞体（头 / 身），对应原作 {@code MultiPartEntityPart}。
 * <p>
 * 和原版末影龙一样走 {@link PartEntity}：不在实体表里、不参与存档，
 * 只借 {@code Entity#getParts()} 参与射线拾取与 {@code Level#getEntities} 的包围盒查询，
 * 命中时把伤害转发给本体。
 */
public class ShoggothPart extends PartEntity<EntityShoggoth> {

    public final String partName;
    private EntityDimensions size;

    public ShoggothPart(EntityShoggoth parent, String partName, float width, float height) {
        super(parent);
        this.partName = partName;
        this.size = EntityDimensions.scalable(width, height);
        this.refreshDimensions();
    }

    public void setPartSize(float width, float height) {
        this.size = EntityDimensions.scalable(width, height);
        this.refreshDimensions();
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    public boolean isPickable() {
        return true;
    }

    @Nullable
    @Override
    public ItemStack getPickResult() {
        return this.getParent().getPickResult();
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        return !this.isInvulnerableTo(source) && this.getParent().hurt(source, amount);
    }

    @Override
    public boolean is(net.minecraft.world.entity.Entity other) {
        return this == other || this.getParent() == other;
    }

    @Override
    public EntityDimensions getDimensions(Pose pose) {
        return this.size;
    }

    @Override
    public boolean shouldBeSaved() {
        return false;
    }
}
