package com.shinoow.abyssalcraft.common.spell;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.shinoow.abyssalcraft.common.energy.ItemPE;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

/** {@code /ac spell list} 与 {@code /ac spell cast <id>}：法术调试与释放入口。 */
public final class SpellCommand {

    private SpellCommand() {}

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("ac").then(Commands.literal("spell")
                .then(Commands.literal("list").executes(ctx -> {
                    for (SpellKind kind : SpellKind.values()) {
                        ctx.getSource().sendSuccess(() -> Component.literal(
                                kind.id() + "  (" + kind.peCost() + " PE, " + kind.target() + ")"), false);
                    }
                    return SpellKind.values().length;
                }))
                .then(Commands.literal("cast")
                        .then(Commands.argument("id", StringArgumentType.word())
                                .suggests((ctx, builder) -> SharedSuggestionProvider.suggest(
                                        java.util.Arrays.stream(SpellKind.values()).map(SpellKind::id).toList(), builder))
                                .executes(ctx -> {
                                    ServerPlayer player = ctx.getSource().getPlayerOrException();
                                    String id = StringArgumentType.getString(ctx, "id");
                                    for (SpellKind kind : SpellKind.values()) {
                                        if (kind.id().equals(id)) {
                                            return cast(player, kind);
                                        }
                                    }
                                    ctx.getSource().sendFailure(Component.literal("未知法术: " + id));
                                    return 0;
                                })))
                // 调试/测试用：直接把刻好指定法术的卷轴塞进主手（原作没有这条命令）
                .then(Commands.literal("scroll")
                        .then(Commands.argument("id", StringArgumentType.word())
                                .suggests((ctx, builder) -> SharedSuggestionProvider.suggest(
                                        java.util.Arrays.stream(SpellKind.values()).map(SpellKind::id).toList(), builder))
                                .executes(ctx -> {
                                    ServerPlayer player = ctx.getSource().getPlayerOrException();
                                    String id = StringArgumentType.getString(ctx, "id");
                                    for (SpellKind kind : SpellKind.values()) {
                                        if (kind.id().equals(id)) {
                                            net.minecraft.world.item.ItemStack scroll = com.shinoow.abyssalcraft.common.item.ItemScroll
                                                    .inscribe(new net.minecraft.world.item.ItemStack(
                                                            com.shinoow.abyssalcraft.registry.ACItems.ANTIMATTER_SCROLL.get()), kind);
                                            player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, scroll);
                                            ctx.getSource().sendSuccess(() -> Component.literal("已发放卷轴: " + id), false);
                                            return 1;
                                        }
                                    }
                                    ctx.getSource().sendFailure(Component.literal("未知法术: " + id));
                                    return 0;
                                })))));
    }

    private static int cast(ServerPlayer player, SpellKind kind) {
        ItemStack held = player.getMainHandItem();
        int stored = (int) ItemPE.get(held);
        if (stored < kind.peCost() && !player.isCreative()) {
            player.displayClientMessage(Component.literal("PE 不足：需要 " + kind.peCost() + "，当前 " + stored), true);
            return 0;
        }
        if (!kind.cast(player)) {
            player.displayClientMessage(Component.literal("没有合适的目标"), true);
            return 0;
        }
        if (!player.isCreative() && stored > 0) {
            ItemPE.drain(held, kind.peCost());
        }
        player.displayClientMessage(Component.literal("施放 " + kind.id()), true);
        return 1;
    }
}
