package com.shinoow.abyssalcraft.registry;

import com.shinoow.abyssalcraft.AbyssalCraft;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

/**
 * 状态效果注册表。
 * <p>
 * 原作在 {@code AbyssalCraftAPI} 里直接 new 出 {@code dread_plague} / {@code coralium_plague}，
 * 1.21 必须走注册表，所以这里先建两张「瘟疫」牌，实体命中时按原作时长挂上。
 */
public final class ACEffects {

    public static final DeferredRegister<MobEffect> EFFECTS =
            DeferredRegister.create(Registries.MOB_EFFECT, AbyssalCraft.MOD_ID);

    /** 恐惧瘟疫：每 (25 >> 等级) tick 造成 1 点恐惧伤害，恐惧生物免疫。 */
    public static final Holder<MobEffect> DREAD_PLAGUE = register("dread_plague",
            () -> new PlagueEffect(MobEffectCategory.HARMFUL, 0xAD1313, 1.0F, true, 25));

    /** 珊瑚瘟疫：每 (40 >> 等级) tick 造成 2 点珊瑚伤害，深渊生物免疫。 */
    public static final Holder<MobEffect> CORALIUM_PLAGUE = register("coralium_plague",
            () -> new PlagueEffect(MobEffectCategory.HARMFUL, 0x00FFFF, 2.0F, false, 40));

    /** 反物质：每 tick 5 点反物质伤害，反物质生物与穿埃萨修胸甲者免疫（原作 {@code applyAntimatterEffect}）。 */
    public static final Holder<MobEffect> ANTIMATTER = register("antimatter",
            () -> new AntimatterEffect(MobEffectCategory.HARMFUL, 0xFFFFFF));

    /** 珊瑚解药：挂上后立刻清掉珊瑚瘟疫（原作解药物品给的 60 秒标记效果）。 */
    public static final Holder<MobEffect> CORALIUM_ANTIDOTE = register("coralium_antidote",
            () -> new AntidoteEffect(MobEffectCategory.BENEFICIAL, 0x00FF06, CORALIUM_PLAGUE));

    /** 恐惧解药：挂上后立刻清掉恐惧瘟疫。 */
    public static final Holder<MobEffect> DREAD_ANTIDOTE = register("dread_antidote",
            () -> new AntidoteEffect(MobEffectCategory.BENEFICIAL, 0x00FF06, DREAD_PLAGUE));

    private ACEffects() {}

    private static Holder<MobEffect> register(String name, Supplier<MobEffect> effect) {
        return EFFECTS.register(name, effect);
    }

    public static void register(IEventBus modBus) {
        EFFECTS.register(modBus);
    }

    /**
     * 瘟疫类效果：周期性伤害，数值与节奏 1:1 照原作 {@code PotionEffectUtil}
     * （恐惧 1 点 / 25 tick，珊瑚 2 点 / 40 tick，都随等级右移缩短）。
     * <p>
     * 原作在 {@code applyEffectTick} 里先查 {@code ArmorUtil.hasHelmetWithResistance} 再打伤害，
     * 本移植同样在这里拦（不拦普通伤害，只有瘟疫跳伤被头盔吃掉）。
     */
    private static final class PlagueEffect extends MobEffect {

        private final float damage;
        private final boolean dread;
        private final int period;

        PlagueEffect(MobEffectCategory category, int color, float damage, boolean dread, int period) {
            super(category, color);
            this.damage = damage;
            this.dread = dread;
            this.period = period;
        }

        @Override
        public boolean applyEffectTick(LivingEntity entity, int amplifier) {
            if (this.dread) {
                // 恐惧瘟疫：整段原作 applyDreadEffect（传播 / 群系扩散 / 解锁 / 跳伤 / 死亡变身）都在这里
                com.shinoow.abyssalcraft.common.effect.DreadPlagueLogic.tick(entity, amplifier);
                return true;
            }
            // 珊瑚瘟疫：原作在跳伤前先查头盔抗性（ArmorUtil.hasHelmetWithResistance）
            if (com.shinoow.abyssalcraft.common.armor.ACArmorHooks.resistsCoralium(entity)) {
                return true;
            }
            entity.hurt(com.shinoow.abyssalcraft.common.damage.ACDamageTypes.coralium(entity.level()), this.damage);
            return true;
        }

        @Override
        public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
            if (this.dread) {
                // 原作的恐惧瘟疫是每 tick 判定（内部按 % 100 / % 200 / % 25 分档）
                return true;
            }
            int interval = Math.max(1, this.period >> Math.min(amplifier, 6));
            return duration % interval == 0;
        }
    }

    /**
     * 反物质（原作 {@code PotionEffectUtil.applyAntimatterEffect}）：
     * 每 tick 5 点反物质伤害；反物质生物免疫、穿埃萨修胸甲免疫；
     * 被它打死的僵尸 / 深渊僵尸 / 食尸鬼 / 蝙蝠会就地转成对应的反物质版本。
     */
    private static final class AntimatterEffect extends MobEffect {

        AntimatterEffect(MobEffectCategory category, int color) {
            super(category, color);
        }

        @Override
        public boolean applyEffectTick(LivingEntity entity, int amplifier) {
            if (entity instanceof com.shinoow.abyssalcraft.api.entity.IAntiEntity) {
                return true;
            }
            if (entity.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.CHEST)
                    .is(ACItems.ETHAXIUM_CHESTPLATE.get())) {
                return true;
            }
            entity.hurt(com.shinoow.abyssalcraft.common.damage.ACDamageTypes.antimatter(entity.level()), 5.0F);
            if (entity.isDeadOrDying()) {
                convertToAnti(entity);
            }
            return true;
        }

        @Override
        public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
            return true;
        }

        /** 原作在实体死亡时把它换成反物质版本（僵尸 → 反物质僵尸，以此类推）。 */
        private static void convertToAnti(LivingEntity entity) {
            if (entity.level().isClientSide) {
                return;
            }
            net.minecraft.world.entity.EntityType<?> type = null;
            if (entity instanceof com.shinoow.abyssalcraft.common.entity.EntityAbyssalZombie) {
                type = ACEntities.ANTI_ABYSSAL_ZOMBIE.get();
            } else if (entity instanceof net.minecraft.world.entity.monster.Zombie) {
                type = ACEntities.ANTI_ZOMBIE.get();
            } else if (entity instanceof com.shinoow.abyssalcraft.common.entity.ghoul.EntityGhoulBase) {
                type = ACEntities.ANTI_GHOUL.get();
            } else if (entity instanceof net.minecraft.world.entity.ambient.Bat) {
                type = ACEntities.ANTI_BAT.get();
            }
            if (type == null) {
                return;
            }
            net.minecraft.world.entity.Entity anti = type.create(entity.level());
            if (anti == null) {
                return;
            }
            anti.moveTo(entity.getX(), entity.getY(), entity.getZ(), entity.getYRot(), entity.getXRot());
            entity.level().addFreshEntity(anti);
            entity.discard();
        }
    }

    /** 解药标记（原作解药物品给的 60 秒效果）：挂上即清掉对应瘟疫。 */
    private static final class AntidoteEffect extends MobEffect {

        private final Holder<MobEffect> plague;

        AntidoteEffect(MobEffectCategory category, int color, Holder<MobEffect> plague) {
            super(category, color);
            this.plague = plague;
        }

        @Override
        public boolean applyEffectTick(LivingEntity entity, int amplifier) {
            if (entity.hasEffect(this.plague)) {
                entity.removeEffect(this.plague);
            }
            return true;
        }

        @Override
        public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
            return true;
        }
    }
}
