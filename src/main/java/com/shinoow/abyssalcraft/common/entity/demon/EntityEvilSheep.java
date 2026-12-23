package com.shinoow.abyssalcraft.common.entity.demon;

import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * 邪恶羊：12 血，普通羊外观但主动攻击。
 * <p>
 * 原作的特殊点：它杀掉过的玩家会被它记住（{@code PlayerUUID}/{@code PlayerName}），
 * 记住之后剪它就不再掉羊毛，而是掉腐肉。
 */
public class EntityEvilSheep extends EntityEvilAnimal {

    @Nullable
    private UUID killedPlayerUUID;
    @Nullable
    private String killedPlayerName;

    public EntityEvilSheep(EntityType<? extends Monster> type, Level level) {
        super(type, level);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        // 原作 EntityEvilSheep：tasks.addTask(3, entityAIEatGrass) —— 羊会低头吃草
        this.goalSelector.addGoal(3, new net.minecraft.world.entity.ai.goal.EatBlockGoal(this));
    }

    public static AttributeSupplier.Builder createAttributes() {
        return EntityEvilAnimal.createEvilAttributes()
                .add(Attributes.MAX_HEALTH, com.shinoow.abyssalcraft.config.ACConfig.hardcore() ? 24D : 12D);
    }

    @Override
    protected net.minecraft.world.entity.EntityType<? extends EntityDemonAnimal> getDemonType() {
        return com.shinoow.abyssalcraft.registry.ACEntities.DEMON_SHEEP.get();
    }

    // ---------------------------------------------------------------- 记仇

    /** 原作 {@code setKilledPlayer(EntityPlayer)}：被它杀死的玩家记在它身上。 */
    public void setKilledPlayer(Player player) {
        this.killedPlayerUUID = player.getUUID();
        this.killedPlayerName = player.getName().getString();
    }

    @Nullable
    public UUID getKilledPlayerUUID() {
        return this.killedPlayerUUID;
    }

    @Nullable
    public String getKilledPlayerName() {
        return this.killedPlayerName;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (this.killedPlayerUUID != null) {
            tag.putString("PlayerUUID", this.killedPlayerUUID.toString());
        }
        if (this.killedPlayerName != null && !this.killedPlayerName.isEmpty()) {
            tag.putString("PlayerName", this.killedPlayerName);
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("PlayerUUID")) {
            try {
                this.killedPlayerUUID = UUID.fromString(tag.getString("PlayerUUID"));
            } catch (IllegalArgumentException ignored) {
                this.killedPlayerUUID = null;
            }
        }
        if (tag.contains("PlayerName")) {
            this.killedPlayerName = tag.getString("PlayerName");
        }
    }

    // ---------------------------------------------------------------- 音效

    /** 原作 {@code getAmbientSound}：普通羊的咩叫。 */
    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.SHEEP_AMBIENT;
    }

    /** 原作 {@code getDeathSound}：普通羊的死亡声。 */
    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.SHEEP_DEATH;
    }

    /** 原作 {@code playStepSound}：羊蹄步声，音量 0.15。 */
    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        this.playSound(SoundEvents.SHEEP_STEP, 0.15F, 1.0F);
    }

    // ---------------------------------------------------------------- 剪毛

    /** 原作 {@code getShearingDrop}：杀过人就掉腐肉，没杀过就掉羊毛。 */
    @Override
    public ItemStack getShearingDrop() {
        boolean hasKilled = this.killedPlayerUUID != null && this.killedPlayerName != null;
        return new ItemStack(hasKilled ? Items.ROTTEN_FLESH : Blocks.WHITE_WOOL.asItem());
    }
}
