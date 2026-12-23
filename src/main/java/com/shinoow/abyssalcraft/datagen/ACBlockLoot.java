package com.shinoow.abyssalcraft.datagen;

import com.shinoow.abyssalcraft.AbyssalCraft;
import com.shinoow.abyssalcraft.registry.ACBlocks;
import com.shinoow.abyssalcraft.registry.ACItems;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.ApplyBonusCount;
import net.minecraft.world.level.storage.loot.functions.ApplyExplosionDecay;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;

import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;

import java.util.Set;

/**
 * 方块战利品表，逐条对齐 1.12.2 里那些覆写了 {@code getItemDropped} / {@code quantityDropped} /
 * {@code getDrops} 的方块类。默认仍是自掉落，只有原作有特殊规则的方块才单独写。
 *
 * <p>对应关系（原作类 → 规则）：
 * <ul>
 *   <li>{@code BlockACOre}：矿石掉矿产物（珊瑚宝石/珍珠/硝石/钻石），带产量区间与时运加成；其余矿石自掉落。</li>
 *   <li>{@code BlockACStone}：深石/深渊石/恐惧石/极乐石/珊瑚石掉各自的圆石，其它（埃萨修姆、奥莫索尔石、独石）自掉落。</li>
 *   <li>{@code BlockACLeaves}：只掉树苗（原作的 getDrops 把木棍去掉了），剪刀/精准采集掉树叶本体。</li>
 *   <li>{@code BlockCalcifiedStone}：钙化晶体 / 钙化晶体碎片各半，数量 1~3。</li>
 *   <li>{@code BlockEnergyCollector/Container/Relay/Depositioner} 及其四维度变体、{@code BlockSacrificialAltar} 及变体、
 *       {@code BlockRendingPedestal}、{@code BlockIdolOfFading}、{@code BlockTombstone}、{@code BlockSingleMobSpawner}、
 *       {@code BlockShoggothBiomass}：破坏后什么都不掉（原作 getDrops 直接返回空表 / getItemDropped 返回 AIR）。</li>
 *   <li>{@code BlockRitualAltar/BlockRitualPedestal}：掉各自材料对应的圆石（石祭坛→圆石，埃萨修姆→埃萨修姆砖）。</li>
 *   <li>{@code BlockPortalAnchor→独石、BlockUnchainedPortalAnchor→奥莫索尔石、BlockSealingLock→浮雕极乐石砖、
 *       BlockUnlockedSealingLock→浮雕恐惧石砖、BlockDreadGrass→恐惧土、BlockFusedAbyssalSand→深渊沙、
 *       BlockMultiblock→独石}。</li>
 * </ul>
 */
public final class ACBlockLoot extends BlockLootSubProvider {

    protected ACBlockLoot(HolderLookup.Provider registries) {
        super(Set.of(), FeatureFlags.REGISTRY.allFlags(), registries);
    }

