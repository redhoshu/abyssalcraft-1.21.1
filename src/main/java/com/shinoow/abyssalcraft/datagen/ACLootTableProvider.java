package com.shinoow.abyssalcraft.datagen;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;

import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

/**
 * 战利品表生成入口。
 */
public final class ACLootTableProvider extends LootTableProvider {

    public ACLootTableProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, Set.of(), List.of(
                new SubProviderEntry(ACBlockLoot::new, LootContextParamSets.BLOCK)
        ), registries);
    }
}
