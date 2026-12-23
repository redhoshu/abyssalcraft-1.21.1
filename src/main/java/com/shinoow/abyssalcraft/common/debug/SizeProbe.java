package com.shinoow.abyssalcraft.common.debug;

import com.shinoow.abyssalcraft.AbyssalCraft;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

/**
 * 实体碰撞箱与经验掉落全量核对（{@code -Psizeprobe=true}）。
 *
 * <p>原作 1.12.2 的 {@code setSize(w, h)} 显式值，以及没写 setSize 时继承
 * {@code EntityMob}（0.6×1.8）/ {@code EntityThrowable}（0.25×0.25）/ {@code EntityArrow}（0.5×0.5）
 * 的默认值，逐个断言宽高。经验只对 {@code EntityAntiZombie} 有硬判定
 * （原作 {@code experienceValue = (int)(experienceValue * 2.5F)}，僵尸 5 → 12），其余实体原作
 * 未设经验（1.12 默认 0），本仓统一给 5 属已知登记偏差，这里只打印实际值供比对。</p>
 */
@EventBusSubscriber(modid = AbyssalCraft.MOD_ID, value = net.neoforged.api.distmarker.Dist.DEDICATED_SERVER)
public final class SizeProbe {

    private static final boolean ENABLED = Boolean.getBoolean("abyssalcraft.sizeprobe");
    private static boolean done;

    /** id → {宽, 高} */
    private static final Map<String, float[]> EXPECT = new LinkedHashMap<>();

    /** id → 原作经验值（只有 anti_zombie 被覆写，其余为 1.12 默认 0） */
    private static final Map<String, Integer> XP = new LinkedHashMap<>();

    private static void put(String id, float w, float h) {
        EXPECT.put(id, new float[] {w, h});
    }

    static {
        put("ghoul", 0.9F, 1.7F);
        put("depths_ghoul", 0.9F, 1.7F);
        put("dreaded_ghoul", 0.9F, 1.7F);
        put("omothol_ghoul", 1.3F, 2.7F);
        put("shadow_ghoul", 0.9F, 1.7F);
        put("abyssal_zombie", 0.6F, 1.8F);
        put("anti_ghoul", 0.9F, 1.7F);
        put("anti_zombie", 0.6F, 1.8F);
        put("anti_abyssal_zombie", 0.6F, 1.8F);
        put("anti_skeleton", 0.6F, 1.8F);
        put("anti_cow", 0.9F, 1.3F);
        put("anti_pig", 0.9F, 0.9F);
        put("anti_chicken", 0.3F, 0.7F);
        put("anti_bat", 0.5F, 0.9F);
        put("anti_spider", 1.4F, 0.9F);
        put("anti_creeper", 0.6F, 1.8F);
        put("anti_player", 0.6F, 1.8F);
        put("demon_cow", 0.9F, 1.3F);
        put("demon_pig", 0.9F, 0.9F);
        put("demon_chicken", 0.3F, 0.7F);
        put("demon_sheep", 0.9F, 1.3F);
        put("evil_cow", 0.9F, 1.3F);
        put("evil_pig", 0.9F, 0.9F);
        put("evil_chicken", 0.3F, 0.7F);
        put("evil_sheep", 0.9F, 1.3F);
        put("shadow_creature", 0.5F, 1.0F);
        put("shadow_monster", 0.6F, 1.8F);
        put("shadow_beast", 1.0F, 2.8F);
        put("shub_offspring", 1.0F, 2.9F);
        put("skeleton_goliath", 1.0F, 4.5F);
        put("dreadling", 0.8F, 1.5F);
        put("dread_spawn", 0.6F, 0.6F);
        put("greater_dread_spawn", 1.2F, 1.2F);
        put("lesser_dreadbeast", 1.8F, 1.8F);
        put("dreadguard", 1.0F, 3.0F);
        put("shoggoth", 1.2F, 1.8F);
        put("lesser_shoggoth", 0.9F, 1.3F);
        put("greater_shoggoth", 1.8F, 2.6F);
        put("coralium_squid", 0.8F, 0.8F);
        put("gatekeeper_minion", 0.8F, 2.7F);
        put("dragon_minion", 8.0F, 3.0F);
        put("remnant", 0.6F, 1.95F);
        put("chagaroth", 2.25F, 4.5F);
        put("chagaroth_fist", 0.6F, 1.8F);
        put("chagaroth_spawn", 0.6F, 0.6F);
        put("jzahar", 1.5F, 5.7F);
        put("sacthoth", 1.2F, 3.8F);
        put("dragon_boss", 24.0F, 12.0F);
        // 投掷物 / 特效实体
        put("acid_projectile", 0.25F, 0.25F);
        put("coralium_arrow", 0.5F, 0.5F);
        put("dread_slug", 0.25F, 0.25F);
        put("dreaded_charge", 1.0F, 1.0F);
        put("ink_projectile", 0.25F, 0.25F);
        put("black_hole", 2.0F, 2.0F);
        put("implosion", 2.0F, 2.0F);
        put("portal", 1.0F, 2.0F);
        put("single_portal", 1.0F, 2.0F);
        put("compass_tentacle", 0.25F, 0.25F);
        put("psdl_tracker", 0.25F, 0.25F);
        put("gatekeeper_essence", 0.25F, 0.25F);
        put("spirit_item", 0.1F, 0.1F);
        put("odb_primed", 0.98F, 0.98F);
        put("odbc_primed", 0.98F, 0.98F);

        XP.put("anti_zombie", 12);
    }

