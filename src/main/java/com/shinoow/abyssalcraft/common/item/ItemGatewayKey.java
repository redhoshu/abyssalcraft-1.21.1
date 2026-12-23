package com.shinoow.abyssalcraft.common.item;

import com.shinoow.abyssalcraft.common.world.ACDimensionIds;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;

/**
 * 界门钥匙 / 传送门安置器（原作 {@code common/items/ItemGatewayKey}）。
 * <p>
 * 原作钥匙带 {@code keyType}：只有 {@code keyType == 3} 的钥匙能开关传送门锚点；
 * 可切换的维度也按 {@code DimensionData.getGatewayKey() <= keyType} 过滤。
 * 本类保留同样语义，并把目标维度存在物品的自定义数据 {@code Dimension} 里。
 */
public class ItemGatewayKey extends Item {

    /**
     * 全部可切换的维度，取自维度数据表的<b>注册顺序</b>（原作 {@code DimensionDataRegistry#getDimensions}）。
     * <p>
     * 顺序即：荒原 → 恐惧之地 → 奥穆索 → 黑暗领域 → 主世界 → 下界 → 末地（vanilla_handling 开启时）。
     */
    public static List<ResourceKey<Level>> allDimensions() {
        return com.shinoow.abyssalcraft.api.dimension.DimensionDataRegistry.instance().getDimensions().stream()
                .map(d -> ResourceKey.create(net.minecraft.core.registries.Registries.DIMENSION, d.getId()))
                .toList();
    }

    /** 这把钥匙能切换到的维度（原作按 {@code getGatewayKey() <= keyType} 过滤注册表）。 */
    public static List<ResourceKey<Level>> reachable(ItemStack stack) {
        int tier = stack.getItem() instanceof ItemGatewayKey key ? key.keyType : 0;
        return com.shinoow.abyssalcraft.api.dimension.DimensionDataRegistry.instance().getDimensions().stream()
                .filter(d -> d.getGatewayKey() <= tier)
                .map(d -> ResourceKey.create(net.minecraft.core.registries.Registries.DIMENSION, d.getId()))
                .toList();
    }

    private static final String DIMENSION = "Dimension";

    private final int keyType;

    public ItemGatewayKey(Properties properties, int keyType) {
        super(properties);
        this.keyType = keyType;
    }

    /** 原作 {@code getKeyType()}。 */
    public int getKeyType() {
        return keyType;
    }

    /** 钥匙上记着的目标维度；原作默认 NBT 为 0，也就是主世界。 */
    public static ResourceKey<Level> targetOf(ItemStack stack, ResourceKey<Level> from) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        if (data != null) {
            CompoundTag tag = data.copyTag();
            if (tag.contains(DIMENSION)) {
                ResourceLocation id = ResourceLocation.tryParse(tag.getString(DIMENSION));
                if (id != null) {
                    return ResourceKey.create(net.minecraft.core.registries.Registries.DIMENSION, id);
                }
            }
        }
        return Level.OVERWORLD;
    }

    public static void setTarget(ItemStack stack, ResourceKey<Level> dimension) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        CompoundTag tag = data == null ? new CompoundTag() : data.copyTag();
        tag.putString(DIMENSION, dimension.location().toString());
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
    }

    /** 维度名的语言键（回退用；优先走维度数据表里的注册名）。 */
    public static String dimensionKey(ResourceKey<Level> dimension) {
        return "dimension." + dimension.location().getNamespace() + "." + dimension.location().getPath();
    }

    /** 维度显示名：优先维度数据表注册名，退化到 {@code dimension.<ns>.<path>}。 */
    public static Component dimensionName(ResourceKey<Level> dimension) {
        ResourceLocation id = dimension.location();
        if (com.shinoow.abyssalcraft.api.dimension.DimensionDataRegistry.instance().hasDimensionName(id)) {
            return com.shinoow.abyssalcraft.common.world.ACDimensionData.displayName(id);
        }
        return Component.translatable(dimensionKey(dimension));
    }

    /**
     * 在当前维度能不能用这把钥匙（原作 {@code ItemGatewayKey#areDimensionsCompatible} +
     * {@code RitualRegistry#canPerformAction(currDim, 4)}）。
     * <p>
     * 三条都要过：目标不等于当前维度、目标在钥匙可达范围内、当前维度在这套维度体系里注册过
     * （{@code canPerformAction(dim, 4)} 对未注册维度返回 false）。
     */
    public static boolean reachableFromHere(ItemStack stack, Level level) {
        ResourceKey<Level> target = targetOf(stack, level.dimension());
        return !target.equals(level.dimension())
                && reachable(stack).contains(target)
                && com.shinoow.abyssalcraft.api.ritual.RitualRegistry.instance()
                        .canPerformAction(level.dimension().location(), 4);
    }

    /** 原作按 keyType 给名字上色：1 深红、2 蓝。 */
    @Override
    public Component getName(ItemStack stack) {
        return switch (keyType) {
            case 1 -> super.getName(stack).copy().withStyle(ChatFormatting.DARK_RED);
            case 2 -> super.getName(stack).copy().withStyle(ChatFormatting.BLUE);
            default -> super.getName(stack);
        };
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide) {
            List<ResourceKey<Level>> allowed = reachable(stack);
            if (allowed.isEmpty()) {
                return InteractionResultHolder.fail(stack);
            }
            // 原作：右键往后切一个维度，潜行右键往前切。
            int index = allowed.indexOf(targetOf(stack, level.dimension()));
            if (index < 0) {
                index = 0;
            }
            int step = player.isShiftKeyDown() ? -1 : 1;
            ResourceKey<Level> chosen = allowed.get(Math.floorMod(index + step, allowed.size()));
            setTarget(stack, chosen);
            player.displayClientMessage(dimensionName(chosen), true);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        // 原作 ItemGatewayKey#addInformation 五行全部默认色，且维度行无条件打印。
        tooltip.add(Component.translatable("tooltip.tiereditem.tier", keyType));
        tooltip.add(Component.translatable("tooltip.portalplacer.1"));
        tooltip.add(Component.translatable("tooltip.portalplacer.2"));
        ResourceKey<Level> target = targetOf(stack,
                context.level() != null ? context.level().dimension() : Level.OVERWORLD);
        tooltip.add(Component.translatable("tooltip.portalplacer.3", dimensionName(target)));
        if (context.level() != null && !reachableFromHere(stack, context.level())) {
            tooltip.add(Component.translatable("tooltip.portalplacer.4")
                    .withStyle(ChatFormatting.DARK_RED, ChatFormatting.ITALIC));
        }
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return true;
    }
}