    private static Item item(String id) {
        return BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath(AbyssalCraft.MOD_ID, id));
    }

    /** 矿石：产量区间 + 时运（对应原作 quantityDropped + quantityDroppedWithBonus），精准采集掉矿石本体。 */
    private LootTable.Builder oreDrop(Block block, Item drop, int min, int max) {
        Holder<net.minecraft.world.item.enchantment.Enchantment> fortune = this.registries
                .lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.FORTUNE);
        return createSilkTouchDispatchTable(block, applyExplosionDecay(block,
                LootItem.lootTableItem(drop)
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(min, max)))
                        .apply(ApplyBonusCount.addOreBonusCount(fortune))));
    }

    /** 树叶：原作只掉树苗（5% 基础概率，时运只加数量，不带木棍、不带苹果）。 */
    private LootTable.Builder saplingOnlyDrops(Block leaves, Block sapling) {
        Holder<net.minecraft.world.item.enchantment.Enchantment> fortune = this.registries
                .lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.FORTUNE);
        return createSilkTouchOrShearsDispatchTable(leaves, applyExplosionDecay(leaves,
                LootItem.lootTableItem(sapling)
                        .apply(ApplyBonusCount.addUniformBonusCount(fortune))
                        .when(LootItemRandomChanceCondition
                                .randomChance(0.05F))));
    }

    @Override
    protected void generate() {
        for (Holder<Block> holder : ACBlocks.BLOCKS.getEntries()) {
            Block block = holder.value();
            if (block.getLootTable() == BuiltInLootTables.EMPTY) {
                continue; // 流体方块
            }
            LootTable.Builder custom = special(block);
            if (custom != null) {
                add(block, custom);
                continue;
            }
            if (block instanceof SlabBlock slab) {
                add(slab, createSlabItemTable(slab)); // 双层拆成单层时掉两个
                continue;
            }
            if (block instanceof net.minecraft.world.level.block.DoorBlock door) {
                add(door, createDoorTable(door)); // 上半扇不掉（原作 getItemDropped 对上半个返回 AIR）
                continue;
            }
            dropSelf(block);
        }
    }

    /** 原作有特殊掉落的方块；返回 null 表示走默认自掉落。 */
    private LootTable.Builder special(Block block) {
        // ---- 矿石（BlockACOre）----
        if (block == ACBlocks.CORALIUM_INFUSED_STONE.get()) return oreDrop(block, ACItems.CORALIUM_PEARL.get(), 1, 1);
        if (block == ACBlocks.CORALIUM_ORE.get()) return oreDrop(block, ACItems.CORALIUM_GEM.get(), 1, 3);
        if (block == ACBlocks.ABYSSAL_CORALIUM_ORE.get()) return oreDrop(block, ACItems.CORALIUM_GEM.get(), 1, 3);
        if (block == ACBlocks.NITRE_ORE.get()) return oreDrop(block, ACItems.NITRE.get(), 1, 3);
        if (block == ACBlocks.ABYSSAL_NITRE_ORE.get()) return oreDrop(block, ACItems.NITRE.get(), 1, 3);
        if (block == ACBlocks.PEARLESCENT_CORALIUM_ORE.get()) return oreDrop(block, ACItems.CORALIUM_PEARL.get(), 1, 2);
        if (block == ACBlocks.ABYSSAL_DIAMOND_ORE.get()) return oreDrop(block, Items.DIAMOND, 1, 1);

        // ---- 石头类型（BlockACStone 的 TYPE.getDrop()）----
        if (block == ACBlocks.DARKSTONE.get()) return createSingleItemTableWithSilkTouch(block, ACBlocks.DARKSTONE_COBBLESTONE.get());
        if (block == ACBlocks.ABYSSAL_STONE.get()) return createSingleItemTableWithSilkTouch(block, ACBlocks.ABYSSAL_COBBLESTONE.get());
        if (block == ACBlocks.DREADSTONE.get()) return createSingleItemTableWithSilkTouch(block, ACBlocks.DREADSTONE_COBBLESTONE.get());
        if (block == ACBlocks.ELYSIAN_STONE.get()) return createSingleItemTableWithSilkTouch(block, ACBlocks.ELYSIAN_COBBLESTONE.get());
        if (block == ACBlocks.CORALIUM_STONE.get()) return createSingleItemTableWithSilkTouch(block, ACBlocks.CORALIUM_COBBLESTONE.get());

        // ---- 树叶（BlockACLeaves）----
        if (block == ACBlocks.DARKLANDS_OAK_LEAVES.get()) return saplingOnlyDrops(block, ACBlocks.DARKLANDS_OAK_SAPLING.get());
        if (block == ACBlocks.DREADWOOD_LEAVES.get()) return saplingOnlyDrops(block, ACBlocks.DREADWOOD_SAPLING.get());

        // ---- 钙化石（BlockCalcifiedStone）：钙晶体 / 钙晶体碎片各半，数量 1~3，无时运加成 ----
        if (block == ACBlocks.CALCIFIED_STONE.get()) {
            return LootTable.lootTable()
                    .withPool(LootPool.lootPool().setRolls(ConstantValue.exactly(1))
                            .when(hasSilkTouch())
                            .add(LootItem.lootTableItem(block)))
                    .withPool(LootPool.lootPool().setRolls(ConstantValue.exactly(1))
                            .when(doesNotHaveSilkTouch())
                            .add(LootItem.lootTableItem(item("calcium_crystal"))
                                    .apply(SetItemCountFunction.setCount(UniformGenerator.between(1, 3)))
                                    .apply(ApplyExplosionDecay.explosionDecay())
                                    .setWeight(1))
                            .add(LootItem.lootTableItem(item("calcium_crystal_shard"))
                                    .apply(SetItemCountFunction.setCount(UniformGenerator.between(1, 3)))
                                    .apply(ApplyExplosionDecay.explosionDecay())
                                    .setWeight(1)));
        }

        // ---- 单物品替换（精准采集掉本体）----
        if (block == ACBlocks.DREADLANDS_GRASS.get()) return createSingleItemTableWithSilkTouch(block, ACBlocks.DREADLANDS_DIRT.get());
        if (block == ACBlocks.FUSED_ABYSSAL_SAND.get()) return createSingleItemTableWithSilkTouch(block, ACBlocks.ABYSSAL_SAND.get());
        if (block == ACBlocks.PORTAL_ANCHOR.get()) return createSingleItemTableWithSilkTouch(block, ACBlocks.MONOLITHSTONE.get());
        if (block == ACBlocks.UNCHAINED_PORTAL_ANCHOR.get()) return createSingleItemTableWithSilkTouch(block, ACBlocks.OMOTHOL_STONE.get());
        if (block == ACBlocks.SEALING_LOCK.get()) return createSingleItemTableWithSilkTouch(block, ACBlocks.CHISELED_ELYSIAN_STONE_BRICK.get());
        if (block == ACBlocks.UNLOCKED_SEALING_LOCK.get()) return createSingleItemTableWithSilkTouch(block, ACBlocks.CHISELED_DREADSTONE_BRICK.get());
        if (block == ACBlocks.MULTI_BLOCK.get()) return createSingleItemTableWithSilkTouch(block, ACBlocks.MONOLITHSTONE.get());

        // ---- 仪式祭坛 / 基座：掉材料对应的圆石或砖 ----
        if (block == ACBlocks.RITUAL_ALTAR.get() || block == ACBlocks.RITUAL_PEDESTAL.get()) {
            return createSingleItemTableWithSilkTouch(block, Items.COBBLESTONE);
        }
        if (block == ACBlocks.RITUAL_ALTAR_DARKSTONE.get() || block == ACBlocks.RITUAL_PEDESTAL_DARKSTONE.get()) {
            return createSingleItemTableWithSilkTouch(block, ACBlocks.DARKSTONE_COBBLESTONE.get());
        }
        if (block == ACBlocks.RITUAL_ALTAR_ABYSSAL_STONE.get() || block == ACBlocks.RITUAL_PEDESTAL_ABYSSAL_STONE.get()) {
            return createSingleItemTableWithSilkTouch(block, ACBlocks.ABYSSAL_COBBLESTONE.get());
        }
        if (block == ACBlocks.RITUAL_ALTAR_CORALIUM_STONE.get() || block == ACBlocks.RITUAL_PEDESTAL_CORALIUM_STONE.get()) {
            return createSingleItemTableWithSilkTouch(block, ACBlocks.CORALIUM_COBBLESTONE.get());
        }
        if (block == ACBlocks.RITUAL_ALTAR_DREADSTONE.get() || block == ACBlocks.RITUAL_PEDESTAL_DREADSTONE.get()) {
            return createSingleItemTableWithSilkTouch(block, ACBlocks.DREADSTONE_COBBLESTONE.get());
        }
        if (block == ACBlocks.RITUAL_ALTAR_ELYSIAN_STONE.get() || block == ACBlocks.RITUAL_PEDESTAL_ELYSIAN_STONE.get()) {
            return createSingleItemTableWithSilkTouch(block, ACBlocks.ELYSIAN_COBBLESTONE.get());
        }
        if (block == ACBlocks.RITUAL_ALTAR_ETHAXIUM.get() || block == ACBlocks.RITUAL_PEDESTAL_ETHAXIUM.get()) {
            return createSingleItemTableWithSilkTouch(block, ACBlocks.ETHAXIUM_BRICK.get());
        }
        if (block == ACBlocks.RITUAL_ALTAR_DARK_ETHAXIUM.get() || block == ACBlocks.RITUAL_PEDESTAL_DARK_ETHAXIUM.get()) {
            return createSingleItemTableWithSilkTouch(block, ACBlocks.DARK_ETHAXIUM_BRICK.get());
        }

        // ---- 破坏后什么都不掉 ----
        if (isNoDrop(block)) return noDrop();
        return null;
    }

    private static boolean isNoDrop(Block block) {
        return block == ACBlocks.SHOGGOTH_OOZE.get()
                || block == ACBlocks.SHOGGOTH_BIOMASS.get()
                || block == ACBlocks.CHAGAROTH_SPAWNER.get()
                || block == ACBlocks.DREADGUARD_SPAWNER.get()
                || block == ACBlocks.GATEKEEPER_MINION_SPAWNER.get()
                || block == ACBlocks.JZAHAR_SPAWNER.get()
                || block == ACBlocks.TOMBSTONE_STONE.get()
                || block == ACBlocks.TOMBSTONE_DARKSTONE.get()
                || block == ACBlocks.TOMBSTONE_ABYSSAL_STONE.get()
                || block == ACBlocks.TOMBSTONE_CORALIUM_STONE.get()
                || block == ACBlocks.TOMBSTONE_DREADSTONE.get()
                || block == ACBlocks.TOMBSTONE_ELYSIAN_STONE.get()
                || block == ACBlocks.TOMBSTONE_ETHAXIUM.get()
                || block == ACBlocks.TOMBSTONE_MONOLITH_STONE.get()
                || block == ACBlocks.TOMBSTONE_OMOTHOL_STONE.get()
                || block == ACBlocks.ENERGY_COLLECTOR.get()
                || block == ACBlocks.ENERGY_CONTAINER.get()
                || block == ACBlocks.ENERGY_DEPOSITIONER.get()
                || isEnergyTier(block)
                || block == ACBlocks.SACRIFICIAL_ALTAR.get()
                || block == ACBlocks.OVERWORLD_SACRIFICIAL_ALTAR.get()
                || block == ACBlocks.ABYSSAL_WASTELAND_SACRIFICIAL_ALTAR.get()
                || block == ACBlocks.DREADLANDS_SACRIFICIAL_ALTAR.get()
                || block == ACBlocks.OMOTHOL_SACRIFICIAL_ALTAR.get()
                || block == ACBlocks.RENDING_PEDESTAL.get()
                || block == ACBlocks.IDOL_OF_FADING.get();
    }

    /** 能量中继与四维度分级能量方块（原作 BlockEnergyRelay / BlockTieredEnergy* 返回空表）。 */
    private static boolean isEnergyTier(Block block) {
        return block == ACBlocks.PE_RELAY.get()
                || block == ACBlocks.OVERWORLD_ENERGY_COLLECTOR.get()
                || block == ACBlocks.OVERWORLD_ENERGY_RELAY.get()
                || block == ACBlocks.OVERWORLD_ENERGY_CONTAINER.get()
                || block == ACBlocks.ABYSSAL_WASTELAND_ENERGY_COLLECTOR.get()
                || block == ACBlocks.ABYSSAL_WASTELAND_ENERGY_RELAY.get()
                || block == ACBlocks.ABYSSAL_WASTELAND_ENERGY_CONTAINER.get()
                || block == ACBlocks.DREADLANDS_ENERGY_COLLECTOR.get()
                || block == ACBlocks.DREADLANDS_ENERGY_RELAY.get()
                || block == ACBlocks.DREADLANDS_ENERGY_CONTAINER.get()
                || block == ACBlocks.OMOTHOL_ENERGY_COLLECTOR.get()
                || block == ACBlocks.OMOTHOL_ENERGY_RELAY.get()
                || block == ACBlocks.OMOTHOL_ENERGY_CONTAINER.get();
    }

    @Override
    protected Iterable<Block> getKnownBlocks() {
        return ACBlocks.BLOCKS.getEntries().stream()
                .map(Holder::value)
                .filter(block -> block.getLootTable() != BuiltInLootTables.EMPTY)
                .toList();
    }
}
