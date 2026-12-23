package com.shinoow.abyssalcraft.registry;

import com.mojang.serialization.Codec;
import com.shinoow.abyssalcraft.AbyssalCraft;
import com.shinoow.abyssalcraft.common.knowledge.PlayerKnowledge;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.function.Supplier;

/**
 * 玩家/实体附加数据。
 * <p>
 * 原版用 {@code Capability} 存两样核心数据：
 * <ul>
 *     <li><b>知识值（Knowledge）</b>：记录玩家解锁的死灵之书条目，需要按玩家持久化并同步到客户端；</li>
 *     <li><b>PE 能量</b>：物品/方块/玩家身上的能量缓存。</li>
 * </ul>
 * 1.21.1 统一改用 {@link AttachmentType}，需要同步的字段再加 {@code .sync(...)}。
 */
public final class ACDataAttachments {

    public static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES =
            DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, AbyssalCraft.MOD_ID);

    /** 玩家收藏的 PE 能量（原版 Capability 迁移）。 */
    public static final Supplier<AttachmentType<Double>> PE_ENERGY =
            ATTACHMENT_TYPES.register("pe_energy", () -> AttachmentType.builder(() -> 0.0D)
                    .serialize(Codec.DOUBLE)
                    .build());

    /** 是否已完成首次死灵之书领取，用于出生时发放。 */
    public static final Supplier<AttachmentType<Boolean>> NECRONOMICON_GRANTED =
            ATTACHMENT_TYPES.register("necronomicon_granted", () -> AttachmentType.builder(() -> false)
                    .serialize(Codec.BOOL)
                    .build());

    /**
     * 玩家知识数据（原版 {@code INecroDataCapability}）。
     * <p>
     * 需要持久化（Codec）+ 死亡保留（copyOnDeath）+ 自动同步到客户端（sync），
     * 这样死灵之书界面直接读本地附件，不用额外网络包。
     */
    public static final Supplier<AttachmentType<PlayerKnowledge>> KNOWLEDGE =
            ATTACHMENT_TYPES.register("knowledge", () -> AttachmentType.builder(PlayerKnowledge::new)
                    .serialize(PlayerKnowledge.CODEC)
                    .copyOnDeath()
                    .sync(PlayerKnowledge.STREAM_CODEC)
                    .build());


    private ACDataAttachments() {}

    public static void register(IEventBus modBus) {
        ATTACHMENT_TYPES.register(modBus);
    }
}
