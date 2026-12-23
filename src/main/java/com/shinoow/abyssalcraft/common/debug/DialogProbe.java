package com.shinoow.abyssalcraft.common.debug;

import com.shinoow.abyssalcraft.AbyssalCraft;
import com.shinoow.abyssalcraft.registry.ACEntities;
import java.util.List;
import net.minecraft.locale.Language;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * 台词系统自检（只在 {@code -Dabyssalcraft.dialogprobe=true} 时生效）。
 * <ol>
 *   <li>逐个检查原作全部台词键在当前语言里能不能翻译出来（翻不出来会原样返回键名）</li>
 *   <li>把查扎哈尔、查伽洛斯、阿索拉各放一只并打死，让死亡演出把台词按 tick 播出来</li>
 * </ol>
 * 配合 {@code -Dabyssalcraft.dialoglog=true} 使用，播出的每句都会以 {@code [BOSSDLG]} 落日志。
 */
@EventBusSubscriber(modid = AbyssalCraft.MOD_ID, value = net.neoforged.api.distmarker.Dist.DEDICATED_SERVER)
public final class DialogProbe {

    private static final boolean ENABLED = Boolean.getBoolean("abyssalcraft.dialogprobe");

    /** 原作 en_us.lang 里所有跟台词/提示相关的键。 */
    private static final List<String> KEYS = List.of(
            "message.jzahar.creative.1", "message.jzahar.creative.2", "message.jzahar.fourthwall",
            "message.jzahar.banish.vanilla", "message.jzahar.banish.ac", "message.jzahar.banish.jzh",
            "message.jzahar.banish.other",
            "message.jzahar.death.1", "message.jzahar.death.2", "message.jzahar.death.3",
            "message.jzahar.death.4", "message.jzahar.death.5", "message.jzahar.death.6",
            "message.jzahar.death.7", "message.jzahar.death.8", "message.jzahar.death.9",
            "message.jzahar.death.10", "message.jzahar.death.11", "message.jzahar.death.12",
            "message.jzahar.death.13",
            "message.jzahar.respawn", "message.jzahar.corrupting", "message.jzahar.cleansing",
            "message.asorah.spawn", "message.asorah.death.1", "message.asorah.death.2", "message.asorah.death.3",
            "message.chagaroth.death.1", "message.chagaroth.death.2", "message.chagaroth.death.3",
            "message.chagaroth.death.4", "message.dreadaltartop.spawn",
            "message.sacthoth.spawn.1", "message.sacthoth.spawn.2", "message.sacthoth.damage.explosion",
            "message.sacthoth.damage.projectile",
            "message.remnant.busy", "message.remnant.insult.0", "message.remnant.insult.1",
            "message.remnant.insult.2",
            "message.necronomicon.nope", "message.portalplacer.error.1", "message.portalplacer.error.2",
            "message.ritual.missingsacrifice", "message.ritual.massenchanttamper", "message.ritual.notsamechunk",
            "message.spiritaltar.1", "message.spiritaltar.2", "message.spiritaltar.3",
            "message.spiritaltar.4", "message.spiritaltar.5");

    private static final List<Entity> BOSSES = new java.util.ArrayList<>();
    private static int startedTick = -1;
    private static int phase;
    private static int phaseStart = -1;
    private static boolean killed;
    private static net.neoforged.neoforge.common.util.FakePlayer fake;

    private DialogProbe() {}

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        if (!ENABLED) {
            return;
        }
        MinecraftServer server = event.getServer();
        ServerLevel level = server.overworld();

        Language language = Language.getInstance();
        int missing = 0;
        for (String key : KEYS) {
            if (!language.has(key)) {
                missing++;
                AbyssalCraft.LOGGER.warn("[DLGPROBE] 缺词条 {}", key);
            }
        }
        AbyssalCraft.LOGGER.info("[DLGPROBE] 词条检查 共={} 缺失={}", KEYS.size(), missing);

