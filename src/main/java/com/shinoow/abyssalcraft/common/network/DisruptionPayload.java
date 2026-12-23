package com.shinoow.abyssalcraft.common.network;

import java.util.ArrayList;
import java.util.List;

import com.shinoow.abyssalcraft.AbyssalCraft;
import com.shinoow.abyssalcraft.api.energy.DeityType;
import com.shinoow.abyssalcraft.api.energy.disruption.DisruptionEntry;
import com.shinoow.abyssalcraft.api.energy.disruption.DisruptionHandler;
import com.shinoow.abyssalcraft.api.event.ACDisruptionEvent;


import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * 服务端通知客户端“这个位置刚发生了一条扰乱”（原作 {@code DisruptionMessage}）。
 * <p>
 * 原作服务端 {@code InternalMethodHandler#sendDisruption} 是 {@code sendToDimension}，即发给该维度
 * <b>全部</b>玩家，而不是半径过滤；领域条件、取消与否都不影响发包时机。
 * <p>
 * 客户端收到后用同一个名字反查条目、收集 16 格内的本地玩家、再 post 一次
 * {@link ACDisruptionEvent}（原作客户端 {@code process} 就是这样）。原作客户端随后会直接调用
 * {@code disruption.disrupt(world, pos, players)}，但它自己的每条扰乱内部都先判
 * {@code if(!world.isRemote)}，所以在客户端等于空转；本仓 {@code disrupt} 的签名是
 * {@code ServerLevel}，客户端无从执行，因此这里只 post 事件——语义与原作一致。
 */
public record DisruptionPayload(String deity, String name, BlockPos pos) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<DisruptionPayload> TYPE =
            new CustomPacketPayload.Type<>(
                    ResourceLocation.fromNamespaceAndPath(AbyssalCraft.MOD_ID, "disruption"));

    public static final StreamCodec<FriendlyByteBuf, DisruptionPayload> STREAM_CODEC = StreamCodec.of(
            (buf, payload) -> {
                buf.writeUtf(payload.deity);
                buf.writeUtf(payload.name);
                buf.writeBlockPos(payload.pos);
            },
            buf -> new DisruptionPayload(buf.readUtf(), buf.readUtf(), buf.readBlockPos()));

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(DisruptionPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            // 用 context.player() 的 level，避免在专用服务器上因引用 Minecraft/ClientLevel 而崩（dist 校验）。
            Level level = context.player().level();
            if (level == null) {
                return;
            }
            DisruptionEntry disruption = DisruptionHandler.instance().disruptionFromName(payload.name());
            if (disruption == null) {
                return;
            }
            List<Player> players = new ArrayList<>(
                    level.getEntitiesOfClass(Player.class, new AABB(payload.pos()).inflate(16.0D)));
            DeityType deity = payload.deity().isEmpty() ? null : DeityType.valueOf(payload.deity());
            net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(
                    new ACDisruptionEvent(deity, level, payload.pos(), players, disruption));
        });
    }
}
