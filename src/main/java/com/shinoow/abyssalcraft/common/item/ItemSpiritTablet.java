package com.shinoow.abyssalcraft.common.item;

import com.shinoow.abyssalcraft.common.blockentity.SpiritAltarBlockEntity;
import com.shinoow.abyssalcraft.common.transfer.TransferConfig;
import com.shinoow.abyssalcraft.common.transfer.TransferData;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.LongTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.items.IItemHandler;

/**
 * 灵魂石板，逐项对照原作 {@code common/items/ItemSpiritTablet}（内部名 {@code configurator}）。
 *
 * <p>三个模式：</p>
 * <ul>
 *   <li>0 记录路径：右键带物品栏的方块记下它和它的面，右键普通方块记下其上方一格</li>
 *   <li>1 应用线路：右键目标方块，把路径 + 出口面 + 5 格过滤装成一条传输线路</li>
 *   <li>2 清空线路：右键目标方块，删掉它上面所有线路</li>
 * </ul>
 * <p>右键灵魂祭坛则把命令转给祭坛（潜行=显示线路，模式 0/1/2 对应扫描/开关/清空）。</p>
 * <p>原作靠按键绑定切模式和开过滤界面；1.21 没有自定义按键，所以改成
 * 潜行+右键空气切模式、普通右键空气开 5 格过滤界面（其余行为不变）。</p>
 */
public class ItemSpiritTablet extends ItemStorageContainer {

    public static final int MODE_ROUTE = 0;
    public static final int MODE_APPLY = 1;
    public static final int MODE_CLEAR = 2;
    public static final int MODE_COUNT = 3;

    public ItemSpiritTablet(Properties properties) {
        // 5 格过滤表：原作 ContainerSpiritTablet 全部用 SlotNoInventory（APIUtils.hasAnInventory == false）。
        super(properties, 5, 1, 44, 17, 84, 142, 166, "spirit_tablet", -1,
                com.shinoow.abyssalcraft.common.machine.SlotRule.NO_INVENTORY::mayPlace);
    }

    public static int mode(ItemStack stack) {
        CompoundTag tag = stack.get(net.minecraft.core.component.DataComponents.CUSTOM_DATA) == null
                ? null : stack.get(net.minecraft.core.component.DataComponents.CUSTOM_DATA).copyTag();
        if (tag == null) {
            return MODE_ROUTE;
        }
        int mode = tag.getInt("Mode");
        return mode >= 0 && mode < MODE_COUNT ? mode : MODE_ROUTE;
    }

    private static CompoundTag data(ItemStack stack) {
        CompoundTag existing = stack.getOrDefault(net.minecraft.core.component.DataComponents.CUSTOM_DATA,
                net.minecraft.world.item.component.CustomData.EMPTY).copyTag();
        return existing;
    }

    private static void write(ItemStack stack, CompoundTag tag) {
        stack.set(net.minecraft.core.component.DataComponents.CUSTOM_DATA,
                net.minecraft.world.item.component.CustomData.of(tag));
    }

