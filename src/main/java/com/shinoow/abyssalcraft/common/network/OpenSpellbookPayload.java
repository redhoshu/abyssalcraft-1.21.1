package com.shinoow.abyssalcraft.common.network;

import com.shinoow.abyssalcraft.AbyssalCraft;
import com.shinoow.abyssalcraft.common.item.NecronomiconItem;
import com.shinoow.abyssalcraft.common.menu.SpellbookMenu;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * 客户端在死灵之书里点「创建法术」→ 服务端打开刻录台。
 * <p>
 * 1:1 对照 1.12.2 的 {@code OpenSpellbookMessage}：原作也是客户端发一个空包，
 * 服务端 {@code GuiHandler} 用主手/副手那本死灵之书构造 {@code ContainerSpellbook}。
 */
public record OpenSpellbookPayload() implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<OpenSpellbookPayload> TYPE =
            new CustomPacketPayload.Type<>(
                    ResourceLocation.fromNamespaceAndPath(AbyssalCraft.MOD_ID, "open_spellbook"));

    public static final StreamCodec<FriendlyByteBuf, OpenSpellbookPayload> STREAM_CODEC =
            StreamCodec.unit(new OpenSpellbookPayload());

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(OpenSpellbookPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)) {
                return;
            }
            InteractionHand hand = player.getMainHandItem().getItem() instanceof NecronomiconItem
                    ? InteractionHand.MAIN_HAND
                    : player.getOffhandItem().getItem() instanceof NecronomiconItem
                    ? InteractionHand.OFF_HAND : null;
            if (hand == null) {
                return;
            }
            ItemStack book = player.getItemInHand(hand);
            InteractionHand opened = hand;
            player.openMenu(new SimpleMenuProvider(
                    (id, inventory, p) -> new SpellbookMenu(id, inventory, book, opened),
                    Component.translatable("gui.abyssalcraft.spellbook.title")),
                    buf -> buf.writeEnum(opened));
        });
    }
}
