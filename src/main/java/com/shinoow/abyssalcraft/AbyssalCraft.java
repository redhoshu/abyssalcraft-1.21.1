package com.shinoow.abyssalcraft;

import com.mojang.logging.LogUtils;
import com.shinoow.abyssalcraft.common.capability.ACCapabilities;
import com.shinoow.abyssalcraft.client.ACClientSetup;
import com.shinoow.abyssalcraft.common.command.ACCommands;
import com.shinoow.abyssalcraft.common.entity.ACSpawnPlacements;
import com.shinoow.abyssalcraft.common.knowledge.KnowledgeEvents;
import com.shinoow.abyssalcraft.common.ritual.ACRituals;
import com.shinoow.abyssalcraft.common.structure.ACStructures;
import com.shinoow.abyssalcraft.common.world.ACWorldGen;
import com.shinoow.abyssalcraft.common.worldgen.ACWorldFeatures;
import com.shinoow.abyssalcraft.config.ACConfig;
import com.shinoow.abyssalcraft.datagen.ACDataGenerator;
import com.shinoow.abyssalcraft.registry.ACBlockEntities;
import com.shinoow.abyssalcraft.registry.ACBlocks;
import com.shinoow.abyssalcraft.registry.ACFluids;
import com.shinoow.abyssalcraft.registry.ACCreativeTabs;
import com.shinoow.abyssalcraft.registry.ACDataAttachments;
import com.shinoow.abyssalcraft.registry.ACEffects;
import com.shinoow.abyssalcraft.registry.ACDataComponents;
import com.shinoow.abyssalcraft.registry.ACEntities;
import com.shinoow.abyssalcraft.registry.ACItems;
import com.shinoow.abyssalcraft.registry.ACMenus;
import com.shinoow.abyssalcraft.registry.ACResearch;
import com.shinoow.abyssalcraft.registry.ACSounds;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;

/**
 * AbyssalCraft 1.21.1 / NeoForge 移植版主入口。
 * <p>
 * 原版实现基于 Minecraft 1.12.2 + Forge，移植过程中所有注册逻辑从
 * {@code init/*Handler} 的前置注册迁移到 NeoForge 的 {@code DeferredRegister}。
 */
@Mod(AbyssalCraft.MOD_ID)
public final class AbyssalCraft {

    public static final String MOD_ID = "abyssalcraft";
    public static final Logger LOGGER = LogUtils.getLogger();

