package com.shinoow.abyssalcraft.common.util;

import com.shinoow.abyssalcraft.AbyssalCraft;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

/**
 * Boss 台词广播，逐条对照原作 {@code lib/util/SpecialTextUtil}。
 * <p>
 * 原作 {@code customGroup(world, name, text)} 就是把「说话人: 正文」以普通白色聊天消息发给该世界
 * 所有玩家；{@code customGroup(world, name, true, text)} 额外把接收者名字加粗后塞进 {@code %s}；
 * simulacra 的说话人名是斜体 {@code J'zahar (simulacra)}。这里保持同样的三种形态，不加额外颜色。
 */
public final class BossDialog {

    /** 自检开关：把每条播出去的台词同时写进服务端日志（{@code -Dabyssalcraft.dialoglog=true}）。 */
    private static final boolean LOG = Boolean.getBoolean("abyssalcraft.dialoglog");

    public static final String ASORAH = "Asorah";
    public static final String CHAGAROTH = "Cha'garoth";
    public static final String JZAHAR = "J'zahar";
    /** 原作里的斜体 {@code J'zahar (simulacra)}，用 § 样式写进名字里。 */
    public static final String SIMULACRA = "\u00a7oJ'zahar (simulacra)\u00a7r";
    public static final String YOG_SOTHOTH = "Yog Sothoth";
    public static final String OBLIVIONAIRE = "Oblivionaire";
    public static final String SACTOTH = "Sacthoth";

    private BossDialog() {}

    public static void asorah(ServerLevel level, Component text) {
        say(level, ASORAH, text);
    }

    public static void chagaroth(ServerLevel level, Component text) {
        say(level, CHAGAROTH, text);
    }

    public static void jzahar(ServerLevel level, Component text) {
        say(level, JZAHAR, text);
    }

    /** 原作 {@code JzaharGroup(world, true, text)}：正文里的 {@code %s} 会被替换成接收者名字（加粗）。 */
    public static void jzaharTargeted(ServerLevel level, String key) {
        for (ServerPlayer player : level.players()) {
            Component name = Component.literal(player.getName().getString()).withStyle(ChatFormatting.BOLD);
            sayTo(player, JZAHAR, Component.translatable(key, name));
        }
    }

    public static void simulacra(ServerLevel level, Component text) {
        say(level, SIMULACRA, text);
    }

    public static void yogSothoth(ServerLevel level, Component text) {
        say(level, YOG_SOTHOTH, text);
    }

    public static void oblivionaire(ServerLevel level, Component text) {
        say(level, OBLIVIONAIRE, text);
    }

    public static void sacthoth(ServerLevel level, Component text) {
        say(level, SACTOTH, text);
    }

    /** 以某位 Boss 的口吻广播一条消息（正文已本地化）。 */
    public static void say(ServerLevel level, String speaker, Component text) {
        if (LOG) {
            AbyssalCraft.LOGGER.info("[BOSSDLG] {}: {}", speaker, text.getString());
        }
        for (ServerPlayer player : level.players()) {
            sayTo(player, speaker, text);
        }
    }

    /** 只发给一个玩家（原作 {@code customText}，即只有触发交互的那个人看到）。 */
    public static void sayTo(ServerPlayer player, String speaker, Component text) {
        if (LOG) {
            AbyssalCraft.LOGGER.info("[BOSSDLG] {}: {}", speaker, text.getString());
        }
        player.sendSystemMessage(Component.literal(speaker + ": ").append(text.copy()));
    }
}
