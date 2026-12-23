package com.shinoow.abyssalcraft.common.blockentity;

import com.shinoow.abyssalcraft.api.energy.IEnergyContainer;
import com.shinoow.abyssalcraft.api.entity.IShadowEntity;
import com.shinoow.abyssalcraft.common.block.SacrificialAltarBlock;
import com.shinoow.abyssalcraft.common.energy.ItemPE;
import com.shinoow.abyssalcraft.registry.ACBlockEntities;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/**
 * 献祭祭坛（原作 {@code TileEntitySacrificialAltar}）。
 * <p>
 * 原作干三件事，一件都不少地照抄在这里：
 * <ol>
 *   <li>槽内那件物品按 20 PE/tick 充电（{@code PEUtils.transferPEFromContainer(item, this, 20)}）；</li>
 *   <li>每 tick 扫 8×3×8 内的活体，排除亡灵（{@code UNDEAD}）与暗影（{@code SHADOW}）、幼体、尸体，
 *       最多收 {@code 1 + tier} 个目标；目标只要存活就被挂 20 tick 的发光（无粒子）；</li>
 *   <li>目标死掉（且死因不是 void 那类无伤害源的）且祭坛没在冷却、没满 → 把目标的最大生命值换成 PE，
 *       计入 {@code collectionLimit}；累计到容量的 1/5 就进冷却，冷却时长 {@code 1200 - 200*tier}。</li>
 * </ol>
 * 目标列表原作不写 NBT，重载即清空，这里同样不持久化。
 */
public class SacrificialAltarBlockEntity extends BlockEntity implements IEnergyContainer {

    /** 原作 {@code PEUtils.transferPEFromContainer(item, this, 20)} 的每 tick 量。 */
    private static final float CHARGE_PER_TICK = 20.0F;

    private float energy;
    private ItemStack item = ItemStack.EMPTY;
    private int collectionLimit;
    private int coolDown;
    private final List<LivingEntity> targets = new ArrayList<>();

    public SacrificialAltarBlockEntity(BlockPos pos, BlockState state) {
        super(ACBlockEntities.SACRIFICIAL_ALTAR.get(), pos, state);
    }

    public ItemStack getItem() {
        return item;
    }

    public void setItem(ItemStack stack) {
        this.item = stack;
        setChanged();
    }

    public int getCoolDown() {
        return coolDown;
    }

    public void setCoolDown(int value) {
        this.coolDown = Math.max(0, value);
        setChanged();
    }

    public boolean isCoolingDown() {
        return coolDown > 0;
    }

    public int getCollectionLimit() {
        return collectionLimit;
    }

    public void setCollectionLimit(int value) {
        this.collectionLimit = value;
        setChanged();
    }

    /** 仅供自检探针：当前挂着几个目标。 */
    public int targetCount() {
        return targets.size();
    }

    @Override
    public float getContainedEnergy() {
        return energy;
    }

    @Override
    public int getMaxEnergy() {
        Block block = getBlockState().getBlock();
        return block instanceof SacrificialAltarBlock altar ? altar.peCapacity() : 5_000;
    }

    /** 容量由方块决定（tiered 款按 tier 递推）。 */
    private int tier() {
        Block block = getBlockState().getBlock();
        return block instanceof SacrificialAltarBlock altar ? altar.peTier() : 0;
    }

    @Override
    public void setEnergy(float value) {
        float clamped = Mth.clamp(value, 0.0F, getMaxEnergy());
        if (clamped != energy) {
            energy = clamped;
            setChanged();
        }
    }

    /** 原作 {@code canAcceptPE()} 返回 false：祭坛内的 PE 只由献祭产生，不从外部推入。 */
    @Override
    public boolean canAcceptPE() {
        return false;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putFloat("PotEnergy", energy);
        tag.putInt("CollectionLimit", collectionLimit);
        tag.putInt("CoolDown", coolDown);
        if (!item.isEmpty()) {
            tag.put("Item", item.save(registries));
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        energy = tag.getFloat("PotEnergy");
        collectionLimit = tag.getInt("CollectionLimit");
        coolDown = tag.getInt("CoolDown");
        item = tag.contains("Item")
                ? ItemStack.parse(registries, tag.getCompound("Item")).orElse(ItemStack.EMPTY)
                : ItemStack.EMPTY;
    }

    /** 自检用：被自动 ticker 调了多少次（判断方块实体 ticker 有没有挂上）。 */
    public static int CALLS = 0;

    public static void serverTick(Level level, BlockPos pos, BlockState state, SacrificialAltarBlockEntity altar) {
        CALLS++;
        if (level.isClientSide) {
            return;
        }
        altar.tick();
    }

    private void tick() {
        if (coolDown > 0) {
            coolDown--;
        }
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }

        // 1. 槽内物品充电
        if (!item.isEmpty() && energy > 0.0F && ItemPE.accepts(item)) {
            float space = ItemPE.capacity(item) - ItemPE.get(item);
            if (space > 0.0F) {
                float moved = Math.min(CHARGE_PER_TICK, Math.min(energy, space));
                if (moved > 0.0F) {
                    ItemPE.add(item, moved);
                    setEnergy(energy - moved);
                }
            }
        }

        // 2. 目标收集：8×3×8，排除亡灵 / 暗影 / 幼体 / 尸体
        int maxTargets = 1 + tier();
        if (targets.size() < maxTargets) {
            List<LivingEntity> mobs = serverLevel.getEntitiesOfClass(LivingEntity.class,
                    new AABB(worldPosition).inflate(8.0D, 3.0D, 8.0D),
                    mob -> mob.isAlive() && !mob.isBaby() && qualifies(mob));
            for (LivingEntity mob : mobs) {
                if (targets.size() >= maxTargets) {
                    break;
                }
                if (!targets.contains(mob)) {
                    targets.add(mob);
                }
            }
        }

        // 3. 挂发光 + 死亡结算
        for (int i = 0; i < targets.size(); ) {
            LivingEntity target = targets.get(i);
            boolean notFull = getContainedEnergy() < getMaxEnergy();
            if (notFull) {
                target.addEffect(new MobEffectInstance(MobEffects.GLOWING, 20, 0, false, false));
            }
            if (!target.isAlive() && target.getLastDamageSource() != null
                    && !isCoolingDown() && notFull) {
                float worth = target.getMaxHealth();
                addEnergy(worth);
                collectionLimit += worth;
                targets.remove(i);
                continue;
            }
            i++;
        }

        // 4. 累计到 1/5 容量就进冷却
        if (collectionLimit >= getMaxEnergy() / 5) {
            collectionLimit = 0;
            coolDown = 1200 - 200 * tier();
            setChanged();
        }
    }

    /** 原作条件是「非亡灵、非暗影」。 */
    private static boolean qualifies(LivingEntity mob) {
        if (mob.isInvertedHealAndHarm()) {
            return false;
        }
        return !(mob instanceof IShadowEntity);
    }
}
