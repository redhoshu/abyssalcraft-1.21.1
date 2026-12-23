package com.shinoow.abyssalcraft.datagen;

import com.shinoow.abyssalcraft.AbyssalCraft;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.data.event.GatherDataEvent;

/**
 * 数据生成入口。
 * <p>
 * 迁移策略：原版 1.12.2 每个方块/物品都要手写 blockstates、models、loot_tables 三个 JSON，
 * 1.21.1 统一改用 {@code runData} 自动产出，后续每加一个方块只写一行注册代码。
 * <p>
 * 监听在 {@link AbyssalCraft} 构造里显式挂到 mod 事件总线上，
 * 避免使用 1.21.1 已标记移除的 {@code @EventBusSubscriber(bus = ...)}。
 */
public final class ACDataGenerator {

    private ACDataGenerator() {}

    public static void gatherData(GatherDataEvent event) {
        DataGenerator generator = event.getGenerator();
        PackOutput output = generator.getPackOutput();
        ExistingFileHelper helper = event.getExistingFileHelper();

        generator.addProvider(event.includeClient(), new ACBlockStateProvider(output, helper));
        generator.addProvider(event.includeClient(), new ACItemModelProvider(output, helper));
        generator.addProvider(event.includeClient(), new ACLanguageProvider(output, "en_us"));
        generator.addProvider(event.includeClient(), new ACLanguageProvider(output, "zh_cn"));

        generator.addProvider(event.includeServer(),
                new ACLootTableProvider(output, event.getLookupProvider()));
    }
}
