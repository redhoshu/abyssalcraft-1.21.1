package com.shinoow.abyssalcraft.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.shinoow.abyssalcraft.AbyssalCraft;
import com.shinoow.abyssalcraft.config.ACConfig;
import com.shinoow.abyssalcraft.registry.ACItems;

import net.minecraft.client.CameraType;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;

/**
 * 第 31 批：深渊面罩（Visage of The Depths）第一人称遮罩。
 *
 * <p>1:1 对应原作 {@code ItemDepthsArmor#renderHelmetOverlay}：戴上 {@code depths_helmet} 且第一人称时，
 * 整屏叠一层 {@code textures/misc/coraliumblur.png}，透明度取配置 {@code visage_overlay_opacity}
 * （原作 {@code depthsHelmetOverlayOpacity}，默认 1.0）。</p>
 */
@EventBusSubscriber(modid = AbyssalCraft.MOD_ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class VisageOverlay {

    private static final ResourceLocation LAYER_ID =
            ResourceLocation.fromNamespaceAndPath(AbyssalCraft.MOD_ID, "visage_overlay");

    private static final ResourceLocation BLUR =
            ResourceLocation.fromNamespaceAndPath(AbyssalCraft.MOD_ID, "textures/misc/coraliumblur.png");

    @SubscribeEvent
    public static void register(RegisterGuiLayersEvent event) {
        event.registerAboveAll(LAYER_ID, VisageOverlay::render);
    }

    private static void render(GuiGraphics graphics, DeltaTracker deltaTracker) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.options.hideGui) {
            return;
        }
        // 原作判定：第三人称视角为 0（第一人称）才画
        if (minecraft.options.getCameraType() != CameraType.FIRST_PERSON) {
            return;
        }
        if (!minecraft.player.getItemBySlot(EquipmentSlot.HEAD).is(ACItems.DEPTHS_HELMET.get())) {
            return;
        }
        float opacity = (float) ACConfig.visageOverlayOpacity();
        if (opacity <= 0.01F) {
            return;
        }

        int width = graphics.guiWidth();
        int height = graphics.guiHeight();

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, opacity);
        // 256×256 的原图整张贴满全屏（uOffset/vOffset 0，uWidth/vHeight 取全图）
        graphics.blit(BLUR, 0, 0, width, height, 0.0F, 0.0F, 256, 256, 256, 256);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.disableBlend();
    }

    private VisageOverlay() {}
}
