package com.shinoow.abyssalcraft.registry;

import com.shinoow.abyssalcraft.AbyssalCraft;
import java.util.function.Consumer;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FlowingFluid;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/**
 * 流体注册表。
 * <p>
 * 原作里荒原之海不是水，而是「液态珊瑚」（{@code liquid_coralium}，贴图
 * {@code blocks/cwater_still} / {@code cwater_flow}），ChunkGeneratorAbyssalWasteland
 * 在密度判定为空的列里、海平面（y=55）以下整列填它。这里按 NeoForge 流体体系重建：
 * 一个 {@link FluidType} + 源/流动两支 {@link FlowingFluid} + {@code liquid_coralium} 方块。
 */
public final class ACFluids {

    public static final DeferredRegister<FluidType> FLUID_TYPES =
            DeferredRegister.create(NeoForgeRegistries.Keys.FLUID_TYPES, AbyssalCraft.MOD_ID);

    public static final DeferredRegister<Fluid> FLUIDS =
            DeferredRegister.create(Registries.FLUID, AbyssalCraft.MOD_ID);

    /** 液态珊瑚：比水稠、不能无限复制、不会淹死生物。 */
    public static final DeferredHolder<FluidType, FluidType> LIQUID_CORALIUM_TYPE =
            FLUID_TYPES.register("liquid_coralium", () -> new FluidType(FluidType.Properties.create()
                    .descriptionId("fluid_type.abyssalcraft.liquid_coralium")
                    .density(1600)
                    .viscosity(1800)
                    .canConvertToSource(false)
                    .canDrown(false)
                    .supportsBoating(false)
                    .canHydrate(false)) {
                @Override
                public void initializeClient(Consumer<IClientFluidTypeExtensions> consumer) {
                    consumer.accept(new IClientFluidTypeExtensions() {
                        @Override
                        public ResourceLocation getStillTexture() {
                            return ResourceLocation.fromNamespaceAndPath(
                                    AbyssalCraft.MOD_ID, "block/liquid_coralium_still");
                        }

                        @Override
                        public ResourceLocation getFlowingTexture() {
                            return ResourceLocation.fromNamespaceAndPath(
                                    AbyssalCraft.MOD_ID, "block/liquid_coralium_flow");
                        }
                    });
                }
            });

    public static final DeferredHolder<Fluid, BaseFlowingFluid.Source> LIQUID_CORALIUM =
            FLUIDS.register("liquid_coralium", () -> new BaseFlowingFluid.Source(properties()));

    public static final DeferredHolder<Fluid, BaseFlowingFluid.Flowing> FLOWING_LIQUID_CORALIUM =
            FLUIDS.register("flowing_liquid_coralium", () -> new BaseFlowingFluid.Flowing(properties()));


    /** 液态反物质：原作 {@code antiwater}，贴图 {@code blocks/anti_still} / {@code anti_flow}。 */
    public static final DeferredHolder<FluidType, FluidType> LIQUID_ANTIMATTER_TYPE =
            FLUID_TYPES.register("liquid_antimatter", () -> new FluidType(FluidType.Properties.create()
                    .descriptionId("fluid_type.abyssalcraft.liquid_antimatter")
                    .density(1200)
                    .viscosity(900)
                    .canConvertToSource(false)
                    .canDrown(false)
                    .supportsBoating(false)
                    .canHydrate(false)) {
                @Override
                public void initializeClient(Consumer<IClientFluidTypeExtensions> consumer) {
                    consumer.accept(new IClientFluidTypeExtensions() {
                        @Override
                        public ResourceLocation getStillTexture() {
                            return ResourceLocation.fromNamespaceAndPath(
                                    AbyssalCraft.MOD_ID, "block/liquid_antimatter_still");
                        }

                        @Override
                        public ResourceLocation getFlowingTexture() {
                            return ResourceLocation.fromNamespaceAndPath(
                                    AbyssalCraft.MOD_ID, "block/liquid_antimatter_flow");
                        }
                    });
                }
            });

    public static final DeferredHolder<Fluid, BaseFlowingFluid.Source> LIQUID_ANTIMATTER =
            FLUIDS.register("liquid_antimatter", () -> new BaseFlowingFluid.Source(antimatterProperties()));

    public static final DeferredHolder<Fluid, BaseFlowingFluid.Flowing> FLOWING_LIQUID_ANTIMATTER =
            FLUIDS.register("flowing_liquid_antimatter", () -> new BaseFlowingFluid.Flowing(antimatterProperties()));

    private static BaseFlowingFluid.Properties properties() {
        return new BaseFlowingFluid.Properties(LIQUID_CORALIUM_TYPE, LIQUID_CORALIUM, FLOWING_LIQUID_CORALIUM)
                .block(ACBlocks.LIQUID_CORALIUM)
                .slopeFindDistance(4)
                .levelDecreasePerBlock(1)
                .tickRate(10);
    }

    private static BaseFlowingFluid.Properties antimatterProperties() {
        return new BaseFlowingFluid.Properties(LIQUID_ANTIMATTER_TYPE, LIQUID_ANTIMATTER, FLOWING_LIQUID_ANTIMATTER)
                .block(ACBlocks.LIQUID_ANTIMATTER)
                .slopeFindDistance(3)
                .levelDecreasePerBlock(2)
                .tickRate(8);
    }

    private ACFluids() {}

    public static void register(IEventBus modBus) {
        FLUID_TYPES.register(modBus);
        FLUIDS.register(modBus);
    }
}
