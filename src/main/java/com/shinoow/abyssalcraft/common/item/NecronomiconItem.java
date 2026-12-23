package com.shinoow.abyssalcraft.common.item;

import com.shinoow.abyssalcraft.config.ACConfig;
import com.shinoow.abyssalcraft.api.energy.structure.StructureHandler;
import com.shinoow.abyssalcraft.api.ritual.NecronomiconRitual;
import com.shinoow.abyssalcraft.client.NecronomiconScreens;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

/**
 * 死灵之书（原作 {@code ItemNecronomicon}）。
 * <p>
 * 原作是「右键翻书、Shift 右键释放法术」的双模式物品；移植第一阶段只做阅读：
 * 右键打开书本界面，内容全部来自已同步到客户端的知识附件。
 */
public class NecronomiconItem extends Item {

    /** 书等级（原作 {@code ItemNecronomicon#bookType}）：上界 0、荒原 1、恐惧 2、奥穆索 3、深渊 4。 */
    private final int bookType;

    public NecronomiconItem(Properties properties) {
        this(properties, NecronomiconRitual.BOOK_NECRONOMICON);
    }

    public NecronomiconItem(Properties properties, int bookType) {
        super(properties);
        this.bookType = bookType;
    }

    /** 书等级越高，能做的仪式越多（原作按 {@code ritual.bookType > bookType} 判否）。 */
    public int getBookType() {
        return bookType;
    }

    /**
     * 原作 {@code ItemNecronomicon#getMaxEnergy} 的容量表：
     * 5000 / 10000 / 20000 / 40000 / 100000 PE。
     */
    public float getMaxPE() {
        return switch (this.bookType) {
            case NecronomiconRitual.BOOK_NECRONOMICON -> 5_000.0F;
            case NecronomiconRitual.BOOK_ABYSSAL_WASTELAND -> 10_000.0F;
            case NecronomiconRitual.BOOK_DREADLANDS -> 20_000.0F;
            case NecronomiconRitual.BOOK_OMOTHOL -> 40_000.0F;
            case NecronomiconRitual.BOOK_ABYSSALNOMICON -> 100_000.0F;
            default -> 10_000.0F;
        };
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide) {
            // 原作 ItemNecronomicon#onItemRightClick：打开书时按配置把知识重新同步一份到客户端
            if (ACConfig.necronomiconDataSyncing() && player instanceof net.minecraft.server.level.ServerPlayer serverPlayer) {
                serverPlayer.syncData(com.shinoow.abyssalcraft.registry.ACDataAttachments.KNOWLEDGE);
            }
        } else {
            NecronomiconScreens.openBook();
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    /**
     * 对着独石方块右键时尝试组成「能量之地」；不成立就交还给方块的默认交互。
     */
    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        Player player = context.getPlayer();
        if (player == null) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        if (StructureHandler.instance().form(level, context.getClickedPos(),
                bookType, player)) {
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        // 原作 ItemNecronomicon#addInformation 的第一行：书等级（0~4，直接印数字）。
        tooltip.add(Component.translatable("tooltip.tiereditem.tier", bookType)
                .withStyle(ChatFormatting.DARK_GRAY));
        tooltip.add(Component.translatable("gui.abyssalcraft.necronomicon.hint").withStyle(ChatFormatting.DARK_GRAY));
        // 原作 ClientEventHooks 会在 PE 容器物品上显示「当前/上限 PE」，施法扣的就是这份能量。
        tooltip.add(Component.literal((int) com.shinoow.abyssalcraft.common.energy.ItemPE.get(stack) + " / "
                + (int) getMaxPE() + " PE")
                .withStyle(ChatFormatting.AQUA));
    }
}
