package com.shinoow.abyssalcraft.common.entity;

import com.shinoow.abyssalcraft.AbyssalCraft;
import java.lang.reflect.Field;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Mob;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;

/**
 * 经验掉落对齐原作。
 *
 * <p>1.12.2 里 {@code EntityLiving.experienceValue} 默认是 <b>0</b>，AbyssalCraft 全部自定义生物都没有
 * 显式设置，唯一的例外是 {@code EntityAntiZombie}：{@code experienceValue = (int)(experienceValue * 2.5F)}
 * （僵尸自带 5 点 → 12）。而 1.21 的原版继承链会给 {@code Skeleton} / {@code Monster} / {@code EnderDragon}
 * 等塞进 3~500 点经验，等于凭空多出一套经验经济。这里在实体进世界时统一抹平回原作值。</p>
 */
@EventBusSubscriber(modid = AbyssalCraft.MOD_ID)
public final class ACExperienceAlignment {

    /** {@code Mob#xpReward} 是 protected，且没有 setter，只能反射写。 */
    private static final Field XP_FIELD = xpField();

    private static Field xpField() {
        try {
            Field f = Mob.class.getDeclaredField("xpReward");
            f.setAccessible(true);
            return f;
        } catch (ReflectiveOperationException e) {
            AbyssalCraft.LOGGER.error("[XP] 找不到 Mob.xpReward，经验对齐失效", e);
            return null;
        }
    }

    private ACExperienceAlignment() {}

    public static int getXpReward(Mob mob) {
        if (XP_FIELD == null) {
            return mob.getExperienceReward(null, null);
        }
        try {
            return XP_FIELD.getInt(mob);
        } catch (IllegalAccessException e) {
            return mob.getExperienceReward(null, null);
        }
    }

    public static void setXpReward(Mob mob, int xp) {
        if (XP_FIELD == null) {
            return;
        }
        try {
            XP_FIELD.setInt(mob, xp);
        } catch (IllegalAccessException ignored) {
            // 反射失败时保持原值
        }
    }

    /** 原作经验值：只有反僵尸被覆写成 ×2.5，其余实体全部是 1.12 默认的 0。 */
    public static int originalXp(String path) {
        return "anti_zombie".equals(path) ? 12 : 0;
    }

    @SubscribeEvent
    public static void onEntityJoinLevel(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide()) {
            return;
        }
        if (!(event.getEntity() instanceof Mob mob)) {
            return;
        }
        ResourceLocation key = BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType());
        if (!AbyssalCraft.MOD_ID.equals(key.getNamespace())) {
            return;
        }
        setXpReward(mob, originalXp(key.getPath()));
    }
}
