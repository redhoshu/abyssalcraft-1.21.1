package com.shinoow.abyssalcraft.client;

import com.shinoow.abyssalcraft.client.model.AntiBatModel;
import com.shinoow.abyssalcraft.client.model.BeastSheepFurModel;
import com.shinoow.abyssalcraft.client.model.BeastSheepModel;
import com.shinoow.abyssalcraft.client.model.ChagarothSpawnModel;
import com.shinoow.abyssalcraft.client.model.DreadSpawnModel;
import com.shinoow.abyssalcraft.client.model.DreadlingModel;
import com.shinoow.abyssalcraft.client.model.ShadowBeastModel;
import com.shinoow.abyssalcraft.client.model.ShadowCreatureModel;
import com.shinoow.abyssalcraft.client.model.ShadowMonsterModel;
import com.shinoow.abyssalcraft.client.model.ShubOffspringModel;
import com.shinoow.abyssalcraft.client.model.SkeletonGoliathModel;
import com.shinoow.abyssalcraft.client.model.ChagarothFistModel;
import com.shinoow.abyssalcraft.client.model.ChagarothModel;
import com.shinoow.abyssalcraft.client.model.JzaharModel;
import com.shinoow.abyssalcraft.client.model.LesserShoggothModel;
import com.shinoow.abyssalcraft.client.model.RemnantModel;
import com.shinoow.abyssalcraft.client.model.SacthothModel;
import com.shinoow.abyssalcraft.client.model.GatekeeperMinionModel;
import com.shinoow.abyssalcraft.client.model.GhoulModel;
import com.shinoow.abyssalcraft.client.model.GhoulModelLayers;
import com.shinoow.abyssalcraft.AbyssalCraft;
import com.shinoow.abyssalcraft.client.render.AbyssalZombieRenderer;
import com.shinoow.abyssalcraft.client.render.AntiAnimalRenderers;
import com.shinoow.abyssalcraft.client.render.AntiRenderers;
import com.shinoow.abyssalcraft.client.render.AntiZombieRenderer;
import com.shinoow.abyssalcraft.client.render.DemonAnimalRenderers;
import com.shinoow.abyssalcraft.client.render.ExtraMobRenderers;
import com.shinoow.abyssalcraft.client.render.GhoulRenderer;
import com.shinoow.abyssalcraft.client.render.DragonRenderer;
import com.shinoow.abyssalcraft.common.entity.EntityDragonMinion;
import com.shinoow.abyssalcraft.common.entity.boss.EntityDragonBoss;
import com.shinoow.abyssalcraft.client.render.ItemDisplayRenderer;
import com.shinoow.abyssalcraft.client.render.PortalRenderer;
import com.shinoow.abyssalcraft.client.render.StatueRenderer;
import com.shinoow.abyssalcraft.registry.ACBlockEntities;
import com.shinoow.abyssalcraft.registry.ACEntities;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
/** 客户端注册（渲染器等），只会在物理客户端被加载。 */
public final class ACClientSetup {

    private ACClientSetup() {}

    public static void register(IEventBus modBus) {
        modBus.addListener(ACClientSetup::registerRenderers);
        modBus.addListener(ACClientSetup::registerScreens);
        modBus.addListener(ACClientSetup::registerLayerDefinitions);
        modBus.addListener(ACColorHandlers::registerBlockColors);
        modBus.addListener(ACSetupParticles::register);
        modBus.addListener(ACKeyMappings::register);
        // 灵魂石板的 V/B/G 三个键（原作 ClientProxy 的 KeyBinding，默认 V/B/G）
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(ACClientSetup::onClientTick);
        // 1.21.1 的物品模型谓词表在客户端 setup 阶段才能写，这里挂到 FMLClientSetupEvent。
        modBus.addListener((net.neoforged.fml.event.lifecycle.FMLClientSetupEvent event) ->
                event.enqueueWork(ACClientSetup::registerScrollProperties));
    }

