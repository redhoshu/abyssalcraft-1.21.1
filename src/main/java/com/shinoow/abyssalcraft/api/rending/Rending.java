package com.shinoow.abyssalcraft.api.rending;

import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * 撕裂之杖的「能量槽」定义（原作 {@code api/rending/Rending}）。
 * <p>
 * 每一条登记描述一类可被吸取的目标、需要的能量总量与攒满后产出的物品。原作按
 * {@code EntityLiving} 子类 + 维度过滤，这里保留同样的语义：谓词 + 维度（{@code null}
 * 表示不限维度）。
 */
public final class Rending {

    private final String name;
    private final int maxEnergy;
    private final ItemStack output;
    private final Predicate<LivingEntity> predicate;
    private final String descriptionKey;
    @Nullable
    private final ResourceKey<Level> dimension;

    public Rending(String name, int maxEnergy, ItemStack output, Predicate<LivingEntity> predicate,
                   String descriptionKey, @Nullable ResourceKey<Level> dimension) {
        this.name = name;
        this.maxEnergy = maxEnergy;
        this.output = output;
        this.predicate = predicate;
        this.descriptionKey = descriptionKey;
        this.dimension = dimension;
    }

    /** 能量名（首字母大写的短名，用于物品 NBT 键与提示）。 */
    public String getName() {
        return this.name;
    }

    public int getMaxEnergy() {
        return this.maxEnergy;
    }

    public ItemStack getOutput() {
        return this.output.copy();
    }

    public String getDescriptionKey() {
        return this.descriptionKey;
    }

    @Nullable
    public ResourceKey<Level> getDimension() {
        return this.dimension;
    }

    /** 目标是否可被本条目吸取。 */
    public boolean matches(LivingEntity entity) {
        if (this.dimension != null && !entity.level().dimension().equals(this.dimension)) {
            return false;
        }
        return this.predicate.test(entity);
    }
}
