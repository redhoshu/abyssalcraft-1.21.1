package com.shinoow.abyssalcraft.client.debug;

import com.shinoow.abyssalcraft.AbyssalCraft;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * 开发期实体实机图库：进世界后依次用 {@code /summon} 把每个实体摆到玩家视线前方，
 * 停几帧自动截图，再 {@code /kill} 收掉，最后退出游戏。
 * <p>
 * 走服务端生成 + 世界渲染，和玩家实际看到的一致，能真实暴露「白模 / 贴图乱码 / 缺贴图」。
 * 截图在 {@code run/screenshots/}，日志里 {@code #n 名字} 与 {@code gallery_n -> 文件名} 对应。
 */
@EventBusSubscriber(modid = AbyssalCraft.MOD_ID, value = Dist.CLIENT)
public final class GalleryProbe {

    private static final boolean ENABLED = Boolean.getBoolean("abyssalcraft.gallery");
    private static final int HOLD_TICKS = 26;

    private static final List<String> PATHS = new ArrayList<>();
    private static int ticks = -1;
    private static int index;
    private static int hold;
    private static boolean spawned;
    private static boolean prepared;
    private static boolean finished;

    private GalleryProbe() {}

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        if (!ENABLED) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null || mc.player.connection == null) {
            return;
        }
        if (!prepared) {
            prepare(mc);
        }
        if (finished) {
            return;
        }
        ticks++;
        if (ticks < 40) {
            return;
        }

        if (index >= PATHS.size()) {
            finished = true;
            mc.options.hideGui = false;
            AbyssalCraft.LOGGER.info("[GALLERY] done, {} entities captured", PATHS.size());
            mc.stop();
            return;
        }

        String path = PATHS.get(index);

        if (!spawned) {
            if (!mc.player.isCreative()) {
                mc.player.connection.sendCommand("gamemode creative");
            }
            mc.player.connection.sendCommand("kill @e[type=" + path + "]");
            String cmd = summonCommand(mc, path);
            AbyssalCraft.LOGGER.info("[GALLERY] #{} {}", index, cmd);
            mc.player.connection.sendCommand(cmd);
            // 白天生成的亡灵会着火，火光会盖住模型，先给火焰抗性保证截到干净本体
            mc.player.connection.sendCommand("effect give @e[type=" + path + ",limit=1] fire_resistance 120 0 true");
            spawned = true;
            hold = 0;
            return;
        }

        if (++hold >= HOLD_TICKS) {
            int idx = index;
            Screenshot.grab(mc.gameDirectory, mc.getMainRenderTarget(),
                    msg -> AbyssalCraft.LOGGER.info("[GALLERY] gallery_{} -> {}", idx, msg.getString()));
            mc.player.connection.sendCommand("kill @e[type=" + path + "]");
            spawned = false;
            index++;
        }
    }

    private static String summonCommand(Minecraft mc, String path) {
        Vec3 eye = mc.player.getEyePosition();
        Vec3 look = mc.player.getLookAngle();
        // 体型大概值：按类别给个保守距离，避免大怪糊满屏、小怪看不见
        double dist = 4.0D;
        if (path.contains("dragon_boss")) {
            dist = 30.0D;
        } else if (path.contains("dragon")) {
            dist = 10.0D;
        } else if (path.contains("jzahar") || path.contains("chagaroth")) {
            dist = 14.0D;
        } else if (path.contains("goliath") || path.contains("sacthoth") || path.contains("shoggoth")
                || path.contains("gatekeeper") || path.contains("beast") || path.contains("dreadbeast")) {
            dist = 7.0D;
        }
        Vec3 at = eye.add(look.scale(dist));
        // 龙类给侧身角度，正面视角看不出脖子/尾巴比例
        float yaw = mc.player.getYRot() + (path.contains("dragon") ? 90.0F : 180.0F);
        return String.format(Locale.ROOT,
                "summon %s %.2f %.2f %.2f {NoAI:1b,NoGravity:1b,Silent:1b,Invulnerable:1b,"
                        + "PersistenceRequired:1b,Rotation:[%.1ff,0f]}",
                path, at.x, at.y, at.z, yaw);
    }

    private static void prepare(Minecraft mc) {
        prepared = true;
        mc.options.hideGui = true;
        // 白天 + 晴天：夜间低光会让截图观感失真（原版僵尸同样发白），必须先统一光照条件
        mc.player.connection.sendCommand("gamerule doDaylightCycle false");
        mc.player.connection.sendCommand("gamerule doWeatherCycle false");
        mc.player.connection.sendCommand("gamerule fallDamage false");
        mc.player.connection.sendCommand("gamerule doMobSpawning false");
        mc.player.connection.sendCommand("time set 18000");
        mc.player.connection.sendCommand("weather clear");
        // 亡灵白天会着火，火光把模型糊成橙白一片；改午夜 + 夜视，既不着火又能看清贴图
        mc.player.connection.sendCommand("effect give @s night_vision 9999 1 true");
        mc.player.connection.sendCommand("kill @e[type=!player]");
        // 抬到高空再拍：地面上的残留方块/水/地形会挡住大体型生物，纯天空背景最干净
        mc.player.connection.sendCommand("tp @s ~ 150 ~");
        String filter = System.getProperty("abyssalcraft.gallery.filter", "");
        for (EntityType<?> type : BuiltInRegistries.ENTITY_TYPE) {
            ResourceLocation key = BuiltInRegistries.ENTITY_TYPE.getKey(type);
            if (!AbyssalCraft.MOD_ID.equals(key.getNamespace())) {
                continue;
            }
            if (!filter.isEmpty() && !key.getPath().contains(filter)) {
                continue;
            }
            PATHS.add(key.toString());
        }
        if (filter.isEmpty()) {
            PATHS.add(0, "minecraft:zombie");
        }
        AbyssalCraft.LOGGER.info("[GALLERY] {} entity types queued", PATHS.size());
        for (int i = 0; i < PATHS.size(); i++) {
            ResourceLocation id = ResourceLocation.parse(PATHS.get(i));
            EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.get(id);
            var entity = type == null ? null : type.create(mc.level);
            String tex = "n/a";
            String exists = "n/a";
            if (entity != null) {
                var renderer = mc.getEntityRenderDispatcher().getRenderer(entity);
                if (renderer != null) {
                    ResourceLocation rl = renderer.getTextureLocation(entity);
                    tex = String.valueOf(rl);
                    if (rl != null) {
                        // getTextureLocation 已经返回带 textures/ 前缀的完整路径，直接查即可
                        ResourceLocation file = rl.getPath().endsWith(".png") ? rl
                                : ResourceLocation.fromNamespaceAndPath(rl.getNamespace(), rl.getPath() + ".png");
                        boolean has = mc.getResourceManager().getResource(file).isPresent();
                        String kind;
                        try {
                            kind = mc.getTextureManager().getTexture(rl).getClass().getSimpleName();
                        } catch (Exception e) {
                            kind = "ERR:" + e.getClass().getSimpleName();
                        }
                        exists = (has ? "OK" : "MISSING") + "/" + kind;
                    }
                }
            }
            AbyssalCraft.LOGGER.info("[GALLERY] #{} {} tex={} {}", i, id, tex, exists);
        }
    }
}