    /** 客户端每 tick 消费石板按键，发包给服务端执行（原作 AbyssalCraftClientEventHooks 的按键段）。 */
    private static void onClientTick(net.neoforged.neoforge.client.event.ClientTickEvent.Post event) {
        var minecraft = net.minecraft.client.Minecraft.getInstance();
        if (minecraft.player == null) {
            return;
        }
        boolean holdingTablet = minecraft.player.getMainHandItem().getItem()
                instanceof com.shinoow.abyssalcraft.common.item.ItemSpiritTablet
                || minecraft.player.getOffhandItem().getItem()
                instanceof com.shinoow.abyssalcraft.common.item.ItemSpiritTablet;
        while (ACKeyMappings.TABLET_MODE.consumeClick()) {
            if (holdingTablet) {
                net.neoforged.neoforge.network.PacketDistributor.sendToServer(
                        new com.shinoow.abyssalcraft.common.network.TabletActionPayload(
                                com.shinoow.abyssalcraft.common.network.TabletActionPayload.ACTION_CYCLE_MODE, 0));
            }
        }
        while (ACKeyMappings.TABLET_FILTER.consumeClick()) {
            if (holdingTablet) {
                net.neoforged.neoforge.network.PacketDistributor.sendToServer(
                        new com.shinoow.abyssalcraft.common.network.TabletActionPayload(
                                com.shinoow.abyssalcraft.common.network.TabletActionPayload.ACTION_OPEN_FILTER, 0));
            }
        }
        while (ACKeyMappings.TABLET_PATH.consumeClick()) {
            if (holdingTablet) {
                net.neoforged.neoforge.network.PacketDistributor.sendToServer(
                        new com.shinoow.abyssalcraft.common.network.TabletActionPayload(
                                com.shinoow.abyssalcraft.common.network.TabletActionPayload.ACTION_CLEAR_PATH, 0));
                minecraft.player.displayClientMessage(
                        net.minecraft.network.chat.Component.translatable("message.configurator.5"), true);
            }
        }
        while (ACKeyMappings.CAGE_CAPTURE.consumeClick()) {
            captureWithCage(minecraft);
        }
    }

    /**
     * 原作 {@code AbyssalCraftClientEventHooks} 的 {@code use_cage} 分支：
     * 手持空笼时，取准星 3 格内的活体，把实体 id 与手发给服务端。
     */
    private static void captureWithCage(net.minecraft.client.Minecraft minecraft) {
        var player = minecraft.player;
        if (player == null) {
            return;
        }
        net.minecraft.world.InteractionHand hand = null;
        if (player.getMainHandItem().getItem()
                instanceof com.shinoow.abyssalcraft.common.item.ItemInterdimensionalCage) {
            hand = net.minecraft.world.InteractionHand.MAIN_HAND;
        } else if (player.getOffhandItem().getItem()
                instanceof com.shinoow.abyssalcraft.common.item.ItemInterdimensionalCage) {
            hand = net.minecraft.world.InteractionHand.OFF_HAND;
        }
        if (hand == null) {
            return;
        }
        if (com.shinoow.abyssalcraft.common.item.ItemInterdimensionalCage.hasCaptured(
                player.getItemInHand(hand))) {
            return;
        }
        double reach = 3.0D;
        net.minecraft.world.phys.Vec3 eye = player.getEyePosition(1.0F);
        net.minecraft.world.phys.Vec3 look = player.getViewVector(1.0F);
        net.minecraft.world.phys.Vec3 end = eye.add(look.scale(reach));
        net.minecraft.world.phys.AABB box = player.getBoundingBox()
                .expandTowards(look.scale(reach)).inflate(1.0D);
        net.minecraft.world.phys.EntityHitResult hit = net.minecraft.world.entity.projectile.ProjectileUtil
                .getEntityHitResult(player, eye, end, box,
                        e -> e instanceof net.minecraft.world.entity.LivingEntity
                                && !e.isSpectator() && e.isPickable(),
                        reach * reach);
        if (hit == null) {
            return;
        }
        net.neoforged.neoforge.network.PacketDistributor.sendToServer(
                new com.shinoow.abyssalcraft.common.network.CageCapturePayload(
                        hit.getEntity().getId(),
                        hand == net.minecraft.world.InteractionHand.MAIN_HAND ? 0 : 1));
    }

