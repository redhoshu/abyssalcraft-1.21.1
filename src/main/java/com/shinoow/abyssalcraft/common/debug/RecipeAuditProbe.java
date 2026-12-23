package com.shinoow.abyssalcraft.common.debug;

import java.util.Map;
import java.util.TreeMap;

import com.shinoow.abyssalcraft.AbyssalCraft;

import net.minecraft.world.item.crafting.RecipeHolder;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

/**
 * 全量配方加载率自检（{@code -Precipeaudit=true}）：打印本命名空间真正加载成功的配方总数，
 * 并按子目录分组给出条数，配合日志里 "Parsing error loading recipe" 为 0 判定"文件全量进入注册表"。
 * 专治"引用了不存在的物品 id 导致配方被静默丢弃"。
 */
@EventBusSubscriber(modid = AbyssalCraft.MOD_ID, value = Dist.DEDICATED_SERVER)
public final class RecipeAuditProbe {

    private static final boolean ENABLED = Boolean.getBoolean("abyssalcraft.recipeaudit");

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        if (!ENABLED) {
            return;
        }
        Map<String, Integer> byFolder = new TreeMap<>();
        int total = 0;
        for (RecipeHolder<?> holder : event.getServer().getRecipeManager().getRecipes()) {
            String id = holder.id().toString();
            if (!id.startsWith("abyssalcraft:")) {
                continue;
            }
            total++;
            String path = id.substring("abyssalcraft:".length());
            int slash = path.indexOf('/');
            String folder = slash < 0 ? "(root)" : path.substring(0, slash);
            byFolder.merge(folder, 1, Integer::sum);
        }
        log("[COUNT] total=" + total);
        byFolder.forEach((folder, n) -> log("[COUNT] " + folder + "=" + n));
        event.getServer().halt(false);
    }

    private static void log(String msg) {
        AbyssalCraft.LOGGER.info("[RECIPEAUDIT] {}", msg);
    }

    private RecipeAuditProbe() {}
}