    private SizeProbe() {}

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        if (!ENABLED || done) {
            return;
        }
        done = true;
        MinecraftServer server = event.getServer();
        ServerLevel level = server.overworld();
        int checked = 0;
        int diff = 0;
        for (EntityType<?> type : BuiltInRegistries.ENTITY_TYPE) {
            ResourceLocation key = BuiltInRegistries.ENTITY_TYPE.getKey(type);
            if (!AbyssalCraft.MOD_ID.equals(key.getNamespace())) {
                continue;
            }
            float[] want = EXPECT.get(key.getPath());
            if (want == null) {
                continue;
            }
            Entity created = type.create(level);
            if (created == null) {
                AbyssalCraft.LOGGER.warn("[SIZE] {} 无法构造", key.getPath());
                diff++;
                continue;
            }
            checked++;
            float w = (float) created.getBbWidth();
            float h = (float) created.getBbHeight();
            boolean ok = Math.abs(w - want[0]) < 1.0E-4F && Math.abs(h - want[1]) < 1.0E-4F;
            // 经验要真实进一次世界，才会走 ACExperienceAlignment 的对齐钩子
            level.addFreshEntity(created);
            int xp = created instanceof Mob mob ? com.shinoow.abyssalcraft.common.entity.ACExperienceAlignment.getXpReward(mob) : -1;
            int wantXp = com.shinoow.abyssalcraft.common.entity.ACExperienceAlignment.originalXp(key.getPath());
            // 投掷物/特效实体不是 Mob，不参与经验判定
            boolean xpOk = !(created instanceof Mob) || xp == wantXp;
            if (!ok || !xpOk) {
                diff++;
            }
            AbyssalCraft.LOGGER.info("[SIZE] {} 宽={} 高={} 经验={}/{} => {}{}",
                    key.getPath(), w, h, xp, wantXp, ok ? "OK" : "DIFF", xpOk ? "" : " XPDIFF");
            if (!ok) {
                AbyssalCraft.LOGGER.warn("[SIZE] {} 期望 宽={} 高={}", key.getPath(), want[0], want[1]);
            }
            created.discard();
        }
        AbyssalCraft.LOGGER.info("[SIZE] ===== 碰撞箱 checked={} diff={} =====", checked, diff);
    }
}