    /**
     * 卷轴的「已刻录」模型切换（原作 {@code ItemScroll#getItemModel} 里注册的 {@code inscribed} 谓词）。
     * <p>
     * 1.12.2 的物品模型 JSON 里谓词名不带命名空间，即 {@code minecraft:inscribed}；
     * 导入的原作模型原样保留了 {@code "predicate": {"inscribed": 1}}，所以这里也注册在默认命名空间下。
     */
    private static void registerScrollProperties() {
        var inscribed = net.minecraft.resources.ResourceLocation.withDefaultNamespace("inscribed");
        for (var holder : java.util.List.of(
                com.shinoow.abyssalcraft.registry.ACItems.BASIC_SCROLL,
                com.shinoow.abyssalcraft.registry.ACItems.LESSER_SCROLL,
                com.shinoow.abyssalcraft.registry.ACItems.MODERATE_SCROLL,
                com.shinoow.abyssalcraft.registry.ACItems.GREATER_SCROLL,
                com.shinoow.abyssalcraft.registry.ACItems.ANTIMATTER_SCROLL,
                com.shinoow.abyssalcraft.registry.ACItems.OBLIVION_SCROLL)) {
            net.minecraft.client.renderer.item.ItemProperties.register(holder.get(), inscribed,
                    (stack, level, entity, seed) ->
                            com.shinoow.abyssalcraft.common.item.ItemScroll.getInscribedSpell(stack) != null ? 1.0F : 0.0F);
        }
        // 灵魂石板：被诅咒时换成带 curse_glint 的模型（原作 addPropertyOverride("cursed")）。
        net.minecraft.client.renderer.item.ItemProperties.register(
                com.shinoow.abyssalcraft.registry.ACItems.STONE_TABLET.get(),
                net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("abyssalcraft", "cursed"),
                (stack, level, entity, seed) ->
                        com.shinoow.abyssalcraft.common.item.ItemStoneTablet.isCursed(stack) ? 1.0F : 0.0F);
    }

