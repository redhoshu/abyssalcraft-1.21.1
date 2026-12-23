package com.shinoow.abyssalcraft.common.damage;

import com.shinoow.abyssalcraft.AbyssalCraft;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.level.Level;

/**
 * 原作 {@code AbyssalCraftAPI} 里的 5 个自定义 {@code DamageSource}（1.12.2 第 70~74 行）。
 * <p>
 * 1.12.2 的写法是 {@code new DamageSource("coralium").setDamageBypassesArmor().setMagicDamage()}，
 * 1.21.1 必须落成「数据包里的 {@code damage_type} + 标签」：
 * <ul>
 *   <li>{@code coralium} / {@code dread}：穿甲 + 受抗性药水影响（对应 setMagicDamage）</li>
 *   <li>{@code antimatter} / {@code shadow} / {@code acid}：穿甲 + 无视抗性（对应 setDamageIsAbsolute）</li>
 * </ul>
 * 见 {@code data/abyssalcraft/damage_type/*.json} 与 {@code data/minecraft/tags/damage_type/*.json}。
 */
public final class ACDamageTypes {

    public static final ResourceKey<DamageType> CORALIUM = key("coralium");
    public static final ResourceKey<DamageType> DREAD = key("dread");
    public static final ResourceKey<DamageType> ANTIMATTER = key("antimatter");
    public static final ResourceKey<DamageType> SHADOW = key("shadow");
    public static final ResourceKey<DamageType> ACID = key("acid");

    /** 硬核模式下怪物对玩家的附伤（原作 causeMobDamage + bypassesArmor + isAbsolute）。 */
    public static final ResourceKey<DamageType> HARDCORE_MOB_ATTACK = key("hardcore_mob_attack");

    /** 黑洞贴身重压（原作 CRAMMING + bypassesArmor + isAbsolute + 创造模式也吃）。 */
    public static final ResourceKey<DamageType> HARDCORE_CRAMMING = key("hardcore_cramming");

    /**
     * 法术造成的穿甲绝对伤害。
     * <p>原作 1.12.2 里生命汲取、克苏鲁之握、放逐都写的是
     * {@code causePlayerDamage(player).setDamageBypassesArmor().setDamageIsAbsolute()}，
     * 1.21 用一条独立 damage_type + {@code bypasses_armor} / {@code bypasses_resistance} 标签复刻。
     */
    public static final ResourceKey<DamageType> SPELL_PIERCING = key("spell_piercing");

    private ACDamageTypes() {}

    private static ResourceKey<DamageType> key(String name) {
        return ResourceKey.create(Registries.DAMAGE_TYPE,
                ResourceLocation.fromNamespaceAndPath(AbyssalCraft.MOD_ID, name));
    }

    public static DamageSource of(Level level, ResourceKey<DamageType> type) {
        return new DamageSource(level.registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE).getOrThrow(type));
    }

    public static DamageSource coralium(Level level) {
        return of(level, CORALIUM);
    }

    public static DamageSource dread(Level level) {
        return of(level, DREAD);
    }

    public static DamageSource antimatter(Level level) {
        return of(level, ANTIMATTER);
    }

    public static DamageSource shadow(Level level) {
        return of(level, SHADOW);
    }

    public static DamageSource acid(Level level) {
        return of(level, ACID);
    }

    /**
     * 硬核模式下生物/弹射物对玩家的附伤源（原作 {@code causeMobDamage(...).setDamageBypassesArmor().setDamageIsAbsolute()}）。
     * <p>伤害类型已挂 {@code bypasses_armor} + {@code bypasses_resistance}，击杀归属给 {@code attacker}。
     */
    public static DamageSource hardcoreMobAttack(Level level, net.minecraft.world.entity.Entity attacker) {
        var holder = level.registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE).getOrThrow(HARDCORE_MOB_ATTACK);
        return attacker == null
                ? new DamageSource(holder)
                : new DamageSource(holder, attacker, attacker);
    }

    /** 黑洞贴身重压（原作 {@code DamageSource.CRAMMING.setDamageAllowedInCreativeMode().setDamageBypassesArmor().setDamageIsAbsolute()}）。 */
    public static DamageSource hardcoreCramming(Level level) {
        return of(level, HARDCORE_CRAMMING);
    }

    /**
     * 法术穿甲伤害（原作 {@code causePlayerDamage(player).setDamageBypassesArmor().setDamageIsAbsolute()}）。
     * <p>击杀归属与仇恨都给施法玩家。
     */
    public static DamageSource spellPiercing(Level level, net.minecraft.world.entity.Entity caster) {
        var holder = level.registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE).getOrThrow(SPELL_PIERCING);
        return caster == null ? new DamageSource(holder) : new DamageSource(holder, caster, caster);
    }

    public static boolean isCoralium(DamageSource source) {
        return source.is(CORALIUM);
    }

    public static boolean isDread(DamageSource source) {
        return source.is(DREAD);
    }

    public static boolean isAntimatter(DamageSource source) {
        return source.is(ANTIMATTER);
    }

    public static boolean isShadow(DamageSource source) {
        return source.is(SHADOW);
    }

    public static boolean isAcid(DamageSource source) {
        return source.is(ACID);
    }
}
