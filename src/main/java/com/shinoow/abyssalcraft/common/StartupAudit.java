package com.shinoow.abyssalcraft.common;

import com.shinoow.abyssalcraft.AbyssalCraft;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.minecraft.server.MinecraftServer;

/**
 * 启动自检：把「注册了但没有资产」的东西和「数据包到底进没进」一次性打进日志。
 * <p>
 * 前者对应创造栏里的黑紫块（缺模型/缺 blockstate），后者对应「物品全都没功能」（配方、掉落全丢）。
 */
@EventBusSubscriber(modid = AbyssalCraft.MOD_ID)
public final class StartupAudit {

    private StartupAudit() {}

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        MinecraftServer server = event.getServer();

        int recipes = 0;
        for (var holder : server.getRecipeManager().getRecipes()) {
            if (holder.id().getNamespace().equals(AbyssalCraft.MOD_ID)) {
                recipes++;
            }
        }
        int lootTables = server.reloadableRegistries().getKeys(net.minecraft.core.registries.Registries.LOOT_TABLE).stream()
                .filter(id -> id.getNamespace().equals(AbyssalCraft.MOD_ID)).toList().size();
        AbyssalCraft.LOGGER.info("数据包自检：本模组配方 {} 条，掉落表 {} 张", recipes, lootTables);
        if (recipes == 0) {
            AbyssalCraft.LOGGER.error("数据包自检失败：一条本模组配方都没加载，检查 pack.mcmeta 的 pack_format/supported_formats");
        }

        List<String> missingModels = new ArrayList<>();
        int items = 0;
        for (var item : BuiltInRegistries.ITEM) {
            ResourceLocation key = BuiltInRegistries.ITEM.getKey(item);
            if (!key.getNamespace().equals(AbyssalCraft.MOD_ID)) {
                continue;
            }
            items++;
            if (AbyssalCraft.class.getResource("/assets/%s/models/item/%s.json".formatted(key.getNamespace(), key.getPath())) == null) {
                missingModels.add(key.getPath());
            }
        }
        List<String> missingStates = new ArrayList<>();
        int blocks = 0;
        for (var block : BuiltInRegistries.BLOCK) {
            ResourceLocation key = BuiltInRegistries.BLOCK.getKey(block);
            if (!key.getNamespace().equals(AbyssalCraft.MOD_ID)) {
                continue;
            }
            blocks++;
            if (AbyssalCraft.class.getResource("/assets/%s/blockstates/%s.json".formatted(key.getNamespace(), key.getPath())) == null) {
                missingStates.add(key.getPath());
            }
        }
        AbyssalCraft.LOGGER.info("资产自检：物品 {} 个，缺模型 {}；方块 {} 个，缺 blockstate {}",
                items, missingModels.size(), blocks, missingStates.size());
        if (!missingModels.isEmpty()) {
            AbyssalCraft.LOGGER.warn("缺模型：{}", String.join(", ", missingModels));
        }
        if (!missingStates.isEmpty()) {
            AbyssalCraft.LOGGER.warn("缺 blockstate：{}", String.join(", ", missingStates));
        }
    }
}
