package com.shinoow.abyssalcraft.common.world;

import com.shinoow.abyssalcraft.api.dimension.DimensionData;
import com.shinoow.abyssalcraft.api.dimension.DimensionDataRegistry;
import com.shinoow.abyssalcraft.api.ritual.RitualRegistry;
import com.shinoow.abyssalcraft.config.ACConfig;
import com.shinoow.abyssalcraft.registry.ACEntities;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

/**
 * 维度数据与「维度 → 最低死灵之书等级」表（原作 {@code WorldHandler#preInit} + {@code CommonProxy}）。
 * <p>
 * 注册顺序必须与原作一致，因为界门钥匙靠 {@code getDimensions()} 的<b>列表顺序</b>循环切换：
 * 荒原 → 恐惧之地 → 奥穆索 → 黑暗领域 → 主世界 → [可选首发维度] → 下界 → 末地。
 * <p>
 * 书等级表（原作 {@code addDimensionToBookTypeAndName}）：
 * 主世界 0、荒原 1、恐惧之地 2、奥穆索 3、黑暗领域 0、下界 0、末地 0。
 */
public final class ACDimensionData {

    public static final ResourceLocation OVERWORLD = Level.OVERWORLD.location();
    public static final ResourceLocation NETHER = Level.NETHER.location();
    public static final ResourceLocation END = Level.END.location();

    private ACDimensionData() {}

