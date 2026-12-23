package com.shinoow.abyssalcraft.registry;

import com.mojang.serialization.Codec;
import com.shinoow.abyssalcraft.AbyssalCraft;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import java.util.List;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * 物品数据组件。
 * <p>
 * 1.12.2 里物品的额外数值靠 NBT 或 {@code Capability}；1.21 的标准做法是
 * {@link DataComponentType}（自带 Codec + 网络同步），比 NBT 更安全也更好调试。
 */
public final class ACDataComponents {

    public static final DeferredRegister.DataComponents COMPONENTS =
            DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, AbyssalCraft.MOD_ID);

    /** 死灵之书内储存的 PE（原作 {@code IEnergyContainerItem} 的存量）。 */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Float>> PE_STORED =
            COMPONENTS.registerComponentType("pe_stored", builder -> builder
                    .persistent(Codec.FLOAT)
                    .networkSynchronized(ByteBufCodecs.FLOAT));

    /** 状态转换器压进石板的物品列表（原作靠背包 NBT，1.21 用组件）。 */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<List<ItemStack>>> TABLET_ITEMS =
            COMPONENTS.registerComponentType("tablet_items", builder -> builder
                    .persistent(ItemStack.OPTIONAL_CODEC.listOf())
                    .networkSynchronized(ItemStack.OPTIONAL_STREAM_CODEC.apply(ByteBufCodecs.list())));

    /** 物品自带容器（水晶袋 / 灵魂石板）的内容。 */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<List<ItemStack>>> ITEM_CONTAINER =
            COMPONENTS.registerComponentType("item_container", builder -> builder
                    .persistent(ItemStack.OPTIONAL_CODEC.listOf())
                    .networkSynchronized(ItemStack.OPTIONAL_STREAM_CODEC.apply(ByteBufCodecs.list())));

    /**
     * 灵魂石板里压着的物品折合出的潜在能量（原作 NBT 键 {@code "PotEnergy"}，float）。
     * <p>
     * 原作 {@code TileEntityStateTransformer#processItem} 按 {@code count * (64 / maxStackSize)} 累加，
     * 石板提示里以整数 {@code "%d PE"} 显示；这个值不参与充放电，纯粹是"这堆东西值多少 PE"。
     */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Float>> TABLET_POT_ENERGY =
            COMPONENTS.registerComponentType("tablet_pot_energy", builder -> builder
                    .persistent(Codec.FLOAT)
                    .networkSynchronized(ByteBufCodecs.FLOAT));

    /** 跨维度笼里装着的实体（原作 NBT 键 {@code "Entity"} 与 {@code "EntityName"}，合并成一个组件）。 */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<CompoundTag>> CAGED_ENTITY =
            COMPONENTS.registerComponentType("caged_entity", builder -> builder
                    .persistent(CompoundTag.CODEC)
                    .networkSynchronized(ByteBufCodecs.COMPOUND_TAG));

    /** 卷轴上刻录的法术 id（原作 NBT 键 {@code "Spell"}，这里换成同名组件）。 */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<String>> SCROLL_SPELL =
            COMPONENTS.registerComponentType("scroll_spell", builder -> builder
                    .persistent(Codec.STRING)
                    .networkSynchronized(ByteBufCodecs.STRING_UTF8));

    private ACDataComponents() {}

    public static void register(IEventBus modBus) {
        COMPONENTS.register(modBus);
    }
}