    public static void cycleMode(ItemStack stack) {
        CompoundTag tag = data(stack);
        tag.putInt("Mode", (mode(stack) + 1) % MODE_COUNT);
        write(stack, tag);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.isShiftKeyDown()) {
            if (!level.isClientSide) {
                cycleMode(stack);
                player.displayClientMessage(Component.translatable("message.configurator.5")
                        .append(" ").append(modeName(mode(stack))), true);
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
        }
        // 普通右键空气：开 5 格过滤界面（原作的 GuiSpiritTablet）
        return super.use(level, player, hand);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        Player player = context.getPlayer();
        ItemStack stack = context.getItemInHand();
        Direction side = context.getClickedFace();
        if (player == null) {
            return InteractionResult.PASS;
        }
        BlockEntity target = level.getBlockEntity(pos);
        if (target instanceof SpiritAltarBlockEntity altar) {
            if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
                altar.spiritTabletToggle(serverPlayer, mode(stack));
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        CompoundTag tag = data(stack);
        int mode = mode(stack);
        if (mode == MODE_ROUTE) {
            ListTag path = tag.getList("Path", Tag.TAG_LONG);
            IItemHandler handler = TransferData.handlerAt(level, pos, side);
            BlockPos recorded = handler != null ? pos : pos.above();
            path.add(LongTag.valueOf(recorded.asLong()));
            tag.put("Path", path);
            if (handler != null) {
                tag.putString("EntryFacing", side.getName());
                player.displayClientMessage(Component.translatable("message.configurator.1"), false);
            } else {
                player.displayClientMessage(Component.translatable("message.configurator.2"), false);
            }
            write(stack, tag);
            return InteractionResult.CONSUME;
        }
        return applyOrClear(level, pos, side, player, stack, tag, mode);
    }

    private InteractionResult applyOrClear(Level level, BlockPos pos, Direction side, Player player,
                                           ItemStack stack, CompoundTag tag, int mode) {
        if (!(level instanceof ServerLevel server)) {
            return InteractionResult.SUCCESS;
        }
        TransferData data = TransferData.get(server.getServer());
        TransferData.Holder holder = data.holder(level.dimension(), pos, false);
        if (mode == MODE_APPLY) {
            List<BlockPos> route = readPath(tag);
            if (route.isEmpty()) {
                player.displayClientMessage(Component.translatable("message.configurator.error.1"), false);
                return InteractionResult.CONSUME;
            }
            Direction entry = Direction.byName(tag.getString("EntryFacing"));
            BlockPos destination = route.get(route.size() - 1);
            if (TransferData.handlerAt(level, destination, entry == null ? Direction.UP : entry) == null) {
                player.displayClientMessage(Component.translatable("message.configurator.error.2"), false);
                return InteractionResult.CONSUME;
            }
            holder = data.holder(level.dimension(), pos, true);
            holder.configs.add(new TransferConfig(route, entry == null ? Direction.UP : entry, side,
                    readFilter(stack), tag.getBoolean("FilterSubtype"), tag.getBoolean("FilterNBT")));
            data.setDirty();
            player.displayClientMessage(Component.translatable("message.configurator.3"), false);
            com.shinoow.abyssalcraft.AbyssalCraft.LOGGER.info("[SPIRIT] 配置线路 {} 段 起点={} 终点={} 过滤格数={}",
                    route.size(), route.get(0), destination, readFilter(stack).size());
            return InteractionResult.CONSUME;
        }
        if (mode == MODE_CLEAR) {
            if (holder == null || holder.configs.isEmpty()) {
                player.displayClientMessage(Component.translatable("message.configurator.error.3"), false);
                return InteractionResult.CONSUME;
            }
            holder.configs.clear();
            data.setDirty();
            player.displayClientMessage(Component.translatable("message.configurator.4"), false);
            com.shinoow.abyssalcraft.AbyssalCraft.LOGGER.info("[SPIRIT] 清除线路 方块={}", pos);
            return InteractionResult.CONSUME;
        }
        return InteractionResult.PASS;
    }

    private static List<BlockPos> readPath(CompoundTag tag) {
        List<BlockPos> route = new ArrayList<>();
        ListTag path = tag.getList("Path", Tag.TAG_LONG);
        for (int i = 0; i < path.size(); ++i) {
            route.add(BlockPos.of(((LongTag) path.get(i)).getAsLong()));
        }
        return route;
    }

    /** 5 格过滤表来自石板自己的容器界面（原作 {@code ContainerSpiritTablet}）。 */
    private static List<ItemStack> readFilter(ItemStack stack) {
        ItemStackStorageHandler handler = new ItemStackStorageHandler(stack, TransferConfig.FILTER_SIZE);
        List<ItemStack> filter = new ArrayList<>(TransferConfig.FILTER_SIZE);
        for (int slot = 0; slot < TransferConfig.FILTER_SIZE; ++slot) {
            filter.add(handler.getStackInSlot(slot).copy());
        }
        return filter;
    }

    private static Component modeName(int mode) {
        return Component.translatable("tooltip.configurator.mode." + mode);
    }

    /** 过滤面板里「根据子类型过滤」开关（原作 {@code InventorySpiritTablet#getField(0)}）。 */
    public static boolean filterSubtype(ItemStack stack) {
        return data(stack).getBoolean("FilterSubtype");
    }

    /** 过滤面板里「根据NBT过滤」开关（原作 {@code getField(1)}）。 */
    public static boolean filterNbt(ItemStack stack) {
        return data(stack).getBoolean("FilterNBT");
    }

    /** which=0 切子类型开关，1 切 NBT 开关（原作 {@code UpdateModeMessage}）。 */
    public static void toggleFilter(ItemStack stack, int which) {
        CompoundTag tag = data(stack);
        String key = which == 0 ? "FilterSubtype" : "FilterNBT";
        tag.putBoolean(key, !tag.getBoolean(key));
        write(stack, tag);
    }

    /** 清空已记录路径（原作 G 键 {@code SpiritTabletMessage(true, 0)}）。 */
    public static void clearPath(ItemStack stack) {
        CompoundTag tag = data(stack);
        tag.remove("Path");
        tag.remove("EntryFacing");
        write(stack, tag);
    }

    /** 打开过滤面板（原作 B 键 {@code SpiritTabletMessage(boolean openFilter)}）。 */
    public static void openFilter(Player player, InteractionHand hand) {
        if (player.level().isClientSide()) {
            return;
        }
        player.openMenu(new net.minecraft.world.SimpleMenuProvider(
                (id, inventory, p) -> new com.shinoow.abyssalcraft.common.menu.ItemContainerMenu(id, inventory, hand),
                Component.translatable(player.getItemInHand(hand).getDescriptionId())),
                buf -> buf.writeEnum(hand));
    }

    /** 当前模式的中文/英文名，供按键提示复用。 */
    public static Component modeDisplayName(int mode) {
        return modeName(mode);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.staff.mode.1")
                .append(": ").append(modeName(mode(stack)).copy().withStyle(ChatFormatting.GOLD)));
        // 原作三行都带一个金色的「按键名」参数（KeyBinding#getDisplayName），不是写死 "Sneak + 右键"。
        tooltip.add(Component.translatable("tooltip.staff.mode.2",
                goldKey("key.configurator_mode.desc",
                        () -> com.shinoow.abyssalcraft.client.TabletKeyNames.mode()))
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.configurator.1",
                goldKey("key.configurator_filter.desc",
                        () -> com.shinoow.abyssalcraft.client.TabletKeyNames.filter()))
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.configurator.2",
                goldKey("key.configurator_path.desc",
                        () -> com.shinoow.abyssalcraft.client.TabletKeyNames.path()))
                .withStyle(ChatFormatting.GRAY));
    }

    /** 客户端取真实键位（金色），服务端回落到语言文件里的描述名，避免加载客户端类。 */
    private static Component goldKey(String langKey, java.util.function.Supplier<Component> clientName) {
        Component name = net.neoforged.fml.loading.FMLEnvironment.dist.isClient()
                ? clientName.get()
                : Component.translatable(langKey);
        return name.copy().withStyle(ChatFormatting.GOLD);
    }
}