    private static void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(GhoulModelLayers.GHOUL, GhoulModel::createBodyLayer);
        event.registerLayerDefinition(AntiBatModel.LAYER, AntiBatModel::createBodyLayer);
        event.registerLayerDefinition(DemonAnimalRenderers.DEMON_SHEEP, BeastSheepModel::createBodyLayer);
        event.registerLayerDefinition(DemonAnimalRenderers.DEMON_SHEEP_FUR, BeastSheepFurModel::createFurLayer);
        event.registerLayerDefinition(ExtraMobRenderers.SHADOW_CREATURE, ShadowCreatureModel::createBodyLayer);
        event.registerLayerDefinition(ExtraMobRenderers.SHADOW_MONSTER, ShadowMonsterModel::createBodyLayer);
        event.registerLayerDefinition(ExtraMobRenderers.SHADOW_BEAST, ShadowBeastModel::createBodyLayer);
        event.registerLayerDefinition(ExtraMobRenderers.SHUB_OFFSPRING, ShubOffspringModel::createBodyLayer);
        event.registerLayerDefinition(ExtraMobRenderers.SKELETON_GOLIATH, SkeletonGoliathModel::createBodyLayer);
        event.registerLayerDefinition(ExtraMobRenderers.DREADLING, DreadlingModel::createBodyLayer);
        event.registerLayerDefinition(ExtraMobRenderers.DREAD_SPAWN, DreadSpawnModel::createBodyLayer);
        event.registerLayerDefinition(ExtraMobRenderers.GREATER_DREAD_SPAWN, DreadSpawnModel::createBodyLayer);
        event.registerLayerDefinition(ExtraMobRenderers.LESSER_DREADBEAST, ChagarothSpawnModel::createBodyLayer);
        event.registerLayerDefinition(ExtraMobRenderers.CHAGAROTH_SPAWN, ChagarothSpawnModel::createBodyLayer);
        event.registerLayerDefinition(ExtraMobRenderers.SHOGGOTH, LesserShoggothModel::createBodyLayer);
        event.registerLayerDefinition(ExtraMobRenderers.CORALIUM_SQUID, net.minecraft.client.model.SquidModel::createBodyLayer);
        event.registerLayerDefinition(ExtraMobRenderers.GATEKEEPER_MINION, GatekeeperMinionModel::createBodyLayer);
        event.registerLayerDefinition(ExtraMobRenderers.DRAGON_MINION, com.shinoow.abyssalcraft.client.model.DragonModel::createBodyLayer);
        event.registerLayerDefinition(ExtraMobRenderers.REMNANT, RemnantModel::createBodyLayer);
        event.registerLayerDefinition(ExtraMobRenderers.CHAGAROTH, ChagarothModel::createBodyLayer);
        event.registerLayerDefinition(ExtraMobRenderers.CHAGAROTH_FIST, ChagarothFistModel::createBodyLayer);
        event.registerLayerDefinition(ExtraMobRenderers.CHAGAROTH_SPAWN, ChagarothSpawnModel::createBodyLayer);
        event.registerLayerDefinition(ExtraMobRenderers.JZAHAR, JzaharModel::createBodyLayer);
        event.registerLayerDefinition(ExtraMobRenderers.SACTHOTH, SacthothModel::createBodyLayer);
        event.registerLayerDefinition(ExtraMobRenderers.DRAGON_BOSS, com.shinoow.abyssalcraft.client.model.DragonModel::createBodyLayer);

    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(ACBlockEntities.RITUAL_ALTAR.get(),
                context -> new ItemDisplayRenderer<>(context));
        event.registerBlockEntityRenderer(ACBlockEntities.RITUAL_PEDESTAL.get(),
                context -> new ItemDisplayRenderer<>(context));
        event.registerBlockEntityRenderer(ACBlockEntities.STATUE.get(), StatueRenderer::new);
        event.registerBlockEntityRenderer(ACBlockEntities.DECORATIVE_STATUE.get(),
                com.shinoow.abyssalcraft.client.render.DecorativeStatueRenderer::new);
        event.registerEntityRenderer(ACEntities.GHOUL.get(), GhoulRenderer::ghoul);
        event.registerEntityRenderer(ACEntities.DEPTHS_GHOUL.get(), GhoulRenderer::depthsGhoul);
        event.registerEntityRenderer(ACEntities.DREADED_GHOUL.get(), GhoulRenderer::dreadedGhoul);
        event.registerEntityRenderer(ACEntities.OMOTHOL_GHOUL.get(), GhoulRenderer::omotholGhoul);
        event.registerEntityRenderer(ACEntities.SHADOW_GHOUL.get(), GhoulRenderer::shadowGhoul);
        event.registerEntityRenderer(ACEntities.ABYSSAL_ZOMBIE.get(), AbyssalZombieRenderer::new);
        event.registerEntityRenderer(ACEntities.ANTI_GHOUL.get(), AntiRenderers::antiGhoul);
        event.registerEntityRenderer(ACEntities.ANTI_ZOMBIE.get(), context -> new AntiZombieRenderer<>(context,
                ResourceLocation.fromNamespaceAndPath(AbyssalCraft.MOD_ID, "textures/model/anti/zombie.png")));
        event.registerEntityRenderer(ACEntities.ANTI_ABYSSAL_ZOMBIE.get(), context -> new AntiZombieRenderer<>(context,
                ResourceLocation.fromNamespaceAndPath(AbyssalCraft.MOD_ID, "textures/model/anti/abyssal_zombie.png")));
        event.registerEntityRenderer(ACEntities.ANTI_SKELETON.get(), AntiRenderers::antiSkeleton);
        event.registerEntityRenderer(ACEntities.ANTI_COW.get(), AntiAnimalRenderers::cow);
        event.registerEntityRenderer(ACEntities.ANTI_PIG.get(), AntiAnimalRenderers::pig);
        event.registerEntityRenderer(ACEntities.ANTI_CHICKEN.get(), AntiAnimalRenderers::chicken);
        event.registerEntityRenderer(ACEntities.ANTI_BAT.get(), AntiAnimalRenderers::bat);
        event.registerEntityRenderer(ACEntities.ANTI_SPIDER.get(), AntiAnimalRenderers::spider);
        event.registerEntityRenderer(ACEntities.ANTI_CREEPER.get(), AntiAnimalRenderers::creeper);
        event.registerEntityRenderer(ACEntities.ANTI_PLAYER.get(), AntiAnimalRenderers::player);
        event.registerEntityRenderer(ACEntities.DEMON_COW.get(), DemonAnimalRenderers::demonCow);
        event.registerEntityRenderer(ACEntities.DEMON_PIG.get(), DemonAnimalRenderers::demonPig);
        event.registerEntityRenderer(ACEntities.DEMON_CHICKEN.get(), DemonAnimalRenderers::demonChicken);
        event.registerEntityRenderer(ACEntities.DEMON_SHEEP.get(), DemonAnimalRenderers::demonSheep);
        event.registerEntityRenderer(ACEntities.EVIL_COW.get(), DemonAnimalRenderers::evilCow);
        event.registerEntityRenderer(ACEntities.EVIL_PIG.get(), DemonAnimalRenderers::evilPig);
        event.registerEntityRenderer(ACEntities.EVIL_CHICKEN.get(), DemonAnimalRenderers::evilChicken);
        event.registerEntityRenderer(ACEntities.EVIL_SHEEP.get(), DemonAnimalRenderers::evilSheep);
        event.registerEntityRenderer(ACEntities.SHADOW_CREATURE.get(), ExtraMobRenderers::shadowCreature);
        event.registerEntityRenderer(ACEntities.SHADOW_MONSTER.get(), ExtraMobRenderers::shadowMonster);
        event.registerEntityRenderer(ACEntities.SHADOW_BEAST.get(), ExtraMobRenderers::shadowBeast);
        event.registerEntityRenderer(ACEntities.SHUB_OFFSPRING.get(), ExtraMobRenderers::shubOffspring);
        event.registerEntityRenderer(ACEntities.SKELETON_GOLIATH.get(), ExtraMobRenderers::skeletonGoliath);
        event.registerEntityRenderer(ACEntities.DREADLING.get(), ExtraMobRenderers::dreadling);
        event.registerEntityRenderer(ACEntities.DREAD_SPAWN.get(), ExtraMobRenderers::dreadSpawn);
        event.registerEntityRenderer(ACEntities.GREATER_DREAD_SPAWN.get(), ExtraMobRenderers::greaterDreadSpawn);
        event.registerEntityRenderer(ACEntities.LESSER_DREADBEAST.get(), ExtraMobRenderers::lesserDreadbeast);
        event.registerEntityRenderer(ACEntities.DREADGUARD.get(), ExtraMobRenderers::dreadguard);
        event.registerEntityRenderer(ACEntities.SHOGGOTH.get(), ExtraMobRenderers::shoggoth);
        event.registerEntityRenderer(ACEntities.LESSER_SHOGGOTH.get(), ExtraMobRenderers::lesserShoggoth);
        event.registerEntityRenderer(ACEntities.GREATER_SHOGGOTH.get(), ExtraMobRenderers::greaterShoggoth);
        event.registerEntityRenderer(ACEntities.CORALIUM_SQUID.get(), ExtraMobRenderers::coraliumSquid);
        event.registerEntityRenderer(ACEntities.GATEKEEPER_MINION.get(), ExtraMobRenderers::gatekeeperMinion);
        event.registerEntityRenderer(ACEntities.DRAGON_MINION.get(), ctx -> new DragonRenderer<EntityDragonMinion>(ctx,
                ExtraMobRenderers.DRAGON_MINION, ExtraMobRenderers.tex("elite/dragonminion.png"),
                ExtraMobRenderers.tex("elite/dragonminion_eyes.png"), 0.5F, 0.0F));
        event.registerEntityRenderer(ACEntities.REMNANT.get(), ExtraMobRenderers::remnant);
        event.registerEntityRenderer(ACEntities.CHAGAROTH.get(), ExtraMobRenderers::chagaroth);
        event.registerEntityRenderer(ACEntities.CHAGAROTH_FIST.get(), ExtraMobRenderers::chagarothFist);
        event.registerEntityRenderer(ACEntities.CHAGAROTH_SPAWN.get(), ExtraMobRenderers::chagarothSpawn);
        event.registerEntityRenderer(ACEntities.JZAHAR.get(), ExtraMobRenderers::jzahar);
        event.registerEntityRenderer(ACEntities.SACTHOTH.get(), ExtraMobRenderers::sacthoth);
        event.registerEntityRenderer(ACEntities.DRAGON_BOSS.get(), ctx -> new DragonRenderer<EntityDragonBoss>(ctx,
                ExtraMobRenderers.DRAGON_BOSS, ExtraMobRenderers.tex("boss/dragonboss.png"),
                ExtraMobRenderers.tex("boss/dragonboss_eyes.png"), 1.5F, 0.9F));

