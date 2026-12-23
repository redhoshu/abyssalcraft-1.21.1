package com.shinoow.abyssalcraft.api.ritual;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

/**
 * 仪式完成时执行的服务端动作。
 * <p>
 * 原作把效果写在 {@code NecronomiconRitual} 的 {@code completeRitualServer} 抽象方法里，
 * 每个仪式一个子类；1.21.1 用函数式接口代替，仪式本身可纯数据声明。
 * <p>
 * {@code sacrifice} 是仪式开始时摆在祭坛上的那件祭品（界门仪式靠它决定开门目标）。
 */
@FunctionalInterface
public interface RitualAction {

    void complete(ServerLevel level, BlockPos pos, ServerPlayer player, ItemStack sacrifice);

    /**
     * 带供品快照的完成回调。原作 {@code completeRitualServer} 可以自由读取基座上的东西
     * （例如汇聚附魔仪式要把八本附魔书的魔咒合起来），所以这里把仪式开始那一刻的基座物品也传进来。
     * 不关心供品的仪式沿用 {@link #complete} 即可。
     */
    default void completeWith(ServerLevel level, BlockPos pos, ServerPlayer player, ItemStack sacrifice,
                              java.util.List<ItemStack> offerings) {
        complete(level, pos, player, sacrifice);
    }

    /** 不关心祭品的仪式用这个重载声明。 */
    default RitualAction ignoringSacrifice() {
        return this;
    }

    static RitualAction of(java.util.function.BiConsumer<ServerLevel, BlockPos> effect) {
        return (level, pos, player, sacrifice) -> effect.accept(level, pos);
    }
}
