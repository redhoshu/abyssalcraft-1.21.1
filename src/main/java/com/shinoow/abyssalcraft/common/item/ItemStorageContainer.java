package com.shinoow.abyssalcraft.common.item;

import com.shinoow.abyssalcraft.common.menu.ItemContainerMenu;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/** 自带容器界面的物品：水晶袋、灵魂石板。槽位坐标沿用 1.12.2 的 {@code Container} 数值。 */
public class ItemStorageContainer extends Item {

    private final int columns;
    private final int rows;
    private final int firstX;
    private final int firstY;
    private final int playerInvY;
    private final int hotbarY;
    private final int guiHeight;
    private final ResourceLocation texture;
    private final int invSrcY;
    /**
     * 槽位过滤器，对应原作各容器自己的 {@code Slot} 子类的 {@code isItemValid}：
     * 水晶袋只收晶体（{@code SlotCrystal} + {@code APIUtils.isCrystal}），
     * 默认实现 {@code s -> true} 等于「什么都能放」，只在不设限的容器上用。
     */
    private final java.util.function.Predicate<ItemStack> filter;
    /** 悬停说明的语言键，对应原作 {@code ItemCrystalBag#addInformation} 里的 {@code tooltip.crystalbag}；null 表示无。 */
    private final String tooltipKey;

    public ItemStorageContainer(Properties properties, int columns, int rows, int firstX, int firstY,
                                int playerInvY, int hotbarY, int guiHeight, String guiTexture, int invSrcY) {
        this(properties, columns, rows, firstX, firstY, playerInvY, hotbarY, guiHeight, guiTexture, invSrcY,
                stack -> true);
    }

    public ItemStorageContainer(Properties properties, int columns, int rows, int firstX, int firstY,
                                int playerInvY, int hotbarY, int guiHeight, String guiTexture, int invSrcY,
                                java.util.function.Predicate<ItemStack> filter) {
        this(properties, columns, rows, firstX, firstY, playerInvY, hotbarY, guiHeight, guiTexture, invSrcY,
                filter, null);
    }

    public ItemStorageContainer(Properties properties, int columns, int rows, int firstX, int firstY,
                                int playerInvY, int hotbarY, int guiHeight, String guiTexture, int invSrcY,
                                java.util.function.Predicate<ItemStack> filter, String tooltipKey) {
        super(properties);
        this.tooltipKey = tooltipKey;
        this.columns = columns;
        this.rows = rows;
        this.firstX = firstX;
        this.firstY = firstY;
        this.playerInvY = playerInvY;
        this.hotbarY = hotbarY;
        this.guiHeight = guiHeight;
        this.texture = ResourceLocation.fromNamespaceAndPath("abyssalcraft", "textures/gui/container/" + guiTexture + ".png");
        this.invSrcY = invSrcY;
        this.filter = filter;
    }

    /** 这件东西能不能放进这个容器（对应原作 {@code Slot#isItemValid}）。 */
    public boolean mayStore(ItemStack stack) {
        return this.filter.test(stack);
    }

    public int columns() {
        return this.columns;
    }

    public int rows() {
        return this.rows;
    }

    public int slotCount() {
        return this.columns * this.rows;
    }

    public int firstX() {
        return this.firstX;
    }

    public int firstY() {
        return this.firstY;
    }

    public int playerInvY() {
        return this.playerInvY;
    }

    public int hotbarY() {
        return this.hotbarY;
    }

    public int guiHeight() {
        return this.guiHeight;
    }

    /** 玩家背包区在贴图里的起始 y；-1 表示整张图一次画完。 */
    public int invSrcY() {
        return this.invSrcY;
    }

    /** 悬停说明的语言键（原作 {@code addInformation} 写死的那行），null 表示这件容器没有。 */
    public String tooltipKey() {
        return this.tooltipKey;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, java.util.List<Component> tooltip,
                                TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        if (this.tooltipKey != null) {
            tooltip.add(Component.translatable(this.tooltipKey).withStyle(ChatFormatting.GRAY));
        }
    }

    public ResourceLocation texture() {
        return this.texture;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide()) {
            player.openMenu(new SimpleMenuProvider(
                    (id, inventory, p) -> new ItemContainerMenu(id, inventory, hand),
                    Component.translatable(stack.getDescriptionId())), buf -> buf.writeEnum(hand));
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }
}
