package com.shinoow.abyssalcraft.registry;

import com.shinoow.abyssalcraft.AbyssalCraft;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * 容器菜单注册表。
 * <p>
 * 原版通过 {@code IGuiHandler} + {@code Container} 直接打开界面；1.21.1 必须改成
 * 「{@code MenuType} + {@code AbstractContainerMenu} + {@code MenuScreens} 注册」的整套流程，
 * 死灵之书、祭坛、研究台等界面都受此影响。
 */
public final class ACMenus {

    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(Registries.MENU, AbyssalCraft.MOD_ID);

    /** 通用机器菜单；客户端通过附加数据读回机器种类。 */
    public static final java.util.function.Supplier<MenuType<com.shinoow.abyssalcraft.common.machine.MachineMenu>> MACHINE =
            MENUS.register("machine", () -> net.neoforged.neoforge.common.extensions.IMenuTypeExtension.create(
                    com.shinoow.abyssalcraft.common.machine.MachineMenu::new));

    /** 物品自带容器（水晶袋 / 灵魂石板）。 */
    public static final java.util.function.Supplier<MenuType<com.shinoow.abyssalcraft.common.menu.ItemContainerMenu>> ITEM_CONTAINER =
            MENUS.register("item_container", () -> net.neoforged.neoforge.common.extensions.IMenuTypeExtension.create(
                    com.shinoow.abyssalcraft.common.menu.ItemContainerMenu::new));

    /** 死灵之书的「创建法术」刻录台（原作 ContainerSpellbook）。 */
    public static final java.util.function.Supplier<MenuType<com.shinoow.abyssalcraft.common.menu.SpellbookMenu>> SPELLBOOK =
            MENUS.register("spellbook", () -> net.neoforged.neoforge.common.extensions.IMenuTypeExtension.create(
                    (id, inventory, buf) -> new com.shinoow.abyssalcraft.common.menu.SpellbookMenu(id, inventory, buf)));

    private ACMenus() {}

    public static void register(IEventBus modBus) {
        MENUS.register(modBus);
    }
}
