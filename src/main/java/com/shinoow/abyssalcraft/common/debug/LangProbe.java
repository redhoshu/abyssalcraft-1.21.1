package com.shinoow.abyssalcraft.common.debug;

import com.shinoow.abyssalcraft.AbyssalCraft;
import java.util.LinkedHashSet;
import java.util.Set;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.locale.Language;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

/**
 * 语言键覆盖核对（{@code -Plangprobe=true}）。
 *
 * <p>把每个自定义物品 / 方块 / 实体 / 状态效果的真实 descriptionId 拿去问 {@link Language}，
 * 缺键的在游戏里会直接显示成 {@code item.abyssalcraft.xxx} 这种原文，属于玩家一眼能看见的偏差。</p>
 */
@EventBusSubscriber(modid = AbyssalCraft.MOD_ID, value = net.neoforged.api.distmarker.Dist.DEDICATED_SERVER)
public final class LangProbe {

    private static final boolean ENABLED = Boolean.getBoolean("abyssalcraft.langprobe");
    private static boolean done;

    private LangProbe() {}

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        if (!ENABLED || done) {
            return;
        }
        done = true;
        Language lang = Language.getInstance();
        int checked = 0;
        int missing = 0;
        Set<String> missList = new LinkedHashSet<>();

        for (Item item : BuiltInRegistries.ITEM) {
            ResourceLocation key = BuiltInRegistries.ITEM.getKey(item);
            if (!AbyssalCraft.MOD_ID.equals(key.getNamespace())) {
                continue;
            }
            String id = new ItemStack(item).getDescriptionId();
            checked++;
            if (!lang.has(id)) {
                missing++;
                missList.add(id);
            }
            if (item instanceof BlockItem blockItem) {
                String blockId = blockItem.getBlock().getDescriptionId();
                checked++;
                if (!lang.has(blockId)) {
                    missing++;
                    missList.add(blockId);
                }
            }
        }

        for (Block block : BuiltInRegistries.BLOCK) {
            ResourceLocation key = BuiltInRegistries.BLOCK.getKey(block);
            if (!AbyssalCraft.MOD_ID.equals(key.getNamespace())) {
                continue;
            }
            if (block.asItem() != net.minecraft.world.item.Items.AIR) {
                continue; // 有物品形态的方块已经在上面的 BlockItem 分支里查过
            }
            String id = block.getDescriptionId();
            checked++;
            if (!lang.has(id)) {
                missing++;
                missList.add(id);
            }
        }

        for (EntityType<?> type : BuiltInRegistries.ENTITY_TYPE) {
            ResourceLocation key = BuiltInRegistries.ENTITY_TYPE.getKey(type);
            if (!AbyssalCraft.MOD_ID.equals(key.getNamespace())) {
                continue;
            }
            String id = net.minecraft.Util.makeDescriptionId("entity", key);
            checked++;
            if (!lang.has(id)) {
                missing++;
                missList.add(id);
            }
        }

        for (MobEffect effect : BuiltInRegistries.MOB_EFFECT) {
            ResourceLocation key = BuiltInRegistries.MOB_EFFECT.getKey(effect);
            if (!AbyssalCraft.MOD_ID.equals(key.getNamespace())) {
                continue;
            }
            String id = net.minecraft.Util.makeDescriptionId("effect", key);
            checked++;
            if (!lang.has(id)) {
                missing++;
                missList.add(id);
            }
        }

        AbyssalCraft.LOGGER.info("[LANG] ===== 语言键 checked={} missing={} =====", checked, missing);
        if (!missList.isEmpty()) {
            for (String s : missList) {
                AbyssalCraft.LOGGER.warn("[LANG] 缺键 {}", s);
            }
        }
    }
}