        // 遗留的查扎哈尔要等出生点区块加载完才看得见，所以清理与布场都延后到 tick 里做
        startedTick = server.getTickCount();
    }

    /** 清掉世界里遗留的查扎哈尔（原作设定：同时只能有一个，否则新放的会被驱逐）。 */
    private static void purgeOldJzahar(ServerLevel level) {
        for (Entity old : level.getEntitiesOfClass(Entity.class, new net.minecraft.world.phys.AABB(
                -512, -128, -512, 512, 512, 512),
                e -> e.getType() == ACEntities.JZAHAR.get())) {
            old.discard();
            AbyssalCraft.LOGGER.info("[DLGPROBE] 清理遗留查扎哈尔 @{}", old.blockPosition());
        }
    }

    private static void spawnBoss(ServerLevel level, net.minecraft.world.entity.EntityType<? extends Entity> type,
                                  int dx, int dz) {
        Entity entity = type.create(level);
        if (entity == null) {
            AbyssalCraft.LOGGER.error("[DLGPROBE] 生成失败 {}", type);
            return;
        }
        if (entity instanceof Mob mob) {
            mob.setNoAi(true);
            mob.setPersistenceRequired();
        }
        int bx = level.getSharedSpawnPos().getX() + dx;
        int bz = level.getSharedSpawnPos().getZ() + dz;
        level.getChunk(bx >> 4, bz >> 4); // 先把区块拉进内存，否则 getHeight 会返回世界底部
        int by = Math.max(level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING,
                bx, bz), level.getSharedSpawnPos().getY()) + 1;
        entity.moveTo(bx + 0.5D, by, bz + 0.5D, 0.0F, 0.0F);
        boolean added = level.addFreshEntity(entity);
        BOSSES.add(entity);
        AbyssalCraft.LOGGER.info("[DLGPROBE] 布场 {} @{} 血量={} added={} removed={} reason={}",
                type.toShortString(), entity.blockPosition(),
                entity instanceof Mob m ? m.getMaxHealth() : -1.0F,
                added, entity.isRemoved(), entity.getRemovalReason());
    }

    @SubscribeEvent
    public static void onTick(ServerTickEvent.Post event) {
        if (!ENABLED || startedTick < 0) {
            return;
        }
        MinecraftServer server = event.getServer();
        int t = server.getTickCount() - startedTick;
        ServerLevel level = server.overworld();
        // 没有玩家在线时只有出生点强加载区块会 tick 实体，所以三只 Boss 必须一个个放、
        // 一个个杀，让死亡演出（20~800 tick）在强加载区里播完再换下一只。
        if (t < 60) {
            return;
        }
        if (phaseStart < 0) {
            beginPhase(level, t);
            return;
        }
        int el = t - phaseStart;
        if (phase >= 3) {
            // 萨克索斯/残魂不做击杀演出，直接验证各自的台词触发点
            if (!killed && el >= 40) {
                killed = true;
                Entity last = BOSSES.isEmpty() ? null : BOSSES.get(BOSSES.size() - 1);
                if (last instanceof com.shinoow.abyssalcraft.common.entity.boss.EntitySacthoth sacthoth) {
                    AbyssalCraft.LOGGER.info("[DLGPROBE] 萨克索斯 爆炸伤害 前血量={}", sacthoth.getHealth());
                    sacthoth.hurt(sacthoth.damageSources().explosion(null, null), 30.0F);
                    AbyssalCraft.LOGGER.info("[DLGPROBE] 萨克索斯 爆炸后血量={}", sacthoth.getHealth());
                    net.minecraft.world.entity.projectile.Snowball snowball =
                            new net.minecraft.world.entity.projectile.Snowball(level, sacthoth);
                    sacthoth.hurt(sacthoth.damageSources().thrown(snowball, sacthoth), 30.0F);
                    AbyssalCraft.LOGGER.info("[DLGPROBE] 萨克索斯 弹射物后血量={}", sacthoth.getHealth());
                } else if (last instanceof Mob mob) {
                    if (fake == null) {
                        AbyssalCraft.LOGGER.warn("[DLGPROBE] 假玩家为空，跳过残骸交互");
                    } else {
                        AbyssalCraft.LOGGER.info("[DLGPROBE] 残骸交互 有书={} 距离={}",
                                com.shinoow.abyssalcraft.common.util.NecronomiconHelper.has(fake),
                                mob.distanceTo(fake));
                        fake.interactOn(mob, net.minecraft.world.InteractionHand.MAIN_HAND);
                    }
                } else {
                    AbyssalCraft.LOGGER.warn("[DLGPROBE] 跳过（null 或已被移除）");
                }
            }
        } else if (!killed && el >= 40) {
            killed = true;
            Entity last = BOSSES.isEmpty() ? null : BOSSES.get(BOSSES.size() - 1);
            if (last instanceof Mob mob && mob.isAlive() && !mob.isRemoved()) {
                // Boss 会给自己设单次伤害上限，所以先把血量压到 0.5 再补一刀；
                // 阿索拉本体只认部位伤害，必须走 attackFromPart
                mob.setHealth(0.5F);
                if (mob instanceof com.shinoow.abyssalcraft.common.entity.boss.EntityDragonBoss dragon
                        && dragon.getParts().length > 0) {
                    dragon.attackFromPart(
                            (com.shinoow.abyssalcraft.common.entity.boss.DragonBossPart) dragon.getParts()[0],
                            mob.damageSources().genericKill(), 20.0F);
                } else {
                    mob.hurt(mob.damageSources().genericKill(), 20.0F);
                }
                AbyssalCraft.LOGGER.info("[DLGPROBE] 击杀 {} 存活={}", mob.getType().toShortString(), mob.isAlive());
            } else {
                AbyssalCraft.LOGGER.warn("[DLGPROBE] 跳过（null 或已被移除）");
            }
        }
        if (el >= killWait()) {
            phase++;
            killed = false;
            phaseStart = -1;
            if (phase >= 5) {
                AbyssalCraft.LOGGER.info("[DLGPROBE] 结论=CHECK_LOG 死亡演出/免疫台词/残骸咒骂 全部跑完");
                server.halt(false);
            }
        }
    }

    private static void beginPhase(ServerLevel level, int t) {
        switch (phase) {
            case 0 -> {
                purgeOldJzahar(level);
                spawnBoss(level, ACEntities.JZAHAR.get(), 4, 0);
                // 有一只"玩家"在场，第 10 句（带接收者名字的那句）才会真正发出去
                fake = net.neoforged.neoforge.common.util.FakePlayerFactory.getMinecraft(level);
                fake.moveTo(level.getSharedSpawnPos().getX() + 6.5D, level.getSharedSpawnPos().getY() + 1.0D,
                        level.getSharedSpawnPos().getZ() + 0.5D, 0.0F, 0.0F);
                AbyssalCraft.LOGGER.info("[DLGPROBE] 假玩家入世={}", level.addFreshEntity(fake));
            }
            case 1 -> spawnBoss(level, ACEntities.CHAGAROTH.get(), 4, 0);
            case 2 -> spawnBoss(level, ACEntities.DRAGON_BOSS.get(), 4, 0);
            case 3 -> spawnBoss(level, ACEntities.SACTHOTH.get(), 4, 0);
            case 4 -> {
                spawnBoss(level, ACEntities.REMNANT.get(), 4, 0);
                // 残骸的咒骂是广播给附近玩家的，所以必须有个"玩家"站在旁边才看得见
                Entity rem = BOSSES.get(BOSSES.size() - 1);
                if (fake == null) {
                    fake = net.neoforged.neoforge.common.util.FakePlayerFactory.getMinecraft(level);
                    AbyssalCraft.LOGGER.info("[DLGPROBE] 假玩家入世={}", level.addFreshEntity(fake));
                }
                fake.moveTo(rem.getX() + 1.0D, rem.getY(), rem.getZ(), 0.0F, 0.0F);
            }
            default -> { }
        }
        phaseStart = t;
    }

    /** 每只 Boss 的死亡演出长度：查扎哈尔最后一句在 800 tick，另外两只 200/140。 */
    private static int killWait() {
        return switch (phase) {
            case 0 -> 1000;
            case 1 -> 300;
            case 2 -> 260;
            default -> 100;
        };
    }
}
