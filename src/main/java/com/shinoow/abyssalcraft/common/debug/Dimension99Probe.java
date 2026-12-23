package com.shinoow.abyssalcraft.common.debug;

import com.shinoow.abyssalcraft.api.dimension.DimensionData;
import com.shinoow.abyssalcraft.api.dimension.DimensionDataRegistry;
import com.shinoow.abyssalcraft.api.ritual.RitualRegistry;
import com.shinoow.abyssalcraft.common.item.ItemGatewayKey;
import com.shinoow.abyssalcraft.common.world.ACDimensionData;
import com.shinoow.abyssalcraft.common.world.ACDimensionIds;
import com.shinoow.abyssalcraft.registry.ACEntities;
import com.shinoow.abyssalcraft.registry.ACItems;

import java.util.List;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

/**
 * 第 99 批探针（{@code -Pdimension99probe=true}）：维度数据表 + 维度动作表。
 * <p>
 * 对应原作 {@code WorldHandler#preInit}、{@code CommonProxy} 的
 * {@code addDimensionToBookTypeAndName}、{@code DimensionDataRegistry}、{@code RitualRegistry#canPerformAction}。
 */
@EventBusSubscriber
public final class Dimension99Probe {

    private static final int[] OK = {0};
    private static final int[] BAD = {0};
    private static final String TAG = "[T99] ";

    private static final ResourceLocation AW = ACDimensionIds.ABYSSAL_WASTELAND.location();
    private static final ResourceLocation DL = ACDimensionIds.DREADLANDS.location();
    private static final ResourceLocation OM = ACDimensionIds.OMOTHOL.location();
    private static final ResourceLocation DR = ACDimensionIds.DARK_REALM.location();
    private static final ResourceLocation OW = Level.OVERWORLD.location();
    private static final ResourceLocation NE = Level.NETHER.location();
    private static final ResourceLocation EN = Level.END.location();

    private Dimension99Probe() {}

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        if (!Boolean.getBoolean("abyssalcraft.dimension99probe")) {
            return;
        }

        registrationOrder();
        gatewayKeys();
        bookTypes();
        validBookType();
        names();
        connectivity();
        overrides();
        removal();
        keys();

