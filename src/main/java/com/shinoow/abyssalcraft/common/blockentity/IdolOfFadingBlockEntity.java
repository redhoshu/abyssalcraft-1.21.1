package com.shinoow.abyssalcraft.common.blockentity;

import com.shinoow.abyssalcraft.api.energy.IEnergyContainer;
import com.shinoow.abyssalcraft.common.entity.shadow.EntityShadowBeast;
import com.shinoow.abyssalcraft.common.entity.shadow.EntityShadowCreature;
import com.shinoow.abyssalcraft.common.entity.shadow.EntityShadowMonster;
import com.shinoow.abyssalcraft.registry.ACBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 衰败神像（原作 {@code TileEntityIdolOfFading extends TileEntityIdolBase}）。
 * <p>
 * 原作逻辑全部集中在 {@code TileEntityIdolBase}：有效状态里 {@code cooldown++}，
 * 攒满 {@code getMaxCooldown()} 且 PE 够 {@code getPEPerActivation()} 就 {@code activate()}。
 * 神像这一支只负责三件事：
 * <ul>
 *   <li>有效状态 = 非和平难度 + 开着 {@code doMobSpawning} + 神像上方**看不见天空**（{@code !canBlockSeeSky(pos.up())}）；</li>
 *   <li>冷却 200 tick、门槛 100 PE；</li>
 *   <li>激活时按 {@code nextInt(10)==0 → 野兽 / nextInt(3)==0 → 怪物 / 否则 → 生物} 掷点，
 *       32 格内有玩家才真的生成，生成点必须是头顶两格空气，然后按品种扣 100/50/25 PE。</li>
 * </ul>
 * 注意原作「门槛 100」与「实扣 25/50/100」是两回事：能量只要 ≥100 就能触发，掷到小弟时只扣 25。
 * 那是原作就有的语义，这里照抄。容量 1000。
 */
public class IdolOfFadingBlockEntity extends BlockEntity implements IEnergyContainer {

    private static final int MAX_COOLDOWN = 200;
    private static final float PE_PER_ACTIVATION = 100.0F;

    /** 自检探针用：置 true 时跳过「32 格内有玩家」这道检查（生产环境恒为 false）。 */
    public static boolean TEST_PLAYER_PRESENT = false;

    /** 自检用：serverTick 实际进了多少次。 */
    public static int TICKS = 0;

    private int cooldown;
    private float energy;

    public IdolOfFadingBlockEntity(BlockPos pos, BlockState state) {
        super(ACBlockEntities.IDOL_OF_FADING.get(), pos, state);
    }

    public int getCooldown() {
        return cooldown;
    }

    public void setCooldown(int value) {
        this.cooldown = value;
        setChanged();
    }

    @Override
    public float getContainedEnergy() {
        return energy;
    }

    @Override
    public int getMaxEnergy() {
        return 1_000;
    }

    @Override
    public void setEnergy(float value) {
        float clamped = Mth.clamp(value, 0.0F, getMaxEnergy());
        if (clamped != energy) {
            energy = clamped;
            setChanged();
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("Cooldown", cooldown);
        tag.putFloat("PotEnergy", energy);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        cooldown = tag.getInt("Cooldown");
        energy = tag.getFloat("PotEnergy");
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, IdolOfFadingBlockEntity idol) {
        if (level.isClientSide) {
            return;
        }
        idol.tick();
    }

    private void tick() {
        TICKS++;
        if (!isValidState()) {
            return;
        }
        cooldown++;
        if (cooldown >= MAX_COOLDOWN && energy >= PE_PER_ACTIVATION) {
            cooldown = 0;
            activate();
            setChanged();
        }
    }

    /** 原作 {@code isValidState()}。 */
    public boolean isValidState() {
        if (level == null || level.getDifficulty() == Difficulty.PEACEFUL) {
            return false;
        }
        if (!level.getGameRules().getBoolean(GameRules.RULE_DOMOBSPAWNING)) {
            return false;
        }
        return !level.canSeeSky(worldPosition.above());
    }

    /** 原作 {@code activate()}：先掷品种，再要求附近有玩家，再要求头顶两格是空气。 */
    private void activate() {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        int num = rollKind();
        boolean hasPlayer = TEST_PLAYER_PRESENT
                || serverLevel.getNearestPlayer(worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(),
                        32.0D, false) != null;
        if (!hasPlayer) {
            return;
        }
        Mob mob = createShadow(serverLevel, num);
        // 原作 setPosition()：只有头顶两格都是空气才把坐标挪到 (x, y+1, z)，
        // 否则**不动坐标也要 spawn**（1.12 里那样会在 (0,0,0) 落地）。这里照抄，不额外拦截。
        if (serverLevel.isEmptyBlock(worldPosition.above()) && serverLevel.isEmptyBlock(worldPosition.above(2))) {
            mob.moveTo(worldPosition.getX(), worldPosition.getY() + 1, worldPosition.getZ(), mob.getYRot(), mob.getXRot());
        }
        mob.finalizeSpawn(serverLevel, serverLevel.getCurrentDifficultyAt(worldPosition),
                MobSpawnType.STRUCTURE, null);
        serverLevel.addFreshEntity(mob);
        consumeEnergy(peFor(num));
    }

    /** 原作 {@code getNum()}：两次独立掷点（1/10 → 2，否则 1/3 → 1，否则 0），照抄不合并。 */
    private int rollKind() {
        if (level.getRandom().nextInt(10) == 0) {
            return 2;
        } else if (level.getRandom().nextInt(3) == 0) {
            return 1;
        }
        return 0;
    }

    private static Mob createShadow(ServerLevel level, int num) {
        return switch (num) {
            case 1 -> new EntityShadowMonster(com.shinoow.abyssalcraft.registry.ACEntities.SHADOW_MONSTER.get(), level);
            case 2 -> new EntityShadowBeast(com.shinoow.abyssalcraft.registry.ACEntities.SHADOW_BEAST.get(), level);
            default -> new EntityShadowCreature(com.shinoow.abyssalcraft.registry.ACEntities.SHADOW_CREATURE.get(), level);
        };
    }

    private static float peFor(int num) {
        return switch (num) {
            case 1 -> 50.0F;
            case 2 -> 100.0F;
            default -> 25.0F;
        };
    }
}
