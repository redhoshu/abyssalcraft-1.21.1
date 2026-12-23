package com.shinoow.abyssalcraft.common.network;

import com.shinoow.abyssalcraft.AbyssalCraft;
import com.shinoow.abyssalcraft.common.item.ItemSpiritTablet;
import net.minecraft.ChatFormatting;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * 灵魂石板的按键操作，1:1 对照 1.12.2 的 {@code SpiritTabletMessage}：
 * <ul>
 *   <li>V 键切模式（主手、副手都切，与原作一致）</li>
 *   <li>B 键打开过滤面板</li>
 *   <li>G 键清空已记录路径</li>
 *   <li>过滤面板里的两个 true/false 按钮（子类型 / NBT），对应原作 {@code UpdateModeMessage}</li>
 * </ul>
 */
public record TabletActionPayload(int action, int value) implements CustomPacketPayload {

    public static final int ACTION_CYCLE_MODE = 0;
    public static final int ACTION_OPEN_FILTER = 1;
    public static final int ACTION_CLEAR_PATH = 2;
    public static final int ACTION_TOGGLE_FILTER = 3;

    public static final CustomPacketPayload.Type<TabletActionPayload> TYPE =
            new CustomPacketPayload.Type<>(
                    ResourceLocation.fromNamespaceAndPath(AbyssalCraft.MOD_ID, "tablet_action"));

    public static final StreamCodec<FriendlyByteBuf, TabletActionPayload> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.VAR_INT, TabletActionPayload::action,
                    ByteBufCodecs.VAR_INT, TabletActionPayload::value,
                    TabletActionPayload::new);

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(TabletActionPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)) {
                return;
            }
            switch (payload.action()) {
                case ACTION_CYCLE_MODE -> cycleMode(player);
                case ACTION_OPEN_FILTER -> {
                    InteractionHand hand = tabletHand(player);
                    if (hand != null) {
                        ItemSpiritTablet.openFilter(player, hand);
                    }
                }
                case ACTION_CLEAR_PATH -> {
                    InteractionHand hand = tabletHand(player);
                    if (hand != null) {
                        ItemSpiritTablet.clearPath(player.getItemInHand(hand));
                    }
                }
                case ACTION_TOGGLE_FILTER -> toggleFilter(player, payload.value());
                default -> {
                }
            }
        });
    }

    /** 原作 V 键：主手和副手各切一次，并各自给出一行提示。 */
    private static void cycleMode(ServerPlayer player) {
        boolean changed = false;
        for (InteractionHand hand : InteractionHand.values()) {
            ItemStack stack = player.getItemInHand(hand);
            if (stack.getItem() instanceof ItemSpiritTablet) {
                ItemSpiritTablet.cycleMode(stack);
                player.displayClientMessage(Component.translatable("tooltip.staff.mode.1")
                        .append(": ")
                        .append(ItemSpiritTablet.modeDisplayName(ItemSpiritTablet.mode(stack))
                                .copy().withStyle(ChatFormatting.GOLD)), true);
                changed = true;
            }
        }
        if (changed) {
            player.containerMenu.broadcastChanges();
            player.inventoryMenu.broadcastChanges();
        }
    }

    private static void toggleFilter(ServerPlayer player, int which) {
        InteractionHand hand = tabletHand(player);
        if (hand == null) {
            return;
        }
        ItemStack stack = player.getItemInHand(hand);
        ItemSpiritTablet.toggleFilter(stack, which);
        if (player.containerMenu != null) {
            player.containerMenu.broadcastChanges();
        }
    }

    private static InteractionHand tabletHand(ServerPlayer player) {
        if (player.getMainHandItem().getItem() instanceof ItemSpiritTablet) {
            return InteractionHand.MAIN_HAND;
        }
        if (player.getOffhandItem().getItem() instanceof ItemSpiritTablet) {
            return InteractionHand.OFF_HAND;
        }
        return null;
    }
}