        System.out.println(TAG + "===== checked=" + OK[0] + " diff=" + BAD[0] + " =====");
    }

    // ------------------------------------------------------------ 1. 注册顺序

    private static void registrationOrder() {
        List<DimensionData> dims = DimensionDataRegistry.instance().getDimensions();
        check("dimension count = 7", dims.size() == 7, "size=" + dims.size());
        if (dims.size() != 7) {
            return;
        }
        // 原作 WorldHandler 注册顺序：荒原、恐惧之地、奥穆索、黑暗领域、主世界、下界、末地
        check("order 0 abyssal_wasteland", dims.get(0).getId().equals(AW), dims.get(0).getId().toString());
        check("order 1 dreadlands", dims.get(1).getId().equals(DL), dims.get(1).getId().toString());
        check("order 2 omothol", dims.get(2).getId().equals(OM), dims.get(2).getId().toString());
        check("order 3 dark_realm", dims.get(3).getId().equals(DR), dims.get(3).getId().toString());
        check("order 4 overworld", dims.get(4).getId().equals(OW), dims.get(4).getId().toString());
        check("order 5 nether", dims.get(5).getId().equals(NE), dims.get(5).getId().toString());
        check("order 6 end", dims.get(6).getId().equals(EN), dims.get(6).getId().toString());
    }

    // ------------------------------------------------------------ 2. 钥匙等级 / 颜色 / 怪物

    private static void gatewayKeys() {
        DimensionDataRegistry reg = DimensionDataRegistry.instance();
        check("aw key 0", reg.getDataForDim(AW).getGatewayKey() == 0, "not 0");
        check("dl key 1", reg.getDataForDim(DL).getGatewayKey() == 1, "not 1");
        check("om key 2", reg.getDataForDim(OM).getGatewayKey() == 2, "not 2");
        check("dr key 2", reg.getDataForDim(DR).getGatewayKey() == 2, "not 2");
        check("ow key 0", reg.getDataForDim(OW).getGatewayKey() == 0, "not 0");
        check("ne key 0", reg.getDataForDim(NE).getGatewayKey() == 0, "not 0");
        check("en key 0", reg.getDataForDim(EN).getGatewayKey() == 0, "not 0");

        DimensionData aw = reg.getDataForDim(AW);
        check("aw color 0,255,0", aw.getR() == 0 && aw.getG() == 255 && aw.getB() == 0,
                aw.getR() + "," + aw.getG() + "," + aw.getB());
        DimensionData dl = reg.getDataForDim(DL);
        check("dl color 255,0,0", dl.getR() == 255 && dl.getG() == 0 && dl.getB() == 0,
                dl.getR() + "," + dl.getG() + "," + dl.getB());
        DimensionData om = reg.getDataForDim(OM);
        check("om color 0,255,255", om.getR() == 0 && om.getG() == 255 && om.getB() == 255,
                om.getR() + "," + om.getG() + "," + om.getB());
        DimensionData dr = reg.getDataForDim(DR);
        check("dr color 0,0,0", dr.getR() == 0 && dr.getG() == 0 && dr.getB() == 0,
                dr.getR() + "," + dr.getG() + "," + dr.getB());
        DimensionData ne = reg.getDataForDim(NE);
        check("ne color 252,87,0", ne.getR() == 252 && ne.getG() == 87 && ne.getB() == 0,
                ne.getR() + "," + ne.getG() + "," + ne.getB());

        check("aw mob abyssal_zombie", aw.getMobType() == ACEntities.ABYSSAL_ZOMBIE.get(), "other mob");
        check("dl mob dreadling", dl.getMobType() == ACEntities.DREADLING.get(), "other mob");
        check("om mob gatekeeper_minion", om.getMobType() == ACEntities.GATEKEEPER_MINION.get(), "other mob");
        check("dr mob shadow_monster", dr.getMobType() == ACEntities.SHADOW_MONSTER.get(), "other mob");
        check("ne mob zombified_piglin", ne.getMobType() == EntityType.ZOMBIFIED_PIGLIN, "other mob");
        check("en mob null", reg.getDataForDim(EN).getMobType() == null, "not null");
        check("ow mob null", reg.getDataForDim(OW).getMobType() == null, "not null");
        check("om overlay", om.getOverlay() != null
                && om.getOverlay().getPath().equals("textures/model/omothol_portal.png"),
                String.valueOf(om.getOverlay()));
    }

    // ------------------------------------------------------------ 3. 书等级表

    private static void bookTypes() {
        RitualRegistry r = RitualRegistry.instance();
        check("ow requires 0", r.getRequiredBookType(OW) == 0, "=" + r.getRequiredBookType(OW));
        check("aw requires 1", r.getRequiredBookType(AW) == 1, "=" + r.getRequiredBookType(AW));
        check("dl requires 2", r.getRequiredBookType(DL) == 2, "=" + r.getRequiredBookType(DL));
        check("om requires 3", r.getRequiredBookType(OM) == 3, "=" + r.getRequiredBookType(OM));
        check("dr requires 0", r.getRequiredBookType(DR) == 0, "=" + r.getRequiredBookType(DR));
        check("ne requires 0", r.getRequiredBookType(NE) == 0, "=" + r.getRequiredBookType(NE));
        check("en requires 0", r.getRequiredBookType(EN) == 0, "=" + r.getRequiredBookType(EN));

        // 奥穆索：普通死灵之书（0）不行，奥穆索之书（3）/深渊魔典（4）可以
        check("om rejects book 0", !r.canPerformAction(OM, 0), "allowed");
        check("om rejects book 2", !r.canPerformAction(OM, 2), "allowed");
        check("om allows book 3", r.canPerformAction(OM, 3), "rejected");
        check("om allows book 4", r.canPerformAction(OM, 4), "rejected");
        // 主世界：任何书都行
        check("ow allows book 0", r.canPerformAction(OW, 0), "rejected");
        // 荒原：1 级以上
        check("aw rejects book 0", !r.canPerformAction(AW, 0), "allowed");
        check("aw allows book 1", r.canPerformAction(AW, 1), "rejected");
        // 黑暗领域：0 就够
        check("dr allows book 0", r.canPerformAction(DR, 0), "rejected");

        // 未注册维度：任何书都不行（NO_BOOKTYPE = 5），这也是原作「传送门只支持这些维度」的判据
        ResourceLocation unknown = ResourceLocation.fromNamespaceAndPath("minecraft", "the_moon");
        check("unknown requires NO_BOOKTYPE", r.getRequiredBookType(unknown) == RitualRegistry.NO_BOOKTYPE,
                "=" + r.getRequiredBookType(unknown));
        check("unknown rejects book 0", !r.canPerformAction(unknown, 0), "allowed");
        check("unknown rejects book 4", !r.canPerformAction(unknown, 4), "allowed");

        // sameBookType 要求正好相等
        check("om sameBookType 3", r.sameBookType(OM, 3), "false");
        check("om not sameBookType 4", !r.sameBookType(OM, 4), "true");
    }

    private static void validBookType() {
        check("valid 0", RitualRegistry.validBookType(0), "false");
        check("valid 4", RitualRegistry.validBookType(4), "false");
        check("invalid -1", !RitualRegistry.validBookType(-1), "true");
        check("invalid 5", !RitualRegistry.validBookType(5), "true");
        // 非法书等级一律拒绝
        check("canPerformAction -1", !RitualRegistry.instance().canPerformAction(OW, -1), "allowed");
        check("canPerformAction 5", !RitualRegistry.instance().canPerformAction(OW, 5), "allowed");
    }

    // ------------------------------------------------------------ 4. 维度名

    private static void names() {
        DimensionDataRegistry reg = DimensionDataRegistry.instance();
        check("ow name", "necronomicon.information.overworld.title".equals(reg.getDimensionName(OW)),
                reg.getDimensionName(OW));
        check("aw name", "necronomicon.information.abyssal.title".equals(reg.getDimensionName(AW)),
                reg.getDimensionName(AW));
        check("om name", "necronomicon.information.omothol.title".equals(reg.getDimensionName(OM)),
                reg.getDimensionName(OM));
        // 未注册维度退化成 "DIM"+id，并写回表里（原作行为）
        ResourceLocation unknown = ResourceLocation.fromNamespaceAndPath("minecraft", "the_moon");
        String n1 = reg.getDimensionName(unknown);
        check("unknown name DIM prefix", n1.startsWith("DIM"), n1);
        check("unknown name written back", reg.hasDimensionName(unknown), "not written back");
        check("unknown name stable", n1.equals(reg.getDimensionName(unknown)), "changed");
    }

    // ------------------------------------------------------------ 5. 连通性

    private static void connectivity() {
        DimensionDataRegistry reg = DimensionDataRegistry.instance();
        check("ow<->aw connected", reg.areDimensionsConnected(OW, AW, 0), "not connected");
        check("aw<->ow connected", reg.areDimensionsConnected(AW, OW, 0), "not connected");
        check("aw<->dl connected", reg.areDimensionsConnected(AW, DL, 1), "not connected");
        check("dl<->om connected", reg.areDimensionsConnected(DL, OM, 2), "not connected");
        check("om<->dr connected", reg.areDimensionsConnected(OM, DR, 2), "not connected");
        check("ow<->ne connected", reg.areDimensionsConnected(OW, NE, 0), "not connected");
        check("ow<->en connected", reg.areDimensionsConnected(OW, EN, 0), "not connected");
        // 两端都没互相连的维度对不成立
        check("ow<->dl not connected", !reg.areDimensionsConnected(OW, DL, 0), "connected");
        check("aw<->om not connected", !reg.areDimensionsConnected(AW, OM, 2), "connected");
        // 都没注册 → false
        ResourceLocation unknown = ResourceLocation.fromNamespaceAndPath("minecraft", "the_moon");
        check("unknown<->unknown false", !reg.areDimensionsConnected(unknown, unknown, 3), "true");
    }

    // ------------------------------------------------------------ 6. 钥匙覆写

    private static void overrides() {
        DimensionDataRegistry reg = DimensionDataRegistry.instance();
        // 至少一方在维度数据表里注册过，否则原作 areDimensionsConnected 直接 return false，覆写表根本读不到。
        ResourceLocation a = Level.OVERWORLD.location();
        ResourceLocation b = ResourceLocation.fromNamespaceAndPath("abyssalcraft", "probe_b");

        // 覆写 0 级钥匙：只对 key >= 0 生效
        reg.addGatewayKeyOverride(0, a, b);
        check("override at key 0", reg.areDimensionsConnected(a, b, 0), "not connected");
        check("override reversed", reg.areDimensionsConnected(b, a, 0), "not connected");

        ResourceLocation c = Level.OVERWORLD.location();
        ResourceLocation d = ResourceLocation.fromNamespaceAndPath("abyssalcraft", "probe_d");
        // 覆写 2 级钥匙：1 级钥匙不生效，2/3 级生效（累积语义）
        reg.addGatewayKeyOverride(2, c, d);
        check("override2 not at key 1", !reg.areDimensionsConnected(c, d, 1), "connected");
        check("override2 at key 2", reg.areDimensionsConnected(c, d, 2), "not connected");
        check("override2 at key 3", reg.areDimensionsConnected(c, d, 3), "not connected");
        // 低等级覆写在更高等级钥匙上依然有效（累加）
        check("override0 still at key 3", reg.areDimensionsConnected(a, b, 3), "not connected");
        // 越界 key 会被 clamp 到 0..3
        check("override clamp low", reg.areDimensionsConnected(a, b, -5), "not connected");
        check("override clamp high", reg.areDimensionsConnected(c, d, 99), "not connected");
    }

    // ------------------------------------------------------------ 7. 移除维度

    private static void removal() {
        DimensionDataRegistry reg = DimensionDataRegistry.instance();
        ResourceLocation tmp = ResourceLocation.fromNamespaceAndPath("abyssalcraft", "probe_tmp");
        reg.registerDimensionData(new DimensionData.Builder(tmp)
                .addConnectedDimension(OW)
                .setColor(9, 9, 9)
                .setGatewayKey(2)
                .build());
        check("tmp registered", reg.getDataForDim(tmp) != null, "missing");
        reg.removeDimensionData(tmp);
        check("tmp removed", reg.getDataForDim(tmp) == null, "still there");
        // 别的维度对它的引用被清掉（主世界原本没连 tmp，这里验证方法不炸且表没被改坏）
        check("ow still connected to aw", reg.areDimensionsConnected(OW, AW, 0), "lost connectivity");
        check("dimension count back to 7", reg.getDimensions().size() == 7,
                "size=" + reg.getDimensions().size());
    }

    // ------------------------------------------------------------ 8. 钥匙可达列表

    private static void keys() {
        ItemStack key0 = new ItemStack(ACItems.GATEWAY_KEY.get());
        ItemStack key1 = new ItemStack(ACItems.GATEWAY_KEY_DREADLANDS.get());
        ItemStack key2 = new ItemStack(ACItems.GATEWAY_KEY_OMOTHOL.get());

        List<ResourceLocation> r0 = ItemGatewayKey.reachable(key0).stream().map(k -> k.location()).toList();
        List<ResourceLocation> r1 = ItemGatewayKey.reachable(key1).stream().map(k -> k.location()).toList();
        List<ResourceLocation> r2 = ItemGatewayKey.reachable(key2).stream().map(k -> k.location()).toList();

        // 0 级钥匙：荒原、主世界、下界、末地（注册顺序）
        check("key0 size 4", r0.size() == 4, "size=" + r0.size());
        check("key0 order", r0.containsAll(List.of(AW, OW, NE, EN)), r0.toString());
        // 1 级钥匙：多一个恐惧之地
        check("key1 size 5", r1.size() == 5, "size=" + r1.size());
        check("key1 has dreadlands", r1.contains(DL), r1.toString());
        // 2 级钥匙：再多个奥穆索与黑暗领域
        check("key2 size 7", r2.size() == 7, "size=" + r2.size());
        check("key2 has omothol", r2.contains(OM), r2.toString());
        check("key2 has dark_realm", r2.contains(DR), r2.toString());

        // 法杖走全部维度（不过滤 key）
        check("allDimensions size 7", ItemGatewayKey.allDimensions().size() == 7,
                "size=" + ItemGatewayKey.allDimensions().size());
    }

    // ------------------------------------------------------------ 工具

    private static void check(String name, boolean ok, String actual) {
        if (ok) {
            OK[0]++;
        } else {
            BAD[0]++;
            System.out.println(TAG + "[DIFF] " + name + " actual=" + actual);
        }
    }
}