        // 投掷物与杂项实体
        event.registerEntityRenderer(ACEntities.ACID_PROJECTILE.get(), ctx -> thrown(ctx));
        event.registerEntityRenderer(ACEntities.CORALIUM_ARROW.get(), ctx -> thrown(ctx));
        event.registerEntityRenderer(ACEntities.DREAD_SLUG.get(), ctx -> thrown(ctx));
        event.registerEntityRenderer(ACEntities.DREADED_CHARGE.get(), ctx -> thrown(ctx));
        event.registerEntityRenderer(ACEntities.INK_PROJECTILE.get(), ctx -> thrown(ctx));
        event.registerEntityRenderer(ACEntities.ODB_PRIMED.get(), com.shinoow.abyssalcraft.client.render.OdbRenderer::new);
        event.registerEntityRenderer(ACEntities.ODBC_PRIMED.get(), com.shinoow.abyssalcraft.client.render.OdbRenderer.Core::new);
        event.registerEntityRenderer(ACEntities.GATEKEEPER_ESSENCE.get(), ctx -> item(ctx));
        event.registerEntityRenderer(ACEntities.SPIRIT_ITEM.get(), ctx -> item(ctx));
        event.registerEntityRenderer(ACEntities.BLACK_HOLE.get(), com.shinoow.abyssalcraft.client.render.BlackHoleRenderer::new);
        event.registerEntityRenderer(ACEntities.IMPLOSION.get(), ExtraMobRenderers.InvisibleRenderer::new);
        event.registerEntityRenderer(ACEntities.PORTAL.get(), PortalRenderer::new);
        event.registerEntityRenderer(ACEntities.SINGLE_PORTAL.get(), ExtraMobRenderers.InvisibleRenderer::new);
        event.registerEntityRenderer(ACEntities.COMPASS_TENTACLE.get(), ExtraMobRenderers.InvisibleRenderer::new);
        // 原作 RenderSnowball(powerstone_tracker)：飞行中就是一个翻滚的追踪器物品
        event.registerEntityRenderer(ACEntities.PSDL_TRACKER.get(),
                ctx -> new net.minecraft.client.renderer.entity.ThrownItemRenderer<
                        com.shinoow.abyssalcraft.common.entity.misc.EntityPSDLTracker>(ctx, 1.0F, true));




    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static net.minecraft.client.renderer.entity.EntityRenderer thrown(
            net.minecraft.client.renderer.entity.EntityRendererProvider.Context ctx) {
        return new net.minecraft.client.renderer.entity.ThrownItemRenderer(ctx, 1.0F, true);
    }

    private static net.minecraft.client.renderer.entity.EntityRenderer tnt(
            net.minecraft.client.renderer.entity.EntityRendererProvider.Context ctx) {
        return new net.minecraft.client.renderer.entity.TntRenderer(ctx);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static net.minecraft.client.renderer.entity.EntityRenderer item(
            net.minecraft.client.renderer.entity.EntityRendererProvider.Context ctx) {
        return new net.minecraft.client.renderer.entity.ItemEntityRenderer(ctx);
    }


    private static void registerScreens(net.neoforged.neoforge.client.event.RegisterMenuScreensEvent event) {
        event.register(com.shinoow.abyssalcraft.registry.ACMenus.ITEM_CONTAINER.get(),
                com.shinoow.abyssalcraft.client.gui.ItemContainerScreen::new);
        event.register(com.shinoow.abyssalcraft.registry.ACMenus.MACHINE.get(),
                com.shinoow.abyssalcraft.client.gui.MachineScreen::new);
        event.register(com.shinoow.abyssalcraft.registry.ACMenus.SPELLBOOK.get(),
                com.shinoow.abyssalcraft.client.gui.SpellbookScreen::new);
    }
}


