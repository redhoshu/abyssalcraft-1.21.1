package com.shinoow.abyssalcraft.common.capability;

import com.shinoow.abyssalcraft.AbyssalCraft;
import com.shinoow.abyssalcraft.api.energy.IEnergyContainer;
import com.shinoow.abyssalcraft.registry.ACBlockEntities;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.capabilities.BlockCapability;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/**
 * PE 能力注册。
 * <p>
 * 原作的做法是 {@code Capability.IStorage} + {@code ICapabilityProvider}，
 * 1.20.4 之后 NeoForge 换成了 {@link BlockCapability}，能力实例可以按面（side）分别提供。
 * 这里用「有面」的变体，为之后继电器按方向传能留出接口。
 */
public final class ACCapabilities {

    /** 方块侧 PE 容器能力。 */
    public static final BlockCapability<IEnergyContainer, Direction> PE_CONTAINER =
            BlockCapability.createSided(
                    ResourceLocation.fromNamespaceAndPath(AbyssalCraft.MOD_ID, "pe_container"),
                    IEnergyContainer.class);

    private ACCapabilities() {}

    public static void register(RegisterCapabilitiesEvent event) {
        // PE 网络机器（基座/收集器/中继器/容器）必须暴露能力，否则中继器抽不到收集器的 PE，
        // 基座也收不到推送——这正是「PE 永远补不进去」的根因。
        event.registerBlockEntity(PE_CONTAINER, ACBlockEntities.PE_DEVICE.get(),
                (blockEntity, side) -> blockEntity);
        event.registerBlockEntity(PE_CONTAINER, ACBlockEntities.PE_RELAY.get(),
                (blockEntity, side) -> blockEntity);
        event.registerBlockEntity(PE_CONTAINER, ACBlockEntities.MACHINE.get(),
                (blockEntity, side) -> blockEntity);
        event.registerBlockEntity(net.neoforged.neoforge.capabilities.Capabilities.ItemHandler.BLOCK,
                ACBlockEntities.MACHINE.get(), (blockEntity, side) -> blockEntity.items());
    }
}
