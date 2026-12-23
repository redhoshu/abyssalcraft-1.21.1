package com.shinoow.abyssalcraft.common.debug;

import com.shinoow.abyssalcraft.api.dimension.DimensionData;
import com.shinoow.abyssalcraft.api.dimension.DimensionDataRegistry;
import com.shinoow.abyssalcraft.common.world.ACDimensionIds;
import java.nio.file.Files;
import java.nio.file.Path;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

/**
 * 第 105 批探针（{@code -Pportal105probe=true}）：门户的维度染色数据 + 渲染实现锚点。
 * <p>
 * 原作 {@code RenderPortal} 用 {@code DimensionData#getR/G/B} 给黑洞贴图上色，
 * 并在 {@code getOverlay()} 非空时（只有奥莫索尔）再叠一张白图。
 * 渲染本身只能在客户端看，这里核两件服务端能核的事：颜色数据本身，以及渲染实现里的关键数值。
 */
@EventBusSubscriber
public final class Portal105Probe {

    private static final int[] OK = {0};
    private static final int[] BAD = {0};

    private Portal105Probe() {}

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        if (!Boolean.getBoolean("abyssalcraft.portal105probe")) {
            return;
        }

        // --- 颜色：原作 WorldHandler / CommonProxy 里注册的那七条 ---
        checkColor(ACDimensionIds.ABYSSAL_WASTELAND.location(), 0, 255, 0);
        checkColor(ACDimensionIds.DREADLANDS.location(), 255, 0, 0);
        checkColor(ACDimensionIds.OMOTHOL.location(), 0, 255, 255);
        checkColor(ACDimensionIds.DARK_REALM.location(), 0, 0, 0);
        checkColor(Level.OVERWORLD.location(), 0, 0, 255);
        checkColor(Level.NETHER.location(), 252, 87, 0);
        checkColor(Level.END.location(), 204, 0, 250);

        // --- overlay：只有奥莫索尔的门有 ---
        DimensionData omothol = DimensionDataRegistry.instance().getDataForDim(ACDimensionIds.OMOTHOL.location());
        ResourceLocation expected = ResourceLocation.fromNamespaceAndPath("abyssalcraft",
                "textures/model/omothol_portal.png");
        check("omothol overlay", omothol != null && expected.equals(omothol.getOverlay()),
                omothol == null ? "no data" : String.valueOf(omothol.getOverlay()));
        DimensionData wasteland = DimensionDataRegistry.instance()
                .getDataForDim(ACDimensionIds.ABYSSAL_WASTELAND.location());
        check("wasteland has no overlay", wasteland != null && wasteland.getOverlay() == null,
                wasteland == null ? "no data" : String.valueOf(wasteland.getOverlay()));

        // --- 渲染实现锚点 ---
        Path src = Path.of("src", "main", "java", "com", "shinoow", "abyssalcraft", "client", "render",
                "PortalRenderer.java");
        if (!Files.exists(src)) {
            src = Path.of("..", "src", "main", "java", "com", "shinoow", "abyssalcraft", "client", "render",
                    "PortalRenderer.java");
        }
        if (!Files.exists(src)) {
            log("[SKIP] 找不到 PortalRenderer.java，跳过实现锚点");
        } else {
            try {
                String text = Files.readString(src);
                check("open animation 30 ticks", text.contains("<= 30") && text.contains("/ 30.0F"), "missing");
                check("wobble 0.05", text.contains("0.05F"), "missing");
                check("vertical stretch 1.5", text.contains("* 1.5F"), "missing");
                check("rgb tint applied", text.contains("data.getR()"), "missing");
                check("overlay drawn white", text.contains("entityTranslucent(overlay)"), "missing");
                check("no hardcoded white only", !text.contains("setColor(255, 255, 255, 255)"), "still there");
            } catch (Exception e) {
                check("renderer readable", false, "" + e);
            }
        }

        // --- overlay 贴图确实在资源里 ---
        Path overlayPng = Path.of("src", "main", "resources", "assets", "abyssalcraft", "textures", "model",
                "omothol_portal.png");
        if (!Files.exists(overlayPng)) {
            overlayPng = Path.of("..", "src", "main", "resources", "assets", "abyssalcraft", "textures", "model",
                    "omothol_portal.png");
        }
        check("omothol_portal.png exists", Files.exists(overlayPng), "missing");

        log("===== checked=" + OK[0] + " diff=" + BAD[0] + " =====");
    }

    private static void checkColor(ResourceLocation dimension, int red, int green, int blue) {
        DimensionData data = DimensionDataRegistry.instance().getDataForDim(dimension);
        if (data == null) {
            check("color " + dimension, false, "no data");
            return;
        }
        check("color " + dimension.getPath(),
                data.getR() == red && data.getG() == green && data.getB() == blue,
                data.getR() + "," + data.getG() + "," + data.getB());
    }

    private static void check(String name, boolean ok, String actual) {
        if (ok) {
            OK[0]++;
        } else {
            BAD[0]++;
            log("[DIFF] " + name + " actual=" + actual);
        }
    }

    private static void log(String message) {
        System.out.println("[T105] " + message);
    }
}
