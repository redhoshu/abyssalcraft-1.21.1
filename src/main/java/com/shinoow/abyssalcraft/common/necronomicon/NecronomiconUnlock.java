package com.shinoow.abyssalcraft.common.necronomicon;

import com.shinoow.abyssalcraft.AbyssalCraft;
import com.shinoow.abyssalcraft.api.knowledge.IResearchItem;
import com.shinoow.abyssalcraft.api.knowledge.ResearchRegistry;
import com.shinoow.abyssalcraft.common.knowledge.PlayerKnowledge;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;

/**
 * 死灵之书的内容可见性判定（原作 {@code GuiNecronomicon#isUnlocked} 的移植）。
 * <p>
 * 与原作的唯一差别：**创造模式直接解锁全书**（含原作标了 {@code ALWAYS_LOCKED} 的那一页）。
 * 生存模式完全按原作走：研究条件、书档门槛 {@code BOOKn}、以及「永不可读」。
 * <p>
 * 判定放在 common 而不是 GUI 里，是为了让自检探针能在服务端直接跑同一套逻辑。
 */
public final class NecronomiconUnlock {

    private NecronomiconUnlock() {}

    /**
     * @param player   读者；创造模式一律可见
     * @param bookType 手上这本书的档次 0–4
     * @param research 研究 id；null = 无条件可见；{@code BOOKn} = 书档门槛；{@code ALWAYS_LOCKED} = 原作永不可读
     */
    public static boolean revealed(Player player, int bookType, String research) {
        if (player != null && player.isCreative()) {
            return true;
        }
        if (research == null) {
            return true;
        }
        if (research.equals("ALWAYS_LOCKED")) {
            return false;
        }
        if (research.startsWith("BOOK")) {
            return bookType >= Integer.parseInt(research.substring(4));
        }
        // 原作数据里保留了 getBookResearch(1) 这类源码写法，不是注册表 id：按「已知知识」处理
        if (research.startsWith("getBookResearch(")) {
            return true;
        }
        ResourceLocation id = ResourceLocation.tryParse(AbyssalCraft.MOD_ID + ":" + research);
        if (id == null) {
            return true;
        }
        IResearchItem item = ResearchRegistry.instance().getById(id);
        if (item == null) {
            return true;
        }
        return player == null || PlayerKnowledge.of(player).canUnlock(item, player);
    }
}
