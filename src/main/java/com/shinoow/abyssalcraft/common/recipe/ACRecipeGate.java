package com.shinoow.abyssalcraft.common.recipe;

import java.util.ArrayList;
import java.util.List;

import com.shinoow.abyssalcraft.AbyssalCraft;
import com.shinoow.abyssalcraft.config.ACConfig;

import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.TagsUpdatedEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

/**
 * 熔炼配方总开关（原作 {@code smeltingRecipes}）。
 *
 * <p>原作在 {@code AbyssalCrafting#addItemSmelting} 里用 {@code if(ACConfig.smeltingRecipes)}
 * 决定要不要注册"护甲回炉"那 5 组配方（皮革/深渊石/珊瑚ium/恐惧ium/埃塔修斯）。
 * 1.21 的配方是数据驱动、读不到配置，所以这里在配方加载完成后按配置把
 * {@code abyssalcraft:armor_smelting/*} 从 {@link RecipeManager} 里剔掉。</p>
 */
@EventBusSubscriber(modid = AbyssalCraft.MOD_ID, value = Dist.DEDICATED_SERVER)
public final class ACRecipeGate {

    /** 受配置控制的配方 id 前缀。 */
    public static final String GATED_PREFIX = "abyssalcraft:armor_smelting/";

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        apply(event.getServer());
    }

    /** `/reload` 会重建 RecipeManager，这里补一次过滤。 */
    @SubscribeEvent
    public static void onTagsUpdated(TagsUpdatedEvent event) {
        apply(ServerLifecycleHooks.getCurrentServer());
    }

    private static void apply(MinecraftServer server) {
        if (server == null) {
            return;
        }
        int removed = filter(server.getRecipeManager(), ACConfig.smeltingRecipes());
        if (removed > 0) {
            AbyssalCraft.LOGGER.info("[RECIPE] smelting_recipes=false，已移除 {} 条护甲熔炼配方", removed);
        }
    }

    /**
     * 按开关过滤配方。
     *
     * @return 实际移除的配方条数
     */
    public static int filter(RecipeManager manager, boolean smeltingEnabled) {
        if (smeltingEnabled) {
            return 0;
        }
        List<RecipeHolder<?>> all = new ArrayList<>(manager.getRecipes());
        List<RecipeHolder<?>> kept = new ArrayList<>(all.size());
        int removed = 0;
        for (RecipeHolder<?> holder : all) {
            if (holder.id().toString().startsWith(GATED_PREFIX)) {
                removed++;
            } else {
                kept.add(holder);
            }
        }
        if (removed > 0) {
            manager.replaceRecipes(kept);
        }
        return removed;
    }

    private ACRecipeGate() {}
}