    public static void init() {
        DimensionDataRegistry reg = DimensionDataRegistry.instance();

        // 首门维度（原作 startDimension）：1.21 没有数字维度 id，只认原版三个值，其它值按 0 处理。
        int startId = ACConfig.firstPortalDimension();
        ResourceLocation startDim = startDimensionLocation(startId);
        if (startDim == null) {
            com.shinoow.abyssalcraft.AbyssalCraft.LOGGER.warn(
                    "First Portal Dimension {} 无法映射到 1.21 的维度（只支持 0=主世界 / -1=下界 / 1=末地），按 0 处理",
                    startId);
            startId = 0;
            startDim = OVERWORLD;
        }

        // ------------------------------ DimensionData（原作 WorldHandler 第 93–148 行）
        reg.registerDimensionData(new DimensionData.Builder(ACDimensionIds.ABYSSAL_WASTELAND.location())
                .addConnectedDimension(startDim)
                .addConnectedDimension(ACDimensionIds.DREADLANDS.location())
                .setColor(0, 255, 0)
                .setGatewayKey(0)
                .setMob(ACEntities.ABYSSAL_ZOMBIE.get())
                .build());

        reg.registerDimensionData(new DimensionData.Builder(ACDimensionIds.DREADLANDS.location())
                .addConnectedDimension(ACDimensionIds.ABYSSAL_WASTELAND.location())
                .addConnectedDimension(ACDimensionIds.OMOTHOL.location())
                .setColor(255, 0, 0)
                .setGatewayKey(1)
                .setMob(ACEntities.DREADLING.get())
                .build());

        reg.registerDimensionData(new DimensionData.Builder(ACDimensionIds.OMOTHOL.location())
                .addConnectedDimension(ACDimensionIds.DARK_REALM.location())
                .addConnectedDimension(ACDimensionIds.DREADLANDS.location())
                .setColor(0, 255, 255)
                .setGatewayKey(2)
                .setMob(ACEntities.GATEKEEPER_MINION.get())
                .setOverlay(ResourceLocation.fromNamespaceAndPath("abyssalcraft", "textures/model/omothol_portal.png"))
                .build());

        reg.registerDimensionData(new DimensionData.Builder(ACDimensionIds.DARK_REALM.location())
                .addConnectedDimension(ACDimensionIds.OMOTHOL.location())
                .setColor(0, 0, 0)
                .setGatewayKey(2)
                .setMob(ACEntities.SHADOW_MONSTER.get())
                .build());

        // 主世界默认连下界 + 末地；原作只在「First Portal Dimension == 0」（默认值）时额外连荒原。
        DimensionData.Builder overworld = new DimensionData.Builder(OVERWORLD)
                .addConnectedDimension(NETHER)
                .addConnectedDimension(END)
                .setColor(0, 0, 255)
                .setGatewayKey(0);
        if (startId == 0) {
            overworld.addConnectedDimension(ACDimensionIds.ABYSSAL_WASTELAND.location());
        }
        reg.registerDimensionData(overworld.build());

        // 原作第 130–136 行：First Portal Dimension 非 0 时，把它本身注册成 gatewayKey 0 的维度。
        if (startId != 0) {
            int[] color = ACConfig.firstPortalDimensionColors();
            reg.registerDimensionData(new DimensionData.Builder(startDim)
                    .setColor(color[0], color[1], color[2])
                    .setGatewayKey(0)
                    .build());
        }

        // 原作 vanilla_handling（默认 true）：下界/末地也接入钥匙与仪式体系。
        if (ACConfig.vanillaHandling()) {
            reg.registerDimensionData(new DimensionData.Builder(NETHER)
                    .setColor(252, 87, 0)
                    .setGatewayKey(0)
                    .setMob(EntityType.ZOMBIFIED_PIGLIN)
                    .build());
            reg.registerDimensionData(new DimensionData.Builder(END)
                    .setColor(204, 0, 250)
                    .setGatewayKey(0)
                    .build());
        }

        // ------------------------------ 维度 → 最低书等级 + 维度名（原作 CommonProxy 第 46–52 行）
        RitualRegistry rituals = RitualRegistry.instance();
        rituals.addDimensionToBookTypeAndName(OVERWORLD, 0, "necronomicon.information.overworld.title");
        rituals.addDimensionToBookTypeAndName(ACDimensionIds.ABYSSAL_WASTELAND.location(), 1,
                "necronomicon.information.abyssal.title");
        rituals.addDimensionToBookTypeAndName(ACDimensionIds.DREADLANDS.location(), 2,
                "necronomicon.information.dreadlands.title");
        rituals.addDimensionToBookTypeAndName(ACDimensionIds.OMOTHOL.location(), 3,
                "necronomicon.information.omothol.title");
        rituals.addDimensionToBookTypeAndName(ACDimensionIds.DARK_REALM.location(), 0,
                "necronomicon.information.darkrealm.title");

        if (ACConfig.vanillaHandling()) {
            // 原作 "label.misc.nether" / "advancements.end.root.title"，前者本仓没有同值键，
            // 用 vanilla 自带且同文本的 "advancements.nether.root.title" 代替。
            rituals.addDimensionToBookTypeAndName(NETHER, 0, "advancements.nether.root.title");
            rituals.addDimensionToBookTypeAndName(END, 0, "advancements.end.root.title");
        }

        // 原作 CommonProxy 第 53–54 行：首发维度非主世界时，给它书等级 0 与配置里的名字。
        if (startId != 0) {
            rituals.addDimensionToBookTypeAndName(startDim, 0, ACConfig.firstPortalDimensionName());
        }
    }

    /**
     * 配置里的首门维度 id → 维度 id。1.21 没有数字维度 id，只认 0=主世界 / -1=下界 / 1=末地。
     *
     * @return 无法映射时返回 {@code null}
     */
    public static ResourceLocation startDimensionLocation(int id) {
        return switch (id) {
            case 0 -> OVERWORLD;
            case -1 -> NETHER;
            case 1 -> END;
            default -> null;
        };
    }

    /** 维度显示名；未注册时按原作退化成 {@code "DIM"+id}。 */
    public static net.minecraft.network.chat.Component displayName(ResourceLocation dim) {
        DimensionDataRegistry reg = DimensionDataRegistry.instance();
        String name = reg.getDimensionName(dim);
        return reg.hasDimensionName(dim)
                ? net.minecraft.network.chat.Component.translatable(name)
                : net.minecraft.network.chat.Component.literal(name);
    }
}
