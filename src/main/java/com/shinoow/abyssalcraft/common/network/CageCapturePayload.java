package com.shinoow.abyssalcraft.common.network;

import com.shinoow.abyssalcraft.AbyssalCraft;
import com.shinoow.abyssalcraft.common.item.ItemInterdimensionalCage;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * 跨维度笼的捕获请求，1:1 对照 1.12.2 的 {@code InterdimensionalCageMessage}：
 * 客户端按键时把准星实体的 id 与手持方式发上来，服务端做全部校验后才真正装进笼子
 * （客户端无权决定捕获成功与否，避免作弊）。
 */
public record CageCapturePayload(int entityId, int hand) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<CageCapturePayload> TYPE =
            new CustomPacketPayload.Type<>(
                    ResourceLocation.fromNamespaceAndPath(AbyssalCraft.MOD_ID, "cage_capture"));

    public static final StreamCodec<FriendlyByteBuf, CageCapturePayload> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.VAR_INT, CageCapturePayload::entityId,
                    ByteBufCodecs.VAR_INT, CageCapturePayload::hand,
                    CageCapturePayload::new);

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(CageCapturePayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)) {
                return;
            }
            InteractionHand hand = payload.hand() == 0 ? InteractionHand.MAIN_HAND
                    : InteractionHand.OFF_HAND;
            ItemStack stack = player.getItemInHand(hand);
            if (!(stack.getItem() instanceof ItemInterdimensionalCage)) {
                return;
            }
            Entity target = player.level().getEntity(payload.entityId());
            if (target == null) {
                return;
            }
            ItemInterdimensionalCage.tryCapture(player, stack, target);
        });
    }
}
