package com.shinoow.abyssalcraft.common.knowledge;

import com.shinoow.abyssalcraft.api.knowledge.UnlockType;
import com.shinoow.abyssalcraft.registry.ACDataAttachments;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * 知识触发事件：把游戏里发生的事翻译成 {@link UnlockType} 触发器。
 * <p>
 * 原作这些钩子是散落在各处 {@code EventHandler} 里的 {@code triggerXxxUnlock} 调用，
 * 这里集中到一处，便于后续按模块继续挂（读页、听低语、拿到神器等）。
 */
public final class KnowledgeEvents {

    private KnowledgeEvents() {}

    /** 每 20 tick 检查维度与群系，变化时写触发器并同步。 */
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        PlayerKnowledge knowledge = player.getData(ACDataAttachments.KNOWLEDGE);
        // 原作 KnowledgeEventHandler：每 tick 推进 syncTimer，攒够 knowledgeSyncDelay 才发包
        knowledge.tickSync(player);
        if (player.tickCount % 20 != 0) {
            return;
        }
        boolean dirty = knowledge.trigger(UnlockType.DIMENSION, player.level().dimension().location().toString());
        String biome = player.level().getBiome(player.blockPosition()).unwrapKey()
                .map(key -> key.location().toString()).orElse("");
        dirty |= knowledge.trigger(UnlockType.BIOME, biome);
        if (dirty) {
            knowledge.sync(player);
        }
    }

    /** 击杀实体后记录实体类型，用于「遭遇过 X」类条目。 */
    public static void onLivingDeath(LivingDeathEvent event) {
        if (!(event.getSource().getEntity() instanceof ServerPlayer player)) {
            return;
        }
        String entityId = BuiltInRegistries.ENTITY_TYPE.getKey(event.getEntity().getType()).toString();
        PlayerKnowledge knowledge = player.getData(ACDataAttachments.KNOWLEDGE);
        if (knowledge.trigger(UnlockType.ENTITY, entityId)) {
            knowledge.sync(player);
        }
    }
}