    public AbyssalCraft(IEventBus modBus, ModContainer container) {
        ACWorldGen.register(modBus);
        ACWorldFeatures.register(modBus);
        com.shinoow.abyssalcraft.common.worldgen.ACBiomeModifiers.register(modBus);
        ACBlocks.register(modBus);
        ACFluids.register(modBus);
        ACDataComponents.register(modBus);
        com.shinoow.abyssalcraft.common.material.ACArmorMaterials.register(modBus);
        ACItems.register(modBus);
        ACBlockEntities.register(modBus);
        ACEntities.register(modBus);
        com.shinoow.abyssalcraft.registry.ACParticles.register(modBus);
        ACSounds.register(modBus);
        ACEffects.register(modBus);
        com.shinoow.abyssalcraft.registry.ACPotions.register(modBus);
        ACMenus.register(modBus);
        ACCreativeTabs.register(modBus);
        ACDataAttachments.register(modBus);
        ACResearch.init();

        if (FMLEnvironment.dist == Dist.CLIENT) {
            ACClientSetup.register(modBus);
        }

        modBus.addListener((net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent e) -> e.enqueueWork(ACRituals::init));
        modBus.addListener((net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent e) -> e.enqueueWork(com.shinoow.abyssalcraft.common.rending.ACRendings::init));
        modBus.addListener((net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent e) -> e.enqueueWork(com.shinoow.abyssalcraft.common.forging.ACForgings::init));
        modBus.addListener((net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent e) -> e.enqueueWork(ACStructures::init));
        // 维度数据表 + 维度→最低书等级（原作 WorldHandler#preInit / CommonProxy）
        modBus.addListener((net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent e) -> e.enqueueWork(
                com.shinoow.abyssalcraft.common.world.ACDimensionData::init));
        modBus.addListener((net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent e) -> e.enqueueWork(
                com.shinoow.abyssalcraft.common.knowledge.KnowledgeOfferings::init));
        // 能量扰乱表（27 条）：注册顺序照抄原作的 AbyssalCrafting
        modBus.addListener((net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent e) -> e.enqueueWork(
                com.shinoow.abyssalcraft.api.energy.disruption.Disruptions::init));
        modBus.addListener(ACDataGenerator::gatherData);
        modBus.addListener(ACCapabilities::register);
        modBus.addListener(ACSpawnPlacements::register);
        NeoForge.EVENT_BUS.addListener(ACCommands::register);
        NeoForge.EVENT_BUS.addListener(com.shinoow.abyssalcraft.common.forging.ACForgings::onAnvilUpdate);
        NeoForge.EVENT_BUS.addListener(KnowledgeEvents::onPlayerTick);
        NeoForge.EVENT_BUS.addListener(KnowledgeEvents::onLivingDeath);
        // 原作 AbyssalCraftEventHooks#onDeath：邪恶羊记仇、反玩家尸体复制
        NeoForge.EVENT_BUS.addListener(
                com.shinoow.abyssalcraft.common.event.ACDeathHooks::onLivingDeath);
        NeoForge.EVENT_BUS.addListener(com.shinoow.abyssalcraft.common.world.ACLegacyWorldInit::onServerStarted);
        NeoForge.EVENT_BUS.addListener(com.shinoow.abyssalcraft.common.world.ACLegacyWorldInit::onServerTick);
        NeoForge.EVENT_BUS.addListener(
                com.shinoow.abyssalcraft.common.enchantment.ACEnchantmentHooks::onShieldBlock);
        NeoForge.EVENT_BUS.addListener(
                com.shinoow.abyssalcraft.common.enchantment.ACEnchantmentHooks::onKnockback);
        // 护甲套装抗性 / 头盔瘟疫抗性 / 珊瑚板甲反伤 / 种族免疫（原作 armorStuff + damageStuff）
        NeoForge.EVENT_BUS.addListener(
                com.shinoow.abyssalcraft.common.armor.ACArmorHooks::onIncomingDamage);
        // 四 Boss 额外掉落高级卷轴（原作 AbyssalCraftEventHooks#livingDrops）
        NeoForge.EVENT_BUS.addListener(
                com.shinoow.abyssalcraft.common.entity.boss.ACBossDrops::onLivingDrops);
        // 净化刷怪模式：本源维度群系只留修格斯（原作 purgeMobSpawns + IControlledSpawnList）
        NeoForge.EVENT_BUS.addListener(
                com.shinoow.abyssalcraft.common.world.PurgeSpawnControl::onPositionCheck);
        // 黑暗之地群系按维度切换刷怪表（原作 BiomeDarklandsBase 的 aw / dl 两份表）
        NeoForge.EVENT_BUS.addListener(
                com.shinoow.abyssalcraft.common.world.DarklandsSpawnFilter::onPositionCheck);

        // 新增两道法术（矿工的逐层挖掘、自由的限时飞行）的每 tick 调度与登录兜底
        NeoForge.EVENT_BUS.addListener(com.shinoow.abyssalcraft.common.spell.ACSpellRuntime::onServerTick);
        NeoForge.EVENT_BUS.addListener(com.shinoow.abyssalcraft.common.spell.ACSpellRuntime::onPlayerLogin);

        container.registerConfig(ModConfig.Type.COMMON, ACConfig.SPEC);

        LOGGER.info("[AbyssalCraft] 初始化完成：1.21.1 / NeoForge 移植版");
    }
}
