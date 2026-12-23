package com.shinoow.abyssalcraft.common.debug;

import java.util.List;

import com.shinoow.abyssalcraft.AbyssalCraft;
import com.shinoow.abyssalcraft.api.dimension.DimensionData;
import com.shinoow.abyssalcraft.api.dimension.DimensionDataRegistry;
import com.shinoow.abyssalcraft.common.world.ACDimensionData;
import com.shinoow.abyssalcraft.common.world.ACDimensionIds;
import com.shinoow.abyssalcraft.config.ACConfig;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

/**
 * 首门维度配置（{@code first_portal_dimension}）接进维度数据表的自检
 * （{@code -Pdimension101probe=true}）。
 *
 * <p>原作 {@code WorldHandler#preInit} 第 93–136 行：</p>
 * <ul>
 *   <li>深渊荒原的连通维度第一条就是 {@code ACConfig.startDimension}（默认 0 = 主世界）；</li>
 *   <li>主世界只在 {@code startDimension == 0} 时额外连荒原；</li>
 *   <li>{@code startDimension != 0} 时，把它本身注册成 gatewayKey 0 的维度，颜色取配置；</li>
 *   <li>{@code CommonProxy} 53–54：{@code startDimension != 0} 时给它书等级 0 与配置里的名字。</li>
 * </ul>
 */
@EventBusSubscriber(modid = AbyssalCraft.MOD_ID, value = net.neoforged.api.distmarker.Dist.DEDICATED_SERVER)
public final class Dimension101Probe {

    private static final boolean ENABLED = Boolean.getBoolean("abyssalcraft.dimension101probe");

    private static int checked;
    private static int diff;

    private Dimension101Probe() {}

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        if (!ENABLED) {
            return;
        }
        MinecraftServer server = event.getServer();
        DimensionDataRegistry reg = DimensionDataRegistry.instance();

        // 1) id → 维度 的映射（1.21 只认原版三个值）
        check("0 -> 主世界", Level.OVERWORLD.location().equals(ACDimensionData.startDimensionLocation(0)),
                String.valueOf(ACDimensionData.startDimensionLocation(0)));
        check("-1 -> 下界", Level.NETHER.location().equals(ACDimensionData.startDimensionLocation(-1)),
                String.valueOf(ACDimensionData.startDimensionLocation(-1)));
        check("1 -> 末地", Level.END.location().equals(ACDimensionData.startDimensionLocation(1)),
                String.valueOf(ACDimensionData.startDimensionLocation(1)));
        check("5 -> null", ACDimensionData.startDimensionLocation(5) == null, "null 期望");

        // 2) 默认配置读到的值与原作默认一致
        check("默认首门维度=0", ACConfig.firstPortalDimension() == 0,
                String.valueOf(ACConfig.firstPortalDimension()));
        check("默认首发颜色=255,255,255",
                java.util.Arrays.equals(new int[] {255, 255, 255}, ACConfig.firstPortalDimensionColors()),
                java.util.Arrays.toString(ACConfig.firstPortalDimensionColors()));
        check("默认首发名", "[INSERT NAME HERE]".equals(ACConfig.firstPortalDimensionName()),
                ACConfig.firstPortalDimensionName());

        // 3) 默认配置下的连通表
        DimensionData wasteland = reg.getDataForDim(ACDimensionIds.ABYSSAL_WASTELAND.location());
        java.util.Collection<ResourceLocation> wastelandConnected = wasteland == null
                ? List.<ResourceLocation> of() : wasteland.getConnectedDimensions();
        check("荒原连通数=2", wastelandConnected.size() == 2, String.valueOf(wastelandConnected.size()));
        // 连通是无向关系（原作用 Set 语义），只核对成员，不核对插入顺序。
        check("荒原含主世界", wastelandConnected.contains(Level.OVERWORLD.location()),
                String.valueOf(wastelandConnected));
        check("荒原含恐惧之地", wastelandConnected.contains(ACDimensionIds.DREADLANDS.location()),
                String.valueOf(wastelandConnected));

        DimensionData overworld = reg.getDataForDim(Level.OVERWORLD.location());
        java.util.Collection<ResourceLocation> overworldConnected = overworld == null
                ? List.<ResourceLocation> of() : overworld.getConnectedDimensions();
        check("主世界连通数=3", overworldConnected.size() == 3, String.valueOf(overworldConnected.size()));
        check("主世界含下界", overworldConnected.contains(Level.NETHER.location()), String.valueOf(overworldConnected));
        check("主世界含末地", overworldConnected.contains(Level.END.location()), String.valueOf(overworldConnected));
        check("主世界含荒原（首门=0 时）",
                overworldConnected.contains(ACDimensionIds.ABYSSAL_WASTELAND.location()),
                String.valueOf(overworldConnected));

        // 4) 荒原 gatewayKey 0、书等级 1 不受首门配置影响
        check("荒原 gatewayKey=0", wasteland != null && wasteland.getGatewayKey() == 0,
                wasteland == null ? "null" : String.valueOf(wasteland.getGatewayKey()));

        AbyssalCraft.LOGGER.info("[T101] checked={} diff={}", checked, diff);
        server.halt(false);
    }

    private static void check(String label, boolean ok, String actual) {
        checked++;
        if (!ok) {
            diff++;
            AbyssalCraft.LOGGER.warn("[T101] DIFF {} 实际={}", label, actual);
        }
    }
}
